package com.wildtrack.app.ui.animal

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.wildtrack.app.data.Extras
import com.wildtrack.app.data.Favorites
import com.wildtrack.app.data.SavedAnimal
import com.wildtrack.app.data.Names
import com.wildtrack.app.data.Photo
import com.wildtrack.app.data.Sound
import com.wildtrack.app.data.Species
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.Badge
import com.wildtrack.app.ui.common.ErrorView
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.LoadingView
import com.wildtrack.app.ui.common.SectionLabel
import com.wildtrack.app.ui.common.WildTrackTopBar
import com.wildtrack.app.ui.common.grouped
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green100
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.GreenLight
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor
import com.wildtrack.app.ui.theme.Tint

/** One animal, laid out like the animal window on the website */
@Composable
fun AnimalScreen(
    speciesKey: Long,
    records: Long?,
    repository: WildTrackRepository,
    favorites: Favorites,
    onBack: () -> Unit,
    onMap: (speciesKey: Long, name: String) -> Unit,
) {
    val vm: AnimalViewModel = viewModel(key = "animal-$speciesKey", factory = viewModelFactory { initializer { AnimalViewModel(speciesKey, repository) } })
    val sp = (vm.species as? Load.Ready)?.data
    val saved by favorites.items.collectAsState()
    val isSaved = saved.any { it.key == speciesKey }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { WildTrackTopBar(title = sp?.let { Names.display(it) } ?: "", onBack = onBack) },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val state = vm.species) {
            Load.Loading -> LoadingView(modifier)
            is Load.Error -> ErrorView(state.message, onRetry = vm::load, modifier = modifier)
            is Load.Ready -> AnimalContent(state.data, vm.photos, vm.extras, vm.facts?.iucn?.code, records, modifier,
                onMap = { onMap(speciesKey, Names.display(state.data)) },
                isSaved = isSaved,
                onSave = {
                    val s = state.data
                    favorites.toggle(SavedAnimal(speciesKey, Names.display(s), s.species ?: s.scientificName.orEmpty(),
                        vm.photos.firstOrNull()?.url ?: s.imageUrl, records))
                })
        }
    }
}

@Composable
private fun AnimalContent(
    sp: Species, photos: List<Photo>, extras: Extras?, iucn: String?, records: Long?, modifier: Modifier,
    onMap: () -> Unit,
    isSaved: Boolean,
    onSave: () -> Unit,
) {
    val uri = LocalUriHandler.current
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PhotoPager(sp, photos)

        // The white sheet over the photo, as in the website's window
        Column(
            Modifier.offset(y = (-16).dp).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).background(Color.White)
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(Names.display(sp), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Green900, lineHeight = 30.sp)
                Text(sp.scientificName ?: sp.species.orEmpty(), style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = Muted)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                iucnLabel(iucn)?.let { (label, color) -> Badge(label, color, Color.White) }
                records?.let { Badge("📍 ${it.grouped()} records in South Korea", Green100, Green900) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                SaveButton(isSaved, onSave)
                extras?.sound?.let { ListenButton(it) }
            }

            sp.summary?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = TextColor, lineHeight = 24.sp) }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionLabel("Classification")
                Text(listOfNotNull(sp.kingdom, sp.phylum, sp.className, sp.orderName, sp.family, sp.genus, sp.species).joinToString(" › "),
                    style = MaterialTheme.typography.bodyMedium, color = TextColor)
            }

            extras?.months?.takeIf { it.size == 12 && it.any { m -> m > 0 } }?.let {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionLabel("When to see it")
                    MonthChart(it)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                sp.wikiUrl?.let { PillButton("Ⓦ  Read more on Wikipedia", filled = true) { uri.openUri(it) } }
                sp.gbifUrl?.let { PillButton("↗  Explore on GBIF", filled = false) { uri.openUri(it) } }
                PillButton("🗺  See ${Names.display(sp)} on the map", filled = false, onClick = onMap)
            }
            Text("Data: GBIF.org, Wikipedia. Photos and sounds belong to their authors.",
                style = MaterialTheme.typography.labelSmall, color = Muted)
        }
    }
}

/** The website's buttons: green pill ("Read more on Wikipedia") or white pill with a green border */
@Composable
private fun PillButton(text: String, filled: Boolean, onClick: () -> Unit) {
    Text(
        text,
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(if (filled) Green else Color.White)
            .border(1.dp, Green, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        color = if (filled) Color.White else Green,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.labelLarge,
    )
}

/** ♡ Save / ♥ Saved: keeps the animal in the Saved tab (and its page for offline use) */
@Composable
private fun SaveButton(saved: Boolean, onClick: () -> Unit) {
    Text(
        if (saved) "♥  Saved" else "♡  Save",
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(if (saved) Color(0xFFFDE2E2) else Color.White)
            .border(1.dp, if (saved) Color(0xFFE03131) else Green, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        color = if (saved) Color(0xFFC92A2A) else Green,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.labelLarge,
    )
}

/** Swipe through the photos, with dots and the photographer; the main photo shows first */
@Composable
private fun PhotoPager(sp: Species, photos: List<Photo>) {
    val list = photos.ifEmpty { listOfNotNull(sp.imageUrl?.let { Photo(url = it) }) }
    Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).background(Tint)) {
        if (list.isEmpty()) {
            Text("🐾", fontSize = 40.sp, modifier = Modifier.align(Alignment.Center))
            return@Box
        }
        val pager = rememberPagerState(pageCount = { list.size })
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            AsyncImage(model = list[page].url, contentDescription = Names.display(sp), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        // dots
        if (list.size > 1) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                list.indices.forEach { i ->
                    val on = i == pager.currentPage
                    Box(Modifier.height(7.dp).width(if (on) 18.dp else 7.dp).clip(CircleShape).background(if (on) Color.White else Color.White.copy(alpha = 0.55f)))
                }
            }
        }
        val credit = list.getOrNull(pager.currentPage)?.let { p -> listOfNotNull(p.credit?.takeIf { it.isNotBlank() }, p.license).joinToString(" · ") }
        if (!credit.isNullOrBlank()) {
            Text("📷 $credit", color = Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp).clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 10.dp, vertical = 4.dp))
        }
    }
}

/** "Listen": the animal's recording; it stops when the screen closes */
@Composable
private fun ListenButton(sound: Sound) {
    var playing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val player = remember { MediaPlayer() }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            if (loading) "⋯  Loading…" else if (playing) "■  Stop" else "▶  Listen",
            modifier = Modifier.clip(RoundedCornerShape(50))
                .background(if (playing) Green else Color.White)
                .border(1.dp, Green, RoundedCornerShape(50))
                .clickable {
                    if (playing || loading) {
                        player.reset(); playing = false; loading = false
                    } else {
                        loading = true
                        player.reset()
                        player.setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                        player.setDataSource(sound.url)
                        player.setOnPreparedListener { it.start(); loading = false; playing = true }
                        player.setOnCompletionListener { playing = false }
                        player.setOnErrorListener { _, _, _ -> loading = false; playing = false; true }
                        player.prepareAsync()
                    }
                }
                .padding(horizontal = 18.dp, vertical = 8.dp),
            color = if (playing) Color.White else Green,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelLarge,
        )
        Text(
            listOfNotNull(sound.credit?.takeIf { it.isNotBlank() }?.let { "Sound: $it" }, sound.license,
                if (sound.korea) "recorded in South Korea" else "recorded outside Korea").joinToString(" · "),
            style = MaterialTheme.typography.labelSmall, color = Muted,
        )
    }
}

/** Sightings per month in South Korea; the 3 busiest months are dark (as on the website) */
@Composable
private fun MonthChart(months: List<Long>) {
    val max = months.max().coerceAtLeast(1)
    val top3 = months.withIndex().sortedByDescending { it.value }.take(3).map { it.index }.toSet()
    Column {
        Canvas(Modifier.fillMaxWidth().height(100.dp)) {
            val slot = size.width / 12f
            val barW = slot * 0.62f
            months.forEachIndexed { i, v ->
                val h = (v.toFloat() / max) * size.height
                drawRoundRect(
                    color = if (i in top3) Green else GreenLight,
                    topLeft = Offset(i * slot + (slot - barW) / 2f, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }
        Row(Modifier.fillMaxWidth()) {
            "JFMAMJJASOND".forEach {
                Text(it.toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = Muted)
            }
        }
        val names = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val best = top3.sorted().map { names[it] }
        Text(
            buildAnnotatedString {
                append("Seen most in ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Green900)) { append("${best.dropLast(1).joinToString(", ")} and ${best.last()}") }
                append(".")
            },
            style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** IUCN Red List code → label and colour (as on the website) */
private fun iucnLabel(code: String?): Pair<String, Color>? = when (code) {
    "LC" -> "Least Concern" to Color(0xFF2E9E5B)
    "NT" -> "Near Threatened" to Color(0xFF8DB53C)
    "VU" -> "Vulnerable" to Color(0xFFF59F00)
    "EN" -> "Endangered" to Color(0xFFE8590C)
    "CR" -> "Critically Endangered" to Color(0xFFD62828)
    "EW" -> "Extinct in the Wild" to Color(0xFF6A1B9A)
    "EX" -> "Extinct" to Color(0xFF212121)
    "DD" -> "Data Deficient" to Color(0xFF868E96)
    else -> null
}
