package com.wildtrack.app.ui.groups

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wildtrack.app.data.AnimalGroup
import com.wildtrack.app.data.AnimalGroups
import com.wildtrack.app.data.AnimalIndex
import com.wildtrack.app.data.IndexAnimal
import com.wildtrack.app.ui.common.GroupBubble
import com.wildtrack.app.ui.common.WildTrackTopBar
import com.wildtrack.app.ui.common.WtCard
import com.wildtrack.app.ui.common.grouped
import com.wildtrack.app.ui.theme.Faint
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green100
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Line
import com.wildtrack.app.ui.theme.Muted
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

/** Encyclopedia start: "Search all animals of South Korea" and the group tree, as on the website */
@Composable
fun GroupsScreen(
    animalIndex: AnimalIndex,
    onGroup: (AnimalGroup) -> Unit,
    onAnimal: (speciesKey: Long, records: Long) -> Unit,
    onAbout: () -> Unit = {},
) {
    val vm: GroupsViewModel = viewModel(factory = viewModelFactory { initializer { GroupsViewModel(animalIndex) } })
    val query = vm.query
    val results = vm.results
    val focus = LocalFocusManager.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = padding.calculateTopPadding() + 14.dp, bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                WtCard {
                    Column(Modifier.padding(14.dp)) {
                        Text("🔍  Search all animals of South Korea", style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold, color = Green900)
                        Spacer(Modifier.padding(top = 8.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { vm.onQueryChange(it) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            placeholder = { Text("magpie, water deer or 고라니", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            trailingIcon = {
                                if (query.isNotEmpty()) TextButton(onClick = { vm.onQueryChange("") }) { Text("✕", fontSize = 16.sp, color = Muted) }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color(0xFFEEF1F4),
                                focusedContainerColor = Color.White,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = Green,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                        )
                    }
                }
            }

            if (query.isNotBlank()) {
                item {
                    WtCard {
                        if (results.isEmpty()) {
                            Text(
                                if (query.trim().length < 2) "Type at least 2 letters."
                                else "No animal called \"${query.trim()}\" was found. Check the spelling, or try the scientific or Korean name.",
                                style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.padding(14.dp),
                            )
                        } else {
                            Text("${results.size} animals", style = MaterialTheme.typography.labelLarge, color = Muted,
                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 4.dp))
                            results.forEachIndexed { i, a ->
                                ResultRow(a, onClick = { focus.clearFocus(); onAnimal(a.key, a.records) })
                                if (i < results.lastIndex) HorizontalDivider(color = Line, modifier = Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }
                }
            } else {
                item { Division("🌏  Animals of South Korea", "Each group lists the species with the most GBIF records in South Korea.", emptyList(), onGroup) }
                item { Division("Vertebrates", "Animals with a backbone.", AnimalGroups.all.filter { it.vertebrate }, onGroup) }
                item { Division("Invertebrates", "Animals without a backbone — about 97% of all animal species.", AnimalGroups.all.filter { !it.vertebrate }, onGroup) }
            }
        }
    }
}

/** One card of the group tree: its title, a note and its groups */
@Composable
private fun Division(title: String, note: String, groups: List<AnimalGroup>, onGroup: (AnimalGroup) -> Unit) {
    WtCard {
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = if (groups.isEmpty()) 14.dp else 6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Green900)
            Text(note, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        groups.forEach { g -> GroupRow(g, onGroup) }
        if (groups.isNotEmpty()) Spacer(Modifier.padding(bottom = 6.dp))
    }
}

@Composable
private fun GroupRow(group: AnimalGroup, onGroup: (AnimalGroup) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onGroup(group) }.padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupBubble(group.emoji, group.color, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(group.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(group.latin, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = Muted,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("›", fontSize = 24.sp, color = Faint)
    }
}

@Composable
private fun ResultRow(a: IndexAnimal, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(a.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Green900,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = listOfNotNull(a.scientific.takeIf { it != a.displayName }, a.korean.firstOrNull()).joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(sub, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = Muted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(a.kind, style = MaterialTheme.typography.labelMedium, color = Green900, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Green100).padding(horizontal = 8.dp, vertical = 2.dp))
            Text("${a.records.grouped()} records", style = MaterialTheme.typography.labelSmall, color = Muted, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
