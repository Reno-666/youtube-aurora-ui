package com.reno666.youtubeaurora.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.reno666.youtubeaurora.model.PlayerEngineMode
import com.reno666.youtubeaurora.model.VideoItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerUiState(
    val currentVideo: VideoItem? = null,
    val isExpanded: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionSeconds: Long = 0L,
    val durationSeconds: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val engineMode: PlayerEngineMode = PlayerEngineMode.YOUTUBE_IFRAME,
    val errorMessage: String? = null,
    val isInPipMode: Boolean = false
)

/**
 * Unified Dual-Engine Player Manager:
 * - Uses Official YouTube IFrame Player for YouTube video IDs.
 * - Uses Android Media3 ExoPlayer via AuroraPlaybackService (MediaSessionService) for HLS/DASH/MP4
 *   open streams with full background playback and lock-screen controls.
 */
class DualEnginePlayerManager(
    private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val youtubeController = YouTubeIFrameController(context)

    private var mediaController: MediaController? = null
    private var pendingMedia3Video: Pair<VideoItem, Long>? = null

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    init {
        connectMedia3Service()

        // Observe YouTube IFrame status whenever YouTube engine is active
        scope.launch {
            youtubeController.status.collect { yt ->
                val cur = _state.value
                if (cur.currentVideo != null && cur.engineMode == PlayerEngineMode.YOUTUBE_IFRAME) {
                    val errorText = when (yt.errorCode) {
                        2 -> "Mã video YouTube không hợp lệ."
                        5 -> "Trình phát HTML5 gặp sự cố tải video."
                        100 -> "Video không tồn tại hoặc đã bị ẩn."
                        101, 150, 153 -> "Chủ kênh hạn chế phát nhúng — bấm 'Mở trên YouTube' hoặc chọn video khác."
                        null -> null
                        else -> "Lỗi phát YouTube (mã ${yt.errorCode})."
                    }
                    _state.update {
                        it.copy(
                            isPlaying = yt.isPlaying,
                            isBuffering = yt.isBuffering,
                            positionSeconds = yt.currentTimeSec,
                            durationSeconds = if (yt.durationSec > 0) yt.durationSec else (it.currentVideo?.durationSeconds ?: 0L),
                            errorMessage = errorText
                        )
                    }
                }
            }
        }

        // Poll Media3 position while Media3 engine is active
        scope.launch {
            while (true) {
                delay(700L)
                val mc = mediaController
                val cur = _state.value
                if (mc != null && cur.currentVideo != null && cur.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
                    val posSec = (mc.currentPosition / 1000L).coerceAtLeast(0L)
                    val durSec = if (mc.duration > 0L) mc.duration / 1000L else cur.durationSeconds
                    _state.update {
                        it.copy(
                            positionSeconds = posSec,
                            durationSeconds = durSec,
                            isPlaying = mc.isPlaying,
                            isBuffering = mc.playbackState == Player.STATE_BUFFERING
                        )
                    }
                }
            }
        }
    }

    private fun connectMedia3Service() {
        val token = SessionToken(context, ComponentName(context, AuroraPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            runCatching {
                val controller = future.get()
                mediaController = controller
                controller.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (_state.value.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
                            _state.update { it.copy(isPlaying = isPlaying) }
                        }
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (_state.value.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
                            _state.update {
                                it.copy(isBuffering = playbackState == Player.STATE_BUFFERING)
                            }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        if (_state.value.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
                            _state.update {
                                it.copy(
                                    isPlaying = false,
                                    isBuffering = false,
                                    errorMessage = "Lỗi Media3 ExoPlayer: ${error.localizedMessage ?: "Không thể tải luồng"}"
                                )
                            }
                        }
                    }
                })
                pendingMedia3Video?.let { (v, start) ->
                    pendingMedia3Video = null
                    playMedia3Internal(controller, v, start)
                }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun getActiveMedia3Player(): Player? = mediaController

    fun playVideo(video: VideoItem, startSeconds: Long = 0L, expand: Boolean = true) {
        val engine = video.engineMode
        _state.update {
            it.copy(
                currentVideo = video,
                isExpanded = expand,
                isPlaying = true,
                isBuffering = true,
                positionSeconds = startSeconds,
                durationSeconds = video.durationSeconds,
                engineMode = engine,
                errorMessage = null
            )
        }

        if (engine == PlayerEngineMode.MEDIA3_EXOPLAYER) {
            youtubeController.pause()
            val mc = mediaController
            if (mc != null) {
                playMedia3Internal(mc, video, startSeconds)
            } else {
                pendingMedia3Video = video to startSeconds
            }
        } else {
            mediaController?.pause()
            youtubeController.loadVideo(video.id, startSeconds)
        }
    }

    private fun playMedia3Internal(mc: MediaController, video: VideoItem, startSeconds: Long) {
        val streamUrl = video.directStreamUrl ?: return
        val metadata = MediaMetadata.Builder()
            .setTitle(video.title)
            .setArtist(video.channelName)
            .apply {
                if (video.resolvedThumbnailUrl.isNotBlank()) {
                    setArtworkUri(Uri.parse(video.resolvedThumbnailUrl))
                }
            }
            .build()
        val mediaItem = MediaItem.Builder()
            .setUri(streamUrl)
            .setMediaMetadata(metadata)
            .build()
        mc.setMediaItem(mediaItem)
        mc.prepare()
        if (startSeconds > 0L) {
            mc.seekTo(startSeconds * 1000L)
        }
        mc.setPlaybackSpeed(_state.value.playbackSpeed)
        mc.playWhenReady = true
    }

    fun seedMiniPlayerIfEmpty(video: VideoItem) {
        if (_state.value.currentVideo == null) {
            _state.update {
                it.copy(
                    currentVideo = video,
                    isExpanded = false,
                    isPlaying = false,
                    positionSeconds = 78L,
                    durationSeconds = video.durationSeconds.coerceAtLeast(228L),
                    engineMode = video.engineMode
                )
            }
        }
    }

    fun togglePlayPause() {
        val cur = _state.value
        val video = cur.currentVideo ?: return
        if (cur.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
            val mc = mediaController ?: return
            if (mc.isPlaying) {
                mc.pause()
            } else {
                if (mc.mediaItemCount == 0) {
                    playMedia3Internal(mc, video, cur.positionSeconds)
                } else {
                    mc.play()
                }
            }
        } else {
            if (!youtubeController.status.value.ready || cur.positionSeconds == 78L && !cur.isPlaying && cur.durationSeconds == video.durationSeconds) {
                // First tap on seeded mini-player loads real YouTube playback cleanly
                youtubeController.loadVideo(video.id, 0L)
                _state.update { it.copy(isPlaying = true) }
            } else if (cur.isPlaying) {
                youtubeController.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                youtubeController.play()
                _state.update { it.copy(isPlaying = true) }
            }
        }
    }

    fun seekTo(seconds: Long) {
        val target = seconds.coerceAtLeast(0L)
        _state.update { it.copy(positionSeconds = target) }
        if (_state.value.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
            mediaController?.seekTo(target * 1000L)
        } else {
            youtubeController.seekTo(target)
        }
    }

    fun seekBy(deltaSeconds: Long) {
        val target = (_state.value.positionSeconds + deltaSeconds).coerceAtLeast(0L)
        seekTo(target)
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        if (_state.value.engineMode == PlayerEngineMode.MEDIA3_EXOPLAYER) {
            mediaController?.setPlaybackSpeed(speed)
        } else {
            youtubeController.setPlaybackRate(speed)
        }
    }

    fun expandPlayer() {
        val cur = _state.value
        val video = cur.currentVideo ?: return
        _state.update { it.copy(isExpanded = true) }
        if (cur.engineMode == PlayerEngineMode.YOUTUBE_IFRAME && !cur.isPlaying) {
            youtubeController.loadVideo(video.id, cur.positionSeconds.takeIf { it > 0 && it != 78L } ?: 0L)
        }
    }

    fun minimizePlayer() {
        _state.update { it.copy(isExpanded = false) }
    }

    fun closePlayer() {
        youtubeController.stop()
        mediaController?.stop()
        mediaController?.clearMediaItems()
        _state.update {
            PlayerUiState(playbackSpeed = it.playbackSpeed)
        }
    }

    fun setPipMode(inPip: Boolean) {
        _state.update { it.copy(isInPipMode = inPip, isExpanded = if (inPip) true else it.isExpanded) }
    }
}
