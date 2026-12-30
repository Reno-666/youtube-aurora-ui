package com.reno666.youtubeaurora.data.remote

import java.util.Locale

object YouTubeUrlUtils {
    private val videoIdRegex = Regex("^[a-zA-Z0-9_-]{11}$")
    private val watchRegex = Regex("[?&]v=([a-zA-Z0-9_-]{11})")
    private val shortPathRegex = Regex("(?:youtu\\.be/|youtube\\.com/(?:shorts|embed|live)/)([a-zA-Z0-9_-]{11})")

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (videoIdRegex.matches(trimmed)) return trimmed
        watchRegex.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        shortPathRegex.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }

    fun isDirectMediaStreamUrl(input: String): Boolean {
        val lower = input.trim().lowercase(Locale.ROOT)
        if (!lower.startsWith("https://")) return false
        return lower.contains(".m3u8") || lower.contains(".mpd") || lower.contains(".mp4")
    }

    fun formatDurationSeconds(totalSeconds: Long): String {
        if (totalSeconds <= 0L) return "0:00"
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
        }
    }

    fun parseDurationTextToSeconds(text: String): Long {
        val parts = text.trim().split(":").mapNotNull { it.toLongOrNull() }
        return when (parts.size) {
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            2 -> parts[0] * 60 + parts[1]
            1 -> parts[0]
            else -> 0L
        }
    }

    fun parseIso8601Duration(iso: String): Pair<String, Long> {
        val regex = Regex("PT(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?")
        val match = regex.matchEntire(iso) ?: return "" to 0L
        val h = match.groupValues[1].toLongOrNull() ?: 0L
        val m = match.groupValues[2].toLongOrNull() ?: 0L
        val s = match.groupValues[3].toLongOrNull() ?: 0L
        val total = h * 3600 + m * 60 + s
        return formatDurationSeconds(total) to total
    }

    fun formatVietnameseViews(count: Long): String {
        return when {
            count >= 1_000_000_000L -> String.format(Locale("vi", "VN"), "%.1f T lượt xem", count / 1_000_000_000.0)
            count >= 1_000_000L -> String.format(Locale("vi", "VN"), "%.1f Tr lượt xem", count / 1_000_000.0)
            count >= 1_000L -> String.format(Locale("vi", "VN"), "%.0f N lượt xem", count / 1_000.0)
            count > 0L -> "$count lượt xem"
            else -> ""
        }
    }
}
