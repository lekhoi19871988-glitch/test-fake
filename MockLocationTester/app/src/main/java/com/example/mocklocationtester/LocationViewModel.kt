package com.example.mocklocationtester

import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri

class LocationViewModel(context: Context) {
    private val appContext = context.applicationContext
    private val repository = LocationRepository(appContext)
    private val logStore = LocationLogStore(appContext)

    var logs: List<LocationLog> = logStore.loadLogs()
        private set

    var currentLog: LocationLog? = logs.lastOrNull()
        private set

    var statusMessage: String = "Ready"
        private set

    fun getCurrentLocation(onStateChanged: () -> Unit) {
        repository.getCurrentLocation(
            onLocation = { location -> recordLocation(location, onStateChanged) },
            onError = { error -> recordError(error, onStateChanged) }
        )
    }

    fun startWatch(onStateChanged: () -> Unit) {
        statusMessage = "Watching location..."
        onStateChanged()
        repository.startWatchLocation(
            onLocation = { location -> recordLocation(location, onStateChanged) },
            onError = { error -> recordError(error, onStateChanged) }
        )
    }

    fun stopWatch(onStateChanged: () -> Unit) {
        repository.stopWatchLocation()
        statusMessage = "Watch stopped"
        onStateChanged()
    }

    fun clearLogs(onStateChanged: () -> Unit) {
        repository.stopWatchLocation()
        logStore.clearLogs()
        logs = emptyList()
        currentLog = null
        statusMessage = "Logs cleared"
        onStateChanged()
    }

    fun exportLogs(): Uri = logStore.exportLogs(logs)

    fun createShareIntent(uri: Uri): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    fun isWatching(): Boolean = repository.isWatching()

    fun onCleared() {
        repository.stopWatchLocation()
    }

    private fun recordLocation(location: Location, onStateChanged: () -> Unit) {
        val mock = LocationFormatter.detectMock(location)
        val log = LocationLog(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracy = if (location.hasAccuracy()) location.accuracy else null,
            altitude = if (location.hasAltitude()) location.altitude else null,
            speed = if (location.hasSpeed()) location.speed else null,
            bearing = if (location.hasBearing()) location.bearing else null,
            provider = location.provider,
            locationTimestamp = location.time,
            receivedAt = System.currentTimeMillis(),
            isMock = mock.finalMock,
            platformMock = mock.platformMock,
            compatMock = mock.compatMock,
            detectionMethod = mock.detectionMethod,
            gpsEnabled = PermissionHelper.isGpsEnabled(appContext),
            permissionGranted = PermissionHelper.hasLocationPermission(appContext)
        )
        logs = logStore.appendLog(log)
        currentLog = log
        statusMessage = if (log.isMock == true) "MOCK LOCATION DETECTED" else "NO MOCK FLAG"
        onStateChanged()
    }

    private fun recordError(error: String, onStateChanged: () -> Unit) {
        val log = LocationLog(
            latitude = null,
            longitude = null,
            accuracy = null,
            altitude = null,
            speed = null,
            bearing = null,
            provider = null,
            locationTimestamp = null,
            receivedAt = System.currentTimeMillis(),
            isMock = null,
            platformMock = null,
            compatMock = null,
            detectionMethod = LocationFormatter.detectionMethod(),
            gpsEnabled = PermissionHelper.isGpsEnabled(appContext),
            permissionGranted = PermissionHelper.hasLocationPermission(appContext),
            error = error
        )
        logs = logStore.appendLog(log)
        currentLog = log
        statusMessage = error
        onStateChanged()
    }
}
