package com.biolagoon.monitor.data.remote

import android.util.Log
import com.biolagoon.monitor.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseProvider {

    val client by lazy {
        createSupabaseClient(

            supabaseUrl =
                BuildConfig.SUPABASE_URL,

            supabaseKey =
                BuildConfig.SUPABASE_ANON_KEY

        ) {

            install(Postgrest)
        }
    }
}