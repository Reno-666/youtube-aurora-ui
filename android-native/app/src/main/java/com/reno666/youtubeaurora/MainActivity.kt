package com.reno666.youtubeaurora

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reno666.youtubeaurora.data.remote.YouTubeUrlUtils
import com.reno666.youtubeaurora.model.NavTab
import com.reno666.youtubeaurora.model.VideoItem
import com.reno666.youtubeaurora.ui.components.AuroraBackgroundCanvas
import com.reno666.youtubeaurora.ui.components.AuroraLeftNavRail
import com.reno666.youtubeaurora.ui.components.AuroraTopHeader
import com.reno666.youtubeaurora.ui.components.IncognitoStatusBanner
import com.reno666.youtubeaurora.ui.screens.AccountMenuModal
import com.reno666.youtubeaurora.ui.screens.AiDiscoveryModal
import com.reno666.youtubeaurora.ui.screens.ExpandedWatchOverlay
import com.reno666.youtubeaurora.ui.screens.HomeScreen
import com.reno666.youtubeaurora.ui.screens.NotificationsModal
import com.reno666.youtubeaurora.ui.screens.SearchScreen
import com.reno666.youtubeaurora.ui.screens.SettingsAndOAuthDialog
import com.reno666.youtubeaurora.ui.screens.ShortsScreen
import com.reno666.youtubeaurora.ui.screens.SignInAccountDialog
import com.reno666.youtubeaurora.ui.screens.StickyAuroraMiniPlayer
import com.reno666.youtubeaurora.ui.screens.SubscriptionsScreen
import com.reno666.youtubeaurora.ui.screens.WatchTimeDialog
import com.reno666.youtubeaurora.ui.screens.YouAccountScreen
import com.reno666.youtubeaurora.ui.theme.AuroraColors
import com.reno666.youtubeaurora.ui.theme.YouTubeAuroraTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AuroraViewModel by viewModels {
        AuroraViewModel.Factory((application as AuroraApplication).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#130F22"))
        )
        handleIncomingIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            YouTubeAuroraTheme(themeStyle = settings.themeStyle) {
                YouTubeAuroraRoot(
                    activity = this,
                    viewModel = viewModel,
                    onEnterPip = { enterAuroraPipMode() },
                    onShareVideo = { shareVideo(it) }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "com.reno666.youtubeaurora" && data.host == "oauth2redirect") {
            viewModel.handleOAuthCallback(data)
            return
        }
        val videoId = YouTubeUrlUtils.extractVideoId(data.toString())
        if (!videoId.isNullOrBlank()) {
            viewModel.playVideoById(videoId)
        }
    }

    private fun enterAuroraPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            runCatching { enterPictureInPictureMode(params) }
        } else {
            viewModel.showToast("Thiết bị không hỗ trợ Picture-in-Picture")
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val pState = viewModel.playerState.value
        val s = viewModel.settings.value
        if (s.pipEnabled && pState.currentVideo != null && pState.isPlaying && pState.isExpanded) {
            enterAuroraPipMode()
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.playerManager.setPipMode(isInPictureInPictureMode)
    }

    override fun onPause() {
        super.onPause()
        if (!isInPictureInPictureMode) {
            val keepBg = viewModel.settings.value.backgroundPlaybackEnabled
            viewModel.playerManager.youtubeController.onPauseActivity(keepAudioIfBackground = keepBg)
        }
    }

    private fun shareVideo(video: VideoItem) {
        val link = video.directStreamUrl ?: "https://www.youtube.com/watch?v=${video.id}"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, video.title)
            putExtra(Intent.EXTRA_TEXT, "${video.title}\n$link")
        }
        startActivity(Intent.createChooser(sendIntent, "Chia sẻ video"))
    }
}

@Composable
private fun YouTubeAuroraRoot(
    activity: MainActivity,
    viewModel: AuroraViewModel,
    onEnterPip: () -> Unit,
    onShareVideo: (VideoItem) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeAccount by viewModel.activeAccount.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val likedVideos by viewModel.likedVideos.collectAsStateWithLifecycle()
    val watchLaterVideos by viewModel.watchLaterVideos.collectAsStateWithLifecycle()
    val reminderVideos by viewModel.reminderVideos.collectAsStateWithLifecycle()
    val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val watchTimeStats by viewModel.watchTimeStats.collectAsStateWithLifecycle()

    val likedIds = likedVideos.map { it.videoId }.toSet()
    val watchLaterIds = watchLaterVideos.map { it.videoId }.toSet()
    val remindedIds = reminderVideos.map { it.videoId }.toSet()
    val subChannels = subscriptions.map { it.channelName }.toSet()

    // Back gesture priority: Expanded Player -> Search -> Non-Home Tab
    BackHandler(enabled = playerState.isExpanded || uiState.isSearchOpen || uiState.activeTab != NavTab.HOME) {
        when {
            playerState.isExpanded -> viewModel.playerManager.minimizePlayer()
            uiState.isSearchOpen -> viewModel.closeSearch()
            uiState.activeTab != NavTab.HOME -> viewModel.selectTab(NavTab.HOME)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackgroundCanvas(themeStyle = settings.themeStyle)

        if (!playerState.isInPipMode) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                if (settings.incognitoMode) {
                    IncognitoStatusBanner(onTurnOff = { viewModel.toggleIncognito() })
                }

                if (uiState.isSearchOpen) {
                    Box(modifier = Modifier.weight(1f)) {
                        SearchScreen(
                            query = uiState.searchQuery,
                            filter = uiState.searchFilter,
                            suggestions = uiState.searchSuggestions,
                            history = searchHistory,
                            results = uiState.searchResults,
                            isSearching = uiState.isSearching,
                            onQueryChange = { viewModel.onSearchQueryChanged(it) },
                            onSubmit = { q, f -> viewModel.submitSearch(q, f) },
                            onDeleteHistory = { viewModel.deleteSearchHistoryItem(it) },
                            onBack = { viewModel.closeSearch() },
                            onPlayVideo = { viewModel.playVideo(it) },
                            onSaveWatchLater = { viewModel.toggleWatchLater(it) },
                            onShareVideo = onShareVideo
                        )
                    }
                } else {
                    // Top Header Bar
                    AuroraTopHeader(
                        activeAccount = activeAccount,
                        incognitoMode = settings.incognitoMode,
                        unreadNotifications = uiState.unreadNotificationsCount,
                        onLogoClick = {
                            viewModel.selectTab(NavTab.HOME)
                            viewModel.selectCategory(com.reno666.youtubeaurora.model.CategoryChip.ALL)
                        },
                        onSearchClick = { viewModel.openSearch() },
                        onAiClick = { viewModel.setAiSheetVisible(true) },
                        onNotificationsClick = { viewModel.setNotificationsSheetVisible(true) },
                        onAccountClick = { viewModel.setAccountSheetVisible(true) }
                    )

                    // Left Navigation Rail + Right Main Scrollable Content
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        AuroraLeftNavRail(
                            activeTab = uiState.activeTab,
                            onSelectTab = { viewModel.selectTab(it) }
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 4.dp)
                        ) {
                            when (uiState.activeTab) {
                                NavTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    remindedIds = remindedIds,
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onRefresh = { viewModel.refreshCategoryFeed() },
                                    onPlayVideo = { viewModel.playVideo(it) },
                                    onToggleReminder = { viewModel.togglePremiereReminder(it) },
                                    onSaveWatchLater = { viewModel.toggleWatchLater(it) },
                                    onOpenShorts = { viewModel.selectTab(NavTab.SHORTS) },
                                    onShareVideo = onShareVideo
                                )

                                NavTab.SHORTS -> ShortsScreen(
                                    shorts = uiState.shortsFeed,
                                    likedIds = likedIds,
                                    subscribedChannels = subChannels,
                                    onPlayShort = { viewModel.playVideo(it) },
                                    onToggleLike = { viewModel.toggleLike(it) },
                                    onToggleSubscribe = {
                                        viewModel.toggleSubscribe(it.channelName, it.channelId, it.channelAvatarUrl, it.verified)
                                    },
                                    onSaveWatchLater = { viewModel.toggleWatchLater(it) },
                                    onShare = onShareVideo
                                )

                                NavTab.SUBSCRIPTIONS -> SubscriptionsScreen(
                                    subscriptions = subscriptions,
                                    feedVideos = (uiState.forYouVideos + uiState.discoverVideos).distinctBy { it.id },
                                    isGoogleOAuthSignedIn = activeAccount?.isGoogleOAuth == true,
                                    onSyncOAuth = { viewModel.syncYouTubeSubscriptionsIfOAuth() },
                                    onSearchChannel = { ch ->
                                        viewModel.openSearch()
                                        viewModel.submitSearch(ch, "all")
                                    },
                                    onPlayVideo = { viewModel.playVideo(it) },
                                    onSaveWatchLater = { viewModel.toggleWatchLater(it) },
                                    onShareVideo = onShareVideo
                                )

                                NavTab.YOU -> YouAccountScreen(
                                    activeAccount = activeAccount,
                                    incognitoMode = settings.incognitoMode,
                                    watchHistory = watchHistory,
                                    likedVideos = likedVideos,
                                    watchLaterVideos = watchLaterVideos,
                                    playlists = playlists,
                                    watchTimeStats = watchTimeStats,
                                    onOpenSignIn = { viewModel.setSignInDialogVisible(true) },
                                    onOpenAccountMenu = { viewModel.setAccountSheetVisible(true) },
                                    onToggleIncognito = { viewModel.toggleIncognito() },
                                    onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                                    onOpenWatchTime = { viewModel.setWatchTimeDialogVisible(true) },
                                    onClearWatchHistory = { viewModel.clearWatchHistory() },
                                    onCreatePlaylist = { viewModel.createPlaylist(it) },
                                    onPlayVideo = { viewModel.playVideo(it) },
                                    onSignOut = { viewModel.signOut() }
                                )
                            }
                        }
                    }
                }

                // Sticky Bottom Mini-Player
                if (!playerState.isExpanded) {
                    StickyAuroraMiniPlayer(
                        playerState = playerState,
                        onTogglePlayPause = { viewModel.playerManager.togglePlayPause() },
                        onClose = { viewModel.playerManager.closePlayer() },
                        onExpand = { viewModel.playerManager.expandPlayer() }
                    )
                }
            }
        }

        // Expanded Full Watch Player Overlay (also handles PiP edge-to-edge surface)
        AnimatedVisibility(
            visible = playerState.isExpanded && playerState.currentVideo != null,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            val activeVid = playerState.currentVideo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (playerState.isInPipMode) Modifier else Modifier.statusBarsPadding().navigationBarsPadding())
            ) {
                ExpandedWatchOverlay(
                    playerState = playerState,
                    playerManager = viewModel.playerManager,
                    comments = uiState.comments,
                    relatedVideos = (uiState.discoverVideos + uiState.forYouVideos + uiState.openMedia3Streams).distinctBy { it.id },
                    isLiked = activeVid?.id in likedIds,
                    isWatchLater = activeVid?.id in watchLaterIds,
                    isSubscribed = activeVid != null && subChannels.any { it.equals(activeVid.channelName, ignoreCase = true) },
                    onMinimize = { viewModel.playerManager.minimizePlayer() },
                    onEnterPip = onEnterPip,
                    onToggleLike = { activeVid?.let { viewModel.toggleLike(it) } },
                    onToggleWatchLater = { activeVid?.let { viewModel.toggleWatchLater(it) } },
                    onToggleSubscribe = {
                        activeVid?.let {
                            viewModel.toggleSubscribe(it.channelName, it.channelId, it.channelAvatarUrl, it.verified)
                        }
                    },
                    onShare = onShareVideo,
                    onPostComment = { viewModel.postComment(it) },
                    onPlayRelated = { viewModel.playVideo(it) }
                )
            }
        }

        // Floating Glass Toast Feedback
        AnimatedVisibility(
            visible = uiState.toastMessage != null && !playerState.isInPipMode,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 40 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { 40 }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 80.dp, start = 20.dp, end = 20.dp)
        ) {
            uiState.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xEE1F153B))
                        .border(1.dp, AuroraColors.LavenderPill.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = msg,
                        color = Color(0xFFF3E8FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    // Modals & Dialogs
    if (uiState.showAccountSheet) {
        AccountMenuModal(
            activeAccount = activeAccount,
            allAccounts = accounts,
            incognitoMode = settings.incognitoMode,
            watchTimeStats = watchTimeStats,
            onDismiss = { viewModel.setAccountSheetVisible(false) },
            onOpenSignIn = { viewModel.setSignInDialogVisible(true) },
            onSwitchAccount = { viewModel.switchAccount(it) },
            onToggleIncognito = { viewModel.toggleIncognito() },
            onOpenWatchTime = { viewModel.setWatchTimeDialogVisible(true) },
            onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
            onSignOut = { viewModel.signOut() }
        )
    }

    if (uiState.showSignInDialog) {
        SignInAccountDialog(
            activity = activity,
            hasOAuthClientId = settings.hasCustomOAuthClientId,
            onDismiss = { viewModel.setSignInDialogVisible(false) },
            onGoogleOAuthClick = { viewModel.launchGoogleOAuthSignIn(it) },
            onCredentialManagerClick = { viewModel.launchCredentialManagerSignIn(it) },
            onOpenOAuthSetup = {
                viewModel.setSignInDialogVisible(false)
                viewModel.setSettingsSheetVisible(true)
            },
            onLocalSignIn = { n, e -> viewModel.signInWithLocalAccount(n, e) }
        )
    }

    if (uiState.showSettingsSheet) {
        SettingsAndOAuthDialog(
            settings = settings,
            preferences = viewModel.prefs,
            sha1Fingerprint = viewModel.authManager.getAppSigningSha1(),
            onDismiss = { viewModel.setSettingsSheetVisible(false) },
            onThemeChange = { viewModel.setThemeStyle(it) },
            onAutoplayChange = { viewModel.setAutoplay(it) },
            onPipChange = { viewModel.setPipEnabled(it) },
            onBackgroundChange = { viewModel.setBackgroundPlayback(it) },
            onPauseHistoryChange = { viewModel.setPauseWatchHistory(it) },
            onSaveCredentials = { c, k -> viewModel.saveApiCredentials(c, k) },
            onCopiedNotice = { viewModel.showToast(it) }
        )
    }

    if (uiState.showAiSheet) {
        AiDiscoveryModal(
            onDismiss = { viewModel.setAiSheetVisible(false) },
            onPickVideoId = { viewModel.playVideoById(it) },
            onQuickSearch = { q ->
                viewModel.openSearch()
                viewModel.submitSearch(q, "all")
            }
        )
    }

    if (uiState.showNotificationsSheet) {
        NotificationsModal(
            notifications = uiState.notifications,
            onDismiss = { viewModel.setNotificationsSheetVisible(false) },
            onMarkAllRead = { viewModel.markAllNotificationsRead() },
            onSelectVideo = { viewModel.playVideoById(it) }
        )
    }

    if (uiState.showWatchTimeDialog) {
        WatchTimeDialog(
            stats = watchTimeStats,
            onDismiss = { viewModel.setWatchTimeDialogVisible(false) }
        )
    }
}
