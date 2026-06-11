package com.biolagoon.monitor.navigation

sealed class Destination(val route: String) {
    data object Map     : Destination("map")
    data object Chat    : Destination("chat")
    data object AddBuoy : Destination("add_buoy")
    data object MyBuoys : Destination("my_buoys")
}
