package com.pulsetv.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pulsetv.app.data.Channel
import com.pulsetv.app.data.LoadState
import com.pulsetv.app.ui.components.EmptyState
import com.pulsetv.app.ui.screens.BrowseScreen
import com.pulsetv.app.ui.screens.ChannelListScreen
import com.pulsetv.app.ui.screens.HomeScreen
import com.pulsetv.app.ui.screens.LibraryScreen
import com.pulsetv.app.ui.screens.SearchScreen
import com.pulsetv.app.ui.screens.SettingsScreen
import com.pulsetv.app.ui.screens.SupportScreen
import com.pulsetv.app.ui.theme.PulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always dark, so force light status/nav bar icons regardless of system theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent { PulseTheme { PulseAppUi() } }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
    Tab("browse", "Browse", Icons.Outlined.Explore, Icons.Filled.Explore),
    Tab("search", "Search", Icons.Filled.Search, Icons.Filled.Search),
    Tab("library", "Library", Icons.Outlined.VideoLibrary, Icons.Filled.VideoLibrary),
)

@Composable
private fun PulseAppUi(vm: MainViewModel = viewModel()) {
    val nav = rememberNavController()
    val context = LocalContext.current
    val state by vm.loadState.collectAsStateWithLifecycle()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = state is LoadState.Ready && tabs.any { it.route == route }

    Scaffold(
        bottomBar = {
            if (showBar) NavigationBar {
                tabs.forEach { tab ->
                    val selected = route == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { nav.navigateTab(tab.route) },
                        icon = { Icon(if (selected) tab.selectedIcon else tab.icon, tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { pad ->
        when (val s = state) {
            LoadState.Loading -> Column(
                Modifier.fillMaxSize().padding(pad),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Tuning in…", style = MaterialTheme.typography.titleMedium)
                Text("Loading the channel list", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            is LoadState.Error -> Column(Modifier.fillMaxSize().padding(pad), horizontalAlignment = Alignment.CenterHorizontally) {
                EmptyState(Icons.Filled.CloudOff, "Can't reach the channels", s.message, Modifier.weight(1f))
                Button(onClick = { vm.refresh() }, modifier = Modifier.padding(bottom = 48.dp)) { Text("Try again") }
            }
            is LoadState.Ready -> {
                val catalog = s.catalog
                val recents by vm.recents.collectAsStateWithLifecycle()
                val favorites by vm.favorites.collectAsStateWithLifecycle()
                val favUrls by vm.favoriteUrls.collectAsStateWithLifecycle()
                val refreshing by vm.refreshing.collectAsStateWithLifecycle()
                val filters by vm.filters.collectAsStateWithLifecycle()
                val results by vm.searchResults.collectAsStateWithLifecycle()
                val playlistUrl by vm.playlistUrl.collectAsStateWithLifecycle()
                val play: (Channel, List<Channel>) -> Unit = { ch, list -> AppGraph.play(context, ch, list) }
                val openCat: (String) -> Unit = { nav.navigate("list/cat/${Uri.encode(it)}") }
                val openCountry: (String) -> Unit = { nav.navigate("list/country/${Uri.encode(it)}") }

                NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
                    composable("home") {
                        HomeScreen(
                            catalog = catalog, recents = recents, favorites = favorites,
                            refreshing = refreshing, onRefresh = { vm.refresh() },
                            onPlay = play,
                            onOpenSearch = { nav.navigateTab("search") },
                            onOpenSettings = { nav.navigate("settings") },
                            onOpenSupport = { nav.navigate("support") },
                            onOpenCategory = openCat, onOpenCountry = openCountry,
                        )
                    }
                    composable("browse") { BrowseScreen(catalog, openCat, openCountry) }
                    composable("search") {
                        SearchScreen(
                            catalog = catalog, filters = filters, results = results, favoriteUrls = favUrls,
                            onFiltersChange = vm::updateFilters, onPlay = play, onToggleFavorite = { vm.toggleFavorite(it) },
                        )
                    }
                    composable("library") {
                        LibraryScreen(
                            catalog = catalog, favorites = favorites, recents = recents, favoriteUrls = favUrls,
                            onPlay = play, onToggleFavorite = { vm.toggleFavorite(it) }, onClearHistory = { vm.clearHistory() },
                        )
                    }
                    composable("list/{type}/{value}") { entry ->
                        ChannelListScreen(
                            catalog = catalog,
                            type = entry.arguments?.getString("type").orEmpty(),
                            value = entry.arguments?.getString("value").orEmpty(),
                            favoriteUrls = favUrls,
                            onBack = { nav.popBackStack() },
                            onPlay = play,
                            onToggleFavorite = { vm.toggleFavorite(it) },
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            playlistUrl = playlistUrl,
                            channelCount = catalog.channels.size,
                            refreshing = refreshing,
                            onBack = { nav.popBackStack() },
                            onSetPlaylist = { vm.setPlaylistUrl(it) },
                            onRefresh = { vm.refresh() },
                            onClearHistory = { vm.clearHistory() },
                            onOpenSupport = { nav.navigate("support") },
                        )
                    }
                    composable("support") { SupportScreen(onBack = { nav.popBackStack() }) }
                }
            }
        }
    }
}

private fun NavHostController.navigateTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
