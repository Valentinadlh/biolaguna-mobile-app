package com.biolagoon.monitor.ui.screens.map.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.biolagoon.monitor.data.model.Buoy
import com.biolagoon.monitor.data.model.BuoyStatus
import com.biolagoon.monitor.data.model.LatLon
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun OsmMapView(
    buoys: List<Buoy>,
    onBuoyClick: (Buoy) -> Unit,
    modifier: Modifier = Modifier,
    focusLocation: LatLon? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    // One drawable per status (created once)
    val markerCache = remember(context) {
        BuoyStatus.entries.associateWith {
            markerDrawable(it, context)
        }
    }

    // Tracks the last rendered visual state to avoid full marker rebuilds on sensor-only updates
    val markerGuard = remember {
        object {
            var lastBuoys: List<Buoy>? = null
        }
    }

    // Avoid repeated auto-fit
    val fitGuard = remember {
        object {
            var lastFitHash: Int? = null
        }
    }

    val currentOnBuoyClick by rememberUpdatedState(onBuoyClick)

    LaunchedEffect(focusLocation) {
        focusLocation?.let { loc ->
            mapViewRef?.controller?.animateTo(
                GeoPoint(loc.lat, loc.lon),
                15.0,
                900L
            )
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {
            MapView(it).also { mv ->
                mapViewRef = mv
                mv.setTileSource(TileSourceFactory.MAPNIK)
                mv.setMultiTouchControls(true)
                mv.setBuiltInZoomControls(false)
                mv.controller.setZoom(4.5)
                mv.controller.setCenter(GeoPoint(8.0, -78.0))
            }
        },
        update = { mapView ->
            mapViewRef = mapView

            // Only rebuild markers when position or status changes — skip sensor-reading updates
            val sameVisuals = markerGuard.lastBuoys?.let { last ->
                last.size == buoys.size &&
                last.zip(buoys).all { (a, b) ->
                    a.id == b.id &&
                    a.status == b.status &&
                    a.location == b.location
                }
            } ?: false

            if (sameVisuals) return@AndroidView

            markerGuard.lastBuoys = buoys

            mapView.overlays.removeAll { it is Marker }

            buoys.forEach { buoy ->
                val marker = Marker(mapView).apply {
                    position = GeoPoint(buoy.location.lat, buoy.location.lon)
                    title = buoy.name
                    snippet = "${buoy.id} — ${buoy.status.label()}"
                    icon = markerCache[buoy.status]
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    setInfoWindow(null)
                    setOnMarkerClickListener { _, _ ->
                        currentOnBuoyClick(buoy)
                        true
                    }
                }
                mapView.overlays.add(marker)
            }

            if (buoys.isNotEmpty()) {
                // Hash only on position to avoid re-fitting on status changes
                val fitHash = buoys.map { Triple(it.id, it.location.lat, it.location.lon) }.hashCode()

                if (fitGuard.lastFitHash != fitHash) {
                    fitGuard.lastFitHash = fitHash

                    if (buoys.size == 1) {
                        val buoy = buoys.first()
                        mapView.controller.animateTo(
                            GeoPoint(buoy.location.lat, buoy.location.lon),
                            15.0,
                            1000L
                        )
                    } else {
                        val lats = buoys.map { it.location.lat }
                        val lons = buoys.map { it.location.lon }
                        val boundingBox = BoundingBox(
                            lats.max(), lons.max(), lats.min(), lons.min()
                        )
                        val paddingPx = 220
                        mapView.post {
                            mapView.zoomToBoundingBox(boundingBox, true, paddingPx)
                        }
                    }
                }
            }

            mapView.invalidate()
        }
    )

    // Manage OSMDroid tile-download lifecycle to avoid background battery/network drain
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE  -> mapViewRef?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapViewRef?.onDetach()
        }
    }
}

private fun markerDrawable(
    status: BuoyStatus,
    context: Context
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (52 * density).toInt()

    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val cx = size / 2f
    val cy = size / 2f

    val argb = when (status) {
        BuoyStatus.STABLE         -> android.graphics.Color.parseColor("#00677F")
        BuoyStatus.WARNING_LOW_O2 -> android.graphics.Color.parseColor("#E65100")
        BuoyStatus.CRITICAL       -> android.graphics.Color.parseColor("#BA1A1A")
        BuoyStatus.OFFLINE        -> android.graphics.Color.parseColor("#73777E")
    }

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    paint.color = argb; paint.alpha = 45
    canvas.drawCircle(cx, cy, cx, paint)

    paint.alpha = 110
    canvas.drawCircle(cx, cy, cx * 0.70f, paint)

    paint.alpha = 255
    canvas.drawCircle(cx, cy, cx * 0.50f, paint)

    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(cx, cy, cx * 0.18f, paint)

    return BitmapDrawable(context.resources, bmp)
}
