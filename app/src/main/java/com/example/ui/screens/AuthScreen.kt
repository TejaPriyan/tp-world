package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.GoldLeaf
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.ParchmentBase
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.VintageAvatarCatalog
import com.example.ui.theme.VintageAvatarView
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodMedium
import com.example.ui.theme.WoodWarm
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
  repository: TPWorldRepository,
  onLoginSuccess: () -> Unit
) {
  val coroutineScope = rememberCoroutineScope()
  var displayName by remember { mutableStateOf("Player 1") }
  var email by remember { mutableStateOf("player1@gmail.com") }
  var selectedAvatarIdx by remember { mutableIntStateOf(0) }
  var isGoogleLoginActive by remember { mutableStateOf(false) }

  VintageBackground(
    modifier = Modifier.fillMaxSize()
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
      contentAlignment = Alignment.Center
    ) {
      ParchmentCard(
        modifier = Modifier.fillMaxWidth(0.92f),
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
          // Monogram crest
          Box(
            modifier = Modifier
              .size(68.dp)
              .shadow(6.dp, CircleShape)
              .background(
                brush = Brush.radialGradient(
                  colors = listOf(MaroonPrimary, Color(0xFF4A1017))
                ),
                shape = CircleShape
              )
              .border(2.dp, GoldLeaf, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "TP",
              style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ParchmentLight,
                letterSpacing = 1.sp
              )
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "TP WORLD",
            style = MaterialTheme.typography.displayMedium.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = MaroonPrimary,
              letterSpacing = 2.sp
            )
          )

          Text(
            text = "Parlor of Invented Games",
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FontFamily.Serif,
              color = InkMuted,
              fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
          )

          Spacer(modifier = Modifier.height(18.dp))

          // Avatar picker
          Text(
            text = "Select Vintage Parlor Avatar",
            style = MaterialTheme.typography.labelSmall.copy(
              color = InkMuted,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            VintageAvatarCatalog.AVATARS.take(6).forEach { avatar ->
              VintageAvatarView(
                avatarId = avatar.id,
                size = 38.dp,
                isSelected = selectedAvatarIdx == avatar.id,
                onClick = { selectedAvatarIdx = avatar.id }
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            VintageAvatarCatalog.AVATARS.drop(6).forEach { avatar ->
              VintageAvatarView(
                avatarId = avatar.id,
                size = 38.dp,
                isSelected = selectedAvatarIdx == avatar.id,
                onClick = { selectedAvatarIdx = avatar.id }
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          val currentAvatar = VintageAvatarCatalog.getAvatar(selectedAvatarIdx)
          Text(
            text = "${currentAvatar.name}: ${currentAvatar.description}",
            style = MaterialTheme.typography.bodySmall.copy(
              color = InkMuted,
              fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
              fontSize = 11.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
          )

          Spacer(modifier = Modifier.height(18.dp))

          // Display Name field
          OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Player Name", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("auth_name_field"),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = ParchmentBase,
              unfocusedContainerColor = ParchmentBase,
              focusedTextColor = InkBlack,
              unfocusedTextColor = InkBlack,
              focusedBorderColor = MaroonPrimary,
              unfocusedBorderColor = ParchmentBorder
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Google Email field (or default)
          OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Google Account Email", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("auth_email_field"),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = ParchmentBase,
              unfocusedContainerColor = ParchmentBase,
              focusedTextColor = InkBlack,
              unfocusedTextColor = InkBlack,
              focusedBorderColor = MaroonPrimary,
              unfocusedBorderColor = ParchmentBorder
            )
          )

          Spacer(modifier = Modifier.height(20.dp))

          // Sign in with Google Button (vintage styled with Google brand emblem)
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .shadow(4.dp, RoundedCornerShape(8.dp))
              .clip(RoundedCornerShape(8.dp))
              .border(1.5.dp, GoldLeaf, RoundedCornerShape(8.dp))
              .clickable {
                coroutineScope.launch {
                  repository.saveProfile(
                    displayName = displayName.ifBlank { "Player 1" },
                    email = email.ifBlank { "google_player@tpworld.local" },
                    avatarId = selectedAvatarIdx,
                    isLoggedIn = true
                  )
                  onLoginSuccess()
                }
              }
              .testTag("google_signin_button"),
            color = WoodDark
          ) {
            Row(
              modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              // Classic G mark
              Surface(
                shape = CircleShape,
                color = ParchmentLight,
                modifier = Modifier.size(24.dp)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "G",
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = MaroonPrimary
                    )
                  )
                }
              }

              Spacer(modifier = Modifier.width(10.dp))

              Text(
                text = "Sign In with Google",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ParchmentLight
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Quick Play as Guest (Offline)
          TextButton(
            onClick = {
              coroutineScope.launch {
                repository.saveProfile(
                  displayName = displayName.ifBlank { "Parlor Guest" },
                  email = "guest@tpworld.offline",
                  avatarId = selectedAvatarIdx,
                  isLoggedIn = true
                )
                onLoginSuccess()
              }
            },
            modifier = Modifier.testTag("guest_play_button")
          ) {
            Text(
              text = "Continue as Offline Guest ➔",
              style = MaterialTheme.typography.labelMedium.copy(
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
