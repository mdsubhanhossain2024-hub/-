package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.jhenaigatiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jhenaigati_tv_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_channel_ids")
        val RECENTS = stringPreferencesKey("recent_channel_ids_json")
        val REMINDERS = stringSetPreferencesKey("reminder_program_ids")
        val CUSTOM_CHANNELS = stringPreferencesKey("custom_channels_json")
        val SYNCED_CHANNELS = stringPreferencesKey("synced_channels_json")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality")
        val AUTO_PLAY = booleanPreferencesKey("auto_play_on_launch")
        val DATA_SAVER = booleanPreferencesKey("data_saver_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
        val BANGLA_VOICE = booleanPreferencesKey("bangla_voice_enabled")
        val SAVED_BULLETINS = stringPreferencesKey("saved_bulletins_json")
        val YOUTUBE_EVENTS = stringPreferencesKey("saved_youtube_events_json")
        val REPORTER_SUBMISSIONS = stringPreferencesKey("reporter_submissions_json")
    }

    val preferencesFlow: Flow<AppPreferences> = context.jhenaigatiDataStore.data.map { prefs ->
        val defaultPrefs = AppPreferences()
        AppPreferences(
            favoriteIds = prefs[Keys.FAVORITES] ?: defaultPrefs.favoriteIds,
            recentIds = prefs[Keys.RECENTS]?.let(::decodeStringList) ?: defaultPrefs.recentIds,
            reminderIds = prefs[Keys.REMINDERS] ?: emptySet(),
            customChannels = prefs[Keys.CUSTOM_CHANNELS]?.let { decodeChannels(it, isCustom = true, isSynced = false) }
                ?: emptyList(),
            syncedChannels = prefs[Keys.SYNCED_CHANNELS]?.let { decodeChannels(it, isCustom = false, isSynced = true) }
                ?: emptyList(),
            savedBulletins = prefs[Keys.SAVED_BULLETINS]?.let(::decodeBulletins) ?: emptyList(),
            savedYouTubeEvents = prefs[Keys.YOUTUBE_EVENTS]?.let(::decodeYouTubeEvents) ?: emptyList(),
            reporterSubmissions = prefs[Keys.REPORTER_SUBMISSIONS]?.let(::decodeReporterSubmissions) ?: emptyList(),
            videoQuality = prefs[Keys.VIDEO_QUALITY]?.let { saved ->
                VideoQuality.entries.firstOrNull { it.name == saved }
            } ?: VideoQuality.AUTO,
            autoPlayOnLaunch = prefs[Keys.AUTO_PLAY] ?: true,
            dataSaverEnabled = prefs[Keys.DATA_SAVER] ?: false,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
            banglaVoiceEnabled = prefs[Keys.BANGLA_VOICE] ?: true
        )
    }

    suspend fun toggleFavorite(channelId: String) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: AppPreferences().favoriteIds).toMutableSet()
            if (!current.add(channelId)) current.remove(channelId)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun pushRecent(channelId: String) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = prefs[Keys.RECENTS]?.let(::decodeStringList)?.toMutableList()
                ?: AppPreferences().recentIds.toMutableList()
            current.remove(channelId)
            current.add(0, channelId)
            prefs[Keys.RECENTS] = encodeStringList(current.take(8))
        }
    }

    suspend fun toggleReminder(programId: String) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = (prefs[Keys.REMINDERS] ?: emptySet()).toMutableSet()
            if (!current.add(programId)) current.remove(programId)
            prefs[Keys.REMINDERS] = current
        }
    }

    suspend fun addCustomChannel(channel: TvChannel) {
        context.jhenaigatiDataStore.edit { prefs ->
            val list = prefs[Keys.CUSTOM_CHANNELS]?.let {
                decodeChannels(it, isCustom = true, isSynced = false)
            }?.toMutableList() ?: mutableListOf()
            list.add(0, channel)
            prefs[Keys.CUSTOM_CHANNELS] = encodeChannels(list)
        }
    }

    suspend fun removeCustomChannel(channelId: String) {
        context.jhenaigatiDataStore.edit { prefs ->
            val list = prefs[Keys.CUSTOM_CHANNELS]?.let {
                decodeChannels(it, isCustom = true, isSynced = false)
            }?.filterNot { it.id == channelId }.orEmpty()
            prefs[Keys.CUSTOM_CHANNELS] = encodeChannels(list)
            val favs = (prefs[Keys.FAVORITES] ?: emptySet()) - channelId
            prefs[Keys.FAVORITES] = favs
        }
    }

    suspend fun saveSyncedChannels(channels: List<TvChannel>) {
        context.jhenaigatiDataStore.edit { prefs ->
            val existing = prefs[Keys.SYNCED_CHANNELS]?.let {
                decodeChannels(it, isCustom = false, isSynced = true)
            }.orEmpty()
            val merged = (existing + channels).distinctBy { it.streamUrl }
            prefs[Keys.SYNCED_CHANNELS] = encodeChannels(merged)
        }
    }

    suspend fun setVideoQuality(quality: VideoQuality) {
        context.jhenaigatiDataStore.edit { prefs ->
            prefs[Keys.VIDEO_QUALITY] = quality.name
        }
    }

    suspend fun setAutoPlay(enabled: Boolean) {
        context.jhenaigatiDataStore.edit { prefs ->
            prefs[Keys.AUTO_PLAY] = enabled
        }
    }

    suspend fun setDataSaver(enabled: Boolean) {
        context.jhenaigatiDataStore.edit { prefs ->
            prefs[Keys.DATA_SAVER] = enabled
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.jhenaigatiDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }

    suspend fun setBanglaVoice(enabled: Boolean) {
        context.jhenaigatiDataStore.edit { prefs ->
            prefs[Keys.BANGLA_VOICE] = enabled
        }
    }

    suspend fun saveBulletin(bulletin: GeneratedNewsBulletin) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_BULLETINS]?.let(::decodeBulletins)?.toMutableList() ?: mutableListOf()
            current.removeAll { it.id == bulletin.id }
            current.add(0, bulletin)
            prefs[Keys.SAVED_BULLETINS] = encodeBulletins(current.take(25))
        }
    }

    suspend fun removeBulletin(bulletinId: String) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_BULLETINS]?.let(::decodeBulletins)
                ?.filterNot { it.id == bulletinId }.orEmpty()
            prefs[Keys.SAVED_BULLETINS] = encodeBulletins(current)
        }
    }

    suspend fun saveYouTubeEvent(event: YouTubeLiveEvent) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = prefs[Keys.YOUTUBE_EVENTS]?.let(::decodeYouTubeEvents)?.toMutableList() ?: mutableListOf()
            current.removeAll { it.videoId == event.videoId }
            current.add(0, event)
            prefs[Keys.YOUTUBE_EVENTS] = encodeYouTubeEvents(current.take(20))
        }
    }

    suspend fun removeYouTubeEvent(eventId: String) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = prefs[Keys.YOUTUBE_EVENTS]?.let(::decodeYouTubeEvents)
                ?.filterNot { it.id == eventId }.orEmpty()
            prefs[Keys.YOUTUBE_EVENTS] = encodeYouTubeEvents(current)
        }
    }

    suspend fun addReporterSubmission(submission: ReporterSubmission) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = prefs[Keys.REPORTER_SUBMISSIONS]?.let(::decodeReporterSubmissions)?.toMutableList()
                ?: mutableListOf()
            current.removeAll { it.id == submission.id }
            current.add(0, submission)
            prefs[Keys.REPORTER_SUBMISSIONS] = encodeReporterSubmissions(current.take(30))
        }
    }

    suspend fun removeReporterSubmission(submissionId: String) {
        context.jhenaigatiDataStore.edit { prefs ->
            val current = prefs[Keys.REPORTER_SUBMISSIONS]?.let(::decodeReporterSubmissions)
                ?.filterNot { it.id == submissionId }.orEmpty()
            prefs[Keys.REPORTER_SUBMISSIONS] = encodeReporterSubmissions(current)
        }
    }

    private fun encodeStringList(items: List<String>): String =
        JSONArray().apply { items.forEach(::put) }.toString()

    private fun decodeStringList(json: String): List<String> = runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotEmpty() }
    }.getOrDefault(emptyList())

    private fun encodeChannels(channels: List<TvChannel>): String {
        val arr = JSONArray()
        channels.forEach { ch ->
            arr.put(
                JSONObject().apply {
                    put("id", ch.id)
                    put("number", ch.number)
                    put("name", ch.name)
                    put("shortCode", ch.shortCode)
                    put("regionLabel", ch.regionLabel)
                    put("category", ch.category.name)
                    put("secondaryTag", ch.secondaryTag)
                    put("streamUrl", ch.streamUrl)
                    put("logoUrl", ch.logoUrl ?: "")
                    put("language", ch.language)
                    put("resolutionLabel", ch.resolutionLabel)
                    put("description", ch.description)
                    put("currentShow", ch.currentShow)
                    put("poster", ch.poster.name)
                    put("accentHex", ch.accentHex)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeChannels(json: String, isCustom: Boolean, isSynced: Boolean): List<TvChannel> =
        runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val category = ChannelCategory.entries.firstOrNull {
                        it.name == obj.optString("category")
                    } ?: ChannelCategory.LOCAL
                    val poster = PosterArtwork.entries.firstOrNull {
                        it.name == obj.optString("poster")
                    } ?: PosterArtwork.JHENAIGATI_HILLS
                    val url = obj.optString("streamUrl")
                    if (url.isBlank()) continue
                    add(
                        TvChannel(
                            id = obj.optString("id"),
                            number = obj.optString("number", "99"),
                            name = obj.optString("name", "কাস্টম স্ট্রিম"),
                            shortCode = obj.optString("shortCode", "টিভি"),
                            regionLabel = obj.optString("regionLabel", if (isCustom) "কাস্টম ফিড" else "বাংলাদেশ"),
                            category = category,
                            secondaryTag = obj.optString("secondaryTag", if (isCustom) "কাস্টম" else "পাবলিক"),
                            streamUrl = url,
                            logoUrl = obj.optString("logoUrl").takeIf { it.isNotBlank() },
                            language = obj.optString("language", "বাংলা"),
                            resolutionLabel = obj.optString("resolutionLabel", "লাইভ"),
                            description = obj.optString("description", "ব্যবহারকারী কর্তৃক যোগ করা লাইভ স্ট্রিম"),
                            currentShow = obj.optString("currentShow", "লাইভ সম্প্রচার"),
                            poster = poster,
                            accentHex = obj.optLong("accentHex", 0xFF10B981),
                            isCustom = isCustom,
                            isSynced = isSynced,
                            viewerCountHint = if (isCustom) "কাস্টম" else "পাবলিক"
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())

    private fun encodeBulletins(items: List<GeneratedNewsBulletin>): String {
        val arr = JSONArray()
        items.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("area", b.area)
                    put("style", b.style.name)
                    put("headline", b.headline)
                    put("tickerText", b.tickerText)
                    put("script", b.script)
                    put("timeLabel", b.timeLabel)
                    put("reporterName", b.reporterName)
                    put("isPlaceholderSample", b.isPlaceholderSample)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeBulletins(json: String): List<GeneratedNewsBulletin> = runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val style = BroadcastStyle.entries.firstOrNull {
                    it.name == obj.optString("style")
                } ?: BroadcastStyle.COMMUNITY
                val headline = obj.optString("headline")
                if (headline.isBlank()) continue
                add(
                    GeneratedNewsBulletin(
                        id = obj.optString("id"),
                        area = obj.optString("area", "ঝিনাইগাতী"),
                        style = style,
                        headline = headline,
                        tickerText = obj.optString("tickerText", headline),
                        script = obj.optString("script", headline),
                        timeLabel = obj.optString("timeLabel", "আজ • BST"),
                        reporterName = obj.optString("reporterName", "ঝিনাইগাতী নিউজ ডেস্ক"),
                        isPlaceholderSample = obj.optBoolean("isPlaceholderSample", true)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun encodeYouTubeEvents(items: List<YouTubeLiveEvent>): String {
        val arr = JSONArray()
        items.forEach { ev ->
            arr.put(
                JSONObject().apply {
                    put("id", ev.id)
                    put("title", ev.title)
                    put("videoId", ev.videoId)
                    put("categoryLabel", ev.categoryLabel)
                    put("addedAtLabel", ev.addedAtLabel)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeYouTubeEvents(json: String): List<YouTubeLiveEvent> = runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val videoId = obj.optString("videoId")
                if (videoId.isBlank()) continue
                add(
                    YouTubeLiveEvent(
                        id = obj.optString("id"),
                        title = obj.optString("title", "ইউটিউব লাইভ অনুষ্ঠান"),
                        videoId = videoId,
                        categoryLabel = obj.optString("categoryLabel", "ইউটিউব লাইভ"),
                        addedAtLabel = obj.optString("addedAtLabel", "আজ • BST")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun encodeReporterSubmissions(items: List<ReporterSubmission>): String {
        val arr = JSONArray()
        items.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("reporterName", r.reporterName)
                    put("designation", r.designation)
                    put("upazila", r.upazila)
                    put("headline", r.headline)
                    put("reportText", r.reportText)
                    put("liveUrl", r.liveUrl)
                    put("timeLabel", r.timeLabel)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeReporterSubmissions(json: String): List<ReporterSubmission> = runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val headline = obj.optString("headline")
                if (headline.isBlank()) continue
                add(
                    ReporterSubmission(
                        id = obj.optString("id"),
                        reporterName = obj.optString("reporterName", "মাঠ প্রতিনিধি"),
                        designation = obj.optString("designation", "সংবাদদাতা"),
                        upazila = obj.optString("upazila", "ঝিনাইগাতী"),
                        headline = headline,
                        reportText = obj.optString("reportText", headline),
                        liveUrl = obj.optString("liveUrl", ""),
                        timeLabel = obj.optString("timeLabel", "আজ • BST")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
