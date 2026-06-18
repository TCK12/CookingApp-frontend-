package phoebe.tck.cookingapp

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import phoebe.tck.cookingapp.view.screens.GroceryListScreen
import phoebe.tck.cookingapp.view.screens.HomeScreen
import phoebe.tck.cookingapp.view.screens.LoginScreen
import phoebe.tck.cookingapp.view.screens.ProfileScreen
import phoebe.tck.cookingapp.view.screens.RecipeDetailScreen

enum class AppRoute(val title: String) {
    Home("Trang chủ"),
    Fridge("Tủ lạnh"),
    MenuPlan("Lên thực đơn"),
    Grocery("Giỏ đi chợ"),
    Collection("Bộ sưu tập"),
    Profile("Hồ sơ cá nhân"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookingAppShell() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var currentRoute by remember { mutableStateOf(AppRoute.Home) }

    ModalNavigationDrawer(
        drawerState =  drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Cooking App", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
                HorizontalDivider()

                Spacer(modifier = Modifier.height(8.dp))

                AppRoute.values().forEach { route ->
                    NavigationDrawerItem(
                        label = { Text(route.title) },
                        selected = currentRoute == route,
                        onClick = {
                            currentRoute = route
                            navController.navigate(route.name) {
                                popUpTo(AppRoute.Home.name) {saveState = true}
                                launchSingleTop = true
                                restoreState = true
                            }
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {Text(currentRoute.title)},
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() }}) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = AppRoute.Home.name,
                modifier = Modifier.padding(innerPadding))
            {
                // Ui trang Home
                composable(AppRoute.Home.name) {
                    HomeScreen(
                        onRecipeClick = { recipeId ->
                            navController.navigate("recipe_detail/$recipeId")
                        }
                    )
                }

                // UI chi tiết công thức
                composable("recipe_detail/{recipeId}") { backStackEntry ->
                    val recipeId = backStackEntry.arguments?.getString("recipeId")
                    RecipeDetailScreen(
                        recipeId = recipeId,
                        onBackClick = { navController.popBackStack() })
                }

                // UI giỏ đi chợ
                composable(AppRoute.Grocery.name) {
                    GroceryListScreen()
                }

                // UI đăng nhập
                composable(route = "Login") {
                    LoginScreen {
                        navController.navigate(AppRoute.Home.name) {
                            popUpTo("Login") { inclusive = true }
                        }
                    }
                }

                composable(AppRoute.Profile.name) {
                    ProfileScreen {
                        navController.navigate("Login") {
                            popUpTo(0)
                        }
                    }
                }

                composable(AppRoute.Fridge.name) { Text("Giao diện Tủ lạnh", Modifier.padding(16.dp)) }
                composable(AppRoute.MenuPlan.name) { Text("Giao diện Lên thực đơn", Modifier.padding(16.dp)) }

                composable(AppRoute.Collection.name) { Text("Giao diện Bộ sưu tập", Modifier.padding(16.dp)) }
            }
        }
    }
}