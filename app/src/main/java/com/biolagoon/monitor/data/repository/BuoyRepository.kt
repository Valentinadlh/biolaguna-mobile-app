package com.biolagoon.monitor.data.repository

import com.biolagoon.monitor.data.model.Buoy
import kotlinx.coroutines.flow.Flow

interface BuoyRepository {

    fun allBuoys(): Flow<List<Buoy>>

    fun ownedBuoys(): Flow<List<Buoy>>

    fun favoriteBuoys(): Flow<List<Buoy>>

    suspend fun addBuoy(
        code: String
    ): Result<Buoy>

    suspend fun deleteBuoy(buoyId: String)

    suspend fun toggleFavorite(
        buoyId: String
    )

    suspend fun getLatestReading(
        deviceId: String
    ): Buoy?
}