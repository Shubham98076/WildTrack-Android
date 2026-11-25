package com.wildtrack.app.ui.group

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.wildtrack.app.ui.common.GroupBubble
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.LoadingView
import com.wildtrack.app.ui.common.WildTrackTopBar
import com.wildtrack.app.ui.common.WtCard
import com.wildtrack.app.ui.common.grouped
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor
import com.wildtrack.app.ui.theme.Tint

/** One group: its intro card and the most-recorded animals as photo cards (website layout) */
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
        containerColor = Color.Transparent,
        topBar = { WildTrackTopBar(title = group.name, onBack = onBack) },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val state = vm.top) {
            Load.Loading -> LoadingView(modifier)
            is Load.Error -> ErrorView(state.message, onRetry = vm::load, modifier = modifier)
            is Load.Ready -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { Intro(group, state.data.total) }
                items(state.data.species, key = { it.speciesKey }) { item ->
                    AnimalCard(item, vm.details[item.speciesKey], onClick = { onAnimal(item.speciesKey, item.records) })
                }
            }
        }
    }
}

/** The group intro card: "Animals › Vertebrates › Mammals", icon, name, description and total */
@Composable
private fun Intro(group: AnimalGroup, total: Long) {
    WtCard {
        Column(Modifier.padding(16.dp)) {
            Text("Animals › ${if (group.vertebrate) "Vertebrates" else "Invertebrates"} › ${group.name}",
                style = MaterialTheme.typography.labelMedium, color = Muted)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GroupBubble(group.emoji, group.color, size = 54.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(group.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Green900)
                    Text(group.latin, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = Muted)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(group.description, style = MaterialTheme.typography.bodyMedium, color = TextColor)
            Spacer(Modifier.height(8.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Green)) { append(total.grouped()) }
                    append(" records in South Korea on GBIF. Below are the most-recorded species in South Korea, most records first.")
                },
                style = MaterialTheme.typography.bodySmall, color = Muted,
            )
        }
    }
}

/** A species card: photo, name, Latin name, a short summary and the records (.sp-card) */
@Composable
private fun AnimalCard(item: TopSpecies, species: Species?, onClick: () -> Unit) {
    WtCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).background(Tint), contentAlignment = Alignment.Center) {
            if (species?.imageUrl != null) {
                AsyncImage(model = species.imageUrl, contentDescription = Names.display(species), contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize())
            } else {
                Text("🐾", fontSize = 28.sp)
            }
        }
        Column(Modifier.padding(12.dp)) {
            Text(if (species != null) Names.display(species) else "Loading…", style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, color = Green900, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(species?.species ?: species?.scientificName ?: "", style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            species?.summary?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = TextColor, maxLines = 3, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp))
            }
            Text("📍 ${item.records.grouped()} records", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
                color = Green, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
