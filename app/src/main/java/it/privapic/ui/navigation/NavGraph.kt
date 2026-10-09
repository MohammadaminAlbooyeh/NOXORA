package it.privapic.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import it.privapic.ui.clean.CleanScreen
import it.privapic.ui.home.HomeScreen
import it.privapic.ui.inspect.InspectScreen
import it.privapic.ui.pro.ProScreen
import it.privapic.ui.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val INSPECT = "inspect"
    const val CLEAN = "clean"
    const val SETTINGS = "settings"
    const val PRO = "pro"
}

@Composable
fun NavGraph(
    initialUris: List<Uri>,
    navController: NavHostController = rememberNavController(),
) {
    // Selected URIs are shared across screens via SavedStateHandle to avoid serialising in routes.
    val start = if (initialUris.isEmpty()) Routes.HOME else Routes.INSPECT

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.HOME) {
            HomeScreen(
                onPicked = { uris ->
                    navController.currentBackStackEntry?.savedStateHandle?.set(KEY_URIS, ArrayList(uris))
                    navController.navigate(Routes.INSPECT)
                },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onPro = { navController.navigate(Routes.PRO) },
            )
        }
        composable(Routes.INSPECT) {
            val uris = navController.previousBackStackEntry?.savedStateHandle
                ?.get<ArrayList<Uri>>(KEY_URIS) ?: initialUris
            InspectScreen(
                uris = uris,
                onClean = { accepted ->
                    navController.currentBackStackEntry?.savedStateHandle?.set(KEY_URIS, ArrayList(accepted))
                    navController.navigate(Routes.CLEAN)
                },
                onBack = { navController.popBackStack() },
                onPro = { navController.navigate(Routes.PRO) },
            )
        }
        composable(Routes.CLEAN) {
            val uris = navController.previousBackStackEntry?.savedStateHandle
                ?.get<ArrayList<Uri>>(KEY_URIS) ?: initialUris
            CleanScreen(uris = uris, onDone = { navController.popBackStack(Routes.HOME, inclusive = false) })
        }
        composable(Routes.SETTINGS) { SettingsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.PRO) { ProScreen(onBack = { navController.popBackStack() }) }
    }
}

const val KEY_URIS = "uris"
