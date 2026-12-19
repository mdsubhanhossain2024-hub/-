package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BroadcastStyle
import com.example.data.GeneratedNewsBulletin
import com.example.data.JhenaigatiAreas
import com.example.data.ReporterSubmission
import com.example.data.StudioMode
import com.example.ui.TvUiState
import com.example.ui.components.BroadcastTagPill
import com.example.ui.components.LiveSignalBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.BroadcastTheme
import com.example.util.ShareUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BroadcastStudioScreen(
    uiState: TvUiState,
    onSelectMode: (StudioMode) -> Unit,
    onGenerateBulletin: (topic: String, area: String, style: BroadcastStyle, reporterName: String) -> Unit,
    onSaveBulletin: (GeneratedNewsBulletin) -> Unit,
    onDeleteBulletin: (String) -> Unit,
    onUpdateDraft: (headline: String, script: String, reporterName: String) -> Unit,
    onToggleSpeakBulletin: (GeneratedNewsBulletin) -> Unit,
    onPlayYouTubeVideo: (String) -> Unit,
    onSaveYouTubeEvent: (title: String, rawUrlOrId: String, category: String) -> Unit,
    onDeleteYouTubeEvent: (String) -> Unit,
    onSubmitReporterReport: (
        reporterName: String,
        designation: String,
        upazila: String,
        headline: String,
        reportText: String,
        liveUrl: String
    ) -> Unit,
    onLoadReportInStudio: (ReporterSubmission) -> Unit,
    onToggleSpeakReport: (ReporterSubmission) -> Unit,
    onDeleteReport: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var topicInput by remember { mutableStateOf("") }
    var reporterNameInput by remember { mutableStateOf("") }
    var selectedArea by remember { mutableStateOf(JhenaigatiAreas.list.first()) }
    var selectedStyle by remember { mutableStateOf(BroadcastStyle.BREAKING) }
    var pendingVoiceCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }

    val draft = uiState.studioDraft
    val voicePrompt = stringResource(R.string.studio_voice_prompt)
    val voiceUnavailable = stringResource(R.string.voice_search_unavailable)

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                pendingVoiceCallback?.invoke(spoken)
            }
        }
        pendingVoiceCallback = null
    }

    fun startVoiceDictation(onSpoken: (String) -> Unit) {
        pendingVoiceCallback = onSpoken
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
        }
        val ok = runCatching { voiceLauncher.launch(intent) }.isSuccess
        if (!ok) {
            pendingVoiceCallback = null
            onShowMessage(voiceUnavailable)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        item {
            Column {
                Text(
                    text = stringResource(R.string.studio_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.studio_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Studio Mode Switcher (Newsroom | YouTube Live | Reporter Connect)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StudioMode.entries, key = { it.name }) { mode ->
                    val selected = uiState.studioMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                        leadingIcon = {
                            Icon(
                                imageVector = when (mode) {
                                    StudioMode.NEWSROOM -> Icons.Filled.Newspaper
                                    StudioMode.YOUTUBE -> Icons.Filled.LiveTv
                                    StudioMode.REPORTERS -> Icons.Filled.Mic
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("studio_mode_${mode.name.lowercase()}")
                    )
                }
            }
        }

        when (uiState.studioMode) {
            StudioMode.YOUTUBE -> {
                item {
                    StudioYouTubeSection(
                        savedEvents = uiState.preferences.savedYouTubeEvents,
                        activeVideoId = uiState.activeYouTubeVideoId,
                        onPlayVideoId = onPlayYouTubeVideo,
                        onSaveEvent = onSaveYouTubeEvent,
                        onDeleteEvent = onDeleteYouTubeEvent,
                        onShowMessage = onShowMessage
                    )
                }
            }

            StudioMode.REPORTERS -> {
                item {
                    StudioReporterSection(
                        submissions = uiState.preferences.reporterSubmissions,
                        activeVoiceTag = uiState.activeVoiceTag,
                        onSubmitReport = onSubmitReporterReport,
                        onLoadInStudio = {
                            onLoadReportInStudio(it)
                            onSelectMode(StudioMode.NEWSROOM)
                        },
                        onToggleSpeak = onToggleSpeakReport,
                        onDeleteReport = onDeleteReport,
                        onVoiceDictate = ::startVoiceDictation,
                        onShowMessage = onShowMessage
                    )
                }
            }

            StudioMode.NEWSROOM -> {
                // Firebase AI Required Notice Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.studio_ai_notice),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                // 16:9 International Digital Broadcast Monitor
                item {
                    DigitalBroadcastMonitor(
                        bulletin = draft,
                        selectedArea = selectedArea,
                        selectedStyle = selectedStyle,
                        reporterName = draft?.reporterName ?: reporterNameInput.ifBlank { "ঝিনাইগাতী নিউজ ডেস্ক" },
                        bstClock = uiState.bstClockLabel,
                        isSpeaking = draft != null && uiState.activeVoiceTag == "studio_${draft.id}"
                    )
                }

                // Quick Go-Live Bar (Facebook Live & YouTube Live)
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { ShareUtils.openFacebookLive(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2), contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.go_live_facebook_btn))
                        }
                        Button(
                            onClick = { ShareUtils.openYouTubeGoLive(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC0000), contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.go_live_youtube_btn))
                        }
                    }
                }

                // Newsroom Composer Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SectionHeaderRow(
                                title = stringResource(R.string.studio_composer_title),
                                subtitle = stringResource(R.string.studio_composer_sub)
                            )

                            OutlinedTextField(
                                value = topicInput,
                                onValueChange = { topicInput = it },
                                label = { Text(stringResource(R.string.studio_topic_label)) },
                                placeholder = { Text(stringResource(R.string.studio_topic_hint)) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { startVoiceDictation { topicInput = it } },
                                        modifier = Modifier.testTag("studio_voice_input_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Mic,
                                            contentDescription = stringResource(R.string.action_voice_search),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("studio_topic_input")
                            )

                            OutlinedTextField(
                                value = reporterNameInput,
                                onValueChange = { reporterNameInput = it },
                                label = { Text(stringResource(R.string.reporter_name_label)) },
                                placeholder = { Text("ঝিনাইগাতী নিউজ ডেস্ক") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = stringResource(R.string.studio_area_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(JhenaigatiAreas.list, key = { it }) { area ->
                                    FilterChip(
                                        selected = selectedArea == area,
                                        onClick = { selectedArea = area },
                                        label = { Text(area) },
                                        modifier = Modifier.testTag("studio_area_$area")
                                    )
                                }
                            }

                            Text(
                                text = stringResource(R.string.studio_style_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                BroadcastStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = selectedStyle == style,
                                        onClick = { selectedStyle = style },
                                        label = { Text(style.label) },
                                        modifier = Modifier.testTag("studio_style_${style.name.lowercase()}")
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    onGenerateBulletin(
                                        topicInput,
                                        selectedArea,
                                        selectedStyle,
                                        reporterNameInput.ifBlank { "ঝিনাইগাতী নিউজ ডেস্ক" }
                                    )
                                },
                                enabled = !uiState.isGeneratingBulletin,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("studio_generate_button")
                            ) {
                                if (uiState.isGeneratingBulletin) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.studio_generating))
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.studio_generate_btn))
                                }
                            }
                        }
                    }
                }

                // Editable Draft + Live Voice Anchor + Facebook & YouTube Share Deck
                if (draft != null) {
                    item {
                        val isSpeaking = uiState.activeVoiceTag == "studio_${draft.id}"
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                width = if (isSpeaking) 1.5.dp else 1.dp,
                                color = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.studio_draft_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (draft.isPlaceholderSample) {
                                        BroadcastTagPill(
                                            text = stringResource(R.string.studio_sample_badge),
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = draft.headline,
                                    onValueChange = { onUpdateDraft(it, draft.script, draft.reporterName) },
                                    label = { Text(stringResource(R.string.studio_headline_label)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("studio_headline_input")
                                )

                                OutlinedTextField(
                                    value = draft.reporterName,
                                    onValueChange = { onUpdateDraft(draft.headline, draft.script, it) },
                                    label = { Text(stringResource(R.string.reporter_name_label)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = draft.script,
                                    onValueChange = { onUpdateDraft(draft.headline, it, draft.reporterName) },
                                    label = { Text(stringResource(R.string.studio_script_label)) },
                                    minLines = 3,
                                    maxLines = 6,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("studio_script_input")
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = { onToggleSpeakBulletin(draft) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSpeaking) BroadcastTheme.extras.liveRed else MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("studio_speak_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            stringResource(
                                                if (isSpeaking) R.string.action_stop_voice else R.string.studio_broadcast_voice_btn
                                            )
                                        )
                                    }

                                    Button(
                                        onClick = { ShareUtils.shareToFacebook(context, formatFacebookPost(draft)) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF1877F2),
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("studio_facebook_share_button")
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.studio_facebook_share_btn))
                                    }

                                    OutlinedButton(
                                        onClick = { ShareUtils.shareToYouTubeOrCopy(context, formatFacebookPost(draft)) },
                                        modifier = Modifier.testTag("studio_youtube_share_button")
                                    ) {
                                        Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.studio_youtube_share_btn))
                                    }

                                    OutlinedButton(
                                        onClick = { onSaveBulletin(draft) },
                                        modifier = Modifier.testTag("studio_save_bulletin_button")
                                    ) {
                                        Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.studio_pin_home_btn))
                                    }
                                }
                            }
                        }
                    }
                }

                // Saved Broadcast Bulletins
                if (uiState.preferences.savedBulletins.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = stringResource(R.string.studio_saved_title),
                            subtitle = stringResource(R.string.studio_saved_sub)
                        )
                    }
                    items(uiState.preferences.savedBulletins, key = { it.id }) { item ->
                        val isSpeaking = uiState.activeVoiceTag == "studio_${item.id}"
                        SavedBulletinCard(
                            bulletin = item,
                            isSpeaking = isSpeaking,
                            onToggleSpeak = { onToggleSpeakBulletin(item) },
                            onShareFacebook = { ShareUtils.shareToFacebook(context, formatFacebookPost(item)) },
                            onDelete = { onDeleteBulletin(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitalBroadcastMonitor(
    bulletin: GeneratedNewsBulletin?,
    selectedArea: String,
    selectedStyle: BroadcastStyle,
    reporterName: String,
    bstClock: String,
    isSpeaking: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_jhenaigati),
            contentDescription = stringResource(R.string.cd_brand_emblem),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.62f
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.68f),
                        0.45f to Color.Black.copy(alpha = 0.3f),
                        1f to Color.Black.copy(alpha = 0.92f)
                    )
                )
        )

        // Top International Broadcast Bug & Clock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiveSignalBadge(
                    label = if (isSpeaking) "সম্প্রচার চলছে" else stringResource(R.string.badge_live),
                    isPulsing = true
                )
                BroadcastTagPill(
                    text = "ঝিনাইগাতী টিভি HD",
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
            if (bstClock.isNotBlank()) {
                BroadcastTagPill(
                    text = bstClock,
                    containerColor = Color.Black.copy(alpha = 0.65f),
                    contentColor = Color.White
                )
            }
        }

        // Lower-Third Headline & Reporter Byline
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, end = 12.dp, bottom = 38.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BroadcastTagPill(
                    text = bulletin?.style?.tagLabel ?: selectedStyle.tagLabel,
                    containerColor = BroadcastTheme.extras.liveRed,
                    contentColor = Color.White
                )
                BroadcastTagPill(
                    text = bulletin?.area ?: selectedArea,
                    containerColor = Color.Black.copy(alpha = 0.7f),
                    contentColor = BroadcastTheme.extras.goldAccent
                )
                BroadcastTagPill(
                    text = reporterName,
                    containerColor = Color(0xFF0E4D3A).copy(alpha = 0.85f),
                    contentColor = Color.White
                )
            }
            Text(
                text = bulletin?.headline ?: "ঝিনাইগাতী, শেরপুর থেকে সরাসরি আন্তর্জাতিক মানের ডিজিটাল সম্প্রচার",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Bottom Scrolling News Ticker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xFF0A3D2E))
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(BroadcastTheme.extras.liveRed)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "শিরোনাম",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            Text(
                text = bulletin?.tickerText
                    ?: "ঝিনাইগাতী টিভি • শেরপুর ৫ উপজেলা • বাংলাদেশ দৈনিক সংবাদ • সরাসরি ফেসবুক ও ইউটিউবে শেয়ার করুন •",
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

@Composable
private fun SavedBulletinCard(
    bulletin: GeneratedNewsBulletin,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onShareFacebook: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (isSpeaking) 1.5.dp else 1.dp,
            color = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BroadcastTagPill(
                        text = bulletin.style.tagLabel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    BroadcastTagPill(text = bulletin.area)
                }
                Text(
                    text = bulletin.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = bulletin.headline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = bulletin.script,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "প্রতিবেদন: ${bulletin.reporterName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleSpeak) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(
                                if (isSpeaking) R.string.action_stop_voice else R.string.action_read_aloud
                            ),
                            tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShareFacebook) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.studio_facebook_share_btn),
                            tint = Color(0xFF1877F2)
                        )
                    }
                    IconButton(onClick = onDelete) {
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

private fun formatFacebookPost(bulletin: GeneratedNewsBulletin): String = buildString {
    append("🔴 ঝিনাইগাতী টিভি | ${bulletin.style.label}\n")
    append("📍 ${bulletin.area}, শেরপুর\n")
    append("🎙️ ${bulletin.reporterName}\n\n")
    append("${bulletin.headline}\n\n")
    append(bulletin.script)
    append("\n\n#JhenaigatiTV #ঝিনাইগাতীটিভি #Sherpur #ঝিনাইগাতী")
}
