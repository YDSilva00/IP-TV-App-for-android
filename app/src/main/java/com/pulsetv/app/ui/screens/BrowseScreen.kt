package com.pulsetv.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pulsetv.app.MainViewModel
import com.pulsetv.app.data.Catalog
import com.pulsetv.app.ui.components.categoryIcon
import com.pulsetv.app.ui.theme.gradientFor

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    catalog: Catalog,
    onOpenCategory: (String) -> Unit,
    onOpenCountry: (String) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Text("Browse", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 8.dp))
        SecondaryTabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Categories (${catalog.categories.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Countries (${catalog.countries.size})") })
        }
        if (tab == 0) CategoriesGrid(catalog, onOpenCategory) else CountriesList(catalog, onOpenCountry)
    }
}

@Composable
private fun CategoriesGrid(catalog: Catalog, onOpen: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(160.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(catalog.categories, key = { it.name }) { cat ->
            Box(
                Modifier
                    .height(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(gradientFor(cat.name))
                    .clickable { onOpen(cat.name) }
                    .padding(14.dp),
            ) {
                Icon(
                    categoryIcon(cat.name), null,
                    tint = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier.size(64.dp).align(Alignment.BottomEnd),
                )
                Column {
                    Text(cat.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("${cat.count} channels", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
    }
}

@Composable
private fun CountriesList(catalog: Catalog, onOpen: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val list = remember(query, catalog) {
        val q = MainViewModel.normalize(query.trim())
        if (q.isEmpty()) catalog.countries
        else catalog.countries.filter { MainViewModel.normalize(it.name).contains(q) || it.code.equals(q, true) }
    }
    Column {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            placeholder = { Text("Find a country") },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            items(list, key = { it.code }) { c ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpen(c.code) }.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(c.flag, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.width(16.dp))
                    Text(c.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("${c.count}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
