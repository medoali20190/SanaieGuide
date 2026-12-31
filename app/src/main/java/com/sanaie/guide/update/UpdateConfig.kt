package com.sanaie.guide.update

/**
 * Central configuration for remote in-app updates (APK updates + live formula JSON sync).
 * Connected directly to https://github.com/medoali20190/SanaieGuide
 */
object UpdateConfig {
    const val PLACEHOLDER_MARKER = "USERNAME/SanaieGuide"
    const val DEFAULT_MANIFEST_URL =
        "https://raw.githubusercontent.com/medoali20190/SanaieGuide/main/updates/manifest.json"

    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 15_000
    const val APK_DOWNLOAD_TIMEOUT_MS = 120_000
    const val MAX_JSON_BYTES = 2 * 1024 * 1024 // 2 MB safety limit

    fun isConfiguredUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return false
        if (trimmed.contains(PLACEHOLDER_MARKER)) return false
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }
}
