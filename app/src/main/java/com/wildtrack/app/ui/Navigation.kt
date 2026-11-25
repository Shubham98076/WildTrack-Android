package com.wildtrack.app.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.wildtrack.app.ui.theme.Green100
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Muted
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.wildtrack.app.ui.saved.SavedScreen
import com.wildtrack.app.ui.about.AboutScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import com.wildtrack.app.ui.theme.AmberBg
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.animal.AnimalScreen
import com.wildtrack.app.ui.group.GroupScreen
import com.wildtrack.app.ui.groups.GroupsScreen
import com.wildtrack.app.ui.map.MapScreen
import com.wildtrack.app.ui.map.SpeciesFilter

/**
 * The screens of the app. Two tabs at the bottom (Encyclopedia and Map, like the website's two
 * pages); from either one you can open an animal.
 */
@Composable
fun WildTrackNavHost(repository: WildTrackRepository, animalIndex: AnimalIndex, favorites: Favorites) {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route
    val tabs = listOf(Triple("groups", "📖", "Encyclopedia"), Triple("map", "🗺️", "Map"), Triple("saved", "♥", "Saved"))
    val offline by repository.offline.collectAsState()

    Scaffold(
        bottomBar = {
          Column {
            // No internet: the screens show the copies saved on the phone
            if (offline) {
                Text(
                    "⚠ Offline: showing saved data. Check your internet connection.",
                    style = MaterialTheme.typography.labelMedium, color = Color(0xFF92400E),
                    modifier = Modifier.fillMaxWidth().background(AmberBg).padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            if (tabs.any { it.first == route }) {
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    tabs.forEach { (r, icon, label) ->
                        NavigationBarItem(
                            selected = route == r,
                            onClick = {
                                nav.navigate(r) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(icon, fontSize = 20.sp) },
                            label = { Text(label, fontWeight = if (route == r) FontWeight.SemiBold else FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Green100,
                                selectedTextColor = Green900,
                                unselectedTextColor = Muted,
                            ),
                        )
                    }
                }
            }
          }
        },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
    ) { outer ->
        NavHost(navController = nav, startDestination = "groups", modifier = Modifier.padding(outer).consumeWindowInsets(outer)) {
            composable("groups") {
                GroupsScreen(
                    animalIndex = animalIndex,
                    onGroup = { nav.navigate("group/${it.key}") },
                    onAnimal = { key, records -> nav.navigate("animal/$key?records=$records") },
                    onAbout = { nav.navigate("about") },
                )
            }
            composable("about") { AboutScreen(onBack = { nav.popBackStack() }) }
            composable("saved") {
                SavedScreen(favorites = favorites, onAnimal = { key, records -> nav.navigate("animal/$key" + (records?.let { "?records=$it" } ?: "")) },
                    onAbout = { nav.navigate("about") })
            }
            composable("map") {
                MapScreen(repository = repository, onAnimal = { key -> nav.navigate("animal/$key") }, onAbout = { nav.navigate("about") })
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
                    onAnimal = { k -> if (k == key) nav.popBackStack() else nav.navigate("animal/$k") },
                    species = SpeciesFilter(key, entry.arguments?.getString("name").orEmpty()),
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}
