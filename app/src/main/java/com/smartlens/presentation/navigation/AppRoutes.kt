package com.smartlens.presentation.navigation

sealed class AppRoutes(val route: String) {
    data object Splash : AppRoutes("splash")
    data object Onboarding : AppRoutes("onboarding")
    data object SignIn : AppRoutes("sign_in")
    data object SignUp : AppRoutes("sign_up")
    data object ForgotPassword : AppRoutes("forgot_password")
    data object Home : AppRoutes("home")
    data object Scan : AppRoutes("scan?content={content}&type={type}") {
        fun createRoute(content: String? = null, type: String? = null): String {
            val base = "scan"
            val params = mutableListOf<String>()
            content?.let { params.add("content=${java.net.URLEncoder.encode(it, "UTF-8")}") }
            type?.let { params.add("type=$it") }
            return if (params.isEmpty()) base else "$base?${params.joinToString("&")}"
        }
    }
    data object Analysis : AppRoutes("analysis")
    data object Result : AppRoutes("result/{scanId}") {
        fun createRoute(scanId: Long) = "result/$scanId"
    }
    data object History : AppRoutes("history")
    data object Settings : AppRoutes("settings")
    
    // Auxiliary routes
    data object QrScanner : AppRoutes("qr_scanner")
    data object ScanCamera : AppRoutes("scan_camera")
    data object CapturedImage : AppRoutes("captured_image/{imageUri}") {
        fun createRoute(imageUri: String) = "captured_image/${java.net.URLEncoder.encode(imageUri, "UTF-8")}"
    }
}
