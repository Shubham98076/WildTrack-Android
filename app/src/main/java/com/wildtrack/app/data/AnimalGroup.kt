package com.wildtrack.app.data

import androidx.compose.ui.graphics.Color

/**
 * The 12 animal groups of the Encyclopedia, the same as on the website (public/encyclopedia.php):
 * GBIF taxon keys, colour and a description written for non-specialists.
 */
data class AnimalGroup(
    val key: String,
    val name: String,
    val latin: String,
    val taxa: List<Int>,
    val emoji: String,
    val color: Color,
    val description: String,
    val vertebrate: Boolean,
)

object AnimalGroups {
    val all = listOf(
        AnimalGroup("mammals", "Mammals", "Mammalia", listOf(359), "🐾", Color(0xFFF28C1B),
            "Warm-blooded animals with hair or fur. Almost all give birth to live young, and every mother feeds her young with milk.", true),
        AnimalGroup("birds", "Birds", "Aves", listOf(212), "🐦", Color(0xFF1D7FE0),
            "Warm-blooded animals with feathers and a beak but no teeth. All of them lay hard-shelled eggs, and most can fly.", true),
        AnimalGroup("reptiles", "Reptiles", "Squamata · Testudines · Crocodylia", listOf(11592253, 11418114, 11493978), "🦎", Color(0xFF43A047),
            "Cold-blooded animals with dry, scaly skin: lizards, snakes, turtles and crocodiles. Most lay their eggs on land.", true),
        AnimalGroup("amphibians", "Amphibians", "Amphibia", listOf(131), "🐸", Color(0xFF8B3FD9),
            "Cold-blooded animals with moist skin, such as frogs, toads and salamanders. Most start life in water as tadpoles and later move onto land.", true),
        AnimalGroup("fish", "Fish", "Actinopterygii · Elasmobranchii", listOf(204, 121), "🐟", Color(0xFF17A2C6),
            "Cold-blooded animals that live in water and breathe with gills: ray-finned fish, sharks and rays.", true),
        AnimalGroup("insects", "Insects", "Insecta", listOf(216), "🐞", Color(0xFFE03131),
            "Six legs and a body in three parts. The largest group of animals on Earth, including beetles, butterflies, bees and ants.", false),
        AnimalGroup("arachnids", "Spiders & relatives", "Arachnida", listOf(367), "🕷️", Color(0xFFA61E4D),
            "Eight legs and no antennae or wings: spiders, scorpions, ticks and mites. Most are hunters.", false),
        AnimalGroup("crustaceans", "Crabs & shrimps", "Malacostraca", listOf(229), "🦀", Color(0xFFE8590C),
            "Mostly water animals with a hard outer shell and many jointed legs, such as crabs, shrimps and lobsters.", false),
        AnimalGroup("molluscs", "Snails & shellfish", "Mollusca", listOf(52), "🐌", Color(0xFF8D6E63),
            "Soft-bodied animals, many protected by a shell: snails, slugs, clams, mussels, squid and octopuses.", false),
        AnimalGroup("worms", "Segmented worms", "Annelida", listOf(42), "🪱", Color(0xFFD6336C),
            "Long bodies made of ring-like segments and no legs, such as earthworms, leeches and bristle worms.", false),
        AnimalGroup("cnidarians", "Jellyfish & corals", "Cnidaria", listOf(43), "🪼", Color(0xFF7048E8),
            "Simple sea animals with stinging cells on their tentacles: jellyfish, corals and sea anemones.", false),
        AnimalGroup("echinoderms", "Starfish & urchins", "Echinodermata", listOf(50), "⭐", Color(0xFFF59F00),
            "Sea animals whose bodies are usually built in five parts around a centre: starfish, sea urchins and sea cucumbers.", false),
    )

    fun byKey(key: String): AnimalGroup? = all.firstOrNull { it.key == key }
}
