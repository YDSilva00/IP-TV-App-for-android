package com.pulsetv.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulsetv.app.data.Catalog
import com.pulsetv.app.data.Channel
import com.pulsetv.app.data.LoadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Normalizer

data class SearchFilters(
    val query: String = "",
    val category: String? = null,
    val country: String? = null,
    val hdOnly: Boolean = false,
)

@OptIn(FlowPreview::class)
class MainViewModel : ViewModel() {
    private val repo = AppGraph.repo
    private val prefs = AppGraph.prefs

    val loadState: StateFlow<LoadState> = repo.state
    val refreshing: StateFlow<Boolean> = repo.refreshing
    val favoriteUrls: StateFlow<Set<String>> = prefs.favorites
    val playlistUrl: StateFlow<String> = prefs.playlistUrl

    val favorites: StateFlow<List<Channel>> = combine(repo.state, prefs.favorites) { s, favs ->
        val c = (s as? LoadState.Ready)?.catalog ?: return@combine emptyList()
        favs.mapNotNull { c.byUrl[it] }.sortedBy { it.searchKey }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val recents: StateFlow<List<Channel>> = combine(repo.state, prefs.recents) { s, rec ->
        val c = (s as? LoadState.Ready)?.catalog ?: return@combine emptyList()
        rec.mapNotNull { c.byUrl[it] }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters

    val searchResults: StateFlow<List<Channel>> = combine(repo.state, _filters.debounce(150)) { s, f ->
        val c = (s as? LoadState.Ready)?.catalog ?: return@combine emptyList()
        search(c, f)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch { repo.load() }
    }

    fun refresh() = viewModelScope.launch { repo.load(force = true) }

    fun updateFilters(f: SearchFilters) { _filters.value = f }

    fun toggleFavorite(ch: Channel) = prefs.toggleFavorite(ch.url)
    fun clearHistory() = prefs.clearRecents()

    fun setPlaylistUrl(url: String) {
        prefs.setPlaylistUrl(url)
        viewModelScope.launch { repo.load(force = true) }
    }

    companion object {
        private val diacritics = Regex("\\p{Mn}+")

        fun normalize(s: String): String =
            diacritics.replace(Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD), "")

        /** Matches every word of the query; ranks prefix matches first. */
        fun search(c: Catalog, f: SearchFilters, base: List<Channel>? = null): List<Channel> {
            val words = normalize(f.query).split(' ').filter { it.isNotBlank() }
            val source = base ?: when {
                f.category != null -> c.byCategory[f.category].orEmpty()
                f.country != null -> c.byCountry[f.country].orEmpty()
                else -> c.channels
            }
            val q = words.joinToString(" ")
            return source.asSequence()
                .filter { f.category == null || f.category in it.categories }
                .filter { f.country == null || it.countryCode == f.country }
                .filter { !f.hdOnly || (it.quality?.dropLast(1)?.toIntOrNull() ?: 0) >= 720 }
                .filter { ch ->
                    if (words.isEmpty()) true else {
                        val key = normalize(ch.name)
                        words.all { key.contains(it) }
                    }
                }
                .sortedBy { if (q.isNotEmpty() && normalize(it.name).startsWith(q)) 0 else 1 }
                .toList()
        }
    }
}
