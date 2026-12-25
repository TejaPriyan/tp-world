package com.example.games.racing

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.TPWorldRepository
import com.example.ui.components.ParchmentCard
import com.example.ui.theme.VintageAvatarView
import com.example.ui.components.VintageBackground
import com.example.ui.components.VintageButton
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.GoldLeaf
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MustardYellow
import com.example.ui.theme.ParchmentBase
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.WaxSealRed
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodEspresso
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val RACE_DURATION_SECONDS = 10
private const val GOAL_TAPS = 60

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TapDerbyScreen(
  player1Name: String,
  player2Name: String,
  player1AvatarId: Int,
  player2AvatarId: Int,
  repository: TPWorldRepository,
  onNavigateHome: () -> Unit
) {
  var gameState by remember { mutableStateOf("COUNTDOWN") } // COUNTDOWN, RACING, FINISHED
  var countdownNumber by remember { mutableIntStateOf(3) }
  var secondsRemaining by remember { mutableIntStateOf(RACE_DURATION_SECONDS) }

  var p1Taps by remember { mutableIntStateOf(0) }
  var p2Taps by remember { mutableIntStateOf(0) }
  var winner by remember { mutableStateOf<String?>(null) }

  val coroutineScope = rememberCoroutineScope()

  // Countdown timer
  LaunchedEffect(gameState) {
    if (gameState == "COUNTDOWN") {
      countdownNumber = 3
      while (countdownNumber > 0) {
        delay(1000)
        countdownNumber--
      }
      gameState = "RACING"
    } else if (gameState == "RACING") {
      secondsRemaining = RACE_DURATION_SECONDS
      while (secondsRemaining > 0 && gameState == "RACING") {
        delay(1000)
        secondsRemaining--
      }
      if (gameState == "RACING") {
        gameState = "FINISHED"
        val gameWinner = when {
          p1Taps > p2Taps -> player1Name
          p2Taps > p1Taps -> player2Name
          else -> "DRAW"
        }
        winner = gameWinner
        coroutineScope.launch {
          repository.recordGameResult(
            gameId = "tap_derby",
            gameName = "Tap Derby",
            mode = "PASS_AND_PLAY",
            difficulty = null,
            player1Name = player1Name,
            player2Name = player2Name,
            winner = gameWinner,
            roundsOrScore = "P1: $p1Taps taps | P2: $p2Taps taps",
            scoreNumeric = maxOf(p1Taps, p2Taps)
          )
        }
      }
    }
  }

  fun checkEarlyFinish() {
    if (p1Taps >= GOAL_TAPS || p2Taps >= GOAL_TAPS) {
      gameState = "FINISHED"
      val gameWinner = if (p1Taps >= GOAL_TAPS) player1Name else player2Name
      winner = gameWinner
      coroutineScope.launch {
        repository.recordGameResult(
          gameId = "tap_derby",
          gameName = "Tap Derby",
          mode = "PASS_AND_PLAY",
          difficulty = null,
          player1Name = player1Name,
          player2Name = player2Name,
          winner = gameWinner,
          roundsOrScore = "P1: $p1Taps taps | P2: $p2Taps taps",
          scoreNumeric = maxOf(p1Taps, p2Taps)
        )
      }
    }
  }

  fun restartRace() {
    p1Taps = 0
    p2Taps = 0
    winner = null
    countdownNumber = 3
    secondsRemaining = RACE_DURATION_SECONDS
    gameState = "COUNTDOWN"
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Tap Derby Race",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight
              )
            )
            Text(
              text = "2-Player Split-Screen Rapid Tap",
              style = MaterialTheme.typography.labelSmall.copy(color = GoldLeaf)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateHome,
            modifier = Modifier.testTag("tap_derby_back_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
          }
        },
        actions = {
          IconButton(
            onClick = { restartRace() },
            modifier = Modifier.testTag("tap_derby_restart_button")
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = ParchmentLight)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = WoodDark)
      )
    }
  ) { padding ->
    VintageBackground(modifier = Modifier.padding(padding)) {
      Column(modifier = Modifier.fillMaxSize()) {
        // TOP HALF: PLAYER 2 ZONE (rotated 180° for head-to-head table play!)
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                colors = listOf(WoodDark, WoodEspresso)
              )
            )
            .border(2.dp, ForestGreen.copy(alpha = 0.5f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(color = GoldLeaf),
              enabled = gameState == "RACING"
            ) {
              if (gameState == "RACING") {
                p2Taps++
                checkEarlyFinish()
              }
            }
            .testTag("player2_tap_zone"),
          contentAlignment = Alignment.Center
        ) {
          // Rotated 180 degrees so player sitting across the table can read their side easily
          Column(
            modifier = Modifier
              .rotate(180f)
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              VintageAvatarView(avatarId = player2AvatarId, size = 36.dp)
              Column {
                Text(
                  text = player2Name,
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentLight
                  )
                )
                Text(
                  text = "Green Stallion",
                  style = MaterialTheme.typography.labelSmall.copy(color = ForestGreen)
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tap Meter & Counter
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Text(
                text = "$p2Taps",
                style = MaterialTheme.typography.displaySmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = GoldLeaf
                )
              )
              Column(modifier = Modifier.width(160.dp)) {
                LinearProgressIndicator(
                  progress = { (p2Taps.toFloat() / GOAL_TAPS).coerceIn(0f, 1f) },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                  color = ForestGreen,
                  trackColor = WoodMedium
                )
                Text(
                  text = "$p2Taps / $GOAL_TAPS Taps",
                  style = MaterialTheme.typography.labelSmall.copy(color = ParchmentBase, fontSize = 9.sp)
                )
              }
            }

            if (gameState == "RACING") {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "RAPID TAP YOUR ZONE!",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = ParchmentLight,
                  letterSpacing = 1.sp
                )
              )
            }
          }
        }

        // CENTER DIVIDER: RACE STATUS / COUNTDOWN / TIMER
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(ParchmentBase)
            .border(2.dp, AntiqueBrass),
          contentAlignment = Alignment.Center
        ) {
          when (gameState) {
            "COUNTDOWN" -> {
              Text(
                text = if (countdownNumber > 0) "$countdownNumber" else "GALLOP!",
                style = MaterialTheme.typography.headlineMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = MaroonPrimary
                )
              )
            }
            "RACING" -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
              ) {
                Icon(Icons.Filled.Speed, contentDescription = "Timer", tint = MaroonPrimary)
                Text(
                  text = "${secondsRemaining}s REMAINING",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = WoodDark
                  )
                )
                Icon(Icons.Filled.Speed, contentDescription = "Timer", tint = MaroonPrimary)
              }
            }
            "FINISHED" -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = "Winner", tint = GoldLeaf)
                Text(
                  text = if (winner == "DRAW") "DEAD HEAT DRAW!" else "$winner WINS!",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaroonPrimary
                  )
                )
                VintageButton(
                  text = "RESTART",
                  onClick = { restartRace() },
                  modifier = Modifier.testTag("tap_derby_center_restart")
                )
              }
            }
          }
        }

        // BOTTOM HALF: PLAYER 1 ZONE
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                colors = listOf(WoodEspresso, WoodDark)
              )
            )
            .border(2.dp, MaroonPrimary.copy(alpha = 0.5f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(color = GoldLeaf),
              enabled = gameState == "RACING"
            ) {
              if (gameState == "RACING") {
                p1Taps++
                checkEarlyFinish()
              }
            }
            .testTag("player1_tap_zone"),
          contentAlignment = Alignment.Center
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              VintageAvatarView(avatarId = player1AvatarId, size = 36.dp)
              Column {
                Text(
                  text = player1Name,
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentLight
                  )
                )
                Text(
                  text = "Crimson Thoroughbred",
                  style = MaterialTheme.typography.labelSmall.copy(color = MaroonPrimary)
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tap Meter & Counter
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Text(
                text = "$p1Taps",
                style = MaterialTheme.typography.displaySmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = GoldLeaf
                )
              )
              Column(modifier = Modifier.width(160.dp)) {
                LinearProgressIndicator(
                  progress = { (p1Taps.toFloat() / GOAL_TAPS).coerceIn(0f, 1f) },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                  color = MaroonPrimary,
                  trackColor = WoodMedium
                )
                Text(
                  text = "$p1Taps / $GOAL_TAPS Taps",
                  style = MaterialTheme.typography.labelSmall.copy(color = ParchmentBase, fontSize = 9.sp)
                )
              }
            }

            if (gameState == "RACING") {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "RAPID TAP YOUR ZONE!",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = ParchmentLight,
                  letterSpacing = 1.sp
                )
              )
            }
          }
        }
      }
    }
  }
}
