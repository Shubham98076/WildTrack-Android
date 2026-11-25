package com.wildtrack.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.wildtrack.app.ui.theme.ChipBorder
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green600
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Line
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor

/** The website's paw logo, drawn (no icon font needed) */
@Composable
fun PawIcon(size: Dp = 26.dp, color: Color = Green600) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        // the pad
        drawOval(color, topLeft = Offset(w * 0.25f, w * 0.48f), size = Size(w * 0.5f, w * 0.42f))
        // four toes
        val toe = Size(w * 0.18f, w * 0.24f)
        drawOval(color, topLeft = Offset(w * 0.06f, w * 0.30f), size = toe)
        drawOval(color, topLeft = Offset(w * 0.26f, w * 0.10f), size = toe)
        drawOval(color, topLeft = Offset(w * 0.56f, w * 0.10f), size = toe)
        drawOval(color, topLeft = Offset(w * 0.76f, w * 0.30f), size = toe)
    }
}

/**
 * The white top bar of the website: paw + "WildTrack" on the start screens, or a back arrow and
 * the page title on the other screens.
 */
@Composable
fun WildTrackTopBar(title: String? = null, onBack: (() -> Unit)? = null, onInfo: (() -> Unit)? = null) {
    Surface(color = Color.White.copy(alpha = 0.92f), shadowElevation = 1.dp) {
        Column {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(58.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) { Text("‹", fontSize = 32.sp, color = Green, fontWeight = FontWeight.Medium) }
                    Spacer(Modifier.width(4.dp))
                } else {
                    Spacer(Modifier.width(4.dp))
                    PawIcon()
                    Spacer(Modifier.width(8.dp))
                    Text("WildTrack", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Green900, letterSpacing = (-0.02).em)
                    if (title != null) {
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.width(1.dp).height(24.dp).background(Line))
                        Spacer(Modifier.width(12.dp))
                    }
                }
                if (title != null) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (onBack != null) FontWeight.Bold else FontWeight.Medium,
                        color = if (onBack != null) Green900 else Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                if (onInfo != null) {
                    Spacer(Modifier.weight(1f))
                    // "About" (the website's ⓘ About link)
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(com.wildtrack.app.ui.theme.Tint).clickable(onClick = onInfo),
                        contentAlignment = Alignment.Center,
                    ) { Text("i", fontWeight = FontWeight.Bold, color = Green, fontSize = 17.sp) }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        }
    }
}

/** A white card with rounded corners, a thin border and a soft shadow (.card on the website) */
@Composable
fun WtCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .shadow(3.dp, shape, ambientColor = Color(0x220F172A), spotColor = Color(0x220F172A))
            .clip(shape)
            .background(Color.White)
            .border(BorderStroke(1.dp, Line), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

/** The website's pill chip: white with a grey border, or filled green when selected */
@Composable
fun PillChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Green else Color.White)
            .border(1.dp, if (selected) Green else ChipBorder, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        color = if (selected) Color.White else TextColor,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
    )
}

/** A small rounded badge such as "Vulnerable" or "📍 49,684 records in South Korea" */
@Composable
fun Badge(text: String, background: Color, content: Color) {
    Text(
        text,
        color = content,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(background).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** A section label in small capitals, e.g. "CLASSIFICATION" */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), modifier = modifier, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
        letterSpacing = 0.06.em, color = Muted)
}

/** A round coloured icon with a glossy light spot, like the group icons on the website */
@Composable
fun GroupBubble(emoji: String, color: Color, size: Dp = 46.dp) {
    Box(
        Modifier.size(size).clip(CircleShape).background(color.copy(alpha = 0.16f)).border(1.dp, color.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center,
    ) { Text(emoji, fontSize = (size.value * 0.46f).sp) }
}
