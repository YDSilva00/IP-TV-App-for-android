package com.pulsetv.app.data

data class Channel(
    val name: String,
    val url: String,
    val logo: String?,
    val categories: List<String>,
    val countryCode: String?,
    val quality: String?,
    val tags: List<String>,
    val userAgent: String?,
    val referrer: String?,
    val tvgId: String?,
) {
    /** Lowercase name used for fast searching. */
    val searchKey: String = name.lowercase()
    val primaryCategory: String get() = categories.firstOrNull() ?: "Undefined"
}

data class Country(val code: String, val name: String, val flag: String)

data class CategoryInfo(val name: String, val count: Int)

data class CountryInfo(val code: String, val name: String, val flag: String, val count: Int)
