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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reno666.youtubeaurora.data.local.SubscriptionEntity
import com.reno666.youtubeaurora.model.VideoItem
import com.reno666.youtubeaurora.ui.components.AuroraMediaImage
import com.reno666.youtubeaurora.ui.components.VerifiedCheckBadge
import com.reno666.youtubeaurora.ui.theme.AuroraColors

@Composable
fun ShortsScreen(
    shorts: List<VideoItem>,
    likedIds: Set<String>,
    subscribedChannels: Set<String>,
    onPlayShort: (VideoItem) -> Unit,
    onToggleLike: (VideoItem) -> Unit,
    onToggleSubscribe: (VideoItem) -> Unit,
    onSaveWatchLater: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit
) {
    if (shorts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Đang tải YouTube Shorts...", color = AuroraColors.TextSecondary)
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { shorts.size })

    VerticalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .padding(end = 10.dp, bottom = 8.dp),
        pageSpacing = 12.dp
    ) { page ->
        val item = shorts[page]
        val isLiked = item.id in likedIds
        val isSub = subscribedChannels.any { it.equals(item.channelName, ignoreCase = true) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .background(Color(0xFF140D25))
                .clickable { onPlayShort(item) }
        ) {
            AuroraMediaImage(
                url = if (item.fallbackDrawableRes != null) "" else item.resolvedThumbnailUrl,
                fallbackRes = item.fallbackDrawableRes,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x44090712),
                            0.45f to Color.Transparent,
                            1.0f to Color(0xF0090712)
                        )
                    )
            )

            // Center Play button to open real YouTube Short playback
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA160E2B))
                    .border(1.5.dp, AuroraColors.LavenderPill.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Phát Short",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Right Action Column
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ShortActionCircle(
                    icon = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                    label = item.likeCountText.ifBlank { "Thích" },
                    tint = if (isLiked) AuroraColors.LavenderPill else Color.White,
                    onClick = { onToggleLike(item) }
                )
                ShortActionCircle(
                    icon = Icons.Filled.BookmarkBorder,
                    label = "Lưu",
                    tint = Color.White,
                    onClick = { onSaveWatchLater(item) }
                )
                ShortActionCircle(
                    icon = Icons.Filled.Share,
                    label = "Chia sẻ",
                    tint = Color.White,
                    onClick = { onShare(item) }
                )
            }

            // Bottom Info & Subscribe pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.78f)
                    .padding(start = 14.dp, bottom = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuroraMediaImage(
                        url = item.channelAvatarUrl,
                        fallbackRes = item.fallbackAvatarRes,
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    )
                    Text(
                        text = item.channelName,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSub) Color.White.copy(alpha = 0.16f) else AuroraColors.LavenderPill)
                            .clickable { onToggleSubscribe(item) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isSub) "Đã đăng ký" else "Đăng ký",
                            color = if (isSub) Color.White else AuroraColors.LavenderPillText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.viewCountText} • Vuốt lên để xem Short tiếp theo",
                    color = AuroraColors.TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun ShortActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x99160E2C))
                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SubscriptionsScreen(
    subscriptions: List<SubscriptionEntity>,
    feedVideos: List<VideoItem>,
    isGoogleOAuthSignedIn: Boolean,
    onSyncOAuth: () -> Unit,
    onSearchChannel: (String) -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onSaveWatchLater: (VideoItem) -> Unit,
    onShareVideo: (VideoItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(end = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Kênh đăng ký (${subscriptions.size})",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                if (isGoogleOAuthSignedIn) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF3E1F6B))
                            .clickable(onClick = onSyncOAuth)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.CloudSync, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(14.dp))
                        Text("Đồng bộ YT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Subscribed Channels Horizontal Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(subscriptions, key = { it.channelName }) { sub ->
                    Column(
                        modifier = Modifier
                            .width(62.dp)
                            .clickable { onSearchChannel(sub.channelName) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(AuroraColors.ChipActiveStart, AuroraColors.ChipActiveEnd))
                                )
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color(0xFF1A1230)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (sub.avatarUrl.isNotBlank()) {
                                    AuroraMediaImage(
                                        url = sub.avatarUrl,
                                        fallbackRes = null,
                                        contentDescription = sub.channelName,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = sub.channelName.take(1).uppercase(),
                                        color = AuroraColors.LavenderPill,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = sub.channelName,
                                color = Color(0xFFDCD5EE),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (sub.verified) VerifiedCheckBadge(9.dp)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Video mới từ kênh bạn theo dõi",
                color = AuroraColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(feedVideos, key = { "sub_${it.id}" }) { video ->
            FullWidthYouTubeVideoCard(
                video = video,
                onClick = { onPlayVideo(video) },
                onSaveWatchLater = { onSaveWatchLater(video) },
                onShare = { onShareVideo(video) }
            )
        }
    }
}
