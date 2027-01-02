package pro.progr.saveanowl

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.vk.id.VKID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pro.progr.authvk.DeviceIdProvider
import pro.progr.authvk.Auth
import pro.progr.authvk.AuthApiProvider
import pro.progr.authvk.AuthVkConfig
import pro.progr.owlgame.OwlGameConfig
import pro.progr.owlgame.data.db.OwlGameLocalAccountData
import pro.progr.todos.TodosConfig
import pro.progr.todos.TodosLocalAccountData
import pro.progr.diagnostics.Diagnostics
import pro.progr.owlgame.dagger.DaggerOwlGameComponent
import pro.progr.owlgame.dagger.OwlGameComponent
import pro.progr.owlgame.dagger.OwlGameModule
import pro.progr.owlgame.domain.model.GameLocale
import pro.progr.owlgame.worker.GameWorkerSetup
import pro.progr.saveanowl.worker.AuthorizedGameSyncWorker
import pro.progr.saveanowl.worker.AuthorizedTodoSynWorker
import pro.progr.todos.dagger2.AppModule
import pro.progr.todos.dagger2.DaggerTodosComponent
import pro.progr.todos.dagger2.TodosComponent
import pro.progr.todos.work.SyncWorkerSetup
import ru.ok.tracer.HasTracerConfiguration
import ru.ok.tracer.TracerConfiguration
import ru.ok.tracer.crash.report.CrashReportConfiguration

class SaveAnOwlApplication : Application(), DefaultLifecycleObserver, HasTracerConfiguration {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Endpoints belong to the host application, not to reusable library artifacts.
    val authVkConfig by lazy(LazyThreadSafetyMode.NONE) {
        AuthVkConfig(
            keyServiceBaseUrl = BuildConfig.KEY_SERVICE_BASE_URL,
            authApiBaseUrl = BuildConfig.AUTH_API_BASE_URL,
            onAccountDeleted = { clearLocalAccountData() }
        )
    }
    val owlGameConfig by lazy(LazyThreadSafetyMode.NONE) {
        OwlGameConfig(BuildConfig.OWL_GAME_API_BASE_URL)
    }
    val todosConfig by lazy(LazyThreadSafetyMode.NONE) {
        TodosConfig(BuildConfig.TODOS_API_BASE_URL)
    }

    val googleAuth by lazy {
        pro.progr.authgoogle.GoogleAuthController(
            context = this, auth = auth, personalCrypto = personalCrypto,
            config = pro.progr.authgoogle.GoogleAuthConfig(
                BuildConfig.KEY_SERVICE_BASE_URL, BuildConfig.AUTH_API_BASE_URL, BuildConfig.GOOGLE_WEB_CLIENT_ID
            ),
            diagnostics = diagnostics, onAccountDeleted = { clearLocalAccountData() }
        )
    }

    // One auth instance for the whole application.
    val diagnostics: Diagnostics = TracerDiagnostics

    val auth by lazy(LazyThreadSafetyMode.NONE) { Auth(this, diagnostics) }

    // One auth API client built with the same auth instance.
    val authApi by lazy(LazyThreadSafetyMode.NONE) { AuthApiProvider.api(auth, authVkConfig) }

    val appComponent: SaveAnOwlComponent by lazy {
        DaggerSaveAnOwlComponent.factory().create(applicationContext)
    }

    val personalCrypto by lazy(LazyThreadSafetyMode.NONE) {
        appComponent.personalCrypto()
    }

    val gameLocale: GameLocale by lazy(LazyThreadSafetyMode.NONE) {
        GameLocale.fromLanguageCode(resources.configuration.locales[0].language)
    }

    override val tracerConfiguration: List<TracerConfiguration>
        get() = listOf(
            CrashReportConfiguration.build {
                setEnabled(true)
                setSendAnr(true)
            }
        )

    val todosComponent: TodosComponent by lazy {
        DaggerTodosComponent.builder()
            .todosConfig(todosConfig)
            .application(this)
            .auth(auth)
            .personalCrypto(personalCrypto)
            .diagnostics(diagnostics)
            .appModule(AppModule(this))
            .build()
    }

    val owlGameComponent: OwlGameComponent by lazy {
        DaggerOwlGameComponent.builder()
            .owlGameConfig(owlGameConfig)
            .application(this)
            .appModule(OwlGameModule(this, diagnostics))
            .auth(auth)
            .personalCrypto(personalCrypto)
            .gameLocale(gameLocale)
            .exchangeInterface(todosComponent.exchangeInterface())
            .build()
    }

    override fun onCreate() {
        super<Application>.onCreate()

        VKID.init(this)
        appComponent.inject(this)

        // Do not enqueue authorized game work here unconditionally.
        // MainActivity starts/cancels the periodic animal check from auth state.
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    private suspend fun clearLocalAccountData() = withContext(Dispatchers.IO) {
        val failures = mutableListOf<Throwable>()
        runCatching { TodosLocalAccountData.clear(applicationContext) }
            .onFailure(failures::add)
        runCatching { OwlGameLocalAccountData.clear(applicationContext) }
            .onFailure(failures::add)
        runCatching { DeviceIdProvider.reset(applicationContext) }
            .onFailure(failures::add)

        if (failures.isNotEmpty()) {
            throw IllegalStateException(
                "Could not clear all local account data",
                failures.first()
            )
        }
        diagnostics.breadcrumb("account: local_todos_game_data_cleared")
    }

    // The whole application process left the foreground.
    override fun onStop(owner: LifecycleOwner) {
        applicationScope.launch {
            if (!auth.isAuthorized().first()) {
                return@launch
            }

            // Notes keep their existing background sync behavior.
            SyncWorkerSetup.enqueueBackgroundSync<AuthorizedTodoSynWorker>(applicationContext)

            // Game module: one backup/restore pass. The worker checks auth again at execution
            // time in case the user logs out after this request has been queued.
            GameWorkerSetup.enqueueOneTimeGameSync<AuthorizedGameSyncWorker>(applicationContext)
        }
    }
}
