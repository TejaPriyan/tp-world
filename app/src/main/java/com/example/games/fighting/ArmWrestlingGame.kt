package com.example.games.fighting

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
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val BURST_SECONDS = 5

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArmWrestlingScreen(
  player1Name: String,
  player2Name: String,
  player1AvatarId: Int,
  player2AvatarId: Int,
  repository: TPWorldRepository,
  onNavigateHome: () -> Unit
) {
  var currentRound by remember { mutableIntStateOf(1) }
  var p1RoundsWon by remember { mutableIntStateOf(0) }
  var p2RoundsWon by remember { mutableIntStateOf(0) }
  var matchWinner by remember { mutableStateOf<String?>(null) }

  // Arm position: -100f (P1 pin) to +100f (P2 pin), 0 is dead center
  var armPosition by remember { mutableFloatStateOf(0f) }
  val animatedAngle by animateFloatAsState(targetValue = armPosition * 0.45f, label = "arm_angle")

  var roundState by remember { mutableStateOf("READY") } // READY, BURST, ROUND_OVER, MATCH_OVER
  var countdownSeconds by remember { mutableIntStateOf(BURST_SECONDS) }
  var roundStatusMessage by remember { mutableStateOf("Get your grips on the table! Best of 3 rounds.") }

  val coroutineScope = rememberCoroutineScope()

  fun resolveRoundWinner() {
    roundState = "ROUND_OVER"
    val winnerOfRound = when {
      armPosition <= -15f -> player1Name
      armPosition >= 15f -> player2Name
      else -> "DRAW"
    }

    if (winnerOfRound == player1Name) {
      p1RoundsWon++
      roundStatusMessage = "$player1Name slams the pin in Round $currentRound!"
    } else if (winnerOfRound == player2Name) {
      p2RoundsWon++
      roundStatusMessage = "$player2Name slams the pin in Round $currentRound!"
    } else {
      roundStatusMessage = "Stalemate strain! Neither arm gave way."
    }

    if (p1RoundsWon >= 2 || p2RoundsWon >= 2 || currentRound >= 3) {
      roundState = "MATCH_OVER"
      val finalWinner = when {
        p1RoundsWon > p2RoundsWon -> player1Name
        p2RoundsWon > p1RoundsWon -> player2Name
        else -> "DRAW"
      }
      matchWinner = finalWinner

      coroutineScope.launch {
        repository.recordGameResult(
          gameId = "arm_wrestling",
          gameName = "Arm Wrestling Clash",
          mode = "PASS_AND_PLAY",
          difficulty = null,
          player1Name = player1Name,
          player2Name = player2Name,
          winner = finalWinner,
          roundsOrScore = "$p1RoundsWon - $p2RoundsWon rounds",
          scoreNumeric = p1RoundsWon
        )
      }
    }
  }

  // 5-second burst timer
  LaunchedEffect(roundState) {
    if (roundState == "BURST") {
      countdownSeconds = BURST_SECONDS
      while (countdownSeconds > 0 && roundState == "BURST") {
        delay(1000)
        countdownSeconds--
        // Check instant pin threshold
        if (armPosition <= -90f || armPosition >= 90f) {
          break
        }
      }
      if (roundState == "BURST") {
        resolveRoundWinner()
      }
    }
  }

  fun startBurst() {
    armPosition = 0f
    countdownSeconds = BURST_SECONDS
    roundState = "BURST"
    roundStatusMessage = "BURST! TAP AS FAST AS POSSIBLE!"
  }

  fun nextRound() {
    currentRound++
    armPosition = 0f
    roundState = "READY"
    roundStatusMessage = "Round $currentRound: Grips set! Tap 'CLASH!' to start."
  }

  fun resetMatch() {
    currentRound = 1
    p1RoundsWon = 0
    p2RoundsWon = 0
    armPosition = 0f
    matchWinner = null
    roundState = "READY"
    roundStatusMessage = "New tavern clash! Best of 3 rounds."
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Arm Wrestling Clash",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight
              )
            )
            Text(
              text = "2-Player Tavern Table Duel",
              style = MaterialTheme.typography.labelSmall.copy(color = GoldLeaf)
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateHome, modifier = Modifier.testTag("arm_wrestle_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
          }
        },
        actions = {
          IconButton(onClick = { resetMatch() }, modifier = Modifier.testTag("arm_wrestle_restart_button")) {
            Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = ParchmentLight)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = WoodDark)
      )
    }
  ) { padding ->
    VintageBackground(modifier = Modifier.padding(padding)) {
      Column(modifier = Modifier.fillMaxSize()) {
        // TOP HALF: PLAYER 2 TAP ZONE (rotated 180°)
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
              enabled = roundState == "BURST"
            ) {
              if (roundState == "BURST") {
                armPosition = (armPosition + 5f).coerceAtMost(100f)
                if (armPosition >= 90f) {
                  resolveRoundWinner()
                }
              }
            }
            .testTag("arm_wrestling_p2_tap"),
          contentAlignment = Alignment.Center
        ) {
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
                  text = "Rounds: $p2RoundsWon / 2",
                  style = MaterialTheme.typography.labelSmall.copy(color = ForestGreen)
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (roundState == "BURST") {
              Text(
                text = "TAP RAPIDLY TO SLAM ARM!",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = GoldLeaf
                )
              )
            }
          }
        }

        // CENTER: TAVERN OAK TABLE & TILTING CLASP ARM BAR
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(ParchmentBase)
            .border(2.dp, AntiqueBrass),
          contentAlignment = Alignment.Center
        ) {
          Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "ROUND $currentRound / 3",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = WoodDark
                )
              )
              Text(
                text = if (roundState == "BURST") "${countdownSeconds}s BURST!" else roundState,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = MaroonPrimary
                )
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Wooden Tilting Lever Bar
            Box(
              modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(28.dp)
                .background(WoodEspresso, RoundedCornerShape(14.dp))
                .border(2.dp, AntiqueBrass, RoundedCornerShape(14.dp)),
              contentAlignment = Alignment.Center
            ) {
              // Tilting arm peg
              Box(
                modifier = Modifier
                  .rotate(animatedAngle)
                  .width(60.dp)
                  .height(18.dp)
                  .background(
                    if (armPosition < -15f) MaroonPrimary else if (armPosition > 15f) ForestGreen else GoldLeaf,
                    RoundedCornerShape(9.dp)
                  )
                  .border(1.dp, ParchmentLight, RoundedCornerShape(9.dp))
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = roundStatusMessage,
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                color = InkBlack
              ),
              textAlign = TextAlign.Center
            )

            // Round Controls
            when (roundState) {
              "READY" -> {
                VintageButton(
                  text = "CLASH! (5s BURST)",
                  onClick = { startBurst() },
                  modifier = Modifier.testTag("arm_wrestle_start_button")
                )
              }
              "ROUND_OVER" -> {
                VintageButton(
                  text = "NEXT ROUND",
                  onClick = { nextRound() },
                  modifier = Modifier.testTag("arm_wrestle_next_round_button")
                )
              }
              "MATCH_OVER" -> {
                VintageButton(
                  text = "PLAY AGAIN",
                  onClick = { resetMatch() },
                  modifier = Modifier.testTag("arm_wrestle_play_again_button")
                )
              }
            }
          }
        }

        // BOTTOM HALF: PLAYER 1 TAP ZONE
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
              enabled = roundState == "BURST"
            ) {
              if (roundState == "BURST") {
                armPosition = (armPosition - 5f).coerceAtLeast(-100f)
                if (armPosition <= -90f) {
                  resolveRoundWinner()
                }
              }
            }
            .testTag("arm_wrestling_p1_tap"),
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
                  text = "Rounds: $p1RoundsWon / 2",
                  style = MaterialTheme.typography.labelSmall.copy(color = MaroonPrimary)
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (roundState == "BURST") {
              Text(
                text = "TAP RAPIDLY TO SLAM ARM!",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = GoldLeaf
                )
              )
            }
          }
        }
      }
    }
  }
}
