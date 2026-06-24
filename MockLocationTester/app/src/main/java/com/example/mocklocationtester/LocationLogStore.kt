package com.example.mocklocationtester

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationLogStore(private val context: Context) {
    private val logFile: File = File(context.filesDir, "mock_location_logs.json")

    fun loadLogs(): List<LocationLog> {
        if (!logFile.exists()) return emptyList()
        return try {
            val array = JSONArray(logFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    add(LocationLog.fromJson(array.getJSONObject(i)))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun appendLog(log: LocationLog): List<LocationLog> {
        val next = loadLogs() + log
        saveLogs(next)
        return next
    }

    fun saveLogs(logs: List<LocationLog>) {
        val array = JSONArray()
        logs.forEach { array.put(it.toJson()) }
        logFile.writeText(array.toString(2))
    }

    fun clearLogs() {
        if (logFile.exists()) logFile.delete()
    }

    fun exportLogs(logs: List<LocationLog>): Uri {
        val exportsDir = File(context.filesDir, "exports").apply { mkdirs() }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val exportFile = File(exportsDir, "mock_location_test_log_$timestamp.json")
        val array = JSONArray()
        logs.forEach { array.put(it.toJson()) }
        exportFile.writeText(array.toString(2))
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            exportFile
        )
    }
}
