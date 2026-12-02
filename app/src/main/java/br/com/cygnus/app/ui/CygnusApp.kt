package br.com.cygnus.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import br.com.cygnus.app.data.CygnusRepository
import br.com.cygnus.app.ui.navigation.BottomNavBar
import br.com.cygnus.app.ui.screens.*
import br.com.cygnus.app.ui.viewmodel.AuthViewModel

@Composable
fun CygnusApp() {
    val repository = remember { CygnusRepository() }
    val navController = rememberNavController()
    val bookstores = repository.getBookstores()

    val authViewModel: AuthViewModel = viewModel()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    val currentRoute =
        navController.currentBackStackEntryAsState().value?.destination?.route

    val mainRoutes = listOf("home", "search", "bookstores")

    val showBottomBar = currentRoute in mainRoutes

    val showProfileIcon = authUiState.isLoggedIn &&
            currentRoute in mainRoutes

    Scaffold(
        topBar = {
            if (showProfileIcon) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(48.dp)
                        .padding(end = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            navController.navigate("profile") {
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Meu perfil",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController)
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = if (authUiState.isLoggedIn) "home" else "login",
            modifier = Modifier.padding(padding)
        ) {

            composable("login") {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onRegisterClick = {
                        navController.navigate("register")
                    }
                )
            }

            composable("register") {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onLoginClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable("home") {
                HomeScreen(bookstores)
            }

            composable("search") {
                SearchScreen(
                    onBookClick = { bookId ->
                        navController.navigate("book/$bookId")
                    }
                )
            }

            composable("bookstores") {
                BookstoresScreen(bookstores)
            }

            composable("profile") {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("home") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = "book/{bookId}",
                arguments = listOf(
                    navArgument("bookId") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->

                val id = entry.arguments?.getString("bookId").orEmpty()

                BookDetailScreen(
                    bookId = id,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

