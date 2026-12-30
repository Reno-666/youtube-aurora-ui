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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reno666.youtubeaurora.data.local.SearchHistoryEntity
import com.reno666.youtubeaurora.model.VideoItem
import com.reno666.youtubeaurora.ui.theme.AuroraColors

@Composable
fun SearchScreen(
    query: String,
    filter: String,
    suggestions: List<String>,
    history: List<SearchHistoryEntity>,
    results: List<VideoItem>,
    isSearching: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmit: (String, String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onBack: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onSaveWatchLater: (VideoItem) -> Unit,
    onShareVideo: (VideoItem) -> Unit
) {
    val filters = listOf(
        "all" to "Tất cả",
        "video" to "Video",
        "shorts" to "Shorts",
        "live" to "Trực tiếp"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Glass Search Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1A1330))
                    .border(1.dp, AuroraColors.LavenderPill.copy(alpha = 0.3f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                    cursorBrush = SolidColor(AuroraColors.LavenderPill),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit(query, filter) }),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Tìm YouTube hoặc dán link video...",
                                    color = AuroraColors.TextMuted,
                                    fontSize = 13.sp
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Xóa từ khóa",
                        tint = AuroraColors.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onQueryChange("") }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Tìm kiếm",
                    tint = AuroraColors.LavenderPill,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onSubmit(query, filter) }
                )
            }
        }

        // Filter Chips
        LazyRow(
            modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { (key, label) ->
                val selected = filter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) AuroraColors.ChipActiveMid else Color.White.copy(alpha = 0.06f))
                        .border(1.dp, if (selected) Color.White.copy(alpha = 0.25f) else AuroraColors.GlassBorder, RoundedCornerShape(50))
                        .clickable {
                            if (query.isNotBlank()) onSubmit(query, key)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        if (isSearching) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = AuroraColors.LavenderPill)
                    Text("Đang tìm trên YouTube...", color = AuroraColors.TextSecondary, fontSize = 13.sp)
                }
            }
        } else if (suggestions.isNotEmpty()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(suggestions) { sug ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSubmit(sug, filter) }
                            .padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = AuroraColors.TextSecondary, modifier = Modifier.size(18.dp))
                        Text(sug, color = Color.White, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                        Icon(
                            Icons.Filled.NorthWest,
                            contentDescription = "Điền từ khóa",
                            tint = AuroraColors.TextMuted,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onQueryChange(sug) }
                        )
                    }
                }
            }
        } else if (results.isNotEmpty()) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { "sr_${it.id}" }) { video ->
                    FullWidthYouTubeVideoCard(
                        video = video,
                        onClick = { onPlayVideo(video) },
                        onSaveWatchLater = { onSaveWatchLater(video) },
                        onShare = { onShareVideo(video) }
                    )
                }
            }
        } else {
            // Search History + Quick Trending Keywords
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (history.isNotEmpty()) {
                    item {
                        Text(
                            text = "Tìm kiếm gần đây",
                            color = AuroraColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(history, key = { it.query }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSubmit(item.query, filter) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = AuroraColors.TextMuted, modifier = Modifier.size(18.dp))
                            Text(item.query, color = Color.White, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Xóa",
                                tint = AuroraColors.TextMuted,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onDeleteHistory(item.query) }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Gợi ý phổ biến trên YouTube Việt Nam",
                        color = AuroraColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                val hotQueries = listOf(
                    "lofi hip hop radio chill beats",
                    "Minecraft sinh tồn 1.21 tiếng Việt",
                    "Genshin Impact Natlan Trailer",
                    "Nhạc Anime AMV hay nhất",
                    "Sơn Tùng M-TP MV mới nhất",
                    "Trực tiếp âm nhạc chill đêm khuya"
                )
                items(hotQueries) { q ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .clickable { onSubmit(q, filter) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = AuroraColors.LavenderPill, modifier = Modifier.size(17.dp))
                        Text(q, color = Color(0xFFE7E2F4), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
