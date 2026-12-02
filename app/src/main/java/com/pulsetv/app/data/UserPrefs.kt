package com.pulsetv.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Favorites, watch history and settings, persisted in SharedPreferences. */
class UserPrefs(context: Context) {
    private val sp = context.getSharedPreferences("pulse_prefs", Context.MODE_PRIVATE)

    private val _favorites = MutableStateFlow(sp.getStringSet(KEY_FAVS, emptySet())!!.toSet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _recents = MutableStateFlow(
        sp.getString(KEY_RECENTS, "")!!.split('\n').filter { it.isNotBlank() }
    )
    val recents: StateFlow<List<String>> = _recents.asStateFlow()

    private val _playlistUrl = MutableStateFlow(sp.getString(KEY_URL, DEFAULT_PLAYLIST)!!)
    val playlistUrl: StateFlow<String> = _playlistUrl.asStateFlow()

    var cachedPlaylistUrl: String?
        get() = sp.getString(KEY_CACHED_URL, null)
        set(v) { sp.edit().putString(KEY_CACHED_URL, v).apply() }

    fun isFavorite(url: String) = url in _favorites.value

    fun toggleFavorite(url: String) {
        val next = _favorites.value.toMutableSet().apply { if (!add(url)) remove(url) }
        _favorites.value = next
        sp.edit().putStringSet(KEY_FAVS, next).apply()
    }

    fun addRecent(url: String) {
        val next = (listOf(url) + _recents.value.filter { it != url }).take(MAX_RECENTS)
        _recents.value = next
        sp.edit().putString(KEY_RECENTS, next.joinToString("\n")).apply()
    }

    fun clearRecents() {
        _recents.value = emptyList()
        sp.edit().remove(KEY_RECENTS).apply()
    }

    fun setPlaylistUrl(url: String) {
        val v = url.trim().ifEmpty { DEFAULT_PLAYLIST }
        _playlistUrl.value = v
        sp.edit().putString(KEY_URL, v).apply()
    }

    companion object {
        const val DEFAULT_PLAYLIST = "https://iptv-org.github.io/iptv/index.m3u"
        const val COUNTRIES_URL = "https://iptv-org.github.io/api/countries.json"
        private const val KEY_FAVS = "favorites"
        private const val KEY_RECENTS = "recents"
        private const val KEY_URL = "playlist_url"
        private const val KEY_CACHED_URL = "cached_playlist_url"
        private const val MAX_RECENTS = 30
    }
}
