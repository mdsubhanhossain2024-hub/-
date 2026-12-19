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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import com.example.data.ReporterSubmission
import com.example.data.SherpurUpazilas
import com.example.ui.components.BroadcastTagPill
import com.example.ui.components.LiveSignalBadge
import com.example.ui.components.SectionHeaderRow
import com.example.util.ShareUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioReporterSection(
    submissions: List<ReporterSubmission>,
    activeVoiceTag: String?,
    onSubmitReport: (
        reporterName: String,
        designation: String,
        upazila: String,
        headline: String,
        reportText: String,
        liveUrl: String
    ) -> Unit,
    onLoadInStudio: (ReporterSubmission) -> Unit,
    onToggleSpeak: (ReporterSubmission) -> Unit,
    onDeleteReport: (String) -> Unit,
    onVoiceDictate: (onResult: (String) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("উপজেলা প্রতিনিধি") }
    var upazila by remember { mutableStateOf(SherpurUpazilas.fiveUpazilas.first()) }
    var headline by remember { mutableStateOf("") }
    var reportText by remember { mutableStateOf("") }
    var liveUrl by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Honest Cloud Sync Notice (Firebase declined earlier)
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
                    text = stringResource(R.string.reporter_sync_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // Reporter Live Connection Form
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = stringResource(R.string.reporter_desk_title),
                    subtitle = stringResource(R.string.reporter_desk_sub)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.reporter_name_label)) },
                    placeholder = { Text("যেমন: মোঃ রফিকুল ইসলাম") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reporter_name_input")
                )

                OutlinedTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = { Text(stringResource(R.string.reporter_role_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.reporter_upazila_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SherpurUpazilas.fiveUpazilas.forEach { item ->
                        FilterChip(
                            selected = upazila == item,
                            onClick = { upazila = item },
                            label = { Text(item) },
                            modifier = Modifier.testTag("reporter_upazila_$item")
                        )
                    }
                }

                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    label = { Text(stringResource(R.string.reporter_headline_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reporter_headline_input")
                )

                OutlinedTextField(
                    value = reportText,
                    onValueChange = { reportText = it },
                    label = { Text(stringResource(R.string.reporter_body_label)) },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                onVoiceDictate { spoken ->
                                    reportText = if (reportText.isBlank()) spoken else "$reportText $spoken"
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = stringResource(R.string.action_voice_search),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reporter_body_input")
                )

                OutlinedTextField(
                    value = liveUrl,
                    onValueChange = { liveUrl = it },
                    label = { Text(stringResource(R.string.reporter_live_url_label)) },
                    placeholder = { Text("https://youtube.com/live/... অথবা Facebook Live") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (headline.isBlank() && reportText.isBlank()) {
                                onShowMessage("অনুগ্রহ করে সংবাদের শিরোনাম বা বিবরণ লিখুন")
                                return@Button
                            }
                            onSubmitReport(
                                name.trim().ifEmpty { "মাঠ প্রতিনিধি" },
                                designation.trim().ifEmpty { "সংবাদদাতা" },
                                upazila,
                                headline.trim().ifEmpty { reportText.trim().take(65) },
                                reportText.trim().ifEmpty { headline.trim() },
                                liveUrl.trim()
                            )
                            headline = ""
                            reportText = ""
                            liveUrl = ""
                        },
                        modifier = Modifier.testTag("reporter_submit_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.reporter_submit_btn))
                    }

                    OutlinedButton(
                        onClick = {
                            val text = buildString {
                                append("📡 সাংবাদিক কানেক্ট | ঝিনাইগাতী টিভি নিউজরুম\n")
                                append("👤 ${name.ifBlank { "মাঠ প্রতিনিধি" }} (${designation.ifBlank { "সংবাদদাতা" }})\n")
                                append("📍 $upazila, শেরপুর\n\n")
                                if (headline.isNotBlank()) append("$headline\n")
                                append(reportText)
                            }
                            ShareUtils.shareReporterDispatch(context, text, liveUrl.takeIf { it.isNotBlank() })
                        }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.reporter_whatsapp_btn))
                    }
                }
            }
        }

        // Submitted Field Reports
        if (submissions.isNotEmpty()) {
            SectionHeaderRow(
                title = stringResource(R.string.reporter_live_feed_title),
                subtitle = stringResource(R.string.reporter_live_feed_sub)
            )
            submissions.forEach { rep ->
                val isSpeaking = activeVoiceTag == "report_${rep.id}"
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LiveSignalBadge(label = "রিপোর্ট", isPulsing = false)
                                BroadcastTagPill(text = rep.upazila)
                            }
                            Text(
                                text = rep.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = rep.headline,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = rep.reportText,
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${rep.reporterName} • ${rep.designation}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onLoadInStudio(rep) }) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = "মনিটরে নিন", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onToggleSpeak(rep) }) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.action_read_aloud),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        ShareUtils.shareToFacebook(
                                            context = context,
                                            text = "🔴 ঝিনাইগাতী টিভি | ${rep.upazila}\n🎙️ ${rep.reporterName}\n\n${rep.headline}\n${rep.reportText}",
                                            shareUrl = rep.liveUrl.takeIf { it.isNotBlank() }
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = stringResource(R.string.studio_facebook_share_btn),
                                        tint = Color(0xFF1877F2)
                                    )
                                }
                                IconButton(onClick = { onDeleteReport(rep.id) }) {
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
    }
}
