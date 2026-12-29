package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.engine.GameEngine
import com.example.game.model.GameBannerType
import com.example.game.model.GameHudSnapshot
import com.example.game.model.RollTier
import com.example.game.model.WeaponArchetype
import com.example.game.render.GameRenderer.renderWorld
import com.example.game.render.PixelSprites
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BulkheadDark
import com.example.ui.theme.GrateBorder
import com.example.ui.theme.NecroCrimson
import com.example.ui.theme.RigAmber
import com.example.ui.theme.RigAmberBright
import com.example.ui.theme.RigGreen
import com.example.ui.theme.RigYellow
import com.example.ui.theme.StasisCyan
import com.example.ui.theme.SteelMuted
import com.example.ui.theme.VoidBlack
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GameScreen(
  engine: GameEngine,
  hud: GameHudSnapshot,
  onTick: (Float) -> Unit,
  onMove: (Float, Float) -> Unit,
  onLightAttack: () -> Unit,
  onHeavyAttack: () -> Unit,
  onTrickTransform: () -> Unit,
  onLeftAction: () -> Unit,
  onBlockHeld: (Boolean) -> Unit,
  onRoll: () -> Unit,
  onHeal: () -> Unit,
  onCycleRight: () -> Unit,
  onCycleLeft: () -> Unit,
  onInteract: () -> Unit,
  onRespawn: () -> Unit,
  onOpenArmory: () -> Unit,
  onOpenCodex: () -> Unit,
  onToggleSound: () -> Unit,
  onReturnToTitle: () -> Unit,
) {
  BackHandler(onBack = onReturnToTitle)

  // Real-time 60fps simulation loop tied to Compose frame clock
  LaunchedEffect(Unit) {
    var lastNs = 0L
    while (true) {
      withFrameNanos { ns ->
        if (lastNs != 0L) {
          val dt = (ns - lastNs) / 1_000_000_000f
          onTick(dt)
        }
        lastNs = ns
      }
    }
  }

  val textMeasurer = rememberTextMeasurer()
  val activeRight = GameCatalog.weaponById(hud.loadout.activeRightId)
  val activeLeft = GameCatalog.weaponById(hud.loadout.activeLeftId)
  val rightUpgrade = hud.weaponUpgrades[activeRight.id] ?: 0
  val isBuckler = activeLeft.archetype == WeaponArchetype.KINESIS_BUCKLER

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(VoidBlack),
  ) {
    // 1. Live Pixel-Art Canvas Viewport
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Read frameTick so Compose redraws smoothly each simulation frame
      @Suppress("UNUSED_EXPRESSION")
      hud.frameTick
      renderWorld(engine = engine, textMeasurer = textMeasurer)
    }

    // 2. HUD & Controls within safe area insets
    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
      // --- TOP HUD: Row 1 (RIG bars + Echoes/Progress) & Row 2 (Sector + spaced utility icons) ---
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.TopCenter),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          // Left: Segmented Dead Space RIG HP, Stamina, Stasis pips
          Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val hpFrac = (hud.player.hp.toFloat() / hud.player.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val stFrac = (hud.player.stamina / hud.player.maxStamina.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val hpColor = when {
              hpFrac > 0.55f -> RigGreen
              hpFrac > 0.28f -> RigYellow
              else -> NecroCrimson
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
              Text(text = "RIG", style = MaterialTheme.typography.labelSmall, color = hpColor)
              Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                val segments = 10
                for (i in 0 until segments) {
                  val threshold = (i + 1).toFloat() / segments
                  val filled = hpFrac >= threshold - 0.04f
                  Box(
                    modifier = Modifier
                      .width(9.dp)
                      .height(9.dp)
                      .background(if (filled) hpColor else Color(0x881A242C)),
                  )
                }
              }
              Text(text = "${hud.player.hp}", style = MaterialTheme.typography.labelSmall, color = BoneWhite)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
              Text(text = "EST", style = MaterialTheme.typography.labelSmall, color = RigAmberBright)
              Box(
                modifier = Modifier
                  .width(106.dp)
                  .height(6.dp)
                  .background(Color(0x881A242C)),
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth(stFrac)
                    .height(6.dp)
                    .background(RigAmber),
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
              Text(text = "STA", style = MaterialTheme.typography.labelSmall, color = StasisCyan)
              for (i in 0 until hud.player.maxStasisCharges) {
                val full = i < hud.player.stasisCharges
                Box(
                  modifier = Modifier
                    .width(18.dp)
                    .height(6.dp)
                    .background(if (full) StasisCyan else Color(0x66115866)),
                )
              }
            }
          }

          // Right: Echoes + Nodes pill & Boss/Mini-Boss counter
          Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(
              color = VoidBlack.copy(alpha = 0.78f),
              border = BorderStroke(1.dp, RigAmber.copy(alpha = 0.6f)),
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(text = "${hud.echoes} E", style = MaterialTheme.typography.labelMedium, color = RigAmberBright)
                Text(text = "${hud.plasmaNodes} N", style = MaterialTheme.typography.labelMedium, color = StasisCyan)
              }
            }
            Text(
              text = "J ${hud.defeatedBossIds.size}/24 · MJ ${hud.defeatedMiniBossIds.size}/30",
              style = MaterialTheme.typography.labelSmall,
              color = SteelMuted,
              maxLines = 1,
            )
          }
        }

        // Row 2: Sector label (left) + Evenly spaced utility buttons (right)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = hud.sectorName,
            style = MaterialTheme.typography.labelSmall,
            color = SteelMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .weight(1f)
              .padding(end = 8.dp),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
              onClick = onOpenCodex,
              modifier = Modifier
                .background(VoidBlack.copy(alpha = 0.76f), MaterialTheme.shapes.small)
                .testTag("hud_codex_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = "Códice e Historia",
                tint = RigAmberBright,
                modifier = Modifier.size(19.dp),
              )
            }
            IconButton(
              onClick = onOpenArmory,
              modifier = Modifier
                .background(VoidBlack.copy(alpha = 0.76f), MaterialTheme.shapes.small)
                .testTag("hud_armory_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Build,
                contentDescription = stringResource(R.string.action_armory),
                tint = RigAmberBright,
                modifier = Modifier.size(19.dp),
              )
            }
            IconButton(
              onClick = onToggleSound,
              modifier = Modifier
                .background(VoidBlack.copy(alpha = 0.76f), MaterialTheme.shapes.small)
                .testTag("hud_sound_button"),
            ) {
              Icon(
                imageVector = if (hud.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = stringResource(if (hud.soundEnabled) R.string.action_mute else R.string.action_unmute),
                tint = StasisCyan,
                modifier = Modifier.size(19.dp),
              )
            }
            IconButton(
              onClick = onReturnToTitle,
              modifier = Modifier
                .background(VoidBlack.copy(alpha = 0.76f), MaterialTheme.shapes.small)
                .testTag("hud_menu_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Home,
                contentDescription = stringResource(R.string.action_menu),
                tint = SteelMuted,
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }
      }

      // --- UPPER-CENTER: Boss / Mini-Boss HP Bars & Cinematic Banners (zero control overlap) ---
      Column(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = 108.dp)
          .widthIn(max = 380.dp)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        hud.activeMiniBoss?.let { mb ->
          val frac = (mb.hp.toFloat() / mb.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(VoidBlack.copy(alpha = 0.80f), MaterialTheme.shapes.extraSmall)
              .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "MINI-JEFE · ${mb.name}",
              style = MaterialTheme.typography.labelSmall,
              color = RigAmberBright,
              maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Color(0xFF2B1A08)),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(frac)
                  .height(6.dp)
                  .background(Color(mb.tintArgb)),
              )
            }
          }
        }

        hud.activeBosses.forEach { b ->
          val frac = (b.hp.toFloat() / b.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(VoidBlack.copy(alpha = 0.84f), MaterialTheme.shapes.extraSmall)
              .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = if (b.subtitle.isNotEmpty()) "${b.name} · ${b.subtitle}" else b.name,
              style = MaterialTheme.typography.labelMedium,
              color = BoneWhite,
              maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(Color(0xFF2B0B0F)),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(frac)
                  .height(7.dp)
                  .background(Color(b.tintArgb)),
              )
            }
          }
        }

        AnimatedVisibility(
          visible = hud.banner.type != GameBannerType.NONE && hud.banner.type != GameBannerType.YOU_DIED,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          val accent = when (hud.banner.type) {
            GameBannerType.PARRY_TRIGGERED -> StasisCyan
            GameBannerType.VISCERAL_HIT -> NecroCrimson
            GameBannerType.BOSS_SLAIN, GameBannerType.ECHOES_RECOVERED -> RigAmberBright
            else -> RigAmber
          }
          Surface(
            color = VoidBlack.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, accent),
            shape = MaterialTheme.shapes.small,
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = hud.banner.title,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                textAlign = TextAlign.Center,
              )
              if (hud.banner.subtitle.isNotEmpty()) {
                Text(
                  text = hud.banner.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = BoneWhite.copy(alpha = 0.88f),
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }

      // --- BOTTOM DOCK: Clean tiered layout so NOTHING overlaps or crowds ---
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Optional contextual interact button on its own centered row
        if (hud.nearbyPrompt != null) {
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Button(
              onClick = onInteract,
              colors = ButtonDefaults.buttonColors(
                containerColor = StasisCyan,
                contentColor = VoidBlack,
              ),
              modifier = Modifier
                .height(48.dp)
                .testTag("interact_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Text(
                text = hud.nearbyPrompt.text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // Weapon Swap Pills (left & right with generous open space between them)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = VoidBlack.copy(alpha = 0.84f),
            border = BorderStroke(1.dp, if (hud.loadout.trickActive) StasisCyan else RigAmber),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
              .clickable(onClick = onCycleRight)
              .testTag("swap_right_weapon"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              PixelSprites.weaponIcons[activeRight.archetype]?.let { bmp ->
                Image(bitmap = bmp, contentDescription = activeRight.name, filterQuality = FilterQuality.None, modifier = Modifier.size(22.dp))
              }
              Column {
                Text(
                  text = if (rightUpgrade > 0) "${activeRight.shortName}+$rightUpgrade" else activeRight.shortName,
                  style = MaterialTheme.typography.labelSmall,
                  color = BoneWhite,
                  maxLines = 1,
                )
                Text(
                  text = if (hud.loadout.trickActive) "FORMA II" else "FORMA I",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (hud.loadout.trickActive) StasisCyan else RigAmberBright,
                  maxLines = 1,
                )
              }
              Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = SteelMuted, modifier = Modifier.size(14.dp))
            }
          }

          Surface(
            color = VoidBlack.copy(alpha = 0.84f),
            border = BorderStroke(1.dp, StasisCyan.copy(alpha = 0.78f)),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
              .clickable(onClick = onCycleLeft)
              .testTag("swap_left_weapon"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              PixelSprites.weaponIcons[activeLeft.archetype]?.let { bmp ->
                Image(bitmap = bmp, contentDescription = activeLeft.name, filterQuality = FilterQuality.None, modifier = Modifier.size(22.dp))
              }
              Text(
                text = activeLeft.shortName,
                style = MaterialTheme.typography.labelSmall,
                color = StasisCyan,
                maxLines = 1,
              )
            }
          }
        }

        // Tier 2: Spacious Joystick (left) ↔ Open Gap ↔ Organized 2×3 Souls Action Grid (right)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          VirtualJoystick(
            onMove = onMove,
            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
          )

          Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Top action row: GEL · L1 Trick · L2 Parry/Block
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ActionCircleButton(
                label = "GEL",
                subLabel = "${hud.player.medGels}",
                accent = RigGreen,
                sizeDp = 48,
                onClick = onHeal,
                testTag = "heal_button",
                icon = {
                  Icon(Icons.Filled.LocalHospital, contentDescription = "Curar", tint = RigGreen, modifier = Modifier.size(14.dp))
                },
              )
              ActionCircleButton(
                label = "L1",
                subLabel = if (hud.loadout.trickActive) "F-II" else "F-I",
                accent = StasisCyan,
                sizeDp = 48,
                onClick = onTrickTransform,
                testTag = "trick_button",
              )
              if (isBuckler) {
                HoldActionCircleButton(
                  label = "L2",
                  subLabel = "BLOQ",
                  accent = StasisCyan,
                  sizeDp = 50,
                  onHoldChanged = onBlockHeld,
                  testTag = "block_button",
                )
              } else {
                ActionCircleButton(
                  label = "L2",
                  subLabel = if (activeLeft.archetype == WeaponArchetype.STASIS_EMITTER) "PARRY" else "TIRO",
                  accent = StasisCyan,
                  sizeDp = 50,
                  onClick = onLeftAction,
                  testTag = "left_action_button",
                )
              }
            }

            // Bottom action row: RODAR · R2 Heavy · R1 Light / VISCERAL
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val rollAccent = when (hud.rollTier) {
                RollTier.LIGHT -> StasisCyan
                RollTier.MEDIUM -> RigAmberBright
                RollTier.HEAVY -> NecroCrimson
              }
              ActionCircleButton(
                label = "RODAR",
                subLabel = hud.rollTier.label.take(3),
                accent = rollAccent,
                sizeDp = 48,
                onClick = onRoll,
                testTag = "roll_button",
              )
              ActionCircleButton(
                label = "R2",
                subLabel = "DURO",
                accent = RigAmber,
                sizeDp = 50,
                onClick = onHeavyAttack,
                testTag = "heavy_attack_button",
              )
              ActionCircleButton(
                label = if (hud.hasStaggeredEnemyNearby) "CRÍT!" else "R1",
                subLabel = if (hud.hasStaggeredEnemyNearby) "VISC" else "ATQ",
                accent = if (hud.hasStaggeredEnemyNearby) NecroCrimson else RigAmberBright,
                sizeDp = 56,
                onClick = onLightAttack,
                testTag = "light_attack_button",
              )
            }
          }
        }
      }
    }

    // 3. Death Overlay ("CONEXIÓN PERDIDA")
    AnimatedVisibility(
      visible = hud.player.dead,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(VoidBlack.copy(alpha = 0.84f)),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.padding(24.dp),
        ) {
          Text(
            text = stringResource(R.string.banner_you_died),
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
            color = NecroCrimson,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "TUS ECOS QUEDARON EN EL MARCADOR DE SANGRE",
            style = MaterialTheme.typography.labelSmall,
            color = SteelMuted,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(6.dp))
          Button(
            onClick = onRespawn,
            colors = ButtonDefaults.buttonColors(
              containerColor = RigAmber,
              contentColor = VoidBlack,
            ),
            modifier = Modifier
              .height(52.dp)
              .widthIn(min = 210.dp)
              .testTag("respawn_button"),
            shape = MaterialTheme.shapes.small,
          ) {
            Text(text = stringResource(R.string.action_respawn), style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun ActionCircleButton(
  label: String,
  subLabel: String,
  accent: Color,
  sizeDp: Int,
  onClick: () -> Unit,
  testTag: String,
  icon: (@Composable () -> Unit)? = null,
) {
  Surface(
    color = BulkheadDark.copy(alpha = 0.84f),
    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.88f)),
    shape = CircleShape,
    modifier = Modifier
      .size(sizeDp.coerceAtLeast(48).dp)
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      if (icon != null) icon()
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = accent,
      )
      Text(
        text = subLabel,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
        color = BoneWhite.copy(alpha = 0.85f),
      )
    }
  }
}

@Composable
private fun HoldActionCircleButton(
  label: String,
  subLabel: String,
  accent: Color,
  sizeDp: Int,
  onHoldChanged: (Boolean) -> Unit,
  testTag: String,
) {
  var pressed by remember { mutableStateOf(false) }
  Surface(
    color = if (pressed) accent.copy(alpha = 0.28f) else BulkheadDark.copy(alpha = 0.84f),
    border = BorderStroke(if (pressed) 2.5.dp else 1.5.dp, accent),
    shape = CircleShape,
    modifier = Modifier
      .size(sizeDp.coerceAtLeast(48).dp)
      .pointerInput(Unit) {
        awaitEachGesture {
          awaitFirstDown(requireUnconsumed = false)
          pressed = true
          onHoldChanged(true)
          waitForUpOrCancellation()
          pressed = false
          onHoldChanged(false)
        }
      }
      .testTag(testTag),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = accent)
      Text(text = subLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = BoneWhite)
    }
  }
}

@Composable
private fun VirtualJoystick(
  onMove: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var knobOffset by remember { mutableStateOf(Offset.Zero) }
  val maxDistPx = 80f

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(104.dp)
      .background(BulkheadDark.copy(alpha = 0.56f), CircleShape)
      .pointerInput(Unit) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          val center = Offset(size.width / 2f, size.height / 2f)
          fun update(pos: Offset) {
            val delta = pos - center
            val dist = hypot(delta.x, delta.y)
            val clamped = if (dist > maxDistPx) delta * (maxDistPx / dist) else delta
            knobOffset = clamped
            onMove(clamped.x / maxDistPx, clamped.y / maxDistPx)
          }
          update(down.position)
          do {
            val event = awaitPointerEvent()
            val ptr = event.changes.firstOrNull { it.id == down.id }
            if (ptr != null && ptr.pressed) {
              update(ptr.position)
              ptr.consume()
            } else {
              break
            }
          } while (true)
          knobOffset = Offset.Zero
          onMove(0f, 0f)
        }
      }
      .testTag("virtual_joystick"),
  ) {
    Surface(
      color = Color.Transparent,
      border = BorderStroke(1.5.dp, GrateBorder),
      shape = CircleShape,
      modifier = Modifier.size(100.dp),
    ) {}
    Surface(
      color = RigAmber.copy(alpha = 0.35f),
      border = BorderStroke(1.5.dp, RigAmberBright),
      shape = CircleShape,
      modifier = Modifier
        .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
        .size(40.dp),
    ) {}
  }
}
