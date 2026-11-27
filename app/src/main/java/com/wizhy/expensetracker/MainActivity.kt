package com.wizhy.expensetracker

import android.os.Bundle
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.WizhyErrorBanner
import com.wizhy.expensetracker.ui.navigation.WizhyDestination
import com.wizhy.expensetracker.ui.screens.add_edit.AddEditTransactionScreen
import com.wizhy.expensetracker.ui.screens.add_edit.AddEditTransactionViewModel
import com.wizhy.expensetracker.ui.screens.applock.AppLockScreen
import com.wizhy.expensetracker.ui.screens.budget.BudgetScreen
import com.wizhy.expensetracker.ui.screens.budget.BudgetViewModel
import com.wizhy.expensetracker.ui.screens.dashboard.DashboardScreen
import com.wizhy.expensetracker.ui.screens.dashboard.DashboardViewModel
import com.wizhy.expensetracker.ui.screens.export_backup.ExportBackupScreen
import com.wizhy.expensetracker.ui.screens.onboarding.OnboardingScreen
import com.wizhy.expensetracker.ui.screens.recurring.RecurringScreen
import com.wizhy.expensetracker.ui.screens.settings.AboutPrivacyScreen
import com.wizhy.expensetracker.ui.screens.settings.AccountsScreen
import com.wizhy.expensetracker.ui.screens.settings.AppLockSettingsScreen
import com.wizhy.expensetracker.ui.screens.settings.CategoriesScreen
import com.wizhy.expensetracker.ui.screens.settings.CurrencySettingsScreen
import com.wizhy.expensetracker.ui.screens.settings.SettingsScreen
import com.wizhy.expensetracker.ui.screens.statistics.StatisticsScreen
import com.wizhy.expensetracker.ui.screens.statistics.StatisticsViewModel
import com.wizhy.expensetracker.ui.screens.transactions.TransactionDetailScreen
import com.wizhy.expensetracker.ui.screens.transactions.TransactionDetailViewModel
import com.wizhy.expensetracker.ui.screens.transactions.TransactionsScreen
import com.wizhy.expensetracker.ui.screens.transactions.TransactionsViewModel
import com.wizhy.expensetracker.ui.theme.ThemeMode
import com.wizhy.expensetracker.ui.theme.WizhyExpenseTheme
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as WizhyApplication).container

        setContent {
            val prefs by container.preferencesRepository.preferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            val errorMessage by container.errorHandler.errorMessage
                .collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            var isUnlocked by rememberSaveable { mutableStateOf(false) }

            WizhyExpenseTheme(themeMode = prefs.themeMode) {
                when {
                    prefs.appLockEnabled && !isUnlocked -> {
                        AppLockScreen(
                            pinHash = prefs.pinHash,
                            pinSalt = prefs.pinSalt,
                            biometricEnabled = prefs.biometricEnabled,
                            onUnlocked = { isUnlocked = true },
                        )
                    }
                    !prefs.onboardingCompleted -> {
                        OnboardingScreen(
                            container = container,
                            onCompleted = { isUnlocked = true },
                        )
                    }
                    else -> {
                        WizhyAppShell(
                            container = container,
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
    }
}

@Composable
private fun WizhyAppShell(
    container: AppContainer,
    preferences: UserPreferences,
    errorMessage: String?,
    onDismissError: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isPrimaryTab = WizhyDestination.bottomNavItems.any { it.route == currentRoute }
    val showFab = currentRoute == WizhyDestination.HOME.route ||
        currentRoute == WizhyDestination.TRANSACTIONS.route
    val colors = WizhyTheme.colors

    Scaffold(
        containerColor = colors.backgroundPrimary,
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(WizhyDestination.addTransactionRoute()) },
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add Transaction",
                    )
                }
            }
        },
        bottomBar = {
            if (isPrimaryTab) {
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
                    val vm: DashboardViewModel = viewModel(
                        factory = DashboardViewModel.Factory(
                            container.accountRepository,
                            container.categoryRepository,
                            container.transactionRepository,
                            container.budgetRepository,
                            container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    DashboardScreen(
                        uiState = state,
                        onSelectPeriod = vm::selectPeriod,
                        onSelectCustomRange = vm::setCustomRange,
                        onQuickAddTransaction = { type ->
                            navController.navigate(WizhyDestination.addTransactionRoute(type))
                        },
                        onTransactionClick = { txId ->
                            navController.navigate(WizhyDestination.detailTransactionRoute(txId))
                        },
                        onViewAllTransactions = {
                            navController.navigate(WizhyDestination.TRANSACTIONS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }

                composable(WizhyDestination.TRANSACTIONS.route) {
                    val vm: TransactionsViewModel = viewModel(
                        factory = TransactionsViewModel.Factory(
                            container.accountRepository,
                            container.categoryRepository,
                            container.transactionRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    TransactionsScreen(
                        uiState = state,
                        onQueryChange = vm::setQuery,
                        onTypeSelected = vm::setType,
                        onAccountSelected = vm::setAccount,
                        onCategorySelected = vm::setCategory,
                        onSortSelected = vm::setSortOrder,
                        onClearFilters = vm::clearFilters,
                        onTransactionClick = { txId ->
                            navController.navigate(WizhyDestination.detailTransactionRoute(txId))
                        },
                        onAddTransactionClick = {
                            navController.navigate(WizhyDestination.addTransactionRoute())
                        },
                    )
                }

                composable(WizhyDestination.STATISTICS.route) {
                    val vm: StatisticsViewModel = viewModel(
                        factory = StatisticsViewModel.Factory(
                            container.transactionRepository,
                            container.categoryRepository,
                            container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    StatisticsScreen(uiState = state)
                }

                composable(WizhyDestination.BUDGET.route) {
                    val vm: BudgetViewModel = viewModel(
                        factory = BudgetViewModel.Factory(
                            container.budgetRepository,
                            container.categoryRepository,
                            container.transactionRepository,
                            container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    BudgetScreen(
                        uiState = state,
                        onCreateBudget = vm::createBudget,
                        onDeleteBudget = vm::deleteBudget,
                        onDismissError = vm::clearError,
                    )
                }

                composable(WizhyDestination.SETTINGS.route) {
                    val scope = rememberCoroutineScope()
                    SettingsScreen(
                        preferences = preferences,
                        onThemeModeSelected = onThemeModeSelected,
                        onOpenAccounts = { navController.navigate(WizhyDestination.ACCOUNTS_ROUTE) },
                        onOpenCategories = { navController.navigate(WizhyDestination.CATEGORIES_ROUTE) },
                        onOpenCurrency = { navController.navigate(WizhyDestination.CURRENCY_SETTINGS_ROUTE) },
                        onOpenRecurring = { navController.navigate(WizhyDestination.RECURRING_ROUTE) },
                        onOpenExportBackup = { navController.navigate(WizhyDestination.EXPORT_BACKUP_ROUTE) },
                        onOpenAppLock = { navController.navigate(WizhyDestination.APP_LOCK_SETTINGS_ROUTE) },
                        onOpenAboutPrivacy = { navController.navigate(WizhyDestination.ABOUT_PRIVACY_ROUTE) },
                        onDeleteAllData = {
                            scope.launch {
                                container.backupRepository.deleteAllUserData()
                                container.preferencesRepository.clearAllPreferences()
                            }
                        },
                    )
                }

                composable(WizhyDestination.ACCOUNTS_ROUTE) {
                    AccountsScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.CATEGORIES_ROUTE) {
                    CategoriesScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.CURRENCY_SETTINGS_ROUTE) {
                    val scope = rememberCoroutineScope()
                    CurrencySettingsScreen(
                        currentCurrencyCode = preferences.defaultCurrencyCode,
                        onSelectCurrency = { code ->
                            scope.launch { container.preferencesRepository.setDefaultCurrency(code) }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.APP_LOCK_SETTINGS_ROUTE) {
                    val scope = rememberCoroutineScope()
                    AppLockSettingsScreen(
                        preferences = preferences,
                        onSetPinLock = { pin, bio ->
                            scope.launch { container.preferencesRepository.setPinLock(pin, bio) }
                        },
                        onToggleBiometric = { enabled ->
                            scope.launch { container.preferencesRepository.setBiometricEnabled(enabled) }
                        },
                        onDisableAppLock = {
                            scope.launch { container.preferencesRepository.disableAppLock() }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.ABOUT_PRIVACY_ROUTE) {
                    AboutPrivacyScreen(
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.RECURRING_ROUTE) {
                    RecurringScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.EXPORT_BACKUP_ROUTE) {
                    ExportBackupScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = WizhyDestination.ADD_TRANSACTION_ROUTE,
                    arguments = listOf(
                        navArgument("type") {
                            type = NavType.StringType
                            defaultValue = TransactionType.EXPENSE.name
                        },
                    ),
                ) { entry ->
                    val typeArg = entry.arguments?.getString("type")
                    val initialType = runCatching { TransactionType.valueOf(typeArg ?: "") }
                        .getOrDefault(TransactionType.EXPENSE)
                    val vm: AddEditTransactionViewModel = viewModel(
                        factory = AddEditTransactionViewModel.Factory(
                            editingTransactionId = null,
                            initialType = initialType,
                            accountRepository = container.accountRepository,
                            categoryRepository = container.categoryRepository,
                            transactionRepository = container.transactionRepository,
                            preferencesRepository = container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    AddEditTransactionScreen(
                        uiState = state,
                        onTypeChange = vm::setType,
                        onAmountChange = vm::setAmount,
                        onAccountSelect = vm::setAccount,
                        onDestinationAccountSelect = vm::setDestinationAccount,
                        onCategorySelect = vm::setCategory,
                        onDescriptionChange = vm::setDescription,
                        onNotesChange = vm::setNotes,
                        onTagsChange = vm::setTags,
                        onDateChange = vm::setDate,
                        onCreateQuickAccount = vm::createQuickAccount,
                        onSave = vm::save,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = WizhyDestination.EDIT_TRANSACTION_ROUTE,
                    arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
                ) { entry ->
                    val txId = entry.arguments?.getLong("transactionId") ?: 0L
                    val vm: AddEditTransactionViewModel = viewModel(
                        factory = AddEditTransactionViewModel.Factory(
                            editingTransactionId = txId,
                            initialType = TransactionType.EXPENSE,
                            accountRepository = container.accountRepository,
                            categoryRepository = container.categoryRepository,
                            transactionRepository = container.transactionRepository,
                            preferencesRepository = container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    AddEditTransactionScreen(
                        uiState = state,
                        onTypeChange = vm::setType,
                        onAmountChange = vm::setAmount,
                        onAccountSelect = vm::setAccount,
                        onDestinationAccountSelect = vm::setDestinationAccount,
                        onCategorySelect = vm::setCategory,
                        onDescriptionChange = vm::setDescription,
                        onNotesChange = vm::setNotes,
                        onTagsChange = vm::setTags,
                        onDateChange = vm::setDate,
                        onCreateQuickAccount = vm::createQuickAccount,
                        onSave = vm::save,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = WizhyDestination.DETAIL_TRANSACTION_ROUTE,
                    arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
                ) { entry ->
                    val txId = entry.arguments?.getLong("transactionId") ?: 0L
                    val vm: TransactionDetailViewModel = viewModel(
                        factory = TransactionDetailViewModel.Factory(
                            transactionId = txId,
                            transactionRepository = container.transactionRepository,
                            accountRepository = container.accountRepository,
                            categoryRepository = container.categoryRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    TransactionDetailScreen(
                        uiState = state,
                        onEdit = { id ->
                            navController.navigate(WizhyDestination.editTransactionRoute(id))
                        },
                        onDelete = vm::delete,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
