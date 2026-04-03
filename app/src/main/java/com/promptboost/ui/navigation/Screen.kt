package com.promptboost.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Chat : Screen("chat")
    data object Output : Screen("output/{promptId}") {
        fun createRoute(promptId: String) = "output/$promptId"
    }
    data object History : Screen("history")
    data object Settings : Screen("settings")
}
