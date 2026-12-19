package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.model.GpsStatus

class GpsTelemetryManager(
    context: Context,
    private val onLocationUpdate: (Location) -> Unit,
    private val onStatusChanged: (GpsStatus) -> Unit
) {
    private val appContext = context.applicationContext
    private val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private var isListening = false

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            onStatusChanged(GpsStatus.ACTIVE)
            onLocationUpdate(location)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

        override fun onProviderEnabled(provider: String) {
            if (isListening) {
                onStatusChanged(GpsStatus.SEARCHING)
            }
        }

        override fun onProviderDisabled(provider: String) {
            val gpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
            if (!gpsEnabled) {
                onStatusChanged(GpsStatus.UNAVAILABLE)
            }
        }
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun startTracking(): Boolean {
        if (!hasLocationPermission()) {
            onStatusChanged(GpsStatus.NO_PERMISSION)
            return false
        }
        val manager = locationManager ?: run {
            onStatusChanged(GpsStatus.UNAVAILABLE)
            return false
        }
        if (isListening) return true

        val gpsEnabled = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled) {
            onStatusChanged(GpsStatus.UNAVAILABLE)
            return false
        }

        onStatusChanged(GpsStatus.SEARCHING)
        try {
            if (gpsEnabled) {
                manager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    700L,
                    1f,
                    locationListener,
                    Looper.getMainLooper()
                )
            }
            if (networkEnabled) {
                manager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    2500L,
                    5f,
                    locationListener,
                    Looper.getMainLooper()
                )
            }
            isListening = true
            return true
        } catch (_: SecurityException) {
            onStatusChanged(GpsStatus.NO_PERMISSION)
            return false
        } catch (_: Exception) {
            onStatusChanged(GpsStatus.UNAVAILABLE)
            return false
        }
    }

    fun stopTracking() {
        if (!isListening) return
        try {
            locationManager?.removeUpdates(locationListener)
        } catch (_: Exception) {
        } finally {
            isListening = false
            onStatusChanged(GpsStatus.IDLE)
        }
    }
}
