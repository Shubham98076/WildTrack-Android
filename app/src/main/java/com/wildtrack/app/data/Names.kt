package com.wildtrack.app.data

/**
 * The name shown for an animal, cleaned the same way as on the website:
 * - "Gray/Purple Heron" (two look-alike birds in one GBIF name) -> "Gray Heron" (bug #21)
 * - a name that is only the genus ("Hemicentrotus") -> the full scientific name (bug #22)
 * - "wild boar" -> "Wild Boar"; a Latin name stored as the English name stays as it is (bug #19)
 */
object Names {

    fun display(sp: Species?): String {
        if (sp == null) return ""
        val latin = sp.species ?: sp.scientificName ?: ""
        val name = sp.vernacularName?.trim().orEmpty()
        if (name.isEmpty()) return latin
        if (sp.genus != null && name == sp.genus && latin.isNotEmpty()) return latin
        val first = firstOfPair(name)
        if (latin.isNotEmpty() && first.equals(latin, ignoreCase = true)) return first
        return titleCase(first)
    }

    /** A name from the built-in animal list, cleaned like [display] */
    fun clean(name: String, latin: String): String {
        val first = firstOfPair(name.trim())
        return if (first.equals(latin, ignoreCase = true)) first else titleCase(first)
    }

    fun firstOfPair(name: String): String {
        val m = Regex("^([^/]+)/(\\S+)(.*)$").find(name) ?: return name
        val first = m.groupValues[1].trim()
        return if (first.contains(' ')) first else first + m.groupValues[3]
    }

    fun titleCase(name: String): String =
        name.split(' ').joinToString(" ") { word ->
            word.split('-').joinToString("-") { part -> part.replaceFirstChar { it.uppercaseChar() } }
        }
}
