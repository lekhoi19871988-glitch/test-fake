package com.example.mocklocationtester

import org.json.JSONObject

data class LocationLog(
    val latitude: Double?,
    val longitude: Double?,
    val accuracy: Float?,
    val altitude: Double?,
    val speed: Float?,
    val bearing: Float?,
    val provider: String?,
    val locationTimestamp: Long?,
    val receivedAt: Long,
    val isMock: Boolean?,
    val platformMock: Boolean?,
    val compatMock: Boolean?,
    val detectionMethod: String,
    val gpsEnabled: Boolean,
    val permissionGranted: Boolean,
    val error: String? = null
) {
    fun toJson(): JSONObject = JSONObject().apply {
        putNullable("latitude", latitude)
        putNullable("longitude", longitude)
        putNullable("accuracy", accuracy)
        putNullable("altitude", altitude)
        putNullable("speed", speed)
        putNullable("bearing", bearing)
        putNullable("provider", provider)
        putNullable("locationTimestamp", locationTimestamp)
        put("receivedAt", receivedAt)
        putNullable("isMock", isMock)
        putNullable("platformMock", platformMock)
        putNullable("compatMock", compatMock)
        put("detectionMethod", detectionMethod)
        put("gpsEnabled", gpsEnabled)
        put("permissionGranted", permissionGranted)
        putNullable("error", error)
    }

    companion object {
        fun fromJson(json: JSONObject): LocationLog = LocationLog(
            latitude = json.optNullableDouble("latitude"),
            longitude = json.optNullableDouble("longitude"),
            accuracy = json.optNullableDouble("accuracy")?.toFloat(),
            altitude = json.optNullableDouble("altitude"),
            speed = json.optNullableDouble("speed")?.toFloat(),
            bearing = json.optNullableDouble("bearing")?.toFloat(),
            provider = json.optNullableString("provider"),
            locationTimestamp = json.optNullableLong("locationTimestamp"),
            receivedAt = json.optLong("receivedAt"),
            isMock = json.optNullableBoolean("isMock"),
            platformMock = json.optNullableBoolean("platformMock"),
            compatMock = json.optNullableBoolean("compatMock"),
            detectionMethod = json.optString("detectionMethod", "unknown"),
            gpsEnabled = json.optBoolean("gpsEnabled", false),
            permissionGranted = json.optBoolean("permissionGranted", false),
            error = json.optNullableString("error")
        )
    }
}

private fun JSONObject.putNullable(key: String, value: Any?) {
    if (value == null) put(key, JSONObject.NULL) else put(key, value)
}

private fun JSONObject.optNullableString(key: String): String? =
    if (isNull(key)) null else optString(key)

private fun JSONObject.optNullableDouble(key: String): Double? =
    if (isNull(key)) null else optDouble(key)

private fun JSONObject.optNullableLong(key: String): Long? =
    if (isNull(key)) null else optLong(key)

private fun JSONObject.optNullableBoolean(key: String): Boolean? =
    if (isNull(key)) null else optBoolean(key)
