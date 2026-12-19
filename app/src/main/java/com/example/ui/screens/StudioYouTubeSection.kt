package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.YouTubeLiveEvent
import com.example.ui.components.BroadcastTagPill
import com.example.ui.components.LiveSignalBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.YouTubeEmbedPlayer
import com.example.util.ShareUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioYouTubeSection(
    savedEvents: List<YouTubeLiveEvent>,
    activeVideoId: String?,
    onPlayVideoId: (String) -> Unit,
    onSaveEvent: (title: String, rawUrlOrId: String, category: String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    val errorInvalidUrl = stringResource(R.string.youtube_invalid_url)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active YouTube Live Embedded Stage
        if (!activeVideoId.isNullOrBlank()) {
            val activeEvent = savedEvents.firstOrNull { it.videoId == activeVideoId }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.5.dp, Color(0xFFFF0000).copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiveSignalBadge(label = "ইউটিউব লাইভ", isPulsing = true, containerColor = Color(0xFFCC0000))
                        Text(
                            text = activeEvent?.title ?: "সরাসরি সম্প্রচার",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        )
                    }
                    YouTubeEmbedPlayer(videoId = activeVideoId)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                ShareUtils.shareToFacebook(
                                    context = context,
                                    text = "🔴 ঝিনাইগাতী টিভিতে ইউটিউব লাইভ দেখুন: ${activeEvent?.title ?: "বিশেষ অনুষ্ঠান"}\n#JhenaigatiTV #YouTubeLive #Sherpur",
                                    shareUrl = "https://www.youtube.com/watch?v=$activeVideoId"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2), contentColor = Color.White)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.studio_facebook_share_btn))
                        }
                        OutlinedButton(
                            onClick = { ShareUtils.openExternalUrl(context, "https://www.youtube.com/watch?v=$activeVideoId") }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.youtube_open_app_btn))
                        }
                    }
                }
            }
        }

        // Go Live Broadcast Launchers (Facebook Live + YouTube Live Studio)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.go_live_title),
                    subtitle = stringResource(R.string.go_live_sub)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { ShareUtils.openYouTubeGoLive(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC0000), contentColor = Color.White),
                        modifier = Modifier.testTag("studio_go_live_youtube_button")
                    ) {
                        Icon(Icons.Filled.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.go_live_youtube_btn))
                    }
                    Button(
                        onClick = { ShareUtils.openFacebookLive(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2), contentColor = Color.White),
                        modifier = Modifier.testTag("studio_go_live_facebook_button")
                    ) {
                        Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.go_live_facebook_btn))
                    }
                }
            }
        }

        // Add / Embed any YouTube Live URL
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.youtube_add_title),
                    subtitle = stringResource(R.string.youtube_add_sub)
                )
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text(stringResource(R.string.youtube_event_title_label)) },
                    placeholder = { Text(stringResource(R.string.youtube_event_title_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("youtube_title_input")
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text(stringResource(R.string.youtube_url_label)) },
                    placeholder = { Text("https://youtube.com/live/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("youtube_url_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val id = ShareUtils.extractYouTubeVideoId(urlInput)
                            if (id == null) {
                                onShowMessage(errorInvalidUrl)
                            } else {
                                onPlayVideoId(id)
                            }
                        },
                        modifier = Modifier.testTag("youtube_play_now_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.youtube_play_btn))
                    }
                    OutlinedButton(
                        onClick = {
                            val id = ShareUtils.extractYouTubeVideoId(urlInput)
                            if (id == null) {
                                onShowMessage(errorInvalidUrl)
                            } else {
                                onSaveEvent(
                                    titleInput.trim().ifEmpty { "ইউটিউব লাইভ অনুষ্ঠান" },
                                    urlInput.trim(),
                                    "ইউটিউব লাইভ"
                                )
                                titleInput = ""
                                urlInput = ""
                            }
                        },
                        modifier = Modifier.testTag("youtube_save_event_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.youtube_save_btn))
                    }
                }

                // Helpful quick search on YouTube for Jhenaigati / Bangla live TV
                OutlinedButton(
                    onClick = {
                        ShareUtils.openExternalUrl(
                            context,
                            "https://www.youtube.com/results?search_query=%E0%A6%9D%E0%A6%BF%E0%A6%A8%E0%A6%BE%E0%A6%87%E0%A6%97%E0%A6%BE%E0%A6%A4%E0%A7%80+%E0%A6%B2%E0%A6%BE%E0%A6%87%E0%A6%AD+%E0%A6%B6%E0%A7%87%E0%A6%B0%E0%A6%AA%E0%A7%81%E0%A6%B0"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.youtube_search_jhenaigati_btn))
                }
            }
        }

        // Saved YouTube Events List
        if (savedEvents.isNotEmpty()) {
            SectionHeaderRow(
                title = stringResource(R.string.youtube_saved_title),
                subtitle = stringResource(R.string.youtube_saved_sub)
            )
            savedEvents.forEach { ev ->
                val isPlaying = ev.videoId == activeVideoId
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        width = if (isPlaying) 1.5.dp else 1.dp,
                        color = if (isPlaying) Color(0xFFCC0000) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BroadcastTagPill(
                                text = ev.categoryLabel,
                                containerColor = Color(0xFFCC0000).copy(alpha = 0.16f),
                                contentColor = Color(0xFFFF6B6B)
                            )
                            Text(
                                text = ev.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ev.addedAtLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onPlayVideoId(ev.videoId) }) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = stringResource(R.string.action_play),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = {
                                ShareUtils.shareToFacebook(
                                    context = context,
                                    text = "🔴 ঝিনাইগাতী টিভিতে ইউটিউব লাইভ: ${ev.title}\n#JhenaigatiTV #YouTubeLive",
                                    shareUrl = ev.watchUrl
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = stringResource(R.string.studio_facebook_share_btn),
                                tint = Color(0xFF1877F2)
                            )
                        }
                        IconButton(onClick = { onDeleteEvent(ev.id) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
