package com.example.games.shooting

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.hypot
import kotlin.random.Random

data class ArrowHit(
  val x: Float, // -1f to +1f relative to center
  val y: Float, // -1f to +1f relative to center
  val points: Int,
  val distanceMm: Int,
  val shooter: String,
  val isP1: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchersDuelScreen(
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
  val effectiveP2Name = if (isVsBot) "Master Fletcher ($difficulty)" else player2Name

  var currentRound by remember { mutableIntStateOf(1) }
  var activeShooterIsP1 by remember { mutableStateOf(true) }
  var matchOver by remember { mutableStateOf(false) }

  var p1TotalScore by remember { mutableIntStateOf(0) }
  var p2TotalScore by remember { mutableIntStateOf(0) }
  var p1RoundsWon by remember { mutableIntStateOf(0) }
  var p2RoundsWon by remember { mutableIntStateOf(0) }

  // Sliders for Aim & Power
  var horizontalAim by remember { mutableFloatStateOf(0f) } // -50 to +50
  var powerSlider by remember { mutableFloatStateOf(50f) } // 0 to 100
  var currentWind by remember { mutableIntStateOf(Random.nextInt(-15, 16)) }

  // Hits history
  val hits = remember { mutableStateListOf<ArrowHit>() }
  var latestHitSummary by remember { mutableStateOf("Line up your aim, adjust bow tension, and loose your arrow!") }

  val coroutineScope = rememberCoroutineScope()

  fun shootArrow(aim: Float, power: Float, isP1: Boolean) {
    // Target board physics
    // Optimal center is aim=0, power=50 (with wind offset)
    val windFactor = currentWind * 0.02f
    val aimError = (aim * 0.015f) + windFactor
    val powerError = (power - 50f) * 0.018f

    // Hit coordinates relative to target center (-1.0 to 1.0)
    val hitX = (aimError + Random.nextFloat() * 0.06f - 0.03f).coerceIn(-1.1f, 1.1f)
    val hitY = (powerError + Random.nextFloat() * 0.06f - 0.03f).coerceIn(-1.1f, 1.1f)

    val distFromCenter = hypot(hitX, hitY)
    val distanceMm = (distFromCenter * 300).toInt()

    val points = when {
      distFromCenter <= 0.18f -> 50 // Bullseye!
      distFromCenter <= 0.40f -> 30 // Gold Ring
      distFromCenter <= 0.65f -> 20 // Crimson Ring
      distFromCenter <= 0.95f -> 10 // Blue Outer Ring
      else -> 0 // Off board miss
    }

    val shooterName = if (isP1) player1Name else effectiveP2Name
    val hit = ArrowHit(
      x = hitX,
      y = hitY,
      points = points,
      distanceMm = distanceMm,
      shooter = shooterName,
      isP1 = isP1
    )
    hits.add(hit)

    if (isP1) {
      p1TotalScore += points
    } else {
      p2TotalScore += points
    }

    latestHitSummary = "$shooterName struck $points pts! ($distanceMm mm from bullseye)"

    // Turn alternation & Round resolution
    if (isP1) {
      activeShooterIsP1 = false
      // Reset sliders for P2
      horizontalAim = 0f
      powerSlider = 50f
    } else {
      // Both took a shot for this round! Compare shots in round
      val p1Shot = hits[hits.size - 2]
      val p2Shot = hits.last()
      if (p1Shot.distanceMm < p2Shot.distanceMm) {
        p1RoundsWon++
      } else if (p2Shot.distanceMm < p1Shot.distanceMm) {
        p2RoundsWon++
      }

      if (currentRound >= 3) {
        matchOver = true
        val winner = when {
          p1RoundsWon > p2RoundsWon -> player1Name
          p2RoundsWon > p1RoundsWon -> effectiveP2Name
          p1TotalScore > p2TotalScore -> player1Name
          p2TotalScore > p1TotalScore -> effectiveP2Name
          else -> "DRAW"
        }
        coroutineScope.launch {
          repository.recordGameResult(
            gameId = "archers_duel",
            gameName = "Archer's Duel",
            mode = mode,
            difficulty = difficulty,
            player1Name = player1Name,
            player2Name = effectiveP2Name,
            winner = winner,
            roundsOrScore = "P1: $p1TotalScore pts ($p1RoundsWon wins) | P2: $p2TotalScore pts ($p2RoundsWon wins)",
            scoreNumeric = maxOf(p1TotalScore, p2TotalScore)
          )
        }
      } else {
        currentRound++
        currentWind = Random.nextInt(-15, 16)
        activeShooterIsP1 = true
        horizontalAim = 0f
        powerSlider = 50f
      }
    }
  }

  // Bot Turn Handler
  LaunchedEffect(activeShooterIsP1, matchOver) {
    if (isVsBot && !activeShooterIsP1 && !matchOver) {
      delay(1100) // Bot aims bow
      val windOffset = -currentWind * 1.3f
      val errorRange = when (difficulty) {
        "HARD" -> 3f
        "MEDIUM" -> 8f
        else -> 18f
      }
      val botAim = windOffset + (Random.nextFloat() * errorRange * 2 - errorRange)
      val botPower = 50f + (Random.nextFloat() * errorRange * 2 - errorRange)
      shootArrow(botAim, botPower, isP1 = false)
    }
  }

  fun resetDuel() {
    currentRound = 1
    activeShooterIsP1 = true
    matchOver = false
    p1TotalScore = 0
    p2TotalScore = 0
    p1RoundsWon = 0
    p2RoundsWon = 0
    hits.clear()
    horizontalAim = 0f
    powerSlider = 50f
    currentWind = Random.nextInt(-15, 16)
    latestHitSummary = "Fresh tournament quivers! Line up your aim."
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Archer's Duel",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight
              )
            )
            Text(
              text = if (isVsBot) "Tournament vs $effectiveP2Name" else "2-Player Pass & Play",
              style = MaterialTheme.typography.labelSmall.copy(color = GoldLeaf)
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateHome, modifier = Modifier.testTag("archers_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
          }
        },
        actions = {
          IconButton(onClick = { resetDuel() }, modifier = Modifier.testTag("archers_restart_button")) {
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
        // Duel Scoreboard
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          ArcheryScorecard(
            name = player1Name,
            avatarId = player1AvatarId,
            score = p1TotalScore,
            roundsWon = p1RoundsWon,
            isActive = activeShooterIsP1 && !matchOver,
            color = MaroonPrimary
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "ROUND $currentRound / 3",
              style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = WoodDark
              )
            )
            // Wind condition badge
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(ParchmentLight)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Icon(Icons.Filled.Air, contentDescription = "Wind", tint = InkMuted, modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = if (currentWind == 0) "Dead Calm" else if (currentWind > 0) "+${currentWind} kt East" else "${currentWind} kt West",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = InkBlack)
              )
            }
          }
          ArcheryScorecard(
            name = effectiveP2Name,
            avatarId = player2AvatarId,
            score = p2TotalScore,
            roundsWon = p2RoundsWon,
            isActive = !activeShooterIsP1 && !matchOver,
            color = ForestGreen
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Concentric Archery Target Board (Compose Canvas)
        Box(
          modifier = Modifier
            .size(240.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(ParchmentLight)
            .border(4.dp, WoodEspresso, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.width / 2f

            // Concentric Rings
            // Outer Blue (10 pts)
            drawCircle(color = Color(0xFF3F698C), radius = radius)
            // Crimson Ring (20 pts)
            drawCircle(color = MaroonPrimary, radius = radius * 0.70f)
            // Gold Ring (30 pts)
            drawCircle(color = MustardYellow, radius = radius * 0.45f)
            // Bullseye Ring (50 pts)
            drawCircle(color = GoldLeaf, radius = radius * 0.22f)
            drawCircle(color = WaxSealRed, radius = radius * 0.10f)

            // Inner ring borders
            drawCircle(color = WoodDark.copy(alpha = 0.5f), radius = radius * 0.70f, style = Stroke(width = 1.5f))
            drawCircle(color = WoodDark.copy(alpha = 0.5f), radius = radius * 0.45f, style = Stroke(width = 1.5f))
            drawCircle(color = WoodDark.copy(alpha = 0.5f), radius = radius * 0.22f, style = Stroke(width = 1.5f))

            // Crosshair guidelines
            drawLine(
              color = WoodDark.copy(alpha = 0.25f),
              start = Offset(0f, size.height / 2f),
              end = Offset(size.width, size.height / 2f),
              strokeWidth = 1f
            )
            drawLine(
              color = WoodDark.copy(alpha = 0.25f),
              start = Offset(size.width / 2f, 0f),
              end = Offset(size.width / 2f, size.height),
              strokeWidth = 1f
            )

            // Draw embedded arrows
            hits.forEach { hit ->
              val arrowOffset = Offset(
                x = center.x + (hit.x * radius * 0.95f),
                y = center.y + (hit.y * radius * 0.95f)
              )
              drawCircle(
                color = if (hit.isP1) MaroonPrimary else ForestGreen,
                radius = 6f,
                center = arrowOffset
              )
              drawCircle(
                color = GoldLeaf,
                radius = 2.5f,
                center = arrowOffset
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = latestHitSummary,
          style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = InkBlack
          ),
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Bow Controls & Shooting Area
        if (!matchOver) {
          val isCurrentHuman = if (activeShooterIsP1) true else !isVsBot
          val currentName = if (activeShooterIsP1) player1Name else effectiveP2Name

          ParchmentCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.padding(14.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = if (isCurrentHuman) "$currentName's Bow Turn" else "$currentName is aiming arrow...",
                style = MaterialTheme.typography.titleSmall.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = WoodDark
                )
              )
              Spacer(modifier = Modifier.height(8.dp))

              if (isCurrentHuman) {
                // Aim Slider
                Text(
                  text = "Horizontal Aim: ${horizontalAim.toInt()}°",
                  style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
                )
                Slider(
                  value = horizontalAim,
                  onValueChange = { horizontalAim = it },
                  valueRange = -50f..50f,
                  colors = SliderDefaults.colors(
                    thumbColor = AntiqueBrass,
                    activeTrackColor = WoodDark,
                    inactiveTrackColor = ParchmentDark
                  ),
                  modifier = Modifier.testTag("archers_aim_slider")
                )

                // Power Slider
                Text(
                  text = "Bowstring Tension / Power: ${powerSlider.toInt()}%",
                  style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
                )
                Slider(
                  value = powerSlider,
                  onValueChange = { powerSlider = it },
                  valueRange = 10f..90f,
                  colors = SliderDefaults.colors(
                    thumbColor = MaroonPrimary,
                    activeTrackColor = MaroonPrimary,
                    inactiveTrackColor = ParchmentDark
                  ),
                  modifier = Modifier.testTag("archers_power_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))

                VintageButton(
                  text = "RELEASE ARROW!",
                  onClick = {
                    shootArrow(horizontalAim, powerSlider, isP1 = activeShooterIsP1)
                  },
                  modifier = Modifier.testTag("archers_release_button")
                )
              } else {
                Text(
                  text = "Compensating for crosswind drift and bowstring release angle...",
                  style = MaterialTheme.typography.bodySmall.copy(color = InkMuted),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 16.dp)
                )
              }
            }
          }
        } else {
          // Tournament Winner Card
          ParchmentCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.padding(18.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Trophy",
                tint = GoldLeaf,
                modifier = Modifier.size(44.dp)
              )
              Spacer(modifier = Modifier.height(6.dp))
              val finalWinner = when {
                p1RoundsWon > p2RoundsWon -> player1Name
                p2RoundsWon > p1RoundsWon -> effectiveP2Name
                p1TotalScore > p2TotalScore -> player1Name
                p2TotalScore > p1TotalScore -> effectiveP2Name
                else -> "DRAW"
              }
              Text(
                text = if (finalWinner == "DRAW") "HONORABLE TARGET DRAW!" else "$finalWinner WINS THE ARCHERY CUP!",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = MaroonPrimary
                )
              )
              Text(
                text = "$player1Name: $p1TotalScore pts ($p1RoundsWon rounds won)\n$effectiveP2Name: $p2TotalScore pts ($p2RoundsWon rounds won)",
                style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack),
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(14.dp))
              VintageButton(
                text = "SHOOT NEW TOURNAMENT",
                onClick = { resetDuel() },
                modifier = Modifier.testTag("archers_restart_match_button")
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ArcheryScorecard(
  name: String,
  avatarId: Int,
  score: Int,
  roundsWon: Int,
  isActive: Boolean,
  color: Color
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .background(ParchmentLight)
      .border(
        width = if (isActive) 2.dp else 1.dp,
        color = if (isActive) color else AntiqueBrass,
        shape = RoundedCornerShape(10.dp)
      )
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    VintageAvatarView(avatarId = avatarId, size = 32.dp)
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = name,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = color)
    )
    Text(
      text = "$score pts",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = InkBlack)
    )
    Text(
      text = "$roundsWon rounds won",
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = InkMuted)
    )
  }
}
