package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GameRecord
import com.example.data.model.GameStat
import com.example.data.model.GeneratedArt
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
  fun getUserProfile(id: String = "local_user"): Flow<UserProfile?>

  @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
  suspend fun getUserProfileOnce(id: String = "local_user"): UserProfile?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdateProfile(profile: UserProfile)

  @Query("UPDATE user_profiles SET avatarId = :avatarId WHERE id = :id")
  suspend fun updateAvatar(avatarId: Int, id: String = "local_user")

  @Query("UPDATE user_profiles SET player2AvatarId = :avatarId WHERE id = :id")
  suspend fun updatePlayer2Avatar(avatarId: Int, id: String = "local_user")

  @Query("UPDATE user_profiles SET isLoggedIn = 0 WHERE id = :id")
  suspend fun signOut(id: String = "local_user")
}

@Dao
interface GameRecordDao {
  @Query("SELECT * FROM game_records ORDER BY timestamp DESC LIMIT 50")
  fun getRecentRecords(): Flow<List<GameRecord>>

  @Query("SELECT * FROM game_records WHERE gameId = :gameId ORDER BY timestamp DESC")
  fun getRecordsForGame(gameId: String): Flow<List<GameRecord>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRecord(record: GameRecord): Long

  @Query("DELETE FROM game_records")
  suspend fun deleteAllRecords()
}

@Dao
interface GameStatDao {
  @Query("SELECT * FROM game_stats")
  fun getAllStats(): Flow<List<GameStat>>

  @Query("SELECT * FROM game_stats WHERE gameId = :gameId LIMIT 1")
  suspend fun getStatForGame(gameId: String): GameStat?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdateStat(stat: GameStat)

  @Query("DELETE FROM game_stats")
  suspend fun deleteAllStats()
}

@Dao
interface GeneratedArtDao {
  @Query("SELECT * FROM generated_art ORDER BY createdAt DESC")
  fun getAllArt(): Flow<List<GeneratedArt>>

  @Query("SELECT * FROM generated_art WHERE type = :type ORDER BY createdAt DESC")
  fun getArtByType(type: String): Flow<List<GeneratedArt>>

  @Query("SELECT * FROM generated_art WHERE targetGameId = :gameId ORDER BY createdAt DESC LIMIT 1")
  fun getCoverForGame(gameId: String): Flow<GeneratedArt?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertArt(art: GeneratedArt): Long

  @Query("DELETE FROM generated_art WHERE id = :id")
  suspend fun deleteArt(id: Long)
}
