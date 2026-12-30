package com.reno666.youtubeaurora

import android.app.Application
import com.reno666.youtubeaurora.data.auth.GoogleAuthManager
import com.reno666.youtubeaurora.data.local.AppPreferences
import com.reno666.youtubeaurora.data.local.AuroraDatabase
import com.reno666.youtubeaurora.data.local.KeystoreCryptoManager
import com.reno666.youtubeaurora.data.remote.YouTubeRepository
import com.reno666.youtubeaurora.player.DualEnginePlayerManager
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AuroraContainer(app: Application) {
    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val cryptoManager = KeystoreCryptoManager()
    val database: AuroraDatabase = AuroraDatabase.getInstance(app)
    val preferences = AppPreferences(app, cryptoManager)
    val authManager = GoogleAuthManager(
        context = app,
        accountDao = database.accountDao(),
        preferences = preferences,
        crypto = cryptoManager,
        okHttpClient = okHttpClient
    )
    val repository = YouTubeRepository(
        okHttpClient = okHttpClient,
        preferences = preferences,
        authManager = authManager
    )
    val playerManager = DualEnginePlayerManager(app)
}

class AuroraApplication : Application() {
    lateinit var container: AuroraContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AuroraContainer(this)
    }
}
