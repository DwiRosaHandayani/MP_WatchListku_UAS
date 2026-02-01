package com.example.firebase

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firebase.data.GoogleAuthUiClient
import com.example.firebase.presentation.sign_in.SignInScreen
import com.example.firebase.presentation.sign_in.SignInViewModel
import com.example.firebase.presentation.splash.SplashScreen
import com.example.firebase.presentation.watchlist.AddEditWatchListScreen
import com.example.firebase.presentation.watchlist.DetailWatchListScreen
import com.example.firebase.presentation.watchlist.WatchListScreen
import com.example.firebase.presentation.watchlist.WatchListViewModel
import com.example.firebase.ui.theme.FirebaseTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(context = this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FirebaseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val watchListViewModel = viewModel<WatchListViewModel>()

                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {

                        // ========== SPLASH ==========
                        composable("splash") {
                            val isUserSignedIn = googleAuthUiClient.getSignedInUser() != null  // ✅ Cek apakah user sudah login

                            SplashScreen(
                                isUserSignedIn = isUserSignedIn,  // ✅ Tambahkan parameter ini
                                onNavigateToSignIn = {
                                    navController.navigate("sign_in") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                },
                                onNavigateToHome = {
                                    navController.navigate("watchlist_home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // ========== SIGN IN ==========
                        composable("sign_in") {
                            val signInViewModel = viewModel<SignInViewModel>()
                            val state by signInViewModel.state.collectAsStateWithLifecycle()

                            // kalau sudah login, langsung ke home
                            LaunchedEffect(Unit) {
                                if (googleAuthUiClient.getSignedInUser() != null) {
                                    navController.navigate("watchlist_home") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                }
                            }

                            // Handle sign in success
                            LaunchedEffect(state.isSignInSuccessful) {
                                if (state.isSignInSuccessful) {
                                    Toast.makeText(
                                        applicationContext,
                                        "Sign in successful",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    navController.navigate("watchlist_home") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                    signInViewModel.resetState()
                                }
                            }

                            SignInScreen(
                                state = state,
                                onSignInClick = {
                                    lifecycleScope.launch {
                                        val result = googleAuthUiClient.signIn()
                                        signInViewModel.onSignInResult(result)
                                    }
                                }
                            )
                        }

                        // ========== WATCHLIST HOME ==========
                        composable("watchlist_home") {
                            val userData = googleAuthUiClient.getSignedInUser()

                            // kalau null, balik ke sign_in biar gak crash
                            if (userData == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate("sign_in") {
                                        popUpTo("watchlist_home") { inclusive = true }
                                    }
                                }
                                return@composable
                            }

                            WatchListScreen(
                                userData = userData,
                                viewModel = watchListViewModel,
                                onSignOut = {
                                    lifecycleScope.launch {
                                        googleAuthUiClient.signOut()
                                        Toast.makeText(
                                            applicationContext,
                                            "Signed out",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        navController.navigate("sign_in") {
                                            popUpTo("watchlist_home") { inclusive = true }
                                        }
                                    }
                                },
                                onNavigateToAdd = {
                                    navController.navigate("add_watchlist")
                                },
                                onNavigateToDetail = { watchListId ->
                                    navController.navigate("detail_watchlist/$watchListId")
                                }
                            )
                        }

                        // ========== ADD WATCHLIST ==========
                        composable("add_watchlist") {
                            val userData = googleAuthUiClient.getSignedInUser()

                            if (userData == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate("sign_in") {
                                        popUpTo("add_watchlist") { inclusive = true }
                                    }
                                }
                                return@composable
                            }

                            AddEditWatchListScreen(
                                watchList = null,
                                onSave = { title, type, status, rating, notes ->
                                    watchListViewModel.addWatchList(
                                        userData.userId, title, type, status, rating, notes
                                    )
                                    Toast.makeText(applicationContext, "WatchList added!", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // ========== DETAIL WATCHLIST ==========
                        composable(
                            route = "detail_watchlist/{watchListId}",
                            arguments = listOf(navArgument("watchListId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val watchListId = backStackEntry.arguments?.getString("watchListId").orEmpty()
                            val userData = googleAuthUiClient.getSignedInUser()

                            if (userData == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate("sign_in") {
                                        popUpTo("watchlist_home") { inclusive = true }
                                    }
                                }
                                return@composable
                            }

                            val watchList = watchListViewModel.getWatchListById(watchListId)
                            if (watchList == null) {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                                return@composable
                            }

                            DetailWatchListScreen(
                                watchList = watchList,
                                onEdit = { navController.navigate("edit_watchlist/$watchListId") },
                                onDelete = {
                                    watchListViewModel.deleteWatchList(userData.userId, watchListId)
                                    Toast.makeText(applicationContext, "WatchList deleted", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() },
                                onUpdateStatus = { newStatus ->
                                    watchListViewModel.updateStatus(userData.userId, watchListId, newStatus)
                                    Toast.makeText(applicationContext, "Status updated!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        // ========== EDIT WATCHLIST ==========
                        composable(
                            route = "edit_watchlist/{watchListId}",
                            arguments = listOf(navArgument("watchListId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val watchListId = backStackEntry.arguments?.getString("watchListId").orEmpty()
                            val userData = googleAuthUiClient.getSignedInUser()

                            if (userData == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate("sign_in") {
                                        popUpTo("watchlist_home") { inclusive = true }
                                    }
                                }
                                return@composable
                            }

                            val watchList = watchListViewModel.getWatchListById(watchListId)
                            if (watchList == null) {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                                return@composable
                            }

                            AddEditWatchListScreen(
                                watchList = watchList,
                                onSave = { title, type, status, rating, notes ->
                                    watchListViewModel.updateWatchList(
                                        userData.userId, watchListId, title, type, status, rating, notes
                                    )
                                    Toast.makeText(applicationContext, "WatchList updated!", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
