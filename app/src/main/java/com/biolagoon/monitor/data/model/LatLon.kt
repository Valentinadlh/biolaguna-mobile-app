package com.biolagoon.monitor.data.model

data class LatLon(val lat: Double, val lon: Double) {
    fun formatted(): String = "%.7f, %.7f".format(lat, lon)
}
