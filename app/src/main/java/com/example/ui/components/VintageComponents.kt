package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import coil.compose.AsyncImage
import java.io.File
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.WaxSealRed
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodEspresso
import com.example.ui.theme.WoodLight
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm

/**
 * Vintage background canvas with subtle warm wood grain and paper felt tones
 */
@Composable
fun VintageBackground(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        brush = Brush.verticalGradient(
          colors = listOf(
            Color(0xFF2C1910),
            Color(0xFF382216),
            Color(0xFF24140D)
          )
        )
      )
      .drawBehind {
        // Draw subtle wood grain stripes / paper textures
        val grainColor = Color(0x12000000)
        val step = 32.dp.toPx()
        var y = 0f
        while (y < size.height) {
          drawLine(
            color = grainColor,
            start = Offset(0f, y),
            end = Offset(size.width, y + 16f),
            strokeWidth = 2.dp.toPx()
          )
          y += step
        }
      }
  ) {
    content()
  }
}

/**
 * Tactile wooden tile representing a letter, digit, or game token
 */
@Composable
fun WoodenTile(
  text: String,
  modifier: Modifier = Modifier,
  subText: String? = null,
  isSelected: Boolean = false,
  isHighlighted: Boolean = false,
  sizeDp: Dp = 52.dp,
  onClick: (() -> Unit)? = null
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val elevation by animateFloatAsState(
    targetValue = if (isPressed) 1f else if (isSelected) 6f else 3f,
    animationSpec = spring(),
    label = "tileElevation"
  )

  val tileColor = when {
    isHighlighted -> GoldLeaf
    isSelected -> ParchmentLight
    else -> ParchmentBase
  }

  val borderColor = when {
    isHighlighted -> MaroonPrimary
    isSelected -> GoldLeaf
    else -> ParchmentBorder
  }

  Box(
    modifier = modifier
      .size(sizeDp)
      .shadow(elevation.dp, RoundedCornerShape(8.dp), spotColor = Color(0x66000000))
      .clip(RoundedCornerShape(8.dp))
      .background(
        brush = Brush.verticalGradient(
          colors = listOf(
            tileColor,
            if (isHighlighted) MustardYellow else ParchmentDark
          )
        )
      )
      .border(
        width = if (isSelected || isHighlighted) 2.dp else 1.2.dp,
        color = borderColor,
        shape = RoundedCornerShape(8.dp)
      )
      .then(
        if (onClick != null) {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
          )
        } else Modifier
      ),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = text,
        style = MaterialTheme.typography.titleLarge.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          fontSize = (sizeDp.value * 0.44f).sp,
          color = if (isHighlighted) MaroonPrimary else InkBlack
        ),
        textAlign = TextAlign.Center
      )
      if (subText != null) {
        Text(
          text = subText,
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            color = InkMuted
          )
        )
      }
    }
  }
}

/**
 * Parchment surface with vintage double-ruled border
 */
@Composable
fun ParchmentCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(12.dp),
  backgroundColor: Color = ParchmentBase,
  borderColor: Color = ParchmentBorder,
  elevation: Dp = 4.dp,
  content: @Composable () -> Unit
) {
  Box(
    modifier = modifier
      .shadow(elevation, shape, spotColor = Color(0x55000000))
      .clip(shape)
      .background(backgroundColor)
      .border(BorderStroke(1.5.dp, borderColor), shape)
      .padding(2.dp)
      .border(BorderStroke(0.6.dp, borderColor.copy(alpha = 0.5f)), shape)
  ) {
    content()
  }
}

/**
 * Tactile wooden game box card for games selection
 */
@Composable
fun WoodenGameBox(
  title: String,
  tagline: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  isAvailable: Boolean = true,
  onClick: () -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val offsetY by animateFloatAsState(targetValue = if (isPressed) 2f else 0f, label = "boxPress")

  Card(
    modifier = modifier
      .offset(y = offsetY.dp)
      .fillMaxWidth()
      .shadow(
        elevation = if (isPressed) 2.dp else 6.dp,
        shape = RoundedCornerShape(14.dp),
        spotColor = Color(0x88000000)
      )
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      ),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = WoodDark
    ),
    border = BorderStroke(1.5.dp, WoodWarm)
  ) {
    Column(
      modifier = Modifier
        .background(
          brush = Brush.verticalGradient(
            colors = listOf(
              WoodMedium,
              WoodDark
            )
          )
        )
        .padding(16.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Wooden inset tile for icon
        Box(
          modifier = Modifier
            .size(50.dp)
            .shadow(3.dp, RoundedCornerShape(10.dp))
            .background(
              brush = Brush.radialGradient(
                colors = listOf(
                  accentColor,
                  accentColor.copy(alpha = 0.7f)
                )
              ),
              shape = RoundedCornerShape(10.dp)
            )
            .border(1.2.dp, GoldLeaf, RoundedCornerShape(10.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = ParchmentLight,
            modifier = Modifier.size(28.dp)
          )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight
              )
            )
            if (!isAvailable) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                color = AntiqueBrass,
                shape = RoundedCornerShape(4.dp)
              ) {
                Text(
                  text = "PREVIEW",
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = WoodDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                  ),
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = tagline,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = ParchmentDark.copy(alpha = 0.85f),
              fontSize = 12.sp
            )
          )
        }
      }
    }
  }
}

/**
 * 2-Column Responsive Wooden Game Box Tile for the parlor games shelf grid.
 * Displays a prominent hand-carved game emblem at the top with title, genre,
 * and tagline below it, styled like a vintage wooden game box.
 */
@Composable
fun WoodenGameBoxGridTile(
  gameId: String,
  title: String,
  tagline: String,
  accentColor: Color,
  isAvailable: Boolean,
  genre: String,
  modifier: Modifier = Modifier,
  customCoverPath: String? = null,
  onClick: () -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val offsetY by animateFloatAsState(targetValue = if (isPressed) 2f else 0f, label = "boxTilePress")
  val hasCustomCover = customCoverPath != null && File(customCoverPath).exists()

  Card(
    modifier = modifier
      .offset(y = offsetY.dp)
      .fillMaxWidth()
      .shadow(
        elevation = if (isPressed) 2.dp else 6.dp,
        shape = RoundedCornerShape(14.dp),
        spotColor = Color(0x88000000)
      )
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
      ),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = WoodDark),
    border = BorderStroke(1.5.dp, if (isAvailable) WoodWarm else AntiqueBrass.copy(alpha = 0.5f))
  ) {
    Column(
      modifier = Modifier
        .background(
          brush = Brush.verticalGradient(
            colors = listOf(WoodMedium, WoodDark, WoodEspresso)
          )
        )
        .padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Top Game Box Artwork / Carved Emblem or Custom Art
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
      ) {
        if (hasCustomCover) {
          Box(
            modifier = Modifier
              .size(68.dp)
              .shadow(4.dp, RoundedCornerShape(12.dp))
              .clip(RoundedCornerShape(12.dp))
              .border(1.5.dp, GoldLeaf, RoundedCornerShape(12.dp))
          ) {
            AsyncImage(
              model = File(customCoverPath!!),
              contentDescription = "$title Cover",
              modifier = Modifier.fillMaxSize()
            )
          }
        } else {
          VintageGameEmblem(
            gameId = gameId,
            size = 68.dp
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Genre pill badge
      Surface(
        color = if (isAvailable) MaroonPrimary.copy(alpha = 0.85f) else WoodWarm,
        shape = RoundedCornerShape(4.dp)
      ) {
        Text(
          text = if (isAvailable) genre.uppercase() else "PREVIEW",
          style = MaterialTheme.typography.labelSmall.copy(
            color = ParchmentLight,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            letterSpacing = 0.5.sp
          ),
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Title
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          color = ParchmentLight,
          fontSize = 14.sp
        ),
        textAlign = TextAlign.Center,
        maxLines = 2,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Short Tagline
      Text(
        text = tagline,
        style = MaterialTheme.typography.bodySmall.copy(
          fontFamily = FontFamily.Serif,
          color = ParchmentDark.copy(alpha = 0.85f),
          fontSize = 11.sp,
          lineHeight = 14.sp
        ),
        textAlign = TextAlign.Center,
        maxLines = 2,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Action indicator
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(6.dp))
          .background(if (isAvailable) ForestGreen.copy(alpha = 0.25f) else ParchmentDark.copy(alpha = 0.15f))
          .border(
            width = 1.dp,
            color = if (isAvailable) GoldLeaf.copy(alpha = 0.6f) else AntiqueBrass.copy(alpha = 0.3f),
            shape = RoundedCornerShape(6.dp)
          )
          .padding(vertical = 4.dp)
      ) {
        Text(
          text = if (isAvailable) "OPEN BOX" else "READ RULES",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (isAvailable) GoldLeaf else ParchmentDark
          )
        )
      }
    }
  }
}

/**
 * Tactile vintage action button (polished brass, deep maroon, or forest green)
 */
@Composable
fun VintageButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  color: Color = MaroonPrimary,
  textColor: Color = ParchmentLight,
  leadingIcon: ImageVector? = null,
  enabled: Boolean = true,
  testTag: String? = null
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val shadowElevation by animateFloatAsState(
    targetValue = if (isPressed) 1f else 4f,
    label = "buttonElev"
  )

  Button(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interactionSource,
    elevation = ButtonDefaults.buttonElevation(
      defaultElevation = shadowElevation.dp,
      pressedElevation = 1.dp
    ),
    colors = ButtonDefaults.buttonColors(
      containerColor = color,
      contentColor = textColor,
      disabledContainerColor = color.copy(alpha = 0.4f),
      disabledContentColor = textColor.copy(alpha = 0.5f)
    ),
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.2.dp, GoldLeaf.copy(alpha = if (enabled) 0.8f else 0.3f)),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.5.sp
        )
      )
    }
  }
}

/**
 * Wax Seal Victory / Result Stamp
 */
@Composable
fun WaxSealResult(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  isVictory: Boolean = true,
  onPlayAgain: () -> Unit,
  onHome: () -> Unit
) {
  ParchmentCard(
    modifier = modifier
      .fillMaxWidth()
      .padding(16.dp),
    backgroundColor = ParchmentLight,
    borderColor = GoldLeaf,
    elevation = 8.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Wax seal stamp token
      Box(
        modifier = Modifier
          .size(80.dp)
          .shadow(6.dp, CircleShape, spotColor = Color(0x66000000))
          .background(
            brush = Brush.radialGradient(
              colors = listOf(
                WaxSealRed,
                Color(0xFF5E0E12)
              )
            ),
            shape = CircleShape
          )
          .border(2.dp, GoldLeaf, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = if (isVictory) "WINNER" else "DEFEAT",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = ParchmentLight,
              fontSize = 11.sp,
              letterSpacing = 1.sp
            )
          )
          Text(
            text = if (isVictory) "★" else "✦",
            style = MaterialTheme.typography.titleMedium.copy(
              color = GoldLeaf,
              fontWeight = FontWeight.Bold
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          color = InkBlack
        ),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyLarge.copy(
          color = InkMuted
        ),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(24.dp))

      Row(
        modifier = Modifier.fillMaxWidth()
      ) {
        VintageButton(
          text = "Play Again",
          onClick = onPlayAgain,
          color = MaroonPrimary,
          modifier = Modifier.weight(1f),
          testTag = "play_again_button"
        )

        Spacer(modifier = Modifier.width(12.dp))

        VintageButton(
          text = "Home",
          onClick = onHome,
          color = ForestGreen,
          modifier = Modifier.weight(1f),
          testTag = "home_button"
        )
      }
    }
  }
}
