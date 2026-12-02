package com.pulsetv.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.pulsetv.app.SearchFilters
import com.pulsetv.app.data.Catalog
import com.pulsetv.app.data.Channel
import com.pulsetv.app.ui.components.ChannelRow
import com.pulsetv.app.ui.components.EmptyState

@Composable
fun SearchScreen(
    catalog: Catalog,
    filters: SearchFilters,
    results: List<Channel>,
    favoriteUrls: Set<String>,
    onFiltersChange: (SearchFilters) -> Unit,
    onPlay: (Channel, List<Channel>) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) { if (filters.query.isEmpty()) focus.requestFocus() }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = filters.query,
            onValueChange = { onFiltersChange(filters.copy(query = it)) },
            placeholder = { Text("Channel name, e.g. \"BBC\" or \"sport\"") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            trailingIcon = {
                if (filters.query.isNotEmpty()) IconButton(onClick = { onFiltersChange(filters.copy(query = "")) }) {
                    Icon(Icons.Filled.Close, "Clear")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).focusRequester(focus),
        )

        // Filter chips: category, country, HD
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                PickerChip(
                    label = filters.category ?: "Category",
                    selected = filters.category != null,
                    options = listOf<Pair<String?, String>>(null to "All categories") +
                        catalog.categories.map { it.name to "${it.name}  (${it.count})" },
                    onPick = { onFiltersChange(filters.copy(category = it)) },
                )
            }
            item {
                val c = catalog.country(filters.country)
                PickerChip(
                    label = c?.let { "${it.flag} ${it.name}" } ?: "Country",
                    selected = c != null,
                    options = listOf<Pair<String?, String>>(null to "All countries") +
                        catalog.countries.map { it.code to "${it.flag}  ${it.name}  (${it.count})" },
                    onPick = { onFiltersChange(filters.copy(country = it)) },
                )
            }
            item {
                FilterChip(
                    selected = filters.hdOnly,
                    onClick = { onFiltersChange(filters.copy(hdOnly = !filters.hdOnly)) },
                    label = { Text("HD only") },
                )
            }
        }

        val hasCriteria = filters.query.isNotBlank() || filters.category != null || filters.country != null || filters.hdOnly
        Text(
            if (hasCriteria) "${"%,d".format(results.size)} results" else "All channels",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        if (results.isEmpty() && hasCriteria) {
            EmptyState(Icons.Filled.SearchOff, "No channels found", "Try a different name or remove some filters.")
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                items(results, key = { it.url }) { ch ->
                    ChannelRow(
                        channel = ch,
                        catalog = catalog,
                        isFavorite = ch.url in favoriteUrls,
                        onClick = { focusManager.clearFocus(); onPlay(ch, results) },
                        onToggleFavorite = { onToggleFavorite(ch) },
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> PickerChip(
    label: String,
    selected: Boolean,
    options: List<Pair<T, String>>,
    onPick: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        FilterChip(
            selected = selected,
            onClick = { open = true },
            label = { Text(label, maxLines = 1) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.padding(vertical = 4.dp)) {
            options.forEach { (value, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { open = false; onPick(value) })
            }
        }
    }
}
