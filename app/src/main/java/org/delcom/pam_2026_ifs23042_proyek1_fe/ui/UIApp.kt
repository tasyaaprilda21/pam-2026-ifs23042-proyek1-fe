package org.delcom.pam_2026_ifs23042_proyek1_fe.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.delcom.pam_2026_ifs23042_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.AuthTokenPref
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.ThemePref
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.auth.AuthLoginScreen
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.auth.AuthRegisterScreen
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.home.HomeScreen
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.profile.ProfileScreen
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.wisata.WisataAddScreen
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.wisata.WisataDetailScreen
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.wisata.WisataEditScreen
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.screens.wisata.WisataListScreen

@Composable
fun UIApp(themePref: ThemePref) {
    val context = LocalContext.current
    val authTokenPref = AuthTokenPref(context)
    val authToken by authTokenPref.authToken.collectAsState(initial = "")

    val navController = rememberNavController()
    val startDestination = if (authToken.isNotEmpty()) {
        RouteHelper.Home.route
    } else {
        RouteHelper.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(RouteHelper.Login.route) {
            AuthLoginScreen(navController = navController)
        }
        composable(RouteHelper.Register.route) {
            AuthRegisterScreen(navController = navController)
        }
        composable(RouteHelper.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(RouteHelper.WisataList.route) {
            WisataListScreen(navController = navController)
        }
        composable(RouteHelper.WisataDetail.route) { backStackEntry ->
            val wisataId = backStackEntry.arguments?.getString("wisataId") ?: ""
            WisataDetailScreen(
                navController = navController,
                wisataId = wisataId
            )
        }
        composable(RouteHelper.WisataAdd.route) {
            WisataAddScreen(navController = navController)
        }
        composable(RouteHelper.WisataEdit.route) { backStackEntry ->
            val wisataId = backStackEntry.arguments?.getString("wisataId") ?: ""
            WisataEditScreen(
                navController = navController,
                wisataId = wisataId
            )
        }
        composable(RouteHelper.Profile.route) {
            ProfileScreen(
                navController = navController,
                themePref = themePref
            )
        }
    }
}