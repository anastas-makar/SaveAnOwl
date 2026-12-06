package pro.progr.saveanowl

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import pro.progr.owlgame.worker.GameWorkerSetup
import pro.progr.owlgame.worker.runGameSync
import pro.progr.saveanowl.worker.AuthorizedAnimalArrivalWorker
import java.io.IOException
import pro.progr.todos.api.SyncApiException
import pro.progr.todos.work.SyncUpdateRequiredStore
import pro.progr.todos.composable.SyncUpdateRequiredDialog

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as SaveAnOwlApplication
        val exchangeInterface = app.todosComponent.exchangeInterface()
        val accumulateInterface = app.todosComponent.accumulateInterface()
        val todosDaggerVmFactory = app.todosComponent.daggerViewModelFactory()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                app.auth.isAuthorized().collectLatest { authorized ->
                    if (!authorized) {
                        // WorkManager tasks can survive process/activity restarts.
                        // Cancel queued game work on logout; workers also check auth themselves.
                        GameWorkerSetup.cancelPeriodicAnimalArrivalCheck(applicationContext)
                        GameWorkerSetup.cancelOneTimeGameSync(applicationContext)
                        return@collectLatest
                    }

                    // Schedule the periodic animal-arrival check only for an authorized user.
                    // KEEP prevents every foreground transition from resetting the periodic work.
                    GameWorkerSetup.enqueuePeriodicAnimalArrivalCheck<AuthorizedAnimalArrivalWorker>(
                        applicationContext
                    )

                    // Direct sync on app foreground / successful authorization.
                    // collectLatest + repeatOnLifecycle cancel these jobs on logout/background.
                    supervisorScope {
                        launch(Dispatchers.IO) {
                            try {
                                app.diagnostics.breadcrumb("todos_sync: foreground_started")
                                app.todosComponent.syncRepository().sync()
                                app.diagnostics.breadcrumb("todos_sync: foreground_succeeded")
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: SyncApiException) {
                                if (e.httpStatus == 426 || e.errorCode == "APP_UPDATE_REQUIRED") {
                                    app.diagnostics.breadcrumb("todos_sync: update_required status=${e.httpStatus}")
                                    val saved = SyncUpdateRequiredStore.record(
                                        applicationContext,
                                        e.minimumSyncProtocolVersion
                                    )
                                    Log.w(
                                        "TodosSync",
                                        "App update required: status=${e.httpStatus}, saved=$saved"
                                    )
                                } else {
                                    app.diagnostics.breadcrumb("todos_sync: api_error status=${e.httpStatus}")
                                    if (e.httpStatus >= 500) {
                                        app.diagnostics.reportNonFatal(
                                            e,
                                            issueKey = "todos_sync_server_error"
                                        )
                                    }
                                    Log.e("TodosSync", "Sync API error: status=${e.httpStatus}", e)
                                }
                            } catch (e: IOException) {
                                app.diagnostics.breadcrumb("todos_sync: network_error")
                                Log.w("TodosSync", "Network error during sync", e)
                            } catch (t: Exception) {
                                app.diagnostics.breadcrumb("todos_sync: unexpected_error type=${t.javaClass.simpleName}")
                                app.diagnostics.reportNonFatal(t, issueKey = "todos_sync_unexpected")
                                Log.e("TodosSync", "Unexpected error during sync", t)
                            }
                        }

                        launch(Dispatchers.IO) {
                            try {
                                app.diagnostics.breadcrumb("game_sync: foreground_started")
                                val result = runGameSync(
                                    applicationContext = applicationContext,
                                    auth = app.auth,
                                    personalCrypto = app.personalCrypto,
                                    gameLocale = app.gameLocale,
                                    config = app.owlGameConfig,
                                    diagnostics = app.diagnostics
                                )
                                app.diagnostics.breadcrumb("game_sync: foreground_succeeded")
                                Log.d("GameSync", "Foreground sync result: $result")
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: IOException) {
                                app.diagnostics.breadcrumb("game_sync: network_error")
                                Log.w("GameSync", "Network error during foreground sync", e)
                            } catch (t: Throwable) {
                                if (t is Error) throw t
                                app.diagnostics.breadcrumb("game_sync: unexpected_error type=${t.javaClass.simpleName}")
                                Log.e("GameSync", "Unexpected foreground sync error", t)
                            }
                        }
                    }
                }
            }
        }

        val uri = intent.data
        val animalId = uri?.lastPathSegment

        setContent {
            AppNavigation(
                exchangeInterface = exchangeInterface,
                accumulateInterface = accumulateInterface,
                todosDaggerVmFactory = todosDaggerVmFactory,
                startDestination = if (animalId != null) {
                    "animal?id=${Uri.encode(animalId)}"
                } else {
                    "todos"
                }
            )

            SyncUpdateRequiredDialog()
        }
    }
}
