package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.CampaignCatalog
import com.example.game.data.LoreCatalog
import com.example.game.model.BossPattern
import com.example.game.model.GameHudSnapshot
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BulkheadDark
import com.example.ui.theme.GrateBorder
import com.example.ui.theme.GunmetalCard
import com.example.ui.theme.GunmetalHigh
import com.example.ui.theme.NecroCrimson
import com.example.ui.theme.RigAmber
import com.example.ui.theme.RigAmberBright
import com.example.ui.theme.RigGreen
import com.example.ui.theme.StasisCyan
import com.example.ui.theme.SteelMuted
import com.example.ui.theme.VoidBlack

@Composable
fun CodexScreen(
  hud: GameHudSnapshot,
  initialTab: Int = 0,
  onTravelSector: (Int) -> Unit,
  onClose: () -> Unit,
) {
  BackHandler(onBack = onClose)

  var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
  val tabs = listOf("HISTORIA", "20 NIVELES", "24 JEFES", "30 MINI")

  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_lore_banner_1798562794804)
  } else null

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(VoidBlack),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .widthIn(max = 760.dp)
        .align(Alignment.TopCenter),
    ) {
      // Top industrial header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(BulkheadDark)
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("codex_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Cerrar códice",
            tint = RigAmberBright,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "CÓDICE HELIOS-9",
            style = MaterialTheme.typography.headlineMedium,
            color = BoneWhite,
          )
          Text(
            text = "20 NIVELES · ${hud.defeatedBossIds.size}/24 JEFES · ${hud.defeatedMiniBossIds.size}/30 MINI-JEFES",
            style = MaterialTheme.typography.labelSmall,
            color = StasisCyan,
          )
        }
      }

      // Tabs row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(BulkheadDark)
          .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        tabs.forEachIndexed { idx, label ->
          val active = selectedTab == idx
          Surface(
            color = if (active) RigAmber else GunmetalCard,
            border = BorderStroke(1.dp, if (active) RigAmberBright else GrateBorder),
            shape = MaterialTheme.shapes.extraSmall,
            modifier = Modifier
              .weight(1f)
              .clickable { selectedTab = idx }
              .testTag("codex_tab_$idx"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .height(48.dp)
                .padding(horizontal = 4.dp),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) VoidBlack else BoneWhite,
                textAlign = TextAlign.Center,
                maxLines = 1,
              )
            }
          }
        }
      }

      when (selectedTab) {
        0 -> LoreTabContent(previewPainter = previewPainter)
        1 -> LevelsTabContent(hud = hud, onTravelSector = onTravelSector)
        2 -> BossesTabContent(hud = hud)
        else -> MiniBossesTabContent(hud = hud)
      }
    }
  }
}

@Composable
private fun LoreTabContent(
  previewPainter: androidx.compose.ui.graphics.painter.Painter?,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Generated Marker Lore Banner
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 8.5f),
      ) {
        AsyncImage(
          model = R.drawable.img_lore_banner_1798562794804,
          contentDescription = "USG Helios-9 y el Marcador Carmesí Ω-07",
          placeholder = previewPainter,
          error = previewPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0f to Color.Transparent,
                1f to VoidBlack.copy(alpha = 0.90f),
              ),
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(12.dp),
        ) {
          Text(
            text = "ARCHIVO CLASIFICADO · AÑO 2541",
            style = MaterialTheme.typography.labelSmall,
            color = RigAmberBright,
          )
          Text(
            text = LoreCatalog.PROLOGUE_TITLE,
            style = MaterialTheme.typography.headlineMedium,
            color = BoneWhite,
          )
        }
      }
    }

    // Campaign count summary card
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatPill("NIVELES", "20", StasisCyan, Modifier.weight(1f))
        StatPill("JEFES", "24", NecroCrimson, Modifier.weight(1f))
        StatPill("MINI-JEFES", "30", RigAmberBright, Modifier.weight(1f))
      }
    }

    // Main backstory prologue
    item {
      Surface(
        color = GunmetalCard,
        border = BorderStroke(1.dp, GrateBorder),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "HISTORIA DE FONDO",
            style = MaterialTheme.typography.labelMedium,
            color = RigAmberBright,
          )
          Text(
            text = LoreCatalog.PROLOGUE_BODY,
            style = MaterialTheme.typography.bodyMedium,
            color = BoneWhite.copy(alpha = 0.9f),
          )
        }
      }
    }

    // 5 Act Chapters
    item {
      Text(
        text = "CRÓNICA POR ACTOS (NIVELES 1–20)",
        style = MaterialTheme.typography.labelMedium,
        color = StasisCyan,
      )
    }

    items(LoreCatalog.chapters, key = { it.actIndex }) { ch ->
      val theme = CampaignCatalog.actThemes[ch.actIndex]
      Surface(
        color = GunmetalCard,
        border = BorderStroke(1.dp, Color(theme.primaryLight).copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(text = ch.title, style = MaterialTheme.typography.titleSmall, color = Color(theme.primaryLight))
            Text(text = ch.levelsRange, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
          }
          Text(text = ch.summary, style = MaterialTheme.typography.bodyMedium, color = BoneWhite.copy(alpha = 0.86f))
        }
      }
    }

    // 6 Ship Audio Logs
    item {
      Text(
        text = "BITÁCORAS RECUPERADAS DEL NAVÍO",
        style = MaterialTheme.typography.labelMedium,
        color = RigAmberBright,
      )
    }

    items(LoreCatalog.logs, key = { it.id }) { log ->
      Surface(
        color = BulkheadDark,
        border = BorderStroke(1.dp, StasisCyan.copy(alpha = 0.3f)),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(text = "${log.code} · ${log.title}", style = MaterialTheme.typography.titleSmall, color = StasisCyan)
          }
          Text(text = log.author, style = MaterialTheme.typography.labelSmall, color = RigAmberBright)
          HorizontalDivider(color = GrateBorder)
          Text(text = "\"${log.body}\"", style = MaterialTheme.typography.bodyMedium, color = BoneWhite.copy(alpha = 0.88f))
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}

@Composable
private fun LevelsTabContent(
  hud: GameHudSnapshot,
  onTravelSector: (Int) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item {
      Surface(
        color = BulkheadDark,
        border = BorderStroke(1.dp, GrateBorder),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "CAMPAÑA COMPLETA: 20 NIVELES INTERCONECTADOS EN 5 ACTOS. PULSA DESPLEGAR PARA SALTAR AL BANCO DE CUALQUIER NIVEL.",
          style = MaterialTheme.typography.labelSmall,
          color = SteelMuted,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    items(CampaignCatalog.sectors, key = { it.index }) { sec ->
      val theme = CampaignCatalog.actThemes[sec.actIndex]
      val bossesDone = sec.bossIds.count { it in hud.defeatedBossIds }
      val minisDone = sec.miniBossIds.count { it in hud.defeatedMiniBossIds }
      val isHere = sec.index == hud.sectorIndex
      val allDone = bossesDone == sec.bossIds.size && minisDone == sec.miniBossIds.size

      Surface(
        color = if (isHere) GunmetalHigh else GunmetalCard,
        border = BorderStroke(
          width = if (isHere) 1.5.dp else 1.dp,
          color = when {
            isHere -> StasisCyan
            allDone -> RigGreen.copy(alpha = 0.7f)
            else -> Color(theme.primaryLight).copy(alpha = 0.45f)
          },
        ),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = sec.name,
              style = MaterialTheme.typography.titleSmall,
              color = if (allDone) RigGreen else BoneWhite,
            )
            Text(
              text = sec.subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = Color(theme.primaryLight),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "JEFES: $bossesDone/${sec.bossIds.size}",
                style = MaterialTheme.typography.labelSmall,
                color = if (bossesDone == sec.bossIds.size) RigGreen else NecroCrimson,
              )
              Text(
                text = "MINI: $minisDone/${sec.miniBossIds.size}",
                style = MaterialTheme.typography.labelSmall,
                color = if (minisDone == sec.miniBossIds.size) RigGreen else RigAmberBright,
              )
            }
          }
          OutlinedButton(
            onClick = { onTravelSector(sec.index) },
            border = BorderStroke(1.dp, if (isHere) StasisCyan else RigAmber),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = if (isHere) StasisCyan else RigAmberBright,
            ),
            modifier = Modifier
              .height(48.dp)
              .testTag("codex_travel_${sec.index}"),
            shape = MaterialTheme.shapes.small,
          ) {
            Icon(Icons.Filled.DirectionsRun, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(text = if (isHere) "ACTUAL" else "IR", style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}

@Composable
private fun BossesTabContent(hud: GameHudSnapshot) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item {
      Surface(
        color = BulkheadDark,
        border = BorderStroke(1.dp, NecroCrimson.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "24 JEFES DEL MARCADOR · ABATIDOS: ${hud.defeatedBossIds.size}/24 (NIVELES 17–20 TIENEN JEFES GEMELOS)",
          style = MaterialTheme.typography.labelSmall,
          color = NecroCrimson,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    items(CampaignCatalog.bosses, key = { it.id }) { b ->
      val defeated = b.id in hud.defeatedBossIds
      val accent = Color(b.tintArgb)
      Surface(
        color = if (defeated) BulkheadDark else GunmetalCard,
        border = BorderStroke(1.dp, if (defeated) RigGreen.copy(alpha = 0.6f) else accent.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = if (defeated) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
              contentDescription = null,
              tint = if (defeated) RigGreen else accent,
              modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "NV.${b.level} · ${b.name}",
                style = MaterialTheme.typography.titleSmall,
                color = if (defeated) RigGreen else BoneWhite,
              )
              Text(
                text = b.title,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
              )
            }
            Text(
              text = patternLabel(b.pattern),
              style = MaterialTheme.typography.labelSmall,
              color = StasisCyan,
            )
          }
          Text(text = b.lore, style = MaterialTheme.typography.bodyMedium, color = BoneWhite.copy(alpha = 0.82f))
          Text(
            text = "HP ${b.maxHp} · DAÑO ${b.damage} · +${b.echoReward} ECOS · +${b.nodeDrop} NODOS",
            style = MaterialTheme.typography.labelSmall,
            color = SteelMuted,
          )
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}

@Composable
private fun MiniBossesTabContent(hud: GameHudSnapshot) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item {
      Surface(
        color = BulkheadDark,
        border = BorderStroke(1.dp, RigAmber.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "30 MINI-JEFES GUARDIANES · ABATIDOS: ${hud.defeatedMiniBossIds.size}/30 (OTORGAN +1 NODO DE PLASMA)",
          style = MaterialTheme.typography.labelSmall,
          color = RigAmberBright,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    items(CampaignCatalog.miniBosses, key = { it.id }) { m ->
      val defeated = m.id in hud.defeatedMiniBossIds
      val accent = Color(m.tintArgb)
      Surface(
        color = if (defeated) BulkheadDark else GunmetalCard,
        border = BorderStroke(1.dp, if (defeated) RigGreen.copy(alpha = 0.55f) else accent.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = if (defeated) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (defeated) RigGreen else accent,
            modifier = Modifier.size(18.dp),
          )
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "NV.${m.level} · ${m.name}",
              style = MaterialTheme.typography.titleSmall,
              color = if (defeated) RigGreen else BoneWhite,
            )
            Text(text = m.lore, style = MaterialTheme.typography.bodyMedium, color = BoneWhite.copy(alpha = 0.8f))
            Text(
              text = "HP ${m.maxHp} · DAÑO ${m.damage} · +${m.echoReward} ECOS",
              style = MaterialTheme.typography.labelSmall,
              color = SteelMuted,
            )
          }
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}

@Composable
private fun StatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
  Surface(
    color = BulkheadDark,
    border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
    shape = MaterialTheme.shapes.small,
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 8.dp),
    ) {
      Text(text = value, style = MaterialTheme.typography.headlineMedium, color = color)
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
    }
  }
}

private fun patternLabel(pattern: BossPattern): String = when (pattern) {
  BossPattern.VOLLEY -> "RÁFAGA"
  BossPattern.CHARGE -> "EMBESTIDA"
  BossPattern.NOVA -> "NOVA"
  BossPattern.ACID_STORM -> "TORMENTA"
  BossPattern.DUAL_SWEEP -> "DOBLE ARCO"
}
