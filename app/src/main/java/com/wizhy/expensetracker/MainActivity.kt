package com.wizhy.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.ui.components.WizhyErrorBanner
import com.wizhy.expensetracker.ui.navigation.WizhyDestination
import com.wizhy.expensetracker.ui.screens.AddTransactionShellScreen
import com.wizhy.expensetracker.ui.screens.BudgetShellScreen
import com.wizhy.expensetracker.ui.screens.HomeShellScreen
import com.wizhy.expensetracker.ui.screens.SettingsShellScreen
import com.wizhy.expensetracker.ui.screens.StatisticsShellScreen
import com.wizhy.expensetracker.ui.screens.TransactionsShellScreen
import com.wizhy.expensetracker.ui.theme.ThemeMode
import com.wizhy.expensetracker.ui.theme.WizhyExpenseTheme
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as WizhyApplication).container

        setContent {
            val prefs by container.preferencesRepository.preferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            val errorMessage by container.errorHandler.errorMessage
                .collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()

            WizhyExpenseTheme(themeMode = prefs.themeMode) {
                WizhyAppShell(
                    preferences = prefs,
                    errorMessage = errorMessage,
                    onDismissError = container.errorHandler::clearError,
                    onThemeModeSelected = { mode ->
                        scope.launch {
                            runCatching { container.preferencesRepository.setThemeMode(mode) }
                                .onFailure { container.errorHandler.reportError("Unable to save theme preference.") }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun WizhyAppShell(
    preferences: UserPreferences,
    errorMessage: String?,
    onDismissError: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != WizhyDestination.ADD_TRANSACTION_ROUTE
    val showFab = currentRoute == WizhyDestination.HOME.route ||
        currentRoute == WizhyDestination.TRANSACTIONS.route
    val colors = WizhyTheme.colors

    Scaffold(
        containerColor = colors.backgroundPrimary,
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(WizhyDestination.ADD_TRANSACTION_ROUTE) },
                    containerColor = colors.accentPrimary,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add Transaction",
                    )
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = colors.surfaceCard) {
                    WizhyDestination.bottomNavItems.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.accentPrimary,
                                selectedTextColor = colors.accentPrimary,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary,
                                indicatorColor = colors.accentGlow,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (errorMessage != null) {
                WizhyErrorBanner(
                    message = errorMessage,
                    onDismiss = onDismissError,
                    modifier = Modifier.padding(
                        horizontal = WizhySpacing.lg,
                        vertical = WizhySpacing.sm,
                    ),
                )
            }
            NavHost(
                navController = navController,
                startDestination = WizhyDestination.HOME.route,
                modifier = Modifier.weight(1f),
            ) {
                composable(WizhyDestination.HOME.route) {
                    HomeShellScreen(
                        currencyCode = preferences.defaultCurrencyCode,
                        onAddTransactionClick = {
                            navController.navigate(WizhyDestination.ADD_TRANSACTION_ROUTE)
                        },
                    )
                }
                composable(WizhyDestination.TRANSACTIONS.route) {
                    TransactionsShellScreen(
                        onAddTransactionClick = {
                            navController.navigate(WizhyDestination.ADD_TRANSACTION_ROUTE)
                        },
                    )
                }
                composable(WizhyDestination.STATISTICS.route) {
                    StatisticsShellScreen()
                }
                composable(WizhyDestination.BUDGET.route) {
                    BudgetShellScreen()
                }
                composable(WizhyDestination.SETTINGS.route) {
                    SettingsShellScreen(
                        currentThemeMode = preferences.themeMode,
                        currencyCode = preferences.defaultCurrencyCode,
                        onThemeModeSelected = onThemeModeSelected,
                    )
                }
                composable(WizhyDestination.ADD_TRANSACTION_ROUTE) {
                    AddTransactionShellScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
