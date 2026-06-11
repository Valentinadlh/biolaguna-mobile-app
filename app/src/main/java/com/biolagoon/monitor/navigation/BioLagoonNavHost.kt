package com.biolagoon.monitor.navigation

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.biolagoon.monitor.data.di.ServiceLocator
import com.biolagoon.monitor.ui.screens.addbuoy.AddBuoyScreen
import com.biolagoon.monitor.ui.screens.addbuoy.AddBuoyViewModel
import com.biolagoon.monitor.ui.screens.chat.ChatScreen
import com.biolagoon.monitor.ui.screens.chat.ChatViewModel
import com.biolagoon.monitor.ui.screens.map.MapScreen
import com.biolagoon.monitor.ui.screens.map.MapViewModel
import com.biolagoon.monitor.ui.screens.mybuoys.MyBuoysScreen
import com.biolagoon.monitor.ui.screens.mybuoys.MyBuoysViewModel

private val enterTransition =
    fadeIn(tween(durationMillis = 200, easing = FastOutSlowInEasing)) +
    scaleIn(tween(durationMillis = 200, easing = FastOutSlowInEasing), initialScale = 0.96f)
private val exitTransition =
    fadeOut(tween(durationMillis = 80, easing = FastOutLinearInEasing)) +
    scaleOut(tween(durationMillis = 80, easing = FastOutLinearInEasing), targetScale = 1.02f)

@Composable
fun BioLagoonNavHost() {
    val navController    = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute     = currentBackStack?.destination?.route

    val currentDestination: Destination = when (currentRoute) {
        Destination.Chat.route    -> Destination.Chat
        Destination.AddBuoy.route -> Destination.AddBuoy
        Destination.MyBuoys.route -> Destination.MyBuoys
        else                      -> Destination.Map
    }

    val onNavigate: (Destination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState    = true
        }
    }

    // Hoisted here so MyBuoysScreen can call focusOnBuoy before navigating to Map
    val mapVm: MapViewModel = viewModel { MapViewModel(ServiceLocator.buoyRepository) }

    NavHost(
        navController       = navController,
        startDestination    = Destination.Map.route,
        enterTransition     = { enterTransition },
        exitTransition      = { exitTransition },
        popEnterTransition  = { enterTransition },
        popExitTransition   = { exitTransition }
    ) {
        composable(Destination.Map.route) {
            MapScreen(mapVm, onNavigate, currentDestination)
        }

        composable(Destination.Chat.route) {
            val vm: ChatViewModel = viewModel {
                ChatViewModel(ServiceLocator.chatRepository, ServiceLocator.buoyRepository)
            }
            ChatScreen(vm, onNavigate, currentDestination)
        }

        composable(Destination.AddBuoy.route) {
            val vm: AddBuoyViewModel = viewModel { AddBuoyViewModel(ServiceLocator.buoyRepository) }
            AddBuoyScreen(vm, onNavigate, currentDestination)
        }

        composable(Destination.MyBuoys.route) {
            val vm: MyBuoysViewModel = viewModel { MyBuoysViewModel(ServiceLocator.buoyRepository) }
            MyBuoysScreen(
                viewModel          = vm,
                onNavigate         = onNavigate,
                currentDestination = currentDestination,
                onViewOnMap        = { buoyId ->
                    mapVm.focusOnBuoy(buoyId)
                    onNavigate(Destination.Map)
                }
            )
        }
    }
}
