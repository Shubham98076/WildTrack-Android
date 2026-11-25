package com.wildtrack.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.animal.AnimalScreen
import com.wildtrack.app.ui.group.GroupScreen
import com.wildtrack.app.ui.groups.GroupsScreen

/** The screens of the app: groups → animals of a group → one animal */
@Composable
fun WildTrackNavHost(repository: WildTrackRepository) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "groups") {
        composable("groups") {
            GroupsScreen(onGroup = { nav.navigate("group/${it.key}") })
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
                onBack = { nav.popBackStack() },
            )
        }
    }
}
