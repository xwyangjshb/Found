package com.found.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.found.app.ui.screen.AddItemScreen
import com.found.app.ui.screen.HomeScreen
import com.found.app.ui.screen.ItemDetailScreen
import com.found.app.ui.screen.LocationManagementScreen
import com.found.app.ui.screen.SearchScreen
import com.found.app.ui.screen.TagManagementScreen

@Composable
fun FoundNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNavigateToAddItem = { navController.navigate("add_item") },
                onNavigateToSearch = { navController.navigate("search") },
                onNavigateToItemDetail = { itemId ->
                    navController.navigate("item_detail/$itemId")
                },
                onNavigateToTagManagement = { navController.navigate("tag_management") },
                onNavigateToLocationManagement = { navController.navigate("location_management") }
            )
        }
        
        composable("add_item") {
            AddItemScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onItemSaved = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("search") {
            SearchScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToItemDetail = { itemId ->
                    navController.navigate("item_detail/$itemId")
                }
            )
        }
        
        composable("item_detail/{itemId}") { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")?.toLongOrNull() ?: 0L
            ItemDetailScreen(
                itemId = itemId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { editItemId ->
                    navController.navigate("edit_item/$editItemId")
                }
            )
        }
        
        composable("edit_item/{itemId}") { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")?.toLongOrNull() ?: 0L
            // TODO: 创建编辑物品屏幕
            AddItemScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onItemSaved = {
                    navController.popBackStack()
                }
            )
        }

        composable("tag_management") {
            TagManagementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("location_management") {
            LocationManagementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}