package com.pulsetv.app.data

/**
 * Parser for the iptv-org M3U playlists.
 *
 * Handles `#EXTINF` attributes (tvg-id, tvg-logo, group-title, http-user-agent, http-referrer)
 * and `#EXTVLCOPT` per-stream headers.
 */
object M3uParser {
    private val attrRegex = Regex("""([\w-]+)="([^"]*)"""")
    private val qualityRegex = Regex("""\((\d{3,4}[pi])\)""")
    private val tagRegex = Regex("""\[([^\]]+)]""")

    fun parse(text: String): List<Channel> {
        val out = ArrayList<Channel>(12_000)
        val seen = HashSet<String>()
        var attrs: Map<String, String> = emptyMap()
        var title: String? = null
        var ua: String? = null
        var ref: String? = null

        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    val (a, t) = parseExtInf(line)
                    attrs = a
                    title = t
                    ua = a["http-user-agent"]
                    ref = a["http-referrer"] ?: a["http-referer"]
                }
                line.startsWith("#EXTVLCOPT:", ignoreCase = true) -> {
                    val opt = line.substringAfter(':')
                    val key = opt.substringBefore('=').trim().lowercase()
                    val value = opt.substringAfter('=', "").trim()
                    when (key) {
                        "http-user-agent" -> ua = value
                        "http-referrer", "http-referer" -> ref = value
                    }
                }
                line.startsWith("#") -> Unit
                else -> {
                    val t = title
                    if (t != null && seen.add(line)) {
                        out += build(t, line, attrs, ua, ref)
                    }
                    title = null; attrs = emptyMap(); ua = null; ref = null
                }
            }
        }
        out.sortBy { it.searchKey }
        return out
    }

    private fun parseExtInf(line: String): Pair<Map<String, String>, String> {
        val body = line.substringAfter(':')
        // The display name follows the first comma that is outside quotes.
        var inQuotes = false
        var split = -1
        for (i in body.indices) {
            val c = body[i]
            if (c == '"') inQuotes = !inQuotes
            else if (c == ',' && !inQuotes) { split = i; break }
        }
        val head = if (split >= 0) body.substring(0, split) else body
        val name = if (split >= 0) body.substring(split + 1).trim() else ""
        val attrs = attrRegex.findAll(head).associate { it.groupValues[1].lowercase() to it.groupValues[2] }
        return attrs to name
    }

    private fun build(title: String, url: String, attrs: Map<String, String>, ua: String?, ref: String?): Channel {
        val quality = qualityRegex.find(title)?.groupValues?.get(1)
        val tags = tagRegex.findAll(title).map { it.groupValues[1] }.toList()
        val clean = title.replace(qualityRegex, "").replace(tagRegex, "").replace(Regex("\\s+"), " ").trim()
        val tvgId = attrs["tvg-id"]?.takeIf { it.isNotBlank() }
        val country = tvgId
            ?.substringBefore('@')
            ?.substringAfterLast('.', "")
            ?.takeIf { it.length == 2 }
            ?.uppercase()
        val categories = attrs["group-title"].orEmpty()
            .split(';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Undefined") }
        return Channel(
            name = clean.ifEmpty { title.ifEmpty { "Unknown channel" } },
            url = url,
            logo = attrs["tvg-logo"]?.takeIf { it.isNotBlank() },
            categories = categories,
            countryCode = country,
            quality = quality,
            tags = tags,
            userAgent = ua?.takeIf { it.isNotBlank() },
            referrer = ref?.takeIf { it.isNotBlank() },
            tvgId = tvgId,
        )
    }
}
