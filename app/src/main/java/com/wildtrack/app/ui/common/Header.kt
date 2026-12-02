package com.wildtrack.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green600
import com.wildtrack.app.ui.theme.Green900

/** The pages in the header's pill, as on the website (Map, Encyclopedia) plus Saved */
enum class HeaderTab(val label: String) { Map("Map"), Encyclopedia("Encyclopedia"), Saved("Saved") }

/**
 * The website's top bar on a phone: the paw and "WildTrack" on the left, and on the right one grey
 * pill with the page icons (the current page on a white thumb) and ⓘ About.
 */
@Composable
fun WildTrackHeader(current: HeaderTab?, onTab: (HeaderTab) -> Unit, onAbout: () -> Unit) {
    GlassBar {
        Row(
            Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.weight(1f).clickable { onTab(HeaderTab.Map) }, verticalAlignment = Alignment.CenterVertically) {
                FaIconView(Fa.paw, 26.dp, Green600)
                Spacer(Modifier.width(8.dp))
                Text("WildTrack", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Green900, letterSpacing = (-0.02).em,
                    maxLines = 1, overflow = TextOverflow.Clip)
            }
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(IosFill).padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavPill(Fa.mapOutline, "Map", current == HeaderTab.Map) { onTab(HeaderTab.Map) }
                NavPill(Fa.bookOpen, "Encyclopedia", current == HeaderTab.Encyclopedia) { onTab(HeaderTab.Encyclopedia) }
                NavPill(Fa.heart, "Saved", current == HeaderTab.Saved) { onTab(HeaderTab.Saved) }
                NavPill(Fa.circleInfo, "About", false, onAbout)
            }
        }
    }
}

/** A back arrow and a title, for the pages that open on top of the others */
@Composable
fun BackHeader(title: String, onBack: () -> Unit) {
    GlassBar {
        Row(
            Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBack).semantics { contentDescription = "Back" },
                contentAlignment = Alignment.Center,
            ) { FaIconView(Fa.chevronLeft, 18.dp, Green) }
            Spacer(Modifier.width(4.dp))
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Green900, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** The glass strip behind the header, under the phone's status bar too */
@Composable
private fun GlassBar(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.55f)).statusBarsPadding()) {
        content()
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.6f)))
    }
}

@Composable
private fun NavPill(icon: FaIcon, label: String, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .then(if (active) Modifier.softShadow(19.dp, blur = 8.dp, dy = 3.dp, color = Color(0x1F000000)) else Modifier)
            .clip(shape)
            .background(if (active) Color.White else Color.Transparent)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
            .size(width = 42.dp, height = 36.dp),
        contentAlignment = Alignment.Center,
    ) { FaIconView(icon, 17.dp, Green) }
}
