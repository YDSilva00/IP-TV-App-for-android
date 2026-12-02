package com.pulsetv.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulsetv.app.data.Catalog
import com.pulsetv.app.data.Channel
import com.pulsetv.app.ui.components.ChannelLogo
import com.pulsetv.app.ui.components.ChannelRail
import com.pulsetv.app.ui.components.SectionHeader
import com.pulsetv.app.ui.components.categoryIcon
import com.pulsetv.app.ui.theme.Teal
import com.pulsetv.app.ui.theme.Violet
import com.pulsetv.app.ui.theme.gradientFor
import java.util.Calendar
import java.util.Locale

private val featuredCategories = listOf("News", "Sports", "Movies", "Entertainment", "Kids", "Music", "Documentary", "Series")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    catalog: Catalog,
    recents: List<Channel>,
    favorites: List<Channel>,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onPlay: (Channel, List<Channel>) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenCountry: (String) -> Unit,
) {
    val local = remember(catalog) {
        val code = Locale.getDefault().country.uppercase().let { if (it == "GB") "UK" else it }
        catalog.country(code)
    }

    PullToRefreshBox(isRefreshing = refreshing, onRefresh = onRefresh) {
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(greeting(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("What's on today?", style = MaterialTheme.typography.headlineSmall)
                    }
                    IconButton(onClick = onOpenSupport) {
                        Icon(Icons.Filled.VolunteerActivism, "Support / donate", tint = Color(0xFFFF5C8A))
                    }
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Filled.Settings, "Settings") }
                }
            }
            item {
                // Fake search bar that jumps to the Search tab.
                Row(
                    Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable(onClick = onOpenSearch)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Search ${"%,d".format(catalog.channels.size)} channels",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                HeroCard(
                    continueWith = recents.firstOrNull(),
                    total = catalog.channels.size,
                    countries = catalog.countries.size,
                    onResume = { recents.firstOrNull()?.let { onPlay(it, recents) } },
                    onSurprise = {
                        val pool = catalog.byCategory["News"].orEmpty().ifEmpty { catalog.channels }
                        onPlay(pool.random(), pool)
                    },
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(catalog.categories.take(12), key = { it.name }) { cat ->
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(gradientFor(cat.name))
                                .clickable { onOpenCategory(cat.name) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(categoryIcon(cat.name), null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(cat.name, color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            if (recents.isNotEmpty()) {
                item { SectionHeader("Continue watching", Icons.Filled.History) }
                item { ChannelRail(recents.take(20)) { onPlay(it, recents) } }
            }
            if (favorites.isNotEmpty()) {
                item { SectionHeader("Your favorites", Icons.Filled.Favorite) }
                item { ChannelRail(favorites.take(20)) { onPlay(it, favorites) } }
            }
            if (local != null) {
                val list = catalog.byCountry[local.code].orEmpty()
                item { SectionHeader("${local.flag}  From ${local.name}", null) { onOpenCountry(local.code) } }
                item { ChannelRail(list.take(20)) { onPlay(it, list) } }
            }
            featuredCategories.forEach { name ->
                val list = catalog.byCategory[name].orEmpty()
                if (list.isNotEmpty()) {
                    item(key = "cat-$name") { SectionHeader(name, categoryIcon(name)) { onOpenCategory(name) } }
                    item(key = "rail-$name") { ChannelRail(list.take(20)) { onPlay(it, list) } }
                }
            }
            item {
                SectionHeader("Around the world", Icons.Filled.Public)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(catalog.countries.sortedByDescending { it.count }.take(20), key = { it.code }) { c ->
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable { onOpenCountry(c.code) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(c.flag, style = MaterialTheme.typography.headlineMedium)
                            Text(c.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            Text("${c.count} channels", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    continueWith: Channel?,
    total: Int,
    countries: Int,
    onResume: () -> Unit,
    onSurprise: () -> Unit,
) {
    Box(
        Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Violet, Color(0xFF3B2A99), Color(0xFF0E5E57))))
            .padding(20.dp),
    ) {
        if (continueWith != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChannelLogo(continueWith, Modifier.size(72.dp), corner = 16.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("LAST WATCHED", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                    Text(continueWith.name, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onResume) {
                        Icon(Icons.Filled.PlayArrow, null)
                        Spacer(Modifier.width(4.dp))
                        Text("Resume")
                    }
                }
            }
        } else {
            Column {
                Text("Free live TV", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text(
                    "${"%,d".format(total)} channels from $countries countries",
                    color = Color.White.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onSurprise) {
                    Icon(Icons.Filled.Shuffle, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Surprise me")
                }
                Text(
                    "Tip: tap the heart on any channel to keep it in Favorites.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Teal.copy(alpha = 0.95f),
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}

private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
}
