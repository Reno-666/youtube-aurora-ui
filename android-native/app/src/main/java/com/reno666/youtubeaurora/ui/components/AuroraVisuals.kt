package com.reno666.youtubeaurora.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.reno666.youtubeaurora.R
import com.reno666.youtubeaurora.model.AccountProfile
import com.reno666.youtubeaurora.model.AuroraThemeStyle
import com.reno666.youtubeaurora.model.NavTab
import com.reno666.youtubeaurora.ui.theme.AuroraColors

@Composable
fun AuroraBackgroundCanvas(
    themeStyle: AuroraThemeStyle,
    modifier: Modifier = Modifier
) {
    val glowAlpha = when (themeStyle) {
        AuroraThemeStyle.OLED_OBSIDIAN -> 0.14f
        AuroraThemeStyle.NEON_VIOLET -> 0.36f
        AuroraThemeStyle.AURORA_PURPLE -> 0.25f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep base vertical gradient
        val topBg = if (themeStyle == AuroraThemeStyle.OLED_OBSIDIAN) Color(0xFF030208) else Color(0xFF090712)
        val midBg = if (themeStyle == AuroraThemeStyle.OLED_OBSIDIAN) Color(0xFF070511) else Color(0xFF100B21)
        drawRect(
            brush = Brush.verticalGradient(listOf(topBg, midBg, topBg))
        )

        // Top-right violet aurora blob
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF7C3AED).copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.08f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.88f, h * 0.08f)
        )

        // Mid-left soft purple glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF9333EA).copy(alpha = glowAlpha * 0.9f), Color.Transparent),
                center = Offset(w * 0.05f, h * 0.48f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.05f, h * 0.48f)
        )

        // Bottom-right indigo aurora glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF5B2E91).copy(alpha = glowAlpha * 0.95f), Color.Transparent),
                center = Offset(w * 0.84f, h * 0.86f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.84f, h * 0.86f)
        )

        // Flowing translucent violet silk ribbons matching reference screenshot
        val ribbon1 = Path().apply {
            moveTo(-w * 0.1f, h * 0.16f)
            cubicTo(w * 0.25f, h * 0.11f, w * 0.55f, h * 0.02f, w * 1.1f, h * 0.09f)
        }
        drawPath(
            path = ribbon1,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, Color(0xFFA855F7).copy(alpha = glowAlpha * 0.65f), Color.Transparent)
            ),
            style = Stroke(width = 72f, cap = StrokeCap.Round)
        )

        val ribbon2 = Path().apply {
            moveTo(-w * 0.1f, h * 0.52f)
            cubicTo(w * 0.22f, h * 0.58f, w * 0.52f, h * 0.42f, w * 1.1f, h * 0.50f)
        }
        drawPath(
            path = ribbon2,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFC084FC).copy(alpha = glowAlpha * 0.6f), Color(0xFF6D28D9).copy(alpha = glowAlpha * 0.35f), Color.Transparent)
            ),
            style = Stroke(width = 56f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AuroraMediaImage(
    url: String,
    @DrawableRes fallbackRes: Int?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (url.isNotBlank()) {
        val fallbackPainter = fallbackRes?.let { painterResource(it) }
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            contentScale = contentScale,
            modifier = modifier
        )
    } else if (fallbackRes != null) {
        Image(
            painter = painterResource(fallbackRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(Color(0xFF231642), Color(0xFF130D24)))
            )
        )
    }
}

@Composable
fun AiSparkleStar(modifier: Modifier = Modifier, tintStart: Color = AuroraColors.SparkleLight, tintEnd: Color = AuroraColors.SparkleAccent) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val path = Path().apply {
            moveTo(cx, h * 0.08f)
            quadraticTo(cx + w * 0.08f, cy - h * 0.08f, w * 0.92f, cy)
            quadraticTo(cx + w * 0.08f, cy + h * 0.08f, cx, h * 0.92f)
            quadraticTo(cx - w * 0.08f, cy + h * 0.08f, w * 0.08f, cy)
            quadraticTo(cx - w * 0.08f, cy - h * 0.08f, cx, h * 0.08f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(tintStart, tintEnd))
        )
    }
}

@Composable
fun BroadcastSignalIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.14f
        drawCircle(color = tint, radius = r, center = Offset(cx, cy))
        val stroke = Stroke(width = size.minDimension * 0.11f, cap = StrokeCap.Round)
        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - r * 2.3f, cy - r * 2.3f),
            size = androidx.compose.ui.geometry.Size(r * 4.6f, r * 4.6f),
            style = stroke
        )
        drawArc(
            color = tint,
            startAngle = 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - r * 2.3f, cy - r * 2.3f),
            size = androidx.compose.ui.geometry.Size(r * 4.6f, r * 4.6f),
            style = stroke
        )
    }
}

@Composable
fun VerifiedCheckBadge(size: Dp = 13.dp) {
    Icon(
        imageVector = Icons.Filled.CheckCircle,
        contentDescription = "Kênh đã xác minh",
        tint = Color(0xFFB3AAC9),
        modifier = Modifier.size(size)
    )
}

@Composable
fun AuroraTopHeader(
    activeAccount: AccountProfile?,
    incognitoMode: Boolean,
    unreadNotifications: Int,
    onLogoClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAiClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAccountClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: YouTube Red Play Icon + Bold White Wordmark
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onLogoClick)
                .padding(end = 6.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(21.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(AuroraColors.YouTubeRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "YouTube",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.6).sp
            )
        }

        // Right: Search + AI Sparkle + Bell (9+) + Avatar/Incognito
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSearchClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Tìm kiếm video YouTube",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAiClick),
                contentAlignment = Alignment.Center
            ) {
                AiSparkleStar(modifier = Modifier.size(22.dp))
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onNotificationsClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsNone,
                    contentDescription = "Thông báo",
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
                if (unreadNotifications > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 3.dp, end = 1.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AuroraColors.BadgeRed)
                            .border(1.5.dp, AuroraColors.DeepBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "9+",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 10.sp
                        )
                    }
                }
            }

            // Account Avatar / Incognito Indicator
            Box(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = if (incognitoMode) Color(0xFF94A3B8) else AuroraColors.LavenderPill.copy(alpha = 0.65f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onAccountClick),
                contentAlignment = Alignment.Center
            ) {
                if (incognitoMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1F1A32)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VisibilityOff,
                            contentDescription = "Đang ở chế độ ẩn danh",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    AuroraMediaImage(
                        url = activeAccount?.photoUrl.orEmpty(),
                        fallbackRes = R.drawable.art_avatar_user,
                        contentDescription = "Tài khoản YouTube",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun AuroraLeftNavRail(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(66.dp)
            .padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NavTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val textColor by animateColorAsState(
                targetValue = if (selected) Color.White else Color(0xFFC8C2DA),
                animationSpec = tween(200),
                label = "rail_text"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .then(
                        if (selected) {
                            Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(AuroraColors.RailActiveStart, AuroraColors.RailActiveEnd)
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val icon = when (tab) {
                        NavTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                        NavTab.SHORTS -> Icons.Filled.Whatshot
                        NavTab.SUBSCRIPTIONS -> if (selected) Icons.Filled.Subscriptions else Icons.Outlined.Subscriptions
                        NavTab.YOU -> if (selected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label.replace("\n", " "),
                        tint = textColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tab.label,
                        color = textColor,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun IncognitoStatusBanner(onTurnOff: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1F1838))
            .border(0.5.dp, Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector = Icons.Outlined.VisibilityOff,
                contentDescription = null,
                tint = AuroraColors.LavenderPill,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Bạn đang ở chế độ ẩn danh",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = "Tắt",
            color = AuroraColors.LavenderPill,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onTurnOff)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
