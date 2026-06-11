package com.biolagoon.monitor

import android.app.Application
import org.osmdroid.config.Configuration

class BioLagoonApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // OSMDroid requiere inicialización con userAgent para cumplir la política de tiles de OSM
        Configuration.getInstance().apply {
            load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
            userAgentValue = packageName
        }
    }
}
