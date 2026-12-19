package com.example.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppDestination
import com.example.data.StudioMode
import com.example.ui.components.AddStreamDialog
import com.example.ui.components.LivePlayerView
import com.example.ui.screens.BroadcastStudioScreen
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LiveHomeScreen
import com.example.ui.screens.NewsHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.JhenaigatiTvTheme

private data class NavItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem(AppDestination.LIVE, R.string.nav_live, Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    NavItem(AppDestination.CHANNELS, R.string.nav_channels, Icons.Filled.ViewModule, Icons.Outlined.ViewModule),
    NavItem(AppDestination.NEWS, R.string.nav_news, Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
    NavItem(AppDestination.STUDIO, R.string.nav_studio, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavItem(AppDestination.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun JhenaigatiTvApp(
    viewModel: TvViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val view = LocalView.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Handle fullscreen orientation + immersive system bars
    LaunchedEffect(uiState.isFullscreen) {
        val activity = context as? Activity ?: return@LaunchedEffect
        val window = activity.window
        val controller = WindowCompat.getInsetsController(window, view)
        if (uiState.isFullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val activity = context as? Activity
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Back button behavior for fullscreen and secondary screens
    BackHandler(enabled = uiState.isFullscreen || uiState.destination != AppDestination.LIVE) {
        if (uiState.isFullscreen) {
            viewModel.setFullscreen(false)
        } else {
            viewModel.navigateTo(AppDestination.LIVE)
        }
    }

    JhenaigatiTvTheme(darkTheme = uiState.preferences.darkThemeEnabled) {
        // Pure video view during Picture-in-Picture or Fullscreen playback
        if (isInPipMode || uiState.isFullscreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                LivePlayerView(
                    channel = uiState.activeChannel,
                    playerManager = viewModel.playerManager,
                    playerState = uiState.playerState,
                    selectedQuality = uiState.preferences.videoQuality,
                    isFullscreen = true,
                    quickSwitchChannels = uiState.allChannels.take(10),
                    onToggleFullscreen = { viewModel.setFullscreen(false) },
                    onEnterPip = onEnterPip,
                    onSelectQuality = viewModel::setVideoQuality,
                    onQuickSwitchChannel = { viewModel.selectChannel(it, navigateToLive = false) }
                )
            }
            return@JhenaigatiTvTheme
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    )
                )
        ) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 2.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.destination == item.destination
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${item.destination.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.destination == item.destination
                                val label = stringResource(item.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("rail_${item.destination.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Crossfade(
                            targetState = uiState.destination,
                            label = "screen_crossfade",
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 920.dp)
                        ) { destination ->
                            when (destination) {
                                AppDestination.LIVE -> LiveHomeScreen(
                                    uiState = uiState,
                                    playerManager = viewModel.playerManager,
                                    onSelectChannel = { viewModel.selectChannel(it, navigateToLive = true) },
                                    onStepChannel = viewModel::stepChannel,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onToggleFullscreen = { viewModel.setFullscreen(true) },
                                    onEnterPip = onEnterPip,
                                    onSelectQuality = viewModel::setVideoQuality,
                                    onOpenAddStream = viewModel::openAddStreamDialog,
                                    onSyncPlaylist = viewModel::syncBangladeshPlaylist,
                                    onToggleReadBulletin = viewModel::toggleReadBulletin,
                                    onOpenStudio = { viewModel.openStudioMode(StudioMode.NEWSROOM) },
                                    onOpenYouTubeLive = { viewModel.openStudioMode(StudioMode.YOUTUBE) },
                                    onOpenReporterDesk = { viewModel.openStudioMode(StudioMode.REPORTERS) },
                                    onOpenNewsHub = { viewModel.navigateTo(AppDestination.NEWS) },
                                    onOpenGuide = { viewModel.navigateTo(AppDestination.GUIDE) }
                                )

                                AppDestination.CHANNELS -> ChannelsScreen(
                                    uiState = uiState,
                                    onSelectChannel = { viewModel.selectChannel(it, navigateToLive = true) },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onFilterChange = viewModel::setFilter,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onVoiceSearchResult = viewModel::onVoiceSearchResult,
                                    onVoiceSearchError = viewModel::showMessage,
                                    onToggleGrid = viewModel::toggleGridLayout,
                                    onOpenAddStream = viewModel::openAddStreamDialog,
                                    onSyncPlaylist = viewModel::syncBangladeshPlaylist
                                )

                                AppDestination.NEWS -> NewsHubScreen(
                                    uiState = uiState,
                                    onRefreshNews = viewModel::refreshDailyNews,
                                    onSelectSourceFilter = viewModel::setNewsSourceFilter,
                                    onSelectUpazilaFilter = viewModel::setSherpurUpazilaFilter,
                                    onToggleSpeakArticle = viewModel::toggleSpeakArticle,
                                    onLoadArticleInStudio = viewModel::loadArticleInStudio,
                                    onToggleSpeakReport = viewModel::toggleSpeakReport,
                                    onLoadReportInStudio = viewModel::loadReportInStudio,
                                    onOpenReporterDesk = { viewModel.openStudioMode(StudioMode.REPORTERS) }
                                )

                                AppDestination.STUDIO -> BroadcastStudioScreen(
                                    uiState = uiState,
                                    onSelectMode = viewModel::setStudioMode,
                                    onGenerateBulletin = viewModel::generateNewsBulletin,
                                    onSaveBulletin = viewModel::saveStudioBulletin,
                                    onDeleteBulletin = viewModel::deleteSavedBulletin,
                                    onUpdateDraft = viewModel::updateStudioDraft,
                                    onToggleSpeakBulletin = viewModel::toggleSpeakStudioBulletin,
                                    onPlayYouTubeVideo = viewModel::playYouTubeVideo,
                                    onSaveYouTubeEvent = viewModel::saveYouTubeEvent,
                                    onDeleteYouTubeEvent = viewModel::deleteYouTubeEvent,
                                    onSubmitReporterReport = viewModel::submitReporterReport,
                                    onLoadReportInStudio = viewModel::loadReportInStudio,
                                    onToggleSpeakReport = viewModel::toggleSpeakReport,
                                    onDeleteReport = viewModel::deleteReporterReport,
                                    onShowMessage = viewModel::showMessage
                                )

                                AppDestination.GUIDE -> GuideScreen(
                                    uiState = uiState,
                                    onGuideFilterChange = viewModel::setGuideFilter,
                                    onWatchChannelById = viewModel::selectChannelById,
                                    onToggleReminder = viewModel::toggleReminder
                                )

                                AppDestination.SETTINGS -> SettingsScreen(
                                    uiState = uiState,
                                    onSelectQuality = viewModel::setVideoQuality,
                                    onToggleBanglaVoice = viewModel::setBanglaVoice,
                                    onTestBanglaVoice = viewModel::testBanglaVoice,
                                    onToggleAutoPlay = viewModel::setAutoPlay,
                                    onToggleDataSaver = viewModel::setDataSaver,
                                    onToggleDarkTheme = viewModel::setDarkTheme,
                                    onSyncPlaylist = viewModel::syncBangladeshPlaylist,
                                    onOpenAddStream = viewModel::openAddStreamDialog,
                                    onDeleteCustomChannel = viewModel::removeCustomChannel
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showAddStreamDialog) {
            AddStreamDialog(
                onDismiss = viewModel::closeAddStreamDialog,
                onSave = viewModel::addCustomChannel
            )
        }
    }
}
