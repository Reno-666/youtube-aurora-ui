package com.reno666.youtubeaurora.data.auth

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.gson.JsonParser
import com.reno666.youtubeaurora.data.local.AccountDao
import com.reno666.youtubeaurora.data.local.AccountEntity
import com.reno666.youtubeaurora.data.local.AppPreferences
import com.reno666.youtubeaurora.data.local.KeystoreCryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

/**
 * Handles Google OAuth 2.0 PKCE (Chrome Custom Tabs), Android Credential Manager,
 * and multi-account YouTube profile switching backed by Android Keystore encryption.
 */
class GoogleAuthManager(
    private val context: Context,
    private val accountDao: AccountDao,
    private val preferences: AppPreferences,
    private val crypto: KeystoreCryptoManager,
    private val okHttpClient: OkHttpClient
) {
    companion object {
        const val REDIRECT_URI = "com.reno666.youtubeaurora://oauth2redirect"
        const val YOUTUBE_SCOPES =
            "openid email profile https://www.googleapis.com/auth/youtube.readonly https://www.googleapis.com/auth/youtube.force-ssl"
        private const val GOOGLE_AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth"
        private const val GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token"
        private const val GOOGLE_USERINFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo"

        fun generatePkceVerifier(): String {
            val bytes = ByteArray(32)
            SecureRandom().nextBytes(bytes)
            return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        }

        fun generatePkceChallenge(verifier: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
            return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        }
    }

    /**
     * Launch official Chrome Custom Tabs OAuth 2.0 PKCE flow for real Google/YouTube login.
     */
    suspend fun launchGoogleOAuthCustomTab(activity: Activity): Result<String> {
        val clientId = preferences.getOAuthClientId()
        if (clientId.isBlank()) {
            return Result.failure(
                IllegalStateException("Chưa cấu hình Google OAuth Client ID trong Cài đặt tài khoản.")
            )
        }

        val verifier = generatePkceVerifier()
        val challenge = generatePkceChallenge(verifier)
        preferences.savePkceVerifier(verifier)

        val authUri = Uri.parse(GOOGLE_AUTH_URL).buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", YOUTUBE_SCOPES)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("access_type", "offline")
            .appendQueryParameter("prompt", "select_account consent")
            .build()

        return runCatching {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabsIntent.launchUrl(activity, authUri)
            "Đang mở trang đăng nhập Google an toàn..."
        }
    }

    /**
     * Attempt passwordless Android Credential Manager Google Sign-In when Web Client ID is configured.
     */
    suspend fun signInWithCredentialManager(activity: Activity): Result<AccountEntity> {
        val webClientId = preferences.getOAuthClientId()
        if (webClientId.isBlank()) {
            return Result.failure(IllegalStateException("Chưa cấu hình Google Client ID."))
        }
        return runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val cred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val email = cred.id
            val displayName = cred.displayName ?: email.substringBefore("@")
            val handle = "@" + email.substringBefore("@").lowercase().replace(Regex("[^a-z0-9._]"), "")
            val entity = AccountEntity(
                id = "google_${email.lowercase()}",
                displayName = displayName,
                handle = handle,
                email = email,
                photoUrl = cred.profilePictureUri?.toString().orEmpty(),
                isGoogleOAuth = true,
                isActive = true
            )
            accountDao.clearActiveFlags()
            accountDao.upsert(entity)
            preferences.setIncognito(false)
            entity
        }
    }

    /**
     * Exchange OAuth 2.0 authorization code from com.reno666.youtubeaurora://oauth2redirect
     * and store encrypted tokens + Google user profile in Room DB.
     */
    suspend fun handleOAuthRedirect(uri: Uri): Result<AccountEntity> = withContext(Dispatchers.IO) {
        val error = uri.getQueryParameter("error")
        if (!error.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Đăng nhập Google bị hủy: $error"))
        }
        val code = uri.getQueryParameter("code")
            ?: return@withContext Result.failure(IllegalStateException("Không nhận được mã xác thực từ Google."))

        val clientId = preferences.getOAuthClientId()
        val verifier = preferences.consumePkceVerifier()
        if (clientId.isBlank() || verifier.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Phiên xác thực PKCE đã hết hạn, vui lòng thử lại."))
        }

        runCatching {
            val formBody = FormBody.Builder()
                .add("client_id", clientId)
                .add("code", code)
                .add("code_verifier", verifier)
                .add("grant_type", "authorization_code")
                .add("redirect_uri", REDIRECT_URI)
                .build()

            val tokenReq = Request.Builder()
                .url(GOOGLE_TOKEN_URL)
                .post(formBody)
                .build()

            val tokenJson = okHttpClient.newCall(tokenReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Đổi token Google thất bại (HTTP ${resp.code})")
                }
                JsonParser.parseString(body).asJsonObject
            }

            val accessToken = tokenJson.get("access_token")?.asString.orEmpty()
            val refreshToken = tokenJson.get("refresh_token")?.asString.orEmpty()
            val expiresInSec = tokenJson.get("expires_in")?.asLong ?: 3600L

            val userReq = Request.Builder()
                .url(GOOGLE_USERINFO_URL)
                .header("Authorization", "Bearer $accessToken")
                .build()

            val userJson = okHttpClient.newCall(userReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("Không lấy được hồ sơ Google")
                JsonParser.parseString(body).asJsonObject
            }

            val email = userJson.get("email")?.asString ?: "user@gmail.com"
            val name = userJson.get("name")?.asString ?: email.substringBefore("@")
            val picture = userJson.get("picture")?.asString.orEmpty()
            val handle = "@" + email.substringBefore("@").lowercase().replace(Regex("[^a-z0-9._]"), "")

            val entity = AccountEntity(
                id = "google_${email.lowercase()}",
                displayName = name,
                handle = handle,
                email = email,
                photoUrl = picture,
                isGoogleOAuth = true,
                encryptedAccessToken = crypto.encrypt(accessToken),
                encryptedRefreshToken = crypto.encrypt(refreshToken),
                tokenExpiryMs = System.currentTimeMillis() + expiresInSec * 1000L,
                isActive = true
            )
            accountDao.clearActiveFlags()
            accountDao.upsert(entity)
            preferences.setIncognito(false)
            entity
        }
    }

    /**
     * Sign in with a local YouTube account profile immediately (no Google Cloud OAuth setup required)
     * so users can maintain separate Watch History, Likes, Watch Later, Playlists & Subscriptions.
     */
    suspend fun signInLocalProfile(displayName: String, email: String): AccountEntity {
        val cleanName = displayName.trim().ifBlank { "Người dùng YouTube" }
        val cleanEmail = email.trim().ifBlank {
            "${cleanName.lowercase().replace(Regex("[^a-z0-9]"), "")}@gmail.com"
        }
        val handle = "@" + cleanEmail.substringBefore("@").lowercase().replace(Regex("[^a-z0-9._]"), "")
        val id = "local_${cleanEmail.lowercase()}_${UUID.randomUUID().toString().take(6)}"
        val entity = AccountEntity(
            id = id,
            displayName = cleanName,
            handle = handle,
            email = cleanEmail,
            photoUrl = "",
            isGoogleOAuth = false,
            isActive = true
        )
        accountDao.clearActiveFlags()
        accountDao.upsert(entity)
        preferences.setIncognito(false)
        return entity
    }

    suspend fun switchAccount(accountId: String) {
        accountDao.clearActiveFlags()
        accountDao.markActive(accountId)
        preferences.setIncognito(false)
    }

    suspend fun signOutActive() {
        accountDao.clearActiveFlags()
    }

    suspend fun removeAccount(accountId: String) {
        accountDao.deleteAccount(accountId)
    }

    suspend fun getDecryptedActiveAccessToken(): String? {
        val active = accountDao.getActiveAccount() ?: return null
        if (!active.isGoogleOAuth || active.encryptedAccessToken.isBlank()) return null
        return crypto.decrypt(active.encryptedAccessToken).ifBlank { null }
    }

    /**
     * Compute this installed APK's real SHA-1 certificate fingerprint to assist Google Cloud OAuth setup.
     */
    fun getAppSigningSha1(): String {
        return runCatching {
            val pm = context.packageManager
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                info.signingInfo?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
            }
            val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return "Chưa xác định"
            val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
            digest.joinToString(":") { "%02X".format(it) }
        }.getOrDefault("Chưa xác định")
    }
}
