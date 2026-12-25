package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
  @PrimaryKey val id: String = "local_user",
  val displayName: String = "Player 1",
  val email: String = "guest@tpworld.local",
  val photoUrl: String? = null,
  val avatarId: Int = 0,
  val player2AvatarId: Int = 1,
  val isLoggedIn: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val lastLoginAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_records")
data class GameRecord(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val gameId: String,
  val gameName: String,
  val mode: String, // "PASS_AND_PLAY" or "VS_BOT"
  val difficulty: String? = null, // "EASY", "MEDIUM", "HARD"
  val player1Name: String,
  val player2Name: String,
  val winner: String, // player1, player2, or "DRAW"
  val roundsOrScore: String,
  val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_stats")
data class GameStat(
  @PrimaryKey val gameId: String,
  val gameTitle: String,
  // Single Player (vs Bot)
  val vsBotWins: Int = 0,
  val vsBotLosses: Int = 0,
  val vsBotDraws: Int = 0,
  // Two Player (Pass & Play)
  val pvpP1Wins: Int = 0,
  val pvpP2Wins: Int = 0,
  val pvpDraws: Int = 0,
  // High Scores / Best Records
  val bestScoreText: String? = null, // e.g., "4 rungs", "3 guesses", "Pulled 5 knots"
  val bestScoreNumeric: Int = 0,
  val lastPlayed: Long = System.currentTimeMillis()
) {
  val totalVsBotMatches: Int get() = vsBotWins + vsBotLosses + vsBotDraws
  val totalPvpMatches: Int get() = pvpP1Wins + pvpP2Wins + pvpDraws
  val totalMatches: Int get() = totalVsBotMatches + totalPvpMatches
  val totalWins: Int get() = vsBotWins + pvpP1Wins
}

@Entity(tableName = "generated_art")
data class GeneratedArt(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val type: String, // "GAME_COVER", "AVATAR", "WAX_SEAL"
  val targetGameId: String? = null, // e.g. "chariot_race", "arcade_racer" if type == "GAME_COVER"
  val title: String,
  val prompt: String,
  val styleName: String,
  val localFilePath: String,
  val createdAt: Long = System.currentTimeMillis()
)
