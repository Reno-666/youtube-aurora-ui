package com.reno666.youtubeaurora.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import com.reno666.youtubeaurora.R
import com.reno666.youtubeaurora.data.remote.YouTubeUrlUtils
import com.reno666.youtubeaurora.model.CommentItem
import com.reno666.youtubeaurora.model.PlayerEngineMode
import com.reno666.youtubeaurora.model.VideoItem
import com.reno666.youtubeaurora.player.DualEnginePlayerManager
import com.reno666.youtubeaurora.player.PlayerUiState
import com.reno666.youtubeaurora.ui.components.AuroraMediaImage
import com.reno666.youtubeaurora.ui.components.BroadcastSignalIcon
import com.reno666.youtubeaurora.ui.components.VerifiedCheckBadge
import com.reno666.youtubeaurora.ui.theme.AuroraColors

@Composable
fun StickyAuroraMiniPlayer(
    playerState: PlayerUiState,
    onTogglePlayPause: () -> Unit,
    onClose: () -> Unit,
    onExpand: () -> Unit
) {
    val video = playerState.currentVideo ?: return
    val progressRatio = if (playerState.durationSeconds > 0L) {
        (playerState.positionSeconds.toFloat() / playerState.durationSeconds.toFloat()).coerceIn(0.05f, 1f)
    } else if (video.isLive) {
        1f
    } else {
        0.34f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(AuroraColors.MiniPlayerBg)
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.11f),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
            )
    ) {
        // Slim purple playback progress bar across top edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.2.dp)
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressRatio)
                    .height(2.2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(AuroraColors.ChipActiveStart, AuroraColors.ChipActiveEnd, Color(0xFFE879F9))
                        )
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpand)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(78.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(9.dp))
                    .background(Color(0xFF1A1230))
            ) {
                AuroraMediaImage(
                    url = if (video.fallbackDrawableRes != null) "" else video.resolvedThumbnailUrl,
                    fallbackRes = video.fallbackDrawableRes ?: R.drawable.art_amv_eye,
                    contentDescription = video.title,
                    modifier = Modifier.fillMaxSize()
                )
                if (playerState.isBuffering) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = AuroraColors.LavenderPill
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.channelName,
                    color = AuroraColors.TextMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "Tạm dừng" else "Phát",
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Đóng trình phát thu nhỏ",
                    tint = Color(0xFFD0C9E2),
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
fun ExpandedWatchOverlay(
    playerState: PlayerUiState,
    playerManager: DualEnginePlayerManager,
    comments: List<CommentItem>,
    relatedVideos: List<VideoItem>,
    isLiked: Boolean,
    isWatchLater: Boolean,
    isSubscribed: Boolean,
    onMinimize: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleWatchLater: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onShare: (VideoItem) -> Unit,
    onPostComment: (String) -> Unit,
    onPlayRelated: (VideoItem) -> Unit
) {
    val video = playerState.currentVideo ?: return
    val context = LocalContext.current
    var speedMenuOpen by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    var seekHint by remember { mutableStateOf<String?>(null) }

    // Pure full-bleed surface when Android Picture-in-Picture mode is active
    if (playerState.isInPipMode) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            DualEngineVideoSurface(
                playerState = playerState,
                playerManager = playerManager,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuroraColors.DeepBg)
    ) {
        // Top watch bar (Minimize / Engine badge / Speed / PiP)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0C0818))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onMinimize)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Thu nhỏ", tint = Color.White, modifier = Modifier.size(18.dp))
                Text("Thu nhỏ", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF28184A))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (playerState.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
                        "Media3 ExoPlayer • Phát nền"
                    } else {
                        "YouTube Player"
                    },
                    color = AuroraColors.LavenderPill,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { speedMenuOpen = true }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Filled.Speed, contentDescription = "Tốc độ phát", tint = Color.White, modifier = Modifier.size(15.dp))
                        Text("${playerState.playbackSpeed}x", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(
                        expanded = speedMenuOpen,
                        onDismissRequest = { speedMenuOpen = false },
                        containerColor = Color(0xFF1A1230)
                    ) {
                        listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                            DropdownMenuItem(
                                text = { Text("${spd}x", color = Color.White) },
                                onClick = {
                                    speedMenuOpen = false
                                    playerManager.setPlaybackSpeed(spd)
                                }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onEnterPip),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureInPictureAlt,
                        contentDescription = "Hình trong hình (PiP)",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Real Video Surface (16:9) with double-tap ±10s gesture support on Media3
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
                .pointerInput(video.id) {
                    detectTapGestures(
                        onDoubleTap = { offset ->
                            if (offset.x < size.width / 2f) {
                                playerManager.seekBy(-10L)
                                seekHint = "-10s"
                            } else {
                                playerManager.seekBy(10L)
                                seekHint = "+10s"
                            }
                        }
                    )
                }
        ) {
            DualEngineVideoSurface(
                playerState = playerState,
                playerManager = playerManager,
                modifier = Modifier.fillMaxSize()
            )

            if (playerState.errorMessage != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xDD1A102F))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = playerState.errorMessage,
                        color = Color(0xFFFFB4C2),
                        fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AuroraColors.LavenderPill)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.id}"))
                                context.startActivity(intent)
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = AuroraColors.LavenderPillText, modifier = Modifier.size(14.dp))
                        Text("Mở trên YouTube", color = AuroraColors.LavenderPillText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick Transport Strip (Rewind 10s / Play-Pause / Forward 10s / Scrubber)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF130D24))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = YouTubeUrlUtils.formatDurationSeconds(playerState.positionSeconds),
                    color = AuroraColors.TextSecondary,
                    fontSize = 10.5.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay10,
                        contentDescription = "Tua lùi 10 giây",
                        tint = Color.White,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { playerManager.seekBy(-10L) }
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AuroraColors.ChipActiveMid)
                            .clickable { playerManager.togglePlayPause() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (playerState.isPlaying) "Tạm dừng" else "Phát",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Forward10,
                        contentDescription = "Tua tới 10 giây",
                        tint = Color.White,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { playerManager.seekBy(10L) }
                    )
                }
                if (video.isLive) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        BroadcastSignalIcon(modifier = Modifier.size(11.dp), tint = AuroraColors.LiveRed)
                        Text("TRỰC TIẾP", color = AuroraColors.LiveRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = YouTubeUrlUtils.formatDurationSeconds(playerState.durationSeconds),
                        color = AuroraColors.TextSecondary,
                        fontSize = 10.5.sp
                    )
                }
            }

            if (!video.isLive && playerState.durationSeconds > 0L) {
                Slider(
                    value = playerState.positionSeconds.toFloat().coerceIn(0f, playerState.durationSeconds.toFloat()),
                    onValueChange = { playerManager.seekTo(it.toLong()) },
                    valueRange = 0f..playerState.durationSeconds.toFloat().coerceAtLeast(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = AuroraColors.LavenderPill,
                        activeTrackColor = AuroraColors.ChipActiveEnd,
                        inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier.height(24.dp)
                )
            }
        }

        // Scrollable Watch Details, Channel Subscribe, Actions, Comments & Related Videos
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = video.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 21.sp
                )
                val meta = listOf(video.viewCountText, video.publishedText).filter { it.isNotBlank() }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        color = AuroraColors.TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Channel Bar + Subscribe
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, AuroraColors.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AuroraMediaImage(
                        url = video.channelAvatarUrl,
                        fallbackRes = video.fallbackAvatarRes ?: R.drawable.art_avatar_rikka,
                        contentDescription = video.channelName,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = video.channelName,
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (video.verified) VerifiedCheckBadge(13.dp)
                        }
                        if (video.subscriberCountText.isNotBlank()) {
                            Text(video.subscriberCountText, color = AuroraColors.TextMuted, fontSize = 11.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSubscribed) Color.White.copy(alpha = 0.14f) else AuroraColors.LavenderPill)
                            .clickable(onClick = onToggleSubscribe)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (isSubscribed) "Đã đăng ký" else "Đăng ký",
                            color = if (isSubscribed) Color.White else AuroraColors.LavenderPillText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Action Pills (Like, Save Watch Later, Share, Open YT)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        WatchActionPill(
                            icon = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                            label = if (isLiked) "Đã thích" else video.likeCountText.ifBlank { "Thích" },
                            highlighted = isLiked,
                            onClick = onToggleLike
                        )
                    }
                    item {
                        WatchActionPill(
                            icon = if (isWatchLater) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            label = if (isWatchLater) "Đã lưu" else "Xem sau",
                            highlighted = isWatchLater,
                            onClick = onToggleWatchLater
                        )
                    }
                    item {
                        WatchActionPill(
                            icon = Icons.Filled.Share,
                            label = "Chia sẻ",
                            highlighted = false,
                            onClick = { onShare(video) }
                        )
                    }
                    if (video.engineMode == PlayerEngineMode.YOUTUBE_IFRAME) {
                        item {
                            WatchActionPill(
                                icon = Icons.Filled.OpenInNew,
                                label = "Mở YouTube",
                                highlighted = false,
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.id}"))
                                    context.startActivity(intent)
                                }
                            )
                        }
                    }
                }
            }

            // Comments Box
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.045f))
                        .border(1.dp, AuroraColors.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Bình luận (${comments.size})", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF1A1330))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            textStyle = TextStyle(color = Color.White, fontSize = 12.5.sp),
                            cursorBrush = SolidColor(AuroraColors.LavenderPill),
                            decorationBox = { inner ->
                                Box {
                                    if (commentDraft.isEmpty()) {
                                        Text("Viết bình luận...", color = AuroraColors.TextMuted, fontSize = 12.5.sp)
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Gửi bình luận",
                            tint = AuroraColors.LavenderPill,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable {
                                    if (commentDraft.isNotBlank()) {
                                        onPostComment(commentDraft)
                                        commentDraft = ""
                                    }
                                }
                        )
                    }

                    comments.take(5).forEach { c ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${c.author} • ${c.timeText}",
                                color = AuroraColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = c.text,
                                color = Color(0xFFEDE8F9),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Up Next Related Videos
            item {
                Text("Video tiếp theo", color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            }

            items(relatedVideos.filter { it.id != video.id }.take(8), key = { "rel_${it.id}" }) { rel ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .clickable { onPlayRelated(rel) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AuroraMediaImage(
                        url = rel.resolvedThumbnailUrl,
                        fallbackRes = rel.fallbackDrawableRes,
                        contentDescription = rel.title,
                        modifier = Modifier
                            .width(116.dp)
                            .height(66.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rel.title,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${rel.channelName} • ${rel.viewCountText}",
                            color = AuroraColors.TextMuted,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DualEngineVideoSurface(
    playerState: PlayerUiState,
    playerManager: DualEnginePlayerManager,
    modifier: Modifier = Modifier
) {
    if (playerState.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = true
                    player = playerManager.getActiveMedia3Player()
                }
            },
            update = { view ->
                if (view.player == null) {
                    view.player = playerManager.getActiveMedia3Player()
                }
            }
        )
    } else {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                val container = FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
                val wv = playerManager.youtubeController.webView
                (wv.parent as? ViewGroup)?.removeView(wv)
                container.addView(
                    wv,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
                container
            },
            update = { container ->
                val wv = playerManager.youtubeController.webView
                if (wv.parent !== container) {
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    container.removeAllViews()
                    container.addView(
                        wv,
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun WatchActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (highlighted) Color(0xFF4C2889) else Color.White.copy(alpha = 0.07f))
            .border(
                1.dp,
                if (highlighted) AuroraColors.LavenderPill.copy(alpha = 0.5f) else AuroraColors.GlassBorder,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (highlighted) AuroraColors.LavenderPill else Color.White, modifier = Modifier.size(16.dp))
        Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
    }
}
