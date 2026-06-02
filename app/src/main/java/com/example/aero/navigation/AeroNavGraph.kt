package com.example.aero.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.aero.auth.ui.LoginRoute
import com.example.aero.auth.ui.RegisterRoute
import com.example.aero.auth.viewmodel.AuthViewModel
import com.example.aero.boardingpass.ui.BoardingPassRoute
import com.example.aero.checkin.ui.BaggageSpecialRequestsRoute
import com.example.aero.checkin.ui.DetailsReviewRoute
import com.example.aero.checkin.ui.PassportScanRoute
import com.example.aero.checkin.ui.SeatSelectionRoute
import com.example.aero.core.ui.LoadingView
import com.example.aero.flight.ui.CheckInHubRoute
import com.example.aero.flight.ui.FlightLookupRoute

@Composable
fun AeroNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()

    val currentUserId by authViewModel.currentUserId.collectAsState()
    val authReady by authViewModel.authReady.collectAsState()

    if (!authReady) {
        LoadingView()
        return
    }

    // Determine start destination once based on auth state
    val startDestination = if (currentUserId == null) {
        AeroDestination.Login.route
    } else {
        AeroDestination.Lookup.route
    }

    // Only navigate if auth state changes, not on every recomposition
    LaunchedEffect(authReady, currentUserId) {
        if (!authReady) return@LaunchedEffect
        
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        val isAuthRoute = currentRoute == AeroDestination.Login.route ||
            currentRoute == AeroDestination.Register.route

        if (currentUserId == null && currentRoute != null && !isAuthRoute) {
            navController.navigate(AeroDestination.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        } else if (currentUserId != null && isAuthRoute) {
            navController.navigate(AeroDestination.Lookup.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(
            AeroDestination.Login.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            LoginRoute(
                viewModel = authViewModel,
                onCreateAccount = { navController.navigate(AeroDestination.Register.route) }
            )
        }

        composable(
            AeroDestination.Register.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            RegisterRoute(
                viewModel = authViewModel,
                onSignIn = {
                    if (!navController.popBackStack()) {
                        navController.navigate(AeroDestination.Login.route)
                    }
                }
            )
        }

        composable(
            AeroDestination.Lookup.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            FlightLookupRoute(
                onLogout = { authViewModel.logout() },
                onFlightFound = { bookingReference ->
                    navController.navigate(AeroDestination.Hub.createRoute(bookingReference))
                }
            )
        }

        composable(
            AeroDestination.Hub.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) { entry ->
            CheckInHubRoute(
                bookingReference = entry.requireReference(),
                onStartCheckIn = { navController.navigate(AeroDestination.Passport.createRoute(entry.requireReference())) },
                onBoardingPass = { navController.navigate(AeroDestination.Boarding.createRoute(entry.requireReference())) }
            )
        }

        composable(
            AeroDestination.Passport.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) { entry ->
            val ref = entry.requireReference()
            PassportScanRoute(
                bookingReference = ref,
                onContinue = { navController.navigate(AeroDestination.Details.createRoute(ref)) }
            )
        }

        composable(
            AeroDestination.Details.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) { entry ->
            val ref = entry.requireReference()
            DetailsReviewRoute(
                bookingReference = ref,
                onContinue = { navController.navigate(AeroDestination.Seat.createRoute(ref)) }
            )
        }

        composable(
            AeroDestination.Seat.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) { entry ->
            val ref = entry.requireReference()
            SeatSelectionRoute(
                bookingReference = ref,
                onContinue = { navController.navigate(AeroDestination.Baggage.createRoute(ref)) }
            )
        }

        composable(
            AeroDestination.Baggage.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) { entry ->
            val ref = entry.requireReference()
            BaggageSpecialRequestsRoute(
                bookingReference = ref,
                onComplete = {
                    navController.navigate(AeroDestination.Boarding.createRoute(ref)) {
                        popUpTo(AeroDestination.Hub.createRoute(ref)) { inclusive = false }
                    }
                }
            )
        }

        composable(
            AeroDestination.Boarding.route,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) { entry ->
            BoardingPassRoute(bookingReference = entry.requireReference())
        }
    }
}

private fun NavBackStackEntry.requireReference(): String =
    arguments?.getString("bookingReference").orEmpty()
