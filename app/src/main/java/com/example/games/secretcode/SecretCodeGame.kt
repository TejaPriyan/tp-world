package com.example.games.secretcode

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.ui.components.WaxSealResult
import com.example.ui.components.WoodenTile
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

data class GuessFeedback(
  val guess: String,
  val exactMatches: Int, // Bull: correct digit and position
  val partialMatches: Int, // Cow: correct digit, wrong position
  val guesser: String,
  val avatarId: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretCodeGameScreen(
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

  // Game Phases: "SETUP_P1", "SETUP_P2", "PLAYING", "GAMEOVER"
  var currentPhase by remember { mutableStateOf("SETUP_P1") }

  var p1SecretCode by remember { mutableStateOf("") }
  var p2SecretCode by remember { mutableStateOf("") }

  var setupDigits by remember { mutableStateOf(mutableListOf<Int>()) }
  var isCodeHidden by remember { mutableStateOf(true) }

  var isPlayer1Turn by remember { mutableStateOf(true) }
  var currentGuessDigits by remember { mutableStateOf(mutableListOf<Int>()) }
  val guessHistory = remember { mutableStateListOf<GuessFeedback>() }
  var botIsThinking by remember { mutableStateOf(false) }

  var winnerName by remember { mutableStateOf<String?>(null) }
  var validationMsg by remember { mutableStateOf<String?>(null) }

  fun evaluateGuess(guess: String, target: String): Pair<Int, Int> {
    var exact = 0
    val targetUnmatched = mutableListOf<Char>()
    val guessUnmatched = mutableListOf<Char>()

    for (i in 0 until 4) {
      if (guess[i] == target[i]) {
        exact++
      } else {
        targetUnmatched.add(target[i])
        guessUnmatched.add(guess[i])
      }
    }

    var partial = 0
    for (ch in guessUnmatched) {
      if (targetUnmatched.contains(ch)) {
        partial++
        targetUnmatched.remove(ch)
      }
    }

    return Pair(exact, partial)
  }

  fun resetGame() {
    currentPhase = "SETUP_P1"
    p1SecretCode = ""
    p2SecretCode = ""
    setupDigits = mutableListOf()
    currentGuessDigits = mutableListOf()
    guessHistory.clear()
    isPlayer1Turn = true
    botIsThinking = false
    winnerName = null
    validationMsg = null
  }

  // Handle bot AI guessing turn
  LaunchedEffect(isPlayer1Turn, currentPhase, botIsThinking) {
    if (mode == "VS_BOT" && currentPhase == "PLAYING" && !isPlayer1Turn && !botIsThinking && winnerName == null) {
      botIsThinking = true
      val thinkTime = when (difficulty) {
        "HARD" -> 1500L
        "MEDIUM" -> 2000L
        else -> 2500L
      }
      delay(thinkTime)

      // Intelligent Bot Guesser
      val botGuess = generateBotGuess(guessHistory.filter { it.guesser == player2Name }, difficulty)
      val feedback = evaluateGuess(botGuess, p1SecretCode)

      guessHistory.add(0, GuessFeedback(botGuess, feedback.first, feedback.second, player2Name, player2AvatarId))

      if (feedback.first == 4) {
        currentPhase = "GAMEOVER"
        winnerName = player2Name
        coroutineScope.launch {
          repository.recordGameResult(
            gameId = "secret_code",
            gameName = "Secret Code Duel",
            mode = mode,
            difficulty = difficulty,
            player1Name = player1Name,
            player2Name = player2Name,
            winner = player2Name,
            roundsOrScore = "${guessHistory.size} guesses",
            scoreNumeric = guessHistory.size
          )
        }
      } else {
        isPlayer1Turn = true
      }
      botIsThinking = false
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Secret Code Duel",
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
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = WoodDark
        )
      )
    }
  ) { innerPadding ->
    VintageBackground(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        when (currentPhase) {
          "SETUP_P1", "SETUP_P2" -> {
            val settingPlayer = if (currentPhase == "SETUP_P1") player1Name else player2Name
            val themeColor = if (currentPhase == "SETUP_P1") MaroonPrimary else ForestGreen

            ParchmentCard(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
              elevation = 6.dp
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Surface(
                  color = themeColor,
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    text = "$settingPlayer: Set Secret Code",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = ParchmentLight
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                  )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                  text = "Choose 4 digits (0 - 9) for your opponent to deduce.",
                  style = MaterialTheme.typography.bodyMedium.copy(color = InkMuted),
                  textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Digit slots with privacy shield toggle
                Row(
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  for (i in 0 until 4) {
                    val digit = setupDigits.getOrNull(i)
                    val display = if (digit == null) "•" else if (isCodeHidden) "✱" else digit.toString()
                    WoodenTile(
                      text = display,
                      isSelected = setupDigits.size == i,
                      sizeDp = 50.dp
                    )
                  }

                  IconButton(onClick = { isCodeHidden = !isCodeHidden }) {
                    Icon(
                      imageVector = if (isCodeHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                      contentDescription = "Toggle Visibility",
                      tint = WoodWarm
                    )
                  }
                }

                if (validationMsg != null) {
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = validationMsg!!,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaroonPrimary)
                  )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tactile numeric keypad (0..9)
                NumericKeypad(
                  onDigitClick = { d ->
                    if (setupDigits.size < 4) {
                      setupDigits = (setupDigits + d).toMutableList()
                      validationMsg = null
                    }
                  },
                  onBackspace = {
                    if (setupDigits.isNotEmpty()) {
                      setupDigits = setupDigits.dropLast(1).toMutableList()
                    }
                  }
                )

                Spacer(modifier = Modifier.height(16.dp))

                VintageButton(
                  text = "Lock Secret Code",
                  onClick = {
                    if (setupDigits.size != 4) {
                      validationMsg = "Please enter all 4 digits!"
                      return@VintageButton
                    }
                    val codeStr = setupDigits.joinToString("")
                    if (currentPhase == "SETUP_P1") {
                      p1SecretCode = codeStr
                      setupDigits = mutableListOf()
                      if (mode == "VS_BOT") {
                        // Generate random 4 digit code for bot
                        p2SecretCode = (0..3).map { (0..9).random() }.joinToString("")
                        currentPhase = "PLAYING"
                      } else {
                        currentPhase = "SETUP_P2"
                      }
                    } else {
                      p2SecretCode = codeStr
                      setupDigits = mutableListOf()
                      currentPhase = "PLAYING"
                    }
                  },
                  color = themeColor,
                  leadingIcon = Icons.Filled.Lock,
                  testTag = "lock_code_button"
                )
              }
            }
          }

          "PLAYING" -> {
            val activeGuesser = if (isPlayer1Turn) player1Name else player2Name
            val targetName = if (isPlayer1Turn) player2Name else player1Name
            val activeColor = if (isPlayer1Turn) MaroonPrimary else ForestGreen
            val activeAvatar = if (isPlayer1Turn) player1AvatarId else player2AvatarId
            val canGuess = mode == "PASS_AND_PLAY" || (mode == "VS_BOT" && isPlayer1Turn && !botIsThinking)

            // Turn Header Banner
            Surface(
              color = activeColor,
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, GoldLeaf),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  VintageAvatarView(
                    avatarId = activeAvatar,
                    size = 24.dp,
                    showBorder = true
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = if (botIsThinking) "$player2Name is deducing..." else "$activeGuesser: Guess $targetName's Code",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = ParchmentLight
                    )
                  )
                }

                Text(
                  text = "Turn #${guessHistory.size + 1}",
                  style = MaterialTheme.typography.labelSmall.copy(color = ParchmentDark)
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // History Log of Guesses (Parchment scroll)
            ParchmentCard(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
              backgroundColor = ParchmentLight
            ) {
              if (guessHistory.isEmpty()) {
                Box(
                  modifier = Modifier.fillMaxSize(),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "No guesses yet. Enter 4 digits to begin deducing!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkMuted),
                    textAlign = TextAlign.Center
                  )
                }
              } else {
                LazyColumn(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  items(guessHistory) { entry ->
                    GuessLogEntry(entry)
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Player Input Keypad
            if (canGuess) {
              ParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = ParchmentBase
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    for (i in 0 until 4) {
                      val d = currentGuessDigits.getOrNull(i)
                      WoodenTile(
                        text = d?.toString() ?: "•",
                        isSelected = currentGuessDigits.size == i,
                        sizeDp = 44.dp
                      )
                    }
                  }

                  if (validationMsg != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = validationMsg!!,
                      style = MaterialTheme.typography.bodySmall.copy(color = MaroonPrimary)
                    )
                  }

                  Spacer(modifier = Modifier.height(8.dp))

                  NumericKeypad(
                    onDigitClick = { d ->
                      if (currentGuessDigits.size < 4) {
                        currentGuessDigits = (currentGuessDigits + d).toMutableList()
                        validationMsg = null
                      }
                    },
                    onBackspace = {
                      if (currentGuessDigits.isNotEmpty()) {
                        currentGuessDigits = currentGuessDigits.dropLast(1).toMutableList()
                      }
                    }
                  )

                  Spacer(modifier = Modifier.height(8.dp))

                  VintageButton(
                    text = "Submit Guess",
                    onClick = {
                      if (currentGuessDigits.size != 4) {
                        validationMsg = "Enter 4 digits to test the code!"
                        return@VintageButton
                      }

                      val guessStr = currentGuessDigits.joinToString("")
                      val targetCode = if (isPlayer1Turn) p2SecretCode else p1SecretCode
                      val feedback = evaluateGuess(guessStr, targetCode)
                      val currentAvatar = if (isPlayer1Turn) player1AvatarId else player2AvatarId

                      guessHistory.add(0, GuessFeedback(guessStr, feedback.first, feedback.second, activeGuesser, currentAvatar))
                      currentGuessDigits = mutableListOf()

                      if (feedback.first == 4) {
                        currentPhase = "GAMEOVER"
                        winnerName = activeGuesser
                        coroutineScope.launch {
                          repository.recordGameResult(
                            gameId = "secret_code",
                            gameName = "Secret Code Duel",
                            mode = mode,
                            difficulty = difficulty,
                            player1Name = player1Name,
                            player2Name = player2Name,
                            winner = activeGuesser,
                            roundsOrScore = "${guessHistory.size} guesses",
                            scoreNumeric = guessHistory.size
                          )
                        }
                      } else {
                        isPlayer1Turn = !isPlayer1Turn
                      }
                    },
                    color = activeColor,
                    testTag = "submit_guess_button"
                  )
                }
              }
            } else if (botIsThinking) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
              ) {
                CircularProgressIndicator(
                  color = ForestGreen,
                  modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "$player2Name is analyzing previous clues...",
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Serif,
                    color = ParchmentLight
                  )
                )
              }
            }
          }

          "GAMEOVER" -> {
            WaxSealResult(
              title = "$winnerName Cracks The Code!",
              subtitle = "Decoded in ${guessHistory.size} attempts!\nP1 Code: $p1SecretCode  |  P2 Code: $p2SecretCode",
              isVictory = winnerName == player1Name,
              onPlayAgain = { resetGame() },
              onHome = onNavigateHome
            )
          }
        }
      }
    }
  }
}

@Composable
fun GuessLogEntry(entry: GuessFeedback) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(ParchmentBase)
      .border(1.dp, ParchmentBorder, RoundedCornerShape(6.dp))
      .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    // Guesser avatar + label + guess digits
    Row(verticalAlignment = Alignment.CenterVertically) {
      VintageAvatarView(
        avatarId = entry.avatarId,
        size = 20.dp,
        showBorder = false
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = entry.guesser.take(7),
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = if (entry.guesser.contains("1")) MaroonPrimary else ForestGreen
        ),
        modifier = Modifier.width(54.dp)
      )

      Text(
        text = entry.guess,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          letterSpacing = 4.sp,
          color = InkBlack
        )
      )
    }

    // Feedback pegs: Exact (Brass/Red) & Partial (Bone/White)
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      // Exact matches
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(entry.exactMatches) {
          Box(
            modifier = Modifier
              .size(14.dp)
              .background(WaxSealRed, CircleShape)
              .border(1.dp, GoldLeaf, CircleShape)
          )
        }
      }

      // Partial matches
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(entry.partialMatches) {
          Box(
            modifier = Modifier
              .size(14.dp)
              .background(ParchmentLight, CircleShape)
              .border(1.dp, InkMuted, CircleShape)
          )
        }
      }

      Text(
        text = "${entry.exactMatches}E ${entry.partialMatches}P",
        style = MaterialTheme.typography.labelSmall.copy(
          color = InkMuted,
          fontSize = 11.sp
        )
      )
    }
  }
}

@Composable
fun NumericKeypad(
  onDigitClick: (Int) -> Unit,
  onBackspace: () -> Unit
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    val rows = listOf(
      listOf(1, 2, 3, 4, 5),
      listOf(6, 7, 8, 9, 0)
    )

    rows.forEach { row ->
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        row.forEach { digit ->
          Box(
            modifier = Modifier
              .size(width = 38.dp, height = 34.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(ParchmentLight)
              .border(1.dp, ParchmentBorder, RoundedCornerShape(6.dp))
              .clickable { onDigitClick(digit) },
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = digit.toString(),
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = InkBlack
              )
            )
          }
        }
      }
    }

    TextButton(onClick = onBackspace) {
      Text(
        text = "⌫ Erase Digit",
        style = MaterialTheme.typography.labelSmall.copy(color = MaroonPrimary)
      )
    }
  }
}

// Bot AI guess generator for Secret Code
fun generateBotGuess(history: List<GuessFeedback>, difficulty: String): String {
  if (history.isEmpty()) {
    return when (difficulty) {
      "HARD" -> "1234"
      "MEDIUM" -> "1122"
      else -> (0..3).map { (0..9).random() }.joinToString("")
    }
  }

  // Filter candidates consistent with previous feedback
  val candidates = mutableListOf<String>()
  for (i in 0..9999) {
    val cand = String.format(java.util.Locale.US, "%04d", i)
    var consistent = true
    for (h in history) {
      val (e, p) = evaluateCode(cand, h.guess)
      if (e != h.exactMatches || p != h.partialMatches) {
        consistent = false
        break
      }
    }
    if (consistent) {
      candidates.add(cand)
      if (candidates.size > 20) break
    }
  }

  return if (candidates.isNotEmpty()) {
    if (difficulty == "HARD") candidates.first() else candidates.random()
  } else {
    (0..3).map { (0..9).random() }.joinToString("")
  }
}

private fun evaluateCode(guess: String, target: String): Pair<Int, Int> {
  var exact = 0
  val targetUnmatched = mutableListOf<Char>()
  val guessUnmatched = mutableListOf<Char>()

  for (i in 0 until 4) {
    if (guess[i] == target[i]) {
      exact++
    } else {
      targetUnmatched.add(target[i])
      guessUnmatched.add(guess[i])
    }
  }

  var partial = 0
  for (ch in guessUnmatched) {
    if (targetUnmatched.contains(ch)) {
      partial++
      targetUnmatched.remove(ch)
    }
  }

  return Pair(exact, partial)
}
