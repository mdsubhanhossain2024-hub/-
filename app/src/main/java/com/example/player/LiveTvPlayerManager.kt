package com.example.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.data.AspectMode
import com.example.data.PlayerUiState
import com.example.data.TvChannel
import com.example.data.VideoQuality
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class LiveTvPlayerManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var activeChannel: TvChannel? = null
    private var currentStreamUrl: String? = null
    private var usingBackup = false
    private var codecRecoveryAttempts = 0
    private var sleepJob: Job? = null

    private val httpDataSourceFactory = DefaultHttpDataSource.Factory()
        .setUserAgent("JhenaigatiTV/1.0 (Android; Media3)")
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(12_000)
        .setReadTimeoutMs(15_000)

    private val renderersFactory = DefaultRenderersFactory(appContext)
        .setEnableDecoderFallback(true)

    val player: ExoPlayer = ExoPlayer.Builder(appContext, renderersFactory)
        .setMediaSourceFactory(
            DefaultMediaSourceFactory(httpDataSourceFactory)
                .setLiveTargetOffsetMs(5_000)
        )
        .setLivePlaybackSpeedControl(
            DefaultLivePlaybackSpeedControl.Builder()
                .setFallbackMaxPlaybackSpeed(1.04f)
                .setFallbackMinPlaybackSpeed(0.96f)
                .build()
        )
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build(),
            true
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            val isLive = player.isCurrentMediaItemLive
            if (playbackState == Player.STATE_READY) {
                codecRecoveryAttempts = 0
            }
            _uiState.update {
                it.copy(
                    isBuffering = buffering,
                    isLive = isLive,
                    errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage,
                    isBehindLiveWindow = if (playbackState == Player.STATE_READY) false else it.isBehindLiveWindow
                )
            }
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.height > 0 && videoSize.width > 0) {
                val ratio = ((videoSize.width * videoSize.pixelWidthHeightRatio) / videoSize.height.toFloat())
                    .coerceIn(0.5f, 3.0f)
                _uiState.update {
                    it.copy(
                        currentVideoHeight = videoSize.height,
                        videoAspectRatio = ratio
                    )
                }
            }
        }

        override fun onRenderedFirstFrame() {
            _uiState.update { it.copy(hasRenderedFirstFrame = true, isBuffering = false, errorMessage = null) }
        }

        override fun onPlayerError(error: PlaybackException) {
            if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                _uiState.update { it.copy(isBehindLiveWindow = true, errorMessage = null) }
                player.seekToDefaultPosition()
                player.prepare()
                player.play()
                return
            }

            if (isDecoderOrCodecError(error) && codecRecoveryAttempts < 2) {
                codecRecoveryAttempts++
                _uiState.update { it.copy(isBuffering = true, errorMessage = null) }
                val url = currentStreamUrl
                player.stop()
                if (!url.isNullOrBlank()) {
                    loadUrl(url, autoPlay = true)
                } else {
                    player.prepare()
                    player.play()
                }
                return
            }

            // Auto-try backup stream once silently before surfacing error UI
            val backup = activeChannel?.backupStreamUrl
            if (!usingBackup && !backup.isNullOrBlank() && backup != activeChannel?.streamUrl) {
                usingBackup = true
                _uiState.update { it.copy(usingBackup = true, isBuffering = true, errorMessage = null) }
                loadUrl(backup, autoPlay = true)
                return
            }

            _uiState.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = error.localizedMessage ?: "সম্প্রচার এখন পাওয়া যাচ্ছে না"
                )
            }
        }
    }

    init {
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setPreferredAudioLanguage("bn")
            .build()
        player.addListener(listener)
    }

    private fun isDecoderOrCodecError(error: PlaybackException): Boolean {
        val decoderErrorCode = when (error.errorCode) {
            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
            PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES -> true
            else -> false
        }
        if (decoderErrorCode) return true
        val causeMessage = error.cause?.message.orEmpty()
        return causeMessage.contains("resource manager", ignoreCase = true) ||
            causeMessage.contains("MediaCodec", ignoreCase = true)
    }

    fun playChannel(channel: TvChannel, autoPlay: Boolean = true, forceBackup: Boolean = false) {
        val targetUrl = if (forceBackup && !channel.backupStreamUrl.isNullOrBlank()) {
            usingBackup = true
            channel.backupStreamUrl
        } else {
            usingBackup = false
            channel.streamUrl
        }
        activeChannel = channel
        codecRecoveryAttempts = 0
        _uiState.update {
            it.copy(
                errorMessage = null,
                isBuffering = true,
                usingBackup = usingBackup,
                isBehindLiveWindow = false,
                currentVideoHeight = 0,
                hasRenderedFirstFrame = false
            )
        }
        loadUrl(targetUrl, autoPlay)
    }

    private fun loadUrl(url: String, autoPlay: Boolean) {
        currentStreamUrl = url
        _uiState.update { it.copy(hasRenderedFirstFrame = false) }
        val mediaItem = MediaItem.Builder()
            .setUri(Uri.parse(url))
            .setLiveConfiguration(
                MediaItem.LiveConfiguration.Builder()
                    .setMaxPlaybackSpeed(1.03f)
                    .setMinPlaybackSpeed(0.97f)
                    .build()
            )
            .build()
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = autoPlay
    }

    fun retry() {
        val channel = activeChannel ?: return
        playChannel(channel, autoPlay = true, forceBackup = usingBackup)
    }

    fun switchToBackup() {
        val channel = activeChannel ?: return
        val nextUseBackup = !usingBackup && !channel.backupStreamUrl.isNullOrBlank()
        playChannel(channel, autoPlay = true, forceBackup = nextUseBackup)
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE || player.playbackState == Player.STATE_ENDED) {
                if (player.currentMediaItem == null && !currentStreamUrl.isNullOrBlank()) {
                    loadUrl(currentStreamUrl!!, autoPlay = true)
                    return
                }
                player.prepare()
            }
            player.play()
        }
    }

    fun seekToLiveEdge() {
        player.seekToDefaultPosition()
        player.play()
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        player.volume = if (nextMuted) 0f else 1f
        _uiState.update { it.copy(isMuted = nextMuted) }
    }

    fun cycleAspectMode() {
        val entries = AspectMode.entries
        val next = entries[(entries.indexOf(_uiState.value.aspectMode) + 1) % entries.size]
        _uiState.update { it.copy(aspectMode = next) }
    }

    fun applyQuality(quality: VideoQuality, dataSaver: Boolean) {
        val effective = if (dataSaver && quality.maxHeight > VideoQuality.LOW_360.maxHeight) {
            VideoQuality.LOW_360
        } else {
            quality
        }
        val params = player.trackSelectionParameters.buildUpon()
            .setMaxVideoSize(Int.MAX_VALUE, effective.maxHeight)
            .setMaxVideoBitrate(effective.maxBitrateBps)
            .build()
        player.trackSelectionParameters = params
    }

    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _uiState.update { it.copy(sleepTimerMinutesRemaining = null) }
            return
        }
        _uiState.update { it.copy(sleepTimerMinutesRemaining = minutes) }
        sleepJob = scope.launch {
            var remaining = minutes
            while (remaining > 0) {
                delay(60_000L)
                remaining--
                _uiState.update { it.copy(sleepTimerMinutesRemaining = remaining.takeIf { m -> m > 0 }) }
            }
            player.pause()
        }
    }

    fun pause() {
        player.pause()
    }

    /**
     * Releases hardware MediaCodec instances cleanly when playback is not visible
     * so the system resource manager does not forcibly reclaim them.
     */
    fun releaseCodec() {
        player.playWhenReady = false
        player.stop()
        _uiState.update { it.copy(isPlaying = false, isBuffering = false, hasRenderedFirstFrame = false) }
    }

    fun resume() {
        if (player.playbackState == Player.STATE_IDLE || player.playbackState == Player.STATE_ENDED) {
            val url = currentStreamUrl
            if (player.currentMediaItem == null && !url.isNullOrBlank()) {
                loadUrl(url, autoPlay = true)
                return
            }
            player.prepare()
        }
        player.play()
    }

    fun release() {
        sleepJob?.cancel()
        player.removeListener(listener)
        player.release()
        scope.cancel()
    }
}
