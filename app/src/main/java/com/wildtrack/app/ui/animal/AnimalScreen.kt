package com.wildtrack.app.ui.animal

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.wildtrack.app.data.Extras
import com.wildtrack.app.data.Names
import com.wildtrack.app.data.Photo
import com.wildtrack.app.data.Sound
import com.wildtrack.app.data.Species
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.ErrorView
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.LoadingView
import com.wildtrack.app.ui.common.grouped
import com.wildtrack.app.ui.theme.GreenLight

/** One animal: photos, name, status, sound, description, classification and best months */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalScreen(speciesKey: Long, records: Long?, repository: WildTrackRepository, onBack: () -> Unit) {
    val vm: AnimalViewModel = viewModel(key = "animal-$speciesKey", factory = viewModelFactory { initializer { AnimalViewModel(speciesKey, repository) } })
    val sp = (vm.species as? Load.Ready)?.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(sp?.let { Names.display(it) } ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { TextButton(onClick = onBack) { Text("←", fontSize = 22.sp) } },
            )
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val state = vm.species) {
            Load.Loading -> LoadingView(modifier)
            is Load.Error -> ErrorView(state.message, onRetry = vm::load, modifier = modifier)
            is Load.Ready -> AnimalContent(state.data, vm.photos, vm.extras, vm.facts?.iucn?.code, records, modifier)
        }
    }
}

@Composable
private fun AnimalContent(sp: Species, photos: List<Photo>, extras: Extras?, iucn: String?, records: Long?, modifier: Modifier) {
    val uri = LocalUriHandler.current
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PhotoPager(sp, photos)

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text(Names.display(sp), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary)
                Text(sp.scientificName ?: sp.species.orEmpty(), fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                iucnLabel(iucn)?.let { (label, color) -> Chip(label, color, Color.White) }
                records?.let { Chip("📍 ${it.grouped()} records in South Korea", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer) }
            }

            extras?.sound?.let { ListenButton(it) }

            sp.summary?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }

            SectionTitle("Classification")
            Text(
                listOfNotNull(sp.kingdom, sp.phylum, sp.className, sp.orderName, sp.family, sp.genus, sp.species).joinToString("  ›  "),
                style = MaterialTheme.typography.bodyMedium,
            )

            extras?.months?.takeIf { it.size == 12 && it.any { m -> m > 0 } }?.let {
                SectionTitle("When to see it")
                MonthChart(it)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sp.wikiUrl?.let { OutlinedButton(onClick = { uri.openUri(it) }) { Text("Wikipedia") } }
                sp.gbifUrl?.let { OutlinedButton(onClick = { uri.openUri(it) }) { Text("GBIF") } }
            }
            Text("Data: GBIF.org, Wikipedia. Photos and sounds belong to their authors.",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Swipe through the photos; before they arrive, the species' main photo is shown */
@Composable
private fun PhotoPager(sp: Species, photos: List<Photo>) {
    val list = photos.ifEmpty { listOfNotNull(sp.imageUrl?.let { Photo(url = it) }) }
    Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f).background(MaterialTheme.colorScheme.primaryContainer)) {
        if (list.isEmpty()) {
            Text("🐾", fontSize = 40.sp, modifier = Modifier.align(Alignment.Center))
            return@Box
        }
        val pager = rememberPagerState(pageCount = { list.size })
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            AsyncImage(model = list[page].url, contentDescription = Names.display(sp), contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize())
        }
        val credit = list.getOrNull(pager.currentPage)?.let { p -> listOfNotNull(p.credit?.takeIf { it.isNotBlank() }, p.license).joinToString(" · ") }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (credit.isNullOrBlank()) "" else "📷 $credit", color = Color.White, style = MaterialTheme.typography.labelSmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (list.size > 1) Text("${pager.currentPage + 1} / ${list.size}", color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Play the animal's recording; it stops when the screen closes */
@Composable
private fun ListenButton(sound: Sound) {
    var playing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val player = remember { MediaPlayer() }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Column {
        OutlinedButton(onClick = {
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
        }) { Text(if (loading) "🔊 Loading…" else if (playing) "⏹ Stop" else "🔊 Listen") }
        Text(
            listOfNotNull(sound.credit?.takeIf { it.isNotBlank() }?.let { "Sound: $it" }, sound.license,
                if (sound.korea) "recorded in South Korea" else "recorded outside Korea").joinToString(" · "),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Sightings per month in South Korea; the 3 busiest months are dark */
@Composable
private fun MonthChart(months: List<Long>) {
    val max = months.max().coerceAtLeast(1)
    val top3 = months.withIndex().sortedByDescending { it.value }.take(3).map { it.index }.toSet()
    val dark = MaterialTheme.colorScheme.primary
    Column {
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val slot = size.width / 12f
            val barW = slot * 0.62f
            months.forEachIndexed { i, v ->
                val h = (v.toFloat() / max) * size.height
                drawRoundRect(
                    color = if (i in top3) dark else GreenLight,
                    topLeft = Offset(i * slot + (slot - barW) / 2f, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }
        Row(Modifier.fillMaxWidth()) {
            "JFMAMJJASOND".forEach {
                Text(it.toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val names = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val best = top3.sorted().map { names[it] }
        Text("Seen most in ${best.dropLast(1).joinToString(", ")} and ${best.last()}.", style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Chip(text: String, background: Color, content: Color) {
    Text(
        text,
        color = content,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(background).padding(horizontal = 10.dp, vertical = 4.dp),
    )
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
