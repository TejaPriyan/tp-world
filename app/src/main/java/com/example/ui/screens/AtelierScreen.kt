package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GeneratedArt
import com.example.data.repository.TPWorldRepository
import com.example.data.service.GeminiImageService
import com.example.ui.components.ParchmentCard
import com.example.ui.components.VintageBackground
import com.example.ui.components.VintageButton
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.GoldLeaf
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.ParchmentBase
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.WaxSealRed
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtelierScreen(
  repository: TPWorldRepository,
  onNavigateHome: () -> Unit
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val imageService = remember { GeminiImageService(context) }

  val allArt by repository.allGeneratedArt.collectAsState(initial = emptyList())
  val userProfile by repository.userProfile.collectAsState(initial = null)

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Game Cover, 1: Avatar Pawn, 2: Wax Seal, 3: Gallery
  var promptText by remember { mutableStateOf("") }
  var isGenerating by remember { mutableStateOf(false) }
  var statusMessage by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  // Current active result
  var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var currentSavedFilePath by remember { mutableStateOf<String?>(null) }
  var inputBitmapForEditing by remember { mutableStateOf<Bitmap?>(null) }
  var selectedTargetGameId by remember { mutableStateOf("chariot_race") }
  var selectedStyleIndex by remember { mutableIntStateOf(0) }

  val coverStyles = listOf(
    "Victorian Lithograph Poster" to "Victorian 1890s detailed color lithograph, ornate borders, vintage parlor board game box cover, high detail",
    "Embossed Gold & Mahogany" to "Carved mahogany wooden box cover with heavy embossed 24k gold leaf filigree, renaissance craftsmanship",
    "Sepia Copperplate Engraving" to "19th century sepia copperplate engraving on aged parchment, exquisite line work",
    "Steampunk Brass & Velvet" to "Steampunk brass clockwork mechanisms, velvet inlay, vintage mechanical illustration"
  )

  val avatarStyles = listOf(
    "Carved Wooden Pawn" to "Finely hand-carved polished walnut and oak wooden board game pawn figure, tabletop miniature, warm studio lighting",
    "Antique Ivory & Brass Token" to "Antique aged ivory token with inlaid brass trim, vintage parlor game piece, circular emblem",
    "Stained Glass Medallion" to "Medieval stained glass circular miniature medallion, rich jewel tones, leaded borders",
    "Imperial Wax Figurine" to "Detailed sealing wax sculpture miniature, glossy deep crimson finish, royal seal aesthetic"
  )

  val sealStyles = listOf(
    "Crimson Royal Wax Seal" to "Authentic glossy crimson-red melting wax seal stamped onto aged tea-stained parchment paper, ornate double-circle border, sharp relief",
    "Imperial Gold Leaf Stamp" to "Imperial gold leaf metallic seal embossed with royal crest on antique deckle-edged manuscript",
    "Forest Green Emerald Seal" to "Deep emerald green wax seal with gilded gold dusted highlights, tournament champion insignia",
    "Deep Cobalt Knight's Seal" to "Royal cobalt blue sealing wax stamped with silver filigree emblem, heraldic banner"
  )

  val currentStyleList = when (selectedTab) {
    0 -> coverStyles
    1 -> avatarStyles
    else -> sealStyles
  }

  val promptPresets = when (selectedTab) {
    0 -> listOf(
      "Roman Colosseum chariot race with thundering steeds and gold laurels",
      "Victorian carnival rifle gallery with spinning mechanical ducks and brass targets",
      "Two masked fencers clashing rapiers under chandeliers in a grand ballroom",
      "Tavern arm wrestling duel between iron-forged blacksmiths over a wooden keg",
      "High-stakes steeple race with thoroughbred horses leaping stone fences"
    )
    1 -> listOf(
      "Regal roaring lion carved from antique teak wood with ruby gemstone eyes",
      "Wise mechanical owl with brass gears and tiny reading monocle",
      "Stately medieval knight helmet with golden plume carved in polished oak",
      "Mythical sea serpent pawn coiled around an antique brass compass",
      "Royal crowned fox with emerald cloak, wooden parlor token"
    )
    2 -> listOf(
      "Double-headed imperial eagle clutching laurel wreath and crossed sceptres",
      "Galloping war chariot flanked by Roman SPQR standards and stars",
      "Crossed antique rapiers beneath a crowned ducal coronet",
      "Golden bullseye target pierced by three ornate fletched arrows",
      "Victorian anchor entwined with laurel leaves, champion insignia"
    )
    else -> emptyList()
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "The Parlor Atelier",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MaroonPrimary
              )
            )
            Text(
              text = "Custom Box Covers, Avatars & Wax Seals • Powered by Gemini",
              style = MaterialTheme.typography.labelSmall.copy(
                color = InkMuted,
                fontSize = 10.sp
              )
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateHome, modifier = Modifier.testTag("atelier_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Parlor",
              tint = InkBlack
            )
          }
        },
        actions = {
          Surface(
            color = if (imageService.isApiKeyConfigured) ForestGreen.copy(alpha = 0.15f) else GoldLeaf.copy(alpha = 0.25f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (imageService.isApiKeyConfigured) ForestGreen else GoldLeaf),
            modifier = Modifier.padding(end = 8.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = if (imageService.isApiKeyConfigured) Icons.Filled.AutoAwesome else Icons.Filled.Key,
                contentDescription = null,
                tint = if (imageService.isApiKeyConfigured) ForestGreen else MaroonPrimary,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (imageService.isApiKeyConfigured) "Gemini Active" else "Procedural Mode",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = if (imageService.isApiKeyConfigured) ForestGreen else MaroonPrimary,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp
                )
              )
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
        // Mode Tabs
        ScrollableTabRow(
          selectedTabIndex = selectedTab,
          containerColor = ParchmentBase,
          contentColor = MaroonPrimary,
          edgePadding = 12.dp,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
              color = MaroonPrimary
            )
          }
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0; selectedStyleIndex = 0 },
            text = { Text("Game Box Cover", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Filled.Games, contentDescription = null, modifier = Modifier.size(16.dp)) }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1; selectedStyleIndex = 0 },
            text = { Text("Avatar Pawn", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp)) }
          )
          Tab(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2; selectedStyleIndex = 0 },
            text = { Text("Wax Seal / Medal", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Filled.MilitaryTech, contentDescription = null, modifier = Modifier.size(16.dp)) }
          )
          Tab(
            selected = selectedTab == 3,
            onClick = { selectedTab = 3 },
            text = { Text("Gallery (${allArt.size})", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Filled.Collections, contentDescription = null, modifier = Modifier.size(16.dp)) }
          )
        }

        if (selectedTab == 3) {
          // GALLERY VIEW
          if (allArt.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = Icons.Filled.Palette,
                  contentDescription = null,
                  tint = InkMuted,
                  modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = "Your Atelier Gallery is empty.",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                  )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Generate a vintage box cover, token avatar, or royal seal to display here.",
                  style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, textAlign = TextAlign.Center)
                )
              }
            }
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              items(allArt) { art ->
                ParchmentCard(
                  modifier = Modifier.fillMaxWidth(),
                  backgroundColor = ParchmentLight
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    val file = File(art.localFilePath)
                    if (file.exists()) {
                      AsyncImage(
                        model = file,
                        contentDescription = art.title,
                        modifier = Modifier
                          .size(70.dp)
                          .clip(if (art.type == "AVATAR" || art.type == "WAX_SEAL") CircleShape else RoundedCornerShape(6.dp))
                          .border(
                            1.5.dp,
                            GoldLeaf,
                            if (art.type == "AVATAR" || art.type == "WAX_SEAL") CircleShape else RoundedCornerShape(6.dp)
                          )
                      )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                          color = MaroonPrimary.copy(alpha = 0.15f),
                          shape = RoundedCornerShape(4.dp)
                        ) {
                          Text(
                            text = art.type.replace("_", " "),
                            style = MaterialTheme.typography.labelSmall.copy(
                              color = MaroonPrimary,
                              fontWeight = FontWeight.Bold,
                              fontSize = 9.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                          )
                        }
                        if (art.targetGameId != null) {
                          Spacer(modifier = Modifier.width(6.dp))
                          Text(
                            text = "Game: ${art.targetGameId}",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 10.sp)
                          )
                        }
                      }
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = art.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                          fontFamily = FontFamily.Serif,
                          fontWeight = FontWeight.Bold,
                          color = InkBlack
                        )
                      )
                      Text(
                        text = art.prompt,
                        style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 11.sp),
                        maxLines = 2
                      )

                      Spacer(modifier = Modifier.height(6.dp))

                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (art.type == "AVATAR") {
                          VintageButton(
                            text = "Equip Avatar",
                            onClick = {
                              coroutineScope.launch {
                                repository.updateCustomAvatarPhoto(art.localFilePath)
                                statusMessage = "Equipped ${art.title} as your parlor avatar!"
                              }
                            },
                            color = ForestGreen,
                            modifier = Modifier.height(28.dp)
                          )
                        }
                        IconButton(
                          onClick = {
                            coroutineScope.launch {
                              repository.deleteGeneratedArt(art.id)
                            }
                          },
                          modifier = Modifier.size(28.dp)
                        ) {
                          Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete",
                            tint = WaxSealRed,
                            modifier = Modifier.size(16.dp)
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        } else {
          // CREATION / EDITING STUDIO
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // API Key Info Banner if missing
            if (!imageService.isApiKeyConfigured) {
              item {
                Surface(
                  color = GoldLeaf.copy(alpha = 0.2f),
                  border = BorderStroke(1.dp, GoldLeaf),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = Icons.Filled.AutoAwesome,
                      contentDescription = null,
                      tint = MaroonPrimary,
                      modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "Tip: To enable gemini-3.1-flash-image-preview, set your GEMINI_API_KEY in the AI Studio Secrets panel. Procedural handcrafted vintage art will be generated in the meantime!",
                      style = MaterialTheme.typography.bodySmall.copy(
                        color = InkBlack,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif
                      )
                    )
                  }
                }
              }
            }

            // Target Game Selector (for Game Cover tab)
            if (selectedTab == 0) {
              item {
                Text(
                  text = "Choose Game to Customize Cover:",
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = InkBlack
                  )
                )
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  modifier = Modifier.padding(top = 4.dp)
                ) {
                  val games = listOf(
                    "arcade_racer" to "Arcade Grand Prix",
                    "chariot_race" to "Chariot Race",
                    "tap_derby" to "Tap Derby",
                    "duel_of_wits" to "Duel of Wits",
                    "arm_wrestling" to "Arm Wrestling",
                    "shooting_gallery" to "Shooting Gallery",
                    "archers_duel" to "Archer's Duel",
                    "word_ladder" to "Word Ladder",
                    "secret_code" to "Secret Code",
                    "math_tug" to "Math Tug"
                  )
                  items(games) { (id, name) ->
                    val isSelected = selectedTargetGameId == id
                    Surface(
                      color = if (isSelected) MaroonPrimary else ParchmentBase,
                      shape = RoundedCornerShape(6.dp),
                      border = BorderStroke(1.dp, if (isSelected) GoldLeaf else ParchmentBorder),
                      modifier = Modifier.clickable { selectedTargetGameId = id }
                    ) {
                      Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall.copy(
                          color = if (isSelected) ParchmentLight else InkBlack,
                          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                      )
                    }
                  }
                }
              }
            }

            // Style Preset Selection
            item {
              Text(
                text = "Artistic Victorian Style:",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Serif,
                  color = InkBlack
                )
              )
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp)
              ) {
                items(currentStyleList.indices.toList()) { idx ->
                  val (styleTitle, _) = currentStyleList[idx]
                  val isSelected = selectedStyleIndex == idx
                  Surface(
                    color = if (isSelected) WoodWarm else ParchmentBase,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (isSelected) GoldLeaf else ParchmentBorder),
                    modifier = Modifier.clickable { selectedStyleIndex = idx }
                  ) {
                    Text(
                      text = styleTitle,
                      style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isSelected) ParchmentLight else InkBlack,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                      ),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                  }
                }
              }
            }

            // Quick Prompt Inspiration Chips
            item {
              Text(
                text = "Parlor Inspiration Ideas (Tap to fill prompt):",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Serif,
                  color = InkBlack
                )
              )
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp)
              ) {
                items(promptPresets) { preset ->
                  Surface(
                    color = ParchmentLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier.clickable { promptText = preset }
                  ) {
                    Text(
                      text = "✦ $preset",
                      style = MaterialTheme.typography.bodySmall.copy(
                        color = InkBlack,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif
                      ),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                  }
                }
              }
            }

            // Prompt Input Field
            item {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = if (inputBitmapForEditing != null) "Editing Instruction (AI Revision):" else "Artwork Text Prompt:",
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = MaroonPrimary
                  )
                )
                OutlinedTextField(
                  value = promptText,
                  onValueChange = { promptText = it },
                  placeholder = {
                    Text(
                      text = if (selectedTab == 0) "Describe your vintage parlor game cover..." else if (selectedTab == 1) "Describe your wooden pawn or token..." else "Describe your imperial wax seal insignia...",
                      style = MaterialTheme.typography.bodySmall.copy(color = InkMuted)
                    )
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .testTag("atelier_prompt_input"),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ParchmentBase,
                    unfocusedContainerColor = ParchmentBase,
                    focusedBorderColor = MaroonPrimary,
                    unfocusedBorderColor = ParchmentBorder
                  )
                )
              }
            }

            // If editing an existing bitmap, show badge
            if (inputBitmapForEditing != null) {
              item {
                Surface(
                  color = AntiqueBrass.copy(alpha = 0.3f),
                  shape = RoundedCornerShape(6.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Filled.Edit, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Editing Mode Active: Revising current artwork with prompt.",
                        style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold)
                      )
                    }
                    TextButton(onClick = { inputBitmapForEditing = null }) {
                      Text("Cancel Edit", style = MaterialTheme.typography.labelSmall.copy(color = WaxSealRed))
                    }
                  }
                }
              }
            }

            // Generate Button
            item {
              VintageButton(
                text = if (isGenerating) "Engraving Artwork with Gemini..." else if (inputBitmapForEditing != null) "Apply AI Edit to Image" else "Generate Artwork with Gemini",
                onClick = {
                  if (promptText.isBlank()) {
                    statusMessage = "Please write a prompt or pick an inspiration preset."
                    isError = true
                    return@VintageButton
                  }
                  isGenerating = true
                  statusMessage = null
                  isError = false

                  val stylePrefix = currentStyleList.getOrNull(selectedStyleIndex)?.second ?: ""
                  coroutineScope.launch {
                    val result = imageService.generateOrEditImage(
                      prompt = promptText,
                      stylePromptPrefix = stylePrefix,
                      inputBitmapToEdit = inputBitmapForEditing
                    )

                    result.onSuccess { bmp ->
                      currentBitmap = bmp
                      val prefix = when (selectedTab) {
                        0 -> "cover_${selectedTargetGameId}"
                        1 -> "avatar"
                        else -> "seal"
                      }
                      val path = imageService.saveBitmapToInternalStorage(bmp, prefix)
                      currentSavedFilePath = path

                      val type = when (selectedTab) {
                        0 -> "GAME_COVER"
                        1 -> "AVATAR"
                        else -> "WAX_SEAL"
                      }
                      val artTitle = promptText.take(24).trim().ifBlank { "Parlor Creation" }
                      val art = GeneratedArt(
                        type = type,
                        targetGameId = if (type == "GAME_COVER") selectedTargetGameId else null,
                        title = artTitle,
                        prompt = promptText,
                        styleName = currentStyleList.getOrNull(selectedStyleIndex)?.first ?: "Vintage",
                        localFilePath = path
                      )
                      repository.saveGeneratedArt(art)

                      // If avatar tab, also equip
                      if (type == "AVATAR") {
                        repository.updateCustomAvatarPhoto(path)
                        statusMessage = "Generated & automatically equipped as your Parlor Avatar!"
                      } else if (type == "GAME_COVER") {
                        statusMessage = "Generated custom cover for $selectedTargetGameId!"
                      } else {
                        statusMessage = "Imperial Wax Seal created and stored in your gallery!"
                      }
                      inputBitmapForEditing = null
                      isGenerating = false
                    }.onFailure { err ->
                      isGenerating = false
                      isError = true
                      statusMessage = "Generation note: ${err.message ?: "Could not complete. Try again."}"
                    }
                  }
                },
                enabled = !isGenerating,
                leadingIcon = if (isGenerating) null else Icons.Filled.AutoAwesome,
                color = MaroonPrimary,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("generate_art_button")
              )
            }

            // Status message
            if (statusMessage != null) {
              item {
                Surface(
                  color = if (isError) WaxSealRed.copy(alpha = 0.15f) else ForestGreen.copy(alpha = 0.15f),
                  shape = RoundedCornerShape(6.dp),
                  border = BorderStroke(1.dp, if (isError) WaxSealRed else ForestGreen),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Text(
                    text = statusMessage!!,
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = if (isError) WaxSealRed else ForestGreen,
                      fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(10.dp),
                    textAlign = TextAlign.Center
                  )
                }
              }
            }

            // Preview & Actions Card
            if (currentBitmap != null) {
              item {
                ParchmentCard(
                  modifier = Modifier.fillMaxWidth(),
                  backgroundColor = WoodDark
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Text(
                      text = "Masterpiece Preview",
                      style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = GoldLeaf
                      )
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val isCircular = selectedTab == 1 || selectedTab == 2
                    Box(
                      modifier = Modifier
                        .size(220.dp)
                        .shadow(8.dp, if (isCircular) CircleShape else RoundedCornerShape(12.dp))
                        .clip(if (isCircular) CircleShape else RoundedCornerShape(12.dp))
                        .background(ParchmentBase)
                        .border(4.dp, GoldLeaf, if (isCircular) CircleShape else RoundedCornerShape(12.dp)),
                      contentAlignment = Alignment.Center
                    ) {
                      Image(
                        bitmap = currentBitmap!!.asImageBitmap(),
                        contentDescription = "Generated Parlor Art",
                        modifier = Modifier.fillMaxSize()
                      )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action buttons
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      if (selectedTab == 0) {
                        VintageButton(
                          text = "Set as Game Cover",
                          onClick = {
                            statusMessage = "Applied as cover for $selectedTargetGameId!"
                          },
                          color = ForestGreen,
                          leadingIcon = Icons.Filled.Check,
                          modifier = Modifier.weight(1f)
                        )
                      } else if (selectedTab == 1) {
                        VintageButton(
                          text = "Equip as Avatar",
                          onClick = {
                            coroutineScope.launch {
                              if (currentSavedFilePath != null) {
                                repository.updateCustomAvatarPhoto(currentSavedFilePath)
                                statusMessage = "Equipped as your active Parlor Avatar!"
                              }
                            }
                          },
                          color = ForestGreen,
                          leadingIcon = Icons.Filled.Check,
                          modifier = Modifier.weight(1f)
                        )
                      }

                      VintageButton(
                        text = "Edit with AI",
                        onClick = {
                          inputBitmapForEditing = currentBitmap
                          promptText = "Refine details, add ornate gold borders and antique weathering"
                        },
                        color = WoodWarm,
                        leadingIcon = Icons.Filled.Edit,
                        modifier = Modifier.weight(1f)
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
