package com.smartlens.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.smartlens.presentation.screens.core.OnboardingScreen
import com.smartlens.presentation.screens.core.SplashScreen
import com.smartlens.presentation.screens.history.HistoryScreen
import com.smartlens.presentation.screens.home.HomeScreen
import com.smartlens.presentation.screens.result.ResultScreen
import com.smartlens.presentation.screens.scanner.ScannerScreen
import com.smartlens.presentation.screens.scanner.AnalysisScreen
import com.smartlens.presentation.screens.scanner.QrScannerScreen
import com.smartlens.presentation.screens.camera.CameraScreen
import com.smartlens.presentation.screens.camera.CapturedImageScreen
import com.smartlens.presentation.screens.profile.SettingsScreen
import com.smartlens.presentation.screens.auth.SignInScreen
import com.smartlens.presentation.screens.auth.SignUpScreen
import com.smartlens.presentation.screens.auth.ForgotPasswordScreen
import com.smartlens.data.camera.CameraManager
import android.net.Uri

@Composable
fun SmartLensNavGraph(
    navController: NavHostController,
    cameraManager: CameraManager,
    innerPadding: PaddingValues,
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.Splash.route
    ) {
        composable(AppRoutes.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(AppRoutes.Onboarding.route) {
                        popUpTo(AppRoutes.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToSignIn = {
                    navController.navigate(AppRoutes.SignIn.route) {
                        popUpTo(AppRoutes.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(AppRoutes.Home.route) {
                        popUpTo(AppRoutes.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(AppRoutes.SignIn.route) {
                        popUpTo(AppRoutes.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.SignIn.route) {
            SignInScreen(
                onNavigateToSignUp = { navController.navigate(AppRoutes.SignUp.route) },
                onNavigateToForgotPassword = { navController.navigate(AppRoutes.ForgotPassword.route) },
                onNavigateToHome = {
                    navController.navigate(AppRoutes.Home.route) {
                        popUpTo(AppRoutes.SignIn.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.SignUp.route) {
            SignUpScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(AppRoutes.Home.route) {
                        popUpTo(AppRoutes.SignIn.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.Home.route) {
            HomeScreen(
                onNavigateToScan = { navController.navigate(AppRoutes.ScanCamera.route) },
                onNavigateToScanner = { navController.navigate(AppRoutes.Scan.route) },
                onNavigateToQrScanner = { navController.navigate(AppRoutes.QrScanner.route) },
                onNavigateToHistory = { navController.navigate(AppRoutes.History.route) },
                onNavigateToProfile = { navController.navigate(AppRoutes.Settings.route) },
                onNavigateToResult = { scanId -> 
                    navController.navigate(AppRoutes.Result.createRoute(scanId)) 
                },
                paddingValues = innerPadding
            )
        }

        composable(AppRoutes.ScanCamera.route) {
            CameraScreen(
                onNavigateBack = { navController.popBackStack() },
                onImageCaptured = { uri ->
                    navController.navigate(AppRoutes.CapturedImage.createRoute(uri.toString()))
                },
                cameraManager = cameraManager
            )
        }

        composable(AppRoutes.CapturedImage.route) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("imageUri") ?: ""
            val imageUri = Uri.parse(java.net.URLDecoder.decode(encodedUri, "UTF-8"))
            CapturedImageScreen(
                imageUri = imageUri,
                onRetake = { navController.popBackStack() },
                onNavigateToResult = { scanId ->
                    navController.navigate(AppRoutes.Result.createRoute(scanId)) {
                        popUpTo(AppRoutes.ScanCamera.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AppRoutes.Scan.route,
            arguments = listOf(
                navArgument("content") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("type") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val content = backStackEntry.arguments?.getString("content")
            val type = backStackEntry.arguments?.getString("type")
            ScannerScreen(
                initialContent = content,
                initialType = type,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToScanCamera = { navController.navigate(AppRoutes.ScanCamera.route) },
                onNavigateToQrScanner = { navController.navigate(AppRoutes.QrScanner.route) },
                onNavigateToAnalysis = { navController.navigate(AppRoutes.Analysis.route) },
                onNavigateToResult = { scanId ->
                    navController.navigate(AppRoutes.Result.createRoute(scanId)) {
                        popUpTo(AppRoutes.Scan.route) { inclusive = true }
                    }
                },
                paddingValues = innerPadding
            )
        }

        composable(AppRoutes.QrScanner.route) {
            QrScannerScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToResult = { scanId ->
                    navController.navigate(AppRoutes.Result.createRoute(scanId)) {
                        popUpTo(AppRoutes.QrScanner.route) { inclusive = true }
                    }
                },
                cameraManager = cameraManager
            )
        }

        composable(AppRoutes.Analysis.route) {
            AnalysisScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToResult = { scanId ->
                    navController.navigate(AppRoutes.Result.createRoute(scanId)) {
                        popUpTo(AppRoutes.Scan.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.History.route) {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToResult = { scanId ->
                    navController.navigate(AppRoutes.Result.createRoute(scanId))
                },
                paddingValues = innerPadding
            )
        }

        composable(AppRoutes.Settings.route) {
            SettingsScreen(paddingValues = innerPadding)
        }

        composable(
            route = AppRoutes.Result.route,
            arguments = listOf(
                navArgument("scanId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val scanId = backStackEntry.arguments?.getLong("scanId") ?: -1L
            ResultScreen(
                scanId = scanId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(AppRoutes.Home.route) {
                        popUpTo(AppRoutes.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
