package com.reno666.youtubeaurora.player

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class IFramePlayerStatus(
    val ready: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentTimeSec: Long = 0L,
    val durationSec: Long = 0L,
    val errorCode: Int? = null
)

class YouTubeJsBridge(
    private val onReady: () -> Unit,
    private val onState: (Int) -> Unit,
    private val onTime: (Double, Double) -> Unit,
    private val onError: (Int) -> Unit
) {
    @JavascriptInterface
    fun onPlayerReady() {
        onReady()
    }

    @JavascriptInterface
    fun onPlayerStateChange(state: Int) {
        onState(state)
    }

    @JavascriptInterface
    fun onTimeUpdate(current: Double, duration: Double) {
        onTime(current, duration)
    }

    @JavascriptInterface
    fun onPlayerError(code: Int) {
        onError(code)
    }
}

/**
 * Persistent Official YouTube IFrame Player wrapper inside a single reusable Android WebView
 * so playback continues without interruption when minimizing into the sticky Mini-Player or PiP.
 */
class YouTubeIFrameController(context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _status = MutableStateFlow(IFramePlayerStatus())
    val status: StateFlow<IFramePlayerStatus> = _status.asStateFlow()

    private var pendingVideoId: String? = null
    private var pendingStartSec: Long = 0L
    private var activeVideoId: String? = null
    private var isPlayerInitialized = false

    val webView: WebView = createWebView(context.applicationContext)

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView(appContext: Context): WebView {
        return WebView(appContext).apply {
            setBackgroundColor(Color.parseColor("#090712"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadsImagesAutomatically = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                userAgentString =
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            }

            webChromeClient = object : WebChromeClient() {
                override fun getDefaultVideoPoster(): android.graphics.Bitmap? {
                    return android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888)
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val host = request?.url?.host.orEmpty()
                    return !(host.contains("youtube.com") || host.contains("youtube-nocookie.com") || host.contains("googlevideo.com") || host.contains("ytimg.com"))
                }
            }

            addJavascriptInterface(
                YouTubeJsBridge(
                    onReady = {
                        isPlayerInitialized = true
                        _status.value = _status.value.copy(ready = true, errorCode = null)
                        val pending = pendingVideoId
                        if (pending != null) {
                            loadVideo(pending, pendingStartSec)
                        }
                    },
                    onState = { state ->
                        // YouTube IFrame states: -1 unstarted, 0 ended, 1 playing, 2 paused, 3 buffering, 5 cued
                        _status.value = _status.value.copy(
                            isPlaying = state == 1,
                            isBuffering = state == 3 || state == -1,
                            errorCode = if (state == 1) null else _status.value.errorCode
                        )
                    },
                    onTime = { current, duration ->
                        _status.value = _status.value.copy(
                            currentTimeSec = current.toLong().coerceAtLeast(0L),
                            durationSec = duration.toLong().coerceAtLeast(0L)
                        )
                    },
                    onError = { code ->
                        _status.value = _status.value.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorCode = code
                        )
                    }
                ),
                "AndroidBridge"
            )
            loadDataWithBaseURL(
                "https://www.youtube.com",
                buildPlayerHtml(),
                "text/html",
                "utf-8",
                null
            )
        }
    }

    fun detachFromParent() {
        mainHandler.post {
            (webView.parent as? ViewGroup)?.removeView(webView)
        }
    }

    fun loadVideo(videoId: String, startSeconds: Long = 0L) {
        if (videoId.isBlank()) return
        pendingVideoId = videoId
        pendingStartSec = startSeconds
        activeVideoId = videoId
        _status.value = _status.value.copy(
            isBuffering = true,
            errorCode = null,
            currentTimeSec = startSeconds
        )
        if (!isPlayerInitialized) return
        val safeId = videoId.replace(Regex("[^a-zA-Z0-9_-]"), "")
        evalJs("if (window.loadYtVideo) { window.loadYtVideo('$safeId', $startSeconds); }")
    }

    fun play() {
        evalJs("if (window.ytPlay) { window.ytPlay(); }")
    }

    fun pause() {
        evalJs("if (window.ytPause) { window.ytPause(); }")
    }

    fun stop() {
        activeVideoId = null
        pendingVideoId = null
        evalJs("if (window.ytStop) { window.ytStop(); }")
        _status.value = _status.value.copy(isPlaying = false, isBuffering = false, currentTimeSec = 0L)
    }

    fun seekTo(seconds: Long) {
        val target = seconds.coerceAtLeast(0L)
        evalJs("if (window.ytSeekTo) { window.ytSeekTo($target); }")
    }

    fun seekBy(deltaSeconds: Long) {
        val next = (_status.value.currentTimeSec + deltaSeconds).coerceAtLeast(0L)
        seekTo(next)
    }

    fun setPlaybackRate(rate: Float) {
        evalJs("if (window.ytSetRate) { window.ytSetRate($rate); }")
    }

    fun onPauseActivity(keepAudioIfBackground: Boolean) {
        if (!keepAudioIfBackground) {
            pause()
        }
    }

    fun release() {
        mainHandler.post {
            detachFromParent()
            webView.destroy()
        }
    }

    private fun evalJs(script: String) {
        mainHandler.post {
            webView.evaluateJavascript(script, null)
        }
    }

    private fun buildPlayerHtml(): String = """
        <!DOCTYPE html>
        <html lang="vi">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <style>
            html, body, #player {
              margin: 0; padding: 0; width: 100%; height: 100%;
              background: #090712; overflow: hidden;
            }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var player = null;
            var timer = null;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                width: '100%',
                height: '100%',
                playerVars: {
                  autoplay: 1,
                  playsinline: 1,
                  rel: 0,
                  modestbranding: 1,
                  fs: 1,
                  hl: 'vi',
                  cc_load_policy: 0,
                  origin: 'https://www.youtube.com'
                },
                events: {
                  onReady: function() {
                    if (window.AndroidBridge) AndroidBridge.onPlayerReady();
                    if (!timer) {
                      timer = setInterval(function() {
                        try {
                          if (player && typeof player.getCurrentTime === 'function') {
                            var cur = player.getCurrentTime() || 0;
                            var dur = player.getDuration() || 0;
                            AndroidBridge.onTimeUpdate(cur, dur);
                          }
                        } catch (e) {}
                      }, 800);
                    }
                  },
                  onStateChange: function(e) {
                    if (window.AndroidBridge) AndroidBridge.onPlayerStateChange(e.data);
                  },
                  onError: function(e) {
                    if (window.AndroidBridge) AndroidBridge.onPlayerError(e.data);
                  }
                }
              });
            }
            window.loadYtVideo = function(videoId, startSec) {
              if (!player || typeof player.loadVideoById !== 'function') return;
              player.loadVideoById({ videoId: videoId, startSeconds: startSec || 0 });
            };
            window.ytPlay = function() {
              if (player && typeof player.playVideo === 'function') player.playVideo();
            };
            window.ytPause = function() {
              if (player && typeof player.pauseVideo === 'function') player.pauseVideo();
            };
            window.ytStop = function() {
              if (player && typeof player.stopVideo === 'function') player.stopVideo();
            };
            window.ytSeekTo = function(sec) {
              if (player && typeof player.seekTo === 'function') player.seekTo(sec, true);
            };
            window.ytSetRate = function(rate) {
              if (player && typeof player.setPlaybackRate === 'function') player.setPlaybackRate(rate);
            };
          </script>
        </body>
        </html>
    """.trimIndent()
}
