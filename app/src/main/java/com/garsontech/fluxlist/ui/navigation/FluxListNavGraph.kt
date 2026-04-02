package com.garsontech.fluxlist.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.garsontech.fluxlist.ui.auth.SignInScreen
import com.garsontech.fluxlist.ui.createlist.CreateListSheet
import com.garsontech.fluxlist.ui.editlist.EditListSheet
import com.garsontech.fluxlist.ui.favorites.FavoritesListScreen
import com.garsontech.fluxlist.ui.friends.AddPersonScreen
import com.garsontech.fluxlist.ui.friends.FriendsListScreen
import com.garsontech.fluxlist.ui.home.HomeScreen
import com.garsontech.fluxlist.ui.listdetail.ListDetailScreen
import com.garsontech.fluxlist.ui.listsoverview.ListsOverviewScreen
import com.garsontech.fluxlist.ui.paywall.PaywallScreen
import com.garsontech.fluxlist.ui.profile.ProfileScreen
import com.garsontech.fluxlist.ui.projects.ProjectsListScreen
import com.garsontech.fluxlist.ui.splash.SplashScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FluxListNavGraph() {
    val navController = rememberNavController()
    var showCreateListSheet by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showCreateListSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCreateListSheet = false },
            sheetState = bottomSheetState
        ) {
            CreateListSheet(
                onDismiss = { showCreateListSheet = false }
            )
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash,
        modifier = Modifier.fillMaxSize()
    ) {
        composable<Screen.Splash> {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home) {
                        popUpTo(Screen.Splash) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Home> {
            HomeScreen(
                onNavigateToListDetail = { listId ->
                    navController.navigate(Screen.ListDetail(listId))
                },
                onNavigateToCreateList = { showCreateListSheet = true },
                onNavigateToProfile = { navController.navigate(Screen.Profile) },
                onNavigateToListsOverview = { navController.navigate(Screen.ListsOverview) },
                onNavigateToProjects = { navController.navigate(Screen.ProjectsList) },
                onNavigateToFavorites = { navController.navigate(Screen.FavoritesList) },
                onNavigateToPaywall = { navController.navigate(Screen.Paywall) }
            )
        }

        composable<Screen.ListDetail> {
            ListDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditList = { listId ->
                    navController.navigate(Screen.EditList(listId))
                }
            )
        }

        composable<Screen.EditList> {
            val editSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { navController.popBackStack() },
                sheetState = editSheetState
            ) {
                EditListSheet(
                    onDismiss = { navController.popBackStack() }
                )
            }
        }

        composable<Screen.Profile> {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSignIn = { navController.navigate(Screen.SignIn()) },
                onAccountDeleted = {
                    navController.navigate(Screen.Home) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.ProjectsList> {
            ProjectsListScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.FavoritesList> {
            FavoritesListScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.ListsOverview> {
            ListsOverviewScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToList = { listId ->
                    navController.navigate(Screen.ListDetail(listId))
                }
            )
        }

        composable<Screen.FriendsList> {
            FriendsListScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddPerson = { navController.navigate(Screen.AddPerson) }
            )
        }

        composable<Screen.AddPerson> {
            AddPersonScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Screen.Paywall> {
            PaywallScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignIn(startInCreateMode = true)) {
                        popUpTo(Screen.Paywall) { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.SignIn> {
            SignInScreen(
                onSignInSuccess = {
                    navController.navigate(Screen.Home) {
                        popUpTo(Screen.Home) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
