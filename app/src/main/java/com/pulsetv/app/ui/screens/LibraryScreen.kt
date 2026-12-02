package com.pulsetv.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pulsetv.app.data.Catalog
import com.pulsetv.app.data.Channel
import com.pulsetv.app.ui.components.ChannelRow
import com.pulsetv.app.ui.components.EmptyState

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    catalog: Catalog,
    favorites: List<Channel>,
    recents: List<Channel>,
    favoriteUrls: Set<String>,
    onPlay: (Channel, List<Channel>) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
    onClearHistory: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("My Library", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            if (tab == 1 && recents.isNotEmpty()) TextButton(onClick = onClearHistory) { Text("Clear history") }
        }
        SecondaryTabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Favorites (${favorites.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("History (${recents.size})") })
        }
        val list = if (tab == 0) favorites else recents
        if (list.isEmpty()) {
            if (tab == 0) EmptyState(Icons.Filled.FavoriteBorder, "No favorites yet", "Tap the heart next to a channel to save it here.")
            else EmptyState(Icons.Filled.History, "Nothing watched yet", "Channels you watch will show up here.")
        } else {
            LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                items(list, key = { it.url }) { ch ->
                    ChannelRow(
                        channel = ch,
                        catalog = catalog,
                        isFavorite = ch.url in favoriteUrls,
                        onClick = { onPlay(ch, list) },
                        onToggleFavorite = { onToggleFavorite(ch) },
                    )
                }
            }
        }
    }
}
