package com.example.data.repository

import com.example.data.db.AppDatabase
import com.example.data.model.GameRecord
import com.example.data.model.GameStat
import com.example.data.model.GeneratedArt
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

class TPWorldRepository(private val db: AppDatabase) {

  val userProfile: Flow<UserProfile?> = db.userDao().getUserProfile()
  val allStats: Flow<List<GameStat>> = db.gameStatDao().getAllStats()
  val recentRecords: Flow<List<GameRecord>> = db.gameRecordDao().getRecentRecords()
  val allGeneratedArt: Flow<List<GeneratedArt>> = db.generatedArtDao().getAllArt()

  fun getArtByType(type: String): Flow<List<GeneratedArt>> = db.generatedArtDao().getArtByType(type)
  fun getCoverForGame(gameId: String): Flow<GeneratedArt?> = db.generatedArtDao().getCoverForGame(gameId)

  suspend fun saveGeneratedArt(art: GeneratedArt): Long = db.generatedArtDao().insertArt(art)
  suspend fun deleteGeneratedArt(id: Long) = db.generatedArtDao().deleteArt(id)

  suspend fun updateCustomAvatarPhoto(path: String?) {
    val existing = db.userDao().getUserProfileOnce()
    if (existing != null) {
      db.userDao().insertOrUpdateProfile(existing.copy(photoUrl = path))
    }
  }

  suspend fun getProfileOnce(): UserProfile? = db.userDao().getUserProfileOnce()

  suspend fun saveProfile(
    displayName: String,
    email: String,
    photoUrl: String? = null,
    avatarId: Int = 0,
    player2AvatarId: Int = 1,
    isLoggedIn: Boolean = true
  ) {
    val existing = db.userDao().getUserProfileOnce()
    val updated = (existing ?: UserProfile()).copy(
      displayName = displayName.ifBlank { "Player 1" },
      email = email.ifBlank { "guest@tpworld.local" },
      photoUrl = photoUrl,
      avatarId = avatarId,
      player2AvatarId = player2AvatarId,
      isLoggedIn = isLoggedIn,
      lastLoginAt = System.currentTimeMillis()
    )
    db.userDao().insertOrUpdateProfile(updated)
  }

  suspend fun updateAvatar(avatarId: Int) {
    db.userDao().updateAvatar(avatarId)
  }

  suspend fun updatePlayer2Avatar(avatarId: Int) {
    db.userDao().updatePlayer2Avatar(avatarId)
  }

  suspend fun signOut() {
    db.userDao().signOut()
  }

  suspend fun resetAllStats() {
    db.gameRecordDao().deleteAllRecords()
    db.gameStatDao().deleteAllStats()
  }

  suspend fun recordGameResult(
    gameId: String,
    gameName: String,
    mode: String, // "PASS_AND_PLAY" or "VS_BOT"
    difficulty: String?,
    player1Name: String,
    player2Name: String,
    winner: String, // winner name or "DRAW"
    roundsOrScore: String,
    scoreNumeric: Int = 0
  ) {
    val record = GameRecord(
      gameId = gameId,
      gameName = gameName,
      mode = mode,
      difficulty = difficulty,
      player1Name = player1Name,
      player2Name = player2Name,
      winner = winner,
      roundsOrScore = roundsOrScore,
      timestamp = System.currentTimeMillis()
    )
    db.gameRecordDao().insertRecord(record)

    // Update aggregate stats
    val existingStat = db.gameStatDao().getStatForGame(gameId) ?: GameStat(
      gameId = gameId,
      gameTitle = gameName
    )

    val isVsBot = mode == "VS_BOT"
    val isP1Win = winner == player1Name || winner == "P1"
    val isP2OrBotWin = winner == player2Name || winner == "P2" || winner == "BOT"
    val isDraw = winner.equals("DRAW", ignoreCase = true)

    val newVsBotWins = existingStat.vsBotWins + (if (isVsBot && isP1Win) 1 else 0)
    val newVsBotLosses = existingStat.vsBotLosses + (if (isVsBot && isP2OrBotWin) 1 else 0)
    val newVsBotDraws = existingStat.vsBotDraws + (if (isVsBot && isDraw) 1 else 0)

    val newPvpP1Wins = existingStat.pvpP1Wins + (if (!isVsBot && isP1Win) 1 else 0)
    val newPvpP2Wins = existingStat.pvpP2Wins + (if (!isVsBot && isP2OrBotWin) 1 else 0)
    val newPvpDraws = existingStat.pvpDraws + (if (!isVsBot && isDraw) 1 else 0)

    // Best score logic:
    // For games like shooting_gallery, tap_derby, archers_duel, number_merge: higher score is better
    // For games like word_ladder & secret_code: fewer moves/rounds is better
    val isHigherBetter = gameId == "shooting_gallery" || gameId == "tap_derby" || gameId == "number_merge" || gameId == "archers_duel"
    val isNewBest = when {
      existingStat.bestScoreText == null -> true
      isHigherBetter -> scoreNumeric > existingStat.bestScoreNumeric
      else -> scoreNumeric > 0 && (existingStat.bestScoreNumeric == 0 || scoreNumeric < existingStat.bestScoreNumeric)
    }
    val newBestScoreText: String? = if (isNewBest) roundsOrScore else existingStat.bestScoreText
    val newBestNumeric: Int = if (isNewBest) scoreNumeric else existingStat.bestScoreNumeric

    val updatedStat = existingStat.copy(
      vsBotWins = newVsBotWins,
      vsBotLosses = newVsBotLosses,
      vsBotDraws = newVsBotDraws,
      pvpP1Wins = newPvpP1Wins,
      pvpP2Wins = newPvpP2Wins,
      pvpDraws = newPvpDraws,
      bestScoreText = newBestScoreText,
      bestScoreNumeric = newBestNumeric,
      lastPlayed = System.currentTimeMillis()
    )
    db.gameStatDao().insertOrUpdateStat(updatedStat)
  }
}
