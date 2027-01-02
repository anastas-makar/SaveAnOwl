package pro.progr.saveanowl.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.DrawerState
import androidx.compose.material.ModalDrawer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import pro.progr.authvk.VkAuthViewModel
import pro.progr.authvk.VkAuthViewModelFactory
import pro.progr.diamondapi.GetDiamondsCountInterface
import pro.progr.owlgame.presentation.viewmodel.WidgetViewModel
import pro.progr.saveanowl.SaveAnOwlApplication

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawer(
    drawerState: DrawerState,
    diamondViewModel: GetDiamondsCountInterface,
    navController: NavHostController,
    widgetViewModel: WidgetViewModel,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as SaveAnOwlApplication
    val isAuthorized by app.auth.isAuthorized().collectAsState(false)
    val diamondsTotalState = diamondViewModel.getDiamondsCount()
        .collectAsState(initial = 0)

    val vm: VkAuthViewModel = viewModel(
        factory = VkAuthViewModelFactory(
            auth = app.auth,
            personalCrypto = app.personalCrypto,
            api = app.authApi,
            context = app,
            diagnostics = app.diagnostics,
            onAccountDeleted = app.authVkConfig.onAccountDeleted
        )
    )
    val vkState by vm.ui.collectAsState()
    val googleState by app.googleAuth.ui.collectAsState()
    val googleSession = isAuthorized && app.googleAuth.isGoogleSession()
    val authState = when {
        googleState.busy -> pro.progr.authvk.AuthUiState.Loading
        googleSession -> pro.progr.authvk.AuthUiState.LoggedIn(app.auth.getName())
        else -> vkState
    }

    LaunchedEffect(drawerState.currentValue, widgetViewModel) {
        if (drawerState.currentValue == androidx.compose.material.DrawerValue.Open) {
            widgetViewModel.updateMenuList()
        }
    }

    ModalDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerGridContent(
                authState = authState,
                onLogin = { app.googleAuth.forgetProvider(); app.googleAuth.clearError(); vm.signIn() },
                onGoogleLogin = { app.googleAuth.signIn(context) },
                googleError = googleState.error,
                onLogout = { if (googleSession) app.googleAuth.logout() else vm.logout() },
                onDeleteAccount = { if (googleSession) app.googleAuth.deleteAccount(context) else vm.deleteAccount() },
                isAuthorized = isAuthorized,
                diamondsTotalState = diamondsTotalState,
                navController = navController,
                viewModel = widgetViewModel
            )
        },
        content = content
    )
}
