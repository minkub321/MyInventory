package com.pattarapoon.myinventory.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

enum class InventoryScreen {
    Home,
    Entry,
    Edit
}

@Composable
fun InventoryApp(
    navController: NavHostController = rememberNavController()
) {
    val viewModel: InventoryViewModel = viewModel(factory = InventoryViewModel.Factory)

    NavHost(
        navController = navController,
        startDestination = InventoryScreen.Home.name
    ) {
        composable(route = InventoryScreen.Home.name) {
            HomeScreen(
                onNavigateToProductEntry = {
                    viewModel.updateUiState(ProductDetails()) // Reset form
                    navController.navigate(InventoryScreen.Entry.name)
                },
                onNavigateToProductUpdate = { product ->
                    viewModel.setProduct(product)
                    navController.navigate(InventoryScreen.Edit.name)
                },
                viewModel = viewModel
            )
        }
        composable(route = InventoryScreen.Entry.name) {
            ProductEntryScreen(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() },
                viewModel = viewModel
            )
        }
        composable(route = InventoryScreen.Edit.name) {
            ProductEditScreen(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() },
                viewModel = viewModel
            )
        }
    }
}
