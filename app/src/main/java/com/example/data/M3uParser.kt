package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object M3uParser {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val logoRegex = Regex("""tvg-logo="([^"]+)"""")
    private val groupRegex = Regex("""group-title="([^"]+)"""")

    suspend fun fetchBangladeshPlaylist(
        playlistUrl: String = ChannelCatalog.IPT_ORG_BANGLADESH_PLAYLIST,
        existingUrls: Set<String>
    ): Result<List<TvChannel>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(playlistUrl)
                .header("User-Agent", "JhenaigatiTV/1.0 (Android)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                parseM3u(body, existingUrls)
            }
        }
    }

    fun parseM3u(raw: String, existingUrls: Set<String>): List<TvChannel> {
        val lines = raw.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        val results = mutableListOf<TvChannel>()
        val seenUrls = existingUrls.toMutableSet()
        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null
        var index = 1

        for (line in lines) {
            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    pendingLogo = logoRegex.find(line)?.groupValues?.getOrNull(1)
                    pendingGroup = groupRegex.find(line)?.groupValues?.getOrNull(1)
                    pendingName = line.substringAfterLast(',', missingDelimiterValue = "").trim()
                        .ifEmpty { "BD Channel $index" }
                }

                line.startsWith("http://", ignoreCase = true) ||
                    line.startsWith("https://", ignoreCase = true) -> {
                    if (pendingName != null && line !in seenUrls && results.size < 40) {
                        seenUrls.add(line)
                        val cleanName = pendingName
                            .replace(Regex("""\([^)]*\)"""), "")
                            .replace(Regex("""\[[^\]]*\]"""), "")
                            .trim()
                            .ifEmpty { pendingName }
                        val category = mapGroupToCategory(pendingGroup)
                        val shortCode = cleanName
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(3)
                            .joinToString("") { it.first().uppercaseChar().toString() }
                            .ifEmpty { "BD" }
                        val urlHash = (line.hashCode().toLong() and 0xffffffffL).toString(16)
                        results += TvChannel(
                            id = "bd_sync_${urlHash}",
                            number = (40 + index).toString().padStart(2, '0'),
                            name = cleanName,
                            shortCode = shortCode.take(4),
                            regionLabel = "বাংলাদেশ • পাবলিক",
                            category = category,
                            secondaryTag = pendingGroup?.takeIf { it.isNotBlank() } ?: "পাবলিক লাইভ",
                            streamUrl = line,
                            logoUrl = pendingLogo?.takeIf { it.startsWith("https://") },
                            language = "বাংলা",
                            resolutionLabel = "লাইভ",
                            description = "বাংলাদেশের iptv-org পাবলিক তালিকা থেকে সিঙ্ক করা লাইভ চ্যানেল।",
                            currentShow = "লাইভ সম্প্রচার",
                            poster = if (category == ChannelCategory.CULTURE) {
                                PosterArtwork.CULTURAL_STAGE
                            } else {
                                PosterArtwork.DHAKA_SKYLINE
                            },
                            accentHex = if (category == ChannelCategory.NEWS) 0xFFEF4444 else 0xFF10B981,
                            isSynced = true,
                            viewerCountHint = "পাবলিক"
                        )
                        index++
                    }
                    pendingName = null
                    pendingLogo = null
                    pendingGroup = null
                }
            }
        }
        return results
    }

    private fun mapGroupToCategory(group: String?): ChannelCategory {
        val g = group.orEmpty().lowercase()
        return when {
            "news" in g -> ChannelCategory.NEWS
            "music" in g || "culture" in g || "entertain" in g || "movie" in g -> ChannelCategory.CULTURE
            else -> ChannelCategory.NATIONAL
        }
    }
}
