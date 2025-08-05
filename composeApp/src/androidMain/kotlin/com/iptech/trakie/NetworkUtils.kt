package com.iptech.trakie

import okhttp3.OkHttpClient
import okhttp3.Request

object NetworkUtils {

    private const val LOCAL_BASE_URL = "http://192.168.31.31:5000"
    private const val TAILSCALE_BASE_URL = "http://100.104.149.83:5000"

    var useTailscale: Boolean = false  // Set this flag before calling the function

    fun sendToggleRequest(turnOn: Boolean,onResult:(Boolean) ->Unit) {
        val baseUrl = if (useTailscale) TAILSCALE_BASE_URL else LOCAL_BASE_URL
        val endpoint = if (turnOn) "/light/on" else "/light/off"
        val url = baseUrl + endpoint

        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()

        Thread {
            try {
                val response = client.newCall(request).execute()
                val isSucess =response.isSuccessful
                println("Response: ${response.body?.string()}")
                onResult(isSucess)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }.start()
    }
}
