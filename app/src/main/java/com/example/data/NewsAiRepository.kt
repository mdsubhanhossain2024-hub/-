package com.example.data

import androidx.compose.runtime.Immutable
import java.util.UUID

enum class BroadcastStyle(val label: String, val tagLabel: String) {
    BREAKING("ব্রেকিং নিউজ", "ব্রেকিং"),
    FIELD_REPORT("সরাসরি মাঠ রিপোর্ট", "লাইভ রিপোর্ট"),
    AGRI_MARKET("কৃষি ও বাজার", "বাজারদর"),
    WEATHER("আবহাওয়া", "আবহাওয়া"),
    COMMUNITY("কমিউনিটি", "স্থানীয়"),
    INTERVIEW("সাক্ষাৎকার", "সাক্ষাৎকার"),
    SPORTS_CULTURE("খেলা ও সংস্কৃতি", "উৎসব"),
    SPECIAL("বিশেষ প্রতিবেদন", "বিশেষ")
}

@Immutable
data class GeneratedNewsBulletin(
    val id: String = "news_${UUID.randomUUID().toString().take(8)}",
    val area: String,
    val style: BroadcastStyle,
    val headline: String,
    val tickerText: String,
    val script: String,
    val timeLabel: String,
    val reporterName: String = "ঝিনাইগাতী নিউজ ডেস্ক",
    val isPlaceholderSample: Boolean = true
)

/**
 * Single interface for AI newsroom generation so a real Firebase AI Logic (Gemini)
 * implementation can be plugged in if Firebase is enabled later.
 */
interface NewsAiRepository {
    suspend fun generateBulletin(
        topic: String,
        area: String,
        style: BroadcastStyle,
        timeLabel: String,
        reporterName: String = "ঝিনাইগাতী নিউজ ডেস্ক"
    ): Result<GeneratedNewsBulletin>
}

/**
 * Placeholder implementation used while Firebase AI Logic is not enabled.
 * Always marks returned content clearly as a sample draft rather than live AI output.
 */
class PlaceholderNewsAiRepository : NewsAiRepository {
    override suspend fun generateBulletin(
        topic: String,
        area: String,
        style: BroadcastStyle,
        timeLabel: String,
        reporterName: String
    ): Result<GeneratedNewsBulletin> {
        val cleanReporter = reporterName.trim().ifEmpty { "ঝিনাইগাতী নিউজ ডেস্ক" }
        val cleanTopic = topic.trim().ifEmpty {
            when (style) {
                BroadcastStyle.BREAKING -> "উপজেলায় আজকের গুরুত্বপূর্ণ নাগরিক আপডেট"
                BroadcastStyle.FIELD_REPORT -> "ঘটনাস্থল থেকে সর্বশেষ পরিস্থিতি ও নাগরিক বক্তব্য"
                BroadcastStyle.AGRI_MARKET -> "আজকের ধান, পাট ও শাকসবজির বাজারদর"
                BroadcastStyle.WEATHER -> "গারো পাহাড় ও শেরপুর অঞ্চলের আবহাওয়া পূর্বাভাস"
                BroadcastStyle.COMMUNITY -> "উপজেলা পর্যায়ে সেবা ও উন্নয়ন কার্যক্রম"
                BroadcastStyle.INTERVIEW -> "জনপ্রতিনিধি ও স্থানীয় বিশিষ্টজনদের সঙ্গে বিশেষ আলাপ"
                BroadcastStyle.SPORTS_CULTURE -> "স্থানীয় খেলাধুলা ও সাংস্কৃতিক অনুষ্ঠান"
                BroadcastStyle.SPECIAL -> "শেরপুর জেলার উন্নয়ন, পর্যটন ও জনজীবন নিয়ে বিশেষ প্রতিবেদন"
            }
        }

        val headline = "[নমুনা] $area: $cleanTopic"
        val ticker = "ঝিনাইগাতী টিভি (${style.tagLabel}) • $area — $cleanTopic • প্রতিবেদন: $cleanReporter • শেরপুর ডিজিটাল সম্প্রচার"
        val script = when (style) {
            BroadcastStyle.BREAKING ->
                "আসসালামু আলাইকুম, দেখছেন ঝিনাইগাতী টিভি আন্তর্জাতিক ডিজিটাল বুলেটিন। শেরপুর জেলার $area থেকে এই মুহূর্তের গুরুত্বপূর্ণ সংবাদ—$cleanTopic। তথ্য জানিয়েছেন $cleanReporter। আরও বিস্তারিত পেতে ঝিনাইগাতী টিভির সঙ্গেই থাকুন।"
            BroadcastStyle.FIELD_REPORT ->
                "সরাসরি যুক্ত আছি $area থেকে, আমি $cleanReporter। এই মুহূর্তের মাঠের সর্বশেষ চিত্র—$cleanTopic। স্থানীয়দের যাতায়াত ও প্রয়োজনীয় সতর্কতা অবলম্বনের অনুরোধ জানানো হচ্ছে। ক্যামেরায় সহযোগীসহ আমি $cleanReporter, ঝিনাইগাতী টিভি।"
            BroadcastStyle.AGRI_MARKET ->
                "স্বাগতম ঝিনাইগাতী টিভির কৃষি ও বাজার প্রতিবেদনে। $area এলাকার হাট ও কৃষকদের সর্বশেষ তথ্য—$cleanTopic। কৃষক ভাইদের ন্যায্যমূল্য নিশ্চিত ও হালনাগাদ বাজারদর জানতে প্রতিদিন নজর রাখুন ঝিনাইগাতী টিভিতে।"
            BroadcastStyle.WEATHER ->
                "ঝিনাইগাতী টিভির আবহাওয়া বার্তায় স্বাগতম। গারো পাহাড় পাদদেশের $area অঞ্চলে আজকের বিশেষ আপডেট—$cleanTopic। পাহাড়ি ঢল ও বৃষ্টির সময়ে সতর্ক থাকার পরামর্শ দেওয়া হচ্ছে।"
            BroadcastStyle.COMMUNITY ->
                "দেখছেন ঝিনাইগাতী টিভি কমিউনিটি সংবাদ। $area অঞ্চলে আজকের স্থানীয় খবর—$cleanTopic। এলাকাবাসীর স্বার্থে এই তথ্যটি ফেসবুক ও ইউটিউবে শেয়ার করে সবাইকে জানিয়ে দিন।"
            BroadcastStyle.INTERVIEW ->
                "ঝিনাইগাতী টিভির বিশেষ সাক্ষাৎকার পর্বে স্বাগতম। আজ $area থেকে আমাদের সঙ্গে যুক্ত রয়েছেন সংশ্লিষ্ট অতিথি, আলোচনার বিষয়—$cleanTopic। উপস্থাপনায় $cleanReporter।"
            BroadcastStyle.SPORTS_CULTURE ->
                "ঝিনাইগাতী টিভির খেলাধুলা ও সংস্কৃতি পর্বে স্বাগতম। $area এলাকায় আজকের উৎসবমুখর আয়োজন—$cleanTopic। শেরপুর ও বাংলাদেশের সকল দর্শককে শুভেচ্ছা।"
            BroadcastStyle.SPECIAL ->
                "আপনারা দেখছেন ঝিনাইগাতী টিভির বিশেষ প্রতিবেদন। $area থেকে আজকের মূল বিষয়—$cleanTopic। অনুসন্ধান ও প্রতিবেদন তৈরি করেছেন $cleanReporter।"
        }

        return Result.success(
            GeneratedNewsBulletin(
                area = area,
                style = style,
                headline = headline,
                tickerText = ticker,
                script = script,
                timeLabel = timeLabel,
                reporterName = cleanReporter,
                isPlaceholderSample = true
            )
        )
    }
}

object JhenaigatiAreas {
    val list: List<String> = listOf(
        "ঝিনাইগাতী",
        "শেরপুর সদর",
        "নালিতাবাড়ী",
        "নকলা",
        "শ্রীবরদী",
        "গজনী অবকাশ",
        "মধুটিলা",
        "কাংশা",
        "ধানশাইল",
        "নলকুড়া",
        "গৌরীপুর",
        "হাতিবান্ধা",
        "মালিঝিকান্দা"
    )
}
