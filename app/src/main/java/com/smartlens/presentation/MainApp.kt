package com.smartlens.presentation

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smartlens.core.common.SharedContent
import com.smartlens.data.camera.CameraManager
import com.smartlens.presentation.components.SmartLensBottomBar
import com.smartlens.presentation.navigation.AppRoutes
import com.smartlens.presentation.navigation.SmartLensNavGraph
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.domain.repository.AuthRepository
import com.smartlens.domain.models.AuthState
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class MainViewModel @Inject constructor(
    val authRepository: AuthRepository
) : ViewModel()

@Composable
fun MainApp(
    cameraManager: CameraManager,
    sharedContent: SharedContent? = null,
    onSharedContentConsumed: () -> Unit = {},
    viewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val authState by viewModel.authRepository.authState.collectAsState(initial = AuthState.Idle)

    LaunchedEffect(authState) {
        if (authState is AuthState.Unauthenticated) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != AppRoutes.SignIn.route && 
                currentRoute != AppRoutes.SignUp.route && 
                currentRoute != AppRoutes.ForgotPassword.route &&
                currentRoute != AppRoutes.Splash.route &&
                currentRoute != AppRoutes.Onboarding.route) {
                navController.navigate(AppRoutes.SignIn.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    LaunchedEffect(sharedContent) {
        sharedContent?.let {
            navController.navigate(AppRoutes.Scan.createRoute(it.content, it.type))
            onSharedContentConsumed()
        }
    }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Define which routes should show the bottom bar
    val showBottomBar = when (currentRoute) {
        AppRoutes.Home.route,
        AppRoutes.Scan.route,
        AppRoutes.ScanCamera.route,
        AppRoutes.History.route,
        AppRoutes.Settings.route,
        -> true
        else -> false
    }

    SmartLensTheme {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    SmartLensBottomBar(
                        currentRoute = currentRoute,
                        onNavigateToHome = {
                            navController.navigate(AppRoutes.Home.route) {
                                popUpTo(AppRoutes.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToScan = {
                            navController.navigate(AppRoutes.ScanCamera.route) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToHistory = {
                            navController.navigate(AppRoutes.History.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToSettings = {
                            navController.navigate(AppRoutes.Settings.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            SmartLensNavGraph(
                navController = navController,
                cameraManager = cameraManager,
                innerPadding = innerPadding
            )
        }
    }
}
