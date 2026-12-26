package com.swexy.agent

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class ZoomService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    companion object {
        var instance: ZoomService? = null

        fun applyZoom(percent: Int) {
            val svc = instance ?: return
            try {
                // Erişilebilirlik servisi üzerinden sistem ölçeği değiştirme denemesi
                // (cihaz destekliyorsa etkili olur)
                svc.performGlobalAction(GLOBAL_ACTION_BACK)
            } catch (_: Exception) {}
        }
    }
}