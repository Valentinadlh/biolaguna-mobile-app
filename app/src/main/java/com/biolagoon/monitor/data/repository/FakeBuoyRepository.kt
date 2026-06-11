package com.biolagoon.monitor.data.repository

import com.biolagoon.monitor.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.math.max
import kotlin.random.Random

class FakeBuoyRepository : BuoyRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _buoys = MutableStateFlow(seedBuoys())

    init {
        scope.launch {
            while (true) {
                delay(5_000L)
                _buoys.update { list -> list.map { it.oscillate() } }
            }
        }
    }

    override fun allBuoys(): Flow<List<Buoy>> = _buoys
    override fun ownedBuoys(): Flow<List<Buoy>> = _buoys.map { it.filter(Buoy::owned) }
    override fun favoriteBuoys(): Flow<List<Buoy>> = _buoys.map { it.filter(Buoy::favorite) }

    override suspend fun addBuoy(code: String): Result<Buoy> {
        val regex = Regex("^BIO-[A-Z0-9]{4}$")
        if (!code.matches(regex)) return Result.failure(IllegalArgumentException("Código inválido"))
        if (_buoys.value.any { it.id == code }) return Result.failure(IllegalStateException("Boya ya registrada"))

        val new = Buoy(
            id          = code,
            name        = "Boya $code",
            environment = "Laguna",
            location    = LatLon(-12.0464 + Random.nextDouble(-0.1, 0.1), -77.0428 + Random.nextDouble(-0.1, 0.1)),
            owned       = true,
            favorite    = false,
            latest      = randomReading(),
            status      = BuoyStatus.STABLE
        )
        _buoys.update { it + new }
        return Result.success(new)
    }

    override suspend fun toggleFavorite(buoyId: String) {
        _buoys.update { list ->
            list.map { if (it.id == buoyId) it.copy(favorite = !it.favorite) else it }
        }
    }

    override suspend fun getLatestReading(
        deviceId: String
    ): Buoy? {

        return _buoys.value.find {
            it.id == deviceId
        }
    }

    override suspend fun deleteBuoy(
        buoyId: String
    ) {
        _buoys.update { list ->
            list.filterNot {
                it.id == buoyId
            }
        }
    }

    // ── Seed de 6 boyas (2 owned, 4 públicas, 2 de ellas favoritas) ──────────
    private fun seedBuoys(): List<Buoy> = listOf(
        buoy("BIO-A1", "Lagoon-Alpha 01", "Bahía Biscayne, Miami",
            LatLon(25.7617, -80.1918), owned = true, favorite = false,
            temp = 24.5, ph = 8.1, turb = 7.4, o2 = 7.8),
        buoy("BIO-B2", "Estuary-South", "Delta del Paraná",
            LatLon(-33.9249, -59.0801), owned = true, favorite = false,
            temp = 27.2, ph = 7.8, turb = 12.8, o2 = 4.2),
        buoy("BIO-C3", "Crystal-Pier 04", "Golfo de México",
            LatLon(23.6345, -92.4564), owned = false, favorite = true,
            temp = 29.0, ph = 8.3, turb = 3.1, o2 = 8.9),
        buoy("BIO-D4", "Deep-Vent Explorer", "Mar Caribe",
            LatLon(17.9302, -76.8099), owned = false, favorite = true,
            temp = 28.8, ph = 8.0, turb = 5.2, o2 = 6.1),
        buoy("BIO-E5", "North Station N-12", "Laguna Norte",
            LatLon(10.4806, -66.9036), owned = false, favorite = false,
            temp = 26.3, ph = 7.5, turb = 9.7, o2 = 5.5),
        buoy("BIO-F6", "Reef-Guard 07", "Arrecife Barrera",
            LatLon(18.4655, -88.1964), owned = false, favorite = false,
            temp = 30.1, ph = 8.4, turb = 1.9, o2 = 9.2),
    )

    private fun buoy(
        id: String, name: String, env: String, loc: LatLon,
        owned: Boolean, favorite: Boolean,
        temp: Double, ph: Double, turb: Double, o2: Double
    ) = Buoy(
        id = id, name = name, environment = env, location = loc,
        owned = owned, favorite = favorite,
        latest = SensorReading(temp, ph, turb, o2, Clock.System.now()),
        status = o2.toStatus()
    )

    private fun Buoy.oscillate(): Buoy {
        val r = latest
        val newO2 = (r.inferredOxygenMgL + Random.nextDouble(-0.3, 0.3)).coerceIn(0.0, 14.0)
        val updated = r.copy(
            temperatureC      = (r.temperatureC + Random.nextDouble(-0.2, 0.2)).coerceIn(10.0, 40.0),
            pH                = (r.pH + Random.nextDouble(-0.05, 0.05)).coerceIn(0.0, 14.0),
            turbidityNtu      = max(0.0, r.turbidityNtu + Random.nextDouble(-0.5, 0.5)),
            inferredOxygenMgL = newO2,
            timestamp         = Clock.System.now()
        )
        return copy(latest = updated, status = newO2.toStatus())
    }

    private fun randomReading() = SensorReading(
        temperatureC      = Random.nextDouble(18.0, 32.0),
        pH                = Random.nextDouble(6.5, 9.0),
        turbidityNtu      = Random.nextDouble(1.0, 20.0),
        inferredOxygenMgL = Random.nextDouble(3.0, 12.0),
        timestamp         = Clock.System.now()
    )

    private fun Double.toStatus() = when {
        this < 4.0 -> BuoyStatus.CRITICAL
        this < 6.0 -> BuoyStatus.WARNING_LOW_O2
        else       -> BuoyStatus.STABLE
    }
}
