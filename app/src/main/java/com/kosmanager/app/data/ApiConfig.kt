package com.kosmanager.app.data

import android.content.Context
import android.os.Build

object ApiConfig {
    private const val PREFS = "kos_prefs"
    private const val KEY = "base_url"

    // Alamat bawaan untuk emulator Android Studio.
    // Untuk HP asli, alamat bisa diubah langsung dari aplikasi (layar Login > Atur alamat server).
    const val DEFAULT_URL = "http://10.0.2.2/kos_api/"

    var baseUrl: String = DEFAULT_URL
        private set

    fun init(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        if (!saved.isNullOrEmpty()) {
            baseUrl = saved
        }
    }

    fun normalize(input: String): String {
        var s = input.trim()
        if (s.isEmpty()) return DEFAULT_URL
        if (!s.startsWith("http://") && !s.startsWith("https://")) {
            s = "http://" + s
        }
        s = s.trimEnd('/')
        if (!s.contains("/kos_api")) {
            s = s + "/kos_api"
        }
        return s + "/"
    }

    fun save(context: Context, input: String) {
        baseUrl = normalize(input)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, baseUrl)
            .apply()
    }

    fun hostText(): String {
        return baseUrl.removePrefix("http://").removePrefix("https://").removeSuffix("/kos_api/")
    }

    fun hasSavedUrl(context: Context): Boolean {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        return !saved.isNullOrEmpty()
    }

    fun isEmulator(): Boolean {
        return Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.contains("emulator") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for") ||
            Build.MANUFACTURER.contains("Genymotion") ||
            Build.PRODUCT.contains("sdk")
    }
}
