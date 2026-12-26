package com.swexy.agent

object Config {
    // ==========================================
    // 1. YEREL AĞ ADRESİ (Aynı Wi-Fi için)
    // ==========================================
    // Örnek: "http://192.168.1.50:8080"
    const val LOCAL_URL = "http://192.168.1.50:8080"

    // ==========================================
    // 2. CLOUDFLARE TUNNEL ADRESİ (İnternet için - Zorunlu değil)
    // ==========================================
    // Örnek: "https://rastgele-kelime.trycloudflare.com"
    // Kullanmıyorsan boş bırak: ""
    const val CLOUDFLARE_URL = ""

    // Polling (komut yoklama) süresi (ms)
    const val POLL_INTERVAL_MS = 3000L

    // Aktif URL'yi seçer (Cloudflare doluysa onu, değilse yereli kullanır)
    fun getActiveUrl(): String {
        return if (CLOUDFLARE_URL.isNotBlank()) CLOUDFLARE_URL.trimEnd('/')
        else LOCAL_URL.trimEnd('/')
    }

    // Yedek URL listesi (biri çökerse diğeri denenir)
    fun getFallbackUrls(): List<String> {
        val list = mutableListOf<String>()
        if (CLOUDFLARE_URL.isNotBlank()) list.add(CLOUDFLARE_URL.trimEnd('/'))
        if (LOCAL_URL.isNotBlank()) list.add(LOCAL_URL.trimEnd('/'))
        return list
    }
}