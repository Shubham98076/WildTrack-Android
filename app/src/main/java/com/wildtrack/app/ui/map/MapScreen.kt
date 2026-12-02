package com.wildtrack.app.ui.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.wildtrack.app.data.AnimalIndex
import com.wildtrack.app.data.IndexAnimal
import com.wildtrack.app.data.MapGroup
import com.wildtrack.app.data.Names
import com.wildtrack.app.data.Photo
import com.wildtrack.app.data.Place
import com.wildtrack.app.data.QuickPlaces
import com.wildtrack.app.data.Sighting
import com.wildtrack.app.data.SightingsResponse
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.BackHeader
import com.wildtrack.app.ui.common.EmptyMessage
import com.wildtrack.app.ui.common.Fa
import com.wildtrack.app.ui.common.FaIcon
import com.wildtrack.app.ui.common.FaIconBox
import com.wildtrack.app.ui.common.FaIconView
import com.wildtrack.app.ui.common.GlassCard
import com.wildtrack.app.ui.common.GroupIcon
import com.wildtrack.app.ui.common.IosChip
import com.wildtrack.app.ui.common.IosFill
import com.wildtrack.app.ui.common.IosSep
import com.wildtrack.app.ui.common.IosSwitch
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.MapButton
import com.wildtrack.app.ui.common.NoteBox
import com.wildtrack.app.ui.common.OutlineButton
import com.wildtrack.app.ui.common.PhotoViewer
import com.wildtrack.app.ui.common.PrimaryButton
import com.wildtrack.app.ui.common.SearchField
import com.wildtrack.app.ui.common.Segmented
import com.wildtrack.app.ui.common.SideSection
import com.wildtrack.app.ui.common.SideTitle
import com.wildtrack.app.ui.common.SuggestionBox
import com.wildtrack.app.ui.common.SuggestionRow
import com.wildtrack.app.ui.common.fa
import com.wildtrack.app.ui.common.grouped
import com.wildtrack.app.ui.common.softShadow
import com.wildtrack.app.ui.theme.Faint
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green100
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Ink
import com.wildtrack.app.ui.theme.Line
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor
import com.wildtrack.app.ui.theme.Tint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.ScaleBarOverlay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ln

/**
 * The Map page in the website's phone layout (index.php under 520 px): "Search & filters" folded
 * away at the top, the "Showing" bar, the map, the Recent Sightings table and the Species Profile,
 * one under the other on a page that scrolls.
 */
@Composable
fun MapScreen(
    repository: WildTrackRepository,
    animalIndex: AnimalIndex,
    onAnimal: (speciesKey: Long) -> Unit,
    species: SpeciesFilter? = null,
    onBack: (() -> Unit)? = null,
) {
    val vm: MapViewModel = viewModel(
        key = species?.let { "map-${it.key}" } ?: "map",
        factory = viewModelFactory { initializer { MapViewModel(repository, animalIndex, species) } },
    )
    val context = LocalContext.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    var profileY by remember { mutableFloatStateOf(0f) }
    var viewer by remember { mutableStateOf<Sighting?>(null) }

    // Locate Me: ask for the location permission once, then use the phone's position
    val askLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) currentLocation(context) { vm.useMyLocation(it?.latitude, it?.longitude) }
        else vm.useMyLocation(null, null)
    }
    val locateMe = {
        vm.locating = true
        if (hasLocationPermission(context)) currentLocation(context) { vm.useMyLocation(it?.latitude, it?.longitude) }
        else askLocation.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }

    Column(Modifier.fillMaxSize()) {
        if (onBack != null) BackHeader(vm.species?.name?.ifBlank { null } ?: "Map", onBack)
        Box(Modifier.weight(1f)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 10.dp).padding(top = 10.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (vm.species == null) {
                    FiltersToggle(open = filtersOpen, summary = "${vm.place.name} · ${vm.radiusKm} km") { filtersOpen = !filtersOpen }
                    AnimatedVisibility(visible = filtersOpen) {
                        FiltersPanel(vm, locateMe) { filtersOpen = false }
                    }
                }
                StatusBar(vm)
                MapCard(vm, onLocate = locateMe)
                SightingsCard(vm, onPick = { s ->
                    vm.select(s)
                    scope.launch { delay(50); scroll.animateScrollTo(profileY.toInt()) }
                })
                ProfileCard(
                    vm,
                    modifier = Modifier.onGloballyPositioned { profileY = it.positionInParent().y },
                    onPhotos = { viewer = it },
                    onEncyclopedia = onAnimal,
                )
            }
            Toast(vm.message, onDone = vm::dismissMessage, modifier = Modifier.align(Alignment.TopCenter))
        }
    }

    viewer?.let { s ->
        PhotoViewer(
            title = vm.profileSpecies?.let { Names.display(it) } ?: s.displayName,
            speciesKey = s.speciesKey,
            first = s.image?.let { Photo(sized(it, "large") ?: it, s.imageCredit, s.imageLicense) },
            repository = repository,
            onClose = { viewer = null },
        )
    }
}

// =============================================================================
// Search & filters
// =============================================================================

/** Phones: the button that shows or hides the search settings (.filters-toggle) */
@Composable
private fun FiltersToggle(open: Boolean, summary: String, onClick: () -> Unit) {
    val turn by animateFloatAsState(if (open) 180f else 0f, label = "caret")
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).softShadow(20.dp, blur = 6.dp, dy = 1.dp, color = Color(0x140F172A))
            .clip(shape).background(Color.White).border(1.dp, Line, shape).clickable(onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FaIconView(Fa.sliders, 14.dp, Green900)
        Spacer(Modifier.width(10.dp))
        Text("Search & filters", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Green900)
        Spacer(Modifier.weight(1f))
        Text(summary, fontSize = 12.5.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp))
        Spacer(Modifier.width(10.dp))
        FaIconView(Fa.chevronDown, 12.dp, Green900, Modifier.rotate(turn))
    }
}

/** The website's sidebar: its sections as rounded cells */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FiltersPanel(vm: MapViewModel, onLocate: () -> Unit, onClose: () -> Unit) {
    val focus = LocalFocusManager.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Color.White.copy(alpha = 0.3f)).border(1.dp, Line, shape)
            .padding(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SideSection {
            // Locate Me at the very top, above the place search (usability test, 31 Oct)
            PrimaryButton(if (vm.locating) "Finding you…" else "Locate Me", Fa.locationCrosshairs, onLocate, enabled = !vm.locating)
            Spacer(Modifier.height(16.dp))
            SideTitle("Search Location", Fa.locationDot)
            var placeText by rememberSaveable { mutableStateOf("") }
            SearchField(
                value = placeText,
                onValueChange = { placeText = it; vm.suggestPlaces(it) },
                placeholder = "Search a place",
                onSearch = { focus.clearFocus(); vm.findPlace(placeText) },
                busy = vm.findingPlace,
            )
            if (vm.placeHits.isNotEmpty() && placeText.isNotBlank()) {
                SuggestionBox {
                    vm.placeHits.forEach { p ->
                        SuggestionRow({ FaIconView(Fa.locationDot, 13.dp, Muted) }, p.name, p.area) {
                            placeText = p.name
                            focus.clearFocus()
                            vm.choosePlace(Place(p.name, p.lat, p.lng))
                        }
                    }
                }
            }

            SubTitle("Search Radius", Fa.crosshairs)
            val radii = listOf(5, 10, 25, 50, 100)
            Segmented(radii.map { "$it km" }, radii.indexOf(vm.radiusKm), { vm.chooseRadius(radii[it]) }, fontSize = 11)

            SubTitle("Quick Locations", Fa.locationDot)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickPlaces.all.forEach { p ->
                    IosChip(p.label, active = vm.species == null && vm.place.name == p.name, onClick = { placeText = ""; vm.choosePlace(p) })
                }
            }

            SubTitle("Number of Records", Fa.listOl)
            val limits = listOf(30, 75, 150, 300)
            Segmented(limits.map { "$it" }, limits.indexOf(vm.limit), { vm.chooseLimit(limits[it]) })
            LimitSlider(vm.limit, vm::chooseLimit)
        }

        SideSection("Find an Animal", Fa.paw) {
            AnimalSearch(vm, onDone = onClose)
        }

        SideSection("Animal Groups", Fa.paw) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MapGroup.entries.forEach { g ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        GroupIcon(g, 18.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(g.label, fontSize = 14.sp, color = TextColor, modifier = Modifier.weight(1f))
                        IosSwitch(g in vm.groups) { vm.toggleGroup(g) }
                    }
                }
            }
        }

        SideSection("Observation Date", Fa.calendarDaysOutline) {
            DateRange(vm.fromDate, vm.toDate, vm::setDates)
        }
    }
}

/** A smaller title inside a cell (.side-subtitle) */
@Composable
private fun SubTitle(title: String, icon: FaIcon) {
    Row(Modifier.padding(top = 18.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        FaIconBox(icon, 14.dp, Color(0xFF1F2937), box = 18.dp)
        Spacer(Modifier.width(9.dp))
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

/** "Or choose any number": a thin track and a big round white knob, 30 to 1000 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LimitSlider(limit: Int, onDone: (Int) -> Unit) {
    var value by remember(limit) { mutableFloatStateOf(limit.toFloat()) }
    Column(Modifier.padding(top = 12.dp)) {
        Text(
            buildAnnotatedString {
                append("Or choose any number: ")
                withStyle(SpanStyle(color = Green, fontWeight = FontWeight.Bold)) { append("${value.toInt()}") }
                append(" records")
            },
            fontSize = 12.sp, color = TextColor,
        )
        Slider(
            value = value,
            onValueChange = { value = (it / 5f).toInt() * 5f },
            onValueChangeFinished = { onDone(value.toInt()) },
            valueRange = 30f..1000f,
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Green, inactiveTrackColor = Color(0x40787880)),
            thumb = {
                Box(Modifier.size(26.dp).softShadow(13.dp, blur = 8.dp, dy = 3.dp, color = Color(0x33000000)).clip(CircleShape).background(Color.White))
            },
            track = { state ->
                val f = ((state.value - state.valueRange.start) / (state.valueRange.endInclusive - state.valueRange.start)).coerceIn(0f, 1f)
                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x40787880))) {
                    Box(Modifier.fillMaxWidth(f).height(4.dp).background(Green))
                }
            },
            modifier = Modifier.height(32.dp),
        )
        Text("More than 300 records can take 20–40 seconds to load.", fontSize = 11.5.sp, color = Muted)
    }
}

/** Find an Animal: suggestions while typing; Enter shows every animal the word fits */
@Composable
private fun AnimalSearch(vm: MapViewModel, onDone: () -> Unit) {
    val focus = LocalFocusManager.current
    var text by rememberSaveable { mutableStateOf(vm.animalFilter?.query.orEmpty()) }

    SearchField(
        value = text,
        onValueChange = {
            text = it
            vm.suggestAnimals(it)
            if (it.isBlank() && vm.animalFilter != null) vm.showAnimals(null)
        },
        placeholder = "Search an animal",
        onSearch = {
            focus.clearFocus()
            vm.findAnimals(text, onFound = onDone)
        },
    )
    if (vm.animalHits.isNotEmpty()) {
        SuggestionBox {
            vm.animalHits.forEach { a ->
                SuggestionRow(
                    icon = { if (a.className != null) GroupIcon(MapGroup.of(a.className), 16.dp) else FaIconView(Fa.paw, 13.dp, Muted) },
                    main = a.displayName,
                    sub = listOfNotNull(a.scientific.takeIf { it != a.displayName }, a.korean.firstOrNull()).joinToString(" · "),
                ) {
                    text = a.displayName
                    focus.clearFocus()
                    vm.pickAnimal(a)
                    onDone()
                }
            }
        }
    }
}

/** Observation Date: from → to, each opens a calendar; "Clear dates" when one is set */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRange(from: String?, to: String?, onChange: (String?, String?) -> Unit) {
    var picking by remember { mutableStateOf<String?>(null) }   // "from" or "to"
    Row(verticalAlignment = Alignment.CenterVertically) {
        DateBox(from, Modifier.weight(1f)) { picking = "from" }
        Spacer(Modifier.width(6.dp))
        FaIconView(Fa.arrowRight, 11.dp, Faint)
        Spacer(Modifier.width(6.dp))
        DateBox(to, Modifier.weight(1f)) { picking = "to" }
    }
    if (from != null || to != null) {
        Text(
            "Clear dates", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Green,
            modifier = Modifier.padding(top = 10.dp).clip(RoundedCornerShape(50)).clickable { onChange(null, null) }.padding(horizontal = 4.dp, vertical = 2.dp),
        )
    }
    val which = picking ?: return
    val state = rememberDatePickerState(initialSelectedDateMillis = (if (which == "from") from else to)?.let(::parseDay))
    DatePickerDialog(
        onDismissRequest = { picking = null },
        confirmButton = {
            TextButton(onClick = {
                val day = state.selectedDateMillis?.let(::formatDay)
                picking = null
                if (which == "from") onChange(day, to) else onChange(from, day)
            }) { Text("OK", color = Green) }
        },
        dismissButton = { TextButton(onClick = { picking = null }) { Text("Cancel", color = Green) } },
    ) { DatePicker(state = state) }
}

@Composable
private fun DateBox(day: String?, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(34.dp).clip(RoundedCornerShape(10.dp)).background(IosFill).clickable(onClick = onClick).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(day ?: "yyyy-mm-dd", fontSize = 12.sp, color = if (day != null) Ink else Muted, modifier = Modifier.weight(1f))
        FaIconView(Fa.calendarDaysOutline, 11.dp, Ink)
    }
}

private val dayFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
private fun formatDay(millis: Long): String = dayFormat.format(Date(millis))
private fun parseDay(day: String): Long? = runCatching { dayFormat.parse(day)?.time }.getOrNull()

// =============================================================================
// "✓ Showing …" and the messages
// =============================================================================

/** What the map shows, always above it: "✓ Showing Ulsan · 10 km · all animals · max 75" */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusBar(vm: MapViewModel) {
    val shape = RoundedCornerShape(20.dp)
    val data = (vm.result as? Load.Ready)?.data
    FlowRow(
        Modifier.fillMaxWidth().clip(shape).background(Color(0xB3F0F7F2)).border(1.dp, Green100, shape).padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FaIconView(Fa.check, 13.dp, Green)
            Spacer(Modifier.width(6.dp))
            Text("Showing", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Green)
        }
        Text(vm.summary, fontSize = 13.5.sp, color = TextColor)
        vm.animalFilter?.let { f ->
            val names = f.animals.map { it.name }
            Text(
                if (names.isEmpty()) "\"${f.query}\": no animal of that name" else
                    "\"${f.query}\": " + names.take(3).joinToString(", ") + if (names.size > 3) " + ${names.size - 3} more" else "",
                fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Green900,
            )
        }
        if (data != null) {
            Text(
                "${data.count} sightings · ${data.results.mapNotNull { it.speciesKey }.toSet().size} species",
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Green,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White).border(1.dp, Green100, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            )
        }
        if (vm.animalFilter != null || vm.species != null) {
            Row(
                Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Green, RoundedCornerShape(12.dp))
                    .clickable { if (vm.species != null) vm.clearSpecies() else vm.showAnimals(null) }.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FaIconView(Fa.xmark, 11.dp, Green)
                Spacer(Modifier.width(6.dp))
                Text("Show all animals", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Green)
            }
        }
    }
}

/** A message at the top for 5 seconds, like a phone notification (.toast) */
@Composable
private fun Toast(message: String?, onDone: () -> Unit, modifier: Modifier) {
    LaunchedEffect(message) {
        if (message != null) { delay(5_000); onDone() }
    }
    AnimatedVisibility(visible = message != null, modifier = modifier.padding(12.dp)) {
        Text(
            message.orEmpty(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 21.sp,
            modifier = Modifier.softShadow(22.dp, blur = 30.dp, dy = 14.dp, color = Color(0x40000000)).clip(RoundedCornerShape(22.dp))
                .background(Color(0xE61C1C1E)).clickable(onClick = onDone).padding(horizontal = 20.dp, vertical = 14.dp),
        )
    }
}

// =============================================================================
// The map
// =============================================================================

@Composable
private fun MapCard(vm: MapViewModel, onLocate: () -> Unit) {
    val context = LocalContext.current
    val mapView = remember { ScrollFriendlyMapView(context) }
    var baseMap by rememberSaveable { mutableStateOf(BaseMap.Street) }
    val data = (vm.result as? Load.Ready)?.data
    val shape = RoundedCornerShape(20.dp)

    Box(
        Modifier.fillMaxWidth().height(380.dp).softShadow(20.dp).clip(shape).border(1.dp, Color.White.copy(alpha = 0.7f), shape).clipToBounds(),
    ) {
        OsmMap(
            mapView = mapView,
            baseMap = baseMap,
            centerLat = vm.place.lat, centerLng = vm.place.lng, radiusKm = vm.radiusKm,
            sightings = data?.results.orEmpty(), selected = vm.selected, onSelect = vm::select,
            wholeKorea = vm.species != null,
            myLocation = vm.myLocation,
        )

        // Street / Satellite / Topographic
        Segmented(
            BaseMap.entries.map { it.label }, baseMap.ordinal, { baseMap = BaseMap.entries[it] },
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp).width(262.dp)
                .softShadow(12.dp, blur = 18.dp, dy = 6.dp, color = Color(0x240F172A)),
            height = 38.dp, fontSize = 12, track = Color.White.copy(alpha = 0.72f), radius = 12.dp,
        )

        // zoom and recenter
        Column(Modifier.align(Alignment.CenterStart).padding(start = 12.dp)) {
            MapButton(Fa.plus, { mapView.controller.zoomIn() }, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            Box(Modifier.width(38.dp).height(1.dp).background(IosSep))
            MapButton(Fa.minus, { mapView.controller.zoomOut() }, RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
            Spacer(Modifier.height(12.dp))
            MapButton(Fa.crosshairs, {
                if (vm.species != null) onLocate() else {
                    mapView.controller.animateTo(GeoPoint(vm.place.lat, vm.place.lng), zoomFor(vm.radiusKm), 600L)
                }
            }, RoundedCornerShape(50))
        }

        Legend(vm, Modifier.align(Alignment.BottomStart).padding(10.dp))
        Text(
            baseMap.credit + " · GBIF.org", fontSize = 9.sp, color = Color(0xFF334155),
            modifier = Modifier.align(Alignment.BottomEnd).background(Color.White.copy(alpha = 0.75f)).padding(horizontal = 4.dp, vertical = 1.dp),
        )

        if (vm.result is Load.Loading) MapLoader()
    }
}

/** "Loading GBIF data...": a spinner over the map (.map-loading) */
@Composable
private fun MapLoader() {
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(6_000); slow = true }
    Column(
        Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.55f)).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(Modifier.size(34.dp), color = Green, trackColor = Green100, strokeWidth = 3.dp)
        Spacer(Modifier.height(10.dp))
        Text("Loading GBIF data...", fontWeight = FontWeight.SemiBold, color = Green900, fontSize = 14.sp)
        if (slow) {
            Text("The free server is waking up. The first search can take up to a minute.",
                fontSize = 12.sp, color = Green900, modifier = Modifier.padding(top = 6.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

/** The compact legend in the bottom-left corner; a tap switches that group on or off */
@Composable
private fun Legend(vm: MapViewModel, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.softShadow(16.dp, blur = 18.dp, dy = 6.dp, color = Color(0x240F172A)).clip(shape).background(Color.White.copy(alpha = 0.72f))
            .border(1.dp, Color.White.copy(alpha = 0.7f), shape).padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
        MapGroup.entries.chunked(2).forEach { pair ->
            Row {
                pair.forEach { g ->
                    Row(
                        Modifier.width(96.dp).clip(RoundedCornerShape(10.dp)).clickable { vm.toggleGroup(g) }
                            .alpha(if (g in vm.groups) 1f else 0.45f).padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GroupIcon(g, 15.dp)
                        Spacer(Modifier.width(5.dp))
                        Text(g.label, fontSize = 10.5.sp, color = Ink, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** osmdroid's map, which lets the page scroll only when the finger is not on the map */
private class ScrollFriendlyMapView(context: Context) : MapView(context) {
    init {
        setMultiTouchControls(true)
        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        minZoomLevel = 5.0
        isTilesScaledToDpi = true
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) parent?.requestDisallowInterceptTouchEvent(true)
        return super.dispatchTouchEvent(event)
    }
}

/** About zoom 13 for 5 km, 9 for 100 km, so the whole circle fits */
private fun zoomFor(radiusKm: Int): Double = 13.0 - ln(radiusKm / 5.0) / ln(2.0)

/** The map inside Compose: base map, the search circle, one pin per sighting and the scale */
@Composable
private fun OsmMap(
    mapView: MapView,
    baseMap: BaseMap,
    centerLat: Double, centerLng: Double, radiusKm: Int,
    sightings: List<Sighting>, selected: Sighting?, onSelect: (Sighting) -> Unit,
    wholeKorea: Boolean,
    myLocation: Pair<Double, Double>?,
) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val scale = remember {
        ScaleBarOverlay(mapView).apply {
            setAlignBottom(true)
            setAlignRight(true)
            setScaleBarOffset((14 * density).toInt(), (22 * density).toInt())
        }
    }
    val drawn = remember { mutableListOf<Overlay>() }

    // osmdroid needs to know when the screen pauses and resumes
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); mapView.onDetach() }
    }

    LaunchedEffect(baseMap) { mapView.setTileSource(baseMap.tiles) }

    // Move to the place and fit the radius
    LaunchedEffect(centerLat, centerLng, radiusKm, wholeKorea) {
        if (wholeKorea) {
            mapView.controller.setZoom(6.6)
            mapView.controller.setCenter(GeoPoint(36.3, 127.8))   // all of South Korea
        } else {
            mapView.controller.setZoom(zoomFor(radiusKm))
            mapView.controller.setCenter(GeoPoint(centerLat, centerLng))
        }
    }

    // One animal in all of Korea: zoom to where it was seen
    LaunchedEffect(sightings, wholeKorea) {
        val points = sightings.mapNotNull { s -> if (s.lat != null && s.lng != null) GeoPoint(s.lat, s.lng) else null }
        if (wholeKorea && points.size > 1) {
            mapView.post { mapView.zoomToBoundingBox(BoundingBox.fromGeoPoints(points).increaseByScale(1.2f), false) }
        }
    }

    // Redraw the circle, the pins and the blue dot when the results or the selection change
    LaunchedEffect(sightings, selected, centerLat, centerLng, radiusKm, wholeKorea, myLocation) {
        mapView.overlays.removeAll(drawn)
        drawn.clear()
        if (!wholeKorea) drawn += Polygon(mapView).apply {
            points = Polygon.pointsAsCircle(GeoPoint(centerLat, centerLng), radiusKm * 1000.0)
            fillPaint.color = Color(0xFF1D6FD8).copy(alpha = 0.06f).toArgb()
            outlinePaint.color = Color(0xFF1D6FD8).toArgb()
            outlinePaint.strokeWidth = 2f * density
            setOnClickListener { _, _, _ -> false }
            infoWindow = null
        }
        myLocation?.let { (lat, lng) ->
            drawn += Marker(mapView).apply {
                position = GeoPoint(lat, lng)
                icon = liveDot(context)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                infoWindow = null
                setOnMarkerClickListener { _, _ -> true }
            }
        }
        // the selected pin is added last, so it is drawn on top
        sightings.filter { it.lat != null && it.lng != null }.sortedBy { it == selected }.forEach { s ->
            val pin = pinFor(context, s.group, s == selected)
            drawn += Marker(mapView).apply {
                position = GeoPoint(s.lat!!, s.lng!!)
                icon = pin.drawable
                setAnchor(Marker.ANCHOR_CENTER, pin.anchorV)
                title = s.displayName
                infoWindow = null
                setOnMarkerClickListener { _, _ -> onSelect(s); true }
            }
        }
        mapView.overlays.addAll(drawn)
        if (scale !in mapView.overlays) mapView.overlays.add(scale)
        if (selected?.lat != null && selected.lng != null) mapView.controller.animateTo(GeoPoint(selected.lat, selected.lng))
        mapView.invalidate()
    }

    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize().clipToBounds())
}

// =============================================================================
// Recent Sightings
// =============================================================================

@Composable
private fun SightingsCard(vm: MapViewModel, onPick: (Sighting) -> Unit) {
    GlassCard(alpha = 0.7f) {
        Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 8.dp)) {
            val data = (vm.result as? Load.Ready)?.data
            val total = data?.results?.size ?: 0
            val start = vm.page * vm.pageSize
            val end = minOf(start + vm.pageSize, total)

            Row(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                FaIconView(Fa.binoculars, 20.dp, Green900)
                Spacer(Modifier.width(12.dp))
                Text("Recent Sightings", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f), lineHeight = 21.sp)
                Text(if (total > 0) "Showing ${start + 1}–$end of $total" else "Showing 0 of 0", fontSize = 12.sp, color = Muted,
                    modifier = Modifier.width(92.dp), lineHeight = 16.sp)
                PagerButton(Fa.chevronLeft, enabled = vm.page > 0) { vm.goToPage(vm.page - 1) }
                Spacer(Modifier.width(6.dp))
                PagerButton(Fa.chevronRight, enabled = end < total) { vm.goToPage(vm.page + 1) }
            }

            when (val r = vm.result) {
                Load.Loading -> Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = Green, strokeWidth = 3.dp)
                }
                is Load.Error -> Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(r.message, fontSize = 13.sp, color = TextColor, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    OutlineButton("Try again", Fa.clockRotateLeft, vm::search, fill = false)
                }
                is Load.Ready -> {
                    RecordsNote(vm, r.data)
                    if (r.data.results.isEmpty()) NoSightings(vm)
                    else SightingsTable(r.data.results.subList(start, end), vm.selected, onPick)
                }
            }
        }
    }
}

@Composable
private fun PagerButton(icon: FaIcon, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(28.dp).alpha(if (enabled) 1f else 0.4f).clip(CircleShape).background(Color.White.copy(alpha = 0.75f))
            .border(1.dp, Color(0x1A3C3C43), CircleShape).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { FaIconView(icon, 11.dp, Ink) }
}

/** "Showing 75 of 11,323 records in this area": explains why some animals are missing */
@Composable
private fun RecordsNote(vm: MapViewModel, data: SightingsResponse) {
    val text = when {
        data.fallback -> "GBIF can't be reached right now: these are sample records."
        data.total > data.count -> "Showing ${data.count} of ${data.total.grouped()} records in this area. " +
            if (vm.limit >= 1000) "1000 is the most one search can show: tick fewer animal groups or choose a smaller radius."
            else "To see other animals, tick fewer animal groups or choose more records."
        else -> null
    }
    if (text != null) NoteBox(text, Modifier.padding(start = 4.dp, end = 4.dp, bottom = 12.dp))
}

/** Nothing found: say so, with one-tap ways out (a bigger radius, no dates) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoSightings(vm: MapViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        EmptyMessage(Fa.paw, "No sightings found here with these settings.", Modifier.padding(bottom = 0.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 20.dp)) {
            val bigger = listOf(10, 25, 50, 100).firstOrNull { it > vm.radiusKm }
            if (bigger != null && vm.species == null) OutlineButton("Search $bigger km", Fa.crosshairs, { vm.chooseRadius(bigger) }, fill = false)
            if (vm.fromDate != null || vm.toDate != null) OutlineButton("Clear dates", Fa.calendarDaysOutline, { vm.setDates(null, null) }, fill = false)
        }
    }
}

/** The table on a phone: Photo, Species and Date (a tap on a row opens the rest in the profile) */
@Composable
private fun SightingsTable(rows: List<Sighting>, selected: Sighting?, onPick: (Sighting) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp)) {
        HeadCell("Photo", Modifier.width(62.dp))
        HeadCell("Species", Modifier.weight(1f))
        HeadCell("Date", Modifier.width(80.dp))
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(IosSep))
    rows.forEach { s ->
        Row(
            Modifier.fillMaxWidth().background(if (s == selected) Tint else Color.Transparent).clickable { onPick(s) }
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(62.dp)) { Thumb(s) }
            Column(Modifier.weight(1f).padding(end = 6.dp)) {
                Text(s.displayName, fontSize = 12.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(s.scientificName ?: s.latin, fontSize = 11.sp, fontStyle = FontStyle.Italic, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(s.eventDate?.take(10) ?: "N/A", fontSize = 11.5.sp, color = TextColor, modifier = Modifier.width(80.dp), maxLines = 1)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(IosSep))
    }
}

@Composable
private fun HeadCell(text: String, modifier: Modifier) {
    Text(text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Ink, modifier = modifier)
}

/** The small photo of a row, or the group's icon when there is none */
@Composable
private fun Thumb(s: Sighting) {
    val shape = RoundedCornerShape(4.dp)
    val url = sized(s.image, "small")
    if (url != null) {
        AsyncImage(
            model = url, contentDescription = s.displayName, contentScale = ContentScale.Crop,
            modifier = Modifier.size(width = 42.dp, height = 30.dp).clip(shape).background(Color(0xFFF1F5F9)),
        )
    } else {
        Box(Modifier.size(width = 42.dp, height = 30.dp).clip(shape).background(s.group.color), contentAlignment = Alignment.Center) {
            FaIconView(s.group.fa, 13.dp, Color.White)
        }
    }
}

/** iNaturalist photos come as "original" size; ask for a smaller one (sizedImage in app.js) */
private fun sized(url: String?, size: String): String? =
    url?.let { if ("inaturalist-open-data" in it) it.replace("/original.", "/$size.") else it }

// =============================================================================
// Species Profile
// =============================================================================

private val IUCN = mapOf(
    "LC" to Triple("Least Concern", Color(0xFF2F9E44), "not threatened"),
    "NT" to Triple("Near Threatened", Color(0xFF74B816), "may become threatened soon"),
    "VU" to Triple("Vulnerable", Color(0xFFF59F00), "at high risk of extinction in the wild"),
    "EN" to Triple("Endangered", Color(0xFFE8590C), "at very high risk of extinction in the wild"),
    "CR" to Triple("Critically Endangered", Color(0xFFE03131), "at extremely high risk of extinction in the wild"),
    "EW" to Triple("Extinct in the Wild", Color(0xFF862E9C), "survives only in captivity"),
    "EX" to Triple("Extinct", Color(0xFF212529), "no longer exists"),
    "DD" to Triple("Data Deficient", Color(0xFF868E96), "not enough data to judge"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileCard(vm: MapViewModel, modifier: Modifier, onPhotos: (Sighting) -> Unit, onEncyclopedia: (Long) -> Unit) {
    GlassCard(modifier, alpha = 0.7f) {
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 18.dp)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Species Profile", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                if (vm.selected != null) {
                    Box(Modifier.size(32.dp).clip(CircleShape).clickable { vm.select(null) }, contentAlignment = Alignment.Center) {
                        FaIconView(Fa.xmark, 16.dp, Ink)
                    }
                }
            }
            val s = vm.selected
            if (s == null) {
                EmptyMessage(Fa.binoculars, "Select a sighting on the map or in the table to see the species details.")
            } else {
                ProfileBody(vm, s, onPhotos, onEncyclopedia)
            }
        }
    }
}

/** The details of the selected sighting */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileBody(vm: MapViewModel, s: Sighting, onPhotos: (Sighting) -> Unit, onEncyclopedia: (Long) -> Unit) {
    val uri = LocalUriHandler.current
            val sp = vm.profileSpecies

            // photo, with "More photos"
            Box(Modifier.fillMaxWidth().height(165.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFF1F5F9))) {
                val photo = sized(s.image, "medium") ?: sp?.imageUrl
                if (photo != null) {
                    AsyncImage(model = photo, contentDescription = s.displayName, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clickable { onPhotos(s) })
                } else {
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        FaIconView(Fa.image, 26.dp, Muted)
                        Spacer(Modifier.height(8.dp))
                        Text(if (s.speciesKey != null && sp == null) "Searching GBIF media archive..." else "No photo available",
                            fontSize = 12.sp, color = Muted)
                    }
                }
                if (s.speciesKey != null || s.image != null) {
                    Row(
                        Modifier.align(Alignment.BottomEnd).padding(8.dp).clip(RoundedCornerShape(50)).background(Color(0xB8111827))
                            .clickable { onPhotos(s) }.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FaIconView(Fa.expand, 11.dp, Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("More photos", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            // group badge, name, scientific name, IUCN status
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(s.group.color).padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FaIconView(s.group.fa, 11.dp, Color.White)
                Spacer(Modifier.width(6.dp))
                Text(s.group.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
            Text(sp?.let { Names.display(it) } ?: s.displayName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Green900,
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
            Text(sp?.scientificName ?: s.scientificName ?: "Unclassified", fontSize = 13.sp, fontStyle = FontStyle.Italic, color = Muted)
            vm.profileIucn?.code?.let { IUCN[it] }?.let { (label, color, meaning) ->
                FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 10.dp, vertical = 3.dp))
                    Text("IUCN: $meaning", fontSize = 12.sp, color = Muted)
                }
            }
            Spacer(Modifier.height(14.dp))

            // classification
            val cls = sp?.className ?: s.taxonGroup?.takeIf { it != s.phylum }
            val speciesShort = sp?.species?.split(' ')?.let { if (it.size >= 2) "${it[0].first()}. ${it.drop(1).joinToString(" ")}" else it.joinToString(" ") }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xA6F8FAFC)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TaxonRow("Kingdom", sp?.kingdom ?: "Animalia")
                TaxonRow("Phylum", sp?.phylum ?: s.phylum)
                TaxonRow("Class", cls)
                TaxonRow("Order", sp?.orderName)
                TaxonRow("Family", sp?.family)
                TaxonRow("Genus", sp?.genus, italic = true)
                TaxonRow("Species", speciesShort, italic = true)
            }

            // when, where, last update
            Box(Modifier.padding(top = 16.dp).fillMaxWidth().height(1.dp).background(Line))
            Column(Modifier.padding(horizontal = 4.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                MetaRow(Fa.calendarDaysOutline, "Date Observed", s.eventDate?.take(10) ?: "N/A")
                MetaRow(Fa.locationDot, "Locality", listOfNotNull(s.locality, countryName(s.country)).joinToString(", ").ifBlank { "Not specified" })
                MetaRow(Fa.crosshairs, "Coordinates", if (s.lat != null && s.lng != null) "%.4f, %.4f".format(Locale.US, s.lat, s.lng) else "N/A") {
                    if (s.lat != null && s.lng != null) CopyButton("%.6f, %.6f".format(Locale.US, s.lat, s.lng))
                }
                MetaRow(Fa.clockRotateLeft, "Record Last Updated", s.updated?.take(10) ?: "N/A")
            }

            PrimaryButton("Explore on GBIF Network", Fa.arrowUpRightFromSquare, {
                uri.openUri(if (s.key != null) "https://www.gbif.org/occurrence/${s.key}" else sp?.gbifUrl ?: "https://www.gbif.org")
            })
            s.speciesKey?.let { key ->
                Spacer(Modifier.height(8.dp))
                OutlineButton("Read about it in the Encyclopedia", Fa.bookOpen, { onEncyclopedia(key) })
            }
}

@Composable
private fun TaxonRow(label: String, value: String?, italic: Boolean = false) {
    Row {
        Text(label, fontSize = 12.5.sp, color = Muted, modifier = Modifier.width(84.dp))
        Text(value ?: "—", fontSize = 12.5.sp, color = Ink, fontStyle = if (italic && value != null) FontStyle.Italic else FontStyle.Normal)
    }
}

@Composable
private fun MetaRow(icon: FaIcon, label: String, value: String, extra: @Composable () -> Unit = {}) {
    Row {
        Box(Modifier.width(18.dp).padding(top = 2.dp), contentAlignment = Alignment.TopCenter) { FaIconView(icon, 16.dp, Ink) }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, fontSize = 12.sp, color = Muted, modifier = Modifier.padding(bottom = 3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Ink, modifier = Modifier.weight(1f, fill = false))
                extra()
            }
        }
    }
}

/** Copies "lat, lng" for another map app */
@Composable
private fun CopyButton(text: String) {
    val context = LocalContext.current
    var copied by remember(text) { mutableStateOf(false) }
    LaunchedEffect(copied) { if (copied) { delay(2_000); copied = false } }
    val shape = RoundedCornerShape(50)
    Row(
        Modifier.padding(start = 8.dp).clip(shape).background(if (copied) Tint else Color.White)
            .border(1.dp, if (copied) Green else Line, shape)
            .clickable {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Coordinates", text))
                copied = true
            }
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FaIconView(if (copied) Fa.check else Fa.copyOutline, 10.dp, if (copied) Green else Muted)
        Spacer(Modifier.width(5.dp))
        Text(if (copied) "Copied" else "Copy", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (copied) Green else Muted)
    }
}

private fun countryName(code: String?): String? =
    code?.takeIf { it.length == 2 }?.let { Locale("", it).getDisplayCountry(Locale.ENGLISH).ifBlank { null } }

// =============================================================================
// Location
// =============================================================================

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

/**
 * The phone's position: the newest known one, or (Android 11+) a fresh one. Uses Android's own
 * LocationManager, so no Google Play services are needed. Gives null when it is not known.
 */
@SuppressLint("MissingPermission")
private fun currentLocation(context: Context, onResult: (Location?) -> Unit) {
    if (!hasLocationPermission(context)) return onResult(null)
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = lm.getProviders(true)
    val last = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }.maxByOrNull { it.time }
    val fresh = last != null && System.currentTimeMillis() - last.time < 10 * 60 * 1000
    val provider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER).firstOrNull { it in providers }
    if (fresh || provider == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return onResult(last)
    lm.getCurrentLocation(provider, null, ContextCompat.getMainExecutor(context)) { loc -> onResult(loc ?: last) }
}
