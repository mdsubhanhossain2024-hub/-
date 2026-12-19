package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class ChannelCategory(val label: String) {
    LOCAL("স্থানীয়"),
    NATIONAL("জাতীয়"),
    INTERNATIONAL("আন্তর্জাতিক"),
    NEWS("সংবাদ"),
    CULTURE("সংস্কৃতি")
}

enum class ChannelFilter(val label: String) {
    ALL("সব"),
    LOCAL("স্থানীয়"),
    NATIONAL("জাতীয়"),
    INTERNATIONAL("আন্তর্জাতিক"),
    NEWS("সংবাদ"),
    CULTURE("সংস্কৃতি"),
    FAVORITES("প্রিয়")
}

enum class VideoQuality(val label: String, val maxHeight: Int, val maxBitrateBps: Int) {
    AUTO("অটো (সেরা)", Int.MAX_VALUE, Int.MAX_VALUE),
    HD_720("এইচডি 720p", 720, 3_500_000),
    SD_480("এসডি 480p", 480, 1_500_000),
    LOW_360("সেভার 360p", 360, 750_000)
}

enum class AspectMode(val label: String) {
    FIT("ফিট"),
    FILL("পূর্ণ"),
    ZOOM("জুম")
}

enum class PosterArtwork {
    JHENAIGATI_HILLS,
    DHAKA_SKYLINE,
    GLOBAL_STUDIO,
    CULTURAL_STAGE
}

@Immutable
data class TvChannel(
    val id: String,
    val number: String,
    val name: String,
    val shortCode: String,
    val regionLabel: String,
    val category: ChannelCategory,
    val secondaryTag: String,
    val streamUrl: String,
    val backupStreamUrl: String? = null,
    val logoUrl: String? = null,
    val language: String,
    val resolutionLabel: String = "HD",
    val description: String,
    val currentShow: String,
    val poster: PosterArtwork,
    val accentHex: Long,
    val isFeatured: Boolean = false,
    val isCustom: Boolean = false,
    val isSynced: Boolean = false,
    val viewerCountHint: String = "লাইভ"
)

@Immutable
data class ProgramItem(
    val id: String,
    val channelId: String,
    val channelName: String,
    val category: ChannelCategory,
    val title: String,
    val subtitle: String,
    val startHourBst: Int,
    val startMinuteBst: Int,
    val durationMinutes: Int,
    val language: String
)

@Immutable
data class LocalBulletin(
    val id: String,
    val area: String,
    val headline: String,
    val summary: String,
    val tag: String,
    val timeLabel: String
)

@Immutable
data class YouTubeLiveEvent(
    val id: String,
    val title: String,
    val videoId: String,
    val categoryLabel: String = "ইউটিউব লাইভ",
    val addedAtLabel: String = "আজ • BST"
) {
    val watchUrl: String get() = "https://www.youtube.com/watch?v=$videoId"
}

@Immutable
data class ReporterSubmission(
    val id: String,
    val reporterName: String,
    val designation: String,
    val upazila: String,
    val headline: String,
    val reportText: String,
    val liveUrl: String = "",
    val timeLabel: String = "আজ • BST"
)

enum class StudioMode(val label: String) {
    NEWSROOM("সংবাদ স্টুডিও"),
    YOUTUBE("ইউটিউব লাইভ"),
    REPORTERS("সাংবাদিক কানেক্ট")
}

@Immutable
data class AppPreferences(
    val favoriteIds: Set<String> = setOf("jtv_main", "bd_somoy", "int_aje"),
    val recentIds: List<String> = listOf("jtv_main", "bd_somoy", "int_dw"),
    val reminderIds: Set<String> = emptySet(),
    val customChannels: List<TvChannel> = emptyList(),
    val syncedChannels: List<TvChannel> = emptyList(),
    val savedBulletins: List<GeneratedNewsBulletin> = emptyList(),
    val savedYouTubeEvents: List<YouTubeLiveEvent> = emptyList(),
    val reporterSubmissions: List<ReporterSubmission> = emptyList(),
    val videoQuality: VideoQuality = VideoQuality.AUTO,
    val autoPlayOnLaunch: Boolean = true,
    val dataSaverEnabled: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val banglaVoiceEnabled: Boolean = true
)

sealed interface SyncState {
    data object Idle : SyncState
    data object Syncing : SyncState
    data class Success(val addedCount: Int) : SyncState
    data class Error(val message: String) : SyncState
}

@Immutable
data class PlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isMuted: Boolean = false,
    val isLive: Boolean = true,
    val usingBackup: Boolean = false,
    val errorMessage: String? = null,
    val currentVideoHeight: Int = 0,
    val videoAspectRatio: Float = 16f / 9f,
    val hasRenderedFirstFrame: Boolean = false,
    val aspectMode: AspectMode = AspectMode.FIT,
    val sleepTimerMinutesRemaining: Int? = null,
    val isBehindLiveWindow: Boolean = false
)

enum class AppDestination {
    LIVE,
    CHANNELS,
    NEWS,
    STUDIO,
    GUIDE,
    SETTINGS
}
