package com.example.games.fighting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import kotlin.random.Random

enum class CombatAction(val title: String, val description: String, val icon: ImageVector, val color: Color) {
  ATTACK("Attack", "Strikes forward with rapier. Beats Dodge!", Icons.Filled.FlashOn, MaroonPrimary),
  PARRY("Parry", "Deflects incoming blade. Beats Attack!", Icons.Filled.Shield, ForestGreen),
  DODGE("Dodge", "Quick sidestep counter. Beats Parry!", Icons.Filled.DirectionsRun, MustardYellow)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuelOfWitsScreen(
  mode: String, // "PASS_AND_PLAY" or "VS_BOT"
  difficulty: String,
  player1Name: String,
  player2Name: String,
  player1AvatarId: Int,
  player2AvatarId: Int,
  repository: TPWorldRepository,
  onNavigateHome: () -> Unit
) {
  val isVsBot = mode == "VS_BOT"
  val effectiveP2Name = if (isVsBot) "Duel Master ($difficulty)" else player2Name

  var currentRound by remember { mutableIntStateOf(1) }
  var p1Wins by remember { mutableIntStateOf(0) }
  var p2Wins by remember { mutableIntStateOf(0) }
  var matchWinner by remember { mutableStateOf<String?>(null) }

  // Selections
  var p1Choice by remember { mutableStateOf<CombatAction?>(null) }
  var p2Choice by remember { mutableStateOf<CombatAction?>(null) }

  // States: P1_CHOOSE, PASS_DEVICE, P2_CHOOSE, REVEAL, MATCH_OVER
  var roundState by remember { mutableStateOf("P1_CHOOSE") }
  var clashSummary by remember { mutableStateOf("Choose your stance for Round 1.") }

  val coroutineScope = rememberCoroutineScope()
  val playerHistory = remember { mutableStateListOf<CombatAction>() }

  fun resolveRound(choice1: CombatAction, choice2: CombatAction) {
    p1Choice = choice1
    p2Choice = choice2
    roundState = "REVEAL"

    val (roundWinner, reason) = when {
      choice1 == choice2 -> Pair(null, "Blades locked in a neutral parry! Draw round.")
      choice1 == CombatAction.ATTACK && choice2 == CombatAction.DODGE -> Pair(player1Name, "$player1Name's Attack strikes through $effectiveP2Name's Dodge!")
      choice1 == CombatAction.PARRY && choice2 == CombatAction.ATTACK -> Pair(player1Name, "$player1Name Parries $effectiveP2Name's Attack and ripostes!")
      choice1 == CombatAction.DODGE && choice2 == CombatAction.PARRY -> Pair(player1Name, "$player1Name Dodges $effectiveP2Name's Parry and counters!")
      choice2 == CombatAction.ATTACK && choice1 == CombatAction.DODGE -> Pair(effectiveP2Name, "$effectiveP2Name's Attack hits $player1Name's Dodge!")
      choice2 == CombatAction.PARRY && choice1 == CombatAction.ATTACK -> Pair(effectiveP2Name, "$effectiveP2Name Parries $player1Name's Attack cleanly!")
      else -> Pair(effectiveP2Name, "$effectiveP2Name Dodges $player1Name's Parry!")
    }

    if (roundWinner == player1Name) {
      p1Wins++
    } else if (roundWinner == effectiveP2Name) {
      p2Wins++
    }
    clashSummary = reason

    // Check match end: Best of 5 (First to 3 wins or round >= 5)
    if (p1Wins >= 3 || p2Wins >= 3 || currentRound >= 5) {
      val finalWinner = when {
        p1Wins > p2Wins -> player1Name
        p2Wins > p1Wins -> effectiveP2Name
        else -> "DRAW"
      }
      matchWinner = finalWinner
      roundState = "MATCH_OVER"

      coroutineScope.launch {
        repository.recordGameResult(
          gameId = "duel_of_wits",
          gameName = "Duel of Wits",
          mode = mode,
          difficulty = difficulty,
          player1Name = player1Name,
          player2Name = effectiveP2Name,
          winner = finalWinner,
          roundsOrScore = "$p1Wins - $p2Wins in $currentRound rounds",
          scoreNumeric = p1Wins
        )
      }
    }
  }

  fun nextRound() {
    currentRound++
    p1Choice = null
    p2Choice = null
    clashSummary = "Choose your stance for Round $currentRound."
    roundState = "P1_CHOOSE"
  }

  fun resetMatch() {
    currentRound = 1
    p1Wins = 0
    p2Wins = 0
    matchWinner = null
    p1Choice = null
    p2Choice = null
    clashSummary = "Choose your stance for Round 1."
    roundState = "P1_CHOOSE"
    playerHistory.clear()
  }

  fun getBotChoice(): CombatAction {
    return when (difficulty) {
      "HARD" -> {
        // Anticipate what beats the player's most frequent move
        val mostCommon = playerHistory.groupBy { it }.maxByOrNull { it.value.size }?.key
        when (mostCommon) {
          CombatAction.ATTACK -> CombatAction.PARRY
          CombatAction.PARRY -> CombatAction.DODGE
          CombatAction.DODGE -> CombatAction.ATTACK
          else -> CombatAction.values().random()
        }
      }
      "MEDIUM" -> {
        if (Random.nextBoolean()) CombatAction.values().random() else CombatAction.PARRY
      }
      else -> CombatAction.values().random()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Duel of Wits",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight
              )
            )
            Text(
              text = if (isVsBot) "Solo vs $effectiveP2Name" else "Pass & Play Duel",
              style = MaterialTheme.typography.labelSmall.copy(color = GoldLeaf)
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateHome, modifier = Modifier.testTag("duel_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
          }
        },
        actions = {
          IconButton(onClick = { resetMatch() }, modifier = Modifier.testTag("duel_restart_button")) {
            Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = ParchmentLight)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = WoodDark)
      )
    }
  ) { padding ->
    VintageBackground(modifier = Modifier.padding(padding)) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Duel Scoreboard Banner
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          DuelistScorecard(
            name = player1Name,
            avatarId = player1AvatarId,
            roundsWon = p1Wins,
            color = MaroonPrimary
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "ROUND $currentRound / 5",
              style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = WoodDark
              )
            )
            Text(
              text = "Best of 5",
              style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
            )
          }
          DuelistScorecard(
            name = effectiveP2Name,
            avatarId = player2AvatarId,
            roundsWon = p2Wins,
            color = ForestGreen
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Clash / Status Area
        ParchmentCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "TACTICAL STANCE RULES",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = InkMuted
              )
            )
            Text(
              text = "Attack beats Dodge  •  Parry beats Attack  •  Dodge beats Parry",
              style = MaterialTheme.typography.labelSmall.copy(
                color = WoodDark,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
              ),
              modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Reveal Animation or Prompt
            if (roundState == "REVEAL" && p1Choice != null && p2Choice != null) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
              ) {
                ActionCardDisplay(name = player1Name, action = p1Choice!!)
                Text(
                  text = "VS",
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaroonPrimary
                  )
                )
                ActionCardDisplay(name = effectiveP2Name, action = p2Choice!!)
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = clashSummary,
              style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Serif,
                color = InkBlack,
                fontWeight = FontWeight.Bold
              ),
              textAlign = TextAlign.Center
            )

            if (roundState == "REVEAL") {
              Spacer(modifier = Modifier.height(12.dp))
              VintageButton(
                text = "NEXT ROUND",
                onClick = { nextRound() },
                modifier = Modifier.testTag("duel_next_round_button")
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Selection Cards
        when (roundState) {
          "P1_CHOOSE" -> {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "$player1Name: Secretly Select Your Stance",
                  style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = WoodDark
                  )
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  CombatAction.values().forEach { action ->
                    CombatActionButton(
                      action = action,
                      modifier = Modifier.weight(1f),
                      onClick = {
                        playerHistory.add(action)
                        if (isVsBot) {
                          val botChoice = getBotChoice()
                          resolveRound(action, botChoice)
                        } else {
                          p1Choice = action
                          roundState = "PASS_DEVICE"
                        }
                      }
                    )
                  }
                }
              }
            }
          }

          "PASS_DEVICE" -> {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "PARLOR BLINDFOLD",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Serif,
                    color = InkMuted,
                    fontWeight = FontWeight.Bold
                  )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "$player1Name has sealed their stance.\nPass device to $effectiveP2Name.",
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Serif,
                    color = WoodDark
                  ),
                  textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                VintageButton(
                  text = "I AM $effectiveP2Name",
                  onClick = { roundState = "P2_CHOOSE" },
                  modifier = Modifier.testTag("duel_pass_confirm_button")
                )
              }
            }
          }

          "P2_CHOOSE" -> {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "$effectiveP2Name: Secretly Select Your Stance",
                  style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = WoodDark
                  )
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  CombatAction.values().forEach { action ->
                    CombatActionButton(
                      action = action,
                      modifier = Modifier.weight(1f),
                      onClick = {
                        resolveRound(p1Choice!!, action)
                      }
                    )
                  }
                }
              }
            }
          }

          "MATCH_OVER" -> {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = "Match Winner",
                  tint = GoldLeaf,
                  modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = if (matchWinner == "DRAW") "HONORABLE DRAW!" else "$matchWinner CLAIMS VICTORY!",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaroonPrimary
                  )
                )
                Text(
                  text = "Final score: $p1Wins - $p2Wins",
                  style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack)
                )
                Spacer(modifier = Modifier.height(16.dp))
                VintageButton(
                  text = "DUEL AGAIN",
                  onClick = { resetMatch() },
                  modifier = Modifier.testTag("duel_match_restart_button")
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DuelistScorecard(
  name: String,
  avatarId: Int,
  roundsWon: Int,
  color: Color
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .background(ParchmentLight)
      .border(1.5.dp, AntiqueBrass, RoundedCornerShape(10.dp))
      .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    VintageAvatarView(avatarId = avatarId, size = 36.dp)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = name,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        color = color
      )
    )
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(top = 4.dp)
    ) {
      for (i in 1..3) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(if (i <= roundsWon) color else ParchmentDark)
            .border(1.dp, AntiqueBrass, CircleShape)
        )
      }
    }
  }
}

@Composable
private fun ActionCardDisplay(name: String, action: CombatAction) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(ParchmentLight)
      .border(1.5.dp, action.color, RoundedCornerShape(8.dp))
      .padding(10.dp)
  ) {
    Icon(
      imageVector = action.icon,
      contentDescription = action.title,
      tint = action.color,
      modifier = Modifier.size(32.dp)
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = action.title,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        color = action.color
      )
    )
    Text(
      text = name,
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 9.sp,
        color = InkMuted
      )
    )
  }
}

@Composable
private fun CombatActionButton(
  action: CombatAction,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Box(
    modifier = modifier
      .shadow(2.dp, RoundedCornerShape(8.dp))
      .clip(RoundedCornerShape(8.dp))
      .background(ParchmentLight)
      .border(1.5.dp, action.color, RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(10.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = action.icon,
        contentDescription = action.title,
        tint = action.color,
        modifier = Modifier.size(28.dp)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = action.title,
        style = MaterialTheme.typography.labelMedium.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          color = action.color
        )
      )
      Text(
        text = action.description,
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 8.sp,
          color = InkBlack,
          textAlign = TextAlign.Center
        )
      )
    }
  }
}
