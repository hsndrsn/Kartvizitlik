package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.home.HomeScreen
import com.example.ui.add.AddScreen
import com.example.ui.detail.DetailScreen
import com.example.ui.summary.SummaryScreen
import com.example.ui.edit.EditScreen
import com.example.ui.login.LoginScreen

import androidx.navigation.navArgument
import androidx.navigation.NavType

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = "login"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "home?search={search}",
            arguments = listOf(navArgument("search") { 
                defaultValue = ""
                type = NavType.StringType 
            })
        ) { backStackEntry ->
            val search = backStackEntry.arguments?.getString("search") ?: ""
            HomeScreen(
                initialSearch = search,
                onAddClick = { navController.navigate("add") },
                onCardClick = { cardId -> navController.navigate("detail/$cardId") },
                onSummaryClick = { navController.navigate("summary") },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable("summary") {
            SummaryScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("add") {
            AddScreen(
                onBack = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }
        composable("detail/{cardId}") { backStackEntry ->
            val cardId = backStackEntry.arguments?.getString("cardId")
            if (cardId != null) {
                DetailScreen(
                    cardId = cardId,
                    onBack = { navController.popBackStack() },
                    onEditClick = { navController.navigate("edit/$cardId") },
                    onSearch = { query ->
                        navController.navigate("home?search=${android.net.Uri.encode(query)}") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }
        composable("edit/{cardId}") { backStackEntry ->
            val cardId = backStackEntry.arguments?.getString("cardId")
            if (cardId != null) {
                EditScreen(
                    cardId = cardId,
                    onBack = { navController.popBackStack() },
                    onSaveSuccess = { navController.popBackStack() }
                )
            }
        }
    }
}
