package com.wildtrack.app.ui.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.wildtrack.app.BuildConfig
import com.wildtrack.app.ui.common.GlassCard
import com.wildtrack.app.ui.common.PrimaryButton
import com.wildtrack.app.ui.theme.Green900
import com.wildtrack.app.ui.theme.Muted
import com.wildtrack.app.ui.theme.TextColor

/** The website's About window (partials/header.php), with the app's own credits added */
@Composable
fun AboutDialog(onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        GlassCard(alpha = 0.96f, radius = 28.dp) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp)) {
                Text("About WildTrack", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Green900)
                Spacer(Modifier.height(10.dp))
                Text(
                    "WildTrack shows real animal sightings recorded near any place, using open data from the " +
                        "Global Biodiversity Information Facility (GBIF). The Encyclopedia describes the most " +
                        "recorded animals in each group, with summaries from Wikipedia. No account is needed.",
                    fontSize = 13.5.sp, lineHeight = 21.sp, color = TextColor,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "CAPR-F2026 Capstone • Group 3: Gupta Aman Kumar, Singh Shubham Kumar, Paudel Amrit.\n" +
                        "Occurrence data: GBIF.org • Summaries: Wikipedia (CC BY-SA) • Maps: © OpenStreetMap contributors, Esri • " +
                        "Place search: Nominatim, Photon (komoot).",
                    fontSize = 12.sp, lineHeight = 19.sp, color = Muted,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Android app ${BuildConfig.VERSION_NAME} by Singh Shubham Kumar • Icons: Font Awesome (CC BY 4.0) • " +
                        "Font: Inter (SIL OFL 1.1). Your location is only used when you tap Locate Me.",
                    fontSize = 12.sp, lineHeight = 19.sp, color = Muted,
                )
                Spacer(Modifier.height(18.dp))
                PrimaryButton("Close", null, onClose, Modifier.fillMaxWidth())
            }
        }
    }
}
