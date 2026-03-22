package com.fidelia.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fidelia.ui.auth.LoginScreen
import com.fidelia.ui.customer.home.HomeCustomerScreen
import com.fidelia.ui.customer.promotions.PromotionsScreen
import com.fidelia.ui.customer.qr.QRScreen
import com.fidelia.ui.customer.redeem.RedeemQRScreen
import com.fidelia.ui.customer.rewards.RewardsScreen
import com.fidelia.ui.owner.dashboard.OwnerDashboardScreen
import com.fidelia.ui.owner.history.HistoryScreen
import com.fidelia.ui.owner.promotion.CreatePromotionScreen
import com.fidelia.ui.owner.scan.ScanQRScreen
import com.fidelia.ui.owner.scan.ScanResultScreen
import com.fidelia.ui.theme.Brand500

// ── Bottom Nav items ─────────────────────────────────────────────

private data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String
)

// Solo las rutas sin parámetros van en el bottom nav
private val customerNavRoutes = setOf(
    Screen.CustomerHome.route,
    Screen.CustomerQR.route,
    Screen.CustomerPromotions.route
)

private val customerNavItems = listOf(
    BottomNavItem("Negocios", Icons.Default.Home,       Screen.CustomerHome.route),
    BottomNavItem("Mi QR",    Icons.Default.QrCode,     Screen.CustomerQR.route),
    BottomNavItem("Promos",   Icons.Default.LocalOffer, Screen.CustomerPromotions.route)
)

private val ownerNavRoutes = setOf(
    Screen.OwnerDashboard.route,
    Screen.OwnerScan.route,
    Screen.OwnerHistory.route,
    Screen.OwnerCreatePromotion.route
)

private val ownerNavItems = listOf(
    BottomNavItem("Dashboard", Icons.Default.BarChart,      Screen.OwnerDashboard.route),
    BottomNavItem("Escanear",  Icons.Default.QrCodeScanner, Screen.OwnerScan.route),
    BottomNavItem("Historial", Icons.Default.History,       Screen.OwnerHistory.route),
    BottomNavItem("Promo",     Icons.Default.Add,           Screen.OwnerCreatePromotion.route)
)

// ── Composable raíz ───────────────────────────────────────────────

@Composable
fun AppNavigation(startDestination: String = Screen.Login.route) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val showCustomerBar = currentRoute in customerNavRoutes
    val showOwnerBar    = currentRoute in ownerNavRoutes

    Scaffold(
        bottomBar = {
            when {
                showCustomerBar -> FideliaBottomBar(navController, customerNavItems)
                showOwnerBar    -> FideliaBottomBar(navController, ownerNavItems)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(innerPadding),
            enterTransition  = { fadeIn(tween(250)) + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(250)) },
            exitTransition   = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(250)) },
            popExitTransition  = { fadeOut(tween(200)) + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(250)) }
        ) {
            // ── Auth ──────────────────────────────────────────────
            composable(Screen.Login.route) {
                LoginScreen(
                    onCustomerLogin = { navController.navigateSingleTop(Screen.CustomerHome.route) },
                    onOwnerLogin    = { navController.navigateSingleTop(Screen.OwnerDashboard.route) }
                )
            }

            // ── Customer ──────────────────────────────────────────
            composable(Screen.CustomerHome.route) {
                HomeCustomerScreen(
                    onBusinessClick = { businessId ->
                        navController.navigate(Screen.CustomerRewards.createRoute(businessId))
                    }
                )
            }
            composable(Screen.CustomerQR.route) { QRScreen() }
            composable(Screen.CustomerPromotions.route) { PromotionsScreen() }
            composable(
                route = Screen.CustomerRewards.route,
                arguments = listOf(navArgument("businessId") { type = NavType.StringType })
            ) { back ->
                val businessId = back.arguments?.getString("businessId") ?: ""
                RewardsScreen(
                    businessId = businessId,
                    onRedeem   = { navController.navigate(Screen.CustomerRedeem.createRoute(businessId)) },
                    onBack     = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.CustomerRedeem.route,
                arguments = listOf(navArgument("businessId") { type = NavType.StringType })
            ) { back ->
                val businessId = back.arguments?.getString("businessId") ?: ""
                RedeemQRScreen(businessId = businessId, onBack = { navController.popBackStack() })
            }

            // ── Owner ─────────────────────────────────────────────
            composable(Screen.OwnerDashboard.route)      { OwnerDashboardScreen() }
            composable(Screen.OwnerHistory.route)         { HistoryScreen() }
            composable(Screen.OwnerCreatePromotion.route) { CreatePromotionScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.OwnerScan.route) {
                ScanQRScreen(onResult = { navController.navigate(Screen.OwnerScanResult.route) })
            }
            composable(Screen.OwnerScanResult.route) {
                ScanResultScreen(
                    onScanAgain = { navController.popBackStack() },
                    onBack      = { navController.navigateSingleTop(Screen.OwnerDashboard.route) }
                )
            }
        }
    }
}

@Composable
private fun FideliaBottomBar(navController: NavHostController, items: List<BottomNavItem>) {
    val backStack by navController.currentBackStackEntryAsState()
    NavigationBar {
        items.forEach { item ->
            val selected = backStack?.destination?.hierarchy?.any { it.route == item.route } == true
            NavigationBarItem(
                selected = selected,
                onClick  = { navController.navigateSingleTop(item.route) },
                icon     = { Icon(item.icon, contentDescription = item.label) },
                label    = { Text(item.label) },
                colors   = NavigationBarItemDefaults.colors(indicatorColor = Brand500.copy(alpha = 0.15f))
            )
        }
    }
}

private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
