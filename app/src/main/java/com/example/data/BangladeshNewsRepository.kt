package com.example.data

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

enum class NewsSourceFilter(val label: String) {
    ALL("সকল দৈনিক"),
    SHERPUR("শেরপুর ৫ উপজেলা"),
    PROTHOM_ALO("প্রথম আলো"),
    BBC_BANGLA("বিবিসি বাংলা"),
    JAGONEWS("জাগো নিউজ"),
    DHAKA_POST("ঢাকা পোস্ট")
}

@Immutable
data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val sourceName: String,
    val sourceKey: String,
    val publishedAtLabel: String,
    val publishedTimestampMs: Long,
    val matchedUpazila: String? = null,
    val isSherpurFeed: Boolean = false
)

sealed interface NewsFeedState {
    data object Idle : NewsFeedState
    data object Loading : NewsFeedState
    data class Loaded(
        val articles: List<NewsArticle>,
        val lastUpdatedLabel: String,
        val warningMessage: String? = null
    ) : NewsFeedState
    data class Error(val message: String) : NewsFeedState
}

object SherpurUpazilas {
    const val ALL = "সকল উপজেলা"
    val fiveUpazilas: List<String> = listOf(
        "ঝিনাইগাতী",
        "শেরপুর সদর",
        "নালিতাবাড়ী",
        "নকলা",
        "শ্রীবরদী"
    )
    val filterList: List<String> = listOf(ALL) + fiveUpazilas

    fun detectUpazila(text: String): String? {
        return when {
            text.contains("ঝিনাইগাতী") || text.contains("গজনী") || text.contains("মধুটিলা") ||
                text.contains("Jhenaigati", ignoreCase = true) -> "ঝিনাইগাতী"
            text.contains("নালিতাবাড়ী") || text.contains("নালিতাবাড়ী") ||
                text.contains("Nalitabari", ignoreCase = true) -> "নালিতাবাড়ী"
            text.contains("নকলা") || text.contains("Nakla", ignoreCase = true) -> "নকলা"
            text.contains("শ্রীবরদী") || text.contains("Sreebardi", ignoreCase = true) -> "শ্রীবরদী"
            text.contains("শেরপুর সদর") || text.contains("শেরপুর") ||
                text.contains("Sherpur", ignoreCase = true) -> "শেরপুর সদর"
            else -> null
        }
    }
}

object BangladeshNewsRepository {

    private data class FeedSpec(
        val sourceKey: String,
        val sourceName: String,
        val url: String,
        val isSherpurFeed: Boolean = false,
        val maxItems: Int = 18
    )

    private val feedSpecs = listOf(
        FeedSpec(
            sourceKey = "sherpur_gnews",
            sourceName = "শেরপুর ডেস্ক",
            url = "https://news.google.com/rss/search?q=%E0%A6%B6%E0%A7%87%E0%A6%B0%E0%A6%AA%E0%A7%81%E0%A6%B0+OR+%E0%A6%9D%E0%A6%BF%E0%A6%A8%E0%A6%BE%E0%A6%87%E0%A6%97%E0%A6%BE%E0%A6%A4%E0%A7%80+OR+%E0%A6%A8%E0%A6%BE%E0%A6%B2%E0%A6%BF%E0%A6%A4%E0%A6%BE%E0%A6%AC%E0%A6%BE%E0%A6%A1%E0%A6%BC%E0%A7%80+OR+%E0%A6%A8%E0%A6%95%E0%A6%B2%E0%A6%BE+OR+%E0%A6%B6%E0%A7%8D%E0%A6%B0%E0%A7%80%E0%A6%AC%E0%A6%B0%E0%A6%A6%E0%A7%80&hl=bn&gl=BD&ceid=BD:bn",
            isSherpurFeed = true,
            maxItems = 25
        ),
        FeedSpec(
            sourceKey = "prothom_alo",
            sourceName = "প্রথম আলো",
            url = "https://www.prothomalo.com/feed",
            maxItems = 18
        ),
        FeedSpec(
            sourceKey = "bbc_bangla",
            sourceName = "বিবিসি বাংলা",
            url = "https://feeds.bbci.co.uk/bengali/rss.xml",
            maxItems = 16
        ),
        FeedSpec(
            sourceKey = "jagonews",
            sourceName = "জাগো নিউজ ২৪",
            url = "https://www.jagonews24.com/rss/rss.xml",
            maxItems = 16
        ),
        FeedSpec(
            sourceKey = "dhaka_post",
            sourceName = "ঢাকা পোস্ট",
            url = "https://www.dhakapost.com/rss/rss.xml",
            maxItems = 16
        )
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val dateFormats = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    )

    suspend fun fetchAllFeeds(): Result<List<NewsArticle>> = withContext(Dispatchers.IO) {
        coroutineScope {
            val results = feedSpecs.map { spec ->
                async {
                    runCatching { fetchSingleFeed(spec) }
                }
            }.awaitAll()

            val collected = mutableListOf<NewsArticle>()
            var lastError: Throwable? = null
            results.forEach { res ->
                res.onSuccess { collected.addAll(it) }
                res.onFailure { lastError = it }
            }

            if (collected.isEmpty()) {
                Result.failure(lastError ?: IllegalStateException("কোনো নিউজ ফিডে সংযোগ করা যায়নি"))
            } else {
                val deduped = collected
                    .distinctBy { it.url.ifBlank { it.title } }
                    .sortedWith(
                        compareByDescending<NewsArticle> { it.publishedTimestampMs }
                            .thenByDescending { it.isSherpurFeed }
                    )
                Result.success(deduped)
            }
        }
    }

    private fun fetchSingleFeed(spec: FeedSpec): List<NewsArticle> {
        val request = Request.Builder()
            .url(spec.url)
            .header("User-Agent", "Mozilla/5.0 (Android; JhenaigatiTV/2.0)")
            .header("Accept", "application/rss+xml, application/xml, text/xml;q=0.9")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code} (${spec.sourceName})")
            }
            val xml = response.body?.string().orEmpty()
            if (xml.isBlank()) return emptyList()
            return parseRssXml(xml, spec)
        }
    }

    private fun parseRssXml(xml: String, spec: FeedSpec): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var itemSource = ""
        var currentTag = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && articles.size < spec.maxItems) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name.orEmpty().lowercase(Locale.ROOT)
                    if (currentTag == "item" || currentTag == "entry") {
                        insideItem = true
                        title = ""
                        link = ""
                        description = ""
                        pubDate = ""
                        itemSource = ""
                    } else if (insideItem && currentTag == "link" && link.isBlank()) {
                        val href = parser.getAttributeValue(null, "href")
                        if (!href.isNullOrBlank()) {
                            link = href.trim()
                        }
                    }
                }

                XmlPullParser.TEXT -> {
                    if (insideItem) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += text
                            "link" -> if (link.isBlank()) link += text
                            "description", "summary" -> description += text
                            "pubdate", "published", "updated" -> if (pubDate.isBlank()) pubDate += text
                            "source" -> itemSource += text
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val endTag = parser.name.orEmpty().lowercase(Locale.ROOT)
                    if (insideItem && (endTag == "item" || endTag == "entry")) {
                        val cleanTitle = cleanText(title)
                        val cleanLink = link.trim()
                        val rawSummary = cleanText(description)
                        val cleanSummary = if (rawSummary.isBlank() || rawSummary == cleanTitle) {
                            "বিস্তারিত পড়তে ট্যাপ করুন অথবা সরাসরি বাংলায় শুনুন।"
                        } else {
                            rawSummary.take(260)
                        }
                        if (cleanTitle.isNotBlank() && cleanLink.startsWith("http")) {
                            val timestamp = parsePubDate(pubDate.trim())
                            val resolvedSource = cleanText(itemSource).ifBlank { spec.sourceName }
                            val detectedUpazila = SherpurUpazilas.detectUpazila("$cleanTitle $cleanSummary")
                            articles.add(
                                NewsArticle(
                                    id = "rss_${spec.sourceKey}_${(cleanLink.hashCode() and 0x7fffffff)}",
                                    title = cleanTitle,
                                    summary = cleanSummary,
                                    url = cleanLink,
                                    sourceName = resolvedSource,
                                    sourceKey = spec.sourceKey,
                                    publishedAtLabel = formatBstShort(timestamp),
                                    publishedTimestampMs = timestamp,
                                    matchedUpazila = detectedUpazila,
                                    isSherpurFeed = spec.isSherpurFeed || detectedUpazila != null
                                )
                            )
                        }
                        insideItem = false
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return articles
    }

    private fun cleanText(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace(Regex("<!\\[CDATA\\[|\\]\\]>"), "")
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("&#(\\d+);")) { match ->
                match.groupValues[1].toIntOrNull()?.toChar()?.toString().orEmpty()
            }
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun parsePubDate(value: String): Long {
        if (value.isBlank()) return 0L
        for (pattern in dateFormats) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.ENGLISH)
                val parsed = sdf.parse(value)
                if (parsed != null) return parsed.time
            }
        }
        return 0L
    }

    private fun formatBstShort(timestampMs: Long): String {
        if (timestampMs <= 0L) return "আজ • BST"
        val now = System.currentTimeMillis()
        val diffMin = ((now - timestampMs) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 2 -> "এইমাত্র"
            diffMin < 60 -> "${toBanglaDigits(diffMin.toString())} মি. আগে"
            diffMin < 24 * 60 -> "${toBanglaDigits((diffMin / 60).toString())} ঘণ্টা আগে"
            else -> {
                val sdf = SimpleDateFormat("dd MMM", Locale("bn", "BD")).apply {
                    timeZone = TimeZone.getTimeZone("Asia/Dhaka")
                }
                toBanglaDigits(sdf.format(timestampMs))
            }
        }
    }

    private fun toBanglaDigits(input: String): String {
        val digits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        return buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') append(digits[ch - '0']) else append(ch)
            }
        }
    }
}
