package com.swexy.agent

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import org.json.JSONObject
import java.util.UUID

object DeviceInfo {

    fun deviceId(ctx: Context): String {
        val prefs = ctx.getSharedPreferences("swexy", Context.MODE_PRIVATE)
        var id = prefs.getString("client_id", null)
        if (id == null) {
            id = "and_" + UUID.randomUUID().toString().replace("-", "").take(12)
            prefs.edit().putString("client_id", id).apply()
        }
        return id
    }

    fun batteryLevel(ctx: Context): Int {
        return try {
            val intent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val lvl = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            if (lvl >= 0 && scale > 0) (lvl * 100 / scale) else -1
        } catch (_: Exception) { -1 }
    }

    fun imeiOrId(ctx: Context): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
            } else {
                val tm = ctx.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                @Suppress("HardwareIds")
                tm.deviceId ?: Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
            }
        } catch (_: Exception) {
            try {
                Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
            } catch (_: Exception) { "unknown" }
        }
    }

    fun handshakeJson(ctx: Context): JSONObject {
        val dm = ctx.resources.displayMetrics
        return JSONObject().apply {
            put("event", "handshake")
            put("platform", "android")
            put("model", Build.MODEL)
            put("brand", Build.BRAND)
            put("android", Build.VERSION.RELEASE)
            put("sdk", Build.VERSION.SDK_INT)
            put("screen", "${dm.widthPixels}x${dm.heightPixels}")
            put("language", java.util.Locale.getDefault().language)
            put("battery", batteryLevel(ctx))
            put("imei", imeiOrId(ctx))
            put("report", "✅ <b>{name}</b> adlı kişinin Android cihazı bağlandı.\nModel: ${Build.BRAND} ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE}")
        }
    }
}