package com.example.fisibonanza.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fisibonanza.R
import com.example.fisibonanza.screens.AddTransactionScreen
import com.example.fisibonanza.screens.DashboardScreen
import com.example.fisibonanza.screens.LoginScreen
import com.example.fisibonanza.screens.ProgressScreen
import com.example.fisibonanza.screens.RegisterScreen
import com.example.fisibonanza.screens.TransactionsScreen

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        BottomNavItem("Dashboard", Routes.Dashboard, R.drawable.icon_home),  // Crea estos íconos en drawable
        BottomNavItem("Movimientos", Routes.Transactions, R.drawable.icon_list),
        BottomNavItem("Progreso", Routes.Progress, R.drawable.icon_chart)
    )

    Scaffold(
        bottomBar = {
            if (currentDestination?.route in listOf(Routes.Dashboard, Routes.Transactions, Routes.Progress)) {
                NavigationBar {
                    items.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route }
                        NavigationBarItem(
                            icon = { Icon(ImageVector.vectorResource(item.iconRes), contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Login,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Login) {
                LoginScreen(navController = navController)
            }
            composable(Routes.Register) {
                RegisterScreen(navController = navController)
            }
            composable(Routes.Dashboard) {
                DashboardScreen(navController = navController)
            }
            composable(Routes.Transactions) {
                TransactionsScreen(navController = navController)
            }
            composable(Routes.Progress) {
                ProgressScreen()
            }
            composable(Routes.AddTransaction) {
                AddTransactionScreen(navController = navController)
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val iconRes: Int
)