package com.wildtrack.app.ui.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.wildtrack.app.data.Favorites
import com.wildtrack.app.data.SavedAnimal
import com.wildtrack.app.ui.common.WildTrackTopBar
import com.wildtrack.app.ui.common.WtCard
import com.wildtrack.app.ui.common.grouped
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.Tint

/** The animals saved with ♥, newest first. They open even without internet (saved copies). */
@Composable
fun SavedScreen(favorites: Favorites, onAnimal: (key: Long, records: Long?) -> Unit, onAbout: () -> Unit = {}) {
    val vm: SavedViewModel = viewModel(factory = viewModelFactory { initializer { SavedViewModel(favorites) } })
    val items by vm.items.collectAsState()

    Scaffold(containerColor = Color.Transparent, contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)) { padding ->
        if (items.isEmpty()) {
            Column(
                Modifier.padding(padding).fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("♡", fontSize = 48.sp, color = Green)
                Text("No saved animals yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Green900)
                Text("Tap \"♡ Save\" on an animal's page to keep it here. Saved animals also open without internet.",
                    style = MaterialTheme.typography.bodyMedium, color = Muted, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("${items.size} saved ${if (items.size == 1) "animal" else "animals"}", style = MaterialTheme.typography.labelLarge, color = Muted)
                }
                items(items, key = { it.key }) { a -> SavedCard(a, onOpen = { onAnimal(a.key, a.records) }, onRemove = { vm.remove(a.key) }) }
            }
        }
    }
}

@Composable
private fun SavedCard(a: SavedAnimal, onOpen: () -> Unit, onRemove: () -> Unit) {
    WtCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).background(Tint), contentAlignment = Alignment.Center) {
            if (a.imageUrl != null) {
                AsyncImage(model = a.imageUrl, contentDescription = a.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text("🐾", fontSize = 28.sp)
            }
            // remove from saved
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(30.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.9f)).clickable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) { Text("♥", color = Color(0xFFE03131), fontSize = 16.sp) }
        }
        Column(Modifier.padding(12.dp)) {
            Text(a.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Green900, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (a.latin.isNotBlank() && a.latin != a.name) {
                Text(a.latin, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            a.records?.let {
                Text("📍 ${it.grouped()} records", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Green,
                    modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}
