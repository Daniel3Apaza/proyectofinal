package com.dan.proyecto_final

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dan.proyecto_final.data.RetrofitClient
import com.dan.proyecto_final.screen.auth.RoleSelectionScreen
import com.dan.proyecto_final.screen.auth.ClientLoginScreen
import com.dan.proyecto_final.screen.auth.ClientRegisterScreen
import com.dan.proyecto_final.screen.auth.SplashScreen
import com.dan.proyecto_final.screen.auth.WalkerLoginScreen
import com.dan.proyecto_final.screen.auth.WalkerRegisterScreen
import com.dan.proyecto_final.screen.client.ClientHomeScreen
import com.dan.proyecto_final.screen.client.dueno.UserProfileScreen
import com.dan.proyecto_final.screen.client.pets.PetEditFormScreen
import com.dan.proyecto_final.screen.client.pets.PetFormScreen
import com.dan.proyecto_final.screen.client.pets.PetsListScreen
import com.dan.proyecto_final.screen.client.walks.ClientWalksScreen
import com.dan.proyecto_final.screen.client.walks.NewWalkScreen
import com.dan.proyecto_final.screen.client.walks.WalkDetailClientScreen
import com.dan.proyecto_final.screen.walker.WalkerHomeScreen
import com.dan.proyecto_final.screen.walker.walks.PaseadorProfileScreen
import com.dan.proyecto_final.screen.walker.walks.WalkerWalksScreen
import com.dan.proyecto_final.util.SessionManager
import com.dan.proyecto_final.vm.ClientPetsViewModel
import com.dan.proyecto_final.vm.WalkerWalksViewModel
import com.dan.proyecto_final.screen.walker.walks.WalkDetailWalkerScreen  // ✅ ESTE

@Composable
fun AppRoot() {
    val navController = rememberNavController()

    val context = LocalContext.current
    RetrofitClient.init(context)
    val sessionManager = remember { SessionManager(context) }

    val petsViewModel: ClientPetsViewModel = viewModel()
    val walkerWalksViewModel: WalkerWalksViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") { SplashScreen(navController = navController) }

        composable("role_selection") {
            RoleSelectionScreen(
                onClientSelected = { navController.navigate("client_login") },
                onWalkerSelected = { navController.navigate("walker_login") }
            )
        }

        // ---------------- WALKER AUTH ----------------

        composable("walker_register") {
            WalkerRegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("walker_login") {
                        popUpTo("walker_register") { inclusive = true }
                    }
                },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }

        composable("walker_login") {
            WalkerLoginScreen(
                onLoginSuccess = {
                    navController.navigate("walker_home") {
                        popUpTo("walker_login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("walker_register") }
            )
        }

        composable("walker_home") {
            WalkerHomeScreen(
                onNavigateToWalks = { navController.navigate("walker_walks") },
                onNavigateToProfile = { navController.navigate("perfilPaseador") },
                onLogout = {
                    sessionManager.clearSession()
                    navController.navigate("role_selection") {
                        popUpTo("walker_home") { inclusive = true }
                    }
                }
            )
        }

        composable("walker_walks") {
            WalkerWalksScreen(
                viewModel = walkerWalksViewModel,
                onBack = { navController.popBackStack() },
                onWalkClick = { id -> navController.navigate("walker_walk_detail/$id") },
                onOpenProfile = { navController.navigate("perfilPaseador") }
            )
        }

        composable(
            route = "walker_walk_detail/{walkId}",
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkDetailWalkerScreen(
                viewModel = walkerWalksViewModel,
                walkId = walkId,
                onBack = { navController.popBackStack() }
            )
        }

        composable("perfilPaseador") {
            PaseadorProfileScreen(onBack = { navController.popBackStack() })
        }

        // ---------------- CLIENT AUTH ----------------

        composable("client_login") {
            ClientLoginScreen(
                onLoginSuccess = {
                    navController.navigate("client_home") {
                        popUpTo("client_login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("client_register") }
            )
        }

        composable("client_register") {
            ClientRegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("client_login") {
                        popUpTo("client_register") { inclusive = true }
                    }
                },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }

        composable("client_home") {
            ClientHomeScreen(
                onNavigateToPets = { navController.navigate("pet_list") },
                onNavigateToWalks = { navController.navigate("client_walks") },
                onLogout = {
                    sessionManager.clearSession()
                    navController.navigate("role_selection") {
                        popUpTo("client_home") { inclusive = true }
                    }
                }
            )
        }

        // ---------------- CLIENT: PETS ----------------

        composable("pet_form") {
            PetFormScreen(
                viewModel = petsViewModel,
                onSaveSuccess = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable("pet_list") {
            PetsListScreen(
                viewModel = petsViewModel,
                onBack = { navController.popBackStack() },
                onAddPet = { navController.navigate("pet_form") },
                onOpenUserProfile = { navController.navigate("perfilUsuario") },
                onEditPet = { pet -> navController.navigate("pet_edit/${pet.id}") }
            )
        }

        composable(
            route = "pet_edit/{petId}",
            arguments = listOf(navArgument("petId") { type = NavType.IntType })
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getInt("petId") ?: 0
            PetEditFormScreen(
                viewModel = petsViewModel,
                petId = petId,
                onSaveSuccess = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable("perfilUsuario") {
            UserProfileScreen(onBack = { navController.popBackStack() })
        }

        // ---------------- CLIENT: WALKS ----------------

        composable("client_walks") {
            ClientWalksScreen(
                onBack = { navController.popBackStack() },
                onNewWalk = { navController.navigate("new_walk") },
                onWalkClick = { id -> navController.navigate("walk_detail/$id") }
            )
        }

        composable("new_walk") {
            NewWalkScreen(
                onBack = { navController.popBackStack() },
                onWalkCreated = { navController.popBackStack() }
            )
        }

        composable(
            route = "walk_detail/{walkId}",
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkDetailClientScreen(
                walkId = walkId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
