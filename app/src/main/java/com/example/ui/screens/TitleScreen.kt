package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.GrateBorder
import com.example.ui.theme.RigAmber
import com.example.ui.theme.RigAmberBright
import com.example.ui.theme.StasisCyan
import com.example.ui.theme.SteelMuted
import com.example.ui.theme.VoidBlack
import kotlin.math.sin

@Composable
fun TitleScreen(
  hasSave: Boolean,
  savedLevel: Int,
  savedSectorName: String,
  bossesDefeated: Int,
  miniBossesDefeated: Int,
  onNewGame: () -> Unit,
  onContinue: () -> Unit,
  onOpenCodex: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "title_fx")
  val flicker by infinite.animateFloat(
    initialValue = 0.72f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
    label = "flicker",
  )
  val drift by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
    label = "drift",
  )

  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_title_backdrop_1798524981928)
  } else null

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(VoidBlack),
  ) {
    // Generated pixel-art Dead Space corridor backdrop
    AsyncImage(
      model = R.drawable.img_title_backdrop_1798524981928,
      contentDescription = stringResource(R.string.cd_title_backdrop),
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Drifting ambient dust spores & subtle flicker vignette
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      for (i in 0..18) {
        val px = ((i * 197 + drift * 90f * (if (i % 2 == 0) 1f else -0.6f)) % w + w) % w
        val py = ((i * 131 + drift * (110f + i * 8f)) % h + h) % h
        val alpha = 0.15f + 0.25f * sin(drift * 6.28f + i).toFloat().coerceAtLeast(0f)
        drawRect(
          color = if (i % 3 == 0) StasisCyan.copy(alpha = alpha) else RigAmberBright.copy(alpha = alpha),
          topLeft = Offset(px, py),
          size = Size(4f, 4f),
        )
      }
    }

    // Dark readability scrim
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            0f to VoidBlack.copy(alpha = 0.90f),
            0.35f to VoidBlack.copy(alpha = 0.42f),
            0.70f to VoidBlack.copy(alpha = 0.35f),
            1f to VoidBlack.copy(alpha = 0.92f),
          ),
        ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 28.dp, vertical = 28.dp)
        .widthIn(max = 460.dp)
        .align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(Modifier.height(56.dp))

      // Main Pixel Display Title ONLY
      Text(
        text = "NECRORIG",
        style = MaterialTheme.typography.displayLarge.copy(
          fontSize = 46.sp,
          letterSpacing = 3.5.sp,
          shadow = Shadow(
            color = RigAmber.copy(alpha = 0.85f * flicker),
            offset = Offset(0f, 4f),
            blurRadius = 24f,
          ),
        ),
        color = Color(0xFFFFF4E6),
        textAlign = TextAlign.Center,
      )

      Spacer(Modifier.weight(1f))

      // Single primary button: CONTINUAR (with save) or INICIAR (new game)
      Button(
        onClick = if (hasSave) onContinue else onNewGame,
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag(if (hasSave) "continue_button" else "new_game_button"),
        colors = ButtonDefaults.buttonColors(
          containerColor = RigAmber,
          contentColor = VoidBlack,
        ),
        shape = MaterialTheme.shapes.small,
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (hasSave) stringResource(R.string.action_continue) else "INICIAR",
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(Modifier.height(12.dp))

      // Story & Bestiary button
      OutlinedButton(
        onClick = onOpenCodex,
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("title_codex_button"),
        border = BorderStroke(1.5.dp, StasisCyan),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = VoidBlack.copy(alpha = 0.78f),
          contentColor = StasisCyan,
        ),
        shape = MaterialTheme.shapes.small,
      ) {
        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.height(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          text = "HISTORIA Y BESTIARIO",
          style = MaterialTheme.typography.labelMedium,
        )
      }

      Spacer(Modifier.height(28.dp))
    }
  }
}
