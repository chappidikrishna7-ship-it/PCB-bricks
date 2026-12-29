package com.example.pcbbricks.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.pcbbricks.ui.home.AdminHomePage
import com.example.pcbbricks.ui.home.HomeScreen
import com.example.pcbbricks.ui.login.AdminLoginScreen
import com.example.pcbbricks.ui.login.CustomerLoginScreen
import com.example.pcbbricks.ui.logo.LogoScreen
import com.example.pcbbricks.ui.pages.*

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "logo") {
        composable("logo") { LogoScreen(navController) }
        composable("customer_login") { CustomerLoginScreen(navController) }
        composable("signup") { com.example.pcbbricks.ui.signup.SignUpScreen(navController) }
        composable("admin_login") { AdminLoginScreen(navController) }
        composable("admin_home") { AdminHomePage(navController) }
        composable("add_product") { com.example.pcbbricks.ui.home.AddProductScreen(navController) }

        composable(
            route = "home/{isAdmin}",
            arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })
        ) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            HomeScreen(navController, isAdmin)
        }
        composable("home") {
            HomeScreen(navController, isAdmin = false)
        }

        // All product routes now correctly accept and pass the 'isAdmin' argument
        composable("cement_bricks/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            CementBricksScreen(navController, isAdmin)
        }
        composable("zigzag_bricks/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            ZigZagBricksScreen(navController, isAdmin)
        }
        composable("circle_manhole_cover/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            CircleManholeCoverScreen(navController, isAdmin)
        }
        composable("cement_ring/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            CementRingScreen(navController, isAdmin)
        }
        composable("transport_1_5_units/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            Transport1_5UnitsScreen(navController, isAdmin)
        }
        composable("transport_2_units/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            Transport2UnitsScreen(navController, isAdmin)
        }
        composable("survey_poles/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            SurveyPolesScreen(navController, isAdmin)
        }
        composable("cement_sheets/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            CementSheetsScreen(navController, isAdmin)
        }
        composable("steel_rods/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            SteelRodsScreen(navController, isAdmin)
        }
        composable("cement_bags/{isAdmin}", arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            CementBagsScreen(navController, isAdmin)
        }

        composable("orders") { OrdersScreen(navController) }
        composable("orders_admin") { OrdersAdminScreen(navController) }
        composable("admin_profile") { AdminProfileScreen(navController) }
        composable("customer_profile") { CustomerProfileScreen(navController) }
        composable("cart") { CartCustomerScreen(navController) }
        composable(
            "buy_now/{productId}/{productName}/{productPrice}/{loadingCharge}/{transportUnder}/{transportAbove}",
            arguments = listOf(
                navArgument("productId") { type = NavType.StringType },
                navArgument("productName") { type = NavType.StringType },
                navArgument("productPrice") { type = NavType.StringType },
                navArgument("loadingCharge") { type = NavType.StringType },
                navArgument("transportUnder") { type = NavType.StringType },
                navArgument("transportAbove") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            val productName = backStackEntry.arguments?.getString("productName") ?: ""
            val productPrice = backStackEntry.arguments?.getString("productPrice") ?: "25"
            val loadingCharge = backStackEntry.arguments?.getString("loadingCharge") ?: "1.50"
            val transportUnder = backStackEntry.arguments?.getString("transportUnder") ?: "70.0"
            val transportAbove = backStackEntry.arguments?.getString("transportAbove") ?: "120.0"
            com.example.pcbbricks.ui.pages.BuyNowScreen(navController, productId, productName, productPrice, loadingCharge, transportUnder, transportAbove)
        }
        composable("cart_admin") { CartAdminScreen(navController) }
        composable("admin_settings") { AdminSettingsScreen(navController) }
        composable("customer_settings") { CustomerSettingsScreen(navController) }
        composable("payment_details") { PaymentDetailsScreen(navController) }
        composable("payment_qr_code") { PaymentQRCodeScreen(navController) }
        composable(
            "all_categories/{isAdmin}",
            arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })
        ) { backStackEntry ->
            AllCategoriesScreen(navController, backStackEntry.arguments?.getBoolean("isAdmin") ?: false)
        }
        composable("all_categories") { AllCategoriesScreen(navController, isAdmin = false) }
        composable("order_status") { OrderStatusScreen(navController) }
        composable(
            "admin_order_status/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            AdminOrderStatusScreen(navController, orderId)
        }
        composable("admin_order_status") { AdminOrderStatusScreen(navController) } // Keep legacy route for generic view
        composable("admin_stock") { AdminStockScreen(navController) }
        composable("admin_transport") { AdminTransportScreen(navController) }
        composable("admin_feedbacks") { AdminFeedbacksScreen(navController) }
        composable("admin_payment") { AdminPaymentScreen(navController) }
        composable("admin_location") { AdminLocationScreen(navController) }
        composable("about_us") { AboutUsScreen(navController) }
        composable("privacy_policy") { PrivacyPolicyScreen(navController) }
        composable("terms_conditions") { TermsConditionsScreen(navController) }
        composable("admin_edit_profile") { AdminEditProfileScreen(navController) }
        composable(
            "admin_edit_product/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            AdminEditProductScreen(navController = navController, productId = backStackEntry.arguments?.getString("productId"))
        }
        composable("customer_edit_profile") { CustomerEditProfileScreen(navController) }
        composable(
            "product_detail/{productId}/{isAdmin}",
            arguments = listOf(
                navArgument("productId") { type = NavType.StringType },
                navArgument("isAdmin") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            ProductDetailScreen(navController, productId, isAdmin)
        }

        composable(
            "category_products/{categoryId}/{categoryName}/{isAdmin}",
            arguments = listOf(
                navArgument("categoryId") { type = NavType.StringType },
                navArgument("categoryName") { type = NavType.StringType },
                navArgument("isAdmin") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: false
            CategoryProductsScreen(navController, categoryId, categoryName, isAdmin)
        }

        composable("subscription") { SubscriptionScreen(navController) }
    }
}



