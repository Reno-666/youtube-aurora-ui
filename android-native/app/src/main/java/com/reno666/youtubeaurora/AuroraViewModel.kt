package com.reno666.youtubeaurora

import android.app.Activity
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.reno666.youtubeaurora.data.local.AccountEntity
import com.reno666.youtubeaurora.data.local.PlaylistEntity
import com.reno666.youtubeaurora.data.local.PlaylistItemEntity
import com.reno666.youtubeaurora.data.local.SavedVideoEntity
import com.reno666.youtubeaurora.data.local.SearchHistoryEntity
import com.reno666.youtubeaurora.data.local.SubscriptionEntity
import com.reno666.youtubeaurora.data.local.UserSettings
import com.reno666.youtubeaurora.data.local.WatchHistoryEntity
import com.reno666.youtubeaurora.model.AccountProfile
import com.reno666.youtubeaurora.model.AuroraThemeStyle
import com.reno666.youtubeaurora.model.CategoryChip
import com.reno666.youtubeaurora.model.CommentItem
import com.reno666.youtubeaurora.model.NavTab
import com.reno666.youtubeaurora.model.NotificationEntry
import com.reno666.youtubeaurora.model.PlaylistSummary
import com.reno666.youtubeaurora.model.VideoItem
import com.reno666.youtubeaurora.model.WatchTimeStats
import com.reno666.youtubeaurora.player.PlayerUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val activeTab: NavTab = NavTab.HOME,
    val activeCategory: CategoryChip = CategoryChip.ALL,
    val heroVideo: VideoItem,
    val forYouVideos: List<VideoItem> = emptyList(),
    val trendingVideos: List<VideoItem> = emptyList(),
    val discoverVideos: List<VideoItem> = emptyList(),
    val openMedia3Streams: List<VideoItem> = emptyList(),
    val shortsFeed: List<VideoItem> = emptyList(),
    val isLoadingFeed: Boolean = false,
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val searchFilter: String = "all",
    val searchSuggestions: List<String> = emptyList(),
    val searchResults: List<VideoItem> = emptyList(),
    val isSearching: Boolean = false,
    val comments: List<CommentItem> = emptyList(),
    val notifications: List<NotificationEntry> = emptyList(),
    val showAccountSheet: Boolean = false,
    val showSignInDialog: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showAiSheet: Boolean = false,
    val showNotificationsSheet: Boolean = false,
    val showWatchTimeDialog: Boolean = false,
    val toastMessage: String? = null
) {
    val unreadNotificationsCount: Int
        get() = notifications.count { it.unread }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuroraViewModel(
    private val container: AuroraContainer
) : ViewModel() {

    private val repo = container.repository
    private val db = container.database
    private val accountDao = db.accountDao()
    private val libraryDao = db.libraryDao()
    val prefs = container.preferences
    val authManager = container.authManager
    val playerManager = container.playerManager

    val playerState: StateFlow<PlayerUiState> = playerManager.state

    val settings: StateFlow<UserSettings> = prefs.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserSettings()
    )

    val accounts: StateFlow<List<AccountProfile>> = accountDao.observeAccounts()
        .map { list -> list.map { it.toProfile() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeAccount: StateFlow<AccountProfile?> = accountDao.observeActiveAccount()
        .map { it?.toProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val effectiveAccountKeyFlow = combine(activeAccount, settings) { acc, s ->
        if (s.incognitoMode) "__incognito__" else (acc?.id ?: "guest_local")
    }

    val watchHistory: StateFlow<List<WatchHistoryEntity>> = effectiveAccountKeyFlow
        .flatMapLatest { key -> libraryDao.observeHistory(key) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val likedVideos: StateFlow<List<SavedVideoEntity>> = effectiveAccountKeyFlow
        .flatMapLatest { key -> libraryDao.observeSavedByBucket(key, "LIKED") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val watchLaterVideos: StateFlow<List<SavedVideoEntity>> = effectiveAccountKeyFlow
        .flatMapLatest { key -> libraryDao.observeSavedByBucket(key, "WATCH_LATER") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reminderVideos: StateFlow<List<SavedVideoEntity>> = effectiveAccountKeyFlow
        .flatMapLatest { key -> libraryDao.observeSavedByBucket(key, "REMINDER") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val subscriptions: StateFlow<List<SubscriptionEntity>> = effectiveAccountKeyFlow
        .flatMapLatest { key -> libraryDao.observeSubscriptions(key) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = effectiveAccountKeyFlow
        .flatMapLatest { key -> libraryDao.observeSearchHistory(key) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val playlists: StateFlow<List<PlaylistSummary>> = effectiveAccountKeyFlow
        .flatMapLatest { key ->
            libraryDao.observePlaylists(key).map { entities ->
                entities.map { entity ->
                    PlaylistSummary(
                        id = entity.id,
                        title = entity.title,
                        itemCount = libraryDao.countPlaylistItems(entity.id)
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val watchTimeStats: StateFlow<WatchTimeStats> = watchHistory.map { items ->
        val now = System.currentTimeMillis()
        val dayAgo = now - 24 * 60 * 60 * 1000L
        val weekAgo = now - 7 * 24 * 60 * 60 * 1000L
        val todaySec = items.filter { it.watchedAt >= dayAgo }.sumOf { it.watchedDeltaSeconds.coerceAtLeast(30L) }
        val weekSec = items.filter { it.watchedAt >= weekAgo }.sumOf { it.watchedDeltaSeconds.coerceAtLeast(30L) }
        WatchTimeStats(
            todayMinutes = (todaySec / 60L).toInt(),
            weekMinutes = (weekSec / 60L).toInt(),
            totalVideosWatched = items.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WatchTimeStats(0, 0, 0))

    private val _uiState = MutableStateFlow(
        MainUiState(
            heroVideo = repo.getAuroraStarterHero(),
            forYouVideos = repo.getAuroraStarterForYou(),
            trendingVideos = repo.getAuroraStarterTrending(),
            openMedia3Streams = repo.getMedia3OpenStreams(),
            shortsFeed = repo.getAuroraStarterTrending(),
            notifications = repo.getStarterNotifications()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var suggestionJob: Job? = null
    private var toastJob: Job? = null

    init {
        playerManager.seedMiniPlayerIfEmpty(repo.getStarterMiniPlayerVideo())
        seedDefaultSubscriptionsIfEmpty()
        refreshCategoryFeed(CategoryChip.ALL)
        loadShortsFeed()
        startWatchHistoryRecorder()
    }

    private fun seedDefaultSubscriptionsIfEmpty() {
        viewModelScope.launch {
            val accKey = activeAccount.value?.id ?: "guest_local"
            val starterChannels = listOf(
                SubscriptionEntity(accKey, "Rikka Music", "UC_rikka_music", verified = true),
                SubscriptionEntity(accKey, "Oopz Zeros", "UC_oopz_zeros", verified = true),
                SubscriptionEntity(accKey, "Lofi Girl", "UCSJ4gkVC6NrvII8umztf0Ow", verified = true),
                SubscriptionEntity(accKey, "Genshin Impact", "UCiS882YPwZt1NfaM0gR0D9Q", verified = true)
            )
            starterChannels.forEach { libraryDao.upsertSubscription(it) }
        }
    }

    private fun startWatchHistoryRecorder() {
        viewModelScope.launch {
            while (true) {
                delay(5_000L)
                val pState = playerState.value
                val video = pState.currentVideo
                val s = settings.value
                if (video != null && pState.isPlaying && !s.incognitoMode && !s.pauseWatchHistory) {
                    val accKey = activeAccount.value?.id ?: "guest_local"
                    val existing = libraryDao.getHistoryItem(accKey, video.id)
                    libraryDao.upsertHistory(
                        WatchHistoryEntity(
                            accountId = accKey,
                            videoId = video.id,
                            title = video.title,
                            channelName = video.channelName,
                            thumbnailUrl = video.resolvedThumbnailUrl,
                            durationText = video.durationText,
                            durationSeconds = pState.durationSeconds.coerceAtLeast(video.durationSeconds),
                            resumePositionSeconds = pState.positionSeconds,
                            watchedDeltaSeconds = (existing?.watchedDeltaSeconds ?: 0L) + 5L,
                            directStreamUrl = video.directStreamUrl,
                            isShort = video.isShort,
                            isLive = video.isLive,
                            watchedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    fun selectTab(tab: NavTab) {
        _uiState.update { it.copy(activeTab = tab, isSearchOpen = false) }
        if (tab == NavTab.SHORTS && _uiState.value.shortsFeed.size <= 3) {
            loadShortsFeed()
        }
    }

    fun selectCategory(chip: CategoryChip) {
        _uiState.update { it.copy(activeCategory = chip) }
        refreshCategoryFeed(chip)
    }

    fun refreshCategoryFeed(chip: CategoryChip = _uiState.value.activeCategory) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFeed = true) }
            val live = repo.fetchCategoryVideos(chip)
            _uiState.update { state ->
                if (chip == CategoryChip.ALL) {
                    state.copy(
                        forYouVideos = repo.getAuroraStarterForYou(),
                        trendingVideos = repo.getAuroraStarterTrending(),
                        discoverVideos = live,
                        isLoadingFeed = false
                    )
                } else {
                    val topPair = live.take(2).ifEmpty { repo.getAuroraStarterForYou() }
                    val rest = if (live.size > 2) live.drop(2) else emptyList()
                    state.copy(
                        forYouVideos = topPair,
                        discoverVideos = rest,
                        isLoadingFeed = false
                    )
                }
            }
        }
    }

    fun loadShortsFeed() {
        viewModelScope.launch {
            val shorts = repo.fetchLiveShorts()
            _uiState.update { it.copy(shortsFeed = shorts) }
        }
    }

    fun playVideo(video: VideoItem, expand: Boolean = true) {
        viewModelScope.launch {
            val accKey = currentAccountKey()
            val prev = if (!settings.value.incognitoMode) libraryDao.getHistoryItem(accKey, video.id) else null
            val resumeSec = if (prev != null && prev.durationSeconds > 30 && prev.resumePositionSeconds < prev.durationSeconds - 10) {
                prev.resumePositionSeconds
            } else {
                0L
            }
            playerManager.playVideo(video, startSeconds = resumeSec, expand = expand)
            if (!settings.value.incognitoMode && !settings.value.pauseWatchHistory) {
                libraryDao.upsertHistory(
                    WatchHistoryEntity(
                        accountId = accKey,
                        videoId = video.id,
                        title = video.title,
                        channelName = video.channelName,
                        thumbnailUrl = video.resolvedThumbnailUrl,
                        durationText = video.durationText,
                        durationSeconds = video.durationSeconds,
                        resumePositionSeconds = resumeSec,
                        watchedDeltaSeconds = (prev?.watchedDeltaSeconds ?: 0L) + 10L,
                        directStreamUrl = video.directStreamUrl,
                        isShort = video.isShort,
                        isLive = video.isLive,
                        watchedAt = System.currentTimeMillis()
                    )
                )
            }
            loadCommentsFor(video.id)
        }
    }

    fun playVideoById(videoId: String) {
        val known = (listOf(_uiState.value.heroVideo) +
            _uiState.value.forYouVideos +
            _uiState.value.trendingVideos +
            _uiState.value.discoverVideos +
            _uiState.value.openMedia3Streams +
            _uiState.value.shortsFeed).firstOrNull { it.id == videoId }
        if (known != null) {
            playVideo(known, expand = true)
        } else {
            viewModelScope.launch {
                val fetched = repo.fetchSingleVideoMeta(videoId)
                playVideo(fetched, expand = true)
            }
        }
    }

    private fun loadCommentsFor(videoId: String) {
        viewModelScope.launch {
            val items = repo.fetchComments(videoId)
            _uiState.update { it.copy(comments = items) }
        }
    }

    fun postComment(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        val author = when {
            settings.value.incognitoMode -> "Ẩn danh"
            activeAccount.value != null -> activeAccount.value!!.handle
            else -> "@khach.aurora"
        }
        val newComment = CommentItem(
            id = "local_${System.currentTimeMillis()}",
            author = author,
            text = clean,
            timeText = "Vừa xong",
            likeCount = 1
        )
        _uiState.update { it.copy(comments = listOf(newComment) + it.comments) }
        showToast("Đã gửi bình luận dưới tên $author")
    }

    // Search
    fun openSearch() {
        _uiState.update { it.copy(isSearchOpen = true) }
    }

    fun closeSearch() {
        _uiState.update { it.copy(isSearchOpen = false, searchSuggestions = emptyList()) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        suggestionJob?.cancel()
        if (query.trim().length >= 2) {
            suggestionJob = viewModelScope.launch {
                delay(240L)
                val sug = repo.fetchSuggestions(query)
                _uiState.update { it.copy(searchSuggestions = sug) }
            }
        } else {
            _uiState.update { it.copy(searchSuggestions = emptyList()) }
        }
    }

    fun submitSearch(query: String = _uiState.value.searchQuery, filter: String = _uiState.value.searchFilter) {
        val clean = query.trim()
        if (clean.isBlank()) return
        _uiState.update {
            it.copy(
                searchQuery = clean,
                searchFilter = filter,
                isSearching = true,
                searchSuggestions = emptyList()
            )
        }
        viewModelScope.launch {
            if (!settings.value.incognitoMode && !settings.value.pauseSearchHistory) {
                libraryDao.upsertSearch(SearchHistoryEntity(currentAccountKey(), clean))
            }
            val results = repo.searchVideos(clean, filter)
            _uiState.update { it.copy(searchResults = results, isSearching = false) }
            if (results.isEmpty()) {
                showToast("Không tìm thấy video phù hợp — thử từ khóa khác hoặc kiểm tra mạng")
            }
        }
    }

    fun deleteSearchHistoryItem(query: String) {
        viewModelScope.launch {
            libraryDao.deleteSearchQuery(currentAccountKey(), query)
        }
    }

    // Library toggles (Likes, Watch Later, Reminders, Subscriptions, Playlists)
    fun toggleLike(video: VideoItem) {
        viewModelScope.launch {
            val accKey = currentAccountKey()
            val exists = likedVideos.value.any { it.videoId == video.id }
            if (exists) {
                libraryDao.deleteSaved(accKey, video.id, "LIKED")
                showToast("Đã bỏ thích video")
            } else {
                libraryDao.upsertSaved(video.toSavedEntity(accKey, "LIKED"))
                showToast("Đã thêm vào Video đã thích")
            }
        }
    }

    fun toggleWatchLater(video: VideoItem) {
        viewModelScope.launch {
            val accKey = currentAccountKey()
            val exists = watchLaterVideos.value.any { it.videoId == video.id }
            if (exists) {
                libraryDao.deleteSaved(accKey, video.id, "WATCH_LATER")
                showToast("Đã xóa khỏi Xem sau")
            } else {
                libraryDao.upsertSaved(video.toSavedEntity(accKey, "WATCH_LATER"))
                showToast("Đã lưu vào danh sách Xem sau")
            }
        }
    }

    fun togglePremiereReminder(video: VideoItem) {
        viewModelScope.launch {
            val accKey = currentAccountKey()
            val exists = reminderVideos.value.any { it.videoId == video.id }
            if (exists) {
                libraryDao.deleteSaved(accKey, video.id, "REMINDER")
                showToast("Đã hủy lời nhắc công chiếu")
            } else {
                libraryDao.upsertSaved(video.toSavedEntity(accKey, "REMINDER"))
                showToast("Đã đặt lời nhắc cho ${video.title}")
            }
        }
    }

    fun toggleSubscribe(channelName: String, channelId: String = "", avatarUrl: String = "", verified: Boolean = false) {
        viewModelScope.launch {
            val accKey = currentAccountKey()
            val exists = subscriptions.value.any { it.channelName.equals(channelName, ignoreCase = true) }
            if (exists) {
                libraryDao.deleteSubscription(accKey, channelName)
                showToast("Đã hủy đăng ký kênh $channelName")
            } else {
                libraryDao.upsertSubscription(
                    SubscriptionEntity(
                        accountId = accKey,
                        channelName = channelName,
                        channelId = channelId,
                        avatarUrl = avatarUrl,
                        verified = verified
                    )
                )
                showToast("Đã đăng ký kênh $channelName")
            }
        }
    }

    fun createPlaylist(title: String, initialVideo: VideoItem? = null) {
        val clean = title.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val id = libraryDao.insertPlaylist(PlaylistEntity(accountId = currentAccountKey(), title = clean))
            if (initialVideo != null) {
                libraryDao.upsertPlaylistItem(
                    PlaylistItemEntity(
                        playlistId = id,
                        videoId = initialVideo.id,
                        title = initialVideo.title,
                        channelName = initialVideo.channelName,
                        thumbnailUrl = initialVideo.resolvedThumbnailUrl,
                        durationText = initialVideo.durationText
                    )
                )
            }
            showToast("Đã tạo danh sách phát \"$clean\"")
        }
    }

    // Account, Sign-In & Incognito actions
    fun launchGoogleOAuthSignIn(activity: Activity) {
        viewModelScope.launch {
            val result = authManager.launchGoogleOAuthCustomTab(activity)
            result.onSuccess { msg -> showToast(msg) }
                .onFailure { err ->
                    showToast(err.message ?: "Vui lòng cấu hình OAuth Client ID trong Cài đặt")
                    _uiState.update { it.copy(showSettingsSheet = true, showSignInDialog = false) }
                }
        }
    }

    fun launchCredentialManagerSignIn(activity: Activity) {
        viewModelScope.launch {
            val result = authManager.signInWithCredentialManager(activity)
            result.onSuccess { acc ->
                showToast("Đã đăng nhập Google: ${acc.displayName}")
                _uiState.update { it.copy(showSignInDialog = false, showAccountSheet = false) }
                syncYouTubeSubscriptionsIfOAuth()
            }.onFailure { err ->
                showToast(err.message ?: "Chưa có Google Client ID — hãy dùng Hồ sơ nhanh hoặc cấu hình OAuth")
            }
        }
    }

    fun handleOAuthCallback(uri: Uri) {
        viewModelScope.launch {
            val result = authManager.handleOAuthRedirect(uri)
            result.onSuccess { acc ->
                showToast("Đăng nhập Google YouTube thành công: ${acc.displayName}")
                _uiState.update { it.copy(showSignInDialog = false, showAccountSheet = false) }
                syncYouTubeSubscriptionsIfOAuth()
            }.onFailure { err ->
                showToast(err.message ?: "Đăng nhập Google thất bại")
            }
        }
    }

    fun signInWithLocalAccount(displayName: String, email: String) {
        viewModelScope.launch {
            val acc = authManager.signInLocalProfile(displayName, email)
            _uiState.update { it.copy(showSignInDialog = false, showAccountSheet = false) }
            showToast("Đã đăng nhập tài khoản ${acc.displayName} (${acc.handle})")
        }
    }

    fun switchAccount(accountId: String) {
        viewModelScope.launch {
            authManager.switchAccount(accountId)
            _uiState.update { it.copy(showAccountSheet = false) }
            showToast("Đã chuyển tài khoản")
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authManager.signOutActive()
            _uiState.update { it.copy(showAccountSheet = false) }
            showToast("Đã đăng xuất — đang dùng chế độ Khách")
        }
    }

    fun toggleIncognito() {
        viewModelScope.launch {
            val next = !settings.value.incognitoMode
            prefs.setIncognito(next)
            _uiState.update { it.copy(showAccountSheet = false) }
            showToast(
                if (next) "Đã bật Chế độ ẩn danh — lịch sử xem & tìm kiếm sẽ không được lưu"
                else "Đã tắt Chế độ ẩn danh"
            )
        }
    }

    fun syncYouTubeSubscriptionsIfOAuth() {
        viewModelScope.launch {
            val subs = repo.fetchMyYouTubeSubscriptionsOAuth()
            if (subs.isNotEmpty()) {
                val accKey = currentAccountKey()
                subs.forEach { (name, avatar) ->
                    libraryDao.upsertSubscription(
                        SubscriptionEntity(
                            accountId = accKey,
                            channelName = name,
                            avatarUrl = avatar,
                            verified = true
                        )
                    )
                }
                showToast("Đã đồng bộ ${subs.size} kênh đăng ký từ tài khoản YouTube Google")
            }
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            libraryDao.clearHistory(currentAccountKey())
            showToast("Đã xóa toàn bộ lịch sử xem")
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            libraryDao.clearSearchHistory(currentAccountKey())
            showToast("Đã xóa lịch sử tìm kiếm")
        }
    }

    // Settings updates
    fun setThemeStyle(style: AuroraThemeStyle) = viewModelScope.launch { prefs.setThemeStyle(style) }
    fun setAutoplay(enabled: Boolean) = viewModelScope.launch { prefs.setAutoplay(enabled) }
    fun setPipEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setPipEnabled(enabled) }
    fun setBackgroundPlayback(enabled: Boolean) = viewModelScope.launch { prefs.setBackgroundPlayback(enabled) }
    fun setPauseWatchHistory(paused: Boolean) = viewModelScope.launch { prefs.setPauseWatchHistory(paused) }
    fun setPauseSearchHistory(paused: Boolean) = viewModelScope.launch { prefs.setPauseSearchHistory(paused) }

    fun saveApiCredentials(oauthClientId: String, youtubeApiKey: String) {
        viewModelScope.launch {
            prefs.saveEncryptedCredentials(oauthClientId, youtubeApiKey)
            showToast("Đã mã hóa & lưu cấu hình bằng Android Keystore (AES-256-GCM)")
            refreshCategoryFeed()
        }
    }

    // Modals / Sheets visibility
    fun setAccountSheetVisible(show: Boolean) = _uiState.update { it.copy(showAccountSheet = show) }
    fun setSignInDialogVisible(show: Boolean) = _uiState.update { it.copy(showSignInDialog = show) }
    fun setSettingsSheetVisible(show: Boolean) = _uiState.update { it.copy(showSettingsSheet = show) }
    fun setAiSheetVisible(show: Boolean) = _uiState.update { it.copy(showAiSheet = show) }
    fun setNotificationsSheetVisible(show: Boolean) = _uiState.update { it.copy(showNotificationsSheet = show) }
    fun setWatchTimeDialogVisible(show: Boolean) = _uiState.update { it.copy(showWatchTimeDialog = show) }

    fun markAllNotificationsRead() {
        _uiState.update { s ->
            s.copy(notifications = s.notifications.map { it.copy(unread = false) })
        }
        showToast("Đã đánh dấu tất cả thông báo là đã đọc")
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    private fun currentAccountKey(): String {
        return if (settings.value.incognitoMode) "__incognito__" else (activeAccount.value?.id ?: "guest_local")
    }

    private fun AccountEntity.toProfile() = AccountProfile(
        id = id,
        displayName = displayName,
        handle = handle,
        email = email,
        photoUrl = photoUrl,
        isGoogleOAuth = isGoogleOAuth,
        isActive = isActive
    )

    private fun VideoItem.toSavedEntity(accountId: String, bucket: String) = SavedVideoEntity(
        accountId = accountId,
        videoId = id,
        bucket = bucket,
        title = title,
        channelName = channelName,
        thumbnailUrl = resolvedThumbnailUrl,
        durationText = durationText,
        viewCountText = viewCountText,
        publishedText = publishedText,
        directStreamUrl = directStreamUrl
    )

    class Factory(private val container: AuroraContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuroraViewModel(container) as T
        }
    }
}
