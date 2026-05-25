package com.dualframe.pro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dualframe.pro.features.gallery.GalleryScreen
import com.dualframe.pro.features.onboarding.OnboardingScreen
import com.dualframe.pro.features.onboarding.OnboardingViewModel
import com.dualframe.pro.features.paywall.PaywallScreen
import com.dualframe.pro.features.permissions.PermissionsScreen
import com.dualframe.pro.features.recorder.RecorderScreen
import com.dualframe.pro.features.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Permissions : Screen("permissions")
    object Recorder : Screen("recorder")
    object Gallery : Screen("gallery")
    object Settings : Screen("settings")
    object Paywall : Screen("paywall")
}

@Composable
fun DualFrameNavGraph(
    navController: NavHostController = rememberNavController(),
    onboardingViewModel: OnboardingViewModel = hiltViewModel(),
) {
    val onboardingDone by onboardingViewModel.onboardingDone.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (onboardingDone) Screen.Recorder.route else Screen.Onboarding.route,
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Screen.Permissions.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Permissions.route) {
            PermissionsScreen(
                onPermissionsGranted = {
                    navController.navigate(Screen.Recorder.route) {
                        popUpTo(Screen.Permissions.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Recorder.route) {
            RecorderScreen(
                onNavigateToGallery = { navController.navigate(Screen.Gallery.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToPaywall = { navController.navigate(Screen.Paywall.route) },
            )
        }
        composable(Screen.Gallery.route) {
            GalleryScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPaywall = { navController.navigate(Screen.Paywall.route) },
            )
        }
        composable(Screen.Paywall.route) {
            PaywallScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
