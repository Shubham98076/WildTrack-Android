package com.wildtrack.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wildtrack.app.data.AnimalIndex
import com.wildtrack.app.data.Favorites
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.about.AboutDialog
import com.wildtrack.app.ui.animal.AnimalScreen
import com.wildtrack.app.ui.common.HeaderTab
import com.wildtrack.app.ui.common.WildTrackHeader
import com.wildtrack.app.ui.group.GroupScreen
import com.wildtrack.app.ui.groups.GroupsScreen
import com.wildtrack.app.ui.map.MapScreen
import com.wildtrack.app.ui.map.SpeciesFilter
import com.wildtrack.app.ui.saved.SavedScreen
import com.wildtrack.app.ui.theme.AmberBg

/**
 * The screens of the app. Like the website on a phone, the header at the top has the pages in one
 * pill (Map, Encyclopedia, plus Saved) and ⓘ About; the Map is the first page.
 */
@Composable
fun WildTrackNavHost(repository: WildTrackRepository, animalIndex: AnimalIndex, favorites: Favorites) {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route
    val offline by repository.offline.collectAsState()
    var aboutOpen by rememberSaveable { mutableStateOf(false) }

    val tabRoutes = mapOf(HeaderTab.Map to "map", HeaderTab.Encyclopedia to "groups", HeaderTab.Saved to "saved")
    val tab = tabRoutes.entries.firstOrNull { it.value == route }?.key

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        // The header shows on the three main pages; the pages opened on top have a back arrow instead
        if (tab != null || route == null) {
            WildTrackHeader(
                current = tab,
                onTab = { t ->
                    nav.navigate(tabRoutes.getValue(t)) {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onAbout = { aboutOpen = true },
            )
        }
        // No internet: the screens show the copies saved on the phone
        if (offline) {
            Text(
                "⚠ Offline: showing saved data. Check your internet connection.",
                fontSize = 12.5.sp, color = Color(0xFF92400E),
                modifier = Modifier.fillMaxWidth().background(AmberBg).padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
        Box(Modifier.weight(1f)) {
            NavHost(navController = nav, startDestination = "map") {
                composable("map") {
                    MapScreen(repository = repository, animalIndex = animalIndex, onAnimal = { key -> nav.navigate("animal/$key") })
                }
                composable("groups") {
                    GroupsScreen(
                        animalIndex = animalIndex,
                        onGroup = { nav.navigate("group/${it.key}") },
                        onAnimal = { key, records -> nav.navigate("animal/$key?records=$records") },
                    )
                }
                composable("saved") {
                    SavedScreen(favorites = favorites, onAnimal = { key, records -> nav.navigate("animal/$key" + (records?.let { "?records=$it" } ?: "")) })
                }
                composable("group/{key}", arguments = listOf(navArgument("key") { type = NavType.StringType })) { entry ->
                    GroupScreen(
                        groupKey = entry.arguments?.getString("key").orEmpty(),
                        repository = repository,
                        onBack = { nav.popBackStack() },
                        onAnimal = { key, records -> nav.navigate("animal/$key?records=$records") },
                    )
                }
                composable(
                    "animal/{key}?records={records}",
                    arguments = listOf(
                        navArgument("key") { type = NavType.LongType },
                        navArgument("records") { type = NavType.LongType; defaultValue = -1L },
                    ),
                ) { entry ->
                    AnimalScreen(
                        speciesKey = entry.arguments?.getLong("key") ?: 0L,
                        records = entry.arguments?.getLong("records")?.takeIf { it >= 0 },
                        repository = repository,
                        favorites = favorites,
                        onBack = { nav.popBackStack() },
                        onMap = { key, name -> nav.navigate("speciesmap/$key?name=${android.net.Uri.encode(name)}") },
                    )
                }
                // "See … on the map": the map with only this animal, in all of South Korea
                composable(
                    "speciesmap/{key}?name={name}",
                    arguments = listOf(
                        navArgument("key") { type = NavType.LongType },
                        navArgument("name") { type = NavType.StringType; defaultValue = "" },
                    ),
                ) { entry ->
                    val key = entry.arguments?.getLong("key") ?: 0L
                    MapScreen(
                        repository = repository,
                        animalIndex = animalIndex,
                        onAnimal = { k -> if (k == key) nav.popBackStack() else nav.navigate("animal/$k") },
                        species = SpeciesFilter(key, entry.arguments?.getString("name").orEmpty()),
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }

    if (aboutOpen) AboutDialog(onClose = { aboutOpen = false })
}
