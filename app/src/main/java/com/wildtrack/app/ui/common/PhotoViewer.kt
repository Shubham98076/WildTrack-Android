package com.wildtrack.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.wildtrack.app.data.Photo
import com.wildtrack.app.data.WildTrackRepository
import kotlinx.coroutines.launch

/**
 * The website's photo viewer (js/photo-viewer.js): a photo large on dark glass, with arrows, the
 * photographer and licence under it, and all photos of the animal as thumbnails. [first] (the
 * sighting's own photo) comes first; the other photos of [speciesKey] are loaded.
 */
@Composable
fun PhotoViewer(title: String, speciesKey: Long?, first: Photo?, repository: WildTrackRepository, onClose: () -> Unit) {
    var photos by remember { mutableStateOf(listOfNotNull(first)) }
    var loading by remember { mutableStateOf(speciesKey != null) }
    LaunchedEffect(speciesKey) {
        if (speciesKey != null) {
            val more = runCatching { repository.photos(speciesKey) }.getOrDefault(emptyList())
            photos = (listOfNotNull(first) + more).distinctBy { it.url }
            loading = false
        }
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(28.dp)).background(Color(0xF00F172A))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp)).padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Box(Modifier.fillMaxWidth()) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(end = 48.dp, top = 4.dp))
                Box(
                    Modifier.align(Alignment.TopEnd).size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)).clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) { FaIconView(Fa.xmark, 16.dp, Color.White) }
            }
            Spacer(Modifier.height(12.dp))

            if (photos.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                    if (loading) CircularProgressIndicator(color = Color.White)
                    else Text("No photos of this animal yet.", color = Color(0xFF9CA3AF), fontSize = 13.sp)
                }
            } else {
                ViewerBody(title, photos)
            }
        }
    }
}

@Composable
private fun ViewerBody(title: String, photos: List<Photo>) {
            val pager = rememberPagerState(pageCount = { photos.size })
            val scope = rememberCoroutineScope()
            Box(Modifier.fillMaxWidth().height(380.dp)) {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { i ->
                    AsyncImage(
                        model = photos[i].url, contentDescription = title, contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                    )
                }
                if (pager.currentPage > 0) ViewerArrow(Fa.chevronLeft, Modifier.align(Alignment.CenterStart)) {
                    scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
                }
                if (pager.currentPage < photos.size - 1) ViewerArrow(Fa.chevronRight, Modifier.align(Alignment.CenterEnd)) {
                    scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                }
            }
            val p = photos.getOrNull(pager.currentPage)
            Text(
                listOfNotNull("${pager.currentPage + 1} / ${photos.size}", p?.credit?.let { "© $it" }, p?.license).joinToString(" · "),
                fontSize = 12.5.sp, color = Color(0xFF9CA3AF), modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
            )
            if (photos.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 4.dp)) {
                    itemsIndexed(photos) { i, photo ->
                        AsyncImage(
                            model = photo.url, contentDescription = null, contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF1F2937))
                                .border(2.dp, if (i == pager.currentPage) Color(0xFF4ADE80) else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { scope.launch { pager.animateScrollToPage(i) } },
                        )
                    }
                }
            }
}

@Composable
private fun ViewerArrow(icon: FaIcon, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.padding(4.dp).size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { FaIconView(icon, 18.dp, Color.White) }
}
