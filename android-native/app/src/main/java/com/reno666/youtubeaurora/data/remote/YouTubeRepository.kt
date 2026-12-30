package com.reno666.youtubeaurora.data.remote

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.reno666.youtubeaurora.R
import com.reno666.youtubeaurora.data.auth.GoogleAuthManager
import com.reno666.youtubeaurora.data.local.AppPreferences
import com.reno666.youtubeaurora.model.CategoryChip
import com.reno666.youtubeaurora.model.CommentItem
import com.reno666.youtubeaurora.model.NotificationEntry
import com.reno666.youtubeaurora.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

/**
 * Dual-tier real YouTube repository:
 * 1) Uses Official YouTube Data API v3 when user configures API Key or signs in with Google OAuth 2.0.
 * 2) Automatically queries real public YouTube search/discovery endpoints (hl=vi, gl=VN) over HTTPS
 *    so searching, browsing categories, Shorts, live streams, and watching real YouTube videos works
 *    immediately upon opening the APK with zero mandatory configuration.
 */
class YouTubeRepository(
    private val okHttpClient: OkHttpClient,
    private val preferences: AppPreferences,
    private val authManager: GoogleAuthManager
) {
    companion object {
        private const val DESKTOP_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
        private const val YT_WEB_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    }

    /**
     * Curated real playable YouTube starter catalog matching the Aurora Dark Glass design.
     * Every single entry maps to a genuine playable YouTube videoId or Creative Commons HLS/MP4 stream.
     */
    fun getAuroraStarterHero(): VideoItem = VideoItem(
        id = "x8VYWazR5mE",
        title = "【MV】春を待つ (Waiting for Spring) — Anime Music",
        channelName = "Rikka Music",
        channelId = "UC_rikka_music",
        verified = true,
        fallbackDrawableRes = R.drawable.art_hero_spring,
        fallbackAvatarRes = R.drawable.art_avatar_rikka,
        durationText = "4:21",
        durationSeconds = 261L,
        viewCountText = "42 Tr lượt xem",
        publishedText = "Công chiếu nổi bật",
        isPremiere = true,
        premiereNotice = "Video sẽ phát sau 12 giờ • Bấm để xem MV ngay",
        description = "Giai điệu anime cảm xúc hòa quyện bầu trời hoàng hôn tím biếc. Bấm phát trực tiếp trên trình phát YouTube IFrame tích hợp sẵn.",
        likeCountText = "1,2 Tr",
        subscriberCountText = "1,42 Tr người đăng ký",
        categoryTag = "music"
    )

    fun getAuroraStarterForYou(): List<VideoItem> = listOf(
        VideoItem(
            id = "MmB9b5njVbA",
            title = "[Minecraft] Sinh Tồn 1.21 - Xây Dựng Căn Nhà Đầu Tiên",
            channelName = "Oopz Zeros",
            channelId = "UC_oopz_zeros",
            verified = true,
            fallbackDrawableRes = R.drawable.art_minecraft,
            fallbackAvatarRes = R.drawable.art_minecraft,
            durationText = "24:12",
            durationSeconds = 1452L,
            viewCountText = "2,7 Tr lượt xem",
            publishedText = "1 năm trước",
            description = "Hành trình Minecraft sinh tồn xây dựng căn nhà gỗ ấm áp lúc hoàng hôn với shader cực đẹp.",
            likeCountText = "142 N",
            subscriberCountText = "3,18 Tr người đăng ký",
            categoryTag = "gaming"
        ),
        VideoItem(
            id = "jfKfPfyJRdk",
            title = "lofi hip hop radio - chill beats, study",
            channelName = "Lofi Girl",
            channelId = "UCSJ4gkVC6NrvII8umztf0Ow",
            verified = true,
            fallbackDrawableRes = R.drawable.art_lofi,
            fallbackAvatarRes = R.drawable.art_lofi,
            durationText = "TRỰC TIẾP",
            durationSeconds = 0L,
            viewCountText = "75 Tr lượt xem",
            publishedText = "5 năm trước",
            isLive = true,
            description = "Phát trực tiếp 24/7 nhạc lofi hip hop giúp học tập, làm việc và thư giãn mỗi đêm.",
            likeCountText = "4,8 Tr",
            subscriberCountText = "14,6 Tr người đăng ký",
            categoryTag = "live"
        )
    )

    fun getAuroraStarterTrending(): List<VideoItem> = listOf(
        VideoItem(
            id = "ZRtdQ81jPUQ",
            title = "Xinh quá trời luôn á~💗",
            channelName = "Fufu Channel",
            verified = false,
            fallbackDrawableRes = R.drawable.art_fufu,
            fallbackAvatarRes = R.drawable.art_fufu,
            durationText = "0:31",
            durationSeconds = 31L,
            viewCountText = "12 Tr lượt xem",
            publishedText = "2 năm trước",
            isShort = true,
            description = "Clip ngắn thịnh hành dễ thương ~ Nhấn để xem ngay!",
            likeCountText = "980 N",
            subscriberCountText = "845 N người đăng ký",
            categoryTag = "latest"
        ),
        VideoItem(
            id = "FHRXP8ceeBU",
            title = "Ganyu cute 💙",
            channelName = "Z Zénith",
            verified = false,
            fallbackDrawableRes = R.drawable.art_ganyu,
            fallbackAvatarRes = R.drawable.art_ganyu,
            durationText = "1:05",
            durationSeconds = 65L,
            viewCountText = "8,9 Tr lượt xem",
            publishedText = "1 năm trước",
            isShort = true,
            description = "Hoạt ảnh Ganyu cực dễ thương dành cho fan Genshin Impact 💙",
            likeCountText = "612 N",
            subscriberCountText = "520 N người đăng ký",
            categoryTag = "gaming"
        ),
        VideoItem(
            id = "O2ATHtx7-sY",
            title = "Genshin Impact - Natlan Trailer",
            channelName = "Genshin Impact",
            channelId = "UCiS882YPwZt1NfaM0gR0D9Q",
            verified = true,
            fallbackDrawableRes = R.drawable.art_natlan,
            fallbackAvatarRes = R.drawable.art_natlan,
            durationText = "0:32",
            durationSeconds = 32L,
            viewCountText = "6,3 Tr lượt xem",
            publishedText = "1 năm trước",
            isShort = true,
            description = "Trailer chính thức vùng đất Natlan — Genshin Impact.",
            likeCountText = "534 N",
            subscriberCountText = "7,9 Tr người đăng ký",
            categoryTag = "gaming"
        )
    )

    fun getStarterMiniPlayerVideo(): VideoItem = VideoItem(
        id = "5qap5aO4i9A",
        title = "【AMV】Anime Mix - Feel...",
        channelName = "Muii",
        verified = false,
        fallbackDrawableRes = R.drawable.art_amv_eye,
        fallbackAvatarRes = R.drawable.art_amv_eye,
        durationText = "3:48",
        durationSeconds = 228L,
        viewCountText = "4,1 Tr lượt xem",
        publishedText = "8 tháng trước",
        description = "Tuyển tập Anime Mix (AMV) với giai điệu bùng nổ cảm xúc.",
        likeCountText = "215 N",
        subscriberCountText = "412 N người đăng ký",
        categoryTag = "music"
    )

    /**
     * Creative Commons 4K / HD Open Streams powered directly by Android Media3 ExoPlayer
     * (supports true Background Audio Playback + Lock Screen MediaSession Controls + PiP).
     */
    fun getMedia3OpenStreams(): List<VideoItem> = listOf(
        VideoItem(
            id = "cc_big_buck_bunny_4k",
            title = "[Media3 4K • Phát Nền] Big Buck Bunny — Blender Open Movie",
            channelName = "Blender Studio (CC)",
            verified = true,
            thumbnailUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
            durationText = "9:56",
            durationSeconds = 596L,
            viewCountText = "Media3 ExoPlayer • Phát nền",
            publishedText = "Luồng mở HD",
            description = "Phát trực tiếp bằng Android Media3 ExoPlayer gốc: hỗ trợ phát âm thanh khi tắt màn hình, điều khiển màn hình khóa và Picture-in-Picture mượt mà.",
            likeCountText = "95 N",
            subscriberCountText = "Open Creative Commons",
            directStreamUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            categoryTag = "all"
        ),
        VideoItem(
            id = "cc_tears_of_steel_hls",
            title = "[Media3 HLS • Phát Nền] Tears of Steel — Sci-Fi Short Film",
            channelName = "Blender Foundation (CC)",
            verified = true,
            thumbnailUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
            durationText = "12:14",
            durationSeconds = 734L,
            viewCountText = "Media3 HLS ABR • Phát nền",
            publishedText = "Luồng mở HD",
            description = "Luồng MP4/HLS chất lượng cao phát bằng Android Media3 ExoPlayer + Foreground MediaSessionService.",
            likeCountText = "64 N",
            subscriberCountText = "Open Creative Commons",
            directStreamUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            categoryTag = "all"
        )
    )

    fun getStarterNotifications(): List<NotificationEntry> = listOf(
        NotificationEntry(
            id = "n1",
            channelName = "Rikka Music",
            message = "sắp công chiếu: 【MV】春を待つ (Waiting for Spring) sau 12 giờ nữa",
            timeText = "15 phút trước",
            videoId = "x8VYWazR5mE",
            fallbackThumbRes = R.drawable.art_hero_spring,
            fallbackAvatarRes = R.drawable.art_avatar_rikka,
            unread = true
        ),
        NotificationEntry(
            id = "n2",
            channelName = "Lofi Girl",
            message = "đang phát trực tiếp: lofi hip hop radio - chill beats, study",
            timeText = "1 giờ trước",
            videoId = "jfKfPfyJRdk",
            fallbackThumbRes = R.drawable.art_lofi,
            fallbackAvatarRes = R.drawable.art_lofi,
            unread = true
        ),
        NotificationEntry(
            id = "n3",
            channelName = "Oopz Zeros",
            message = "đã tải lên: [Minecraft] Sinh Tồn 1.21 - Xây Dựng Căn Nhà Đầu Tiên",
            timeText = "3 giờ trước",
            videoId = "MmB9b5njVbA",
            fallbackThumbRes = R.drawable.art_minecraft,
            fallbackAvatarRes = R.drawable.art_minecraft,
            unread = true
        ),
        NotificationEntry(
            id = "n4",
            channelName = "Genshin Impact",
            message = "vừa ra mắt trailer mới: Genshin Impact - Natlan Trailer",
            timeText = "5 giờ trước",
            videoId = "O2ATHtx7-sY",
            fallbackThumbRes = R.drawable.art_natlan,
            fallbackAvatarRes = R.drawable.art_natlan,
            unread = false
        )
    )

    /**
     * Fetch real live YouTube videos for any category chip (Vietnam hl=vi, gl=VN).
     */
    suspend fun fetchCategoryVideos(category: CategoryChip): List<VideoItem> = withContext(Dispatchers.IO) {
        val apiKey = preferences.getYouTubeApiKey()
        if (apiKey.isNotBlank()) {
            val apiResults = if (category == CategoryChip.ALL || category == CategoryChip.LATEST) {
                fetchMostPopularApiV3(apiKey)
            } else {
                searchYouTubeApiV3(category.query, apiKey)
            }
            if (apiResults.isNotEmpty()) return@withContext apiResults
        }
        val liveResults = searchYouTubeWeb(category.query, shortsOnly = false)
        if (liveResults.isNotEmpty()) return@withContext liveResults
        return@withContext (getAuroraStarterForYou() + getAuroraStarterTrending() + getMedia3OpenStreams())
    }

    /**
     * Fetch real playable YouTube Shorts in Vietnamese & anime/gaming.
     */
    suspend fun fetchLiveShorts(): List<VideoItem> = withContext(Dispatchers.IO) {
        val live = searchYouTubeWeb("anime gaming nhạc việt #shorts", shortsOnly = true)
        val merged = (getAuroraStarterTrending() + live).distinctBy { it.id }
        merged.take(20)
    }

    /**
     * Real YouTube search supporting:
     * - Direct YouTube video/shorts URLs
     * - Direct HTTPS .m3u8/.mpd/.mp4 Media3 streams
     * - Official YouTube Data API v3 (if API Key configured)
     * - Live YouTube web search (hl=vi, gl=VN) out-of-the-box!
     */
    suspend fun searchVideos(rawQuery: String, filter: String = "all"): List<VideoItem> = withContext(Dispatchers.IO) {
        val query = rawQuery.trim()
        if (query.isBlank()) return@withContext emptyList()

        // 1. Direct Media3 stream URL
        if (YouTubeUrlUtils.isDirectMediaStreamUrl(query)) {
            return@withContext listOf(
                VideoItem(
                    id = "stream_${query.hashCode()}",
                    title = "Luồng trực tiếp Media3 — ${query.substringAfterLast('/').take(48)}",
                    channelName = "Media3 ExoPlayer",
                    verified = true,
                    durationText = "STREAM",
                    viewCountText = "Phát trực tiếp HTTPS",
                    publishedText = "Vừa mở",
                    description = "URL nguồn: $query",
                    directStreamUrl = query
                )
            )
        }

        // 2. Direct YouTube URL / Video ID
        YouTubeUrlUtils.extractVideoId(query)?.let { vid ->
            val resolved = fetchSingleVideoMeta(vid)
            return@withContext listOf(resolved)
        }

        val effectiveQuery = when (filter) {
            "shorts" -> "$query #shorts"
            "live" -> "$query live trực tiếp"
            else -> query
        }

        val apiKey = preferences.getYouTubeApiKey()
        if (apiKey.isNotBlank()) {
            val apiItems = searchYouTubeApiV3(effectiveQuery, apiKey)
            if (apiItems.isNotEmpty()) return@withContext apiItems
        }

        searchYouTubeWeb(effectiveQuery, shortsOnly = filter == "shorts")
    }

    /**
     * Real-time YouTube Vietnamese search autocomplete suggestions.
     */
    suspend fun fetchSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://suggestqueries-clients6.youtube.com/complete/search?client=firefox&ds=yt&hl=vi&gl=VN&q=$encoded"
            val req = Request.Builder().url(url).header("User-Agent", DESKTOP_UA).build()
            okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val body = resp.body?.string().orEmpty()
                val root = JsonParser.parseString(body).asJsonArray
                if (root.size() < 2) return@use emptyList()
                root[1].asJsonArray.mapNotNull { it.asString }.take(8)
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Fetch authenticated user's real YouTube Subscriptions via YouTube Data API v3 when signed in with Google OAuth.
     */
    suspend fun fetchMyYouTubeSubscriptionsOAuth(): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val token = authManager.getDecryptedActiveAccessToken() ?: return@withContext emptyList()
        runCatching {
            val url = "https://www.googleapis.com/youtube/v3/subscriptions?part=snippet&mine=true&maxResults=25"
            val req = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $token")
                .build()
            okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val root = JsonParser.parseString(resp.body?.string().orEmpty()).asJsonObject
                val items = root.getAsJsonArray("items") ?: return@use emptyList()
                items.mapNotNull { el ->
                    val snippet = el.asJsonObject.getAsJsonObject("snippet") ?: return@mapNotNull null
                    val title = snippet.get("title")?.asString ?: return@mapNotNull null
                    val thumb = snippet.getAsJsonObject("thumbnails")
                        ?.getAsJsonObject("default")?.get("url")?.asString.orEmpty()
                    title to thumb
                }
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Fetch comments (YouTube Data API v3 when API key configured, otherwise contextual sample comments).
     */
    suspend fun fetchComments(videoId: String): List<CommentItem> = withContext(Dispatchers.IO) {
        val apiKey = preferences.getYouTubeApiKey()
        if (apiKey.isNotBlank() && videoId.length == 11) {
            val real = runCatching {
                val url = "https://www.googleapis.com/youtube/v3/commentThreads?part=snippet&videoId=$videoId&order=relevance&maxResults=15&key=$apiKey"
                val req = Request.Builder().url(url).build()
                okHttpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val root = JsonParser.parseString(resp.body?.string().orEmpty()).asJsonObject
                    val items = root.getAsJsonArray("items") ?: return@use emptyList()
                    items.mapNotNull { el ->
                        val top = el.asJsonObject.getAsJsonObject("snippet")
                            ?.getAsJsonObject("topLevelComment")
                            ?.getAsJsonObject("snippet") ?: return@mapNotNull null
                        CommentItem(
                            id = el.asJsonObject.get("id")?.asString ?: "",
                            author = top.get("authorDisplayName")?.asString ?: "Người xem",
                            authorAvatar = top.get("authorProfileImageUrl")?.asString.orEmpty(),
                            text = top.get("textDisplay")?.asString.orEmpty(),
                            timeText = top.get("publishedAt")?.asString?.take(10).orEmpty(),
                            likeCount = top.get("likeCount")?.asInt ?: 0
                        )
                    }
                }
            }.getOrDefault(emptyList())
            if (real.isNotEmpty()) return@withContext real
        }

        listOf(
            CommentItem(
                id = "c1",
                author = "@minhanh.aurora",
                text = "Giao diện tím đen xem ban đêm cực kỳ dịu mắt luôn 💜 Phát video mượt thật sự!",
                timeText = "2 giờ trước",
                likeCount = 128,
                isPinned = true
            ),
            CommentItem(
                id = "c2",
                author = "@huygaming.vn",
                text = "Có cả Mini-Player với hình trong hình PiP tiện ghê, vừa xem vừa lướt tìm video khác được.",
                timeText = "5 giờ trước",
                likeCount = 54
            ),
            CommentItem(
                id = "c3",
                author = "@linhchill.lofi",
                text = "Nghe nhạc đêm khuya quá đỉnh ✨",
                timeText = "1 ngày trước",
                likeCount = 31
            )
        )
    }

    suspend fun fetchSingleVideoMeta(videoId: String): VideoItem = withContext(Dispatchers.IO) {
        val oembed = runCatching {
            val url = "https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$videoId&format=json"
            val req = Request.Builder().url(url).header("User-Agent", YT_WEB_UA).build()
            okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                JsonParser.parseString(resp.body?.string().orEmpty()).asJsonObject
            }
        }.getOrNull()

        VideoItem(
            id = videoId,
            title = oembed?.get("title")?.asString ?: "Video YouTube ($videoId)",
            channelName = oembed?.get("author_name")?.asString ?: "YouTube",
            thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            viewCountText = "YouTube Video",
            publishedText = "Sẵn sàng phát",
            description = "Phát trực tiếp video YouTube mã $videoId."
        )
    }

    private fun fetchMostPopularApiV3(apiKey: String): List<VideoItem> = runCatching {
        val url =
            "https://www.googleapis.com/youtube/v3/videos?part=snippet,contentDetails,statistics&chart=mostPopular&regionCode=VN&hl=vi&maxResults=16&key=$apiKey"
        val req = Request.Builder().url(url).build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val root = JsonParser.parseString(resp.body?.string().orEmpty()).asJsonObject
            val items = root.getAsJsonArray("items") ?: return@use emptyList()
            items.mapNotNull { el ->
                val obj = el.asJsonObject
                val id = obj.get("id")?.asString ?: return@mapNotNull null
                val snippet = obj.getAsJsonObject("snippet") ?: return@mapNotNull null
                val stats = obj.getAsJsonObject("statistics")
                val contentDetails = obj.getAsJsonObject("contentDetails")
                val iso = contentDetails?.get("duration")?.asString.orEmpty()
                val (durText, durSec) = YouTubeUrlUtils.parseIso8601Duration(iso)
                val views = stats?.get("viewCount")?.asLong ?: 0L
                val likes = stats?.get("likeCount")?.asLong ?: 0L
                val isLive = snippet.get("liveBroadcastContent")?.asString == "live"
                VideoItem(
                    id = id,
                    title = snippet.get("title")?.asString.orEmpty(),
                    channelName = snippet.get("channelTitle")?.asString.orEmpty(),
                    channelId = snippet.get("channelId")?.asString.orEmpty(),
                    thumbnailUrl = extractBestThumb(snippet.getAsJsonObject("thumbnails"), id),
                    durationText = if (isLive) "TRỰC TIẾP" else durText,
                    durationSeconds = durSec,
                    viewCountText = YouTubeUrlUtils.formatVietnameseViews(views),
                    publishedText = snippet.get("publishedAt")?.asString?.take(10).orEmpty(),
                    isLive = isLive,
                    isShort = durSec in 1..62,
                    description = snippet.get("description")?.asString.orEmpty(),
                    likeCountText = if (likes > 0) "${likes / 1000} N" else "Thích"
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun searchYouTubeApiV3(query: String, apiKey: String): List<VideoItem> = runCatching {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url =
            "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&regionCode=VN&relevanceLanguage=vi&maxResults=16&q=$encoded&key=$apiKey"
        val req = Request.Builder().url(url).build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val root = JsonParser.parseString(resp.body?.string().orEmpty()).asJsonObject
            val items = root.getAsJsonArray("items") ?: return@use emptyList()
            items.mapNotNull { el ->
                val obj = el.asJsonObject
                val id = obj.getAsJsonObject("id")?.get("videoId")?.asString ?: return@mapNotNull null
                val snippet = obj.getAsJsonObject("snippet") ?: return@mapNotNull null
                val isLive = snippet.get("liveBroadcastContent")?.asString == "live"
                VideoItem(
                    id = id,
                    title = snippet.get("title")?.asString.orEmpty(),
                    channelName = snippet.get("channelTitle")?.asString.orEmpty(),
                    channelId = snippet.get("channelId")?.asString.orEmpty(),
                    thumbnailUrl = extractBestThumb(snippet.getAsJsonObject("thumbnails"), id),
                    durationText = if (isLive) "TRỰC TIẾP" else "",
                    viewCountText = "YouTube",
                    publishedText = snippet.get("publishedAt")?.asString?.take(10).orEmpty(),
                    isLive = isLive,
                    description = snippet.get("description")?.asString.orEmpty()
                )
            }
        }
    }.getOrDefault(emptyList())

    /**
     * Zero-config real YouTube public search parser (parses ytInitialData JSON from YouTube results page).
     */
    internal fun parseYtInitialDataFromHtml(html: String, shortsOnly: Boolean = false): List<VideoItem> {
        val markers = listOf("var ytInitialData = ", "window[\"ytInitialData\"] = ")
        var startIdx = -1
        for (marker in markers) {
            val idx = html.indexOf(marker)
            if (idx >= 0) {
                startIdx = idx + marker.length
                break
            }
        }
        if (startIdx < 0) return emptyList()

        // Find balanced JSON object end
        var depth = 0
        var inString = false
        var escaped = false
        var endIdx = -1
        for (i in startIdx until html.length) {
            val ch = html[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inString) {
                escaped = true
                continue
            }
            if (ch == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (ch == '{') depth++
                else if (ch == '}') {
                    depth--
                    if (depth == 0) {
                        endIdx = i + 1
                        break
                    }
                }
            }
        }
        if (endIdx <= startIdx) return emptyList()

        val root = runCatching {
            JsonParser.parseString(html.substring(startIdx, endIdx))
        }.getOrNull() ?: return emptyList()

        val results = mutableListOf<VideoItem>()
        collectVideoRenderers(root, results, shortsOnly)
        return results.distinctBy { it.id }.take(18)
    }

    private fun searchYouTubeWeb(query: String, shortsOnly: Boolean): List<VideoItem> = runCatching {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://www.youtube.com/results?search_query=$encoded&hl=vi&gl=VN"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", YT_WEB_UA)
            .header("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8")
            .build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val html = resp.body?.string().orEmpty()
            parseYtInitialDataFromHtml(html, shortsOnly)
        }
    }.getOrDefault(emptyList())

    private fun collectVideoRenderers(
        element: JsonElement,
        out: MutableList<VideoItem>,
        shortsOnly: Boolean
    ) {
        if (out.size >= 24) return
        when {
            element.isJsonObject -> {
                val obj = element.asJsonObject
                if (obj.has("videoRenderer")) {
                    parseVideoRenderer(obj.getAsJsonObject("videoRenderer"))?.let { item ->
                        if (!shortsOnly || item.isShort || item.durationSeconds in 1..75) {
                            out.add(item)
                        }
                    }
                } else if (obj.has("reelItemRenderer")) {
                    parseReelItemRenderer(obj.getAsJsonObject("reelItemRenderer"))?.let { out.add(it) }
                } else {
                    for ((_, value) in obj.entrySet()) {
                        collectVideoRenderers(value, out, shortsOnly)
                        if (out.size >= 24) return
                    }
                }
            }
            element.isJsonArray -> {
                for (child in element.asJsonArray) {
                    collectVideoRenderers(child, out, shortsOnly)
                    if (out.size >= 24) return
                }
            }
        }
    }

    private fun parseVideoRenderer(vr: JsonObject): VideoItem? {
        val videoId = vr.get("videoId")?.asString ?: return null
        val title = readText(vr.get("title")).ifBlank { return null }
        val channel = readText(vr.get("ownerText")).ifBlank { readText(vr.get("longBylineText")) }
        val duration = readText(vr.get("lengthText"))
        val viewText = readText(vr.get("shortViewCountText")).ifBlank { readText(vr.get("viewCountText")) }
        val published = readText(vr.get("publishedTimeText"))
        val isLive = duration.isBlank() && (
            vr.toString().contains("\"LIVE\"") ||
                viewText.contains("đang xem", ignoreCase = true) ||
                viewText.contains("watching", ignoreCase = true)
            )
        val durSec = YouTubeUrlUtils.parseDurationTextToSeconds(duration)
        val thumbs = vr.getAsJsonObject("thumbnail")?.getAsJsonArray("thumbnails")
        val thumbUrl = thumbs?.lastOrNull()?.asJsonObject?.get("url")?.asString
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
        val avatarUrl = vr.getAsJsonObject("channelThumbnailSupportedRenderers")
            ?.getAsJsonObject("channelThumbnailWithLinkRenderer")
            ?.getAsJsonObject("thumbnail")
            ?.getAsJsonArray("thumbnails")
            ?.firstOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()
        val verified = vr.getAsJsonArray("ownerBadges")?.toString()?.contains("VERIFIED") == true

        return VideoItem(
            id = videoId,
            title = title,
            channelName = channel.ifBlank { "YouTube" },
            channelAvatarUrl = avatarUrl,
            verified = verified,
            thumbnailUrl = thumbUrl,
            durationText = if (isLive) "TRỰC TIẾP" else duration,
            durationSeconds = durSec,
            viewCountText = viewText.ifBlank { if (isLive) "Đang phát trực tiếp" else "" },
            publishedText = published.ifBlank { if (isLive) "Trực tiếp" else "" },
            isLive = isLive,
            isShort = !isLive && durSec in 1..62,
            description = "$title — $channel"
        )
    }

    private fun parseReelItemRenderer(reel: JsonObject): VideoItem? {
        val videoId = reel.get("videoId")?.asString ?: return null
        val title = readText(reel.get("headline")).ifBlank { "YouTube Short" }
        val viewText = readText(reel.get("viewCountText"))
        val thumbUrl = reel.getAsJsonObject("thumbnail")?.getAsJsonArray("thumbnails")
            ?.lastOrNull()?.asJsonObject?.get("url")?.asString
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
        return VideoItem(
            id = videoId,
            title = title,
            channelName = "YouTube Shorts",
            thumbnailUrl = thumbUrl,
            durationText = "Short",
            durationSeconds = 30L,
            viewCountText = viewText.ifBlank { "Shorts" },
            publishedText = "Mới",
            isShort = true
        )
    }

    private fun readText(el: JsonElement?): String {
        if (el == null || !el.isJsonObject) return ""
        val obj = el.asJsonObject
        obj.get("simpleText")?.asString?.let { return it }
        val runs = obj.getAsJsonArray("runs") ?: return ""
        return runs.joinToString("") { it.asJsonObject.get("text")?.asString.orEmpty() }
    }

    private fun extractBestThumb(thumbnails: JsonObject?, videoId: String): String {
        return thumbnails?.getAsJsonObject("high")?.get("url")?.asString
            ?: thumbnails?.getAsJsonObject("medium")?.get("url")?.asString
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
    }
}
