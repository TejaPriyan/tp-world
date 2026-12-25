package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.data.db.AppDatabase
import com.example.data.repository.TPWorldRepository
import com.example.games.fighting.ArmWrestlingScreen
import com.example.games.fighting.DuelOfWitsScreen
import com.example.games.mathtug.MathTugOfWarScreen
import com.example.games.racing.ChariotRaceScreen
import com.example.games.racing.CobblestoneGrandPrixGameScreen
import com.example.games.racing.TapDerbyScreen
import com.example.games.secretcode.SecretCodeGameScreen
import com.example.games.shooting.ArchersDuelScreen
import com.example.games.shooting.ShootingGalleryScreen
import com.example.games.wordladder.WordLadderScreen
import com.example.ui.screens.AtelierScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.TPWorldTheme
import com.example.ui.theme.WoodEspresso

sealed class Screen {
  object Auth : Screen()
  object Home : Screen()
  object Atelier : Screen()
  data class ArcadeRacer(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class WordLadder(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class SecretCode(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class MathTug(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class ChariotRace(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class TapDerby(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class DuelOfWits(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class ArmWrestling(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class ShootingGallery(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
  data class ArchersDuel(val mode: String, val difficulty: String, val p1: String, val p2: String, val p1Avatar: Int, val p2Avatar: Int) : Screen()
}

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getDatabase(this)
    val repository = TPWorldRepository(database)

    setContent {
      TPWorldTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = WoodEspresso
        ) {
          TPWorldApp(repository = repository)
        }
      }
    }
  }
}

@Composable
fun TPWorldApp(repository: TPWorldRepository) {
  val userProfile by repository.userProfile.collectAsState(initial = null)

  var currentScreen by remember(userProfile?.isLoggedIn) {
    mutableStateOf<Screen>(
      if (userProfile?.isLoggedIn == true) Screen.Home else Screen.Auth
    )
  }

  // Handle hardware back press gracefully
  BackHandler(enabled = currentScreen !is Screen.Home && currentScreen !is Screen.Auth) {
    currentScreen = Screen.Home
  }

  AnimatedContent(
    targetState = currentScreen,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "screen_transition"
  ) { targetScreen ->
    when (targetScreen) {
      is Screen.Auth -> {
        AuthScreen(
          repository = repository,
          onLoginSuccess = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.Home -> {
        HomeScreen(
          repository = repository,
          userProfile = userProfile,
          onStartWordLadder = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.WordLadder(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartSecretCode = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.SecretCode(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartMathTug = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.MathTug(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartChariotRace = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.ChariotRace(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartTapDerby = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.TapDerby(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartDuelOfWits = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.DuelOfWits(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartArmWrestling = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.ArmWrestling(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartShootingGallery = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.ShootingGallery(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartArchersDuel = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.ArchersDuel(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onStartArcadeRacer = { mode, diff, p1, p2, p1Avatar, p2Avatar ->
            currentScreen = Screen.ArcadeRacer(mode, diff, p1, p2, p1Avatar, p2Avatar)
          },
          onOpenAtelier = {
            currentScreen = Screen.Atelier
          },
          onSignOut = {
            currentScreen = Screen.Auth
          }
        )
      }

      is Screen.WordLadder -> {
        WordLadderScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.SecretCode -> {
        SecretCodeGameScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.MathTug -> {
        MathTugOfWarScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.ChariotRace -> {
        ChariotRaceScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.TapDerby -> {
        TapDerbyScreen(
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.DuelOfWits -> {
        DuelOfWitsScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.ArmWrestling -> {
        ArmWrestlingScreen(
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.ShootingGallery -> {
        ShootingGalleryScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.ArchersDuel -> {
        ArchersDuelScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.ArcadeRacer -> {
        CobblestoneGrandPrixGameScreen(
          mode = targetScreen.mode,
          difficulty = targetScreen.difficulty,
          player1Name = targetScreen.p1,
          player2Name = targetScreen.p2,
          player1AvatarId = targetScreen.p1Avatar,
          player2AvatarId = targetScreen.p2Avatar,
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }

      is Screen.Atelier -> {
        AtelierScreen(
          repository = repository,
          onNavigateHome = {
            currentScreen = Screen.Home
          }
        )
      }
    }
  }
}
