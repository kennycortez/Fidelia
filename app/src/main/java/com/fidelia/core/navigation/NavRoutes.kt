package com.fidelia.core.navigation

sealed class Screen(val route: String) {
    // ── Auth ──────────────────────────────────────────────────────
    data object Login : Screen("login")

    // ── Customer ──────────────────────────────────────────────────
    data object CustomerHome : Screen("customer_home")
    data object CustomerQR : Screen("customer_qr")
    data object CustomerPromotions : Screen("customer_promotions")
    data object CustomerRewards : Screen("customer_rewards/{businessId}") {
        fun createRoute(businessId: String) = "customer_rewards/$businessId"
    }
    data object CustomerRedeem : Screen("customer_redeem/{businessId}") {
        fun createRoute(businessId: String) = "customer_redeem/$businessId"
    }

    // ── Owner ─────────────────────────────────────────────────────
    data object OwnerDashboard : Screen("owner_dashboard")
    data object OwnerScan : Screen("owner_scan")
    data object OwnerScanResult : Screen("owner_scan_result")
    data object OwnerCreatePromotion : Screen("owner_create_promotion")
    data object OwnerHistory : Screen("owner_history")
}

