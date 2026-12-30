package com.reno666.youtubeaurora.model

import androidx.annotation.DrawableRes

enum class NavTab(val label: String) {
    HOME("Trang\nchủ"),
    SHORTS("Shorts"),
    SUBSCRIPTIONS("Kênh\nđăng ký"),
    YOU("Bạn")
}

enum class CategoryChip(val id: String, val label: String, val query: String, val hasSparkle: Boolean = false) {
    ALL("all", "Tất cả", "nhạc trẻ anime gaming việt nam mới nhất", hasSparkle = true),
    LIVE("live", "Trực tiếp", "lofi chill live radio trực tiếp"),
    MUSIC("music", "Âm nhạc", "mv âm nhạc anime việt nam hay nhất"),
    GAMING("gaming", "Trò chơi", "minecraft sinh tồn 1.21 genshin impact việt nam"),
    LATEST("latest", "Mới nhất", "video mới nhất thịnh hành việt nam hôm nay"),
    ANIME("anime", "Anime", "anime mv amv nhạc nhật hay nhất"),
    VIETNAM("vietnam", "Việt Nam", "vpop thịnh hành việt nam")
}

enum class PlayerEngineMode {
    YOUTUBE_IFRAME,
    MEDIA3_EXOPLAYER
}

enum class AuroraThemeStyle(val id: String, val label: String) {
    AURORA_PURPLE("aurora_purple", "Aurora Tím Đêm"),
    NEON_VIOLET("neon_violet", "Tím Neon Rực Rỡ"),
    OLED_OBSIDIAN("oled_obsidian", "Đen OLED Tiết Kiệm Pin")
}

data class VideoItem(
    val id: String,
    val title: String,
    val channelName: String,
    val channelId: String = "",
    val channelAvatarUrl: String = "",
    val verified: Boolean = false,
    val thumbnailUrl: String = "",
    @DrawableRes val fallbackDrawableRes: Int? = null,
    @DrawableRes val fallbackAvatarRes: Int? = null,
    val durationText: String = "",
    val durationSeconds: Long = 0L,
    val viewCountText: String = "",
    val publishedText: String = "",
    val isLive: Boolean = false,
    val isShort: Boolean = false,
    val isPremiere: Boolean = false,
    val premiereNotice: String = "",
    val description: String = "",
    val likeCountText: String = "",
    val subscriberCountText: String = "",
    val directStreamUrl: String? = null,
    val categoryTag: String = "all"
) {
    val engineMode: PlayerEngineMode
        get() = if (!directStreamUrl.isNullOrBlank()) PlayerEngineMode.MEDIA3_EXOPLAYER else PlayerEngineMode.YOUTUBE_IFRAME

    val resolvedThumbnailUrl: String
        get() = thumbnailUrl.ifBlank {
            if (id.length == 11 && !id.startsWith("cc_")) {
                "https://i.ytimg.com/vi/$id/hqdefault.jpg"
            } else {
                ""
            }
        }
}

data class AccountProfile(
    val id: String,
    val displayName: String,
    val handle: String,
    val email: String,
    val photoUrl: String = "",
    val isGoogleOAuth: Boolean = false,
    val isActive: Boolean = false
)

data class CommentItem(
    val id: String,
    val author: String,
    val authorAvatar: String = "",
    val text: String,
    val timeText: String,
    val likeCount: Int = 0,
    val isPinned: Boolean = false
)

data class NotificationEntry(
    val id: String,
    val channelName: String,
    val message: String,
    val timeText: String,
    val videoId: String,
    val thumbnailUrl: String = "",
    @DrawableRes val fallbackThumbRes: Int? = null,
    @DrawableRes val fallbackAvatarRes: Int? = null,
    val unread: Boolean = true
)

data class PlaylistSummary(
    val id: Long,
    val title: String,
    val itemCount: Int,
    val coverThumbUrl: String = ""
)

data class WatchTimeStats(
    val todayMinutes: Int,
    val weekMinutes: Int,
    val totalVideosWatched: Int
)
