package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.example.game.data.GameCatalog
import com.example.game.engine.GameEngine
import com.example.game.model.EnemyAiState
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemyType
import com.example.game.model.ProjectileKind
import com.example.ui.theme.PixelDisplayFont
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders the live Dead Space × Soulsborne pixel-art world onto a Compose Canvas
 * using crisp nearest-neighbor sprite scaling (FilterQuality.None), industrial
 * steel bulkhead tiles, flickering amber lights, directional RIG flashlight cone,
 * combat arcs, stasis fields, and floating pixel damage numbers.
 */
object GameRenderer {

  private const val BASE_SCALE = 2.45f

  fun DrawScope.renderWorld(
    engine: GameEngine,
    textMeasurer: TextMeasurer,
  ) {
    val w = size.width
    val h = size.height
    val ts = GameCatalog.TILE_SIZE
    val sector = engine.sector

    // Dynamic zoom so both compact phones and wide tablets frame the corridor well
    val scale = (minOf(w, h) / 310f).coerceIn(1.85f, 3.6f) * (BASE_SCALE / 2.45f)

    // Void background
    drawRect(color = Color(0xFF06080A))

    // Center camera on player with screen shake
    val camX = engine.playerX - (w / (2f * scale)) + engine.screenShakeX
    val camY = engine.playerY - (h / (2f * scale)) + engine.screenShakeY

    withTransform({
      scale(scale, scale, Offset.Zero)
      translate(-camX, -camY)
    }) {
      val minTx = ((camX - ts) / ts).toInt().coerceAtLeast(0)
      val maxTx = ((camX + w / scale + ts) / ts).toInt().coerceAtMost(sector.width - 1)
      val minTy = ((camY - ts) / ts).toInt().coerceAtLeast(0)
      val maxTy = ((camY + h / scale + ts) / ts).toInt().coerceAtMost(sector.height - 1)

      // 1. Industrial Tile Floor & Bulkhead Walls
      for (ty in minTy..maxTy) {
        val row = sector.tiles[ty]
        for (tx in minTx..maxTx) {
          val ch = row[tx]
          val x = tx * ts
          val y = ty * ts
          drawTile(ch, x, y, ts, tx, ty, engine.worldTime)
        }
      }

      // 2. Blood/Oil Decals
      for (d in engine.decals) {
        drawCircle(
          color = if (d.isOil) Color(0xCC1E1014) else Color(0xB35E1018),
          radius = d.radius,
          center = Offset(d.x, d.y),
        )
        drawCircle(
          color = Color(0x669E1A24),
          radius = d.radius * 0.55f,
          center = Offset(d.x - 1.5f, d.y + 1f),
        )
      }

      // 3. Portals glow markers
      for (p in sector.portals) {
        val px = (p.tileX + 0.5f) * ts
        val py = (p.tileY + 0.5f) * ts
        val pulse = 0.55f + 0.45f * sin(engine.worldTime * 4f)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color(0x99FF8C1A), Color.Transparent),
            center = Offset(px, py),
            radius = 28f + pulse * 6f,
          ),
          radius = 34f,
          center = Offset(px, py),
        )
      }

      // 4. Banco de Mejora (Workbench Bonfire)
      val bx = (sector.benchTile.first + 0.5f) * ts
      val by = (sector.benchTile.second + 0.5f) * ts
      val benchPulse = 0.65f + 0.35f * sin(engine.worldTime * 3.2f)
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Color(0x552EE5FF), Color.Transparent),
          center = Offset(bx, by),
          radius = 34f + benchPulse * 6f,
        ),
        radius = 40f,
        center = Offset(bx, by),
      )
      drawImage(
        image = PixelSprites.bench,
        dstOffset = IntOffset((bx - 16f).roundToInt(), (by - 18f).roundToInt()),
        dstSize = IntSize(32, 32),
        filterQuality = FilterQuality.None,
      )

      // 5. Supply Crates
      for (c in engine.crates) {
        drawImage(
          image = if (c.opened) PixelSprites.crateOpened else PixelSprites.crateClosed,
          dstOffset = IntOffset((c.x - 13f).roundToInt(), (c.y - 13f).roundToInt()),
          dstSize = IntSize(26, 26),
          filterQuality = FilterQuality.None,
        )
        if (!c.opened) {
          val glow = 0.45f + 0.4f * sin(engine.worldTime * 4.5f + c.id)
          drawCircle(
            color = Color(0xFFFFB84D).copy(alpha = glow * 0.25f),
            radius = 16f,
            center = Offset(c.x, c.y),
          )
        }
      }

      // 6. Bloodstain Marker (dropped Souls echoes!)
      engine.bloodstain?.let { b ->
        if (b.sectorIndex == engine.sectorIndex) {
          val pulse = 0.6f + 0.4f * sin(engine.worldTime * 5f)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x99FFB84D), Color(0x44FF8C1A), Color.Transparent),
              center = Offset(b.x, b.y),
              radius = 24f + pulse * 8f,
            ),
            radius = 32f,
            center = Offset(b.x, b.y),
          )
          drawImage(
            image = PixelSprites.markerBeacon,
            dstOffset = IntOffset((b.x - 12f).roundToInt(), (b.y - 20f - pulse * 3f).roundToInt()),
            dstSize = IntSize(24, 24),
            filterQuality = FilterQuality.None,
          )
        }
      }

      // 7. Entities sorted by Y for crisp top-down depth
      val livingEnemies = engine.enemies.filter { it.state != EnemyAiState.DEAD }.sortedBy { it.y }
      var playerDrawn = false
      for (e in livingEnemies) {
        if (!playerDrawn && engine.playerY < e.y) {
          drawPlayer(engine)
          playerDrawn = true
        }
        drawEnemy(e, engine.worldTime)
      }
      if (!playerDrawn) drawPlayer(engine)

      // 8. Projectiles & Plasma Beams
      for (p in engine.projectiles) {
        when (p.kind) {
          ProjectileKind.PLASMA_BOLT -> {
            val angle = atan2(p.vy, p.vx)
            rotate(degrees = (angle * 180f / PI.toFloat()), pivot = Offset(p.x, p.y)) {
              val bw = if (p.horizontalBeam) 4f else 18f
              val bh = if (p.horizontalBeam) 18f else 4f
              drawRect(
                color = Color(0x88FF8C1A),
                topLeft = Offset(p.x - bw * 0.8f, p.y - bh * 0.6f),
                size = Size(bw * 1.6f, bh * 1.2f),
              )
              drawRect(
                color = Color(0xFF2EE5FF),
                topLeft = Offset(p.x - bw / 2f, p.y - bh / 2f),
                size = Size(bw, bh),
              )
            }
          }
          ProjectileKind.STASIS_WAVE -> {
            drawCircle(
              color = Color(0x662EE5FF),
              radius = p.radius,
              center = Offset(p.x, p.y),
            )
            drawCircle(
              color = Color(0xFF2EE5FF),
              radius = p.radius * 0.85f,
              center = Offset(p.x, p.y),
              style = Stroke(width = 2.5f),
            )
          }
          ProjectileKind.RIVET_SHOT -> {
            drawCircle(color = Color(0xFFFFD066), radius = 3.2f, center = Offset(p.x, p.y))
          }
          ProjectileKind.THERMAL_BURST -> {
            drawCircle(color = Color(0x99FF5500), radius = p.radius * 1.3f, center = Offset(p.x, p.y))
            drawCircle(color = Color(0xFFFFD066), radius = p.radius * 0.7f, center = Offset(p.x, p.y))
          }
          ProjectileKind.ACID_SPIT -> {
            drawCircle(color = Color(0xFF8CFF42), radius = 4.8f, center = Offset(p.x, p.y))
          }
          ProjectileKind.MARKER_ORB -> {
            drawCircle(color = Color(0x88E0313F), radius = 10f, center = Offset(p.x, p.y))
            drawCircle(color = Color(0xFFFFB84D), radius = 4.5f, center = Offset(p.x, p.y))
          }
        }
      }

      // 9. Particles
      for (pt in engine.particles) {
        val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
        drawRect(
          color = Color(pt.colorArgb).copy(alpha = alpha),
          topLeft = Offset(pt.x - pt.size / 2f, pt.y - pt.size / 2f),
          size = Size(pt.size, pt.size),
        )
      }

      // 10. Dead Space Atmosphere & Dynamic Flashlight Cone
      drawLightingOverlay(engine, camX, camY, w / scale, h / scale)

      // 11. Floating Pixel Damage Numbers
      for (ft in engine.floatingTexts) {
        val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
        val style = TextStyle(
          fontFamily = PixelDisplayFont,
          fontWeight = FontWeight.Bold,
          fontSize = if (ft.isCritical) 10.sp else 7.5.sp,
          color = Color(ft.colorArgb).copy(alpha = alpha),
        )
        val measured = textMeasurer.measure(ft.text, style)
        drawText(
          textLayoutResult = measured,
          topLeft = Offset(ft.x - measured.size.width / 2f, ft.y),
        )
      }
    }

    // Screen-space damage/parry flash + subtle CRT scanlines vignette
    if (engine.flashAlpha > 0f) {
      drawRect(color = Color(engine.flashColorArgb).copy(alpha = engine.flashAlpha))
    }

    // Edge horror vignette
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(Color.Transparent, Color(0x88040608), Color(0xCC040608)),
        center = Offset(w / 2f, h / 2f),
        radius = maxOf(w, h) * 0.72f,
      ),
    )

    // Subtle crisp CRT scanlines every 6px
    var sy = 0f
    while (sy < h) {
      drawLine(
        color = Color(0x14000000),
        start = Offset(0f, sy),
        end = Offset(w, sy),
        strokeWidth = 1f,
      )
      sy += 6f
    }
  }

  private fun DrawScope.drawTile(
    ch: Char,
    x: Float,
    y: Float,
    ts: Float,
    tx: Int,
    ty: Int,
    time: Float,
  ) {
    when (ch) {
      '#' -> {
        // Bulkhead wall with bevel & industrial rivets
        drawRect(color = Color(0xFF0E1419), topLeft = Offset(x, y), size = Size(ts, ts))
        drawRect(color = Color(0xFF1A242C), topLeft = Offset(x + 1f, y + 1f), size = Size(ts - 2f, ts - 8f))
        drawRect(color = Color(0xFF283642), topLeft = Offset(x + 2f, y + 2f), size = Size(ts - 4f, 3f))
        drawRect(color = Color(0xFF11181E), topLeft = Offset(x, y + ts - 7f), size = Size(ts, 7f))
        // Occasional amber bulkhead strip
        if ((tx + ty * 3) % 7 == 0) {
          drawRect(color = Color(0x99FF8C1A), topLeft = Offset(x + 6f, y + 11f), size = Size(ts - 12f, 2.5f))
        }
        // Corner rivets
        drawRect(color = Color(0xFF3E505E), topLeft = Offset(x + 3f, y + 6f), size = Size(2f, 2f))
        drawRect(color = Color(0xFF3E505E), topLeft = Offset(x + ts - 5f, y + 6f), size = Size(2f, 2f))
      }
      'g' -> {
        // Metal grating floor
        drawRect(color = Color(0xFF0C1115), topLeft = Offset(x, y), size = Size(ts, ts))
        for (gy in 0..3) {
          drawRect(
            color = Color(0xFF1D2730),
            topLeft = Offset(x + 1f, y + gy * 8f + 1f),
            size = Size(ts - 2f, 4f),
          )
        }
        drawRect(
          color = Color(0xFF2A3945),
          topLeft = Offset(x, y),
          size = Size(ts, 1.5f),
        )
      }
      '=' -> {
        // Hazard chevron stripe steel
        drawRect(color = Color(0xFF161D23), topLeft = Offset(x, y), size = Size(ts, ts))
        for (k in 0..3) {
          drawRect(
            color = if ((k + tx) % 2 == 0) Color(0x66FFB84D) else Color(0xFF11161A),
            topLeft = Offset(x + k * 8f, y + 2f),
            size = Size(6f, 4f),
          )
          drawRect(
            color = if ((k + tx) % 2 == 1) Color(0x66FFB84D) else Color(0xFF11161A),
            topLeft = Offset(x + k * 8f, y + ts - 6f),
            size = Size(6f, 4f),
          )
        }
      }
      'D', 'P' -> {
        // Airlock portal floor
        val pulse = 0.6f + 0.4f * sin(time * 3.5f)
        drawRect(color = Color(0xFF1B2329), topLeft = Offset(x, y), size = Size(ts, ts))
        drawRect(
          color = (if (ch == 'D') Color(0xFFFF8C1A) else Color(0xFF2EE5FF)).copy(alpha = 0.45f * pulse),
          topLeft = Offset(x + 4f, y + 4f),
          size = Size(ts - 8f, ts - 8f),
        )
      }
      else -> {
        // Standard riveted deck plate
        val shade = if ((tx + ty) % 2 == 0) Color(0xFF151C22) else Color(0xFF131A20)
        drawRect(color = shade, topLeft = Offset(x, y), size = Size(ts, ts))
        drawRect(
          color = Color(0xFF0E1318),
          topLeft = Offset(x, y),
          size = Size(ts, ts),
          style = Stroke(width = 1f),
        )
        drawRect(color = Color(0xFF26333D), topLeft = Offset(x + 3f, y + 3f), size = Size(1.6f, 1.6f))
        drawRect(color = Color(0xFF26333D), topLeft = Offset(x + ts - 5f, y + ts - 5f), size = Size(1.6f, 1.6f))
      }
    }
  }

  private fun DrawScope.drawPlayer(engine: GameEngine) {
    val hud = engine.hudSnapshot()
    val p = hud.player
    val x = p.x
    val y = p.y

    // Ground shadow
    drawOval(
      color = Color(0x88000000),
      topLeft = Offset(x - 10f, y + 6f),
      size = Size(20f, 8f),
    )

    // Shield energy dome when blocking
    if (p.isBlocking) {
      val faceDeg = atan2(p.facingY, p.facingX) * 180f / PI.toFloat()
      drawArc(
        color = Color(0xAA2EE5FF),
        startAngle = faceDeg - 55f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(x - 17f, y - 17f),
        size = Size(34f, 34f),
        style = Stroke(width = 3.5f),
      )
    }

    // Melee slash visual arc
    if (p.isAttacking && !GameCatalog.weaponById(hud.loadout.activeRightId).isRanged) {
      val faceDeg = atan2(p.facingY, p.facingX) * 180f / PI.toFloat()
      val weapon = GameCatalog.weaponById(hud.loadout.activeRightId)
      val arcRadius = (weapon.range + if (hud.loadout.trickActive) weapon.trickRangeBonus else 0f) * 0.72f
      val arcColor = when {
        p.attackHeavy -> Color(0xDDFF8C1A)
        hud.loadout.trickActive -> Color(0xCC2EE5FF)
        else -> Color(0xCCEAF0F4)
      }
      val sweep = weapon.arcDeg * (0.4f + 0.6f * p.attackProgress)
      drawArc(
        color = arcColor.copy(alpha = (1f - p.attackProgress * 0.7f)),
        startAngle = faceDeg - sweep / 2f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(x - arcRadius, y - arcRadius),
        size = Size(arcRadius * 2f, arcRadius * 2f),
        style = Stroke(width = if (p.attackHeavy) 8f else 5f),
      )
    }

    val moving = p.animTime > 0f && (p.animTime.toInt() % 2 == 1)
    val sprite = if (moving) PixelSprites.playerWalk else PixelSprites.playerIdle
    val facingLeft = p.facingX < -0.15f
    val filter = when {
      p.hitFlash > 0f -> ColorFilter.tint(Color(0xFFE0313F), BlendMode.SrcAtop)
      p.isRolling -> ColorFilter.tint(Color(0xFF2EE5FF), BlendMode.SrcAtop)
      else -> null
    }

    withTransform({
      if (p.isRolling) {
        rotate(degrees = (engine.worldTime * 900f), pivot = Offset(x, y))
      }
      if (facingLeft) {
        scale(scaleX = -1f, scaleY = 1f, pivot = Offset(x, y))
      }
    }) {
      drawImage(
        image = sprite,
        dstOffset = IntOffset((x - 13f).roundToInt(), (y - 16f).roundToInt()),
        dstSize = IntSize(26, 26),
        colorFilter = filter,
        alpha = if (p.isRolling) 0.75f else 1f,
        filterQuality = FilterQuality.None,
      )
    }

    // Diegetic mini RIG spine glow directly on the engineer's back!
    val hpFrac = (p.hp.toFloat() / p.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val spineColor = when {
      hpFrac > 0.55f -> Color(0xFF42F584)
      hpFrac > 0.28f -> Color(0xFFFFD036)
      else -> Color(0xFFE0313F)
    }
    val spineH = 9f * hpFrac
    drawRect(color = Color(0xAA000000), topLeft = Offset(x - 1.5f, y - 7f), size = Size(3f, 9f))
    drawRect(color = spineColor, topLeft = Offset(x - 1.2f, y + 2f - spineH), size = Size(2.4f, spineH))
  }

  private fun DrawScope.drawEnemy(e: EnemyEntity, worldTime: Float) {
    val baseSize = when (e.type) {
      EnemyType.BOSS_LEVIATHAN -> 52
      EnemyType.BRUTE -> 38
      EnemyType.LURKER -> 24
      EnemyType.SLASHER -> 28
    }
    val sizePx = (baseSize * e.visualScale).roundToInt()

    // Shadow
    drawOval(
      color = Color(0x99000000),
      topLeft = Offset(e.x - e.radius, e.y + e.radius * 0.45f),
      size = Size(e.radius * 2f, e.radius * 0.7f),
    )

    // Distinct Boss / Mini-Boss aura halo
    if (e.isBoss || e.isMiniBoss) {
      val auraColor = Color(e.tintArgb ?: if (e.isBoss) 0xFFE0313FL else 0xFFFF8C1AL)
      val pulse = 0.65f + 0.35f * sin(worldTime * (if (e.isBoss) 5.5f else 4f))
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(auraColor.copy(alpha = (if (e.isBoss) 0.34f else 0.24f) * pulse), Color.Transparent),
          center = Offset(e.x, e.y),
          radius = e.radius * (if (e.isBoss) 2.2f else 1.8f),
        ),
        radius = e.radius * (if (e.isBoss) 2.2f else 1.8f),
        center = Offset(e.x, e.y),
      )
      drawCircle(
        color = auraColor.copy(alpha = 0.55f * pulse),
        radius = e.radius + (if (e.isBoss) 5f else 3f),
        center = Offset(e.x, e.y),
        style = Stroke(width = if (e.isBoss) 2f else 1.4f),
      )
    }

    // Enemy attack telegraph ring! (Crucial for Soulsborne parry timing!)
    if (e.state == EnemyAiState.WINDUP) {
      val pulse = 0.6f + 0.4f * sin(worldTime * 22f)
      drawCircle(
        color = Color(0xFFFFB84D).copy(alpha = 0.65f * pulse),
        radius = e.radius + 7f,
        center = Offset(e.x, e.y),
        style = Stroke(width = 2.5f),
      )
      drawCircle(
        color = Color(0xFFFFD036),
        radius = 3.5f,
        center = Offset(e.x, e.y - e.radius - 10f),
      )
    }

    // Bloodborne VISCERAL STAGGERED pulsing cyan/red diamond reticle!
    if (e.state == EnemyAiState.STAGGERED) {
      val p = 0.55f + 0.45f * sin(worldTime * 16f)
      drawCircle(
        color = Color(0xFFE0313F).copy(alpha = p),
        radius = e.radius + 8f,
        center = Offset(e.x, e.y),
        style = Stroke(width = 2.5f),
      )
      drawCircle(
        color = Color(0xFFFFD036),
        radius = 4f + p * 2f,
        center = Offset(e.x, e.y),
      )
    }

    val sprite = when (e.type) {
      EnemyType.SLASHER -> if (e.animTime.toInt() % 2 == 0) PixelSprites.slasher0 else PixelSprites.slasher1
      EnemyType.BRUTE -> PixelSprites.brute
      EnemyType.LURKER -> PixelSprites.lurker
      EnemyType.BOSS_LEVIATHAN -> PixelSprites.bossLeviathan
    }

    val filter = when {
      e.hitFlash > 0f -> ColorFilter.tint(Color.White, BlendMode.SrcAtop)
      e.stasisTimer > 0f -> ColorFilter.tint(Color(0xFF2EE5FF), BlendMode.SrcAtop)
      e.burnTimer > 0f && (worldTime * 8f).toInt() % 2 == 0 -> ColorFilter.tint(Color(0xFFFF8C1A), BlendMode.SrcAtop)
      e.tintArgb != null && (e.isBoss || e.isMiniBoss) -> ColorFilter.tint(Color(e.tintArgb).copy(alpha = 0.35f), BlendMode.SrcAtop)
      else -> null
    }

    withTransform({
      if (e.facingX < -0.1f) {
        scale(scaleX = -1f, scaleY = 1f, pivot = Offset(e.x, e.y))
      }
    }) {
      drawImage(
        image = sprite,
        dstOffset = IntOffset((e.x - sizePx / 2f).roundToInt(), (e.y - sizePx / 2f - 4f).roundToInt()),
        dstSize = IntSize(sizePx, sizePx),
        colorFilter = filter,
        filterQuality = FilterQuality.None,
      )
    }

    // Compact enemy HP bar (non-bosses only when damaged, staggered, or mini-boss)
    if (!e.isBoss && (e.hp < e.maxHp || e.state == EnemyAiState.STAGGERED || e.isMiniBoss)) {
      val bw = (e.radius * 2.1f).coerceAtLeast(if (e.isMiniBoss) 30f else 22f)
      val frac = (e.hp.toFloat() / e.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
      val bx = e.x - bw / 2f
      val by = e.y - e.radius - 10f
      drawRect(color = Color(0xCC080B0D), topLeft = Offset(bx - 1f, by - 1f), size = Size(bw + 2f, 4.5f))
      drawRect(color = if (e.isMiniBoss) Color(0xFFFF8C1A) else Color(0xFFE0313F), topLeft = Offset(bx, by), size = Size(bw * frac, 2.5f))
    }
  }

  private fun DrawScope.drawLightingOverlay(
    engine: GameEngine,
    camX: Float,
    camY: Float,
    viewW: Float,
    viewH: Float,
  ) {
    // Flickering Dead Space emergency light pools
    for (ls in engine.sector.lights) {
      val flicker = if (ls.flickerSpeed > 0f) {
        0.72f + 0.28f * sin(engine.worldTime * ls.flickerSpeed)
      } else 1f
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            Color(ls.colorArgb).copy(alpha = 0.20f * flicker),
            Color.Transparent,
          ),
          center = Offset(ls.x, ls.y),
          radius = ls.radius,
        ),
        radius = ls.radius,
        center = Offset(ls.x, ls.y),
        blendMode = BlendMode.Plus,
      )
    }

    // Player shoulder flashlight cone
    val px = engine.playerX
    val py = engine.playerY
    val angle = atan2(engine.facingY, engine.facingX)
    val coneLen = 175f
    val spread = 0.48f
    val path = Path().apply {
      moveTo(px, py)
      lineTo(px + cos(angle - spread) * coneLen, py + sin(angle - spread) * coneLen)
      lineTo(px + cos(angle + spread) * coneLen, py + sin(angle + spread) * coneLen)
      close()
    }
    drawPath(
      path = path,
      brush = Brush.radialGradient(
        colors = listOf(Color(0x36FFF2D6), Color(0x14FFB84D), Color.Transparent),
        center = Offset(px, py),
        radius = coneLen,
      ),
      blendMode = BlendMode.Plus,
    )

    // Subtle dark shroud tint away from player
    val safeRadius = 215f
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(Color.Transparent, Color(0x45050709), Color(0x99040608)),
        center = Offset(px, py),
        radius = safeRadius,
      ),
      topLeft = Offset(camX - 10f, camY - 10f),
      size = Size(viewW + 20f, viewH + 20f),
    )

    // Silence unused hypot warning if not needed
    if (hypot(engine.facingX, engine.facingY) < 0f) return
  }
}
