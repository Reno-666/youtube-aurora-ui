package com.reno666.youtubeaurora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reno666.youtubeaurora.MainUiState
import com.reno666.youtubeaurora.model.CategoryChip
import com.reno666.youtubeaurora.model.VideoItem
import com.reno666.youtubeaurora.ui.components.AiSparkleStar
import com.reno666.youtubeaurora.ui.components.AuroraMediaImage
import com.reno666.youtubeaurora.ui.components.BroadcastSignalIcon
import com.reno666.youtubeaurora.ui.components.VerifiedCheckBadge
import com.reno666.youtubeaurora.ui.theme.AuroraColors

@Composable
fun HomeScreen(
    uiState: MainUiState,
    remindedIds: Set<String>,
    onSelectCategory: (CategoryChip) -> Unit,
    onRefresh: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onToggleReminder: (VideoItem) -> Unit,
    onSaveWatchLater: (VideoItem) -> Unit,
    onOpenShorts: () -> Unit,
    onShareVideo: (VideoItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(end = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // A. Category Chips
        item(key = "chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 12.dp, top = 2.dp)
            ) {
                items(CategoryChip.entries) { chip ->
                    val active = chip == uiState.activeCategory
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .then(
                                if (active) {
                                    Modifier
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    AuroraColors.ChipActiveStart,
                                                    AuroraColors.ChipActiveMid,
                                                    AuroraColors.ChipActiveEnd
                                                )
                                            )
                                        )
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                                } else {
                                    Modifier
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(50))
                                }
                            )
                            .clickable { onSelectCategory(chip) }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (chip.hasSparkle) {
                            AiSparkleStar(
                                modifier = Modifier.size(13.dp),
                                tintStart = Color.White,
                                tintEnd = if (active) Color.White else AuroraColors.LavenderPill
                            )
                        }
                        Text(
                            text = chip.label,
                            color = if (active) Color.White else Color(0xFFE4DFF2),
                            fontSize = 12.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // B. Hero Premiere Card
        if (uiState.activeCategory == CategoryChip.ALL || uiState.activeCategory == CategoryChip.MUSIC || uiState.activeCategory == CategoryChip.ANIME) {
            item(key = "hero") {
                HeroPremiereCard(
                    video = uiState.heroVideo,
                    reminded = uiState.heroVideo.id in remindedIds,
                    onPlay = { onPlayVideo(uiState.heroVideo) },
                    onToggleRemind = { onToggleReminder(uiState.heroVideo) },
                    onSaveWatchLater = { onSaveWatchLater(uiState.heroVideo) },
                    onShare = { onShareVideo(uiState.heroVideo) }
                )
            }
        }

        // C. "Dành cho bạn" 2-column section
        item(key = "for_you_header") {
            SectionHeaderRow(
                title = "Dành cho bạn",
                leadingBadge = {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                onArrowClick = onRefresh
            )
        }

        item(key = "for_you_grid") {
            val pair = uiState.forYouVideos.take(2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { video ->
                    ForYouVideoCard(
                        video = video,
                        onClick = { onPlayVideo(video) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // D. "Thịnh hành" 3-column compact Shorts/trending section
        item(key = "trending_header") {
            SectionHeaderRow(
                title = "Thịnh hành",
                leadingBadge = {
                    Icon(
                        imageVector = Icons.Filled.Whatshot,
                        contentDescription = null,
                        tint = Color(0xFFFF6B2B),
                        modifier = Modifier.size(23.dp)
                    )
                },
                onArrowClick = onOpenShorts
            )
        }

        item(key = "trending_grid") {
            val trio = uiState.trendingVideos.take(3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                trio.forEach { video ->
                    TrendingCompactCard(
                        video = video,
                        onClick = { onPlayVideo(video) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // E. Live Real YouTube Feed ("Khám phá YouTube trực tiếp")
        item(key = "discover_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Khám phá YouTube (${uiState.activeCategory.label})",
                    color = Color.White,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, AuroraColors.GlassBorder, RoundedCornerShape(50))
                        .clickable(onClick = onRefresh)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (uiState.isLoadingFeed) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.6.dp,
                            color = AuroraColors.LavenderPill
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Làm mới",
                            tint = AuroraColors.LavenderPill,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "Làm mới",
                        color = AuroraColors.LavenderPill,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        items(uiState.discoverVideos, key = { "live_${it.id}" }) { video ->
            FullWidthYouTubeVideoCard(
                video = video,
                onClick = { onPlayVideo(video) },
                onSaveWatchLater = { onSaveWatchLater(video) },
                onShare = { onShareVideo(video) }
            )
        }

        // F. Media3 ExoPlayer 4K Background-Playback Open Streams shelf
        if (uiState.openMedia3Streams.isNotEmpty()) {
            item(key = "media3_header") {
                Text(
                    text = "Media3 ExoPlayer • Phát nền & Khóa màn hình",
                    color = AuroraColors.LavenderPill,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(uiState.openMedia3Streams, key = { "m3_${it.id}" }) { stream ->
                FullWidthYouTubeVideoCard(
                    video = stream,
                    onClick = { onPlayVideo(stream) },
                    onSaveWatchLater = { onSaveWatchLater(stream) },
                    onShare = { onShareVideo(stream) }
                )
            }
        }
    }
}

@Composable
private fun HeroPremiereCard(
    video: VideoItem,
    reminded: Boolean,
    onPlay: () -> Unit,
    onToggleRemind: () -> Unit,
    onSaveWatchLater: () -> Unit,
    onShare: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10.6f)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(24.dp))
            .background(AuroraColors.CardBg)
            .clickable(onClick = onPlay)
    ) {
        AuroraMediaImage(
            url = if (video.fallbackDrawableRes != null) "" else video.resolvedThumbnailUrl,
            fallbackRes = video.fallbackDrawableRes,
            contentDescription = video.title,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle dark bottom gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to Color(0x28140E24),
                        1.0f to Color(0xF5140E24)
                    )
                )
        )

        // Top-right 3-dot glass button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA191230))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .clickable { menuExpanded = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Tùy chọn",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = Color(0xFF1B1331)
            ) {
                DropdownMenuItem(
                    text = { Text("Phát video ngay", color = Color.White, fontSize = 13.sp) },
                    onClick = { menuExpanded = false; onPlay() }
                )
                DropdownMenuItem(
                    text = { Text("Lưu vào Xem sau", color = Color.White, fontSize = 13.sp) },
                    onClick = { menuExpanded = false; onSaveWatchLater() }
                )
                DropdownMenuItem(
                    text = { Text("Chia sẻ", color = Color.White, fontSize = 13.sp) },
                    onClick = { menuExpanded = false; onShare() }
                )
            }
        }

        // Frosted bottom info overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xD9150F27))
                .border(0.5.dp, Color.White.copy(alpha = 0.09f))
        ) {
            // Broadcast status strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.24f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BroadcastSignalIcon(
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFFE6DEFA)
                )
                Text(
                    text = video.premiereNotice.ifBlank { "Video sẽ phát sau 12 giờ" },
                    color = Color(0xFFE6DEFA),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Channel avatar + title + Remind pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuroraMediaImage(
                    url = video.channelAvatarUrl,
                    fallbackRes = video.fallbackAvatarRes,
                    contentDescription = video.channelName,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        lineHeight = 15.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = video.channelName,
                            color = AuroraColors.TextSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (video.verified) VerifiedCheckBadge(12.dp)
                    }
                }

                // Lavender "Đặt lời nhắc" pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (reminded) Color(0xFF4C2889) else AuroraColors.LavenderPill
                        )
                        .border(
                            width = if (reminded) 1.dp else 0.dp,
                            color = if (reminded) AuroraColors.LavenderPill.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable(onClick = onToggleRemind)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (reminded) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        tint = if (reminded) Color.White else AuroraColors.LavenderPillText,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (reminded) "Đã đặt" else "Đặt lời nhắc",
                        color = if (reminded) Color.White else AuroraColors.LavenderPillText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    leadingBadge: @Composable () -> Unit,
    onArrowClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            leadingBadge()
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp
            )
        }
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
                .border(1.dp, AuroraColors.GlassBorder, CircleShape)
                .clickable(onClick = onArrowClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Xem thêm $title",
                tint = Color(0xFFDCD5EE),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun ForYouVideoCard(
    video: VideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(15.dp))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(15.dp))
                .background(Color(0xFF17112B))
        ) {
            AuroraMediaImage(
                url = if (video.fallbackDrawableRes != null) "" else video.resolvedThumbnailUrl,
                fallbackRes = video.fallbackDrawableRes,
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize()
            )
            if (video.isLive) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AuroraColors.LiveRed)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    BroadcastSignalIcon(modifier = Modifier.size(10.dp), tint = Color.White)
                    Text(
                        text = "TRỰC TIẾP",
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (video.durationText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xCC090712))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = video.durationText,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = video.title,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            lineHeight = 15.sp,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AuroraMediaImage(
                url = video.channelAvatarUrl,
                fallbackRes = video.fallbackAvatarRes,
                contentDescription = null,
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
            )
            Text(
                text = video.channelName,
                color = AuroraColors.TextSecondary,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (video.verified) VerifiedCheckBadge(11.dp)
        }
        val meta = listOf(video.viewCountText, video.publishedText).filter { it.isNotBlank() }.joinToString(" • ")
        if (meta.isNotBlank()) {
            Text(
                text = meta,
                color = AuroraColors.TextMuted,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun TrendingCompactCard(
    video: VideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 4.6f)
                .clip(RoundedCornerShape(15.dp))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(15.dp))
                .background(Color(0xFF17112B))
        ) {
            AuroraMediaImage(
                url = if (video.fallbackDrawableRes != null) "" else video.resolvedThumbnailUrl,
                fallbackRes = video.fallbackDrawableRes,
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize()
            )
            if (video.durationText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xCC090712))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = video.durationText,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = video.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            lineHeight = 14.sp,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(top = 3.dp)
        ) {
            Text(
                text = video.channelName,
                color = AuroraColors.TextSecondary,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (video.verified) VerifiedCheckBadge(10.dp)
        }
        val meta = listOf(video.viewCountText, video.publishedText).filter { it.isNotBlank() }.joinToString(" • ")
        if (meta.isNotBlank()) {
            Text(
                text = meta,
                color = AuroraColors.TextMuted,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FullWidthYouTubeVideoCard(
    video: VideoItem,
    onClick: () -> Unit,
    onSaveWatchLater: () -> Unit,
    onShare: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(Color(0xFF161028))
        ) {
            AuroraMediaImage(
                url = video.resolvedThumbnailUrl,
                fallbackRes = video.fallbackDrawableRes,
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize()
            )
            if (video.isLive) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AuroraColors.LiveRed)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BroadcastSignalIcon(modifier = Modifier.size(11.dp), tint = Color.White)
                    Text("TRỰC TIẾP", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            } else if (video.durationText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xD9090712))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(video.durationText, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            AuroraMediaImage(
                url = video.channelAvatarUrl,
                fallbackRes = video.fallbackAvatarRes,
                contentDescription = null,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF281A4B))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    lineHeight = 16.sp,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = video.channelName,
                        color = AuroraColors.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (video.verified) VerifiedCheckBadge(11.dp)
                }
                val meta = listOf(video.viewCountText, video.publishedText).filter { it.isNotBlank() }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        color = AuroraColors.TextMuted,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Tùy chọn",
                    tint = AuroraColors.TextSecondary,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { menuOpen = true }
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = Color(0xFF1B1331)
                ) {
                    DropdownMenuItem(
                        text = { Text("Lưu vào Xem sau", color = Color.White, fontSize = 13.sp) },
                        onClick = { menuOpen = false; onSaveWatchLater() }
                    )
                    DropdownMenuItem(
                        text = { Text("Chia sẻ", color = Color.White, fontSize = 13.sp) },
                        onClick = { menuOpen = false; onShare() }
                    )
                }
            }
        }
    }
}
