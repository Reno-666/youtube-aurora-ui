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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reno666.youtubeaurora.R
import com.reno666.youtubeaurora.data.local.SavedVideoEntity
import com.reno666.youtubeaurora.data.local.WatchHistoryEntity
import com.reno666.youtubeaurora.model.AccountProfile
import com.reno666.youtubeaurora.model.PlaylistSummary
import com.reno666.youtubeaurora.model.VideoItem
import com.reno666.youtubeaurora.model.WatchTimeStats
import com.reno666.youtubeaurora.ui.components.AuroraMediaImage
import com.reno666.youtubeaurora.ui.theme.AuroraColors

@Composable
fun YouAccountScreen(
    activeAccount: AccountProfile?,
    incognitoMode: Boolean,
    watchHistory: List<WatchHistoryEntity>,
    likedVideos: List<SavedVideoEntity>,
    watchLaterVideos: List<SavedVideoEntity>,
    playlists: List<PlaylistSummary>,
    watchTimeStats: WatchTimeStats,
    onOpenSignIn: () -> Unit,
    onOpenAccountMenu: () -> Unit,
    onToggleIncognito: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWatchTime: () -> Unit,
    onClearWatchHistory: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onSignOut: () -> Unit
) {
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(end = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Account Header Card (Signed-In Profile OR YouTube Sign-In CTA)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xD9241545), Color(0xE6130D24)))
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(24.dp))
                    .padding(14.dp)
            ) {
                if (activeAccount == null || incognitoMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2B1C50))
                                .border(1.5.dp, AuroraColors.LavenderPill.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (incognitoMode) Icons.Outlined.VisibilityOff else Icons.Filled.PersonAdd,
                                contentDescription = null,
                                tint = AuroraColors.LavenderPill,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (incognitoMode) "Chế độ ẩn danh đang bật" else "Đăng nhập vào YouTube",
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (incognitoMode) {
                                    "Lịch sử xem và tìm kiếm được tạm dừng"
                                } else {
                                    "Đăng nhập để đồng bộ lịch sử xem, video đã thích, xem sau và kênh đăng ký"
                                },
                                color = AuroraColors.TextSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(listOf(AuroraColors.ChipActiveStart, AuroraColors.ChipActiveEnd))
                                )
                                .clickable(onClick = if (incognitoMode) onToggleIncognito else onOpenSignIn)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (incognitoMode) "Tắt chế độ ẩn danh" else "Đăng nhập Google / Tài khoản",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AuroraMediaImage(
                            url = activeAccount.photoUrl,
                            fallbackRes = R.drawable.art_avatar_user,
                            contentDescription = activeAccount.displayName,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(2.dp, AuroraColors.LavenderPill.copy(alpha = 0.7f), CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeAccount.displayName,
                                color = Color.White,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeAccount.handle} • ${activeAccount.email}",
                                color = AuroraColors.TextSecondary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (activeAccount.isGoogleOAuth) Color(0xFF1D4ED8).copy(alpha = 0.3f)
                                        else Color(0xFF5B2E91).copy(alpha = 0.55f)
                                    )
                                    .border(1.dp, AuroraColors.LavenderPill.copy(alpha = 0.35f), RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (activeAccount.isGoogleOAuth) "Google OAuth 2.0 đã liên kết" else "Tài khoản YouTube cục bộ",
                                    color = AuroraColors.LavenderPill,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Standard YouTube Account Action Chips row
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AccountActionPill(
                            icon = Icons.Filled.SwitchAccount,
                            label = "Chuyển đổi tài khoản",
                            onClick = onOpenAccountMenu
                        )
                    }
                    item {
                        AccountActionPill(
                            icon = Icons.Filled.ManageAccounts,
                            label = "Tài khoản Google",
                            onClick = onOpenSettings
                        )
                    }
                    item {
                        AccountActionPill(
                            icon = Icons.Outlined.VisibilityOff,
                            label = if (incognitoMode) "Tắt ẩn danh" else "Bật chế độ ẩn danh",
                            onClick = onToggleIncognito
                        )
                    }
                }
            }
        }

        // 2. Watch History Shelf ("Lịch sử xem")
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(19.dp))
                    Text("Lịch sử xem (${watchHistory.size})", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                if (watchHistory.isNotEmpty()) {
                    Text(
                        text = "Xóa tất cả",
                        color = AuroraColors.LavenderPill,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onClearWatchHistory)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        item {
            if (watchHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, AuroraColors.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Chưa có video nào trong lịch sử xem. Hãy chọn một video trên Trang chủ hoặc Tìm kiếm để bắt đầu xem!",
                        color = AuroraColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(watchHistory, key = { "h_${it.videoId}" }) { item ->
                        val ratio = if (item.durationSeconds > 0) {
                            (item.resumePositionSeconds.toFloat() / item.durationSeconds.toFloat()).coerceIn(0.06f, 1f)
                        } else 0.3f

                        Column(
                            modifier = Modifier
                                .width(156.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onPlayVideo(
                                        VideoItem(
                                            id = item.videoId,
                                            title = item.title,
                                            channelName = item.channelName,
                                            thumbnailUrl = item.thumbnailUrl,
                                            durationText = item.durationText,
                                            durationSeconds = item.durationSeconds,
                                            directStreamUrl = item.directStreamUrl,
                                            isShort = item.isShort,
                                            isLive = item.isLive
                                        )
                                    )
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9.5f)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color(0xFF1A1330))
                            ) {
                                AuroraMediaImage(
                                    url = item.thumbnailUrl,
                                    fallbackRes = R.drawable.art_amv_eye,
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Purple resume progress bar
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(Color.White.copy(alpha = 0.25f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(3.dp)
                                            .background(AuroraColors.ChipActiveEnd)
                                    )
                                }
                            }
                            Text(
                                text = item.title,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                lineHeight = 14.sp,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 5.dp)
                            )
                            Text(
                                text = item.channelName,
                                color = AuroraColors.TextMuted,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Playlists & Watch Later & Liked Videos
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.PlaylistPlay, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(20.dp))
                    Text("Danh sách phát & Thư viện", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { showCreatePlaylistDialog = true }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(14.dp))
                    Text("Tạo mới", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LibraryStatCard(
                    icon = Icons.Filled.ThumbUp,
                    title = "Video đã thích",
                    subtitle = "${likedVideos.size} video",
                    accent = Color(0xFFA855F7),
                    onClick = {
                        likedVideos.firstOrNull()?.let { onPlayVideo(it.toVideoItem()) }
                    },
                    modifier = Modifier.weight(1f)
                )
                LibraryStatCard(
                    icon = Icons.Filled.Bookmark,
                    title = "Xem sau",
                    subtitle = "${watchLaterVideos.size} video",
                    accent = Color(0xFF6366F1),
                    onClick = {
                        watchLaterVideos.firstOrNull()?.let { onPlayVideo(it.toVideoItem()) }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (playlists.isNotEmpty()) {
            items(playlists, key = { "pl_${it.id}" }) { pl ->
                YouMenuRow(
                    icon = Icons.Filled.PlaylistPlay,
                    title = pl.title,
                    subtitle = "${pl.itemCount} video • Riêng tư",
                    onClick = {}
                )
            }
        }

        // 4. Full YouTube Account & Data Menu Rows
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, AuroraColors.GlassBorder, RoundedCornerShape(22.dp))
                    .padding(vertical = 4.dp)
            ) {
                YouMenuRow(
                    icon = Icons.Filled.BarChart,
                    title = "Thời lượng đã xem",
                    subtitle = "Hôm nay: ${watchTimeStats.todayMinutes} phút • 7 ngày: ${watchTimeStats.weekMinutes} phút",
                    onClick = onOpenWatchTime
                )
                YouMenuRow(
                    icon = Icons.Outlined.Shield,
                    title = "Dữ liệu của bạn trong YouTube",
                    subtitle = "Quản lý lịch sử xem, lịch sử tìm kiếm & mã hóa Keystore",
                    onClick = onOpenSettings
                )
                YouMenuRow(
                    icon = Icons.Filled.Settings,
                    title = "Cài đặt & Kết nối Google OAuth 2.0",
                    subtitle = "PiP, phát nền, giao diện Aurora, YouTube Data API v3",
                    onClick = onOpenSettings
                )
                YouMenuRow(
                    icon = Icons.Filled.DeleteSweep,
                    title = "Xóa lịch sử xem hiện tại",
                    subtitle = "Làm sạch lịch sử xem của tài khoản đang hoạt động",
                    onClick = onClearWatchHistory
                )
                if (activeAccount != null) {
                    YouMenuRow(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        title = "Đăng xuất",
                        subtitle = "Thoát khỏi ${activeAccount.displayName}",
                        tint = Color(0xFFFF6B81),
                        onClick = onSignOut
                    )
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        var title by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            containerColor = Color(0xFF18112E),
            title = { Text("Tạo danh sách phát mới", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("VD: Nhạc Anime Chill Đêm Khuya", color = AuroraColors.TextMuted) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreatePlaylist(title)
                            showCreatePlaylistDialog = false
                        }
                    }
                ) {
                    Text("Tạo", color = AuroraColors.LavenderPill, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Hủy", color = AuroraColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AccountActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(15.dp))
        Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun LibraryStatCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, AuroraColors.GlassBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(19.dp))
        }
        Column {
            Text(title, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = AuroraColors.TextSecondary, fontSize = 10.5.sp)
        }
    }
}

@Composable
fun YouMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    tint: Color = AuroraColors.LavenderPill,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = AuroraColors.TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AuroraColors.TextMuted, modifier = Modifier.size(18.dp))
    }
}

private fun SavedVideoEntity.toVideoItem() = VideoItem(
    id = videoId,
    title = title,
    channelName = channelName,
    thumbnailUrl = thumbnailUrl,
    durationText = durationText,
    viewCountText = viewCountText,
    publishedText = publishedText,
    directStreamUrl = directStreamUrl
)
