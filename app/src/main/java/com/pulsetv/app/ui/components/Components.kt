package com.pulsetv.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pulsetv.app.data.Catalog
import com.pulsetv.app.data.Channel
import com.pulsetv.app.ui.theme.Violet
import com.pulsetv.app.ui.theme.gradientFor

/** Channel logo with a colored-initials fallback while loading or when the logo is missing/broken. */
@Composable
fun ChannelLogo(channel: Channel, modifier: Modifier = Modifier, corner: Dp = 12.dp) {
    var failed by remember(channel.logo) { mutableStateOf(channel.logo == null) }
    Box(
        modifier
            .clip(RoundedCornerShape(corner))
            .background(if (failed) gradientFor(channel.name) else androidx.compose.ui.graphics.SolidColor(Color(0xFF232A3A))),
        contentAlignment = Alignment.Center,
    ) {
        if (failed) {
            Text(
                initials(channel.name),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        } else {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(channel.logo).crossfade(true).build(),
                contentDescription = channel.name,
                contentScale = ContentScale.Fit,
                onError = { failed = true },
                modifier = Modifier.fillMaxSize().padding(6.dp),
            )
        }
    }
}

private fun initials(name: String): String =
    name.split(' ', '-', '_').filter { it.isNotBlank() && it[0].isLetterOrDigit() }
        .take(2).joinToString("") { it.take(1).uppercase() }.ifEmpty { "TV" }

@Composable
fun QualityBadge(q: String) {
    val hd = (q.dropLast(1).toIntOrNull() ?: 0) >= 720
    Text(
        if (hd) (if (q.startsWith("1080") || q.startsWith("2160")) "FHD" else "HD") else q,
        style = MaterialTheme.typography.labelSmall,
        color = if (hd) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

/** Full-width list row used by search, favorites and category lists. */
@Composable
fun ChannelRow(
    channel: Channel,
    catalog: Catalog?,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChannelLogo(channel, Modifier.size(56.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val country = catalog?.country(channel.countryCode)
                if (country != null) Text(country.flag, fontSize = 13.sp)
                Text(
                    listOfNotNull(country?.name, channel.categories.joinToString(" · ")).joinToString("  •  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                channel.quality?.let { QualityBadge(it) }
            }
            if (channel.tags.isNotEmpty()) {
                Text(
                    channel.tags.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFB86B),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                tint = if (isFavorite) Color(0xFFFF5C8A) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Poster-style card for horizontal rails. */
@Composable
fun ChannelCard(channel: Channel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .width(128.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
    ) {
        Box {
            ChannelLogo(channel, Modifier.fillMaxWidth().aspectRatio(16f / 10f), corner = 14.dp)
            channel.quality?.let {
                Box(Modifier.align(Alignment.TopEnd).padding(6.dp)) { QualityBadge(it) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            channel.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            channel.primaryCategory,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector? = null, onSeeAll: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 18.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Violet, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text("See all")
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp).padding(start = 2.dp))
            }
        }
    }
}

@Composable
fun ChannelRail(channels: List<Channel>, onClick: (Channel) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(channels, key = { it.url }) { ch -> ChannelCard(ch, onClick = { onClick(ch) }) }
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(88.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

fun categoryIcon(name: String): ImageVector = when (name) {
    "News" -> Icons.Filled.Newspaper
    "Sports" -> Icons.Filled.SportsSoccer
    "Movies" -> Icons.Filled.Movie
    "Music" -> Icons.Filled.MusicNote
    "Kids" -> Icons.Filled.ChildCare
    "Entertainment" -> Icons.Filled.TheaterComedy
    "Documentary" -> Icons.Filled.Explore
    "Education" -> Icons.Filled.School
    "Religious" -> Icons.Filled.Church
    "General" -> Icons.Filled.Tv
    "Series" -> Icons.Filled.LiveTv
    "Culture" -> Icons.Filled.Museum
    "Comedy" -> Icons.Filled.EmojiEmotions
    "Legislative" -> Icons.Filled.AccountBalance
    "Animation" -> Icons.Filled.Animation
    "Lifestyle" -> Icons.Filled.Spa
    "Outdoor" -> Icons.Filled.Landscape
    "Classic" -> Icons.Filled.History
    "Shop" -> Icons.Filled.ShoppingCart
    "Business" -> Icons.Filled.BusinessCenter
    "Travel" -> Icons.Filled.Flight
    "Family" -> Icons.Filled.FamilyRestroom
    "Cooking" -> Icons.Filled.Restaurant
    "Auto" -> Icons.Filled.DirectionsCar
    "Science" -> Icons.Filled.Science
    "Weather" -> Icons.Filled.WbSunny
    "Relax" -> Icons.Filled.SelfImprovement
    "Interactive" -> Icons.Filled.TouchApp
    "Public" -> Icons.Filled.Groups
    else -> Icons.Filled.Category
}
