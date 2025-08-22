package com.example.vitien.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.vitien.presentation.screens.AddBudgetsScreen
import com.example.vitien.presentation.screens.AddTransactionScreen
import com.example.vitien.presentation.screens.ChartScreen
import com.example.vitien.presentation.screens.EditBudgetsScreen
import com.example.vitien.presentation.screens.EditTransactionScreen
import com.example.vitien.presentation.screens.HomeScreen

import com.example.vitien.presentation.screens.LoginScreen
import com.example.vitien.presentation.screens.RegisterScreen
import com.example.vitien.presentation.screens.SettingScreen
import com.example.vitien.presentation.screens.SplashScreen
import com.example.vitien.presentation.screens.TransactionScreen
import com.example.vitien.presentation.viewmodels.DataViewModel

@Composable
fun AppNavigation(navController: NavHostController) {
    val dataViewModel: DataViewModel = viewModel()
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("home") { HomeScreen(navController,dataViewModel) }
        composable("transactions") { TransactionScreen(navController,dataViewModel) }
        composable("setting") { SettingScreen(navController,dataViewModel) }
        composable("chart") { ChartScreen(navController,dataViewModel) }
        composable("addTransaction") { AddTransactionScreen(navController) }
        composable("editTransaction/{transactionId}") { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId")
            EditTransactionScreen(navController, dataViewModel, transactionId!!)
        }
        composable("addBudgets") { AddBudgetsScreen(navController,dataViewModel) }
        composable("editBudgets/{budgetId}") { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getString("budgetId")
            EditBudgetsScreen(navController, dataViewModel, budgetId!!)
        }
    }
}