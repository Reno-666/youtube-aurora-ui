package com.reno666.youtubeaurora.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.reno666.youtubeaurora.R
import com.reno666.youtubeaurora.data.auth.GoogleAuthManager
import com.reno666.youtubeaurora.data.local.AppPreferences
import com.reno666.youtubeaurora.data.local.UserSettings
import com.reno666.youtubeaurora.model.AccountProfile
import com.reno666.youtubeaurora.model.AuroraThemeStyle
import com.reno666.youtubeaurora.model.NotificationEntry
import com.reno666.youtubeaurora.model.WatchTimeStats
import com.reno666.youtubeaurora.ui.components.AiSparkleStar
import com.reno666.youtubeaurora.ui.components.AuroraMediaImage
import com.reno666.youtubeaurora.ui.theme.AuroraColors

@Composable
fun AccountMenuModal(
    activeAccount: AccountProfile?,
    allAccounts: List<AccountProfile>,
    incognitoMode: Boolean,
    watchTimeStats: WatchTimeStats,
    onDismiss: () -> Unit,
    onOpenSignIn: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onToggleIncognito: () -> Unit,
    onOpenWatchTime: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF150F28))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tài khoản YouTube", color = Color.White, fontSize = 16.5.sp, fontWeight = FontWeight.Bold)
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Đóng",
                    tint = AuroraColors.TextSecondary,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onDismiss)
                )
            }

            // Current account summary
            if (activeAccount != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AuroraMediaImage(
                        url = activeAccount.photoUrl,
                        fallbackRes = R.drawable.art_avatar_user,
                        contentDescription = null,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeAccount.displayName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(activeAccount.email, color = AuroraColors.TextSecondary, fontSize = 11.5.sp)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(AuroraColors.ChipActiveStart, AuroraColors.ChipActiveEnd)))
                        .clickable {
                            onDismiss()
                            onOpenSignIn()
                        }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Login, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Đăng nhập Google / Thêm tài khoản", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Multi-account switcher list
            if (allAccounts.isNotEmpty()) {
                Text("Chuyển đổi tài khoản", color = AuroraColors.TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                allAccounts.forEach { acc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (acc.isActive) Color(0xFF392066) else Color.White.copy(alpha = 0.04f))
                            .clickable { onSwitchAccount(acc.id) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AuroraMediaImage(
                            url = acc.photoUrl,
                            fallbackRes = R.drawable.art_avatar_user,
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(acc.displayName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(acc.email, color = AuroraColors.TextMuted, fontSize = 10.5.sp)
                        }
                        if (acc.isActive) {
                            Icon(Icons.Filled.Check, contentDescription = "Đang dùng", tint = AuroraColors.LavenderPill, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            YouMenuRow(
                icon = Icons.Filled.PersonAdd,
                title = "Thêm tài khoản mới",
                subtitle = "Google OAuth 2.0 hoặc hồ sơ YouTube cục bộ",
                onClick = {
                    onDismiss()
                    onOpenSignIn()
                }
            )
            YouMenuRow(
                icon = Icons.Outlined.VisibilityOff,
                title = if (incognitoMode) "Tắt chế độ ẩn danh" else "Bật chế độ ẩn danh",
                subtitle = "Không lưu lịch sử xem & tìm kiếm",
                onClick = onToggleIncognito
            )
            YouMenuRow(
                icon = Icons.Filled.BarChart,
                title = "Thời lượng đã xem",
                subtitle = "${watchTimeStats.todayMinutes} phút hôm nay • ${watchTimeStats.totalVideosWatched} video",
                onClick = {
                    onDismiss()
                    onOpenWatchTime()
                }
            )
            YouMenuRow(
                icon = Icons.Filled.Settings,
                title = "Cài đặt & Kết nối YouTube OAuth",
                onClick = {
                    onDismiss()
                    onOpenSettings()
                }
            )
            if (activeAccount != null) {
                YouMenuRow(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "Đăng xuất",
                    tint = Color(0xFFFF6B81),
                    onClick = onSignOut
                )
            }
        }
    }
}

@Composable
fun SignInAccountDialog(
    activity: Activity?,
    hasOAuthClientId: Boolean,
    onDismiss: () -> Unit,
    onGoogleOAuthClick: (Activity) -> Unit,
    onCredentialManagerClick: (Activity) -> Unit,
    onOpenOAuthSetup: () -> Unit,
    onLocalSignIn: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF150F28))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Đăng nhập YouTube", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Đóng",
                    tint = AuroraColors.TextSecondary,
                    modifier = Modifier.size(22.dp).clickable(onClick = onDismiss)
                )
            }

            // Section 1: Real Google OAuth 2.0 Sign-In (Chrome Custom Tabs PKCE + Credential Manager)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, AuroraColors.LavenderPill.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("1. Đăng nhập tài khoản Google thật (OAuth 2.0)", color = AuroraColors.LavenderPill, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (hasOAuthClientId) {
                        "Đã cấu hình OAuth Client ID. Bấm bên dưới để đăng nhập Google và đồng bộ Kênh đăng ký YouTube thật."
                    } else {
                        "Hỗ trợ Chrome Custom Tabs PKCE & Credential Manager (cần nhập OAuth Client ID trong Cài đặt)."
                    },
                    color = AuroraColors.TextSecondary,
                    fontSize = 11.5.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                            .clickable {
                                if (hasOAuthClientId && activity != null) {
                                    onGoogleOAuthClick(activity)
                                } else {
                                    onOpenOAuthSetup()
                                }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (hasOAuthClientId) "Đăng nhập Google (OAuth)" else "Cấu hình Google OAuth",
                            color = Color(0xFF140F24),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (hasOAuthClientId && activity != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { onCredentialManagerClick(activity) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("1-Tap", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Section 2: Instant Multi-Account Local Profile (Works immediately with zero setup!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, AuroraColors.GlassBorder, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("2. Đăng nhập nhanh Hồ sơ cá nhân (dùng ngay)", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Tạo tài khoản riêng trên máy (lưu bền vững Lịch sử xem, Xem sau, Video đã thích, Kênh đăng ký, Playlist riêng biệt).",
                    color = AuroraColors.TextSecondary,
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên hiển thị", fontSize = 12.sp) },
                    placeholder = { Text("VD: Minh Anh", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Google (tuỳ chọn)", fontSize = 12.sp) },
                    placeholder = { Text("VD: minhanh@gmail.com", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(AuroraColors.ChipActiveStart, AuroraColors.ChipActiveEnd)))
                        .clickable { onLocalSignIn(name, email) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Đăng nhập ngay", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SettingsAndOAuthDialog(
    settings: UserSettings,
    preferences: AppPreferences,
    sha1Fingerprint: String,
    onDismiss: () -> Unit,
    onThemeChange: (AuroraThemeStyle) -> Unit,
    onAutoplayChange: (Boolean) -> Unit,
    onPipChange: (Boolean) -> Unit,
    onBackgroundChange: (Boolean) -> Unit,
    onPauseHistoryChange: (Boolean) -> Unit,
    onSaveCredentials: (String, String) -> Unit,
    onCopiedNotice: (String) -> Unit
) {
    var clientId by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        clientId = preferences.getOAuthClientId()
        apiKey = preferences.getYouTubeApiKey()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF140E26))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cài đặt & Google OAuth", color = Color.White, fontSize = 16.5.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = AuroraColors.TextSecondary, modifier = Modifier.size(22.dp).clickable(onClick = onDismiss))
            }

            // Theme picker
            Text("Giao diện Aurora", color = AuroraColors.LavenderPill, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AuroraThemeStyle.entries.forEach { style ->
                    val selected = style == settings.themeStyle
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color(0xFF4C2889) else Color.White.copy(alpha = 0.06f))
                            .border(1.dp, if (selected) AuroraColors.LavenderPill else AuroraColors.GlassBorder, RoundedCornerShape(14.dp))
                            .clickable { onThemeChange(style) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(style.label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Switches
            SettingsSwitchRow("Hình trong hình (PiP) tự động", "Thu nhỏ nổi khi bấm nút Home", settings.pipEnabled, onPipChange)
            SettingsSwitchRow("Phát nền Media3 & khóa màn hình", "Giữ nhạc/luồng Media3 chạy khi tắt màn hình", settings.backgroundPlaybackEnabled, onBackgroundChange)
            SettingsSwitchRow("Tự động phát video tiếp theo", "Tự chuyển video liên quan", settings.autoplayEnabled, onAutoplayChange)
            SettingsSwitchRow("Tạm dừng lưu lịch sử xem", "Không ghi thêm video mới vào lịch sử", settings.pauseWatchHistory, onPauseHistoryChange)

            HorizontalDivider(color = Color.White.copy(alpha = 0.09f))

            // Encrypted OAuth 2.0 + YouTube Data API v3 Credentials
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Key, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(16.dp))
                Text("Liên kết Google OAuth 2.0 & YouTube API v3", color = AuroraColors.LavenderPill, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Mã hóa phần cứng bằng Android Keystore (AES-256-GCM). Không bắt buộc để xem & tìm video YouTube.",
                color = AuroraColors.TextMuted,
                fontSize = 11.sp
            )

            OutlinedTextField(
                value = clientId,
                onValueChange = { clientId = it },
                label = { Text("Google OAuth Client ID (Android/Web)", fontSize = 11.5.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("YouTube Data API v3 Key (tuỳ chọn)", fontSize = 11.5.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Copyable App metadata for Google Cloud OAuth setup
            CopyInfoRow("Package ID", "com.reno666.youtubeaurora") {
                clipboard.setText(AnnotatedString("com.reno666.youtubeaurora"))
                onCopiedNotice("Đã sao chép Package ID")
            }
            CopyInfoRow("Redirect URI", GoogleAuthManager.REDIRECT_URI) {
                clipboard.setText(AnnotatedString(GoogleAuthManager.REDIRECT_URI))
                onCopiedNotice("Đã sao chép Redirect URI")
            }
            CopyInfoRow("SHA-1 chứng chỉ APK", sha1Fingerprint) {
                clipboard.setText(AnnotatedString(sha1Fingerprint))
                onCopiedNotice("Đã sao chép SHA-1")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(AuroraColors.ChipActiveStart, AuroraColors.ChipActiveEnd)))
                    .clickable {
                        onSaveCredentials(clientId, apiKey)
                        onDismiss()
                    }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Lưu cấu hình bảo mật", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = AuroraColors.TextMuted, fontSize = 10.5.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AuroraColors.ChipActiveEnd
            )
        )
    }
}

@Composable
private fun CopyInfoRow(label: String, value: String, onCopy: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .clickable(onClick = onCopy)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = AuroraColors.TextMuted, fontSize = 10.sp)
            Text(value, color = Color(0xFFE7E2F4), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Filled.ContentCopy, contentDescription = "Sao chép", tint = AuroraColors.LavenderPill, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun AiDiscoveryModal(
    onDismiss: () -> Unit,
    onPickVideoId: (String) -> Unit,
    onQuickSearch: (String) -> Unit
) {
    val picks = listOf(
        Triple("Nhạc Lofi chill học bài 24/7", "Lofi Girl • Đang phát trực tiếp", "jfKfPfyJRdk"),
        Triple("Anime MV công chiếu nổi bật", "Rikka Music • Giai điệu mùa xuân", "x8VYWazR5mE"),
        Triple("Genshin Impact — Natlan Trailer", "Genshin Impact • Hành động bùng nổ", "O2ATHtx7-sY"),
        Triple("Media3 4K — Big Buck Bunny (Phát nền)", "ExoPlayer • Hỗ trợ khóa màn hình & PiP", "cc_big_buck_bunny_4k")
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF150F2A))
                .border(1.dp, AuroraColors.LavenderPill.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AiSparkleStar(modifier = Modifier.size(20.dp))
                Text("Gợi ý thông minh AI", color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = AuroraColors.TextSecondary, modifier = Modifier.size(20.dp).clickable(onClick = onDismiss))
            }
            picks.forEach { (title, sub, id) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .clickable {
                            onDismiss()
                            onPickVideoId(id)
                        }
                        .padding(11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(sub, color = AuroraColors.TextMuted, fontSize = 10.5.sp)
                    }
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(18.dp))
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF3E1F6B))
                    .clickable {
                        onDismiss()
                        onQuickSearch("nhạc anime chill việt nam")
                    }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Tìm thêm nhạc Anime & Chill trên YouTube", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun NotificationsModal(
    notifications: List<NotificationEntry>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onSelectVideo: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF140E25))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(18.dp))
                    Text("Thông báo", color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Đã đọc hết",
                        color = AuroraColors.LavenderPill,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onMarkAllRead)
                    )
                    Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = AuroraColors.TextSecondary, modifier = Modifier.size(20.dp).clickable(onClick = onDismiss))
                }
            }

            notifications.forEach { n ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (n.unread) Color(0xFF28194A) else Color.White.copy(alpha = 0.04f))
                        .clickable {
                            onDismiss()
                            onSelectVideo(n.videoId)
                        }
                        .padding(9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    AuroraMediaImage(
                        url = "",
                        fallbackRes = n.fallbackAvatarRes,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp).clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${n.channelName} ${n.message}",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            lineHeight = 15.sp,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(n.timeText, color = AuroraColors.TextMuted, fontSize = 10.sp)
                    }
                    AuroraMediaImage(
                        url = n.thumbnailUrl,
                        fallbackRes = n.fallbackThumbRes,
                        contentDescription = null,
                        modifier = Modifier.width(56.dp).height(34.dp).clip(RoundedCornerShape(7.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun WatchTimeDialog(
    stats: WatchTimeStats,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17102C),
        title = { Text("Thời lượng đã xem", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Hôm nay: ${stats.todayMinutes} phút", color = AuroraColors.LavenderPill, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("7 ngày qua: ${stats.weekMinutes} phút", color = Color.White, fontSize = 13.5.sp)
                Text("Tổng số video đã xem: ${stats.totalVideosWatched}", color = AuroraColors.TextSecondary, fontSize = 12.5.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = AuroraColors.LavenderPill, fontWeight = FontWeight.Bold)
            }
        }
    )
}
