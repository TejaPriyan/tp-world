package com.example.games.wordladder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodEspresso
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class LadderStep(
  val word: String,
  val playedBy: String,
  val changedIndex: Int,
  val avatarId: Int
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordLadderScreen(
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
  val listState = rememberLazyListState()

  // Game state
  var puzzleIndex by remember { mutableIntStateOf(0) }
  val currentPuzzle = WordDictionary.CLASSIC_PUZZLES[puzzleIndex % WordDictionary.CLASSIC_PUZZLES.size]

  var startWord by remember { mutableStateOf(currentPuzzle.start) }
  var targetWord by remember { mutableStateOf(currentPuzzle.target) }
  var currentWord by remember { mutableStateOf(currentPuzzle.start) }

  val ladderHistory = remember { mutableStateListOf<LadderStep>() }
  var isPlayer1Turn by remember { mutableStateOf(true) }
  var botIsThinking by remember { mutableStateOf(false) }

  var selectedLetterIdx by remember { mutableIntStateOf(0) }
  var candidateChars by remember { mutableStateOf(startWord.toCharArray()) }
  var validationMessage by remember { mutableStateOf<String?>(null) }
  var hintText by remember { mutableStateOf<String?>(null) }
  var isGameOver by remember { mutableStateOf(false) }
  var winnerName by remember { mutableStateOf<String?>(null) }

  fun resetGame(puzzle: WordDictionary.LadderPuzzle = currentPuzzle) {
    startWord = puzzle.start
    targetWord = puzzle.target
    currentWord = puzzle.start
    candidateChars = puzzle.start.toCharArray()
    ladderHistory.clear()
    isPlayer1Turn = true
    botIsThinking = false
    validationMessage = null
    hintText = null
    isGameOver = false
    winnerName = null
    selectedLetterIdx = 0
  }

  // Auto-scroll ladder to bottom when new steps are added
  LaunchedEffect(ladderHistory.size) {
    if (ladderHistory.isNotEmpty()) {
      listState.animateScrollToItem(ladderHistory.size + 1)
    }
  }

  // Handle bot turns
  LaunchedEffect(isPlayer1Turn, isGameOver, botIsThinking) {
    if (mode == "VS_BOT" && !isPlayer1Turn && !isGameOver && !botIsThinking) {
      botIsThinking = true
      // Simulated thinking delay based on difficulty
      val thinkTime = when (difficulty) {
        "HARD" -> 1400L
        "MEDIUM" -> 1900L
        else -> 2400L
      }
      delay(thinkTime)

      val historySet = ladderHistory.map { it.word }.toSet() + startWord
      val botWord = WordGraphEngine.computeBotMove(
        currentWord = currentWord,
        targetWord = targetWord,
        difficulty = difficulty,
        historyWords = historySet
      )

      if (botWord != null) {
        val diffIdx = WordGraphEngine.getDifferentIndex(currentWord, botWord)
        ladderHistory.add(LadderStep(botWord, player2Name, diffIdx, player2AvatarId))
        currentWord = botWord
        candidateChars = botWord.toCharArray()

        if (botWord == targetWord) {
          isGameOver = true
          winnerName = player2Name
          coroutineScope.launch {
            repository.recordGameResult(
              gameId = "word_ladder",
              gameName = "Word Ladder Duel",
              mode = mode,
              difficulty = difficulty,
              player1Name = player1Name,
              player2Name = player2Name,
              winner = player2Name,
              roundsOrScore = "${ladderHistory.size} rungs",
              scoreNumeric = ladderHistory.size
            )
          }
        } else {
          isPlayer1Turn = true
        }
      } else {
        // Bot is cornered with no valid words
        isGameOver = true
        winnerName = player1Name
        coroutineScope.launch {
          repository.recordGameResult(
            gameId = "word_ladder",
            gameName = "Word Ladder Duel",
            mode = mode,
            difficulty = difficulty,
            player1Name = player1Name,
            player2Name = player2Name,
            winner = player1Name,
            roundsOrScore = "${ladderHistory.size} rungs",
            scoreNumeric = ladderHistory.size
          )
        }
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
              text = "Word Ladder Duel",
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
        actions = {
          IconButton(
            onClick = {
              puzzleIndex = (puzzleIndex + 1) % WordDictionary.CLASSIC_PUZZLES.size
              resetGame(WordDictionary.CLASSIC_PUZZLES[puzzleIndex])
            }
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = "Next Puzzle",
              tint = ParchmentLight
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = WoodDark
        )
      )
    }
  ) { paddingValues ->
    VintageBackground(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 8.dp)
      ) {
        // Mission header card showing Start Word -> Target Word
        ParchmentCard(
          modifier = Modifier.fillMaxWidth(),
          backgroundColor = ParchmentLight,
          borderColor = GoldLeaf,
          elevation = 4.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "START",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = InkMuted,
                  letterSpacing = 1.sp
                )
              )
              Text(
                text = startWord,
                style = MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = MaroonPrimary
                )
              )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "➔",
                style = MaterialTheme.typography.titleLarge.copy(
                  color = WoodWarm,
                  fontWeight = FontWeight.Bold
                )
              )
              Text(
                text = "${ladderHistory.size} rungs",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = InkMuted
                )
              )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "TARGET",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = InkMuted,
                  letterSpacing = 1.sp
                )
              )
              Text(
                text = targetWord,
                style = MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ForestGreen
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Active Turn Badge
        val activePlayer = if (isPlayer1Turn) player1Name else player2Name
        val activeColor = if (isPlayer1Turn) MaroonPrimary else ForestGreen
        val activeAvatar = if (isPlayer1Turn) player1AvatarId else player2AvatarId

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Surface(
            color = activeColor,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, GoldLeaf)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              VintageAvatarView(
                avatarId = activeAvatar,
                size = 20.dp,
                showBorder = true
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (botIsThinking) "$player2Name is pondering..." else "Turn: $activePlayer",
                style = MaterialTheme.typography.labelMedium.copy(
                  color = ParchmentLight,
                  fontWeight = FontWeight.Bold
                )
              )
            }
          }

          // Hint trigger
          TextButton(
            onClick = {
              val path = WordGraphEngine.findShortestPath(currentWord, targetWord)
              if (path != null && path.size > 1) {
                val nextOpt = path[1]
                hintText = "Shortest path: ${path.size - 1} steps left (e.g. Try '$nextOpt')"
              } else {
                hintText = "No direct ladder found from '$currentWord'. Backtrack or try another branch."
              }
            }
          ) {
            Icon(
              imageVector = Icons.Filled.Lightbulb,
              contentDescription = "Hint",
              tint = GoldLeaf,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Hint",
              style = MaterialTheme.typography.labelSmall.copy(color = ParchmentLight)
            )
          }
        }

        if (hintText != null) {
          Text(
            text = hintText!!,
            style = MaterialTheme.typography.bodySmall.copy(
              color = ParchmentDark,
              fontFamily = FontFamily.Serif
            ),
            modifier = Modifier.padding(vertical = 2.dp)
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Ladder Display (The Wooden Rungs)
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(WoodDark.copy(alpha = 0.6f))
            .border(1.dp, WoodWarm, RoundedCornerShape(12.dp))
            .padding(8.dp)
        ) {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            // Start rung
            item {
              LadderRungRow(
                word = startWord,
                label = "START",
                changedIndex = -1,
                rungColor = WoodWarm,
                isCurrent = ladderHistory.isEmpty()
              )
            }

            // History rungs
            itemsIndexed(ladderHistory) { index, step ->
              val isLast = index == ladderHistory.size - 1
              val isP1 = step.playedBy == player1Name
              LadderRungRow(
                word = step.word,
                label = "${step.playedBy} (#${index + 1})",
                changedIndex = step.changedIndex,
                rungColor = if (isP1) MaroonPrimary else ForestGreen,
                isCurrent = isLast,
                avatarId = step.avatarId
              )
            }

            // Target rung
            item {
              LadderRungRow(
                word = targetWord,
                label = "GOAL",
                changedIndex = -1,
                rungColor = GoldLeaf,
                isCurrent = false,
                isGoal = true
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Result screen when game is over
        if (isGameOver) {
          WaxSealResult(
            title = "$winnerName Wins!",
            subtitle = "Successfully transformed the ladder in ${ladderHistory.size} steps!",
            isVictory = winnerName == player1Name,
            onPlayAgain = {
              puzzleIndex = (puzzleIndex + 1) % WordDictionary.CLASSIC_PUZZLES.size
              resetGame(WordDictionary.CLASSIC_PUZZLES[puzzleIndex])
            },
            onHome = onNavigateHome
          )
        } else {
          // Player input section (Tile Rack + Alphabet selector)
          val canPlay = mode == "PASS_AND_PLAY" || (mode == "VS_BOT" && isPlayer1Turn && !botIsThinking)

          ParchmentCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = ParchmentBase,
            elevation = 6.dp
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "Carve Next Rung (Change Exactly 1 Letter)",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = InkBlack
                )
              )

              Spacer(modifier = Modifier.height(8.dp))

              // Current candidate tiles
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                candidateChars.forEachIndexed { idx, ch ->
                  val isSelected = selectedLetterIdx == idx
                  val hasChanged = ch != currentWord[idx]

                  WoodenTile(
                    text = ch.toString(),
                    isSelected = isSelected,
                    isHighlighted = hasChanged,
                    sizeDp = 48.dp,
                    onClick = {
                      if (canPlay) {
                        selectedLetterIdx = idx
                      }
                    }
                  )
                }
              }

              if (validationMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = validationMessage!!,
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = MaroonPrimary,
                    fontWeight = FontWeight.SemiBold
                  )
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              // Tactile Alphabet Keyboard for selecting letter replacement
              if (canPlay) {
                FlowRow(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.Center,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                  maxItemsInEachRow = 9
                ) {
                  val alphabet = ('A'..'Z').toList()
                  alphabet.forEach { letter ->
                    val isCurrentTileLetter = candidateChars.getOrNull(selectedLetterIdx) == letter
                    Box(
                      modifier = Modifier
                        .padding(2.dp)
                        .size(32.dp)
                        .shadow(2.dp, RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isCurrentTileLetter) GoldLeaf else ParchmentLight)
                        .border(
                          1.dp,
                          if (isCurrentTileLetter) MaroonPrimary else ParchmentBorder,
                          RoundedCornerShape(4.dp)
                        )
                        .clickable {
                          val updated = candidateChars.clone()
                          updated[selectedLetterIdx] = letter
                          candidateChars = updated
                          validationMessage = null
                        },
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.labelLarge.copy(
                          fontWeight = FontWeight.Bold,
                          color = if (isCurrentTileLetter) MaroonPrimary else InkBlack,
                          fontSize = 13.sp
                        )
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons: Revert tile / Submit turn
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  TextButton(
                    onClick = {
                      candidateChars = currentWord.toCharArray()
                      validationMessage = null
                    }
                  ) {
                    Text(
                      text = "Reset Rung",
                      style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
                    )
                  }

                  VintageButton(
                    text = "Carve Rung",
                    onClick = {
                      val proposedWord = String(candidateChars).uppercase()
                      if (!WordGraphEngine.differsByOneLetter(currentWord, proposedWord)) {
                        validationMessage = "Must change exactly one letter!"
                        return@VintageButton
                      }

                      if (!WordDictionary.isValidWord(proposedWord)) {
                        validationMessage = "'$proposedWord' is not a recognized word!"
                        return@VintageButton
                      }

                      val changedIdx = WordGraphEngine.getDifferentIndex(currentWord, proposedWord)
                      val playerName = if (isPlayer1Turn) player1Name else player2Name
                      val currentAvatar = if (isPlayer1Turn) player1AvatarId else player2AvatarId

                      ladderHistory.add(LadderStep(proposedWord, playerName, changedIdx, currentAvatar))
                      currentWord = proposedWord
                      candidateChars = proposedWord.toCharArray()
                      validationMessage = null
                      hintText = null

                      if (proposedWord == targetWord) {
                        isGameOver = true
                        winnerName = playerName
                        coroutineScope.launch {
                          repository.recordGameResult(
                            gameId = "word_ladder",
                            gameName = "Word Ladder Duel",
                            mode = mode,
                            difficulty = difficulty,
                            player1Name = player1Name,
                            player2Name = player2Name,
                            winner = playerName,
                            roundsOrScore = "${ladderHistory.size} rungs",
                            scoreNumeric = ladderHistory.size
                          )
                        }
                      } else {
                        isPlayer1Turn = !isPlayer1Turn
                      }
                    },
                    color = if (isPlayer1Turn) MaroonPrimary else ForestGreen,
                    leadingIcon = Icons.Filled.Check,
                    testTag = "submit_word_button"
                  )
                }
              } else if (botIsThinking) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(vertical = 12.dp)
                ) {
                  CircularProgressIndicator(
                    color = ForestGreen,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "Bot calculating word-graph ladder...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = FontFamily.Serif,
                      color = InkMuted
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

@Composable
fun LadderRungRow(
  word: String,
  label: String,
  changedIndex: Int,
  rungColor: Color,
  isCurrent: Boolean,
  isGoal: Boolean = false,
  avatarId: Int? = null
) {
  val highlightColor by animateColorAsState(
    targetValue = if (isCurrent) GoldLeaf else WoodWarm,
    animationSpec = tween(300),
    label = "rungHighlight"
  )

  Row(
    modifier = Modifier
      .fillMaxWidth(0.9f)
      .clip(RoundedCornerShape(8.dp))
      .background(if (isCurrent) ParchmentLight.copy(alpha = 0.95f) else ParchmentBase.copy(alpha = 0.85f))
      .border(
        width = if (isCurrent || isGoal) 2.dp else 1.dp,
        color = if (isGoal) GoldLeaf else highlightColor,
        shape = RoundedCornerShape(8.dp)
      )
      .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    // Word letters with highlight on changed index
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      word.forEachIndexed { idx, ch ->
        val wasChanged = idx == changedIndex
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (wasChanged) GoldLeaf else ParchmentDark)
            .border(
              width = 1.dp,
              color = if (wasChanged) MaroonPrimary else ParchmentBorder,
              shape = RoundedCornerShape(4.dp)
            ),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = ch.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = if (wasChanged) MaroonPrimary else InkBlack,
              fontSize = 15.sp
            )
          )
        }
      }
    }

    // Origin tag / label with avatar if player made move
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (avatarId != null) {
        VintageAvatarView(
          avatarId = avatarId,
          size = 18.dp,
          showBorder = false
        )
        Spacer(modifier = Modifier.width(4.dp))
      }
      Surface(
        color = rungColor,
        shape = RoundedCornerShape(4.dp)
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall.copy(
            color = ParchmentLight,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold
          ),
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
      }
    }
  }
}
