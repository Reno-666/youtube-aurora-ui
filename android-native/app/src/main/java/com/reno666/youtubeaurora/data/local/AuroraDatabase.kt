package com.reno666.youtubeaurora.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val handle: String,
    val email: String,
    val photoUrl: String = "",
    val isGoogleOAuth: Boolean = false,
    val encryptedAccessToken: String = "",
    val encryptedRefreshToken: String = "",
    val tokenExpiryMs: Long = 0L,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history", primaryKeys = ["accountId", "videoId"])
data class WatchHistoryEntity(
    val accountId: String,
    val videoId: String,
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val durationText: String,
    val durationSeconds: Long,
    val resumePositionSeconds: Long,
    val watchedDeltaSeconds: Long,
    val directStreamUrl: String? = null,
    val isShort: Boolean = false,
    val isLive: Boolean = false,
    val watchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_videos", primaryKeys = ["accountId", "videoId", "bucket"])
data class SavedVideoEntity(
    val accountId: String,
    val videoId: String,
    val bucket: String, // "LIKED", "WATCH_LATER", "REMINDER"
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val durationText: String,
    val viewCountText: String,
    val publishedText: String,
    val directStreamUrl: String? = null,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subscriptions", primaryKeys = ["accountId", "channelName"])
data class SubscriptionEntity(
    val accountId: String,
    val channelName: String,
    val channelId: String = "",
    val avatarUrl: String = "",
    val verified: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val subscribedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history", primaryKeys = ["accountId", "query"])
data class SearchHistoryEntity(
    val accountId: String,
    val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val accountId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_items", primaryKeys = ["playlistId", "videoId"])
data class PlaylistItemEntity(
    val playlistId: Long,
    val videoId: String,
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val durationText: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY isActive DESC, createdAt DESC")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE isActive = 1 LIMIT 1")
    fun observeActiveAccount(): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveAccount(): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity)

    @Query("UPDATE accounts SET isActive = 0")
    suspend fun clearActiveFlags()

    @Query("UPDATE accounts SET isActive = 1 WHERE id = :accountId")
    suspend fun markActive(accountId: String)

    @Query("DELETE FROM accounts WHERE id = :accountId")
    suspend fun deleteAccount(accountId: String)
}

@Dao
interface LibraryDao {
    @Query("SELECT * FROM watch_history WHERE accountId = :accountId ORDER BY watchedAt DESC LIMIT 80")
    fun observeHistory(accountId: String): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE accountId = :accountId AND videoId = :videoId LIMIT 1")
    suspend fun getHistoryItem(accountId: String, videoId: String): WatchHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(item: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE accountId = :accountId")
    suspend fun clearHistory(accountId: String)

    @Query("SELECT * FROM saved_videos WHERE accountId = :accountId AND bucket = :bucket ORDER BY savedAt DESC")
    fun observeSavedByBucket(accountId: String, bucket: String): Flow<List<SavedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSaved(item: SavedVideoEntity)

    @Query("DELETE FROM saved_videos WHERE accountId = :accountId AND videoId = :videoId AND bucket = :bucket")
    suspend fun deleteSaved(accountId: String, videoId: String, bucket: String)

    @Query("SELECT * FROM subscriptions WHERE accountId = :accountId ORDER BY subscribedAt DESC")
    fun observeSubscriptions(accountId: String): Flow<List<SubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubscription(item: SubscriptionEntity)

    @Query("DELETE FROM subscriptions WHERE accountId = :accountId AND channelName = :channelName")
    suspend fun deleteSubscription(accountId: String, channelName: String)

    @Query("SELECT * FROM search_history WHERE accountId = :accountId ORDER BY searchedAt DESC LIMIT 15")
    fun observeSearchHistory(accountId: String): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearch(item: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE accountId = :accountId")
    suspend fun clearSearchHistory(accountId: String)

    @Query("DELETE FROM search_history WHERE accountId = :accountId AND query = :query")
    suspend fun deleteSearchQuery(accountId: String, query: String)

    @Query("SELECT * FROM playlists WHERE accountId = :accountId ORDER BY createdAt DESC")
    fun observePlaylists(accountId: String): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylistItem(item: PlaylistItemEntity)

    @Query("SELECT * FROM playlist_items WHERE playlistId = :playlistId ORDER BY addedAt DESC")
    fun observePlaylistItems(playlistId: Long): Flow<List<PlaylistItemEntity>>

    @Query("SELECT COUNT(*) FROM playlist_items WHERE playlistId = :playlistId")
    suspend fun countPlaylistItems(playlistId: Long): Int
}

@Database(
    entities = [
        AccountEntity::class,
        WatchHistoryEntity::class,
        SavedVideoEntity::class,
        SubscriptionEntity::class,
        SearchHistoryEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AuroraDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun libraryDao(): LibraryDao

    companion object {
        @Volatile
        private var INSTANCE: AuroraDatabase? = null

        fun getInstance(context: Context): AuroraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AuroraDatabase::class.java,
                    "youtube_aurora_v2.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
