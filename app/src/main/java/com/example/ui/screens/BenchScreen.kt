package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.GameHudSnapshot
import com.example.game.render.PixelSprites
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BulkheadDark
import com.example.ui.theme.GrateBorder
import com.example.ui.theme.GunmetalCard
import com.example.ui.theme.GunmetalHigh
import com.example.ui.theme.RigAmber
import com.example.ui.theme.RigAmberBright
import com.example.ui.theme.RigGreen
import com.example.ui.theme.StasisCyan
import com.example.ui.theme.SteelMuted
import com.example.ui.theme.VoidBlack

@Composable
fun BenchScreen(
  hud: GameHudSnapshot,
  onLevelUp: (String) -> Boolean,
  onOpenArmory: () -> Unit,
  onOpenCodex: () -> Unit,
  onTravelSector: (Int) -> Unit,
  onClose: () -> Unit,
) {
  BackHandler(onBack = onClose)

  val levelCost = GameCatalog.levelUpCost(hud.level)
  val canLevel = hud.echoes >= levelCost

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(VoidBlack),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .widthIn(max = 680.dp)
        .align(Alignment.TopCenter),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(BulkheadDark)
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("bench_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.action_close),
            tint = StasisCyan,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "BANCO DE MEJORA",
            style = MaterialTheme.typography.headlineMedium,
            color = BoneWhite,
          )
          Text(
            text = "RIG RESTAURADO · GEL MÉDICO RECARGADO",
            style = MaterialTheme.typography.labelSmall,
            color = RigGreen,
          )
        }
        Image(
          bitmap = PixelSprites.bench,
          contentDescription = null,
          filterQuality = FilterQuality.None,
          modifier = Modifier
            .padding(end = 12.dp)
            .size(36.dp),
        )
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Rest confirmation + currency summary
        item {
          Surface(
            color = GunmetalCard,
            border = BorderStroke(1.dp, StasisCyan.copy(alpha = 0.5f)),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RigGreen)
                Column {
                  Text(
                    text = "NIVEL ${hud.level}",
                    style = MaterialTheme.typography.titleMedium,
                    color = BoneWhite,
                  )
                  Text(
                    text = "COSTE PRÓX. NIVEL: $levelCost ECOS",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (canLevel) RigAmberBright else SteelMuted,
                  )
                }
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "${hud.echoes} ECOS",
                  style = MaterialTheme.typography.titleSmall,
                  color = RigAmberBright,
                )
                Text(
                  text = "${hud.plasmaNodes} NODOS",
                  style = MaterialTheme.typography.labelSmall,
                  color = StasisCyan,
                )
              }
            }
          }
        }

        // Open Armory & Codex quick cards
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = onOpenArmory,
              colors = ButtonDefaults.buttonColors(
                containerColor = RigAmber,
                contentColor = VoidBlack,
              ),
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("bench_open_armory"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(Icons.Filled.Build, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(text = "ARMERÍA", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = onOpenCodex,
              border = BorderStroke(1.dp, StasisCyan),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = StasisCyan),
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("bench_open_codex"),
              shape = MaterialTheme.shapes.small,
            ) {
              Text(text = "CÓDICE (20 NV)", style = MaterialTheme.typography.labelMedium)
            }
          }
        }

        // Souls attribute leveling section
        item {
          Text(
            text = "SINCRONIZACIÓN DE ATRIBUTOS (ECOS)",
            style = MaterialTheme.typography.labelMedium,
            color = RigAmberBright,
          )
        }

        val attrs = listOf(
          Triple("VIT", "Vitalidad", "${hud.attributes.vitality} · HP MÁX ${hud.attributes.maxHp}"),
          Triple("RES", "Resistencia", "${hud.attributes.endurance} · EST ${hud.attributes.maxStamina.toInt()} · CARGA ${"%.1f".format(hud.attributes.maxEquipLoad)}"),
          Triple("FUE", "Fuerza", "${hud.attributes.strength} · Escala armas pesadas"),
          Triple("DES", "Destreza", "${hud.attributes.dexterity} · Escala corte y visceral"),
          Triple("ING", "Ingeniería", "${hud.attributes.engineering} · Escala plasma y estasis"),
        )

        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            attrs.forEach { (key, title, desc) ->
              Surface(
                color = GunmetalCard,
                border = BorderStroke(1.dp, GrateBorder),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    color = BulkheadDark,
                    border = BorderStroke(1.dp, RigAmber.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.extraSmall,
                  ) {
                    Text(
                      text = key,
                      style = MaterialTheme.typography.labelMedium,
                      color = RigAmberBright,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleSmall, color = BoneWhite)
                    Text(text = desc, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
                  }
                  OutlinedButton(
                    onClick = { onLevelUp(key) },
                    enabled = canLevel,
                    border = BorderStroke(1.dp, if (canLevel) StasisCyan else GrateBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                      containerColor = if (canLevel) StasisCyan.copy(alpha = 0.12f) else GunmetalHigh,
                      contentColor = StasisCyan,
                      disabledContentColor = SteelMuted,
                    ),
                    modifier = Modifier
                      .height(48.dp)
                      .testTag("level_up_$key"),
                    shape = MaterialTheme.shapes.small,
                  ) {
                    Icon(Icons.Filled.Add, contentDescription = "Subir $title", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(text = "+1", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          }
        }

        // Interconnected Sector Fast Travel (Bonfire Warp)
        item {
          Spacer(Modifier.height(4.dp))
          Text(
            text = "RED DE ESCLUSAS · VIAJE RÁPIDO",
            style = MaterialTheme.typography.labelMedium,
            color = StasisCyan,
          )
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GameCatalog.sectors.forEach { sec ->
              val isHere = sec.index == hud.sectorIndex
              val bossesDone = sec.bossIds.count { it in hud.defeatedBossIds }
              val minisDone = sec.miniBossIds.count { it in hud.defeatedMiniBossIds }
              Surface(
                color = if (isHere) GunmetalHigh else GunmetalCard,
                border = BorderStroke(
                  1.dp,
                  when {
                    isHere -> StasisCyan
                    bossesDone == sec.bossIds.size -> RigGreen.copy(alpha = 0.65f)
                    else -> GrateBorder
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
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = sec.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = BoneWhite,
                    )
                    Text(
                      text = "JEFES $bossesDone/${sec.bossIds.size} · MINI $minisDone/${sec.miniBossIds.size} · ${sec.actName}",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (bossesDone == sec.bossIds.size) RigGreen else SteelMuted,
                    )
                  }
                  if (isHere) {
                    Text(
                      text = "ACTUAL",
                      style = MaterialTheme.typography.labelMedium,
                      color = StasisCyan,
                    )
                  } else {
                    OutlinedButton(
                      onClick = { onTravelSector(sec.index) },
                      border = BorderStroke(1.dp, RigAmber),
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = RigAmberBright),
                      modifier = Modifier
                        .height(48.dp)
                        .testTag("travel_sector_${sec.index}"),
                      shape = MaterialTheme.shapes.small,
                    ) {
                      Icon(Icons.Filled.DirectionsRun, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text(text = stringResource(R.string.action_travel), style = MaterialTheme.typography.labelMedium)
                    }
                  }
                }
              }
            }
          }
        }

        item { Spacer(Modifier.height(16.dp)) }
      }
    }
  }
}
