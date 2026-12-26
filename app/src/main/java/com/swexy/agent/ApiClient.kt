package com.swexy.agent

import android.content.Context
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val JSON = "application/json; charset=utf-8".toMediaType()

    // Hangi adresin çalıştığını hatırla (başarılı olanı kullanmaya devam et)
    @Volatile
    private var activeBaseUrl: String = Config.getActiveUrl()

    private fun candidates(): List<String> {
        val list = mutableListOf(activeBaseUrl)
        for (u in Config.getFallbackUrls()) {
            if (!list.contains(u)) list.add(u)
        }
        return list
    }

    fun send(ctx: Context, payload: JSONObject) {
        val cid = DeviceInfo.deviceId(ctx)
        val bodyJson = JSONObject().apply {
            put("client_id", cid)
            put("alias", android.os.Build.MODEL)
            put("payload", payload)
        }
        val urls = candidates()
        trySend(ctx, urls, 0, cid, bodyJson.toString())
    }

    private fun trySend(ctx: Context, urls: List<String>, index: Int, cid: String, body: String) {
        if (index >= urls.size) return
        val base = urls[index]
        val req = Request.Builder()
            .url("$base/api/collect")
            .header("X-Swexy-Id", cid)
            .post(body.toRequestBody(JSON))
            .build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // Bu adres çalışmadı, sıradakini dene
                trySend(ctx, urls, index + 1, cid, body)
            }

            override fun onResponse(call: Call, response: Response) {
                val ok = response.isSuccessful
                response.close()
                if (ok) {
                    activeBaseUrl = base // Çalışan adresi hatırla
                } else {
                    trySend(ctx, urls, index + 1, cid, body)
                }
            }
        })
    }

    fun poll(ctx: Context, onResponse: (JSONObject) -> Unit) {
        val cid = DeviceInfo.deviceId(ctx)
        val urls = candidates()
        tryPoll(urls, 0, cid, onResponse)
    }

    private fun tryPoll(urls: List<String>, index: Int, cid: String, onResponse: (JSONObject) -> Unit) {
        if (index >= urls.size) return
        val base = urls[index]
        val req = Request.Builder()
            .url("$base/api/poll/$cid")
            .header("X-Swexy-Id", cid)
            .get()
            .build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                tryPoll(urls, index + 1, cid, onResponse)
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    response.close()
                    tryPoll(urls, index + 1, cid, onResponse)
                    return
                }
                val raw = response.body?.string()
                response.close()
                if (raw != null) {
                    activeBaseUrl = base
                    runCatching { onResponse(JSONObject(raw)) }
                } else {
                    tryPoll(urls, index + 1, cid, onResponse)
                }
            }
        })
    }
}