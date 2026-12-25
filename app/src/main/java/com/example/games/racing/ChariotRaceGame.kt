package com.example.games.racing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.VintageAvatarCatalog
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
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.WaxSealRed
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodEspresso
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class ChariotCard(val title: String, val move: Int, val description: String, val icon: ImageVector, val color: Color) {
  SPRINT("Sprint", 3, "+3 Spaces Forward", Icons.Filled.FastForward, MaroonPrimary),
  STEADY("Steady", 2, "+2 Spaces Forward", Icons.Filled.Navigation, ForestGreen),
  STUMBLE("Stumble", 1, "+1 Space Careful Step", Icons.Filled.Warning, MustardYellow),
  SABOTAGE("Sabotage", 0, "Swap Track Positions!", Icons.Filled.SwapHoriz, WaxSealRed)
}

private const val TRACK_LENGTH = 12

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChariotRaceScreen(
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
  val effectiveP2Name = if (isVsBot) "Automaton ($difficulty)" else player2Name

  var p1Pos by remember { mutableIntStateOf(0) }
  var p2Pos by remember { mutableIntStateOf(0) }
  var activeTurn by remember { mutableIntStateOf(1) } // 1: P1, 2: P2
  var winner by remember { mutableStateOf<String?>(null) }
  var statusMessage by remember { mutableStateOf("Draw a card to spur your Roman chariot forward!") }
  var roundCount by remember { mutableIntStateOf(1) }

  // Player Hands (3 cards each)
  val p1Hand = remember { mutableStateListOf(ChariotCard.SPRINT, ChariotCard.STEADY, ChariotCard.STUMBLE) }
  val p2Hand = remember { mutableStateListOf(ChariotCard.SPRINT, ChariotCard.STEADY, ChariotCard.STUMBLE) }

  val coroutineScope = rememberCoroutineScope()

  fun drawReplacement(hand: MutableList<ChariotCard>) {
    val roll = Random.nextInt(100)
    val newCard = when {
      roll < 35 -> ChariotCard.STEADY
      roll < 65 -> ChariotCard.SPRINT
      roll < 85 -> ChariotCard.STUMBLE
      else -> ChariotCard.SABOTAGE
    }
    hand.add(newCard)
  }

  fun checkGameEnd(newP1: Int, newP2: Int): Boolean {
    if (newP1 >= TRACK_LENGTH) {
      winner = player1Name
      statusMessage = "$player1Name's chariot crosses the Imperial Arch in triumph!"
      coroutineScope.launch {
        repository.recordGameResult(
          gameId = "chariot_race",
          gameName = "Cobblestone Chariot Race",
          mode = mode,
          difficulty = difficulty,
          player1Name = player1Name,
          player2Name = effectiveP2Name,
          winner = player1Name,
          roundsOrScore = "$roundCount turns",
          scoreNumeric = roundCount
        )
      }
      return true
    }
    if (newP2 >= TRACK_LENGTH) {
      winner = effectiveP2Name
      statusMessage = "$effectiveP2Name's chariot claims the laurel wreath!"
      coroutineScope.launch {
        repository.recordGameResult(
          gameId = "chariot_race",
          gameName = "Cobblestone Chariot Race",
          mode = mode,
          difficulty = difficulty,
          player1Name = player1Name,
          player2Name = effectiveP2Name,
          winner = effectiveP2Name,
          roundsOrScore = "$roundCount turns",
          scoreNumeric = roundCount
        )
      }
      return true
    }
    return false
  }

  fun playCard(card: ChariotCard, isP1: Boolean) {
    if (winner != null) return

    val currentPos = if (isP1) p1Pos else p2Pos
    val opponentPos = if (isP1) p2Pos else p1Pos

    var newCurrent = currentPos
    var newOpponent = opponentPos

    if (card == ChariotCard.SABOTAGE) {
      newCurrent = opponentPos
      newOpponent = currentPos
      statusMessage = "${if (isP1) player1Name else effectiveP2Name} executed SABOTAGE! Positions swapped!"
    } else {
      newCurrent = (currentPos + card.move).coerceAtMost(TRACK_LENGTH)
      // Tile hazards / bonuses
      if (newCurrent == 4) {
        newCurrent += 1 // Smooth paving bonus
        statusMessage = "${if (isP1) player1Name else effectiveP2Name} played ${card.title} (+${card.move}) and hit Smooth Paving (+1 bonus)!"
      } else if (newCurrent == 8) {
        newCurrent = (newCurrent - 1).coerceAtLeast(0) // Loose rubble setback
        statusMessage = "${if (isP1) player1Name else effectiveP2Name} played ${card.title} (+${card.move}) but hit Loose Rubble (-1 setback)!"
      } else {
        statusMessage = "${if (isP1) player1Name else effectiveP2Name} galloped forward with ${card.title} (+${card.move})!"
      }
    }

    if (isP1) {
      p1Pos = newCurrent
      p2Pos = newOpponent
      p1Hand.remove(card)
      drawReplacement(p1Hand)
    } else {
      p2Pos = newCurrent
      p1Pos = newOpponent
      p2Hand.remove(card)
      drawReplacement(p2Hand)
    }

    val ended = checkGameEnd(p1Pos, p2Pos)
    if (!ended) {
      if (isP1) {
        activeTurn = 2
        roundCount++
      } else {
        activeTurn = 1
      }
    }
  }

  // Bot Turn Logic
  LaunchedEffect(activeTurn, winner) {
    if (isVsBot && activeTurn == 2 && winner == null) {
      delay(900) // Realistic thoughtful parlor pause
      val hand = p2Hand.toList()
      val chosenCard: ChariotCard = when {
        // If human is ahead by >= 2 spaces and bot has sabotage, sabotage!
        p1Pos >= p2Pos + 2 && hand.contains(ChariotCard.SABOTAGE) -> ChariotCard.SABOTAGE
        hand.contains(ChariotCard.SPRINT) -> ChariotCard.SPRINT
        hand.contains(ChariotCard.STEADY) -> ChariotCard.STEADY
        else -> hand.firstOrNull() ?: ChariotCard.STUMBLE
      }
      playCard(chosenCard, isP1 = false)
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Cobblestone Chariot Race",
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
          IconButton(
            onClick = onNavigateHome,
            modifier = Modifier.testTag("chariot_back_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
          }
        },
        actions = {
          IconButton(
            onClick = {
              p1Pos = 0
              p2Pos = 0
              activeTurn = 1
              winner = null
              roundCount = 1
              statusMessage = "Track reset! Draw a card to spur your chariot!"
              p1Hand.clear()
              p1Hand.addAll(listOf(ChariotCard.SPRINT, ChariotCard.STEADY, ChariotCard.STUMBLE))
              p2Hand.clear()
              p2Hand.addAll(listOf(ChariotCard.SPRINT, ChariotCard.STEADY, ChariotCard.STUMBLE))
            },
            modifier = Modifier.testTag("chariot_restart_button")
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = "Restart Race", tint = ParchmentLight)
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
        // Player Status Banners
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          ChariotPlayerBadge(
            name = player1Name,
            avatarId = player1AvatarId,
            position = p1Pos,
            isActive = activeTurn == 1 && winner == null,
            isWinner = winner == player1Name,
            color = MaroonPrimary
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "TURN $roundCount",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = InkMuted)
            )
            Text(
              text = "Goal: Space $TRACK_LENGTH",
              style = MaterialTheme.typography.labelSmall.copy(color = ForestGreen)
            )
          }
          ChariotPlayerBadge(
            name = effectiveP2Name,
            avatarId = player2AvatarId,
            position = p2Pos,
            isActive = activeTurn == 2 && winner == null,
            isWinner = winner == effectiveP2Name,
            color = ForestGreen
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cobblestone Track Visualizer
        ParchmentCard(
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = "IMPERIAL COBBLESTONE TRACK",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = InkMuted
              )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable Track
            val trackScrollState = rememberScrollState()
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(trackScrollState)
                .padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              for (space in 0..TRACK_LENGTH) {
                CobblestoneSpaceTile(
                  index = space,
                  hasP1 = p1Pos == space,
                  hasP2 = p2Pos == space,
                  p1AvatarId = player1AvatarId,
                  p2AvatarId = player2AvatarId
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = statusMessage,
              style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Serif,
                color = InkBlack,
                fontWeight = FontWeight.Medium
              ),
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth()
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Deck & Hands
        if (winner == null) {
          val isCurrentHuman = if (activeTurn == 1) true else !isVsBot
          val currentHand = if (activeTurn == 1) p1Hand else p2Hand
          val currentName = if (activeTurn == 1) player1Name else effectiveP2Name

          ParchmentCard(
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = if (isCurrentHuman) "$currentName's Card Hand" else "$currentName is choosing a move...",
                style = MaterialTheme.typography.titleSmall.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = WoodDark
                )
              )
              Spacer(modifier = Modifier.height(10.dp))

              if (isCurrentHuman) {
                Text(
                  text = "Choose a movement card to spur your chariot:",
                  style = MaterialTheme.typography.bodySmall.copy(color = InkMuted)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  currentHand.forEachIndexed { idx, card ->
                    ChariotCardItem(
                      card = card,
                      modifier = Modifier
                        .weight(1f)
                        .testTag("chariot_card_${idx}"),
                      onClick = {
                        playCard(card, isP1 = activeTurn == 1)
                      }
                    )
                  }
                }
              } else {
                Text(
                  text = "Pondering track hazards and chariot velocities...",
                  style = MaterialTheme.typography.bodySmall.copy(color = InkMuted),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 20.dp)
                )
              }
            }
          }
        } else {
          // Victory Announcement
          ParchmentCard(
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Victory",
                tint = GoldLeaf,
                modifier = Modifier.size(48.dp)
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "VICTORY AT THE COLOSSEUM!",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = MaroonPrimary
                )
              )
              Text(
                text = "$winner claims the laurel wreath in $roundCount turns!",
                style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack),
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(16.dp))
              VintageButton(
                text = "RACE AGAIN",
                onClick = {
                  p1Pos = 0
                  p2Pos = 0
                  activeTurn = 1
                  winner = null
                  roundCount = 1
                  statusMessage = "Track reset! Draw a card to spur your chariot!"
                  p1Hand.clear()
                  p1Hand.addAll(listOf(ChariotCard.SPRINT, ChariotCard.STEADY, ChariotCard.STUMBLE))
                  p2Hand.clear()
                  p2Hand.addAll(listOf(ChariotCard.SPRINT, ChariotCard.STEADY, ChariotCard.STUMBLE))
                },
                modifier = Modifier.testTag("chariot_race_again_button")
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CobblestoneSpaceTile(
  index: Int,
  hasP1: Boolean,
  hasP2: Boolean,
  p1AvatarId: Int,
  p2AvatarId: Int
) {
  val isStart = index == 0
  val isFinish = index == TRACK_LENGTH
  val isBonus = index == 4
  val isHazard = index == 8

  val bgColor = when {
    isStart -> ForestGreen.copy(alpha = 0.2f)
    isFinish -> GoldLeaf.copy(alpha = 0.35f)
    isBonus -> ParchmentLight
    isHazard -> WaxSealRed.copy(alpha = 0.15f)
    else -> ParchmentDark
  }

  val borderColor = when {
    isFinish -> GoldLeaf
    isBonus -> ForestGreen
    isHazard -> WaxSealRed
    else -> AntiqueBrass.copy(alpha = 0.6f)
  }

  Box(
    modifier = Modifier
      .size(width = 62.dp, height = 90.dp)
      .shadow(2.dp, RoundedCornerShape(8.dp))
      .clip(RoundedCornerShape(8.dp))
      .background(bgColor)
      .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
      .padding(4.dp),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxSize()
    ) {
      Text(
        text = when {
          isStart -> "START"
          isFinish -> "FINISH"
          isBonus -> "+1"
          isHazard -> "-1"
          else -> "$index"
        },
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 9.sp,
          color = when {
            isFinish -> MaroonPrimary
            isBonus -> ForestGreen
            isHazard -> WaxSealRed
            else -> InkMuted
          }
        )
      )

      // Chariot Tokens
      Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        if (hasP1) {
          VintageAvatarView(avatarId = p1AvatarId, size = 24.dp)
        }
        if (hasP1 && hasP2) {
          Spacer(modifier = Modifier.width(2.dp))
        }
        if (hasP2) {
          VintageAvatarView(avatarId = p2AvatarId, size = 24.dp)
        }
      }

      Text(
        text = when {
          isBonus -> "Smooth"
          isHazard -> "Rubble"
          isFinish -> "Arch"
          else -> "Paved"
        },
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = InkMuted)
      )
    }
  }
}

@Composable
private fun ChariotCardItem(
  card: ChariotCard,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Box(
    modifier = modifier
      .shadow(3.dp, RoundedCornerShape(8.dp))
      .clip(RoundedCornerShape(8.dp))
      .background(ParchmentLight)
      .border(1.5.dp, card.color, RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(8.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = card.icon,
        contentDescription = card.title,
        tint = card.color,
        modifier = Modifier.size(24.dp)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = card.title,
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          color = card.color
        )
      )
      Text(
        text = card.description,
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 9.sp,
          color = InkBlack,
          textAlign = TextAlign.Center
        )
      )
    }
  }
}

@Composable
private fun ChariotPlayerBadge(
  name: String,
  avatarId: Int,
  position: Int,
  isActive: Boolean,
  isWinner: Boolean,
  color: Color
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .background(if (isActive) ParchmentLight else ParchmentBase)
      .border(
        width = if (isActive || isWinner) 2.dp else 1.dp,
        color = if (isWinner) GoldLeaf else if (isActive) color else AntiqueBrass,
        shape = RoundedCornerShape(10.dp)
      )
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    VintageAvatarView(avatarId = avatarId, size = 36.dp)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = name,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        color = if (isActive) color else InkBlack
      )
    )
    Text(
      text = "Space $position / $TRACK_LENGTH",
      style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
    )
  }
}
