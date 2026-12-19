package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.NewsArticle
import com.example.data.NewsFeedState
import com.example.data.NewsSourceFilter
import com.example.data.ReporterSubmission
import com.example.data.SherpurUpazilas
import com.example.ui.TvUiState
import com.example.ui.components.BroadcastTagPill
import com.example.ui.components.LiveSignalBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.BroadcastTheme
import com.example.util.ShareUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewsHubScreen(
    uiState: TvUiState,
    onRefreshNews: () -> Unit,
    onSelectSourceFilter: (NewsSourceFilter) -> Unit,
    onSelectUpazilaFilter: (String) -> Unit,
    onToggleSpeakArticle: (NewsArticle) -> Unit,
    onLoadArticleInStudio: (NewsArticle) -> Unit,
    onToggleSpeakReport: (ReporterSubmission) -> Unit,
    onLoadReportInStudio: (ReporterSubmission) -> Unit,
    onOpenReporterDesk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (uiState.newsFeedState is NewsFeedState.Idle) {
            onRefreshNews()
        }
    }

    val filteredArticles = uiState.filteredNewsArticles
    val filteredReports = uiState.filteredReporterSubmissions
    val isLoading = uiState.newsFeedState is NewsFeedState.Loading

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.news_hub_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.news_hub_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRefreshNews,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("news_refresh_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.action_retry),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Live Headline Ticker Bar
        item {
            val tickerHeadline = filteredArticles.take(6).joinToString("   •   ") { "${it.sourceName}: ${it.title}" }
                .ifBlank { "প্রথম আলো, বিবিসি বাংলা, জাগো নিউজ ২৪, ঢাকা পোস্ট ও শেরপুরের ৫ উপজেলার তাজা খবর এখানে আপডেট হচ্ছে…" }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0A3D2E),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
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
                        text = tickerHeadline,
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

        // Source Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(NewsSourceFilter.entries, key = { it.name }) { source ->
                    FilterChip(
                        selected = uiState.selectedNewsSource == source,
                        onClick = { onSelectSourceFilter(source) },
                        label = { Text(source.label) },
                        modifier = Modifier.testTag("news_source_${source.name.lowercase()}")
                    )
                }
            }
        }

        // Sherpur 5-Upazila Filter Strip
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.sherpur_five_upazila_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenReporterDesk,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("news_open_reporter_desk")
                        ) {
                            Text(
                                text = stringResource(R.string.reporter_send_btn),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SherpurUpazilas.filterList.forEach { upazila ->
                            FilterChip(
                                selected = uiState.selectedSherpurUpazila == upazila,
                                onClick = { onSelectUpazilaFilter(upazila) },
                                label = { Text(upazila) },
                                modifier = Modifier.testTag("news_upazila_$upazila")
                            )
                        }
                    }
                }
            }
        }

        // Live Field Reporter Dispatches (if any match filter)
        if (filteredReports.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = stringResource(R.string.reporter_live_feed_title),
                    subtitle = stringResource(R.string.reporter_live_feed_sub)
                )
            }
            items(filteredReports, key = { "rep_${it.id}" }) { report ->
                val isSpeaking = uiState.activeVoiceTag == "report_${report.id}"
                ReporterDispatchCard(
                    report = report,
                    isSpeaking = isSpeaking,
                    onToggleSpeak = { onToggleSpeakReport(report) },
                    onLoadInStudio = { onLoadReportInStudio(report) },
                    onShareFacebook = {
                        ShareUtils.shareToFacebook(
                            context = context,
                            text = "🔴 ঝিনাইগাতী টিভি | সরাসরি মাঠ রিপোর্ট\n📍 ${report.upazila}, শেরপুর\n🎙️ ${report.reporterName} (${report.designation})\n\n${report.headline}\n${report.reportText}\n\n#JhenaigatiTV #Sherpur #ঝিনাইগাতীটিভি",
                            shareUrl = report.liveUrl.takeIf { it.isNotBlank() }
                        )
                    }
                )
            }
        }

        // Daily Bangladesh & Sherpur RSS Section Status
        item {
            val loadedState = uiState.newsFeedState as? NewsFeedState.Loaded
            SectionHeaderRow(
                title = stringResource(R.string.news_daily_list_title),
                subtitle = loadedState?.let { "আপডেট: ${it.lastUpdatedLabel} • ${it.articles.size}টি লাইভ খবর" }
                    ?: stringResource(R.string.news_daily_list_sub)
            )
        }

        when (val state = uiState.newsFeedState) {
            NewsFeedState.Idle, NewsFeedState.Loading -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.news_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is NewsFeedState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(onClick = onRefreshNews) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }
                }
            }

            is NewsFeedState.Loaded -> {
                if (filteredArticles.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Newspaper,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = stringResource(R.string.news_empty_filter),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(onClick = {
                                    onSelectSourceFilter(NewsSourceFilter.ALL)
                                    onSelectUpazilaFilter(SherpurUpazilas.ALL)
                                }) {
                                    Text(stringResource(R.string.news_show_all_btn))
                                }
                            }
                        }
                    }
                } else {
                    items(filteredArticles, key = { it.id }) { article ->
                        val isSpeaking = uiState.activeVoiceTag == "article_${article.id}"
                        DailyNewsArticleCard(
                            article = article,
                            isSpeaking = isSpeaking,
                            onToggleSpeak = { onToggleSpeakArticle(article) },
                            onLoadInStudio = { onLoadArticleInStudio(article) },
                            onOpenUrl = { ShareUtils.openExternalUrl(context, article.url) },
                            onShareFacebook = {
                                ShareUtils.shareToFacebook(
                                    context = context,
                                    text = "📰 ${article.sourceName} | ঝিনাইগাতী টিভি নিউজ ডেস্ক\n\n${article.title}\n${article.summary}\n\n#JhenaigatiTV #BangladeshNews #Sherpur",
                                    shareUrl = article.url
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyNewsArticleCard(
    article: NewsArticle,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onLoadInStudio: () -> Unit,
    onOpenUrl: () -> Unit,
    onShareFacebook: () -> Unit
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
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BroadcastTagPill(
                        text = article.sourceName,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    article.matchedUpazila?.let { upz ->
                        BroadcastTagPill(
                            text = upz,
                            containerColor = BroadcastTheme.extras.goldAccent.copy(alpha = 0.22f),
                            contentColor = BroadcastTheme.extras.goldAccent
                        )
                    }
                }
                Text(
                    text = article.publishedAtLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = article.summary,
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
                OutlinedButton(
                    onClick = onLoadInStudio,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("news_to_studio_${article.id}")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.news_send_studio_btn),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleSpeak) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(
                                if (isSpeaking) R.string.action_stop_voice else R.string.action_read_aloud
                            ),
                            tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onShareFacebook) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.studio_facebook_share_btn),
                            tint = Color(0xFF1877F2),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onOpenUrl) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = stringResource(R.string.news_open_article),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReporterDispatchCard(
    report: ReporterSubmission,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onLoadInStudio: () -> Unit,
    onShareFacebook: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiveSignalBadge(label = "মাঠ রিপোর্ট", isPulsing = false)
                    BroadcastTagPill(text = report.upazila)
                }
                Text(
                    text = report.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = report.headline,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = report.reportText,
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
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${report.reporterName} • ${report.designation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onLoadInStudio) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.news_send_studio_btn),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onToggleSpeak) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.action_read_aloud),
                            tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onShareFacebook) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.studio_facebook_share_btn),
                            tint = Color(0xFF1877F2),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
