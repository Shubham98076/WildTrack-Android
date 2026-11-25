package com.wildtrack.app.ui.group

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.wildtrack.app.data.AnimalGroup
import com.wildtrack.app.data.AnimalGroups
import com.wildtrack.app.data.Names
import com.wildtrack.app.data.Species
import com.wildtrack.app.data.TopSpecies
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.ErrorView
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.LoadingView
import com.wildtrack.app.ui.common.grouped

/** The most-recorded animals of one group in South Korea, as photo cards */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupScreen(
    groupKey: String,
    repository: WildTrackRepository,
    onBack: () -> Unit,
    onAnimal: (speciesKey: Long, records: Long) -> Unit,
) {
    val group = AnimalGroups.byKey(groupKey) ?: AnimalGroups.all.first()
    val vm: GroupViewModel = viewModel(key = group.key, factory = viewModelFactory { initializer { GroupViewModel(group, repository) } })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${group.emoji}  ${group.name}", fontWeight = FontWeight.Bold) },
                navigationIcon = { TextButton(onClick = onBack) { Text("←", fontSize = 22.sp) } },
            )
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val state = vm.top) {
            Load.Loading -> LoadingView(modifier)
            is Load.Error -> ErrorView(state.message, onRetry = vm::load, modifier = modifier)
            is Load.Ready -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { Header(group, state.data.total) }
                items(state.data.species, key = { it.speciesKey }) { item ->
                    AnimalCard(item, vm.details[item.speciesKey], onClick = { onAnimal(item.speciesKey, item.records) })
                }
            }
        }
    }
}

@Composable
private fun Header(group: AnimalGroup, total: Long) {
    Column(Modifier.padding(bottom = 4.dp)) {
        Text(group.latin, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(group.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        Text(
            "${total.grouped()} records in South Korea on GBIF. Most-recorded first.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun AnimalCard(item: TopSpecies, species: Species?, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(4f / 3f).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            if (species?.imageUrl != null) {
                AsyncImage(
                    model = species.imageUrl,
                    contentDescription = Names.display(species),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text("🐾", fontSize = 28.sp)
            }
        }
        Column(Modifier.padding(10.dp)) {
            Text(
                if (species != null) Names.display(species) else "Loading…",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                species?.species ?: species?.scientificName ?: "",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "📍 ${item.records.grouped()} records",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
