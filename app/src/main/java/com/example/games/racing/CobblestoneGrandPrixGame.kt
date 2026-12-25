package com.example.games.racing

import android.graphics.PointF
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.TPWorldRepository
import com.example.ui.components.ParchmentCard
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
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.VintageAvatarView
import com.example.ui.theme.WaxSealRed
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Obstacle / Collectible Entity
data class RoadEntity(
  val id: Long,
  val type: EntityType,
  var lane: Int, // 0: Left, 1: Center, 2: Right
  var xOffsetRatio: Float, // -1f to 1f
  var yPos: Float, // 0f (top) to 1f (bottom)
  val speed: Float = 0f,
  var collected: Boolean = false
)

enum class EntityType {
  RIVAL_CHARIOT,
  HAY_BALE,
  STONE_RUBBLE,
  MUD_PUDDLE,
  GOLD_HORSESHOE,
  IMPERIAL_COIN
}

private const val RACE_DISTANCE_METERS = 1000f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CobblestoneGrandPrixGameScreen(
  mode: String, // "VS_BOT" or "PASS_AND_PLAY"
  difficulty: String, // "EASY", "MEDIUM", "HARD"
  player1Name: String,
  player2Name: String,
  player1AvatarId: Int,
  player2AvatarId: Int,
  repository: TPWorldRepository,
  onNavigateHome: () -> Unit
) {
  val coroutineScope = rememberCoroutineScope()

  // Game Loop State
  var gameState by remember { mutableStateOf("READY") } // READY, RUNNING, PAUSED, FINISHED, CRASHED
  var speedMph by remember { mutableFloatStateOf(0f) }
  val maxSpeed = when (difficulty) {
    "EASY" -> 50f
    "HARD" -> 65f
    else -> 58f
  }
  var boostEnergy by remember { mutableFloatStateOf(100f) }
  var isBoosting by remember { mutableStateOf(false) }

  // Player position: -1f (left edge) to 1f (right edge)
  var playerX by remember { mutableFloatStateOf(0f) }
  var distanceCoveredMeters by remember { mutableFloatStateOf(0f) }
  var wheelsHealth by remember { mutableIntStateOf(3) }
  var score by remember { mutableIntStateOf(0) }
  var raceTimeSeconds by remember { mutableFloatStateOf(0f) }

  // Road scrolling offset (0f to 1f)
  var roadScrollY by remember { mutableFloatStateOf(0f) }

  // Active track entities (Rivals, Obstacles, Collectibles)
  val activeEntities = remember { mutableStateListOf<RoadEntity>() }
  var nextEntityId by remember { mutableStateOf(1L) }

  // Visual shake effect on hit
  var shakeOffset by remember { mutableFloatStateOf(0f) }
  var hitFlash by remember { mutableStateOf(false) }

  // Ranking calculation
  val rivalDistances = remember {
    mutableStateListOf(0f, 0f, 0f) // 3 AI rivals
  }

  // Restart function
  fun restartGame() {
    playerX = 0f
    speedMph = 0f
    distanceCoveredMeters = 0f
    wheelsHealth = 3
    score = 0
    raceTimeSeconds = 0f
    boostEnergy = 100f
    isBoosting = false
    activeEntities.clear()
    rivalDistances[0] = 0f
    rivalDistances[1] = 0f
    rivalDistances[2] = 0f
    gameState = "RUNNING"
  }

  // Main 60 FPS Game Loop
  LaunchedEffect(gameState) {
    if (gameState == "RUNNING") {
      var lastSpawnTime = System.currentTimeMillis()
      var lastFrameTime = System.currentTimeMillis()

      while (gameState == "RUNNING") {
        val now = System.currentTimeMillis()
        val dt = (now - lastFrameTime) / 1000f
        lastFrameTime = now

        raceTimeSeconds += dt

        // Speed acceleration
        val targetSpeed = if (isBoosting && boostEnergy > 0f) maxSpeed * 1.35f else maxSpeed
        if (speedMph < targetSpeed) {
          speedMph += 18f * dt
        } else if (speedMph > targetSpeed) {
          speedMph -= 25f * dt
        }

        // Boost drain / recharge
        if (isBoosting) {
          boostEnergy = (boostEnergy - 35f * dt).coerceAtLeast(0f)
          if (boostEnergy <= 0f) isBoosting = false
        } else {
          boostEnergy = (boostEnergy + 8f * dt).coerceAtMost(100f)
        }

        // Progress distance
        val metersPerSec = (speedMph * 0.447f)
        distanceCoveredMeters += metersPerSec * dt
        score += (metersPerSec * dt * (if (isBoosting) 3f else 1f)).toInt()

        // Update Road Scroll
        roadScrollY = (roadScrollY + (speedMph * 0.015f) * dt) % 1f

        // Advance AI rivals
        rivalDistances[0] += (maxSpeed * 0.92f * 0.447f) * dt
        rivalDistances[1] += (maxSpeed * 0.86f * 0.447f) * dt
        rivalDistances[2] += (maxSpeed * 0.78f * 0.447f) * dt

        // Check Finish Line
        if (distanceCoveredMeters >= RACE_DISTANCE_METERS) {
          gameState = "FINISHED"
          speedMph = 0f
          val finishPlace = 1 + rivalDistances.count { it > distanceCoveredMeters }
          coroutineScope.launch {
            repository.recordGameResult(
              gameId = "arcade_racer",
              gameName = "Cobblestone Grand Prix",
              mode = mode,
              difficulty = difficulty,
              player1Name = player1Name,
              player2Name = if (mode == "VS_BOT") "Imperial Field" else player2Name,
              winner = if (finishPlace == 1) player1Name else "Imperial Rivals",
              roundsOrScore = "${finishPlace}${when(finishPlace) { 1 -> "st"; 2 -> "nd"; 3 -> "rd"; else -> "th" }} Place • $score pts",
              scoreNumeric = score
            )
          }
          break
        }

        // Spawn track obstacles & collectibles periodically
        if (now - lastSpawnTime > (900f - (speedMph * 6f)).coerceAtLeast(450f).toLong()) {
          lastSpawnTime = now
          val lane = Random.nextInt(3)
          val laneXRatio = when (lane) {
            0 -> -0.65f
            1 -> 0f
            else -> 0.65f
          }
          val roll = Random.nextInt(100)
          val type = when {
            roll < 35 -> EntityType.RIVAL_CHARIOT
            roll < 55 -> EntityType.STONE_RUBBLE
            roll < 75 -> EntityType.GOLD_HORSESHOE
            roll < 90 -> EntityType.IMPERIAL_COIN
            else -> EntityType.MUD_PUDDLE
          }
          activeEntities.add(
            RoadEntity(
              id = nextEntityId++,
              type = type,
              lane = lane,
              xOffsetRatio = laneXRatio,
              yPos = -0.1f,
              speed = if (type == EntityType.RIVAL_CHARIOT) 0.35f else 0f
            )
          )
        }

        // Move active entities toward player
        val iterator = activeEntities.iterator()
        while (iterator.hasNext()) {
          val entity = iterator.next()
          val relativeSpeed = (speedMph / maxSpeed) - entity.speed
          entity.yPos += relativeSpeed * 0.9f * dt

          // Collision detection near player position (y ~ 0.75f - 0.88f)
          if (!entity.collected && entity.yPos in 0.70f..0.88f) {
            val dist = kotlin.math.abs(playerX - entity.xOffsetRatio)
            if (dist < 0.38f) {
              entity.collected = true
              when (entity.type) {
                EntityType.RIVAL_CHARIOT, EntityType.STONE_RUBBLE, EntityType.HAY_BALE -> {
                  // Collision damage!
                  wheelsHealth--
                  shakeOffset = 18f
                  hitFlash = true
                  speedMph = (speedMph * 0.5f).coerceAtLeast(10f)
                  if (wheelsHealth <= 0) {
                    gameState = "CRASHED"
                    coroutineScope.launch {
                      repository.recordGameResult(
                        gameId = "arcade_racer",
                        gameName = "Cobblestone Grand Prix",
                        mode = mode,
                        difficulty = difficulty,
                        player1Name = player1Name,
                        player2Name = "Imperial Track",
                        winner = "Track Hazard",
                        roundsOrScore = "${distanceCoveredMeters.toInt()}m reached • $score pts",
                        scoreNumeric = score
                      )
                    }
                  }
                }
                EntityType.GOLD_HORSESHOE -> {
                  boostEnergy = (boostEnergy + 40f).coerceAtMost(100f)
                  score += 250
                }
                EntityType.IMPERIAL_COIN -> {
                  score += 150
                }
                EntityType.MUD_PUDDLE -> {
                  speedMph = (speedMph * 0.75f).coerceAtLeast(15f)
                  shakeOffset = 8f
                }
              }
            }
          }

          // Remove off-screen entities
          if (entity.yPos > 1.2f) {
            iterator.remove()
          }
        }

        // Smooth shake damping
        if (shakeOffset > 0f) {
          shakeOffset = (shakeOffset - 40f * dt).coerceAtLeast(0f)
        }
        if (hitFlash) hitFlash = false

        delay(16L) // ~60 FPS
      }
    }
  }

  // Calculate current standing (1st, 2nd, 3rd, 4th)
  val currentRank = 1 + rivalDistances.count { it > distanceCoveredMeters }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Cobblestone Grand Prix",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MaroonPrimary
              )
            )
            Text(
              text = "Roman Arcade Racer • $player1Name vs Imperial Field",
              style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 10.sp)
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateHome, modifier = Modifier.testTag("arcade_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkBlack)
          }
        },
        actions = {
          if (gameState == "RUNNING") {
            IconButton(onClick = { gameState = "PAUSED" }) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = MaroonPrimary)
            }
          } else if (gameState == "PAUSED") {
            IconButton(onClick = { gameState = "RUNNING" }) {
              Icon(Icons.Filled.PlayArrow, contentDescription = "Resume", tint = ForestGreen)
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ParchmentLight)
      )
    }
  ) { paddingValues ->
    VintageBackground(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // TOP HUD: Durability, Speedometer, Progress & Score
        ParchmentCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
          backgroundColor = ParchmentLight
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Wheels / Durability
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Wheels:",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = InkMuted,
                  fontSize = 10.sp
                )
              )
              Spacer(modifier = Modifier.width(4.dp))
              repeat(3) { index ->
                Icon(
                  imageVector = Icons.Filled.Favorite,
                  contentDescription = null,
                  tint = if (index < wheelsHealth) WaxSealRed else InkMuted.copy(alpha = 0.3f),
                  modifier = Modifier.size(16.dp)
                )
              }
            }

            // Speed & Boost Meter
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Speed, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${speedMph.toInt()} MPH",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Serif,
                  color = if (isBoosting) WaxSealRed else MaroonPrimary
                )
              )
            }

            // Rank
            Surface(
              color = if (currentRank == 1) GoldLeaf.copy(alpha = 0.3f) else ParchmentBase,
              border = BorderStroke(1.dp, if (currentRank == 1) GoldLeaf else ParchmentBorder),
              shape = RoundedCornerShape(4.dp)
            ) {
              Text(
                text = "${currentRank}${when(currentRank) { 1 -> "st"; 2 -> "nd"; 3 -> "rd"; else -> "th" }}",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = MaroonPrimary
                ),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }

            // Score
            Text(
              text = "$score pts",
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = InkBlack
              )
            )
          }

          // Race Progress Line
          val progressRatio = (distanceCoveredMeters / RACE_DISTANCE_METERS).coerceIn(0f, 1f)
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(4.dp)
              .background(ParchmentBorder)
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(progressRatio)
                .height(4.dp)
                .background(ForestGreen)
            )
          }
        }

        // MAIN 2D RACING TRACK CANVAS
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .pointerInput(gameState) {
              if (gameState == "RUNNING") {
                detectDragGestures { change, dragAmount ->
                  change.consume()
                  // Drag finger left/right to steer chariot
                  playerX = (playerX + (dragAmount.x / 180f)).coerceIn(-0.85f, 0.85f)
                }
              }
            }
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height

            // 1. Draw Sidewalks & Crowd Arena (Left & Right)
            drawRect(
              color = Color(0xFF3B2A1E),
              topLeft = Offset(0f, 0f),
              size = Size(canvasW * 0.12f, canvasH)
            )
            drawRect(
              color = Color(0xFF3B2A1E),
              topLeft = Offset(canvasW * 0.88f, 0f),
              size = Size(canvasW * 0.12f, canvasH)
            )

            // Curbs (Stone curbs with Roman alternating red and white trim)
            val curbW = canvasW * 0.03f
            drawRect(
              color = Color(0xFFD4AF37),
              topLeft = Offset(canvasW * 0.12f, 0f),
              size = Size(curbW, canvasH)
            )
            drawRect(
              color = Color(0xFFD4AF37),
              topLeft = Offset(canvasW * 0.85f, 0f),
              size = Size(curbW, canvasH)
            )

            // 2. Draw Cobblestone Track
            val trackX = canvasW * 0.15f
            val trackW = canvasW * 0.70f
            drawRect(
              color = Color(0xFF6B5B4E),
              topLeft = Offset(trackX, 0f),
              size = Size(trackW, canvasH)
            )

            // Scrolling Cobblestone grid lines
            val rowHeight = canvasH * 0.08f
            val yOffset = roadScrollY * rowHeight
            var curY = -rowHeight + yOffset
            while (curY < canvasH + rowHeight) {
              drawLine(
                color = Color(0xFF4A3C32),
                start = Offset(trackX, curY),
                end = Offset(trackX + trackW, curY),
                strokeWidth = 2f
              )
              curY += rowHeight
            }

            // Lane Dividers (Dashed stone markers)
            val lane1X = trackX + (trackW * 0.33f)
            val lane2X = trackX + (trackW * 0.66f)
            var dashY = -rowHeight + yOffset
            while (dashY < canvasH + rowHeight) {
              drawLine(
                color = Color(0xFFDCD2C0).copy(alpha = 0.5f),
                start = Offset(lane1X, dashY),
                end = Offset(lane1X, dashY + (rowHeight * 0.45f)),
                strokeWidth = 3f
              )
              drawLine(
                color = Color(0xFFDCD2C0).copy(alpha = 0.5f),
                start = Offset(lane2X, dashY),
                end = Offset(lane2X, dashY + (rowHeight * 0.45f)),
                strokeWidth = 3f
              )
              dashY += rowHeight
            }

            // 3. Draw Track Entities (Rivals, Obstacles, Collectibles)
            activeEntities.forEach { entity ->
              val entityScreenX = trackX + (trackW / 2f) + (entity.xOffsetRatio * (trackW * 0.40f))
              val entityScreenY = entity.yPos * canvasH

              when (entity.type) {
                EntityType.RIVAL_CHARIOT -> {
                  // Rival Roman Chariot (Crimson body, gold wheels)
                  drawRoundRect(
                    color = Color(0xFF800000),
                    topLeft = Offset(entityScreenX - 22f, entityScreenY - 32f),
                    size = Size(44f, 64f),
                    cornerRadius = CornerRadius(8f, 8f)
                  )
                  // Two rival horses in front
                  drawCircle(Color(0xFF4A3000), 12f, Offset(entityScreenX - 12f, entityScreenY - 44f))
                  drawCircle(Color(0xFF4A3000), 12f, Offset(entityScreenX + 12f, entityScreenY - 44f))
                  // Golden rim
                  drawRect(Color(0xFFD4AF37), Offset(entityScreenX - 22f, entityScreenY - 10f), Size(44f, 6f))
                }
                EntityType.STONE_RUBBLE -> {
                  drawCircle(Color(0xFF333333), 16f, Offset(entityScreenX, entityScreenY))
                  drawCircle(Color(0xFF555555), 11f, Offset(entityScreenX - 6f, entityScreenY - 4f))
                }
                EntityType.HAY_BALE -> {
                  drawRoundRect(
                    color = Color(0xFFDAA520),
                    topLeft = Offset(entityScreenX - 18f, entityScreenY - 14f),
                    size = Size(36f, 28f),
                    cornerRadius = CornerRadius(4f, 4f)
                  )
                }
                EntityType.GOLD_HORSESHOE -> {
                  drawCircle(Color(0xFFFFD700), 14f, Offset(entityScreenX, entityScreenY), style = Stroke(5f))
                  drawCircle(Color(0xFFFFEA70), 8f, Offset(entityScreenX, entityScreenY))
                }
                EntityType.IMPERIAL_COIN -> {
                  drawCircle(Color(0xFFFFD700), 11f, Offset(entityScreenX, entityScreenY))
                  drawCircle(Color(0xFFB8860B), 7f, Offset(entityScreenX, entityScreenY))
                }
                EntityType.MUD_PUDDLE -> {
                  drawOval(
                    color = Color(0xFF3E2723).copy(alpha = 0.7f),
                    topLeft = Offset(entityScreenX - 24f, entityScreenY - 14f),
                    size = Size(48f, 28f)
                  )
                }
              }
            }

            // 4. Draw Player Chariot
            val playerScreenX = (trackX + (trackW / 2f) + (playerX * (trackW * 0.40f))) + shakeOffset
            val playerScreenY = canvasH * 0.78f

            // Boost trail flames
            if (isBoosting) {
              drawCircle(Color(0xFFFF4500), 20f, Offset(playerScreenX, playerScreenY + 45f))
              drawCircle(Color(0xFFFFD700), 12f, Offset(playerScreenX, playerScreenY + 40f))
            }

            // Chariot Body (Imperial Forest Green / Gold)
            drawRoundRect(
              color = Color(0xFF1B4D3E),
              topLeft = Offset(playerScreenX - 24f, playerScreenY - 34f),
              size = Size(48f, 68f),
              cornerRadius = CornerRadius(10f, 10f)
            )
            // Gold Inlay
            drawRoundRect(
              color = Color(0xFFD4AF37),
              topLeft = Offset(playerScreenX - 20f, playerScreenY - 30f),
              size = Size(40f, 60f),
              cornerRadius = CornerRadius(8f, 8f),
              style = Stroke(3f)
            )
            // Chariot Driver (Pawn marker)
            drawCircle(Color(0xFFD4AF37), 11f, Offset(playerScreenX, playerScreenY - 8f))

            // Two White Galloping Steeds in Front
            drawCircle(Color(0xFFFAF0E6), 14f, Offset(playerScreenX - 15f, playerScreenY - 48f))
            drawCircle(Color(0xFFFAF0E6), 14f, Offset(playerScreenX + 15f, playerScreenY - 48f))
            // Reins
            drawLine(Color(0xFF8B4513), Offset(playerScreenX - 10f, playerScreenY - 18f), Offset(playerScreenX - 15f, playerScreenY - 48f), 2f)
            drawLine(Color(0xFF8B4513), Offset(playerScreenX + 10f, playerScreenY - 18f), Offset(playerScreenX + 15f, playerScreenY - 48f), 2f)

            // Hit Flash Overlay
            if (hitFlash) {
              drawRect(Color.Red.copy(alpha = 0.35f))
            }
          }

          // READY OVERLAY
          if (gameState == "READY") {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f)),
              contentAlignment = Alignment.Center
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(24.dp)
              ) {
                Text(
                  text = "COBBLESTONE GRAND PRIX",
                  style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = GoldLeaf,
                    textAlign = TextAlign.Center
                  )
                )
                Text(
                  text = "Race your chariot 1,000 meters through the Imperial Circus!\nSteer with touch-drag or buttons. Avoid rubble and carts.\nCollect horseshoes and hit WHIP BOOST for victory!",
                  style = MaterialTheme.typography.bodyMedium.copy(
                    color = ParchmentLight,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Serif
                  )
                )
                Spacer(modifier = Modifier.height(8.dp))
                VintageButton(
                  text = "Spur the Steeds!",
                  onClick = { restartGame() },
                  color = MaroonPrimary,
                  leadingIcon = Icons.Filled.PlayArrow,
                  modifier = Modifier.testTag("start_grand_prix_button")
                )
              }
            }
          }

          // PAUSED OVERLAY
          if (gameState == "PAUSED") {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f)),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                  text = "RACE PAUSED",
                  style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = GoldLeaf
                  )
                )
                VintageButton(
                  text = "Resume Gallop",
                  onClick = { gameState = "RUNNING" },
                  color = ForestGreen,
                  leadingIcon = Icons.Filled.PlayArrow
                )
              }
            }
          }
        }

        // BOTTOM CONTROLS: Steer Left, Whip Boost, Steer Right
        ParchmentCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
          backgroundColor = WoodDark
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Steer Left Button
            Surface(
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable {
                  if (gameState == "RUNNING") {
                    playerX = (playerX - 0.28f).coerceAtLeast(-0.85f)
                  }
                },
              color = WoodWarm,
              shape = CircleShape,
              border = BorderStroke(2.dp, GoldLeaf)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Steer Left", tint = GoldLeaf, modifier = Modifier.size(32.dp))
              }
            }

            // WHIP BOOST BUTTON
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Surface(
                modifier = Modifier
                  .height(54.dp)
                  .width(130.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    if (gameState == "RUNNING" && boostEnergy > 20f) {
                      isBoosting = true
                    }
                  },
                color = if (boostEnergy > 20f) WaxSealRed else WoodMedium,
                border = BorderStroke(2.dp, if (boostEnergy > 20f) GoldLeaf else ParchmentBorder),
                shape = RoundedCornerShape(12.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxSize(),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(Icons.Filled.Bolt, contentDescription = null, tint = GoldLeaf)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = if (isBoosting) "BOOSTING!" else "WHIP!",
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = ParchmentLight,
                      fontFamily = FontFamily.Serif
                    )
                  )
                }
              }

              // Boost Energy Meter
              Spacer(modifier = Modifier.height(4.dp))
              Box(
                modifier = Modifier
                  .width(130.dp)
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(Color.Black.copy(alpha = 0.5f))
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth(boostEnergy / 100f)
                    .height(6.dp)
                    .background(if (boostEnergy > 25f) GoldLeaf else WaxSealRed)
                )
              }
            }

            // Steer Right Button
            Surface(
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable {
                  if (gameState == "RUNNING") {
                    playerX = (playerX + 0.28f).coerceAtMost(0.85f)
                  }
                },
              color = WoodWarm,
              shape = CircleShape,
              border = BorderStroke(2.dp, GoldLeaf)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ArrowForward, contentDescription = "Steer Right", tint = GoldLeaf, modifier = Modifier.size(32.dp))
              }
            }
          }
        }
      }
    }
  }

  // FINISHED DIALOG (VICTORY OR PODIUM)
  if (gameState == "FINISHED") {
    val finishPlace = 1 + rivalDistances.count { it > distanceCoveredMeters }
    val isWin = finishPlace == 1

    AlertDialog(
      onDismissRequest = {},
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = if (isWin) GoldLeaf else MaroonPrimary,
            modifier = Modifier.size(28.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isWin) "VICTORY AT THE ARCH!" else "RACE FINISHED: ${finishPlace}${when(finishPlace) { 1 -> "st"; 2 -> "nd"; 3 -> "rd"; else -> "th" }} PLACE",
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = MaroonPrimary
            )
          )
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = if (isWin)
              "By Jupiter! $player1Name's chariot surged across the Colosseum arch in 1st Place to claim the golden laurel wreath!"
            else
              "$player1Name completed the 1,000 meter race in $finishPlace place behind the Imperial field.",
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif, color = InkBlack)
          )
          Surface(
            color = ParchmentBase,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Total Score: $score points", fontWeight = FontWeight.Bold, color = MaroonPrimary)
              Text("Top Speed: ${maxSpeed.toInt()} MPH", color = InkBlack, fontSize = 12.sp)
              Text("Race Time: ${raceTimeSeconds.toInt()} seconds", color = InkBlack, fontSize = 12.sp)
              Text("Wheels Remaining: $wheelsHealth / 3", color = ForestGreen, fontSize = 12.sp)
            }
          }
        }
      },
      confirmButton = {
        VintageButton(
          text = "Race Again",
          onClick = { restartGame() },
          color = MaroonPrimary,
          leadingIcon = Icons.Filled.Refresh
        )
      },
      dismissButton = {
        TextButton(onClick = onNavigateHome) {
          Text("Return to Parlor", style = MaterialTheme.typography.labelMedium.copy(color = InkMuted))
        }
      },
      containerColor = ParchmentLight
    )
  }

  // CRASHED DIALOG
  if (gameState == "CRASHED") {
    AlertDialog(
      onDismissRequest = {},
      title = {
        Text(
          text = "CHARIOT OVERTURNED!",
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = WaxSealRed
          )
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Your chariot's spoke wheels gave way after colliding with track hazards! The pit crew has towed you back to the paddock.",
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif, color = InkBlack)
          )
          Text("Distance reached: ${distanceCoveredMeters.toInt()} meters", fontWeight = FontWeight.Bold, color = InkBlack)
          Text("Score recorded: $score pts", color = MaroonPrimary)
        }
      },
      confirmButton = {
        VintageButton(
          text = "New Chariot (Retry)",
          onClick = { restartGame() },
          color = MaroonPrimary,
          leadingIcon = Icons.Filled.Refresh
        )
      },
      dismissButton = {
        TextButton(onClick = onNavigateHome) {
          Text("Return to Parlor", style = MaterialTheme.typography.labelMedium.copy(color = InkMuted))
        }
      },
      containerColor = ParchmentLight
    )
  }
}
