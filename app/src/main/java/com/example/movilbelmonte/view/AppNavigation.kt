package com.example.movilbelmonte.view

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.movilbelmonte.viewmodel.AdminViewModel
import com.example.movilbelmonte.viewmodel.AuthViewModel
import com.example.movilbelmonte.viewmodel.ConductorViewModel
import com.example.movilbelmonte.viewmodel.SolicitanteViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    solicitanteViewModel: SolicitanteViewModel,
    conductorViewModel: ConductorViewModel,
    adminViewModel: AdminViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val sesion = authState.sesionActual

    LaunchedEffect(sesion) {
        val destino = when (sesion?.rolNombre?.uppercase()) {
            "SOLICITANTE" -> "solicitante"
            "CONDUCTOR" -> "conductor"
            "ADMINISTRADOR" -> "admin"
            else -> "auth"
        }

        if (navController.currentDestination?.route != destino) {
            navController.navigate(destino) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "auth",
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable("auth") {
            AuthScreen(authViewModel = authViewModel)
        }

        composable("solicitante") {
            if (sesion != null) {
                SolicitanteScreen(
                    solicitanteId = sesion.id,
                    nombreUsuario = sesion.nombre,
                    solicitanteViewModel = solicitanteViewModel,
                    onCerrarSesion = { authViewModel.cerrarSesion() }
                )
            }
        }

        composable("conductor") {
            if (sesion != null) {
                ConductorScreen(
                    conductorId = sesion.id,
                    nombreUsuario = sesion.nombre,
                    conductorViewModel = conductorViewModel,
                    onCerrarSesion = { authViewModel.cerrarSesion() }
                )
            }
        }

        composable("admin") {
            if (sesion != null) {
                AdminScreen(
                    adminId = sesion.id,
                    nombreUsuario = sesion.nombre,
                    adminViewModel = adminViewModel,
                    onCerrarSesion = { authViewModel.cerrarSesion() }
                )
            }
        }
    }
}