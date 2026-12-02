package com.wildtrack.app.ui.common

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wildtrack.app.data.MapGroup
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Ink
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor

// The website's phone look (css/ios.css, glass.css, segmented.css): see-through white "glass"
// panels on a soft coloured background, grey rounded fields, pill buttons, iPhone switches and
// sliding option rows. Sizes are the website's CSS pixels as dp.

/** The grey fill of search fields and option rows (ios.css --ios-fill) */
val IosFill = Color(0x1F767680)
/** The green of an "on" switch */
val IosGreen = Color(0xFF34C759)
/** Thin separator lines */
val IosSep = Color(0x1F3C3C43)

/** A Font Awesome icon, [size] high (its width follows the icon's shape) */
@Composable
fun FaIconView(icon: FaIcon, size: Dp, tint: Color, modifier: Modifier = Modifier) {
    Icon(icon.vector, contentDescription = null, tint = tint, modifier = modifier.size(width = size * (icon.width / icon.height.toFloat()), height = size))
}

/** A Font Awesome icon centred in a [box]-wide square, like the website's fixed-width icons */
@Composable
fun FaIconBox(icon: FaIcon, size: Dp, tint: Color, box: Dp = size * 1.25f) {
    Box(Modifier.size(box), contentAlignment = Alignment.Center) { FaIconView(icon, size, tint) }
}

/** The Font Awesome icon of each map group (app.js GROUPS) */
val MapGroup.fa: FaIcon
    get() = when (this) {
        MapGroup.Mammals -> Fa.paw
        MapGroup.Birds -> Fa.dove
        MapGroup.Reptiles -> Fa.dragon
        MapGroup.Amphibians -> Fa.frog
        MapGroup.Fish -> Fa.fish
        MapGroup.Invertebrates -> Fa.bug
    }

/** A round icon in the group's colour with its white icon (.group-icon) */
@Composable
fun GroupIcon(group: MapGroup, size: Dp = 18.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(group.color), contentAlignment = Alignment.Center) {
        FaIconView(group.fa, size * 0.5f, Color.White)
    }
}

/**
 * A soft shadow drawn only outside the shape, like a CSS box-shadow, so it never shows through
 * the see-through glass. Needs Android 9 (older phones simply get no shadow).
 */
fun Modifier.softShadow(radius: Dp, blur: Dp = 24.dp, dy: Dp = 8.dp, color: Color = Color(0x1A0F172A)): Modifier = drawBehind {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return@drawBehind
    val r = radius.toPx()
    val outline = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(r, r))) }
    clipPath(outline, ClipOp.Difference) {
        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color.toArgb()
                maskFilter = BlurMaskFilter(blur.toPx() / 2f, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.nativeCanvas.drawRoundRect(0f, dy.toPx(), size.width, size.height + dy.toPx(), r, r, paint)
        }
    }
}

/**
 * A glass panel (.card): see-through white with a bright rim along the top edge and a soft shadow.
 * [alpha] 0.5 for light panels, 0.7 for lists people read a lot.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    alpha: Float = 0.62f,
    radius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier
            .softShadow(radius)
            .clip(shape)
            .background(Color.White.copy(alpha = alpha))
            .drawBehind {
                // the light on the top edge of the glass (--lg-rim)
                drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), Color.Transparent), endY = 2.dp.toPx()))
            }
            .border(1.dp, Color.White.copy(alpha = 0.7f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

/** One rounded "cell" of the search settings, like the Settings app (.side-section) */
@Composable
fun SideSection(title: String? = null, icon: FaIcon? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().softShadow(16.dp, blur = 10.dp, dy = 2.dp, color = Color(0x0D0F172A)).clip(shape)
            .background(Color.White.copy(alpha = 0.6f)).border(1.dp, Color.White.copy(alpha = 0.7f), shape)
            .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
        if (title != null) SideTitle(title, icon)
        content()
    }
}

/** "📍 Search Location": a bold small title with its icon (.side-title) */
@Composable
fun SideTitle(title: String, icon: FaIcon?, top: Dp = 0.dp) {
    Row(Modifier.padding(top = top, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            FaIconBox(icon, 15.dp, Color(0xFF1F2937), box = 18.dp)
            Spacer(Modifier.width(9.dp))
        }
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

/** The big green pill button (.btn-primary) */
@Composable
fun PrimaryButton(text: String, icon: FaIcon?, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier.fillMaxWidth().height(44.dp)
            .softShadow(22.dp, blur = 16.dp, dy = 6.dp, color = Color(0x4D1B6B45))
            .clip(shape)
            .background(Green.copy(alpha = if (enabled) 1f else 0.6f))
            .background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.18f), 0.6f to Color.Transparent))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            FaIconView(icon, 15.dp, Color.White)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** The outlined pill button (.btn-outline) */
@Composable
fun OutlineButton(text: String, icon: FaIcon?, onClick: () -> Unit, modifier: Modifier = Modifier, fill: Boolean = true) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier.then(if (fill) Modifier.fillMaxWidth() else Modifier).height(40.dp).clip(shape)
            .background(Color.White.copy(alpha = 0.6f)).border(1.dp, Green, shape)
            .clickable(onClick = onClick).padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            FaIconView(icon, 13.dp, Green)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, color = Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** A pill chip (.chip): see-through white, or green when chosen. 40 dp high, big enough for a finger. */
@Composable
fun IosChip(text: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier.heightIn(min = 40.dp)
            .then(if (active) Modifier.softShadow(20.dp, blur = 10.dp, dy = 4.dp, color = Color(0x471B6B45)) else Modifier)
            .clip(shape)
            .background(if (active) Green else Color.White.copy(alpha = 0.75f))
            .then(if (active) Modifier.background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.18f), 0.6f to Color.Transparent))
                  else Modifier.border(1.dp, Color(0x1A3C3C43), shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 12.sp, color = if (active) Color.White else TextColor,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
    }
}

/**
 * A sliding option row like an iPhone segmented control (segmented.css + ios.css): one grey track
 * and a white thumb under the chosen option that slides to the next choice. [selected] -1 = none.
 */
@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    fontSize: Int = 12,
    track: Color = IosFill,
    radius: Dp = height / 2,
) {
    BoxWithConstraints(
        modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(radius)).background(track).padding(3.dp),
    ) {
        val each = maxWidth / options.size
        val x by animateDpAsState(each * selected.coerceAtLeast(0), label = "thumb")
        if (selected >= 0) {
            Box(
                Modifier.offset(x = x).width(each).fillMaxHeight()
                    .softShadow(radius - 3.dp, blur = 8.dp, dy = 3.dp, color = Color(0x1F000000))
                    .clip(RoundedCornerShape(radius - 3.dp)).background(Color.White),
            )
        }
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { i, label ->
                val noRipple = remember { MutableInteractionSource() }
                Box(
                    Modifier.weight(1f).fillMaxHeight().clickable(interactionSource = noRipple, indication = null) { onSelect(i) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, fontSize = fontSize.sp, maxLines = 1,
                        color = if (i == selected) Ink else TextColor,
                        fontWeight = if (i == selected) FontWeight.SemiBold else FontWeight.Medium)
                }
            }
        }
    }
}

/** An iPhone on/off switch (green when on) */
@Composable
fun IosSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val track by animateColorAsState(if (checked) IosGreen else Color(0xFFE3E3E8), label = "track")
    val knob by animateDpAsState(if (checked) 18.dp else 0.dp, label = "knob")
    Box(
        Modifier.width(44.dp).height(26.dp).clip(RoundedCornerShape(50)).background(track)
            .clickable { onChange(!checked) }.padding(2.dp),
    ) {
        Box(Modifier.offset(x = knob).size(22.dp).softShadow(11.dp, blur = 6.dp, dy = 2.dp, color = Color(0x33000000))
            .clip(CircleShape).background(Color.White))
    }
}

/** A grey rounded search field with a magnifier and a round × that clears it (.search-box) */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 14.sp, color = Ink),
        cursorBrush = SolidColor(Green),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { field ->
            Row(
                Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(10.dp)).background(IosFill).padding(start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(26.dp).clip(CircleShape).clickable(onClick = onSearch), contentAlignment = Alignment.Center) {
                    if (busy) androidx.compose.material3.CircularProgressIndicator(Modifier.size(13.dp), strokeWidth = 2.dp, color = Green)
                    else FaIconView(Fa.magnifyingGlass, 12.dp, Muted)
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, fontSize = 14.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    field()
                }
                if (value.isNotEmpty()) {
                    Box(
                        Modifier.size(20.dp).clip(CircleShape).background(Color(0x59767680)).clickable { onValueChange("") },
                        contentAlignment = Alignment.Center,
                    ) { FaIconView(Fa.xmark, 10.dp, Color.White) }
                }
            }
        },
    )
}

/** One line of a suggestion list: an icon, a name and a smaller line under it */
@Composable
fun SuggestionRow(icon: @Composable () -> Unit, main: String, sub: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(18.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(main, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!sub.isNullOrBlank()) Text(sub, fontSize = 11.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** A suggestion list under a search field (.animal-suggest): almost solid white, rounded */
@Composable
fun SuggestionBox(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp).softShadow(14.dp, blur = 24.dp, dy = 10.dp, color = Color(0x290F172A))
            .clip(shape).background(Color.White.copy(alpha = 0.95f)).padding(vertical = 4.dp),
        content = content,
    )
}

/** A small round glass button on the map (.map-controls button) */
@Composable
fun MapButton(icon: FaIcon, onClick: () -> Unit, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Box(
        modifier.size(38.dp).softShadow(12.dp, blur = 12.dp, dy = 4.dp, color = Color(0x240F172A)).clip(shape)
            .background(Color.White.copy(alpha = 0.78f)).border(1.dp, Color.White.copy(alpha = 0.7f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { FaIconView(icon, 13.dp, Ink) }
}

/** "You need to know" text in a soft green box (.records-note) */
@Composable
fun NoteBox(text: String, modifier: Modifier = Modifier) {
    Text(
        text, fontSize = 12.5.sp, lineHeight = 17.sp, color = Green900,
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xA6DCFCE7)).padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

/** A centred grey message with an icon above it (.profile-empty) */
@Composable
fun EmptyMessage(icon: FaIcon, text: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FaIconView(icon, 30.dp, com.wildtrack.app.ui.theme.Faint)
        Spacer(Modifier.height(12.dp))
        Text(text, fontSize = 13.sp, lineHeight = 19.sp, color = Muted, textAlign = TextAlign.Center)
    }
}
