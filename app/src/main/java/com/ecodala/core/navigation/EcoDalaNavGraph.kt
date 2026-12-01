package com.ecodala.core.navigation

import com.ecodala.domain.repository.AuthRepository
import org.koin.compose.koinInject
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ecodala.core.ui.components.EcoDalaBottomBar
import com.ecodala.presentation.achievements.AchievementsRoute
import com.ecodala.presentation.auth.SignUpScreen
import com.ecodala.presentation.challenges.ChallengesRoute
import com.ecodala.presentation.home.HomeRoute
import com.ecodala.presentation.leaderboard.LeaderboardRoute
import com.ecodala.presentation.map.MapRoute
import com.ecodala.presentation.map.RecyclingPointDetailsRoute
import com.ecodala.presentation.profile.ProfileRoute
import com.ecodala.presentation.profile.RecyclingHistoryRoute
import com.ecodala.presentation.profile.SettingsRoute
import com.ecodala.presentation.profile.SupportRoute
import com.ecodala.presentation.splash.SplashScreen
import com.ecodala.presentation.submit.SubmitWasteRoute
import com.ecodala.presentation.tree.VirtualTreeRoute

@Composable
fun EcoDalaApp(navController: NavHostController = rememberNavController()) {
    val authRepository = koinInject<AuthRepository>()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = currentDestination.shouldShowBottomBar()

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            if (showBottomBar) {
                EcoDalaBottomBar(
                    currentRoute = currentDestination?.route,
                    onDestinationClick = navController::openTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = EcoDalaRoute.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(EcoDalaRoute.Splash.route) {
                SplashScreen(onFinished = {
                    val next = if (authRepository.currentUserId == null) EcoDalaRoute.SignUp else EcoDalaRoute.Home
                    navController.navigate(next.route) {
                        popUpTo(EcoDalaRoute.Splash.route) { inclusive = true }
                    }
                })
            }
            composable(EcoDalaRoute.Home.route) {
                HomeRoute(
                    onMapClick = { navController.openTab(EcoDalaRoute.Map.route) },
                    onSubmitClick = { navController.openTab(EcoDalaRoute.SubmitWaste.route) },
                    onChallengesClick = { navController.navigate(EcoDalaRoute.Challenges.route) },
                    onLeaderboardClick = { navController.navigate(EcoDalaRoute.Leaderboard.route) },
                    onTreeClick = { navController.navigate(EcoDalaRoute.VirtualTree.route) },
                    onAchievementsClick = { navController.navigate(EcoDalaRoute.Achievements.route) }
                )
            }
            composable(EcoDalaRoute.Map.route) {
                MapRoute(onPointDetailsClick = { pointId ->
                    navController.navigate(EcoDalaRoute.RecyclingPointDetails.createRoute(pointId))
                })
            }

            composable(EcoDalaRoute.RecyclingPointDetails.route, arguments = listOf(
                androidx.navigation.navArgument("pointId") { type = androidx.navigation.NavType.StringType }
            )) { entry ->
                RecyclingPointDetailsRoute(
                    pointId = entry.arguments?.getString("pointId").orEmpty(),
                    onBackClick = { navController.popBackStack() },
                )
            }
            composable(EcoDalaRoute.SubmitWaste.route) {
                SubmitWasteRoute(
                    onBackClick = { navController.popBackStack() },
                    onSubmitClick = { navController.navigate(EcoDalaRoute.VirtualTree.route) }
                )
            }
            composable(EcoDalaRoute.VirtualTree.route) {
                VirtualTreeRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(EcoDalaRoute.Challenges.route) {
                ChallengesRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(EcoDalaRoute.Leaderboard.route) {
                LeaderboardRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(EcoDalaRoute.Profile.route) {
                ProfileRoute(
                    onBackClick = { navController.popBackStack() },
                    onAchievementsClick = { navController.navigate(EcoDalaRoute.Achievements.route) },
                    onRecyclingHistoryClick = { navController.navigate(EcoDalaRoute.RecyclingHistory.route) },
                    onSettingsClick = { navController.navigate(EcoDalaRoute.Settings.route) },
                    onSupportClick = { navController.navigate(EcoDalaRoute.Support.route) },
                    onSignOutClick = {
                        authRepository.signOut()
                        navController.navigate(EcoDalaRoute.SignUp.route) {
                            popUpTo(EcoDalaRoute.Home.route) { inclusive = true }
                            launchSingleTop = true
                        }
                        // Drop saved tabs when the user signs out.
                        bottomNavDestinations.forEach { navController.clearBackStack(it.route) }
                    },
                )
            }
            composable(EcoDalaRoute.SignUp.route) {
                SignUpScreen(onAuthenticated = {
                    navController.navigate(EcoDalaRoute.Home.route) {
                        popUpTo(EcoDalaRoute.SignUp.route) { inclusive = true }
                        launchSingleTop = true
                    }
                })
            }
            composable(EcoDalaRoute.Achievements.route) {
                AchievementsRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(EcoDalaRoute.RecyclingHistory.route) {
                RecyclingHistoryRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(EcoDalaRoute.Settings.route) {
                SettingsRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(EcoDalaRoute.Support.route) {
                SupportRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun NavHostController.openTab(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        // Splash is removed after startup, so Home is the root of the tabs.
        popUpTo(EcoDalaRoute.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavDestination?.shouldShowBottomBar(): Boolean {
    val currentRoute = this?.route ?: return false
    return bottomNavDestinations.any { it.route == currentRoute }
}
