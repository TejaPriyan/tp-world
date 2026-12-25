package com.example.games.shooting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import kotlin.random.Random

private const val GALLERY_ROUND_SECONDS = 25

enum class TargetType(val title: String, val points: Int, val color: Color) {
  BULLSEYE("Bullseye", 10, WaxSealRed),
  GOLDEN_DUCK("Golden Duck", 25, GoldLeaf),
  CARNIVAL_STAR("Carnival Star", 15, MustardYellow)
}

data class ActiveTarget(
  val slotIndex: Int,
  val type: TargetType,
  val expiryTime: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShootingGalleryScreen(
  mode: String, // "PASS_AND_PLAY" or "VS_BOT" (Solo High Score)
  difficulty: String,
  player1Name: String,
  player2Name: String,
  player1AvatarId: Int,
  player2AvatarId: Int,
  repository: TPWorldRepository,
  onNavigateHome: () -> Unit
) {
  val isSolo = mode == "VS_BOT" // In carnival shooting, VS_BOT functions as Solo High Score mode
  val effectiveP2Name = if (isSolo) "Solo Target Range" else player2Name

  // States: INTRO, P1_SHOOTING, PASS_TO_P2, P2_SHOOTING, GAME_OVER
  var gameState by remember { mutableStateOf("INTRO") }
  var secondsLeft by remember { mutableIntStateOf(GALLERY_ROUND_SECONDS) }

  var p1Score by remember { mutableIntStateOf(0) }
  var p2Score by remember { mutableIntStateOf(0) }
  var hitFeedback by remember { mutableStateOf<String?>(null) }
  var activeTargets = remember { mutableStateMapOf<Int, ActiveTarget>() }

  val coroutineScope = rememberCoroutineScope()

  // Game Loop for spawning and clearing targets
  LaunchedEffect(gameState) {
    if (gameState == "P1_SHOOTING" || gameState == "P2_SHOOTING") {
      secondsLeft = GALLERY_ROUND_SECONDS
      activeTargets.clear()

      while (secondsLeft > 0 && (gameState == "P1_SHOOTING" || gameState == "P2_SHOOTING")) {
        // Spawn 1-2 targets if slots available
        val availableSlots = (0..8).filter { !activeTargets.containsKey(it) }
        if (availableSlots.isNotEmpty() && activeTargets.size < 4) {
          val randomSlot = availableSlots.random()
          val roll = Random.nextInt(100)
          val type = when {
            roll < 25 -> TargetType.GOLDEN_DUCK
            roll < 60 -> TargetType.CARNIVAL_STAR
            else -> TargetType.BULLSEYE
          }
          activeTargets[randomSlot] = ActiveTarget(
            slotIndex = randomSlot,
            type = type,
            expiryTime = System.currentTimeMillis() + 1600
          )
        }

        delay(350)
        // Clean expired targets
        val now = System.currentTimeMillis()
        val expired = activeTargets.filter { it.value.expiryTime <= now }.keys
        expired.forEach { activeTargets.remove(it) }

        // Second decrement every 1000ms
      }
    }
  }

  // Timer countdown
  LaunchedEffect(gameState) {
    if (gameState == "P1_SHOOTING" || gameState == "P2_SHOOTING") {
      while (secondsLeft > 0 && (gameState == "P1_SHOOTING" || gameState == "P2_SHOOTING")) {
        delay(1000)
        secondsLeft--
      }
      if (gameState == "P1_SHOOTING") {
        if (isSolo) {
          gameState = "GAME_OVER"
          coroutineScope.launch {
            repository.recordGameResult(
              gameId = "shooting_gallery",
              gameName = "Carnival Shooting Gallery",
              mode = "VS_BOT",
              difficulty = difficulty,
              player1Name = player1Name,
              player2Name = "Solo Record",
              winner = player1Name,
              roundsOrScore = "$p1Score points",
              scoreNumeric = p1Score
            )
          }
        } else {
          gameState = "PASS_TO_P2"
        }
      } else if (gameState == "P2_SHOOTING") {
        gameState = "GAME_OVER"
        val winner = when {
          p1Score > p2Score -> player1Name
          p2Score > p1Score -> player2Name
          else -> "DRAW"
        }
        coroutineScope.launch {
          repository.recordGameResult(
            gameId = "shooting_gallery",
            gameName = "Carnival Shooting Gallery",
            mode = "PASS_AND_PLAY",
            difficulty = null,
            player1Name = player1Name,
            player2Name = player2Name,
            winner = winner,
            roundsOrScore = "P1: $p1Score pts | P2: $p2Score pts",
            scoreNumeric = maxOf(p1Score, p2Score)
          )
        }
      }
    }
  }

  fun onTargetTap(slot: Int) {
    val target = activeTargets[slot] ?: return
    activeTargets.remove(slot)

    val currentShooterIsP1 = gameState == "P1_SHOOTING"
    if (currentShooterIsP1) {
      p1Score += target.type.points
    } else {
      p2Score += target.type.points
    }

    hitFeedback = "CLACK! +${target.type.points} pts (${target.type.title})"
  }

  fun restartGame() {
    p1Score = 0
    p2Score = 0
    secondsLeft = GALLERY_ROUND_SECONDS
    activeTargets.clear()
    hitFeedback = null
    gameState = "P1_SHOOTING"
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Carnival Shooting Gallery",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight
              )
            )
            Text(
              text = if (isSolo) "Solo Fairground High Score" else "2-Player Alternate Rounds",
              style = MaterialTheme.typography.labelSmall.copy(color = GoldLeaf)
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateHome, modifier = Modifier.testTag("gallery_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ParchmentLight)
          }
        },
        actions = {
          IconButton(onClick = { restartGame() }, modifier = Modifier.testTag("gallery_restart_button")) {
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
        // Score Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          ShootingScorecard(
            name = player1Name,
            avatarId = player1AvatarId,
            score = p1Score,
            isActive = gameState == "P1_SHOOTING",
            color = MaroonPrimary
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${secondsLeft}s",
              style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MaroonPrimary
              )
            )
            Text(
              text = "TIME LEFT",
              style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
            )
          }
          if (!isSolo) {
            ShootingScorecard(
              name = player2Name,
              avatarId = player2AvatarId,
              score = p2Score,
              isActive = gameState == "P2_SHOOTING",
              color = ForestGreen
            )
          } else {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(ParchmentLight)
                .border(1.dp, AntiqueBrass, RoundedCornerShape(8.dp))
                .padding(8.dp)
            ) {
              Text(
                text = "Target: 150+",
                style = MaterialTheme.typography.labelSmall.copy(color = GoldLeaf, fontWeight = FontWeight.Bold)
              )
              Text(
                text = "Carnival Trophy",
                style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 9.sp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Wooden Fairground Booth Frame (3x3 Target Grid)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
              Brush.verticalGradient(
                colors = listOf(WoodDark, WoodEspresso)
              )
            )
            .border(3.dp, AntiqueBrass, RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Fairground Canopy banner
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaroonPrimary, RoundedCornerShape(6.dp))
                .padding(vertical = 4.dp),
              horizontalArrangement = Arrangement.Center
            ) {
              Text(
                text = "★ CARNIVAL SIDESHOW GALLERY ★",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ParchmentLight,
                  letterSpacing = 1.sp
                )
              )
            }

            // 3 Shelves of 3 Slots
            for (row in 0..2) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                for (col in 0..2) {
                  val slotIndex = row * 3 + col
                  val target = activeTargets[slotIndex]
                  GalleryTargetSlot(
                    target = target,
                    modifier = Modifier
                      .weight(1f)
                      .aspectRatio(1f)
                      .testTag("gallery_slot_$slotIndex"),
                    onTap = { onTargetTap(slotIndex) }
                  )
                }
              }
              // Wooden shelf plank
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .background(WoodMedium, RoundedCornerShape(4.dp))
                  .border(1.dp, AntiqueBrass, RoundedCornerShape(4.dp))
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Feedback Text
        hitFeedback?.let { msg ->
          Text(
            text = msg,
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = MaroonPrimary
            ),
            textAlign = TextAlign.Center
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Overlay Game State Cards
        when (gameState) {
          "INTRO" -> {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "READY ON THE FIRING LINE",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = WoodDark
                  )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Targets pop up across the shelves for a brief instant! Tap them before they drop:\n• Bullseye (+10 pts)\n• Carnival Star (+15 pts)\n• Golden Duck (+25 pts)",
                  style = MaterialTheme.typography.bodySmall.copy(color = InkBlack),
                  textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                VintageButton(
                  text = if (isSolo) "START SOLO ROUND" else "START $player1Name'S ROUND",
                  onClick = { gameState = "P1_SHOOTING" },
                  modifier = Modifier.testTag("gallery_start_round_button")
                )
              }
            }
          }

          "PASS_TO_P2" -> {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "HALF TIME: PASS DEVICE",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaroonPrimary
                  )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "$player1Name finished with $p1Score points!\nPass the rifle to $player2Name.",
                  style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack),
                  textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                VintageButton(
                  text = "START $player2Name'S ROUND",
                  onClick = { gameState = "P2_SHOOTING" },
                  modifier = Modifier.testTag("gallery_start_p2_round")
                )
              }
            }
          }

          "GAME_OVER" -> {
            ParchmentCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = "Trophy",
                  tint = GoldLeaf,
                  modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (isSolo) {
                  Text(
                    text = "TARGET RANGE COMPLETED!",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = MaroonPrimary
                    )
                  )
                  Text(
                    text = "$player1Name scored $p1Score points!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack)
                  )
                } else {
                  val winner = when {
                    p1Score > p2Score -> player1Name
                    p2Score > p1Score -> player2Name
                    else -> "DRAW"
                  }
                  Text(
                    text = if (winner == "DRAW") "TIE SHARPSHOOTING SCORE!" else "$winner WINS THE PRIZE!",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = MaroonPrimary
                    )
                  )
                  Text(
                    text = "$player1Name: $p1Score pts  •  $player2Name: $p2Score pts",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack)
                  )
                }
                Spacer(modifier = Modifier.height(14.dp))
                VintageButton(
                  text = "PLAY AGAIN",
                  onClick = { restartGame() },
                  modifier = Modifier.testTag("gallery_play_again_button")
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
private fun GalleryTargetSlot(
  target: ActiveTarget?,
  modifier: Modifier = Modifier,
  onTap: () -> Unit
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(ParchmentDark.copy(alpha = 0.4f))
      .border(1.dp, AntiqueBrass.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(color = GoldLeaf),
        enabled = target != null,
        onClick = onTap
      ),
    contentAlignment = Alignment.Center
  ) {
    if (target != null) {
      Box(
        modifier = Modifier
          .fillMaxSize(0.85f)
          .shadow(3.dp, CircleShape)
          .clip(CircleShape)
          .background(target.type.color)
          .border(2.dp, GoldLeaf, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = when (target.type) {
              TargetType.GOLDEN_DUCK -> Icons.Filled.Star
              TargetType.CARNIVAL_STAR -> Icons.Filled.Star
              TargetType.BULLSEYE -> Icons.Filled.TrackChanges
            },
            contentDescription = target.type.title,
            tint = ParchmentLight,
            modifier = Modifier.size(24.dp)
          )
          Text(
            text = "+${target.type.points}",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 9.sp,
              color = ParchmentLight
            )
          )
        }
      }
    }
  }
}

@Composable
private fun ShootingScorecard(
  name: String,
  avatarId: Int,
  score: Int,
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
  }
}
