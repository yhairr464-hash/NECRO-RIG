package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.GameHudSnapshot
import com.example.game.model.RollTier
import com.example.game.model.ScaleGrade
import com.example.game.model.WeaponDef
import com.example.game.model.WeaponHand
import com.example.game.render.PixelSprites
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
fun ArmoryScreen(
  hud: GameHudSnapshot,
  onEquipWeapon: (String, Int) -> Unit,
  onUpgradeWeapon: (String) -> Boolean,
  onClose: () -> Unit,
) {
  BackHandler(onBack = onClose)

  var selectedHand by remember { mutableStateOf(WeaponHand.RIGHT) }
  var selectedSlotIndex by remember { mutableIntStateOf(0) }
  var previewTrick by remember { mutableStateOf(false) }

  val filteredWeapons = remember(selectedHand) {
    GameCatalog.weapons.filter { it.hand == selectedHand }
  }

  val rollColor = when (hud.rollTier) {
    RollTier.LIGHT -> StasisCyan
    RollTier.MEDIUM -> RigAmberBright
    RollTier.HEAVY -> NecroCrimson
  }
  val weightFraction = (hud.equipWeight / hud.maxEquipLoad.coerceAtLeast(1f)).coerceIn(0f, 1f)

  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_armory_banner_1798524982341)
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
        .widthIn(max = 720.dp)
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
          modifier = Modifier.testTag("armory_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.action_close),
            tint = RigAmberBright,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ARMERÍA SOULS",
            style = MaterialTheme.typography.headlineMedium,
            color = BoneWhite,
          )
          Text(
            text = "CONFIGURACIÓN DE ARMAS Y ESCALADO",
            style = MaterialTheme.typography.labelSmall,
            color = SteelMuted,
          )
        }
        Column(
          horizontalAlignment = Alignment.End,
          modifier = Modifier.padding(end = 12.dp),
        ) {
          Text(
            text = "${hud.echoes} ECOS",
            style = MaterialTheme.typography.labelMedium,
            color = RigAmberBright,
          )
          Text(
            text = "${hud.plasmaNodes} NODOS",
            style = MaterialTheme.typography.labelMedium,
            color = StasisCyan,
          )
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Generated pixel-art workbench banner
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 7.2f),
          ) {
            AsyncImage(
              model = R.drawable.img_armory_banner_1798524982341,
              contentDescription = stringResource(R.string.cd_armory_banner),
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
                    1f to VoidBlack.copy(alpha = 0.88f),
                  ),
                ),
            )
            // Equip load bar inside banner bottom
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${stringResource(R.string.label_equip_load)}: ${"%.1f".format(hud.equipWeight)} / ${"%.1f".format(hud.maxEquipLoad)} KG",
                  style = MaterialTheme.typography.labelSmall,
                  color = BoneWhite,
                )
                Surface(
                  color = VoidBlack.copy(alpha = 0.85f),
                  border = BorderStroke(1.dp, rollColor),
                  shape = MaterialTheme.shapes.extraSmall,
                ) {
                  Text(
                    text = "RUEDA ${hud.rollTier.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = rollColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }
              Spacer(Modifier.height(6.dp))
              LinearProgressIndicator(
                progress = { weightFraction },
                color = rollColor,
                trackColor = GunmetalHigh,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp),
              )
            }
          }
        }

        // Dual-hand loadout slots (Souls R1/R2 + L1/L2)
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SlotGroup(
              title = stringResource(R.string.label_right_hand),
              slotIds = hud.loadout.rightSlots,
              selected = selectedHand == WeaponHand.RIGHT,
              selectedIndex = selectedSlotIndex,
              upgrades = hud.weaponUpgrades,
              modifier = Modifier.weight(1f),
              onPickSlot = { idx ->
                selectedHand = WeaponHand.RIGHT
                selectedSlotIndex = idx
              },
            )
            SlotGroup(
              title = stringResource(R.string.label_left_hand),
              slotIds = hud.loadout.leftSlots,
              selected = selectedHand == WeaponHand.LEFT,
              selectedIndex = selectedSlotIndex,
              upgrades = hud.weaponUpgrades,
              modifier = Modifier.weight(1f),
              onPickSlot = { idx ->
                selectedHand = WeaponHand.LEFT
                selectedSlotIndex = idx
              },
            )
          }
        }

        // Trick-form toggle for right-hand weapons
        if (selectedHand == WeaponHand.RIGHT) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "RANURA ${selectedSlotIndex + 1} · MANO DERECHA",
                style = MaterialTheme.typography.labelMedium,
                color = RigAmberBright,
              )
              OutlinedButton(
                onClick = { previewTrick = !previewTrick },
                border = BorderStroke(1.dp, if (previewTrick) StasisCyan else GrateBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = if (previewTrick) StasisCyan.copy(alpha = 0.14f) else GunmetalCard,
                  contentColor = if (previewTrick) StasisCyan else SteelMuted,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("toggle_trick_preview"),
              ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                  text = if (previewTrick) "FORMA II ACTIVA" else "VER FORMA II",
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
          }
        } else {
          item {
            Text(
              text = "RANURA ${selectedSlotIndex + 1} · MANO IZQUIERDA (PARRY / ESTASIS)",
              style = MaterialTheme.typography.labelMedium,
              color = StasisCyan,
            )
          }
        }

        // Weapon cards list
        items(filteredWeapons, key = { it.id }) { weapon ->
          val unlocked = weapon.id in hud.unlockedWeapons
          val upgrade = hud.weaponUpgrades[weapon.id] ?: 0
          val currentSlots = if (selectedHand == WeaponHand.RIGHT) hud.loadout.rightSlots else hud.loadout.leftSlots
          val equippedInThisSlot = currentSlots.getOrNull(selectedSlotIndex) == weapon.id
          val equippedAnywhere = weapon.id in currentSlots

          WeaponConfigCard(
            weapon = weapon,
            upgrade = upgrade,
            unlocked = unlocked,
            equippedInThisSlot = equippedInThisSlot,
            equippedAnywhere = equippedAnywhere,
            previewTrick = previewTrick && weapon.hand == WeaponHand.RIGHT,
            hud = hud,
            onEquip = { onEquipWeapon(weapon.id, selectedSlotIndex) },
            onUpgrade = { onUpgradeWeapon(weapon.id) },
          )
        }

        item { Spacer(Modifier.height(16.dp)) }
      }
    }
  }
}

@Composable
private fun SlotGroup(
  title: String,
  slotIds: List<String>,
  selected: Boolean,
  selectedIndex: Int,
  upgrades: Map<String, Int>,
  modifier: Modifier = Modifier,
  onPickSlot: (Int) -> Unit,
) {
  Surface(
    color = BulkheadDark,
    border = BorderStroke(1.dp, if (selected) RigAmber else GrateBorder),
    shape = MaterialTheme.shapes.small,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = if (selected) RigAmberBright else SteelMuted,
      )
      slotIds.forEachIndexed { idx, wId ->
        val w = GameCatalog.weaponById(wId)
        val isActive = selected && selectedIndex == idx
        val upg = upgrades[wId] ?: 0
        Surface(
          color = if (isActive) GunmetalHigh else GunmetalCard,
          border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) StasisCyan else GrateBorder,
          ),
          shape = MaterialTheme.shapes.extraSmall,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onPickSlot(idx) }
            .testTag("slot_${if (w.hand == WeaponHand.RIGHT) "right" else "left"}_$idx"),
        ) {
          Row(
            modifier = Modifier
              .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            PixelSprites.weaponIcons[w.archetype]?.let { bmp ->
              Image(
                bitmap = bmp,
                contentDescription = w.name,
                filterQuality = FilterQuality.None,
                modifier = Modifier.size(28.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (upg > 0) "${w.shortName} +$upg" else w.shortName,
                style = MaterialTheme.typography.labelMedium,
                color = BoneWhite,
                maxLines = 1,
              )
              Text(
                text = "${"%.1f".format(w.weight)} KG",
                style = MaterialTheme.typography.labelSmall,
                color = SteelMuted,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WeaponConfigCard(
  weapon: WeaponDef,
  upgrade: Int,
  unlocked: Boolean,
  equippedInThisSlot: Boolean,
  equippedAnywhere: Boolean,
  previewTrick: Boolean,
  hud: GameHudSnapshot,
  onEquip: () -> Unit,
  onUpgrade: () -> Unit,
) {
  val attackPower = GameCatalog.computeAttackPower(weapon, hud.attributes, upgrade, previewTrick)
  val nodeCost = GameCatalog.upgradeNodeCost(upgrade)
  val echoCost = GameCatalog.upgradeEchoCost(upgrade)
  val canUpgrade = unlocked && upgrade < 5 && hud.plasmaNodes >= nodeCost && hud.echoes >= echoCost
  val meetsReqs = hud.attributes.strength >= weapon.reqStr &&
    hud.attributes.dexterity >= weapon.reqDex &&
    hud.attributes.engineering >= weapon.reqEng

  Surface(
    color = if (equippedInThisSlot) GunmetalHigh else GunmetalCard,
    border = BorderStroke(
      width = if (equippedInThisSlot) 1.5.dp else 1.dp,
      color = when {
        equippedInThisSlot -> RigAmber
        !unlocked -> GrateBorder.copy(alpha = 0.55f)
        else -> GrateBorder
      },
    ),
    shape = MaterialTheme.shapes.small,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          color = VoidBlack,
          border = BorderStroke(1.dp, GrateBorder),
          shape = MaterialTheme.shapes.extraSmall,
          modifier = Modifier.size(54.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            PixelSprites.weaponIcons[weapon.archetype]?.let { bmp ->
              Image(
                bitmap = bmp,
                contentDescription = weapon.name,
                filterQuality = FilterQuality.None,
                alpha = if (unlocked) 1f else 0.35f,
                modifier = Modifier.size(44.dp),
              )
            }
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = if (upgrade > 0) "${weapon.name} +$upgrade" else weapon.name,
              style = MaterialTheme.typography.titleSmall,
              color = if (unlocked) BoneWhite else SteelMuted,
            )
            if (!unlocked) {
              Icon(Icons.Filled.Lock, contentDescription = null, tint = SteelMuted, modifier = Modifier.size(14.dp))
            }
          }
          Text(
            text = "${weapon.damageType.name} · PESO ${"%.1f".format(weapon.weight)} KG · POSTURA ${weapon.poiseDamage}",
            style = MaterialTheme.typography.labelSmall,
            color = SteelMuted,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "$attackPower",
            style = MaterialTheme.typography.headlineMedium,
            color = if (previewTrick) StasisCyan else RigAmberBright,
          )
          Text(
            text = if (previewTrick) "DAÑO II" else "DAÑO",
            style = MaterialTheme.typography.labelSmall,
            color = SteelMuted,
          )
        }
      }

      // Souls Scaling Grades Row (FUE / DES / ING)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ScaleChip("FUE", weapon.strScale, hud.attributes.strength >= weapon.reqStr, weapon.reqStr)
        ScaleChip("DES", weapon.dexScale, hud.attributes.dexterity >= weapon.reqDex, weapon.reqDex)
        ScaleChip("ING", weapon.engScale, hud.attributes.engineering >= weapon.reqEng, weapon.reqEng)
      }

      if (!meetsReqs && unlocked) {
        Text(
          text = "⚠ Faltan atributos: daño reducido al 65%",
          style = MaterialTheme.typography.labelSmall,
          color = NecroCrimson,
        )
      }

      // Trick Mode description
      Surface(
        color = BulkheadDark,
        border = BorderStroke(1.dp, StasisCyan.copy(alpha = 0.28f)),
        shape = MaterialTheme.shapes.extraSmall,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(8.dp)) {
          Text(
            text = "FORMA II · ${weapon.trickName.uppercase()}",
            style = MaterialTheme.typography.labelMedium,
            color = StasisCyan,
          )
          Text(
            text = weapon.trickSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = BoneWhite.copy(alpha = 0.85f),
          )
        }
      }

      HorizontalDivider(color = GrateBorder)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (!unlocked) {
          Text(
            text = "Bloqueada · Encuéntrala en cajas de suministros de la nave.",
            style = MaterialTheme.typography.bodyMedium,
            color = SteelMuted,
            modifier = Modifier.weight(1f),
          )
        } else {
          Button(
            onClick = onEquip,
            enabled = !equippedInThisSlot,
            colors = ButtonDefaults.buttonColors(
              containerColor = RigAmber,
              contentColor = VoidBlack,
              disabledContainerColor = GunmetalHigh,
              disabledContentColor = RigGreen,
            ),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("equip_${weapon.id}"),
            shape = MaterialTheme.shapes.small,
          ) {
            if (equippedInThisSlot) {
              Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
            }
            Text(
              text = when {
                equippedInThisSlot -> stringResource(R.string.action_equipped)
                equippedAnywhere -> "MOVER AQUÍ"
                else -> stringResource(R.string.action_equip)
              },
              style = MaterialTheme.typography.labelMedium,
            )
          }

          OutlinedButton(
            onClick = onUpgrade,
            enabled = canUpgrade,
            border = BorderStroke(1.dp, if (canUpgrade) StasisCyan else GrateBorder),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = StasisCyan,
              disabledContentColor = SteelMuted,
            ),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("upgrade_${weapon.id}"),
            shape = MaterialTheme.shapes.small,
          ) {
            Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = if (upgrade >= 5) "MÁX +5" else "+${upgrade + 1} (${nodeCost}N/${echoCost}E)",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ScaleChip(
  label: String,
  grade: ScaleGrade,
  meetsReq: Boolean,
  reqVal: Int,
) {
  val gradeColor = when (grade) {
    ScaleGrade.S -> RigAmberBright
    ScaleGrade.A -> StasisCyan
    ScaleGrade.B -> RigGreen
    ScaleGrade.C -> BoneWhite
    ScaleGrade.D -> SteelMuted
    ScaleGrade.NONE -> SteelMuted.copy(alpha = 0.45f)
  }
  Surface(
    color = BulkheadDark,
    border = BorderStroke(1.dp, if (!meetsReq && reqVal > 0) NecroCrimson else GrateBorder),
    shape = MaterialTheme.shapes.extraSmall,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = SteelMuted)
      Text(text = grade.label, style = MaterialTheme.typography.labelMedium, color = gradeColor)
      if (reqVal > 0) {
        Text(
          text = "($reqVal)",
          style = MaterialTheme.typography.labelSmall,
          color = if (meetsReq) SteelMuted else NecroCrimson,
        )
      }
    }
  }
}
