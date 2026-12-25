package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.GoldLeaf
import com.example.ui.theme.InkBlack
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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Distinct, hand-carved vintage wooden game tile emblem matching the classic
 * board-game parlor aesthetic (warm tones, wood grain bevels, wax seals, brass inlays).
 */
@Composable
fun VintageGameEmblem(
  gameId: String,
  modifier: Modifier = Modifier,
  size: Dp = 80.dp
) {
  Box(
    modifier = modifier
      .size(size)
      .shadow(4.dp, RoundedCornerShape(12.dp))
      .clip(RoundedCornerShape(12.dp))
      .background(
        Brush.verticalGradient(
          colors = listOf(WoodMedium, WoodDark, WoodEspresso)
        )
      )
      .border(1.5.dp, AntiqueBrass, RoundedCornerShape(12.dp)),
    contentAlignment = Alignment.Center
  ) {
    // Carved wood relief canvas
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawWoodBoxRelief(gameId)
    }

    // Centered themed emblem badge
    when (gameId) {
      "arcade_racer" -> ChariotRaceEmblem(size * 0.58f)
      "word_ladder" -> WordLadderEmblem(size * 0.58f)
      "secret_code" -> SecretCodeEmblem(size * 0.58f)
      "math_tug" -> MathTugEmblem(size * 0.58f)
      "chariot_race" -> ChariotRaceEmblem(size * 0.58f)
      "tap_derby" -> TapDerbyEmblem(size * 0.58f)
      "duel_of_wits" -> DuelOfWitsEmblem(size * 0.58f)
      "arm_wrestling" -> ArmWrestlingEmblem(size * 0.58f)
      "shooting_gallery" -> ShootingGalleryEmblem(size * 0.58f)
      "archers_duel" -> ArchersDuelEmblem(size * 0.58f)
      "trap_trail" -> TrapTrailEmblem(size * 0.58f)
      "number_merge" -> GenericEmblemBadge(Icons.Filled.GridOn, AntiqueBrass, size * 0.58f)
      "emoji_riddle" -> GenericEmblemBadge(Icons.Filled.Psychology, WaxSealRed, size * 0.58f)
      else -> GenericEmblemBadge(Icons.Filled.Casino, GoldLeaf, size * 0.58f)
    }
  }
}

private fun DrawScope.drawWoodBoxRelief(gameId: String) {
  val w = size.width
  val h = size.height

  // Inset carved border
  drawRoundRect(
    color = WoodDark.copy(alpha = 0.8f),
    topLeft = Offset(4f, 4f),
    size = Size(w - 8f, h - 8f),
    cornerRadius = CornerRadius(8f, 8f),
    style = Stroke(width = 2f)
  )

  // Inner parchment glow
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(ParchmentLight.copy(alpha = 0.25f), Color.Transparent),
      center = Offset(w / 2f, h / 2f),
      radius = w * 0.45f
    )
  )

  // Corner brass rivets
  val rivetRadius = 3f
  val rivetOffset = 8f
  val rivetColor = AntiqueBrass
  drawCircle(rivetColor, rivetRadius, Offset(rivetOffset, rivetOffset))
  drawCircle(rivetColor, rivetRadius, Offset(w - rivetOffset, rivetOffset))
  drawCircle(rivetColor, rivetRadius, Offset(rivetOffset, h - rivetOffset))
  drawCircle(rivetColor, rivetRadius, Offset(w - rivetOffset, h - rivetOffset))
}

@Composable
private fun WordLadderEmblem(size: Dp) {
  // Wax seal stamp with letter rungs
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(WaxSealRed)
      .border(1.5.dp, GoldLeaf.copy(alpha = 0.8f), CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.TextFields,
      contentDescription = "Word Ladder Seal",
      tint = ParchmentBase,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun SecretCodeEmblem(size: Dp) {
  // Brass lock & safe combination dial
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(ForestGreen)
      .border(1.5.dp, AntiqueBrass, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.Lock,
      contentDescription = "Secret Code Vault",
      tint = ParchmentLight,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun MathTugEmblem(size: Dp) {
  // Knotted hemp rope & flag clash
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(MustardYellow)
      .border(1.5.dp, WoodDark, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.SportsKabaddi,
      contentDescription = "Math Tug Rope",
      tint = WoodEspresso,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun ChariotRaceEmblem(size: Dp) {
  // Carved chariot wheel & road marker
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(WoodWarm)
      .border(1.5.dp, GoldLeaf, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.Navigation,
      contentDescription = "Chariot Track",
      tint = ParchmentLight,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun TapDerbyEmblem(size: Dp) {
  // Golden horse shoe & rapid sprint
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(AntiqueBrass)
      .border(1.5.dp, GoldLeaf, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.FlashOn,
      contentDescription = "Tap Derby Sprint",
      tint = WoodEspresso,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun DuelOfWitsEmblem(size: Dp) {
  // Heraldic shield & fencing clash
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(MaroonPrimary)
      .border(1.5.dp, AntiqueBrass, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.Shield,
      contentDescription = "Duel of Wits",
      tint = ParchmentBase,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun ArmWrestlingEmblem(size: Dp) {
  // Tavern table clash & gavel clamp
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(WoodDark)
      .border(1.5.dp, WaxSealRed, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.Gavel,
      contentDescription = "Arm Wrestling Clash",
      tint = GoldLeaf,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun ShootingGalleryEmblem(size: Dp) {
  // Carnival star target
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(WaxSealRed)
      .border(1.5.dp, GoldLeaf, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.Star,
      contentDescription = "Carnival Targets",
      tint = ParchmentLight,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun ArchersDuelEmblem(size: Dp) {
  // Bullseye concentric target
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(ForestGreen)
      .border(1.5.dp, GoldLeaf, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.TrackChanges,
      contentDescription = "Archer Bullseye",
      tint = ParchmentBase,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun TrapTrailEmblem(size: Dp) {
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(WoodMedium)
      .border(1.5.dp, AntiqueBrass, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Filled.Extension,
      contentDescription = "Trap Trail Maze",
      tint = ParchmentLight,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}

@Composable
private fun GenericEmblemBadge(icon: ImageVector, color: Color, size: Dp) {
  Box(
    modifier = Modifier
      .size(size)
      .shadow(2.dp, CircleShape)
      .clip(CircleShape)
      .background(color)
      .border(1.dp, AntiqueBrass, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = ParchmentLight,
      modifier = Modifier.size(size * 0.65f)
    )
  }
}
