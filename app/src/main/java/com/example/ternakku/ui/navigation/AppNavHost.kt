package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.DetailScreen
import com.example.ternakku.ui.screen.FormScreen
import com.example.ternakku.ui.screen.HomeScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Detail : Screen("detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail/$hewanId"
    }
    data object AddHewan : Screen("form")
    data object EditHewan : Screen("form/{hewanId}") {
        fun createRoute(hewanId: Int) = "form/$hewanId"
    }
}

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (authViewModel.uiState.value.isLoggedIn) Screen.Home.route else Screen.Login.route
    }

    val navigateToLoginClearStack: () -> Unit = {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.Detail.createRoute(id))
                },
                onNavigateToAdd = {
                    navController.navigate(Screen.AddHewan.route)
                },
                onLogoutToLogin = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailScreen(
                hewanId = hewanId,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditHewan.createRoute(id))
                },
                onLogoutToLogin = navigateToLoginClearStack
            )
        }

        composable(Screen.AddHewan.route) {
            FormScreen(
                hewanId = null,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogoutToLogin = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            FormScreen(
                hewanId = hewanId,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogoutToLogin = navigateToLoginClearStack
            )
        }
    }
}