package com.example.shilpakalashowcase.repository

import android.content.Context

class FavoriteStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("shilpa_kala_favorites", Context.MODE_PRIVATE)

    fun allIds(): Set<String> {
        return prefs.getStringSet(KEY_IDS, emptySet()).orEmpty()
    }

    fun isFavorite(id: String): Boolean {
        return id in allIds()
    }

    fun toggle(id: String): Boolean {
        val updated = allIds().toMutableSet()
        val isNowFavorite = if (id in updated) {
            updated.remove(id)
            false
        } else {
            updated.add(id)
            true
        }
        prefs.edit().putStringSet(KEY_IDS, updated).apply()
        return isNowFavorite
    }

    companion object {
        private const val KEY_IDS = "favorite_entry_ids"
    }
}
