package com.koard.android.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.koard.android.R
import com.koard.android.ui.LoginScreen
import com.koard.android.ui.MainScreen
import com.koard.android.ui.SettingsScreen
import com.koard.android.ui.TransactionDetailsScreen
import com.koard.android.ui.TransactionHistoryScreen
import com.koard.android.ui.theme.BrandLogoMark
import com.koard.android.ui.theme.KoardDiffusedBackdrop
import com.koard.android.ui.theme.MaterialMotion
import com.koard.android.ui.theme.WhitelabelTheme
import com.koardlabs.merchant.sdk.KoardMerchantSdk

@Composable
fun KoardNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val isAuthenticated = KoardMerchantSdk.isInitialized() &&
        KoardMerchantSdk.getInstance().isAuthenticated

    NavHost(
        navController = navController,
        startDestination = if (isAuthenticated) NavigationRoutes.Tabs else NavigationRoutes.Login,
        modifier = modifier,
        enterTransition = {
            fadeIn(tween(300, easing = MaterialMotion.EmphasizedDecelerate)) +
                scaleIn(initialScale = 0.97f, animationSpec = tween(300, easing = MaterialMotion.EmphasizedDecelerate))
        },
        exitTransition = {
            fadeOut(tween(180, easing = MaterialMotion.EmphasizedAccelerate))
        },
    ) {
        composable<NavigationRoutes.Login> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(NavigationRoutes.Tabs) {
                        popUpTo(NavigationRoutes.Login) { inclusive = true }
                    }
                }
            )
        }

        composable<NavigationRoutes.Tabs> {
            TabsRoot(
                onLogout = {
                    navController.navigate(NavigationRoutes.Login) {
                        popUpTo(NavigationRoutes.Tabs) { inclusive = true }
                    }
                }
            )
        }

        composable<NavigationRoutes.TransactionDetails> { backStackEntry ->
            val transactionDetails = backStackEntry.toRoute<NavigationRoutes.TransactionDetails>()
            TransactionDetailsScreen(
                transactionId = transactionDetails.transactionId,
                onNavigateBack = navController::popBackStack
            )
        }
    }
}

private enum class HomeTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    History(
        R.string.tab_history,
        Icons.AutoMirrored.Filled.List,
        Icons.AutoMirrored.Outlined.List,
    ),
    Home(
        R.string.tab_home,
        Icons.Filled.Home,
        Icons.Outlined.Home,
    ),
    Settings(
        R.string.tab_settings,
        Icons.Filled.Settings,
        Icons.Outlined.Settings,
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabsRoot(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Home) }
    var selectedTransactionId by rememberSaveable { mutableStateOf<String?>(null) }

    KoardDiffusedBackdrop(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                if (selectedTransactionId == null) {
                    Column {
                        CenterAlignedTopAppBar(
                            title = {
                                BrandLogoMark(height = 20.dp)
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                        HorizontalDivider(color = WhitelabelTheme.colors.border)
                    }
                }
            },
            bottomBar = {
                Column {
                    HorizontalDivider(color = WhitelabelTheme.colors.border)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        tonalElevation = 0.dp,
                    ) {
                        HomeTab.entries.forEach { tab ->
                            val isSelected = selectedTransactionId == null && selectedTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    selectedTransactionId = null
                                    selectedTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                    unselectedIconColor = WhitelabelTheme.colors.textMuted,
                                    unselectedTextColor = WhitelabelTheme.colors.textMuted,
                                ),
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            val destinationKey: Any = selectedTransactionId ?: selectedTab
            AnimatedContent(
                targetState = destinationKey,
                transitionSpec = { MaterialMotion.tabTransition() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                label = "tab_content",
            ) { target ->
                when (target) {
                    is String -> TransactionDetailsScreen(
                        transactionId = target,
                        onNavigateBack = { selectedTransactionId = null },
                        modifier = Modifier.fillMaxSize()
                    )

                    HomeTab.History -> TransactionHistoryScreen(
                        modifier = Modifier.fillMaxSize(),
                        showBackButton = false,
                        onTransactionClick = { selectedTransactionId = it }
                    )

                    HomeTab.Home -> MainScreen(
                        modifier = Modifier.fillMaxSize(),
                    )

                    HomeTab.Settings -> SettingsScreen(
                        modifier = Modifier.fillMaxSize(),
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
