package com.wildtrack.app.data

import androidx.compose.ui.graphics.Color

/** The six groups of the Map page, with the same GBIF keys and colours as the website (app.js) */
enum class MapGroup(val label: String, val emoji: String, val color: Color, val taxa: List<Int>) {
    Mammals("Mammals", "🐾", Color(0xFFF28C1B), listOf(359)),
    Birds("Birds", "🐦", Color(0xFF1D7FE0), listOf(212)),
    Reptiles("Reptiles", "🦎", Color(0xFF43A047), listOf(11592253, 11418114, 11493978)),
    Amphibians("Amphibians", "🐸", Color(0xFF8B3FD9), listOf(131)),
    Fish("Fish", "🐟", Color(0xFF17A2C6), listOf(204, 121)),
    Invertebrates("Invertebrates", "🐞", Color(0xFFE03131), listOf(54, 52, 42, 43, 50));

    companion object {
        private val reptileClasses = setOf("reptilia", "squamata", "testudines", "crocodylia")
        private val fishClasses = setOf("actinopterygii", "elasmobranchii", "chondrichthyes", "sarcopterygii", "holocephali", "petromyzonti", "myxini")

        /** Which group a record belongs to, from its class (as groupOf() on the website) */
        fun of(taxonGroup: String?): MapGroup = when (val c = taxonGroup.orEmpty().lowercase()) {
            "aves" -> Birds
            "mammalia" -> Mammals
            "amphibia" -> Amphibians
            in reptileClasses -> Reptiles
            in fishClasses -> Fish
            else -> Invertebrates
        }
    }
}

/** A place to search around; [label] is the text on its chip ("Jeju Island") */
data class Place(val name: String, val lat: Double, val lng: Double, val label: String = name)

/** The Quick Locations of the website, with the same coordinates (so the server cache is shared) */
object QuickPlaces {
    /** Ulsan, where the website starts */
    val start get() = all.first { it.name == "Ulsan" }

    val all = listOf(
        Place("Busan", 35.1799528, 129.0752365),
        Place("Seoul", 37.5666791, 126.9782914),
        Place("Jeju", 33.4887737, 126.4987083, "Jeju Island"),
        Place("Ulsan", 35.5391697, 129.3119136),
        Place("Hallasan", 33.361431, 126.529419),
        Place("Seoraksan", 38.1340905, 128.4172172),
        Place("Suncheon Bay", 34.9266193, 127.510122),
    )
}
