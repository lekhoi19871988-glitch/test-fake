package com.example.mocklocationtester

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class LocationRepository(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var watchCallback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(
        onLocation: (Location) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!PermissionHelper.hasLocationPermission(context)) {
            onError("Location permission is not granted")
            return
        }

        val cancellationTokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                onLocation(location)
            } else {
                // Fallback for devices that cannot produce a fresh current location quickly.
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { lastLocation ->
                        if (lastLocation != null) onLocation(lastLocation)
                        else onError("Location is null. Try enabling GPS/high accuracy and retry.")
                    }
                    .addOnFailureListener { error -> onError(error.message ?: "Failed to read last location") }
            }
        }.addOnFailureListener { error ->
            onError(error.message ?: "Failed to read current location")
        }
    }

    @SuppressLint("MissingPermission")
    fun startWatchLocation(
        intervalMillis: Long = 5_000L,
        minIntervalMillis: Long = 3_000L,
        onLocation: (Location) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!PermissionHelper.hasLocationPermission(context)) {
            onError("Location permission is not granted")
            return
        }
        if (watchCallback != null) return

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, intervalMillis)
            .setMinUpdateIntervalMillis(minIntervalMillis)
            .setWaitForAccurateLocation(false)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation
                if (location != null) onLocation(location)
                else onError("Watch update returned null location")
            }
        }

        watchCallback = callback
        fusedLocationClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
            .addOnFailureListener { error ->
                watchCallback = null
                onError(error.message ?: "Failed to start location watch")
            }
    }

    fun stopWatchLocation() {
        watchCallback?.let { callback ->
            fusedLocationClient.removeLocationUpdates(callback)
        }
        watchCallback = null
    }

    fun isWatching(): Boolean = watchCallback != null
}
