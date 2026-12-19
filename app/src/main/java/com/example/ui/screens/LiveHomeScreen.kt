package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChannelCatalog
import com.example.data.LocalBulletin
import com.example.data.SyncState
import com.example.data.TvChannel
import com.example.player.LiveTvPlayerManager
import com.example.ui.TvUiState
import com.example.ui.components.BrandHeaderLogo
import com.example.ui.components.BroadcastTagPill
import com.example.ui.components.ChannelMonogram
import com.example.ui.components.LivePlayerView
import com.example.ui.components.LiveSignalBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.BroadcastTheme
import com.example.util.ShareUtils

@Composable
fun LiveHomeScreen(
    uiState: TvUiState,
    playerManager: LiveTvPlayerManager,
    onSelectChannel: (TvChannel) -> Unit,
    onStepChannel: (Int) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleFullscreen: () -> Unit,
    onEnterPip: () -> Unit,
    onSelectQuality: (com.example.data.VideoQuality) -> Unit,
    onOpenAddStream: () -> Unit,
    onSyncPlaylist: () -> Unit,
    onToggleReadBulletin: (LocalBulletin) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenYouTubeLive: () -> Unit,
    onOpenReporterDesk: () -> Unit,
    onOpenNewsHub: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val active = uiState.activeChannel
    val isFavorite = active.id in uiState.preferences.favoriteIds

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Header + Breaking News Headline Ticker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BrandHeaderLogo(
                    bstClock = uiState.bstClockLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Surface(
                    onClick = onOpenNewsHub,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0A3D2E),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_breaking_ticker")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(BroadcastTheme.extras.liveRed)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "শিরোনাম",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Text(
                            text = uiState.tickerHeadlineText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp)
                                .basicMarquee(iterations = Int.MAX_VALUE)
                        )
                    }
                }
            }
        }

        // Active Live Player Stage + Channel Metadata Deck
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                LivePlayerView(
                    channel = active,
                    playerManager = playerManager,
                    playerState = uiState.playerState,
                    selectedQuality = uiState.preferences.videoQuality,
                    isFullscreen = false,
                    quickSwitchChannels = uiState.allChannels.take(8),
                    onToggleFullscreen = onToggleFullscreen,
                    onEnterPip = onEnterPip,
                    onSelectQuality = onSelectQuality,
                    onQuickSwitchChannel = onSelectChannel
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ChannelMonogram(channel = active, size = 46.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = active.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    BroadcastTagPill(
                                        text = active.resolutionLabel,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = "${active.currentShow} • ${active.regionLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onToggleFavorite(active.id) },
                                modifier = Modifier.testTag("active_channel_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = stringResource(R.string.action_favorite),
                                    tint = if (isFavorite) BroadcastTheme.extras.liveRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    ShareUtils.shareToFacebook(
                                        context = context,
                                        text = "🔴 ঝিনাইগাতী টিভিতে লাইভ দেখছি: ${active.name}\n📺 ${active.currentShow}\n📍 ${active.regionLabel}\n\n#JhenaigatiTV #ঝিনাইগাতীটিভি #Sherpur"
                                    )
                                },
                                modifier = Modifier.testTag("active_channel_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.studio_facebook_share_btn),
                                    tint = Color(0xFF1877F2)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = active.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onStepChannel(-1) },
                                        modifier = Modifier.testTag("home_prev_channel_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = stringResource(R.string.action_prev_channel),
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "চ্যানেল ${com.example.ui.TvViewModel.toBanglaDigits(active.number)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = { onStepChannel(1) },
                                        modifier = Modifier.testTag("home_next_channel_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = stringResource(R.string.action_next_channel),
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Strip (Sync BD / Add Custom Stream)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    QuickActionPill(
                        icon = Icons.Filled.AutoAwesome,
                        label = stringResource(R.string.studio_open_pill),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = onOpenStudio,
                        testTag = "home_open_studio_button"
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Filled.LiveTv,
                        label = stringResource(R.string.home_open_youtube_pill),
                        containerColor = Color(0xFFCC0000),
                        contentColor = Color.White,
                        onClick = onOpenYouTubeLive,
                        testTag = "home_open_youtube_button"
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Filled.Mic,
                        label = stringResource(R.string.home_open_reporter_pill),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onOpenReporterDesk,
                        testTag = "home_open_reporter_button"
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Filled.Schedule,
                        label = stringResource(R.string.home_open_guide_pill),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        onClick = onOpenGuide,
                        testTag = "home_open_guide_button"
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Filled.Add,
                        label = stringResource(R.string.action_add_stream),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onOpenAddStream,
                        testTag = "home_add_stream_button"
                    )
                }
                item {
                    val isSyncing = uiState.syncState is SyncState.Syncing
                    QuickActionPill(
                        icon = Icons.Filled.Sync,
                        label = if (isSyncing) stringResource(R.string.sync_in_progress) else stringResource(R.string.action_sync_playlist),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        isLoading = isSyncing,
                        enabled = !isSyncing,
                        onClick = onSyncPlaylist,
                        testTag = "home_sync_playlist_button"
                    )
                }
                items(uiState.favoriteChannels, key = { "fav_${it.id}" }) { ch ->
                    val isActive = ch.id == active.id
                    Surface(
                        onClick = { onSelectChannel(ch) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = if (isActive) MaterialTheme.colorScheme.onPrimary else BroadcastTheme.extras.liveRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = ch.shortCode,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Local Jhenaigati & Sherpur Spotlight
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.section_featured_local),
                    subtitle = stringResource(R.string.section_featured_local_sub),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.localChannels, key = { "local_${it.id}" }) { channel ->
                        FeaturedPosterCard(
                            channel = channel,
                            isActive = channel.id == active.id,
                            onClick = { onSelectChannel(channel) }
                        )
                    }
                }
            }
        }

        // Bangladesh National Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.section_national),
                    subtitle = stringResource(R.string.section_national_sub),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.nationalChannels, key = { "nat_${it.id}" }) { channel ->
                        FeaturedPosterCard(
                            channel = channel,
                            isActive = channel.id == active.id,
                            onClick = { onSelectChannel(channel) }
                        )
                    }
                }
            }
        }

        // International Broadcasts Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.section_international),
                    subtitle = stringResource(R.string.section_international_sub),
                    trailing = {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.internationalChannels, key = { "intl_${it.id}" }) { channel ->
                        FeaturedPosterCard(
                            channel = channel,
                            isActive = channel.id == active.id,
                            onClick = { onSelectChannel(channel) }
                        )
                    }
                }
            }
        }

        // Jhenaigati Community Updates with Bangla Voice Read-Aloud
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    title = stringResource(R.string.section_local_bulletin),
                    subtitle = stringResource(R.string.section_local_bulletin_sub)
                )
                uiState.bulletins.forEach { bulletin ->
                    val isSpeaking = uiState.activeVoiceTag == "bulletin_${bulletin.id}"
                    LocalBulletinCard(
                        bulletin = bulletin,
                        isSpeaking = isSpeaking,
                        onToggleRead = { onToggleReadBulletin(bulletin) },
                        onShareFacebook = {
                            ShareUtils.shareToFacebook(
                                context = context,
                                text = "🔴 ঝিনাইগাতী টিভি | ${bulletin.tag}\n📍 ${bulletin.area}, ঝিনাইগাতী, শেরপুর\n\n${bulletin.headline}\n${bulletin.summary}\n\n#JhenaigatiTV #ঝিনাইগাতীটিভি #Sherpur"
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FeaturedPosterCard(
    channel: TvChannel,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(channel.accentHex)
    Box(
        modifier = Modifier
            .width(248.dp)
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("poster_card_${channel.id}")
    ) {
        Image(
            painter = painterResource(id = ChannelCatalog.posterRes(channel.poster)),
            contentDescription = stringResource(R.string.cd_channel_artwork, channel.name),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        0.45f to Color.Black.copy(alpha = 0.35f),
                        1f to BroadcastTheme.extras.scrimBottom.copy(alpha = 0.94f)
                    )
                )
        )

        // Top badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiveSignalBadge(
                label = if (isActive) stringResource(R.string.badge_on_air) else stringResource(R.string.badge_live),
                isPulsing = isActive,
                containerColor = if (isActive) MaterialTheme.colorScheme.primary else BroadcastTheme.extras.liveRed
            )
            BroadcastTagPill(
                text = "চ্যানেল ${com.example.ui.TvViewModel.toBanglaDigits(channel.number)}",
                containerColor = Color.Black.copy(alpha = 0.65f),
                contentColor = Color.White
            )
        }

        // Bottom info
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${channel.currentShow} • ${channel.regionLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LocalBulletinCard(
    bulletin: LocalBulletin,
    isSpeaking: Boolean,
    onToggleRead: () -> Unit,
    onShareFacebook: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSpeaking) 1.5.dp else 1.dp,
            color = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = bulletin.area,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    BroadcastTagPill(
                        text = bulletin.timeLabel,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    IconButton(
                        onClick = onToggleRead,
                        modifier = Modifier.testTag("bulletin_read_${bulletin.id}")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(
                                if (isSpeaking) R.string.action_stop_voice else R.string.action_read_aloud
                            ),
                            tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onShareFacebook,
                        modifier = Modifier.testTag("bulletin_share_${bulletin.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.studio_facebook_share_btn),
                            tint = Color(0xFF1877F2),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = bulletin.headline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = bulletin.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
