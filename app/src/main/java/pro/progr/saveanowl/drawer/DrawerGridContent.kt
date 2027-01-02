package pro.progr.saveanowl.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import pro.progr.authvk.AuthUiState
import pro.progr.authvk.NotAuthorizedScreen
import pro.progr.authvk.VkLoginButton
import pro.progr.authvk.VkWelcomeRow
import pro.progr.diamondtimer.TimerDrawerWidget
import pro.progr.fallingdiamonds.composable.SundukDrawerWidget
import pro.progr.owlgame.presentation.viewmodel.WidgetViewModel
import pro.progr.saveanowl.R
import pro.progr.saveanowl.BuildConfig
import androidx.compose.foundation.layout.safeDrawingPadding

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DrawerGridContent(
    authState: AuthUiState,
    onLogin: () -> Unit,
    onGoogleLogin: () -> Unit,
    googleError: pro.progr.authgoogle.GoogleAuthError?,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    isAuthorized: Boolean,
    diamondsTotalState: State<Int>,
    navController: NavHostController,
    viewModel: WidgetViewModel
) {
    val uriHandler = LocalUriHandler.current

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(
            span = { GridItemSpan(maxLineSpan) }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!isAuthorized) {
                    NotAuthorizedScreen(stringResource(R.string.sign_in_to_play))
                }
                when (val s = authState) {
                    is AuthUiState.LoggedOut -> {
                        DrawerLoginButtons(onLogin = onLogin, onGoogleLogin = onGoogleLogin)
                    }

                    is AuthUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    is AuthUiState.LoggedIn -> {
                        VkWelcomeRow(
                            name = s.name,
                            onLogout = onLogout,
                            onDeleteAccount = onDeleteAccount
                        )
                    }

                    is AuthUiState.Error -> {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(text = stringResource(R.string.auth_error, s.message))
                            if (isAuthorized) {
                                Row {
                                    TextButton(onClick = onDeleteAccount) {
                                        Text(stringResource(R.string.retry_account_deletion))
                                    }
                                    TextButton(onClick = onLogout) {
                                        Text(stringResource(R.string.logout))
                                    }
                                }
                            } else {
                                DrawerLoginButtons(onLogin = onLogin, onGoogleLogin = onGoogleLogin)
                            }
                        }
                    }
                }
            }
        }

        if (googleError != null && googleError != pro.progr.authgoogle.GoogleAuthError.CANCELLED) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(when (googleError) {
                        pro.progr.authgoogle.GoogleAuthError.DEVICE_CONFLICT -> R.string.google_device_conflict
                        pro.progr.authgoogle.GoogleAuthError.ACCOUNT_MISMATCH -> R.string.google_account_mismatch
                        pro.progr.authgoogle.GoogleAuthError.CONFIGURATION -> R.string.google_not_configured
                        else -> R.string.google_auth_failed
                    }),
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        item {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
            ) {
                SundukDrawerWidget(
                    diamondsTotal = diamondsTotalState,
                    navFun = { navController.navigate("sunduk") }
                )
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
            ) {
                TimerDrawerWidget(
                    navFun = { navController.navigate("timer") }
                )
            }
        }

        when {
            !isAuthorized -> Unit

            viewModel.isLoading.value -> {
                item(
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            else -> {
                itemsIndexed(viewModel.menuItems.value) { _, menuItem ->
                    DrawerMenuCard(
                        menuItem = menuItem,
                        onClick = {
                            navController.navigate(menuItem.navigateTo)
                        }
                    )
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        uriHandler.openUri("https://progr.pro/privacy/save-an-owl/")
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.privacy_policy))
                }
                Text(
                    text = stringResource(
                        R.string.app_version_and_build,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    textAlign = TextAlign.End,
                    style = androidx.compose.material.MaterialTheme.typography.caption
                )
            }
        }
    }
}

@Composable
private fun DrawerLoginButtons(onLogin: () -> Unit, onGoogleLogin: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VkLoginButton(onClick = onLogin, modifier = Modifier.weight(1f))
        pro.progr.authgoogle.GoogleLoginButton(
            onClick = onGoogleLogin,
            modifier = Modifier.weight(1f)
        )
    }
}
