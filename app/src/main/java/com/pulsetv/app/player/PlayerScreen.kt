package com.pulsetv.app.player

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.pulsetv.app.AppGraph
import com.pulsetv.app.data.Channel
import com.pulsetv.app.ui.components.ChannelLogo
import com.pulsetv.app.ui.components.QualityBadge
import com.pulsetv.app.ui.theme.LiveRed
import com.pulsetv.app.ui.theme.Violet
import kotlinx.coroutines.delay

private const val DEFAULT_UA =
    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36"

private enum class Resize(val label: String, val mode: Int) {
    Fit("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    Fill("Stretch", AspectRatioFrameLayout.RESIZE_MODE_FILL),
    Zoom("Zoom", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
}

@Composable
fun PlayerScreen(
    player: ExoPlayer,
    queue: List<Channel>,
    startIndex: Int,
    inPip: Boolean,
    onBack: () -> Unit,
    onEnterPip: () -> Unit,
    onRotate: () -> Unit,
) {
    val context = LocalContext.current
    var index by rememberSaveable { mutableIntStateOf(startIndex.coerceIn(0, queue.lastIndex)) }
    val channel = queue[index]

    var controlsVisible by remember { mutableStateOf(true) }
    var listVisible by remember { mutableStateOf(false) }
    var interaction by remember { mutableIntStateOf(0) } // bumps on every tap, resets auto-hide timer
    var isPlaying by remember { mutableStateOf(false) }
    var buffering by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<PlaybackException?>(null) }
    var resize by rememberSaveable { mutableStateOf(Resize.Fit) }
    var retryTick by remember { mutableIntStateOf(0) }
    val favorites by AppGraph.prefs.favorites.collectAsState()

    fun zap(delta: Int) {
        index = Math.floorMod(index + delta, queue.size)
        controlsVisible = true
        interaction++
    }

    // Start (or restart) playback whenever the channel changes or the user retries.
    LaunchedEffect(index, retryTick) {
        error = null
        buffering = true
        player.playChannel(context, channel)
        AppGraph.prefs.addRecent(channel.url)
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onPlaybackStateChanged(state: Int) {
                buffering = state == Player.STATE_BUFFERING || state == Player.STATE_IDLE && error == null
                if (state == Player.STATE_READY) error = null
            }
            override fun onPlayerError(e: PlaybackException) {
                if (e.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    player.seekToDefaultPosition()
                    player.prepare()
                } else {
                    error = e
                    buffering = false
                    controlsVisible = true
                }
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // Auto-hide controls while playing.
    LaunchedEffect(controlsVisible, interaction, isPlaying, listVisible) {
        if (controlsVisible && isPlaying && !listVisible) {
            delay(4000)
            controlsVisible = false
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                if (listVisible) listVisible = false else controlsVisible = !controlsVisible
                interaction++
            },
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                    this.player = player
                }
            },
            update = { it.resizeMode = resize.mode },
            modifier = Modifier.fillMaxSize(),
        )

        if (buffering && error == null) {
            CircularProgressIndicator(Modifier.align(Alignment.Center).size(if (inPip) 24.dp else 56.dp), color = Color.White)
        }

        if (inPip) return@Box

        error?.let { e ->
            ErrorPanel(
                channel = channel,
                error = e,
                onRetry = { retryTick++ },
                onNext = { zap(1) },
                modifier = Modifier.align(Alignment.Center),
            )
        }

        AnimatedVisibility(controlsVisible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                // Top bar
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)))
                        .safeDrawingPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                    ChannelLogo(channel, Modifier.size(44.dp), corner = 10.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(channel.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val country = AppGraph.repo.catalog?.country(channel.countryCode)
                            Text(
                                listOfNotNull(country?.let { "${it.flag} ${it.name}" }, channel.categories.joinToString(" · ")).joinToString("  •  "),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f),
                                maxLines = 1,
                            )
                            channel.quality?.let { QualityBadge(it) }
                        }
                    }
                    val fav = channel.url in favorites
                    IconButton(onClick = { AppGraph.prefs.toggleFavorite(channel.url); interaction++ }) {
                        Icon(
                            if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            if (fav) "Remove from favorites" else "Add to favorites",
                            tint = if (fav) Color(0xFFFF5C8A) else Color.White,
                        )
                    }
                    IconButton(onClick = { listVisible = true; interaction++ }) {
                        Icon(Icons.AutoMirrored.Filled.FormatListBulleted, "Channel list", tint = Color.White)
                    }
                }

                // Center transport controls
                if (error == null) {
                    Row(
                        Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RoundButton(Icons.Filled.SkipPrevious, "Previous channel", 52) { zap(-1) }
                        RoundButton(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (isPlaying) "Pause" else "Play", 72) {
                            if (player.isPlaying) player.pause() else {
                                if (player.playbackState == Player.STATE_IDLE) player.prepare()
                                player.seekToDefaultPosition() // jump back to live edge
                                player.play()
                            }
                            interaction++
                        }
                        RoundButton(Icons.Filled.SkipNext, "Next channel", 52) { zap(1) }
                    }
                }

                // Bottom bar
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                        .safeDrawingPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        Modifier.clip(RoundedCornerShape(6.dp)).background(LiveRed).padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color.White))
                        Spacer(Modifier.width(5.dp))
                        Text("LIVE", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "${index + 1} / ${queue.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f),
                    )
                    Row(
                        Modifier.clip(RoundedCornerShape(20.dp)).clickable {
                            resize = Resize.entries[(resize.ordinal + 1) % Resize.entries.size]; interaction++
                        }.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.AspectRatio, "Resize", tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(resize.label, color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    IconButton(onClick = { onRotate(); interaction++ }) { Icon(Icons.Filled.ScreenRotation, "Rotate", tint = Color.White) }
                    IconButton(onClick = onEnterPip) { Icon(Icons.Filled.PictureInPictureAlt, "Picture in picture", tint = Color.White) }
                }
            }
        }

        // Slide-in channel list for quick zapping
        AnimatedVisibility(
            listVisible,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = (index - 2).coerceAtLeast(0))
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(320.dp)
                    .background(Color(0xF2101420))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    .safeDrawingPadding(),
            ) {
                Text("Channels", style = MaterialTheme.typography.titleMedium, color = Color.White, modifier = Modifier.padding(16.dp))
                LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 16.dp)) {
                    itemsIndexed(queue, key = { _, c -> c.url }) { i, c ->
                        val current = i == index
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(if (current) Violet.copy(alpha = 0.35f) else Color.Transparent)
                                .clickable { index = i; listVisible = false; controlsVisible = true; interaction++ }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${i + 1}", color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp))
                            ChannelLogo(c, Modifier.size(40.dp), corner = 8.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(c.name, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            if (current) Icon(Icons.Filled.PlayArrow, null, tint = Violet)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundButton(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, sizeDp: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, desc, tint = Color.White, modifier = Modifier.size((sizeDp * 0.55f).dp))
    }
}

@Composable
private fun ErrorPanel(channel: Channel, error: PlaybackException, onRetry: () -> Unit, onNext: () -> Unit, modifier: Modifier) {
    val hint = when {
        channel.tags.any { it.contains("Geo", true) } -> "This channel is only available in some countries."
        error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> "The stream refused the connection. It may be offline or region-locked."
        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> "Couldn't connect. Check your internet connection."
        error.errorCode in 3000..3999 -> "This stream uses a format your device can't play."
        else -> "The stream is offline right now."
    }
    Column(
        modifier
            .padding(24.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xE6141821))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Filled.ErrorOutline, null, tint = LiveRed, modifier = Modifier.size(40.dp))
        Spacer(Modifier.size(8.dp))
        Text("Can't play ${channel.name}", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.75f), modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.size(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onRetry) {
                Icon(Icons.Filled.Refresh, null); Spacer(Modifier.width(6.dp)); Text("Retry", color = Color.White)
            }
            Button(onClick = onNext) {
                Text("Next channel"); Spacer(Modifier.width(6.dp)); Icon(Icons.Filled.SkipNext, null)
            }
        }
    }
}

/** Plays a channel, applying its per-stream User-Agent and Referer headers from the playlist. */
fun ExoPlayer.playChannel(context: Context, channel: Channel) {
    val http = DefaultHttpDataSource.Factory()
        .setUserAgent(channel.userAgent ?: DEFAULT_UA)
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(15_000)
        .setReadTimeoutMs(15_000)
    channel.referrer?.let { http.setDefaultRequestProperties(mapOf("Referer" to it)) }

    val item = MediaItem.Builder()
        .setUri(channel.url)
        .setMediaMetadata(MediaMetadata.Builder().setTitle(channel.name).build())
        .apply {
            val u = channel.url.lowercase()
            when {
                ".m3u8" in u || "m3u" in u.substringAfterLast('/') -> setMimeType(MimeTypes.APPLICATION_M3U8)
                ".mpd" in u -> setMimeType(MimeTypes.APPLICATION_MPD)
            }
        }
        .build()

    setMediaSource(DefaultMediaSourceFactory(context).setDataSourceFactory(http).createMediaSource(item))
    prepare()
    playWhenReady = true
}
