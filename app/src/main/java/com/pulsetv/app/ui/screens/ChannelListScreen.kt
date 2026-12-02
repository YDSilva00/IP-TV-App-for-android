package com.pulsetv.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulsetv.app.MainViewModel
import com.pulsetv.app.SearchFilters
import com.pulsetv.app.data.Catalog
import com.pulsetv.app.data.Channel
import com.pulsetv.app.ui.components.ChannelRow
import com.pulsetv.app.ui.components.EmptyState

/** Lists every channel in a category ("cat") or country ("country"), with an in-list filter. */
@Composable
fun ChannelListScreen(
    catalog: Catalog,
    type: String,
    value: String,
    favoriteUrls: Set<String>,
    onBack: () -> Unit,
    onPlay: (Channel, List<Channel>) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
) {
    val base = remember(catalog, type, value) {
        if (type == "cat") catalog.byCategory[value].orEmpty() else catalog.byCountry[value].orEmpty()
    }
    val title = remember(type, value) {
        if (type == "cat") value else catalog.country(value)?.let { "${it.flag}  ${it.name}" } ?: value
    }
    var query by rememberSaveable { mutableStateOf("") }
    var hdOnly by rememberSaveable { mutableStateOf(false) }
    var showFilter by rememberSaveable { mutableStateOf(false) }
    val list = remember(base, query, hdOnly) {
        MainViewModel.search(catalog, SearchFilters(query = query, hdOnly = hdOnly), base)
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                Text("${list.size} channels", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { if (list.isNotEmpty()) onPlay(list.random(), list) }) { Icon(Icons.Filled.Shuffle, "Play random") }
            IconButton(onClick = { showFilter = !showFilter }) { Icon(Icons.Filled.FilterList, "Filter") }
        }
        if (showFilter) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Filter in $value") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, "Clear") } },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                FilterChip(selected = hdOnly, onClick = { hdOnly = !hdOnly }, label = { Text("HD") })
            }
        }
        if (list.isEmpty()) {
            EmptyState(Icons.Filled.SearchOff, "No channels", "Nothing matches your filter.")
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
