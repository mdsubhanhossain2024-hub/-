package com.example.ui.components

import android.view.Gravity
import android.view.TextureView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.R
import com.example.data.AspectMode
import com.example.data.ChannelCatalog
import com.example.data.PlayerUiState
import com.example.data.TvChannel
import com.example.data.VideoQuality
import com.example.player.LiveTvPlayerManager
import com.example.ui.theme.BroadcastTheme
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun LivePlayerView(
    channel: TvChannel,
    playerManager: LiveTvPlayerManager,
    playerState: PlayerUiState,
    selectedQuality: VideoQuality,
    isFullscreen: Boolean,
    quickSwitchChannels: List<TvChannel>,
    onToggleFullscreen: () -> Unit,
    onEnterPip: () -> Unit,
    onSelectQuality: (VideoQuality) -> Unit,
    onQuickSwitchChannel: (TvChannel) -> Unit,
    modifier: Modifier = Modifier
) {
    var controlsVisible by remember { mutableStateOf(true) }
    var showQualityMenu by remember { mutableStateOf(false) }
    var showSleepMenu by remember { mutableStateOf(false) }

    LaunchedEffect(controlsVisible, playerState.isPlaying, showQualityMenu, showSleepMenu) {
        if (controlsVisible && playerState.isPlaying && !showQualityMenu && !showSleepMenu) {
            delay(4_000L)
            controlsVisible = false
        }
    }

    val resizeMode = when (playerState.aspectMode) {
        AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        AspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        AspectMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    }

    val containerModifier = if (isFullscreen) {
        modifier
            .fillMaxSize()
            .background(Color.Black)
    } else {
        modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black)
    }

    Box(
        modifier = containerModifier
            .testTag("live_player_container")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { controlsVisible = !controlsVisible }
    ) {
        // Actual Media3 ExoPlayer TextureView (renders reliably inside Compose clips, scrolling lists, & emulators)
        AndroidView(
            factory = { ctx ->
                val aspectLayout = AspectRatioFrameLayout(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                    keepScreenOn = true
                    setAspectRatio(playerState.videoAspectRatio)
                    this.resizeMode = resizeMode
                }
                val textureView = TextureView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                    isOpaque = false
                }
                aspectLayout.addView(textureView)
                aspectLayout.tag = textureView
                playerManager.player.setVideoTextureView(textureView)
                aspectLayout
            },
            update = { aspectLayout ->
                aspectLayout.setAspectRatio(playerState.videoAspectRatio)
                aspectLayout.resizeMode = resizeMode
                val textureView = aspectLayout.tag as? TextureView
                if (textureView != null) {
                    playerManager.player.setVideoTextureView(textureView)
                }
            },
            onRelease = { aspectLayout ->
                val textureView = aspectLayout.tag as? TextureView
                if (textureView != null) {
                    playerManager.player.clearVideoTextureView(textureView)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Poster backdrop visible until the first video frame is actually rendered
        if (!playerState.hasRenderedFirstFrame) {
            Image(
                painter = painterResource(id = ChannelCatalog.posterRes(channel.poster)),
                contentDescription = stringResource(R.string.cd_channel_artwork, channel.name),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.65f
            )
        }

        // Buffering spinner
        if (playerState.isBuffering && playerState.errorMessage == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (playerState.isBehindLiveWindow) {
                            stringResource(R.string.player_reconnecting_live)
                        } else {
                            stringResource(R.string.player_connecting)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }

        // Offline / Error state with Retry & Backup Feed switcher
        if (playerState.errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.82f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SignalWifiOff,
                        contentDescription = null,
                        tint = BroadcastTheme.extras.goldAccent,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.player_offline_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.player_offline_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { playerManager.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("player_retry_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_retry))
                        }
                        if (!channel.backupStreamUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { playerManager.switchToBackup() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.testTag("player_backup_button")
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.action_switch_backup))
                            }
                        }
                    }
                }
            }
        }

        // Broadcast Overlay Controls
        AnimatedVisibility(
            visible = controlsVisible && playerState.errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.72f),
                            0.35f to Color.Transparent,
                            0.65f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.84f)
                        )
                    )
            ) {
                // Top Overlay Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BroadcastTagPill(
                        text = "চ্যানেল ${com.example.ui.TvViewModel.toBanglaDigits(channel.number)}",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val resolutionText = buildString {
                            if (playerState.currentVideoHeight > 0) append("${playerState.currentVideoHeight}p")
                            else append(channel.resolutionLabel)
                            if (playerState.usingBackup) append(" • বিকল্প ফিড")
                            playerState.sleepTimerMinutesRemaining?.let {
                                append(" • স্লিপ ${com.example.ui.TvViewModel.toBanglaDigits(it.toString())} মি.")
                            }
                        }
                        Text(
                            text = resolutionText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1
                        )
                    }

                    // Sleep Timer Menu
                    Box {
                        IconButton(
                            onClick = { showSleepMenu = true },
                            modifier = Modifier.testTag("player_sleep_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bedtime,
                                contentDescription = stringResource(R.string.action_sleep_timer),
                                tint = if (playerState.sleepTimerMinutesRemaining != null) {
                                    BroadcastTheme.extras.goldAccent
                                } else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showSleepMenu,
                            onDismissRequest = { showSleepMenu = false }
                        ) {
                            listOf(
                                null to "বন্ধ",
                                15 to "১৫ মিনিট",
                                30 to "৩০ মিনিট",
                                60 to "৬০ মিনিট"
                            ).forEach { (mins, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        playerManager.setSleepTimer(mins)
                                        showSleepMenu = false
                                    }
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onEnterPip,
                        modifier = Modifier.testTag("player_pip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureInPictureAlt,
                            contentDescription = stringResource(R.string.action_pip),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Center Play/Pause Button
                if (!playerState.isBuffering) {
                    IconButton(
                        onClick = { playerManager.togglePlayPause() },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .testTag("player_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(
                                if (playerState.isPlaying) R.string.action_pause else R.string.action_play
                            ),
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Bottom Overlay Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    // Quick channel switcher strip in fullscreen mode
                    if (isFullscreen && quickSwitchChannels.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            items(quickSwitchChannels, key = { it.id }) { ch ->
                                val active = ch.id == channel.id
                                Surface(
                                    onClick = { onQuickSwitchChannel(ch) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.6f),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f)
                                    )
                                ) {
                                    Text(
                                        text = "${com.example.ui.TvViewModel.toBanglaDigits(ch.number)} • ${ch.name}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Go Live Edge chip
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { playerManager.seekToLiveEdge() }
                                .testTag("player_live_edge_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            LiveSignalBadge(
                                label = stringResource(R.string.badge_live),
                                isPulsing = playerState.isPlaying
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Quality Picker Menu
                        Box {
                            IconButton(
                                onClick = { showQualityMenu = true },
                                modifier = Modifier.testTag("player_quality_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HighQuality,
                                    contentDescription = stringResource(R.string.action_quality),
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showQualityMenu,
                                onDismissRequest = { showQualityMenu = false }
                            ) {
                                VideoQuality.entries.forEach { quality ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = quality.label,
                                                fontWeight = if (quality == selectedQuality) FontWeight.Bold else FontWeight.Normal,
                                                color = if (quality == selectedQuality) {
                                                    MaterialTheme.colorScheme.primary
                                                } else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            onSelectQuality(quality)
                                            showQualityMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { playerManager.cycleAspectMode() },
                            modifier = Modifier.testTag("player_aspect_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AspectRatio,
                                contentDescription = stringResource(R.string.action_aspect),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { playerManager.toggleMute() },
                            modifier = Modifier.testTag("player_mute_button")
                        ) {
                            Icon(
                                imageVector = if (playerState.isMuted) {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = stringResource(
                                    if (playerState.isMuted) R.string.action_unmute else R.string.action_mute
                                ),
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        IconButton(
                            onClick = onToggleFullscreen,
                            modifier = Modifier.testTag("player_fullscreen_button")
                        ) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = stringResource(
                                    if (isFullscreen) R.string.action_exit_fullscreen else R.string.action_fullscreen
                                ),
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
