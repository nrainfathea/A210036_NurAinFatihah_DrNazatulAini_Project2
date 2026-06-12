package com.example.a210036_nurainfatihah_drnazatulaini_project2.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel.PantryViewModel

@Composable
fun TheaPantryNav() {
    val navController = rememberNavController()
    val viewModel: PantryViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val hideBottomBar = currentRoute == "login"
            || currentRoute == "register"
            || currentRoute?.startsWith("camera/") == true

    Scaffold(
        bottomBar = {
            if (!hideBottomBar) BottomNav(navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login")    { LoginScreen(navController, viewModel) }
            composable("register") { RegisterScreen(navController, viewModel) }
            composable("home")     { TheaPantryHomeScreen(navController, viewModel) }
            composable("shopping") { ShoppingScreen(viewModel) }
            composable("profile")  { ProfileScreen(viewModel, navController) }

            composable("food_waste_analytics") {
                FoodWasteScreen(navController, viewModel)
            }

            // Phase 3: Community Recipes (Firestore + Spoonacular)
            composable("community_recipes") {
                CommunityRecipeScreen(navController, viewModel)
            }

            // Phase 3: Saved Recipes (Room local) + Smart Shopping
            composable("saved_recipes") {
                SavedRecipesScreen(navController, viewModel)
            }

            composable(
                route = "pantry_detail/{pantryName}",
                arguments = listOf(navArgument("pantryName") { type = NavType.StringType })
            ) { backStackEntry ->
                val pantryName = backStackEntry.arguments?.getString("pantryName") ?: ""
                PantryDetailScreen(pantryName, navController, viewModel)
            }

            // Phase 2: Camera barcode scan
            composable(
                route = "camera/{pantryName}",
                arguments = listOf(navArgument("pantryName") { type = NavType.StringType })
            ) { backStackEntry ->
                val pantryName = backStackEntry.arguments?.getString("pantryName") ?: ""
                CameraScreen(
                    pantryName = pantryName,
                    onClose = { navController.popBackStack() },
                    onItemScanned = { result ->
                        viewModel.addFoodItem(
                            pantryName = pantryName,
                            name2      = result.name,
                            cat        = pantryName,
                            date       = result.estimatedExpiry,
                            qty        = 1,
                            unit       = "piece"
                        )
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
fun BottomNav(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick  = { navController.navigate("home") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentRoute == "shopping",
            onClick  = { navController.navigate("shopping") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.Rounded.ShoppingCart, null) }, label = { Text("Shopping") }
        )
        NavigationBarItem(
            selected = currentRoute == "community_recipes",
            onClick  = { navController.navigate("community_recipes") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.Rounded.MenuBook, null) }, label = { Text("Recipes") }
        )
        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick  = { navController.navigate("profile") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.Rounded.Person, null) }, label = { Text("Profile") }
        )
    }
}