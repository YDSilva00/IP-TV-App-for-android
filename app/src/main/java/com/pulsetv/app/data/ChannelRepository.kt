package com.pulsetv.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

sealed interface LoadState {
    data object Loading : LoadState
    data class Ready(val catalog: Catalog) : LoadState
    data class Error(val message: String) : LoadState
}

/**
 * Downloads the playlist, caches it on disk (refreshing every few hours) and
 * falls back to the cached copy when offline.
 */
class ChannelRepository(private val context: Context, private val prefs: UserPrefs) {
    private val _state = MutableStateFlow<LoadState>(LoadState.Loading)
    val state: StateFlow<LoadState> = _state.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val mutex = Mutex()
    private val playlistFile get() = File(context.filesDir, "playlist.m3u")
    private val countriesFile get() = File(context.filesDir, "countries.json")

    val catalog: Catalog? get() = (_state.value as? LoadState.Ready)?.catalog

    suspend fun load(force: Boolean = false) = mutex.withLock {
        withContext(Dispatchers.IO) {
            if (_state.value !is LoadState.Ready) _state.value = LoadState.Loading
            _refreshing.value = true
            try {
                val url = prefs.playlistUrl.value
                val file = playlistFile
                val stale = force || !file.exists() ||
                    System.currentTimeMillis() - file.lastModified() > CACHE_MS ||
                    prefs.cachedPlaylistUrl != url

                var text: String? = null
                var error: Throwable? = null
                if (stale) {
                    try {
                        text = download(url)
                        file.writeText(text)
                        prefs.cachedPlaylistUrl = url
                    } catch (t: Throwable) {
                        error = t
                    }
                }
                if (text == null && file.exists() && prefs.cachedPlaylistUrl == url) text = file.readText()
                if (text == null) {
                    if (_state.value !is LoadState.Ready) {
                        _state.value = LoadState.Error(
                            "Couldn't load channels. Check your internet connection.\n(${error?.message ?: "unknown error"})"
                        )
                    }
                    return@withContext
                }

                val channels = M3uParser.parse(text)
                if (channels.isEmpty()) {
                    _state.value = LoadState.Error("The playlist doesn't contain any channels.")
                    return@withContext
                }
                _state.value = LoadState.Ready(Catalog(channels, loadCountries(force)))
            } finally {
                _refreshing.value = false
            }
        }
    }

    private fun loadCountries(force: Boolean): Map<String, Country> {
        val file = countriesFile
        val json = try {
            if (force || !file.exists() || System.currentTimeMillis() - file.lastModified() > 7 * 24 * 3600_000L) {
                download(UserPrefs.COUNTRIES_URL).also { file.writeText(it) }
            } else file.readText()
        } catch (_: Throwable) {
            if (file.exists()) file.readText() else return emptyMap()
        }
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).associate { i ->
                val o = arr.getJSONObject(i)
                val code = o.getString("code")
                code to Country(code, o.optString("name", code), o.optString("flag").ifEmpty { Catalog.flagOf(code) })
            }
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun download(url: String): String {
        var current = URL(url)
        repeat(5) {
            val conn = (current.openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "PulseTV/1.0 (Android)")
            }
            try {
                when (val code = conn.responseCode) {
                    in 200..299 -> return conn.inputStream.bufferedReader().use { it.readText() }
                    in 300..399 -> current = URL(current, conn.getHeaderField("Location") ?: error("Bad redirect"))
                    else -> error("HTTP $code")
                }
            } finally {
                conn.disconnect()
            }
        }
        error("Too many redirects")
    }

    private companion object {
        const val CACHE_MS = 6 * 3600_000L
    }
}
