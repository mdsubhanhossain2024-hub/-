package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BanglaVoiceManager
import com.example.data.AppDestination
import com.example.data.AppPreferences
import com.example.data.BangladeshNewsRepository
import com.example.data.BroadcastStyle
import com.example.data.ChannelCatalog
import com.example.data.ChannelCategory
import com.example.data.ChannelFilter
import com.example.data.GeneratedNewsBulletin
import com.example.data.LocalBulletin
import com.example.data.M3uParser
import com.example.data.NewsAiRepository
import com.example.data.NewsArticle
import com.example.data.NewsFeedState
import com.example.data.NewsSourceFilter
import com.example.data.PlaceholderNewsAiRepository
import com.example.data.PlayerUiState
import com.example.data.PosterArtwork
import com.example.data.PreferencesRepository
import com.example.data.ProgramItem
import com.example.data.ReporterSubmission
import com.example.data.SherpurUpazilas
import com.example.data.StudioMode
import com.example.data.SyncState
import com.example.data.TvChannel
import com.example.data.VideoQuality
import com.example.data.YouTubeLiveEvent
import com.example.player.LiveTvPlayerManager
import com.example.util.ShareUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

data class TvUiState(
    val destination: AppDestination = AppDestination.LIVE,
    val allChannels: List<TvChannel> = ChannelCatalog.defaultChannels,
    val activeChannel: TvChannel = ChannelCatalog.defaultChannels.first(),
    val selectedFilter: ChannelFilter = ChannelFilter.ALL,
    val guideFilter: ChannelFilter = ChannelFilter.ALL,
    val searchQuery: String = "",
    val isGridLayout: Boolean = false,
    val isFullscreen: Boolean = false,
    val showAddStreamDialog: Boolean = false,
    val preferences: AppPreferences = AppPreferences(),
    val playerState: PlayerUiState = PlayerUiState(),
    val syncState: SyncState = SyncState.Idle,
    val bulletins: List<LocalBulletin> = ChannelCatalog.localBulletins,
    val schedule: List<ProgramItem> = ChannelCatalog.programSchedule,
    val bstClockLabel: String = "",
    val currentBstMinutesOfDay: Int = 0,
    val activeVoiceTag: String? = null,
    val isBanglaVoiceAvailable: Boolean = true,
    val studioDraft: GeneratedNewsBulletin? = null,
    val isGeneratingBulletin: Boolean = false,
    val studioMode: StudioMode = StudioMode.NEWSROOM,
    val activeYouTubeVideoId: String? = null,
    val newsFeedState: NewsFeedState = NewsFeedState.Idle,
    val selectedNewsSource: NewsSourceFilter = NewsSourceFilter.ALL,
    val selectedSherpurUpazila: String = SherpurUpazilas.ALL
) {
    val filteredNewsArticles: List<NewsArticle>
        get() {
            val loaded = (newsFeedState as? NewsFeedState.Loaded)?.articles ?: return emptyList()
            val bySource = when (selectedNewsSource) {
                NewsSourceFilter.ALL -> loaded
                NewsSourceFilter.SHERPUR -> loaded.filter { it.isSherpurFeed }
                NewsSourceFilter.PROTHOM_ALO -> loaded.filter { it.sourceKey == "prothom_alo" }
                NewsSourceFilter.BBC_BANGLA -> loaded.filter { it.sourceKey == "bbc_bangla" }
                NewsSourceFilter.JAGONEWS -> loaded.filter { it.sourceKey == "jagonews" }
                NewsSourceFilter.DHAKA_POST -> loaded.filter { it.sourceKey == "dhaka_post" }
            }
            return if (selectedSherpurUpazila == SherpurUpazilas.ALL) {
                bySource
            } else {
                bySource.filter {
                    it.matchedUpazila == selectedSherpurUpazila ||
                        it.title.contains(selectedSherpurUpazila) ||
                        it.summary.contains(selectedSherpurUpazila)
                }
            }
        }

    val filteredReporterSubmissions: List<ReporterSubmission>
        get() = if (selectedSherpurUpazila == SherpurUpazilas.ALL) {
            preferences.reporterSubmissions
        } else {
            preferences.reporterSubmissions.filter { it.upazila == selectedSherpurUpazila }
        }

    val tickerHeadlineText: String
        get() {
            val pinned = preferences.savedBulletins.take(3).map { "${it.area}: ${it.headline}" }
            val liveNews = (newsFeedState as? NewsFeedState.Loaded)?.articles
                ?.take(6)
                ?.map { "${it.sourceName}: ${it.title}" }
                .orEmpty()
            val combined = (pinned + liveNews)
            return if (combined.isNotEmpty()) {
                combined.joinToString("   •   ")
            } else {
                "ঝিনাইগাতী টিভি HD • শেরপুর ৫ উপজেলা • বাংলাদেশ দৈনিক সংবাদ • সরাসরি ফেসবুক ও ইউটিউবে শেয়ার করুন •"
            }
        }
    val favoriteChannels: List<TvChannel>
        get() = allChannels.filter { it.id in preferences.favoriteIds }

    val recentChannels: List<TvChannel>
        get() = preferences.recentIds.mapNotNull { id -> allChannels.find { it.id == id } }

    val localChannels: List<TvChannel>
        get() = allChannels.filter { it.category == ChannelCategory.LOCAL || it.category == ChannelCategory.CULTURE }

    val nationalChannels: List<TvChannel>
        get() = allChannels.filter { it.category == ChannelCategory.NATIONAL || it.category == ChannelCategory.NEWS }

    val internationalChannels: List<TvChannel>
        get() = allChannels.filter { it.category == ChannelCategory.INTERNATIONAL }

    val filteredChannels: List<TvChannel>
        get() {
            val byFilter = when (selectedFilter) {
                ChannelFilter.ALL -> allChannels
                ChannelFilter.LOCAL -> allChannels.filter { it.category == ChannelCategory.LOCAL }
                ChannelFilter.NATIONAL -> allChannels.filter { it.category == ChannelCategory.NATIONAL }
                ChannelFilter.INTERNATIONAL -> allChannels.filter { it.category == ChannelCategory.INTERNATIONAL }
                ChannelFilter.NEWS -> allChannels.filter {
                    it.category == ChannelCategory.NEWS ||
                        it.secondaryTag.contains("news", ignoreCase = true) ||
                        it.secondaryTag.contains("সংবাদ")
                }
                ChannelFilter.CULTURE -> allChannels.filter { it.category == ChannelCategory.CULTURE }
                ChannelFilter.FAVORITES -> allChannels.filter { it.id in preferences.favoriteIds }
            }
            val q = searchQuery.trim()
            if (q.isEmpty()) return byFilter
            val qAscii = TvViewModel.toAsciiDigits(q)
            return byFilter.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.shortCode.contains(q, ignoreCase = true) ||
                    it.regionLabel.contains(q, ignoreCase = true) ||
                    it.currentShow.contains(q, ignoreCase = true) ||
                    it.language.contains(q, ignoreCase = true) ||
                    it.number.contains(qAscii, ignoreCase = true) ||
                    TvViewModel.toBanglaDigits(it.number).contains(q)
            }
        }

    val filteredSchedule: List<ProgramItem>
        get() = when (guideFilter) {
            ChannelFilter.ALL -> schedule
            ChannelFilter.LOCAL -> schedule.filter { it.category == ChannelCategory.LOCAL }
            ChannelFilter.NATIONAL -> schedule.filter { it.category == ChannelCategory.NATIONAL }
            ChannelFilter.INTERNATIONAL -> schedule.filter { it.category == ChannelCategory.INTERNATIONAL }
            ChannelFilter.NEWS -> schedule.filter {
                it.category == ChannelCategory.NEWS ||
                    it.title.contains("news", ignoreCase = true) ||
                    it.title.contains("সংবাদ")
            }
            ChannelFilter.CULTURE -> schedule.filter { it.category == ChannelCategory.CULTURE }
            ChannelFilter.FAVORITES -> schedule.filter { it.channelId in preferences.favoriteIds }
        }
}

class TvViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    val playerManager = LiveTvPlayerManager(application)
    private val voiceManager = BanglaVoiceManager(application)
    private val newsAiRepository: NewsAiRepository = PlaceholderNewsAiRepository()

    private val _uiState = MutableStateFlow(TvUiState())
    val uiState: StateFlow<TvUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var hasInitializedPlayback = false
    private var lastAppliedQuality: Pair<VideoQuality, Boolean>? = null
    private var wasPlayingBeforePause = false
    private var wasPlayingBeforeLeavingLive = false

    init {
        startBstClock()
        observePreferences()
        observePlayer()
        observeVoice()
        refreshDailyNews()
    }

    private fun startBstClock() {
        viewModelScope.launch {
            val bstZone = TimeZone.getTimeZone("Asia/Dhaka")
            while (true) {
                val cal = Calendar.getInstance(bstZone)
                val hour24 = cal.get(Calendar.HOUR_OF_DAY)
                val minute = cal.get(Calendar.MINUTE)
                val minutes = hour24 * 60 + minute
                _uiState.update {
                    it.copy(
                        bstClockLabel = "${formatBstTime(hour24, minute)} BST",
                        currentBstMinutesOfDay = minutes
                    )
                }
                delay(30_000L)
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val merged = prefs.customChannels + ChannelCatalog.defaultChannels + prefs.syncedChannels
                val currentActive = _uiState.value.activeChannel
                val nextActive = merged.firstOrNull { it.id == currentActive.id } ?: merged.first()
                val mergedBulletins = prefs.savedBulletins.map { b ->
                    LocalBulletin(
                        id = b.id,
                        area = b.area,
                        headline = b.headline,
                        summary = b.script,
                        tag = b.style.tagLabel,
                        timeLabel = b.timeLabel
                    )
                } + ChannelCatalog.localBulletins
                _uiState.update {
                    it.copy(
                        preferences = prefs,
                        allChannels = merged,
                        activeChannel = nextActive,
                        bulletins = mergedBulletins
                    )
                }
                val nextQualityKey = prefs.videoQuality to prefs.dataSaverEnabled
                if (lastAppliedQuality != nextQualityKey) {
                    lastAppliedQuality = nextQualityKey
                    playerManager.applyQuality(prefs.videoQuality, prefs.dataSaverEnabled)
                }

                if (!hasInitializedPlayback) {
                    hasInitializedPlayback = true
                    val startChannel = prefs.recentIds.firstOrNull()?.let { id ->
                        merged.firstOrNull { it.id == id }
                    } ?: merged.first()
                    _uiState.update { it.copy(activeChannel = startChannel) }
                    playerManager.playChannel(startChannel, autoPlay = prefs.autoPlayOnLaunch)
                }
            }
        }
    }

    private fun observePlayer() {
        viewModelScope.launch {
            playerManager.uiState.collect { pState ->
                _uiState.update { it.copy(playerState = pState) }
            }
        }
    }

    private fun observeVoice() {
        viewModelScope.launch {
            voiceManager.activeTag.collect { tag ->
                _uiState.update { it.copy(activeVoiceTag = tag) }
            }
        }
        viewModelScope.launch {
            voiceManager.isBanglaAvailable.collect { available ->
                _uiState.update { it.copy(isBanglaVoiceAvailable = available) }
            }
        }
    }

    fun speakBanglaIfEnabled(text: String, tag: String? = null) {
        if (_uiState.value.preferences.banglaVoiceEnabled) {
            voiceManager.speak(text, tag = tag)
        }
    }

    fun toggleReadBulletin(bulletin: LocalBulletin) {
        val tag = "bulletin_${bulletin.id}"
        if (_uiState.value.activeVoiceTag == tag) {
            voiceManager.stop()
            return
        }
        val text = "${bulletin.area}। ${bulletin.headline}। ${bulletin.summary}"
        voiceManager.speak(text, tag = tag)
        if (!_uiState.value.isBanglaVoiceAvailable) {
            viewModelScope.launch {
                _messages.emit("বাংলা ভয়েস প্যাক (TTS) চালু করতে ফোনের সেটিংস থেকে বাংলা ডাউনলোড করুন")
            }
        }
    }

    fun testBanglaVoice() {
        val sample = "স্বাগতম ঝিনাইগাতী টিভিতে। এখন সব ঘোষণা বাংলায় শোনানো হবে।"
        voiceManager.speak(sample, tag = "voice_test")
        viewModelScope.launch {
            if (_uiState.value.isBanglaVoiceAvailable) {
                _messages.emit("বাংলা ভয়েস চালু হচ্ছে…")
            } else {
                _messages.emit("ডিভাইসে বাংলা ভয়েস প্যাক পাওয়া যায়নি। সিস্টেম TTS সেটিংস দেখুন।")
            }
        }
    }

    fun stopBanglaVoice() {
        voiceManager.stop()
    }

    fun generateNewsBulletin(
        topic: String,
        area: String,
        style: BroadcastStyle,
        reporterName: String = "ঝিনাইগাতী নিউজ ডেস্ক"
    ) {
        if (_uiState.value.isGeneratingBulletin) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingBulletin = true) }
            val timeLabel = _uiState.value.bstClockLabel.ifBlank { "আজ • BST" }
            val result = newsAiRepository.generateBulletin(
                topic = topic,
                area = area,
                style = style,
                timeLabel = timeLabel,
                reporterName = reporterName
            )
            result.onSuccess { generated ->
                _uiState.update {
                    it.copy(
                        studioDraft = generated,
                        isGeneratingBulletin = false
                    )
                }
                speakBanglaIfEnabled(generated.headline, tag = "studio_${generated.id}")
                _messages.emit("নমুনা সংবাদ ড্রাফট তৈরি হয়েছে")
            }.onFailure { err ->
                _uiState.update { it.copy(isGeneratingBulletin = false) }
                _messages.emit(err.localizedMessage ?: "ড্রাফট তৈরি করা যায়নি")
            }
        }
    }

    fun updateStudioDraft(headline: String, script: String, reporterName: String = "ঝিনাইগাতী নিউজ ডেস্ক") {
        _uiState.update { state ->
            val current = state.studioDraft ?: return@update state
            state.copy(
                studioDraft = current.copy(
                    headline = headline,
                    script = script,
                    reporterName = reporterName,
                    tickerText = "ঝিনাইগাতী টিভি (${current.style.tagLabel}) • ${current.area} — $headline • প্রতিবেদন: $reporterName"
                )
            )
        }
    }

    fun setStudioMode(mode: StudioMode) {
        _uiState.update { it.copy(studioMode = mode) }
    }

    fun openStudioMode(mode: StudioMode) {
        _uiState.update { it.copy(studioMode = mode) }
        navigateTo(AppDestination.STUDIO)
    }

    fun refreshDailyNews() {
        if (_uiState.value.newsFeedState is NewsFeedState.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(newsFeedState = NewsFeedState.Loading) }
            val result = BangladeshNewsRepository.fetchAllFeeds()
            result.onSuccess { articles ->
                val updatedAt = _uiState.value.bstClockLabel.ifBlank { "এইমাত্র" }
                _uiState.update {
                    it.copy(
                        newsFeedState = NewsFeedState.Loaded(
                            articles = articles,
                            lastUpdatedLabel = updatedAt
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        newsFeedState = NewsFeedState.Error(
                            err.localizedMessage ?: "ইন্টারনেট সংযোগ না থাকায় দৈনিক সংবাদ আনা যায়নি।"
                        )
                    )
                }
            }
        }
    }

    fun setNewsSourceFilter(source: NewsSourceFilter) {
        _uiState.update { it.copy(selectedNewsSource = source) }
    }

    fun setSherpurUpazilaFilter(upazila: String) {
        _uiState.update { it.copy(selectedSherpurUpazila = upazila) }
    }

    fun toggleSpeakArticle(article: NewsArticle) {
        val tag = "article_${article.id}"
        if (_uiState.value.activeVoiceTag == tag) {
            voiceManager.stop()
            return
        }
        voiceManager.speak("${article.sourceName}। ${article.title}। ${article.summary}", tag = tag)
    }

    fun loadArticleInStudio(article: NewsArticle) {
        val area = article.matchedUpazila ?: "বাংলাদেশ"
        val draft = GeneratedNewsBulletin(
            id = "from_${article.id}",
            area = area,
            style = BroadcastStyle.BREAKING,
            headline = article.title,
            tickerText = "${article.sourceName} • $area — ${article.title} • ঝিনাইগাতী টিভি",
            script = "ঝিনাইগাতী টিভি নিউজ ডেস্ক। সূত্র: ${article.sourceName}। ${article.title}। ${article.summary}",
            timeLabel = article.publishedAtLabel,
            reporterName = article.sourceName,
            isPlaceholderSample = false
        )
        _uiState.update { it.copy(studioDraft = draft, studioMode = StudioMode.NEWSROOM) }
        navigateTo(AppDestination.STUDIO)
        showMessage("সংবাদটি ব্রডকাস্ট স্টুডিওতে লোড হয়েছে")
    }

    fun playYouTubeVideo(videoId: String) {
        _uiState.update { it.copy(activeYouTubeVideoId = videoId, studioMode = StudioMode.YOUTUBE) }
        navigateTo(AppDestination.STUDIO)
    }

    fun saveYouTubeEvent(title: String, rawUrlOrId: String, category: String) {
        val videoId = ShareUtils.extractYouTubeVideoId(rawUrlOrId)
        if (videoId == null) {
            showMessage("সঠিক ইউটিউব লিংক বা ১১ অক্ষরের ভিডিও ID দিন")
            return
        }
        val ev = YouTubeLiveEvent(
            id = "yt_${videoId}",
            title = title.trim().ifEmpty { "ইউটিউব লাইভ অনুষ্ঠান" },
            videoId = videoId,
            categoryLabel = category,
            addedAtLabel = _uiState.value.bstClockLabel.ifBlank { "আজ • BST" }
        )
        viewModelScope.launch {
            prefsRepo.saveYouTubeEvent(ev)
            _uiState.update { it.copy(activeYouTubeVideoId = videoId) }
            showMessage("ইউটিউব লাইভ অনুষ্ঠান তালিকায় সেভ হয়েছে")
        }
    }

    fun deleteYouTubeEvent(eventId: String) {
        viewModelScope.launch {
            prefsRepo.removeYouTubeEvent(eventId)
            showMessage("ইউটিউব লাইভ অনুষ্ঠানটি মুছে ফেলা হয়েছে")
        }
    }

    fun submitReporterReport(
        reporterName: String,
        designation: String,
        upazila: String,
        headline: String,
        reportText: String,
        liveUrl: String
    ) {
        val submission = ReporterSubmission(
            id = "rep_${UUID.randomUUID().toString().take(8)}",
            reporterName = reporterName,
            designation = designation,
            upazila = upazila,
            headline = headline,
            reportText = reportText,
            liveUrl = liveUrl,
            timeLabel = _uiState.value.bstClockLabel.ifBlank { "আজ • BST" }
        )
        viewModelScope.launch {
            prefsRepo.addReporterSubmission(submission)
            speakBanglaIfEnabled("$upazila থেকে $reporterName-এর নতুন মাঠ রিপোর্ট যুক্ত হয়েছে।")
            showMessage("মাঠ রিপোর্টটি সফলভাবে যুক্ত হয়েছে")
        }
    }

    fun deleteReporterReport(submissionId: String) {
        viewModelScope.launch {
            prefsRepo.removeReporterSubmission(submissionId)
            showMessage("মাঠ রিপোর্টটি মুছে ফেলা হয়েছে")
        }
    }

    fun toggleSpeakReport(report: ReporterSubmission) {
        val tag = "report_${report.id}"
        if (_uiState.value.activeVoiceTag == tag) {
            voiceManager.stop()
            return
        }
        voiceManager.speak(
            "${report.upazila} থেকে ${report.reporterName}। ${report.headline}। ${report.reportText}",
            tag = tag
        )
    }

    fun loadReportInStudio(report: ReporterSubmission) {
        val draft = GeneratedNewsBulletin(
            id = "studio_${report.id}",
            area = report.upazila,
            style = BroadcastStyle.FIELD_REPORT,
            headline = report.headline,
            tickerText = "সরাসরি মাঠ রিপোর্ট (${report.upazila}) • ${report.reporterName}: ${report.headline}",
            script = "সরাসরি যুক্ত আছি শেরপুরের ${report.upazila} থেকে, আমি ${report.reporterName}, ${report.designation}। ${report.reportText}। ঝিনাইগাতী টিভি।",
            timeLabel = report.timeLabel,
            reporterName = "${report.reporterName} (${report.designation})",
            isPlaceholderSample = false
        )
        _uiState.update { it.copy(studioDraft = draft, studioMode = StudioMode.NEWSROOM) }
        navigateTo(AppDestination.STUDIO)
        showMessage("মাঠ রিপোর্টটি ব্রডকাস্ট মনিটরে লোড হয়েছে")
    }

    fun saveStudioBulletin(bulletin: GeneratedNewsBulletin) {
        viewModelScope.launch {
            prefsRepo.saveBulletin(bulletin)
            val msg = "বুলেটিনটি হোমে সেভ করা হয়েছে"
            speakBanglaIfEnabled(msg)
            _messages.emit(msg)
        }
    }

    fun deleteSavedBulletin(bulletinId: String) {
        viewModelScope.launch {
            prefsRepo.removeBulletin(bulletinId)
            if (_uiState.value.activeVoiceTag == "studio_$bulletinId") {
                voiceManager.stop()
            }
            _messages.emit("বুলেটিন মুছে ফেলা হয়েছে")
        }
    }

    fun toggleSpeakStudioBulletin(bulletin: GeneratedNewsBulletin) {
        val tag = "studio_${bulletin.id}"
        if (_uiState.value.activeVoiceTag == tag) {
            voiceManager.stop()
            return
        }
        voiceManager.speak(bulletin.script, tag = tag)
        if (!_uiState.value.isBanglaVoiceAvailable) {
            viewModelScope.launch {
                _messages.emit("বাংলা ভয়েস প্যাক (TTS) চালু করতে ফোনের সেটিংস থেকে বাংলা ডাউনলোড করুন")
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        val current = _uiState.value.destination
        if (current == destination) return

        val leavingLive = current == AppDestination.LIVE && destination != AppDestination.LIVE
        val returningToLive = current != AppDestination.LIVE && destination == AppDestination.LIVE

        if (leavingLive && !_uiState.value.isFullscreen) {
            wasPlayingBeforeLeavingLive =
                playerManager.player.playWhenReady || playerManager.player.isPlaying
            playerManager.releaseCodec()
        }

        _uiState.update { it.copy(destination = destination) }

        if (returningToLive && wasPlayingBeforeLeavingLive && _uiState.value.playerState.errorMessage == null) {
            wasPlayingBeforeLeavingLive = false
            playerManager.resume()
        }
    }

    fun selectChannel(channel: TvChannel, navigateToLive: Boolean = true) {
        wasPlayingBeforeLeavingLive = false
        _uiState.update {
            it.copy(
                activeChannel = channel,
                destination = if (navigateToLive) AppDestination.LIVE else it.destination
            )
        }
        playerManager.playChannel(channel, autoPlay = true)
        speakBanglaIfEnabled("চ্যানেল ${toBanglaDigits(channel.number)}, ${channel.name} চালু হচ্ছে", tag = "channel_${channel.id}")
        viewModelScope.launch { prefsRepo.pushRecent(channel.id) }
    }

    fun selectChannelById(channelId: String) {
        val found = _uiState.value.allChannels.firstOrNull { it.id == channelId } ?: return
        selectChannel(found, navigateToLive = true)
    }

    fun stepChannel(delta: Int) {
        val channels = _uiState.value.allChannels
        if (channels.isEmpty()) return
        val currentIndex = channels.indexOfFirst { it.id == _uiState.value.activeChannel.id }
            .coerceAtLeast(0)
        val nextIndex = (currentIndex + delta + channels.size) % channels.size
        selectChannel(channels[nextIndex], navigateToLive = false)
    }

    fun setFilter(filter: ChannelFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun setGuideFilter(filter: ChannelFilter) {
        _uiState.update { it.copy(guideFilter = filter) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onVoiceSearchResult(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isEmpty()) return
        _uiState.update { it.copy(searchQuery = clean) }
        val count = _uiState.value.filteredChannels.size
        val msg = if (count > 0) {
            "‘$clean’ এর জন্য ${toBanglaDigits(count.toString())}টি চ্যানেল পাওয়া গেছে"
        } else {
            "‘$clean’ নামে কোনো চ্যানেল পাওয়া যায়নি"
        }
        speakBanglaIfEnabled(msg, tag = "voice_search")
        viewModelScope.launch { _messages.emit(msg) }
    }

    fun showMessage(message: String) {
        viewModelScope.launch { _messages.emit(message) }
    }

    fun toggleGridLayout() {
        _uiState.update { it.copy(isGridLayout = !it.isGridLayout) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun openAddStreamDialog() {
        _uiState.update { it.copy(showAddStreamDialog = true) }
    }

    fun closeAddStreamDialog() {
        _uiState.update { it.copy(showAddStreamDialog = false) }
    }

    fun toggleFavorite(channelId: String) {
        viewModelScope.launch {
            val wasFav = channelId in _uiState.value.preferences.favoriteIds
            val chName = _uiState.value.allChannels.firstOrNull { it.id == channelId }?.name ?: "চ্যানেল"
            prefsRepo.toggleFavorite(channelId)
            val msg = if (wasFav) "$chName প্রিয় তালিকা থেকে সরানো হয়েছে" else "$chName প্রিয় তালিকায় যোগ হয়েছে"
            speakBanglaIfEnabled(msg, tag = "fav_$channelId")
            _messages.emit(msg)
        }
    }

    fun toggleReminder(program: ProgramItem) {
        viewModelScope.launch {
            val wasSet = program.id in _uiState.value.preferences.reminderIds
            prefsRepo.toggleReminder(program.id)
            val msg = if (wasSet) {
                "${program.title} অনুষ্ঠানের রিমাইন্ডার বাতিল হয়েছে"
            } else {
                "${program.title} অনুষ্ঠানের রিমাইন্ডার সেট হয়েছে (${formatBstTime(program.startHourBst, program.startMinuteBst)})"
            }
            speakBanglaIfEnabled(msg, tag = "remind_${program.id}")
            _messages.emit(msg)
        }
    }

    fun addCustomChannel(name: String, url: String, category: ChannelCategory) {
        val cleanName = name.trim()
        val cleanUrl = url.trim()
        val shortCode = cleanName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "TV" }
        val customNumber = (70 + _uiState.value.preferences.customChannels.size + 1).toString()
        val newChannel = TvChannel(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            number = customNumber,
            name = cleanName,
            shortCode = shortCode.take(4),
            regionLabel = when (category) {
                ChannelCategory.LOCAL -> "ঝিনাইগাতী কাস্টম"
                ChannelCategory.NATIONAL -> "বাংলাদেশ কাস্টম"
                ChannelCategory.INTERNATIONAL -> "আন্তর্জাতিক কাস্টম"
                ChannelCategory.NEWS -> "সংবাদ কাস্টম"
                ChannelCategory.CULTURE -> "সংস্কৃতি কাস্টম"
            },
            category = category,
            secondaryTag = "কাস্টম HLS",
            streamUrl = cleanUrl,
            language = "বাংলা / লাইভ",
            resolutionLabel = "লাইভ",
            description = "এই ডিভাইসে সেভ করা আপনার নিজস্ব লাইভ স্ট্রিম।",
            currentShow = "লাইভ সম্প্রচার",
            poster = when (category) {
                ChannelCategory.LOCAL -> PosterArtwork.JHENAIGATI_HILLS
                ChannelCategory.NATIONAL, ChannelCategory.NEWS -> PosterArtwork.DHAKA_SKYLINE
                ChannelCategory.INTERNATIONAL -> PosterArtwork.GLOBAL_STUDIO
                ChannelCategory.CULTURE -> PosterArtwork.CULTURAL_STAGE
            },
            accentHex = 0xFF10B981,
            isCustom = true,
            viewerCountHint = "কাস্টম"
        )
        viewModelScope.launch {
            prefsRepo.addCustomChannel(newChannel)
            _uiState.update { it.copy(showAddStreamDialog = false) }
            selectChannel(newChannel, navigateToLive = true)
            _messages.emit("$cleanName যোগ করা হয়েছে")
        }
    }

    fun removeCustomChannel(channelId: String) {
        viewModelScope.launch {
            prefsRepo.removeCustomChannel(channelId)
            val msg = "কাস্টম স্ট্রিম মুছে ফেলা হয়েছে"
            speakBanglaIfEnabled(msg)
            _messages.emit(msg)
        }
    }

    fun syncBangladeshPlaylist() {
        if (_uiState.value.syncState is SyncState.Syncing) return
        viewModelScope.launch {
            _uiState.update { it.copy(syncState = SyncState.Syncing) }
            val existingUrls = _uiState.value.allChannels.map { it.streamUrl }.toSet()
            val result = M3uParser.fetchBangladeshPlaylist(existingUrls = existingUrls)
            result.onSuccess { fetched ->
                if (fetched.isNotEmpty()) {
                    prefsRepo.saveSyncedChannels(fetched)
                    _uiState.update { it.copy(syncState = SyncState.Success(fetched.size)) }
                    val msg = "${toBanglaDigits(fetched.size.toString())}টি পাবলিক বাংলাদেশি চ্যানেল যোগ হয়েছে"
                    speakBanglaIfEnabled(msg)
                    _messages.emit(msg)
                } else {
                    _uiState.update { it.copy(syncState = SyncState.Success(0)) }
                    val msg = "চ্যানেল তালিকা ইতিমধ্যেই আপডেট আছে"
                    speakBanglaIfEnabled(msg)
                    _messages.emit(msg)
                }
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "নেটওয়ার্ক পাওয়া যায়নি"
                _uiState.update { it.copy(syncState = SyncState.Error(msg)) }
                val userMsg = "প্লেলিস্ট সার্ভারে সংযোগ করা যায়নি"
                speakBanglaIfEnabled(userMsg)
                _messages.emit(userMsg)
            }
        }
    }

    fun setVideoQuality(quality: VideoQuality) {
        viewModelScope.launch {
            prefsRepo.setVideoQuality(quality)
            val dataSaver = prefsRepo.preferencesFlow.first().dataSaverEnabled
            playerManager.applyQuality(quality, dataSaver)
            val msg = "ভিডিও মান ${quality.label} করা হয়েছে"
            speakBanglaIfEnabled(msg)
            _messages.emit(msg)
        }
    }

    fun setAutoPlay(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoPlay(enabled) }
    }

    fun setDataSaver(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDataSaver(enabled)
            playerManager.applyQuality(_uiState.value.preferences.videoQuality, enabled)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun setBanglaVoice(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBanglaVoice(enabled)
            if (!enabled) {
                voiceManager.stop()
                _messages.emit("বাংলা ভয়েস ঘোষণা বন্ধ করা হয়েছে")
            } else {
                voiceManager.speak("বাংলা ভয়েস ঘোষণা চালু হয়েছে।", tag = "voice_on")
                _messages.emit("বাংলা ভয়েস ঘোষণা চালু হয়েছে")
            }
        }
    }

    fun onAppPaused() {
        val activePlayback = playerManager.player.playWhenReady || playerManager.player.isPlaying
        if (activePlayback) {
            wasPlayingBeforePause = true
        }
        playerManager.pause()
    }

    fun onAppStopped() {
        val activePlayback = playerManager.player.playWhenReady || playerManager.player.isPlaying
        if (activePlayback) {
            wasPlayingBeforePause = true
        }
        playerManager.releaseCodec()
    }

    fun onAppResumed() {
        val isPlayerVisible = _uiState.value.destination == AppDestination.LIVE || _uiState.value.isFullscreen
        if (isPlayerVisible && wasPlayingBeforePause && _uiState.value.playerState.errorMessage == null) {
            wasPlayingBeforePause = false
            playerManager.resume()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
        playerManager.release()
    }

    companion object {
        private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

        fun toBanglaDigits(input: String): String = buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') append(banglaDigits[ch - '0']) else append(ch)
            }
        }

        fun toAsciiDigits(input: String): String = buildString(input.length) {
            for (ch in input) {
                val idx = banglaDigits.indexOf(ch)
                if (idx >= 0) append(('0' + idx)) else append(ch)
            }
        }

        fun formatBstTime(hour24: Int, minute: Int): String {
            val period = when (hour24) {
                in 0..5 -> "রাত"
                in 6..11 -> "সকাল"
                in 12..14 -> "দুপুর"
                in 15..17 -> "বিকাল"
                in 18..19 -> "সন্ধ্যা"
                else -> "রাত"
            }
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val mm = minute.toString().padStart(2, '0')
            return "$period ${toBanglaDigits(hour12.toString())}:${toBanglaDigits(mm)}"
        }
    }
}
