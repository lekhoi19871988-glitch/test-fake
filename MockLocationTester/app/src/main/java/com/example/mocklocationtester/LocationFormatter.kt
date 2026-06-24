package com.example.mocklocationtester

import android.location.Location
import android.os.Build
import androidx.core.location.LocationCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LocationFormatter {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    fun formatTimestamp(timestamp: Long?): String =
        timestamp?.let { dateFormat.format(Date(it)) } ?: "N/A"

    fun formatShortTime(timestamp: Long): String = timeFormat.format(Date(timestamp))

    fun detectionMethod(): String = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        "Location.isMock + LocationCompat.isMock"
    } else {
        "Location.isFromMockProvider + LocationCompat.isMock"
    }

    /**
     * App kiểm thử này chỉ đọc cờ mock do Android/AndroidX cung cấp.
     * Không bypass, không sửa, không che giấu, không can thiệp app khác.
     */
    fun detectMock(location: Location): MockDetectionResult {
        val platformMock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            location.isMock
        } else {
            @Suppress("DEPRECATION")
            location.isFromMockProvider
        }
        val compatMock = LocationCompat.isMock(location)
        return MockDetectionResult(
            platformMock = platformMock,
            compatMock = compatMock,
            finalMock = platformMock || compatMock,
            detectionMethod = detectionMethod()
        )
    }

    fun formatLocationLine(log: LocationLog): String {
        if (log.error != null) {
            return "${formatShortTime(log.receivedAt)} | ERROR | ${log.error}"
        }
        val lat = log.latitude?.let { "%.6f".format(Locale.US, it) } ?: "N/A"
        val lon = log.longitude?.let { "%.6f".format(Locale.US, it) } ?: "N/A"
        val acc = log.accuracy?.let { "%.1fm".format(Locale.US, it) } ?: "N/A"
        return "${formatShortTime(log.receivedAt)} | $lat, $lon | accuracy $acc | isMock=${log.isMock}"
    }
}

data class MockDetectionResult(
    val platformMock: Boolean,
    val compatMock: Boolean,
    val finalMock: Boolean,
    val detectionMethod: String
)
