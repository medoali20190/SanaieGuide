package com.sanaie.guide.data

import android.content.Context

/**
 * Lightweight local persistence for favorite formulas, recently opened formulas, and theme mode.
 */
class UserPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getFavorites(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun toggleFavorite(formulaId: String): Set<String> {
        val current = getFavorites().toMutableSet()
        if (!current.add(formulaId)) {
            current.remove(formulaId)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        return current
    }

    fun getRecentIds(): List<String> {
        val raw = prefs.getString(KEY_RECENT, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").filter { it.isNotBlank() }
    }

    fun recordRecent(formulaId: String): List<String> {
        val updated = buildList {
            add(formulaId)
            addAll(getRecentIds().filter { it != formulaId })
        }.take(MAX_RECENT)
        prefs.edit().putString(KEY_RECENT, updated.joinToString(",")).apply()
        return updated
    }

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, false)

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    fun getManifestUrl(): String =
        prefs.getString(KEY_MANIFEST_URL, "").orEmpty().trim()

    fun setManifestUrl(url: String) {
        prefs.edit().putString(KEY_MANIFEST_URL, url.trim()).apply()
    }

    fun getRemoteFormulasVersion(): Int = prefs.getInt(KEY_FORMULAS_VERSION, 0)

    fun setRemoteFormulasVersion(version: Int) {
        prefs.edit().putInt(KEY_FORMULAS_VERSION, version).apply()
    }

    fun getLanguageCode(): String = prefs.getString(KEY_LANGUAGE, "ar") ?: "ar"

    fun setLanguageCode(code: String) {
        prefs.edit().putString(KEY_LANGUAGE, code).apply()
    }

    companion object {
        private const val PREFS_NAME = "sanaie_guide_prefs"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_RECENT = "recent_formulas"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_MANIFEST_URL = "manifest_url"
        private const val KEY_FORMULAS_VERSION = "remote_formulas_version"
        private const val KEY_LANGUAGE = "app_language"
        private const val MAX_RECENT = 8
    }
}
