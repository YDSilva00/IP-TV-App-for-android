package com.pulsetv.app.data

/** Pre-indexed view over the parsed playlist. Built once off the main thread. */
class Catalog(val channels: List<Channel>, countryMeta: Map<String, Country>) {
    val byUrl: Map<String, Channel> = channels.associateBy { it.url }

    val byCategory: Map<String, List<Channel>> = buildMap<String, MutableList<Channel>> {
        channels.forEach { ch -> ch.categories.forEach { getOrPut(it) { mutableListOf() }.add(ch) } }
    }

    val byCountry: Map<String, List<Channel>> = channels
        .filter { it.countryCode != null }
        .groupBy { it.countryCode!! }

    /** Sorted by size, with "Undefined" pushed to the end. */
    val categories: List<CategoryInfo> = byCategory
        .map { CategoryInfo(it.key, it.value.size) }
        .sortedWith(compareBy<CategoryInfo> { it.name == "Undefined" }.thenByDescending { it.count })

    val countries: List<CountryInfo> = byCountry.map { (code, list) ->
        val meta = countryMeta[code]
        CountryInfo(code, meta?.name ?: code, meta?.flag ?: flagOf(code), list.size)
    }.sortedBy { it.name }

    private val countryByCode = countries.associateBy { it.code }

    fun country(code: String?): CountryInfo? = code?.let { countryByCode[it] }

    companion object {
        fun flagOf(code: String): String {
            val iso = if (code == "UK") "GB" else code
            if (iso.length != 2 || !iso.all { it in 'A'..'Z' }) return "🏳"
            return String(Character.toChars(0x1F1E6 + (iso[0] - 'A'))) +
                String(Character.toChars(0x1F1E6 + (iso[1] - 'A')))
        }
    }
}
