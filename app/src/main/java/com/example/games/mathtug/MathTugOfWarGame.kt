package com.example.games.mathtug

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import com.example.ui.components.VintageBackground
import com.example.ui.components.WaxSealResult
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
import com.example.ui.theme.VintageAvatarView
import com.example.ui.theme.WaxSealRed
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodEspresso
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class MathProblem(
  val prompt: String,
  val answer: Int,
  val choices: List<Int>
)

fun generateProblem(): MathProblem {
  val op = listOf("+", "-", "×").random()
  val a: Int
  val b: Int
  val ans: Int

  when (op) {
    "+" -> {
      a = (3..30).random()
      b = (3..30).random()
      ans = a + b
    }
    "-" -> {
      a = (10..40).random()
      b = (2..a).random()
      ans = a - b
    }
    else -> {
      a = (2..12).random()
      b = (2..9).random()
      ans = a * b
    }
  }

  val wrongOffsets = listOf(-3, -2, -1, 1, 2, 3, 10, -10).shuffled()
  val choices = mutableSetOf(ans)
  for (offset in wrongOffsets) {
    val wrong = ans + offset
    if (wrong >= 0) choices.add(wrong)
    if (choices.size == 4) break
  }

  return MathProblem("$a $op $b", ans, choices.toList().shuffled())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathTugOfWarScreen(
  mode: String, // "PASS_AND_PLAY" or "VS_BOT"
  difficulty: String, // "EASY", "MEDIUM", "HARD"
  player1Name: String,
  player2Name: String,
  player1AvatarId: Int = 0,
  player2AvatarId: Int = 1,
  repository: TPWorldRepository,
  onNavigateHome: () -> Unit
) {
  val coroutineScope = rememberCoroutineScope()

  // Rope position: -5 (P1 wins) to +5 (P2/Bot wins), 0 is middle
  var ropePosition by remember { mutableIntStateOf(0) }
  var isGameOver by remember { mutableStateOf(false) }
  var winnerName by remember { mutableStateOf<String?>(null) }

  // Problems for active player(s)
  var p1Problem by remember { mutableStateOf(generateProblem()) }
  var p2Problem by remember { mutableStateOf(generateProblem()) }

  var p1Penalty by remember { mutableStateOf(false) }
  var p2Penalty by remember { mutableStateOf(false) }

  val maxPull = 5

  fun checkWin() {
    if (ropePosition <= -maxPull) {
      isGameOver = true
      winnerName = player1Name
      coroutineScope.launch {
        repository.recordGameResult(
          gameId = "math_tug",
          gameName = "Math Tug of War",
          mode = mode,
          difficulty = difficulty,
          player1Name = player1Name,
          player2Name = player2Name,
          winner = player1Name,
          roundsOrScore = "Pulled $maxPull knots",
          scoreNumeric = maxPull
        )
      }
    } else if (ropePosition >= maxPull) {
      isGameOver = true
      winnerName = player2Name
      coroutineScope.launch {
        repository.recordGameResult(
          gameId = "math_tug",
          gameName = "Math Tug of War",
          mode = mode,
          difficulty = difficulty,
          player1Name = player1Name,
          player2Name = player2Name,
          winner = player2Name,
          roundsOrScore = "Pulled $maxPull knots",
          scoreNumeric = maxPull
        )
      }
    }
  }

  // Bot solver simulation loop
  LaunchedEffect(isGameOver) {
    if (mode == "VS_BOT") {
      while (!isGameOver) {
        val delayTime = when (difficulty) {
          "HARD" -> (1200L..1800L).random()
          "MEDIUM" -> (2100L..2900L).random()
          else -> (3200L..4200L).random()
        }
        delay(delayTime)

        if (!isGameOver) {
          // Bot answer accuracy check
          val botSucceeds = when (difficulty) {
            "HARD" -> true
            "MEDIUM" -> (1..100).random() <= 85
            else -> (1..100).random() <= 65
          }

          if (botSucceeds) {
            ropePosition = (ropePosition + 1).coerceAtMost(maxPull)
            checkWin()
          } else {
            // bot missed, brief freeze
            delay(1200L)
          }
        }
      }
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Math Tug of War",
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight
              )
            )
            Text(
              text = if (mode == "VS_BOT") "vs $player2Name ($difficulty)" else "$player1Name vs $player2Name",
              style = MaterialTheme.typography.bodySmall.copy(
                color = ParchmentDark.copy(alpha = 0.8f)
              )
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateHome,
            modifier = Modifier.testTag("nav_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = ParchmentLight
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = WoodDark)
      )
    }
  ) { padding ->
    VintageBackground(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // ROPE TUG ARENA
        ParchmentCard(
          modifier = Modifier.fillMaxWidth(),
          backgroundColor = WoodDark,
          borderColor = GoldLeaf,
          elevation = 6.dp
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Player score tags
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(
                color = MaroonPrimary,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, GoldLeaf)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  VintageAvatarView(
                    avatarId = player1AvatarId,
                    size = 20.dp,
                    showBorder = false
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = player1Name,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = ParchmentLight
                    )
                  )
                }
              }

              Text(
                text = "Pull $maxPull Knots",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = GoldLeaf,
                  fontFamily = FontFamily.Serif
                )
              )

              Surface(
                color = ForestGreen,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, GoldLeaf)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = player2Name,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = ParchmentLight
                    )
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  VintageAvatarView(
                    avatarId = player2AvatarId,
                    size = 20.dp,
                    showBorder = false
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // The Vintage Braided Rope Visual
            val animatedPosition by animateFloatAsState(
              targetValue = ropePosition.toFloat(),
              animationSpec = spring(),
              label = "ropePos"
            )

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WoodEspresso)
                .drawBehind {
                  // Braided hemp rope line
                  val midY = size.height / 2
                  drawLine(
                    color = Color(0xFFC49A58),
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 8.dp.toPx()
                  )
                  // Center line marker
                  drawLine(
                    color = GoldLeaf.copy(alpha = 0.5f),
                    start = Offset(size.width / 2, 0f),
                    end = Offset(size.width / 2, size.height),
                    strokeWidth = 2.dp.toPx()
                  )
                },
              contentAlignment = Alignment.Center
            ) {
              // Sliding Red Wax Ribbon Knot
              // range: -5 to +5 maps to offset
              val normalizedFraction = (animatedPosition / maxPull.toFloat()).coerceIn(-1f, 1f)
              val horizontalOffset = (normalizedFraction * 130).dp

              Box(
                modifier = Modifier
                  .offset(x = horizontalOffset)
                  .size(34.dp)
                  .shadow(4.dp, CircleShape)
                  .background(
                    brush = Brush.radialGradient(
                      listOf(WaxSealRed, Color(0xFF5E0E12))
                    ),
                    shape = CircleShape
                  )
                  .border(2.dp, GoldLeaf, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = if (ropePosition == 0) "0" else (if (ropePosition < 0) "◀${-ropePosition}" else "${ropePosition}▶"),
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = ParchmentLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                  )
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Knots gauge
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "P1 Goal (-$maxPull)",
                style = MaterialTheme.typography.labelSmall.copy(color = ParchmentDark, fontSize = 9.sp)
              )
              Text(
                text = "Center",
                style = MaterialTheme.typography.labelSmall.copy(color = ParchmentDark, fontSize = 9.sp)
              )
              Text(
                text = "P2 Goal (+$maxPull)",
                style = MaterialTheme.typography.labelSmall.copy(color = ParchmentDark, fontSize = 9.sp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isGameOver) {
          WaxSealResult(
            title = "$winnerName Triumphs!",
            subtitle = "Successfully pulled the rope across the line of glory!",
            isVictory = winnerName == player1Name,
            onPlayAgain = {
              ropePosition = 0
              isGameOver = false
              winnerName = null
              p1Problem = generateProblem()
              p2Problem = generateProblem()
            },
            onHome = onNavigateHome
          )
        } else {
          // Player Arithmetic Tablet
          ParchmentCard(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            backgroundColor = ParchmentLight,
            elevation = 6.dp
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Text(
                text = "$player1Name: Solve To Pull!",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = MaroonPrimary
                )
              )

              Spacer(modifier = Modifier.height(12.dp))

              // Slate blackboard arithmetic equation
              Box(
                modifier = Modifier
                  .size(width = 200.dp, height = 70.dp)
                  .shadow(4.dp, RoundedCornerShape(10.dp))
                  .clip(RoundedCornerShape(10.dp))
                  .background(WoodDark)
                  .border(2.dp, WoodWarm, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = p1Problem.prompt,
                  style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentLight,
                    letterSpacing = 2.sp
                  )
                )
              }

              if (p1Penalty) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Missed! 1s Penalty...",
                  style = MaterialTheme.typography.bodySmall.copy(color = WaxSealRed)
                )
              }

              Spacer(modifier = Modifier.height(24.dp))

              // 4 Tactile Wooden Answer Stones
              Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                val chunkedChoices = p1Problem.choices.chunked(2)
                chunkedChoices.forEach { rowChoices ->
                  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowChoices.forEach { choice ->
                      Box(
                        modifier = Modifier
                          .size(width = 110.dp, height = 50.dp)
                          .shadow(3.dp, RoundedCornerShape(8.dp))
                          .clip(RoundedCornerShape(8.dp))
                          .background(
                            brush = Brush.verticalGradient(
                              listOf(ParchmentLight, ParchmentBase)
                            )
                          )
                          .border(1.5.dp, ParchmentBorder, RoundedCornerShape(8.dp))
                          .clickable(enabled = !p1Penalty) {
                            if (choice == p1Problem.answer) {
                              ropePosition = (ropePosition - 1).coerceAtLeast(-maxPull)
                              p1Problem = generateProblem()
                              checkWin()
                            } else {
                              coroutineScope.launch {
                                p1Penalty = true
                                delay(1200L)
                                p1Penalty = false
                              }
                            }
                          },
                        contentAlignment = Alignment.Center
                      ) {
                        Text(
                          text = choice.toString(),
                          style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = InkBlack
                          )
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
