package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File

data class VintageAvatar(
  val id: Int,
  val name: String,
  val symbol: String,
  val primaryColor: Color,
  val secondaryColor: Color,
  val description: String
)

object VintageAvatarCatalog {
  val AVATARS = listOf(
    VintageAvatar(
      id = 0,
      name = "Crimson Pawn",
      symbol = "♟",
      primaryColor = MaroonPrimary,
      secondaryColor = Color(0xFF4A1017),
      description = "Carved mahogany wooden pawn stained in deep vintage crimson."
    ),
    VintageAvatar(
      id = 1,
      name = "Verdant Pawn",
      symbol = "♟",
      primaryColor = ForestGreen,
      secondaryColor = Color(0xFF163820),
      description = "Classic parlor game piece turned from dense forest cedar."
    ),
    VintageAvatar(
      id = 2,
      name = "Brass Pawn",
      symbol = "♟",
      primaryColor = Color(0xFF996515),
      secondaryColor = Color(0xFF6B4408),
      description = "Turned from antique brass with a warm, burnished luster."
    ),
    VintageAvatar(
      id = 3,
      name = "Ebony Pawn",
      symbol = "♟",
      primaryColor = WoodEspresso,
      secondaryColor = Color(0xFF140D0A),
      description = "Dark hand-polished espresso wood from the parlor master's set."
    ),
    VintageAvatar(
      id = 4,
      name = "Ivory Pawn",
      symbol = "♙",
      primaryColor = ParchmentDark,
      secondaryColor = ParchmentBorder,
      description = "Smooth bone-white piece with delicate hand-chiseled rings."
    ),
    VintageAvatar(
      id = 5,
      name = "Royal Knight",
      symbol = "♞",
      primaryColor = Color(0xFF243B53),
      secondaryColor = Color(0xFF102A43),
      description = "Carved wooden steed representing tactical maneuvering."
    ),
    VintageAvatar(
      id = 6,
      name = "Gilded Crown",
      symbol = "♛",
      primaryColor = GoldLeaf,
      secondaryColor = AntiqueBrass,
      description = "Emblem of sovereignty, awarded to grand parlor champions."
    ),
    VintageAvatar(
      id = 7,
      name = "Carved Die",
      symbol = "🎲",
      primaryColor = WoodWarm,
      secondaryColor = WoodMedium,
      description = "Hand-drilled wooden pip die, the universal symbol of tabletop play."
    ),
    VintageAvatar(
      id = 8,
      name = "Sandglass",
      symbol = "⏳",
      primaryColor = AntiqueBrass,
      secondaryColor = WoodDark,
      description = "Turn-measuring hourglass representing patient foresight."
    ),
    VintageAvatar(
      id = 9,
      name = "Ancient Scroll",
      symbol = "📜",
      primaryColor = ParchmentBase,
      secondaryColor = WoodMedium,
      description = "Keeper of original rules and timeless invented parlor games."
    ),
    VintageAvatar(
      id = 10,
      name = "Compass Rose",
      symbol = "🧭",
      primaryColor = Color(0xFF7B341E),
      secondaryColor = Color(0xFF4C1D0F),
      description = "Brass needle compass charting paths through uncharted games."
    ),
    VintageAvatar(
      id = 11,
      name = "Skeleton Key",
      symbol = "🗝️",
      primaryColor = GoldLeaf,
      secondaryColor = Color(0xFF5E450E),
      description = "Forged brass key that unlocks secret codes and hidden vaults."
    )
  )

  fun getAvatar(id: Int): VintageAvatar {
    return AVATARS.find { it.id == id } ?: AVATARS[0]
  }
}

@Composable
fun VintageAvatarView(
  avatarId: Int,
  modifier: Modifier = Modifier,
  customImagePath: String? = null,
  size: Dp = 40.dp,
  isSelected: Boolean = false,
  showBorder: Boolean = true,
  onClick: (() -> Unit)? = null
) {
  val hasCustomImage = customImagePath != null && File(customImagePath).exists()
  val avatar = VintageAvatarCatalog.getAvatar(avatarId)
  val isLightBg = avatar.id == 4 || avatar.id == 9

  Box(
    modifier = modifier
      .size(size)
      .shadow(if (isSelected) 4.dp else 2.dp, CircleShape)
      .clip(CircleShape)
      .background(
        brush = Brush.radialGradient(
          colors = listOf(avatar.primaryColor, avatar.secondaryColor)
        )
      )
      .then(
        if (showBorder) {
          Modifier.border(
            width = if (isSelected) 2.5.dp else 1.5.dp,
            color = if (isSelected) GoldLeaf else ParchmentBorder,
            shape = CircleShape
          )
        } else Modifier
      )
      .then(
        if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
      ),
    contentAlignment = Alignment.Center
  ) {
    if (hasCustomImage) {
      AsyncImage(
        model = File(customImagePath!!),
        contentDescription = "Custom Avatar",
        modifier = Modifier.fillMaxSize()
      )
    } else {
      Text(
        text = avatar.symbol,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          color = if (isLightBg) InkBlack else ParchmentLight,
          fontSize = (size.value * 0.45f).sp
        )
      )
    }
  }
}
