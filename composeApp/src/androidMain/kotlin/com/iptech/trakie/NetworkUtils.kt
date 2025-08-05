package com.iptech.trakie

import com.iptech.trakie.model.LogEntry
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

object NetworkUtils {

    private const val LOCAL_BASE_URL = "http://192.168.31.31:5000"
    private const val TAILSCALE_BASE_URL = "http://100.104.149.83:5000"

    var useTailscale: Boolean = false  // Set this flag before calling the function

    private val client = OkHttpClient()

    private fun getBaseUrl(): String {
        return if (useTailscale) TAILSCALE_BASE_URL else LOCAL_BASE_URL
    }

    fun sendToggleRequest(turnOn: Boolean, onResult: (Boolean) -> Unit) {
        val endpoint = if (turnOn) "/light/on" else "/light/off"
        val url = getBaseUrl() + endpoint

        val request = Request.Builder().url(url).build()

        Thread {
            try {
                val response = client.newCall(request).execute()
                val isSuccess = response.isSuccessful
                println("Toggle Response: ${response.body?.string()}")
                onResult(isSuccess)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }.start()
    }

    fun fetchLogs(onResult: (List<LogEntry>) -> Unit) {
        val url = getBaseUrl() + "/logs"
        val request = Request.Builder().url(url).build()

        Thread {
            try {
                val response = client.newCall(request).execute()
                val responseStr = response.body?.string()
                val jsonArray = JSONArray(responseStr)
                val logs = mutableListOf<LogEntry>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    logs.add(
                        LogEntry(
                            device = obj.getString("device_name"),
                            date = obj.getString("date"),
                            time = obj.getString("time"),
                            status = obj.getString("status"),
                            source = obj.getString("trigger_mode")
                        )
                    )
                }
                onResult(logs)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(emptyList())
            }
        }.start()
    }
}
