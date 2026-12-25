package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.GameRecord
import com.example.data.model.GameStat
import com.example.data.model.UserProfile
import com.example.data.repository.TPWorldRepository
import com.example.ui.components.ParchmentCard
import com.example.ui.components.VintageBackground
import com.example.ui.components.VintageButton
import com.example.ui.components.VintageGameEmblem
import com.example.ui.components.WoodenGameBox
import com.example.ui.components.WoodenGameBoxGridTile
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
import com.example.ui.theme.VintageAvatarCatalog
import com.example.ui.theme.VintageAvatarView
import com.example.ui.theme.WaxSealRed
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodEspresso
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GameItem(
  val id: String,
  val title: String,
  val tagline: String,
  val icon: ImageVector,
  val accentColor: Color,
  val isPlayable: Boolean,
  val genre: String,
  val fullRules: String
)

val CATALOG_GAMES = listOf(
  GameItem(
    id = "arcade_racer",
    title = "Cobblestone Grand Prix",
    tagline = "Real-time 2D Roman arcade racer: steer, dodge hazards & hit whip boost",
    icon = Icons.Filled.SportsKabaddi,
    accentColor = MaroonPrimary,
    isPlayable = true,
    genre = "Racing",
    fullRules = "A full real-time 2D arcade racing experience! Gallop your chariot along a 1,000-meter cobblestone circus track. Steer smoothly using touch drag or on-screen wooden buttons. Weave past rival chariots, hay bales, and stone rubble. Collect golden horseshoes to charge your WHIP BOOST nitro and cross the finish line in 1st Place! Records high scores to your parlor ledger."
  ),
  GameItem(
    id = "chariot_race",
    title = "Cobblestone Chariot Race",
    tagline = "Turn-based race drawing Sprint, Steady, Stumble & Sabotage cards",
    icon = Icons.Filled.SportsKabaddi,
    accentColor = MaroonPrimary,
    isPlayable = true,
    genre = "Racing",
    fullRules = "Turn-based race along a 14-space cobblestone track. On each turn, draw tactical movement cards: Sprint (+3), Steady (+2), Stumble (+1), or Sabotage (swap positions with your opponent). First chariot across the finish arch wins! Supports Pass-and-Play and vs Bot AI."
  ),
  GameItem(
    id = "tap_derby",
    title = "Tap Derby",
    tagline = "Rapid-tap race track dueling across countdown start and stamina bar",
    icon = Icons.Filled.SportsKabaddi,
    accentColor = WoodWarm,
    isPlayable = true,
    genre = "Racing",
    fullRules = "Countdown-based rapid-tap race for 2 players on a single device! Wait for the 'GO!' signal. Tapping too early incurs a false-start penalty. Manage your stamina bar to avoid horse exhaustion as you sprint toward the parlor finish line."
  ),
  GameItem(
    id = "duel_of_wits",
    title = "Duel of Wits",
    tagline = "Fencing duel with simultaneous secret action cards: Thrust, Parry & Feint",
    icon = Icons.Filled.SportsKabaddi,
    accentColor = AntiqueBrass,
    isPlayable = true,
    genre = "Fighting",
    fullRules = "A tactical fencing encounter. Each round, both duelists secretly select an action card: Thrust beats Feint, Parry beats Thrust, and Feint beats Parry. First to land 3 clean touches wins the honorable duel. Play vs Bot AI or Pass-and-Play."
  ),
  GameItem(
    id = "arm_wrestling",
    title = "Arm Wrestling Clash",
    tagline = "Split-screen tug-of-war tapping furiously to slam opponent's forearm",
    icon = Icons.Filled.SportsKabaddi,
    accentColor = WaxSealRed,
    isPlayable = true,
    genre = "Fighting",
    fullRules = "A direct head-to-head physical tapping duel on a split-screen wooden table. Both competitors tap their half of the screen simultaneously to push the locked hands toward the opponent's pin pad. Slam the arm down to claim tavern glory!"
  ),
  GameItem(
    id = "shooting_gallery",
    title = "Carnival Shooting Gallery",
    tagline = "Wooden fairground gallery: pop-up ducks, stars & bullseyes against clock",
    icon = Icons.Filled.TrackChanges,
    accentColor = MaroonPrimary,
    isPlayable = true,
    genre = "Shooting",
    fullRules = "Wooden fairground gallery backdrop with 9 shelf slots. Targets pop up briefly: Golden Ducks (25 pts), Carnival Stars (15 pts), and Bullseyes (10 pts). Tap before they flip down! Compete for the solo high-score record or alternate 25s turns in 2-player mode."
  ),
  GameItem(
    id = "archers_duel",
    title = "Archer's Duel",
    tagline = "Drag-to-aim and power slider tournament closest to the bullseye",
    icon = Icons.Filled.TrackChanges,
    accentColor = ForestGreen,
    isPlayable = true,
    genre = "Shooting",
    fullRules = "Line up horizontal aim, tension the bowstring power slider, and account for crosswinds! Arrows stick into concentric rings (Bullseye 50, Gold 30, Red 20, Blue 10). Contestants compete in a best-of-3 rounds duel. Play vs Bot or 2-player Pass & Play."
  ),
  GameItem(
    id = "word_ladder",
    title = "Word Ladder Duel",
    tagline = "Transform words one letter per turn using valid dictionary paths",
    icon = Icons.Filled.TextFields,
    accentColor = MaroonPrimary,
    isPlayable = true,
    genre = "Word & Logic",
    fullRules = "Transform the start word into the goal word by altering exactly one letter at each rung. Every intermediate rung must be a valid English dictionary word. Play pass-and-play against a friend or challenge the AI bot which navigates word-graph breadth-first search."
  ),
  GameItem(
    id = "secret_code",
    title = "Secret Code Duel",
    tagline = "Deduce your opponent's 4-digit code with exact & partial peg feedback",
    icon = Icons.Filled.Lock,
    accentColor = ForestGreen,
    isPlayable = true,
    genre = "Word & Logic",
    fullRules = "Each player secretly seals a 4-digit code. On alternate turns, guess the opponent's secret combination. Receive red pegs for exact digit & spot matches, and white pegs for correct digits in the wrong position. First to crack the code claims victory."
  ),
  GameItem(
    id = "math_tug",
    title = "Math Tug of War",
    tagline = "Speed arithmetic tugging the braided hemp rope to your parlor side",
    icon = Icons.Filled.SportsKabaddi,
    accentColor = MustardYellow,
    isPlayable = true,
    genre = "Word & Logic",
    fullRules = "Both contestants race to solve quick mental arithmetic problems. Each correct answer tugs the center rope marker one knot toward your side. Incorrect answers freeze your slate momentarily. First to pull 5 knots across wins."
  ),
  GameItem(
    id = "number_merge",
    title = "Number Merge Duel",
    tagline = "Shared 5x5 grid placing doubling tiles to achieve the target sum",
    icon = Icons.Filled.GridOn,
    accentColor = AntiqueBrass,
    isPlayable = false,
    genre = "Word & Logic",
    fullRules = "Players alternate placing numbered tiles on a shared 5x5 board. Placing identical adjacent numbers collapses and doubles them into a higher value. First player to create a tile of the target milestone (e.g. 512 or 1024) wins the duel."
  ),
  GameItem(
    id = "trap_trail",
    title = "Trap Trail",
    tagline = "Grid maze: move token or erect wall segments to corner your rival",
    icon = Icons.Filled.Extension,
    accentColor = WoodWarm,
    isPlayable = false,
    genre = "Strategy",
    fullRules = "Navigate a grid maze where each turn you either advance your wooden pawn one step or erect a carved wall barrier. The goal is to encircle and fully trap the opponent so they possess no legal moves."
  ),
  GameItem(
    id = "emoji_riddle",
    title = "Emoji Riddle Rush",
    tagline = "Express secret literary phrases with symbol tiles within the hourglass limit",
    icon = Icons.Filled.Psychology,
    accentColor = WaxSealRed,
    isPlayable = false,
    genre = "Word & Logic",
    fullRules = "One player is given a secret proverb or book title and must tap symbols from an emoji palette to convey the meaning before time expires. The second player types the guess. Roles alternate each round."
  ),
  GameItem(
    id = "memory_sabotage",
    title = "Memory Sabotage",
    tagline = "Classic tile match with rare sabotage seals that conceal opponent pairs",
    icon = Icons.Filled.Layers,
    accentColor = MaroonPrimary,
    isPlayable = false,
    genre = "Strategy",
    fullRules = "Uncover cards on a mahogany grid to pair matching vintage emblems. Uncovering a 'Sabotage Card' lets you flip two of your rival's already collected pairs back into the hidden board."
  ),
  GameItem(
    id = "territory_dice",
    title = "Territory Dice",
    tagline = "Hexagonal province conquest claiming adjacent tiles via dice rolls",
    icon = Icons.Filled.Casino,
    accentColor = ForestGreen,
    isPlayable = false,
    genre = "Strategy",
    fullRules = "Roll carved dice each round to claim unclaimed hexagonal territory tiles adjacent to your strongholds. High-value combinations trigger raids to seize adjacent enemy tiles. The ruler with the largest realm wins."
  )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  repository: TPWorldRepository,
  userProfile: UserProfile?,
  onStartWordLadder: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartSecretCode: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartMathTug: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartChariotRace: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartTapDerby: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartDuelOfWits: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartArmWrestling: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartShootingGallery: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartArchersDuel: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onStartArcadeRacer: (mode: String, difficulty: String, p1: String, p2: String, p1Avatar: Int, p2Avatar: Int) -> Unit,
  onOpenAtelier: () -> Unit,
  onSignOut: () -> Unit
) {
  val coroutineScope = rememberCoroutineScope()
  val allRecords by repository.recentRecords.collectAsState(initial = emptyList())
  val allStats by repository.allStats.collectAsState(initial = emptyList())
  val allGeneratedArt by repository.allGeneratedArt.collectAsState(initial = emptyList())

  var selectedGameForLaunch by remember { mutableStateOf<GameItem?>(null) }
  var previewGameForRules by remember { mutableStateOf<GameItem?>(null) }
  var showProfileDialog by remember { mutableStateOf(false) }
  var showAvatarPickerDialog by remember { mutableStateOf(false) }
  var showResetConfirmDialog by remember { mutableStateOf(false) }

  // Game launch setup dialog state
  var selectedGenreFilter by remember { mutableStateOf("ALL") }
  var selectedMode by remember { mutableStateOf("VS_BOT") }
  var selectedDifficulty by remember { mutableStateOf("MEDIUM") }
  var player1Name by remember { mutableStateOf(userProfile?.displayName ?: "Player 1") }
  var player2Name by remember { mutableStateOf("Bot Scholar") }
  var player1AvatarId by remember(userProfile?.avatarId) { mutableIntStateOf(userProfile?.avatarId ?: 0) }
  var player2AvatarId by remember(userProfile?.player2AvatarId) { mutableIntStateOf(userProfile?.player2AvatarId ?: 1) }

  val filteredGames = when (selectedGenreFilter) {
    "RACING" -> CATALOG_GAMES.filter { it.genre == "Racing" }
    "FIGHTING" -> CATALOG_GAMES.filter { it.genre == "Fighting" }
    "SHOOTING" -> CATALOG_GAMES.filter { it.genre == "Shooting" }
    "WORD & LOGIC" -> CATALOG_GAMES.filter { it.genre == "Word & Logic" }
    "PREVIEWS" -> CATALOG_GAMES.filter { !it.isPlayable }
    else -> CATALOG_GAMES
  }

  // Calculate high-level stats
  val totalMatches = allRecords.size
  val totalWins = allRecords.count { it.winner == (userProfile?.displayName ?: "Player 1") || it.winner == "Player 1" }
  val winRate = if (totalMatches > 0) (totalWins * 100 / totalMatches) else 0

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .shadow(2.dp, CircleShape)
                .background(MaroonPrimary, CircleShape)
                .border(1.dp, GoldLeaf, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "TP",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ParchmentLight
                )
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "TP WORLD",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ParchmentLight,
                  letterSpacing = 1.sp
                )
              )
              Text(
                text = "Parlor Games Collection",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = ParchmentDark.copy(alpha = 0.8f),
                  fontSize = 11.sp
                )
              )
            }
          }
        },
        actions = {
          // Parlor Art Atelier Button
          Surface(
            color = MaroonPrimary,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GoldLeaf),
            modifier = Modifier
              .padding(end = 6.dp)
              .clickable { onOpenAtelier() }
              .testTag("open_atelier_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Filled.Palette,
                contentDescription = "Art Atelier",
                tint = GoldLeaf,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Atelier",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = ParchmentLight,
                  fontWeight = FontWeight.Bold
                )
              )
            }
          }

          // Profile chip displaying the user's selected classic avatar
          Surface(
            color = WoodWarm,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GoldLeaf),
            modifier = Modifier
              .padding(end = 8.dp)
              .clickable { showProfileDialog = true }
              .testTag("user_profile_chip")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              VintageAvatarView(
                avatarId = userProfile?.avatarId ?: 0,
                customImagePath = userProfile?.photoUrl,
                size = 28.dp,
                showBorder = true
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = userProfile?.displayName?.take(10) ?: "Player 1",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = ParchmentLight,
                  fontWeight = FontWeight.Bold
                )
              )
            }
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
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Welcome Stats & Avatar Hero Card
        item {
          ParchmentCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = ParchmentLight,
            borderColor = GoldLeaf,
            elevation = 6.dp
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.clickable { showAvatarPickerDialog = true }
                ) {
                  VintageAvatarView(
                    avatarId = userProfile?.avatarId ?: 0,
                    customImagePath = userProfile?.photoUrl,
                    size = 48.dp,
                    showBorder = true
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = userProfile?.displayName ?: "Player 1",
                        style = MaterialTheme.typography.titleLarge.copy(
                          fontFamily = FontFamily.Serif,
                          fontWeight = FontWeight.Bold,
                          color = MaroonPrimary
                        )
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Change Avatar",
                        tint = InkMuted,
                        modifier = Modifier.size(14.dp)
                      )
                    }
                    val avatarObj = VintageAvatarCatalog.getAvatar(userProfile?.avatarId ?: 0)
                    Text(
                      text = avatarObj.name,
                      style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Serif,
                        color = InkMuted,
                        fontSize = 11.sp
                      )
                    )
                  }
                }

                Surface(
                  color = ForestGreen,
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    text = "OFFLINE READY",
                    style = MaterialTheme.typography.labelSmall.copy(
                      color = ParchmentLight,
                      fontWeight = FontWeight.Bold,
                      fontSize = 10.sp
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // 3 Quick Stat Columns
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
              ) {
                StatColumn(label = "Total Matches", value = totalMatches.toString())
                StatColumn(label = "Parlor Wins", value = totalWins.toString())
                StatColumn(label = "Win Rate", value = "$winRate%")
              }
            }
          }
        }

        // Section Title: Invented Games Shelf
        item {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(width = 4.dp, height = 18.dp)
                  .background(GoldLeaf, RoundedCornerShape(2.dp))
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "PARLOR GAMES SHELF",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ParchmentLight,
                  letterSpacing = 1.sp
                )
              )
            }

            // Genre filter chips row
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf("ALL", "RACING", "FIGHTING", "SHOOTING", "WORD & LOGIC", "PREVIEWS").forEach { filterTag ->
                val isSelected = selectedGenreFilter == filterTag
                Surface(
                  color = if (isSelected) MaroonPrimary else ParchmentLight,
                  shape = RoundedCornerShape(20.dp),
                  border = BorderStroke(1.dp, if (isSelected) GoldLeaf else AntiqueBrass),
                  modifier = Modifier
                    .clickable { selectedGenreFilter = filterTag }
                    .testTag("filter_chip_$filterTag")
                ) {
                  Text(
                    text = filterTag,
                    style = MaterialTheme.typography.labelSmall.copy(
                      color = if (isSelected) ParchmentLight else InkBlack,
                      fontWeight = FontWeight.Bold,
                      letterSpacing = 0.5.sp
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                  )
                }
              }
            }
          }
        }

        // 2-Column Responsive Wooden Game Box Grid
        items(filteredGames.chunked(2)) { rowGames ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            rowGames.forEach { game ->
              val customCover = allGeneratedArt.firstOrNull { it.type == "GAME_COVER" && it.targetGameId == game.id }?.localFilePath
              WoodenGameBoxGridTile(
                gameId = game.id,
                title = game.title,
                tagline = game.tagline,
                accentColor = game.accentColor,
                isAvailable = game.isPlayable,
                genre = game.genre,
                customCoverPath = customCover,
                modifier = Modifier
                  .weight(1f)
                  .testTag("game_box_${game.id}"),
                onClick = {
                  if (game.isPlayable) {
                    selectedGameForLaunch = game
                    if (game.id == "tap_derby" || game.id == "arm_wrestling") {
                      selectedMode = "PASS_AND_PLAY"
                      player2Name = "Player 2"
                    } else if (game.id == "shooting_gallery") {
                      selectedMode = "VS_BOT" // Default to Solo Range
                      player2Name = "Solo Target Range"
                    } else if (game.id == "arcade_racer") {
                      selectedMode = "VS_BOT"
                      player2Name = "Imperial Field"
                    } else {
                      selectedMode = "VS_BOT"
                      player2Name = "Bot Scholar"
                    }
                  } else {
                    previewGameForRules = game
                  }
                }
              )
            }
            if (rowGames.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }

  // GAME LAUNCH CONFIGURATION MODAL DIALOG
  if (selectedGameForLaunch != null) {
    val game = selectedGameForLaunch!!
    val isDirect2PlayerOnly = game.id == "tap_derby" || game.id == "arm_wrestling"
    val isShootingGallery = game.id == "shooting_gallery"

    AlertDialog(
      onDismissRequest = { selectedGameForLaunch = null },
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          VintageGameEmblem(gameId = game.id, size = 36.dp)
          Text(
            text = game.title,
            style = MaterialTheme.typography.titleLarge.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = MaroonPrimary
            )
          )
        }
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = game.tagline,
            style = MaterialTheme.typography.bodyMedium.copy(color = InkMuted)
          )

          if (isDirect2PlayerOnly) {
            // Direct 2-Player simultaneous head-to-head on 1 device
            Surface(
              color = WoodWarm.copy(alpha = 0.2f),
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, AntiqueBrass),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = "⚔ 2-PLAYER HEAD-TO-HEAD DUEL\nBoth competitors play simultaneously on this device!",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = WoodDark,
                  fontFamily = FontFamily.Serif
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(10.dp)
              )
            }

            OutlinedTextField(
              value = player2Name,
              onValueChange = { player2Name = it },
              label = { Text("Contender 2 Name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ParchmentBase,
                unfocusedContainerColor = ParchmentBase
              )
            )

            Text(
              text = "Contender 2 Pawn Avatar",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = InkBlack
              )
            )

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              listOf(1, 3, 5, 7, 9, 11).forEach { id ->
                VintageAvatarView(
                  avatarId = id,
                  size = 32.dp,
                  isSelected = player2AvatarId == id,
                  onClick = { player2AvatarId = id }
                )
              }
            }
          } else if (isShootingGallery) {
            // Carnival Gallery: Solo High Score vs 2-Player Alternate
            Text(
              text = "Competition Mode",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = InkBlack
              )
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable {
                    selectedMode = "VS_BOT"
                    player2Name = "Solo Target Range"
                  },
                color = if (selectedMode == "VS_BOT") MaroonPrimary else ParchmentBase,
                border = BorderStroke(1.dp, if (selectedMode == "VS_BOT") GoldLeaf else ParchmentBorder),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = "Solo High Score",
                  style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selectedMode == "VS_BOT") ParchmentLight else InkBlack,
                    fontWeight = FontWeight.Bold
                  ),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 10.dp)
                )
              }

              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable {
                    selectedMode = "PASS_AND_PLAY"
                    player2Name = "Player 2"
                  },
                color = if (selectedMode == "PASS_AND_PLAY") MaroonPrimary else ParchmentBase,
                border = BorderStroke(1.dp, if (selectedMode == "PASS_AND_PLAY") GoldLeaf else ParchmentBorder),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = "2-Player Alternate",
                  style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selectedMode == "PASS_AND_PLAY") ParchmentLight else InkBlack,
                    fontWeight = FontWeight.Bold
                  ),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 10.dp)
                )
              }
            }

            if (selectedMode == "PASS_AND_PLAY") {
              OutlinedTextField(
                value = player2Name,
                onValueChange = { player2Name = it },
                label = { Text("Player 2 Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = ParchmentBase,
                  unfocusedContainerColor = ParchmentBase
                )
              )

              Text(
                text = "Player 2 Pawn Avatar",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = InkBlack
                )
              )

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                listOf(1, 3, 5, 7, 9, 11).forEach { id ->
                  VintageAvatarView(
                    avatarId = id,
                    size = 32.dp,
                    isSelected = player2AvatarId == id,
                    onClick = { player2AvatarId = id }
                  )
                }
              }
            }
          } else {
            // General Turn-Based Games: vs Bot AI or 2-Player Pass & Play
            Text(
              text = "Game Mode",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = InkBlack
              )
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable {
                    selectedMode = "VS_BOT"
                    player2Name = "Bot Scholar"
                  },
                color = if (selectedMode == "VS_BOT") MaroonPrimary else ParchmentBase,
                border = BorderStroke(1.dp, if (selectedMode == "VS_BOT") GoldLeaf else ParchmentBorder),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = "vs Bot AI",
                  style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selectedMode == "VS_BOT") ParchmentLight else InkBlack,
                    fontWeight = FontWeight.Bold
                  ),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 10.dp)
                )
              }

              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable {
                    selectedMode = "PASS_AND_PLAY"
                    player2Name = "Player 2"
                  },
                color = if (selectedMode == "PASS_AND_PLAY") MaroonPrimary else ParchmentBase,
                border = BorderStroke(1.dp, if (selectedMode == "PASS_AND_PLAY") GoldLeaf else ParchmentBorder),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = "2-Player P&P",
                  style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selectedMode == "PASS_AND_PLAY") ParchmentLight else InkBlack,
                    fontWeight = FontWeight.Bold
                  ),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 10.dp)
                )
              }
            }

            // Difficulty Selector (if vs Bot)
            if (selectedMode == "VS_BOT") {
              Text(
                text = "Bot Intelligence",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = InkBlack
                )
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                listOf("EASY", "MEDIUM", "HARD").forEach { diff ->
                  val isSelected = selectedDifficulty == diff
                  Surface(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(6.dp))
                      .clickable { selectedDifficulty = diff },
                    color = if (isSelected) ForestGreen else ParchmentBase,
                    border = BorderStroke(1.dp, if (isSelected) GoldLeaf else ParchmentBorder),
                    shape = RoundedCornerShape(6.dp)
                  ) {
                    Text(
                      text = diff.lowercase().replaceFirstChar { it.uppercase() },
                      style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isSelected) ParchmentLight else InkBlack,
                        fontWeight = FontWeight.Bold
                      ),
                      textAlign = TextAlign.Center,
                      modifier = Modifier.padding(vertical = 8.dp)
                    )
                  }
                }
              }
            }

            // Player 2 Name and Avatar selection (if 2P)
            if (selectedMode == "PASS_AND_PLAY") {
              OutlinedTextField(
                value = player2Name,
                onValueChange = { player2Name = it },
                label = { Text("Player 2 Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = ParchmentBase,
                  unfocusedContainerColor = ParchmentBase
                )
              )

              Text(
                text = "Player 2 Pawn Avatar",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = InkBlack
                )
              )

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                listOf(1, 3, 5, 7, 9, 11).forEach { id ->
                  VintageAvatarView(
                    avatarId = id,
                    size = 32.dp,
                    isSelected = player2AvatarId == id,
                    onClick = { player2AvatarId = id }
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        VintageButton(
          text = "Open Game Box",
          onClick = {
            val gameId = selectedGameForLaunch!!.id
            val p1 = player1Name.ifBlank { "Player 1" }
            val p2 = player2Name.ifBlank { if (selectedMode == "VS_BOT") "Bot" else "Player 2" }
            selectedGameForLaunch = null

            when (gameId) {
              "word_ladder" -> onStartWordLadder(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "secret_code" -> onStartSecretCode(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "math_tug" -> onStartMathTug(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "chariot_race" -> onStartChariotRace(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "tap_derby" -> onStartTapDerby(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "duel_of_wits" -> onStartDuelOfWits(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "arm_wrestling" -> onStartArmWrestling(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "shooting_gallery" -> onStartShootingGallery(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "archers_duel" -> onStartArchersDuel(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
              "arcade_racer" -> onStartArcadeRacer(selectedMode, selectedDifficulty, p1, p2, player1AvatarId, player2AvatarId)
            }
          },
          color = MaroonPrimary,
          leadingIcon = Icons.Filled.PlayArrow,
          testTag = "start_game_button"
        )
      },
      dismissButton = {
        TextButton(onClick = { selectedGameForLaunch = null }) {
          Text(
            text = "Cancel",
            style = MaterialTheme.typography.labelMedium.copy(color = InkMuted)
          )
        }
      },
      containerColor = ParchmentLight
    )
  }

  // DEDICATED AVATAR PICKER DIALOG
  if (showAvatarPickerDialog) {
    AlertDialog(
      onDismissRequest = { showAvatarPickerDialog = false },
      title = {
        Text(
          text = "Choose Your Parlor Avatar",
          style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = MaroonPrimary
          )
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text(
            text = "Select a classic wooden pawn or vintage token to represent you across all games:",
            style = MaterialTheme.typography.bodySmall.copy(color = InkMuted)
          )

          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .height(300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(VintageAvatarCatalog.AVATARS) { avatar ->
              val isSelected = (userProfile?.avatarId ?: 0) == avatar.id
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isSelected) GoldLeaf.copy(alpha = 0.25f) else ParchmentBase)
                  .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaroonPrimary else ParchmentBorder,
                    shape = RoundedCornerShape(8.dp)
                  )
                  .clickable {
                    coroutineScope.launch {
                      repository.updateAvatar(avatar.id)
                      player1AvatarId = avatar.id
                    }
                  }
                  .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                VintageAvatarView(
                  avatarId = avatar.id,
                  size = 40.dp,
                  isSelected = isSelected
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = avatar.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Serif,
                      color = InkBlack
                    )
                  )
                  Text(
                    text = avatar.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = InkMuted,
                      fontSize = 10.sp
                    )
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        VintageButton(
          text = "Save Avatar",
          onClick = { showAvatarPickerDialog = false },
          color = MaroonPrimary
        )
      },
      containerColor = ParchmentLight
    )
  }

  // CONFIRM RESET STATS DIALOG
  if (showResetConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showResetConfirmDialog = false },
      title = {
        Text(
          text = "Reset Game Statistics?",
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = WaxSealRed
          )
        )
      },
      text = {
        Text(
          text = "This will permanently clear all recorded match histories, wins, losses, draws, and best records from your device's local database. This action cannot be undone.",
          style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Serif,
            color = InkBlack
          )
        )
      },
      confirmButton = {
        VintageButton(
          text = "Yes, Clear Ledger",
          onClick = {
            showResetConfirmDialog = false
            coroutineScope.launch {
              repository.resetAllStats()
            }
          },
          color = WaxSealRed,
          leadingIcon = Icons.Filled.DeleteSweep,
          testTag = "confirm_reset_stats_button"
        )
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirmDialog = false }) {
          Text(text = "Cancel", style = MaterialTheme.typography.labelMedium.copy(color = InkMuted))
        }
      },
      containerColor = ParchmentLight
    )
  }

  // RULES PREVIEW DIALOG FOR UPCOMING CONCEPTS
  if (previewGameForRules != null) {
    val game = previewGameForRules!!
    AlertDialog(
      onDismissRequest = { previewGameForRules = null },
      title = {
        Text(
          text = "${game.title} (Rules Scroll)",
          style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = WoodDark
          )
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(
            color = AntiqueBrass,
            shape = RoundedCornerShape(4.dp)
          ) {
            Text(
              text = "ORIGINAL PARLOR INVENTED GAME",
              style = MaterialTheme.typography.labelSmall.copy(
                color = WoodDark,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
              ),
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }

          Text(
            text = game.fullRules,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = InkBlack,
              fontFamily = FontFamily.Serif,
              lineHeight = 22.sp
            )
          )
        }
      },
      confirmButton = {
        VintageButton(
          text = "Close Scroll",
          onClick = { previewGameForRules = null },
          color = WoodWarm
        )
      },
      containerColor = ParchmentLight
    )
  }

  // COMPREHENSIVE USER PROFILE & GAME STATISTICS TRACKER DIALOG
  if (showProfileDialog) {
    var statsTabIdx by remember { mutableIntStateOf(0) } // 0: Overview & Records, 1: Game Stats & High Scores

    AlertDialog(
      onDismissRequest = { showProfileDialog = false },
      title = {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Parlor Ledger & Stats",
            style = MaterialTheme.typography.titleLarge.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = MaroonPrimary
            )
          )
          IconButton(onClick = { showProfileDialog = false }) {
            Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = InkMuted)
          }
        }
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          // User Avatar & Profile Card
          ParchmentCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = ParchmentBase
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                VintageAvatarView(
                  avatarId = userProfile?.avatarId ?: 0,
                  size = 46.dp,
                  showBorder = true,
                  onClick = { showAvatarPickerDialog = true }
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                  Text(
                    text = userProfile?.displayName ?: "Player 1",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = InkBlack
                    )
                  )
                  val currentAvatar = VintageAvatarCatalog.getAvatar(userProfile?.avatarId ?: 0)
                  Text(
                    text = currentAvatar.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = MaroonPrimary,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp
                    )
                  )
                  Text(
                    text = userProfile?.email ?: "local@tpworld",
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = InkMuted,
                      fontSize = 10.sp
                    )
                  )
                }
              }

              TextButton(
                onClick = { showAvatarPickerDialog = true },
                modifier = Modifier.testTag("edit_avatar_button")
              ) {
                Text(
                  text = "Change",
                  style = MaterialTheme.typography.labelSmall.copy(color = MaroonPrimary)
                )
              }
            }
          }

          // Tabs: "Match Ledger" vs "Detailed Stats & Records"
          TabRow(
            selectedTabIndex = statsTabIdx,
            containerColor = ParchmentBase,
            contentColor = MaroonPrimary,
            indicator = { tabPositions ->
              TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[statsTabIdx]),
                color = MaroonPrimary
              )
            }
          ) {
            Tab(
              selected = statsTabIdx == 0,
              onClick = { statsTabIdx = 0 },
              text = {
                Text(
                  text = "Ledger History",
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                  )
                )
              }
            )
            Tab(
              selected = statsTabIdx == 1,
              onClick = { statsTabIdx = 1 },
              text = {
                Text(
                  text = "Game Records",
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                  )
                )
              }
            )
          }

          // Tab Content
          if (statsTabIdx == 0) {
            // Recent match logs
            if (allRecords.isEmpty()) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(180.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "No matches in the parlor ledger yet.\nPlay a game to record stats!",
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = InkMuted,
                    textAlign = TextAlign.Center
                  )
                )
              }
            } else {
              LazyColumn(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(200.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                items(allRecords) { record ->
                  RecordItem(record)
                }
              }
            }
          } else {
            // Detailed breakdown per game (Wins, Losses, Draws for vsBot & 2P, High Scores)
            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              val playableGames = CATALOG_GAMES.filter { it.isPlayable }
              items(playableGames) { game ->
                val stat = allStats.find { it.gameId == game.id }
                GameDetailStatCard(game = game, stat = stat)
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          // Bottom Action Row: Reset Stats & Sign Out
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            TextButton(
              onClick = { showResetConfirmDialog = true },
              modifier = Modifier.testTag("reset_stats_button")
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteSweep,
                contentDescription = "Reset Stats",
                tint = WaxSealRed,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Reset Stats",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = WaxSealRed,
                  fontWeight = FontWeight.Bold
                )
              )
            }

            TextButton(
              onClick = {
                showProfileDialog = false
                coroutineScope.launch {
                  repository.signOut()
                  onSignOut()
                }
              },
              modifier = Modifier.testTag("sign_out_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Sign Out",
                tint = InkMuted,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Sign Out",
                style = MaterialTheme.typography.labelSmall.copy(color = InkMuted)
              )
            }
          }
        }
      },
      confirmButton = {},
      containerColor = ParchmentLight
    )
  }
}

@Composable
fun GameDetailStatCard(game: GameItem, stat: GameStat?) {
  val vsBotWins = stat?.vsBotWins ?: 0
  val vsBotLosses = stat?.vsBotLosses ?: 0
  val vsBotDraws = stat?.vsBotDraws ?: 0
  val pvpP1Wins = stat?.pvpP1Wins ?: 0
  val pvpP2Wins = stat?.pvpP2Wins ?: 0
  val pvpDraws = stat?.pvpDraws ?: 0
  val bestScore = stat?.bestScoreText ?: "None yet"

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(ParchmentBase)
      .border(1.dp, ParchmentBorder, RoundedCornerShape(8.dp))
      .padding(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = game.icon,
          contentDescription = null,
          tint = game.accentColor,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = game.title,
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = InkBlack
          )
        )
      }

      Surface(
        color = GoldLeaf.copy(alpha = 0.2f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, GoldLeaf)
      ) {
        Text(
          text = "Best: $bestScore",
          style = MaterialTheme.typography.labelSmall.copy(
            color = MaroonPrimary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
          ),
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Single Player vs Bot stats
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "vs Bot:",
        style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold)
      )
      Text(
        text = "$vsBotWins Wins • $vsBotLosses Losses • $vsBotDraws Draws",
        style = MaterialTheme.typography.labelSmall.copy(color = ForestGreen)
      )
    }

    // Two-Player Pass & Play stats
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "2-Player:",
        style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold)
      )
      Text(
        text = "P1: $pvpP1Wins • P2: $pvpP2Wins • $pvpDraws Draws",
        style = MaterialTheme.typography.labelSmall.copy(color = MaroonPrimary)
      )
    }
  }
}

@Composable
fun StatColumn(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineMedium.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        color = MaroonPrimary
      )
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        color = InkMuted,
        fontWeight = FontWeight.Medium
      )
    )
  }
}

@Composable
fun RecordItem(record: GameRecord) {
  val dateStr = remember(record.timestamp) {
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(record.timestamp))
  }

  val isVsBot = record.mode == "VS_BOT"

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(ParchmentBase)
      .border(1.dp, ParchmentBorder, RoundedCornerShape(6.dp))
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Column {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = record.gameName,
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = InkBlack
          )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Surface(
          color = if (isVsBot) ForestGreen.copy(alpha = 0.2f) else MaroonPrimary.copy(alpha = 0.2f),
          shape = RoundedCornerShape(4.dp)
        ) {
          Text(
            text = if (isVsBot) "vs Bot" else "2-Player",
            style = MaterialTheme.typography.labelSmall.copy(
              color = if (isVsBot) ForestGreen else MaroonPrimary,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
          )
        }
      }
      Text(
        text = "${record.player1Name} vs ${record.player2Name} • ${record.roundsOrScore} • $dateStr",
        style = MaterialTheme.typography.bodySmall.copy(
          color = InkMuted,
          fontSize = 10.sp
        )
      )
    }

    Surface(
      color = if (record.winner.contains("1") || record.winner.contains("Player")) MaroonPrimary else ForestGreen,
      shape = RoundedCornerShape(4.dp)
    ) {
      Text(
        text = "Win: ${record.winner.take(7)}",
        style = MaterialTheme.typography.labelSmall.copy(
          color = ParchmentLight,
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
      )
    }
  }
}
