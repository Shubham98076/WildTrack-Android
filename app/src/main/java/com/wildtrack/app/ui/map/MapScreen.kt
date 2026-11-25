package com.wildtrack.app.ui.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.wildtrack.app.data.MapGroup
import com.wildtrack.app.data.QuickPlaces
import com.wildtrack.app.data.Sighting
import com.wildtrack.app.data.SightingsResponse
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.PillChip
import com.wildtrack.app.ui.common.WildTrackTopBar
import com.wildtrack.app.ui.common.WtCard
import com.wildtrack.app.ui.common.grouped
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Line
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor
import com.wildtrack.app.ui.theme.Tint
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import kotlin.math.ln

/**
 * The Map page: choose a place, a radius and animal groups, and see the animals recorded there
 * as coloured pins and in a list, laid out like the website's Map page.
 */
@Composable
fun MapScreen(
    repository: WildTrackRepository,
    onAnimal: (speciesKey: Long) -> Unit,
    species: SpeciesFilter? = null,
    onBack: (() -> Unit)? = null,
    onAbout: (() -> Unit)? = null,
) {
    val vm: MapViewModel = viewModel(
        key = species?.let { "map-${it.key}" } ?: "map",
        factory = viewModelFactory { initializer { MapViewModel(repository, species) } },
    )
    val focus = LocalFocusManager.current
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    // Phones: the place, radius and group chips fold away (as on the website), so the list has room
    var filtersOpen by rememberSaveable { mutableStateOf(false) }

    // "Near me": ask for the location permission once, then use the phone's position
    val askLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) currentLocation(context) { vm.useMyLocation(it?.latitude, it?.longitude) }
        else vm.useMyLocation(null, null)
    }
    val nearMe = {
        query = ""
        if (hasLocationPermission(context)) currentLocation(context) { vm.useMyLocation(it?.latitude, it?.longitude) }
        else askLocation.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { WildTrackTopBar(title = if (onBack != null) vm.species?.name ?: "Map" else "Map", onBack = onBack, onInfo = onAbout) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Spacer(Modifier.size(0.dp))

            // ---- Search controls (the website's left sidebar) ----
            WtCard {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        leadingIcon = { if (vm.findingPlace) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("📍") },
                        placeholder = { Text("Search a place", maxLines = 1) },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFEEF1F4),
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Green,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); vm.findPlace(query) }),
                        supportingText = if (vm.placeError != null) {
                            { Text(vm.placeError.orEmpty(), color = MaterialTheme.colorScheme.error) }
                        } else null,
                    )
                    AnimatedVisibility(visible = filtersOpen) {
                      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vm.species?.let { sp ->
                        // One animal in all of South Korea; tapping the chip goes back to the normal map
                        PillChip("Only: ${sp.name}  ✕", selected = true, onClick = vm::clearSpecies)
                    }
                    ChipRow {
                        PillChip("◎ Near me", selected = vm.species == null && vm.place.name == "Near me", onClick = nearMe)
                        QuickPlaces.all.forEach { p ->
                            PillChip(p.name, selected = vm.species == null && vm.place.name == p.name, onClick = { query = ""; vm.choosePlace(p) })
                        }
                    }
                    ChipRow {
                        listOf(5, 10, 25, 50, 100).forEach { km ->
                            PillChip("$km km", selected = vm.radiusKm == km, onClick = { vm.chooseRadius(km) })
                        }
                    }
                    ChipRow {
                        MapGroup.entries.forEach { g ->
                            PillChip("${g.emoji} ${g.label}", selected = g in vm.groups, onClick = { vm.toggleGroup(g) })
                        }
                    }
                      }
                    }
                }
            }

            // ---- "Showing …" bar above the map ----
            val data = (vm.result as? Load.Ready)?.data
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.85f))
                    .border(1.dp, Line, RoundedCornerShape(50)).clickable { filtersOpen = !filtersOpen }
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (vm.result is Load.Loading) {
                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Searching GBIF…", style = MaterialTheme.typography.labelMedium, color = TextColor)
                } else {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = Green, fontWeight = FontWeight.Bold)) { append("✓ Showing  ") }
                            val sp = vm.species
                            if (sp != null) {
                                append("${sp.name} · all of South Korea")
                            } else {
                                append("${vm.place.name} · ${vm.radiusKm} km · ")
                                append(if (vm.groups.size == MapGroup.entries.size) "all animals" else vm.groups.joinToString(", ") { it.label.lowercase() })
                            }
                            if (data != null) {
                                withStyle(SpanStyle(color = Green900, fontWeight = FontWeight.SemiBold)) {
                                    append("  ·  ${data.count} sightings · ${data.results.mapNotNull { it.speciesKey }.toSet().size} species")
                                }
                            }
                        },
                        style = MaterialTheme.typography.labelMedium, color = TextColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (vm.result is Load.Loading) Spacer(Modifier.weight(1f))
                Text(
                    if (filtersOpen) "Filters ▴" else "Filters ▾",
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.White,
                    modifier = Modifier.padding(start = 8.dp).clip(RoundedCornerShape(50)).background(Green).padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            // ---- Map, in a rounded card (clipToBounds: osmdroid draws outside its box otherwise) ----
            val sightings = data?.results.orEmpty()
            Box(
                Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(16.dp)).border(1.dp, Line, RoundedCornerShape(16.dp)).clipToBounds(),
            ) {
                OsmMap(
                    centerLat = vm.place.lat, centerLng = vm.place.lng, radiusKm = vm.radiusKm,
                    sightings = sightings, selected = vm.selected, onSelect = { vm.selected = it },
                    wholeKorea = vm.species != null,
                )
                Legend(Modifier.align(Alignment.BottomStart).padding(8.dp))
                Text(
                    "© OpenStreetMap contributors · GBIF.org",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.BottomEnd).background(Color.White.copy(alpha = 0.8f)).padding(horizontal = 4.dp),
                    color = Color.DarkGray,
                )
            }

            // ---- Recent Sightings ----
            WtCard(Modifier.fillMaxWidth().weight(0.9f)) {
                when (val r = vm.result) {
                    Load.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    is Load.Error -> Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(r.message, color = TextColor)
                        Spacer(Modifier.size(8.dp))
                        PillChip("Try again", selected = true, onClick = vm::search)
                    }
                    is Load.Ready -> SightingList(r.data, vm.limit, vm.selected, onSelect = { vm.selected = it }, onAnimal = onAnimal)
                }
            }
            Spacer(Modifier.size(2.dp))
        }
    }
}

/** The "Animal Groups" key on the map */
@Composable
private fun Legend(modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.88f)).border(1.dp, Line, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        // compact, in two columns (the website's phone layout)
        MapGroup.entries.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { g ->
                    Row(Modifier.width(82.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(g.color))
                        Spacer(Modifier.width(4.dp))
                        Text(g.label, style = MaterialTheme.typography.labelSmall, color = TextColor, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { content() }
}

@Composable
private fun SightingList(data: SightingsResponse, limit: Int, selected: Sighting?, onSelect: (Sighting) -> Unit, onAnimal: (Long) -> Unit) {
    val listState = rememberLazyListState()
    // A pin tapped on the map scrolls its row into view
    LaunchedEffect(selected) {
        val i = data.results.indexOf(selected)
        if (i >= 0) listState.animateScrollToItem(i + 1)
    }
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        item {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text("🔭  Recent Sightings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Green900)
                val note = when {
                    data.fallback -> "GBIF can't be reached right now: these are sample records."
                    data.results.isEmpty() -> "No animals were recorded here. Try a bigger radius or other groups."
                    data.total > data.count -> "Showing ${data.count} of ${data.total.grouped()} records in this area, newest first."
                    else -> "${data.count} records, newest first."
                }
                Text(note, style = MaterialTheme.typography.labelMedium, color = Green900,
                    modifier = Modifier.padding(top = 6.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Tint).padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
        items(data.results, key = { it.key ?: it.hashCode().toLong() }) { s ->
            SightingRow(s, selected = s == selected, onClick = { onSelect(s) }, onOpen = { s.speciesKey?.let(onAnimal) })
        }
    }
}

@Composable
private fun SightingRow(s: Sighting, selected: Boolean, onClick: () -> Unit, onOpen: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).background(if (selected) Tint else Color.Transparent)) {
        HorizontalDivider(color = Line)
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(s.group.color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                if (s.image != null) {
                    AsyncImage(model = s.image, contentDescription = s.displayName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(s.group.emoji)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(s.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Green900,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (s.latin != s.displayName) {
                    Text(s.latin, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = Muted,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(listOfNotNull(s.eventDate?.take(10), s.locality).joinToString(" · "), style = MaterialTheme.typography.labelSmall,
                    color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                s.group.label,
                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = s.group.color,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(s.group.color.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 2.dp),
            )
            if (selected && s.speciesKey != null) {
                Spacer(Modifier.width(8.dp))
                PillChip("View", selected = true, onClick = onOpen)
            }
        }
    }
}

/** The osmdroid map inside Compose: base map, the search circle and one coloured pin per sighting */
@Composable
private fun OsmMap(
    centerLat: Double, centerLng: Double, radiusKm: Int,
    sightings: List<Sighting>, selected: Sighting?, onSelect: (Sighting) -> Unit,
    wholeKorea: Boolean = false,
) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 6.0
        }
    }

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

    // Move to the place and fit the radius: about zoom 13 for 5 km, 9 for 100 km
    LaunchedEffect(centerLat, centerLng, radiusKm, wholeKorea) {
        if (wholeKorea) {
            mapView.controller.setZoom(6.6)
            mapView.controller.setCenter(GeoPoint(36.3, 127.8))   // all of South Korea
        } else {
            mapView.controller.setZoom(13.0 - ln(radiusKm / 5.0) / ln(2.0))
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

    // Redraw the circle and the pins when the results or the selection change
    LaunchedEffect(sightings, selected, centerLat, centerLng, radiusKm, wholeKorea) {
        mapView.overlays.clear()
        if (!wholeKorea) mapView.overlays.add(Polygon(mapView).apply {
            points = Polygon.pointsAsCircle(GeoPoint(centerLat, centerLng), radiusKm * 1000.0)
            fillPaint.color = Color(0xFF1B6B45).copy(alpha = 0.06f).toArgb()
            outlinePaint.color = Color(0xFF1D7FE0).toArgb()
            outlinePaint.strokeWidth = 2f * density
            setOnClickListener { _, _, _ -> false }
            infoWindow = null
        })
        // the selected pin is added last, so it is drawn on top
        sightings.filter { it.lat != null && it.lng != null }.sortedBy { it == selected }.forEach { s ->
            val isSelected = s == selected
            val size = ((if (isSelected) 30 else 22) * density).toInt()
            val dot = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(s.group.color.toArgb())
                setStroke((3 * density).toInt(), android.graphics.Color.WHITE)
                setSize(size, size)
            }
            val marker = Marker(mapView).apply {
                position = GeoPoint(s.lat!!, s.lng!!)
                icon = dot
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = s.displayName
                infoWindow = null
                setOnMarkerClickListener { _, _ -> onSelect(s); true }
            }
            mapView.overlays.add(marker)
        }
        if (selected?.lat != null && selected.lng != null) mapView.controller.animateTo(GeoPoint(selected.lat, selected.lng))
        mapView.invalidate()
    }

    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize().clipToBounds())
}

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
