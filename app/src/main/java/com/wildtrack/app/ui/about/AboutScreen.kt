package com.wildtrack.app.ui.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wildtrack.app.BuildConfig
import com.wildtrack.app.ui.common.PawIcon
import com.wildtrack.app.ui.common.SectionLabel
import com.wildtrack.app.ui.common.WildTrackTopBar
import com.wildtrack.app.ui.common.WtCard
import com.wildtrack.app.ui.theme.Green
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor

/** What WildTrack is, where its data comes from (with licences) and who made it */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(containerColor = Color.Transparent, topBar = { WildTrackTopBar(title = "About", onBack = onBack) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WtCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PawIcon(size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("WildTrack", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Green900)
                            Text("Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, color = Muted)
                        }
                    }
                    Text(
                        "See which animals have really been recorded near any place in South Korea: on a map, in an encyclopedia " +
                            "of the best-known animals, with photos, sounds and the best months to see them.",
                        style = MaterialTheme.typography.bodyMedium, color = TextColor,
                    )
                    Text("No account, no ads, and nothing about you is collected. Your location is only used when you tap \"Near me\".",
                        style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }

            Section("Data and credits", listOf(
                Item("GBIF – Global Biodiversity Information Facility", "Animal records, photos, sounds and maps from many data publishers. Each photo and sound shows its author and licence.", "https://www.gbif.org"),
                Item("iNaturalist and other GBIF publishers", "Most photos and sounds come from their volunteers.", "https://www.inaturalist.org"),
                Item("Wikipedia", "Animal descriptions (CC BY-SA 4.0).", "https://www.wikipedia.org"),
                Item("OpenStreetMap contributors", "The map (Open Database License).", "https://www.openstreetmap.org/copyright"),
                Item("IUCN Red List", "Conservation status, through GBIF.", "https://www.iucnredlist.org"),
                Item("Inter font", "By Rasmus Andersson (SIL Open Font License 1.1).", "https://rsms.me/inter/"),
            ))

            Section("Made by", listOf(
                Item("Singh Shubham Kumar", "Android app (Kotlin, Jetpack Compose).", "https://github.com/Shubham98076/WildTrack-Android"),
                Item("WildTrack website and API", "Capstone project CAPR-F2026, Group 3: Gupta Aman Kumar, Singh Shubham Kumar and Paudel Amrit.", "https://wildtrack-lq88.onrender.com"),
            ))
        }
    }
}

private data class Item(val title: String, val text: String, val url: String)

@Composable
private fun Section(title: String, items: List<Item>) {
    val uri = LocalUriHandler.current
    WtCard {
        SectionLabel(title, Modifier.padding(start = 16.dp, top = 14.dp, bottom = 4.dp))
        items.forEach { item ->
            Column(Modifier.fillMaxWidth().clickable { uri.openUri(item.url) }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(item.title + "  ↗", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Green)
                Text(item.text, style = MaterialTheme.typography.bodySmall, color = TextColor)
            }
        }
        Spacer(Modifier.padding(bottom = 8.dp))
    }
}
