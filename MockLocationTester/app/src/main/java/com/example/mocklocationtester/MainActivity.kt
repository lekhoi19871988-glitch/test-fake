package com.example.mocklocationtester

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var viewModel: LocationViewModel

    private lateinit var permissionText: TextView
    private lateinit var gpsText: TextView
    private lateinit var statusBanner: TextView
    private lateinit var currentLocationText: TextView
    private lateinit var logsText: TextView
    private lateinit var watchButton: Button
    private lateinit var stopButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = LocationViewModel(this)
        setContentView(buildUi())
        render()
    }

    override fun onDestroy() {
        viewModel.onCleared()
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PermissionHelper.LOCATION_PERMISSION_REQUEST_CODE) {
            render()
        }
    }

    private fun buildUi(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val title = TextView(this).apply {
            text = "Mock Location Tester"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "App test nội bộ: chỉ đọc/gắn cờ isMock, không bypass, không can thiệp app khác."
            textSize = 14f
            setPadding(0, dp(4), 0, dp(12))
        }
        root.addView(title)
        root.addView(subtitle)

        root.addView(sectionTitle("A. Permission / GPS status"))
        permissionText = valueText()
        gpsText = valueText()
        root.addView(permissionText)
        root.addView(gpsText)

        statusBanner = TextView(this).apply {
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        root.addView(statusBanner, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)

        root.addView(sectionTitle("B. Current location"))
        currentLocationText = valueText(monospace = true)
        root.addView(currentLocationText)

        root.addView(sectionTitle("C. Actions"))
        root.addView(buttonRow(
            actionButton("Request Permission") { PermissionHelper.requestLocationPermission(this) },
            actionButton("Get Current Location") { viewModel.getCurrentLocation { render() } }
        ))

        watchButton = actionButton("Start Watch Location") { viewModel.startWatch { render() } }
        stopButton = actionButton("Stop Watch Location") { viewModel.stopWatch { render() } }
        root.addView(buttonRow(watchButton, stopButton))

        root.addView(buttonRow(
            actionButton("Clear Logs") { viewModel.clearLogs { render() } },
            actionButton("Export Logs JSON") { exportLogs() }
        ))

        root.addView(buttonRow(
            actionButton("Open Location Settings") {
                startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            },
            actionButton("Refresh Status") { render() }
        ))

        root.addView(sectionTitle("D. Logs - 20 bản ghi gần nhất"))
        logsText = valueText(monospace = true)
        root.addView(logsText)

        return ScrollView(this).apply { addView(root) }
    }

    private fun render() {
        val permissionGranted = PermissionHelper.hasLocationPermission(this)
        val gpsEnabled = PermissionHelper.isGpsEnabled(this)
        val current = viewModel.currentLog
        val isWatching = viewModel.isWatching()

        permissionText.text = "Location permission: ${if (permissionGranted) "Granted" else "Denied"}"
        gpsText.text = "GPS enabled: ${if (gpsEnabled) "Yes" else "No"}"

        statusBanner.text = when {
            current?.isMock == true -> "MOCK LOCATION DETECTED\nVị trí hiện tại được Android đánh dấu là mock/fake location."
            current?.isMock == false -> "NO MOCK FLAG\nVị trí hiện tại không bị Android đánh dấu là mock location."
            else -> "READY\n${viewModel.statusMessage}"
        }
        statusBanner.setTextColor(when (current?.isMock) {
            true -> 0xFFD32F2F.toInt()
            false -> 0xFF2E7D32.toInt()
            null -> 0xFF1565C0.toInt()
        })
        statusBanner.setBackgroundColor(when (current?.isMock) {
            true -> 0xFFFFEBEE.toInt()
            false -> 0xFFE8F5E9.toInt()
            null -> 0xFFE3F2FD.toInt()
        })

        currentLocationText.text = buildCurrentLocationText(current, permissionGranted, gpsEnabled)
        logsText.text = if (viewModel.logs.isEmpty()) {
            "No logs yet"
        } else {
            viewModel.logs.takeLast(20).asReversed().joinToString("\n") { LocationFormatter.formatLocationLine(it) }
        }

        watchButton.isEnabled = !isWatching
        stopButton.isEnabled = isWatching
    }

    private fun buildCurrentLocationText(
        log: LocationLog?,
        permissionGranted: Boolean,
        gpsEnabled: Boolean
    ): String {
        if (log == null) {
            return "Lat: N/A\n" +
                "Lon: N/A\n" +
                "Accuracy: N/A\n" +
                "Provider: N/A\n" +
                "Timestamp: N/A\n" +
                "Current time: ${LocationFormatter.formatTimestamp(System.currentTimeMillis())}\n" +
                "Is Mock: N/A\n" +
                "Detection API: ${LocationFormatter.detectionMethod()}\n" +
                "Permission status: ${if (permissionGranted) "Granted" else "Denied"}\n" +
                "GPS status: ${if (gpsEnabled) "On" else "Off"}"
        }
        if (log.error != null) {
            return "Error: ${log.error}\n" +
                "Current time: ${LocationFormatter.formatTimestamp(log.receivedAt)}\n" +
                "Detection API: ${log.detectionMethod}\n" +
                "Permission status: ${if (log.permissionGranted) "Granted" else "Denied"}\n" +
                "GPS status: ${if (log.gpsEnabled) "On" else "Off"}"
        }
        return "Lat: ${formatDouble(log.latitude)}\n" +
            "Lon: ${formatDouble(log.longitude)}\n" +
            "Accuracy: ${log.accuracy?.let { \"%.1f m\".format(Locale.US, it) } ?: "N/A"}\n" +
            "Altitude: ${log.altitude?.let { \"%.2f\".format(Locale.US, it) } ?: "N/A"}\n" +
            "Speed: ${log.speed?.let { \"%.2f m/s\".format(Locale.US, it) } ?: "N/A"}\n" +
            "Bearing: ${log.bearing?.let { \"%.2f°\".format(Locale.US, it) } ?: "N/A"}\n" +
            "Provider: ${log.provider ?: "N/A"}\n" +
            "Timestamp: ${LocationFormatter.formatTimestamp(log.locationTimestamp)}\n" +
            "Current time: ${LocationFormatter.formatTimestamp(log.receivedAt)}\n" +
            "Is Mock: ${log.isMock}\n" +
            "Platform mock: ${log.platformMock}\n" +
            "Compat mock: ${log.compatMock}\n" +
            "Detection API: ${log.detectionMethod}\n" +
            "Permission status: ${if (log.permissionGranted) "Granted" else "Denied"}\n" +
            "GPS status: ${if (log.gpsEnabled) "On" else "Off"}"
    }

    private fun exportLogs() {
        if (viewModel.logs.isEmpty()) {
            Toast.makeText(this, "No logs to export", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = viewModel.exportLogs()
        val shareIntent = viewModel.createShareIntent(uri)
        startActivity(Intent.createChooser(shareIntent, "Export mock location logs"))
    }

    private fun sectionTitle(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 17f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(18), 0, dp(6))
    }

    private fun valueText(monospace: Boolean = false): TextView = TextView(this).apply {
        textSize = 14f
        if (monospace) typeface = Typeface.MONOSPACE
        setPadding(0, dp(2), 0, dp(2))
    }

    private fun actionButton(text: String, action: () -> Unit): Button = Button(this).apply {
        this.text = text
        setOnClickListener { action() }
    }

    private fun buttonRow(left: Button, right: Button): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        addView(left, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginEnd = dp(4)
        })
        addView(right, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = dp(4)
        })
    }

    private fun formatDouble(value: Double?): String = value?.let { "%.6f".format(Locale.US, it) } ?: "N/A"

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
