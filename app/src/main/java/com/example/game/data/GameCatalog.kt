package com.example.game.data

import com.example.game.model.CrateSpawnDef
import com.example.game.model.DamageType
import com.example.game.model.EnemySpawnDef
import com.example.game.model.EnemyType
import com.example.game.model.LightSource
import com.example.game.model.PlayerAttributes
import com.example.game.model.PlayerLoadout
import com.example.game.model.PortalDef
import com.example.game.model.RollTier
import com.example.game.model.ScaleGrade
import com.example.game.model.SectorDef
import com.example.game.model.WeaponArchetype
import com.example.game.model.WeaponDef
import com.example.game.model.WeaponHand
import kotlin.math.pow
import kotlin.math.roundToInt

object GameCatalog {

  val TILE_SIZE = 32f

  val weapons: List<WeaponDef> = listOf(
    WeaponDef(
      id = "plasma_cutter",
      name = "Cortadora de Plasma",
      shortName = "CORTADORA",
      hand = WeaponHand.RIGHT,
      archetype = WeaponArchetype.PLASMA_CUTTER,
      damageType = DamageType.PLASMA,
      baseDamage = 38,
      heavyMultiplier = 1.55f,
      poiseDamage = 26,
      weight = 4.5f,
      staminaCost = 14f,
      range = 210f,
      arcDeg = 18f,
      attackCooldown = 0.38f,
      isRanged = true,
      trickName = "Giro de Haz",
      trickSummary = "Alterna corte horizontal ancho ↔ haz vertical perforante (+25% daño).",
      trickRangeBonus = 45f,
      trickDamageMul = 1.25f,
      trickCooldownMul = 1.15f,
      strScale = ScaleGrade.D,
      dexScale = ScaleGrade.B,
      engScale = ScaleGrade.A,
      reqStr = 8,
      reqDex = 9,
      reqEng = 10,
      lore = "Herramienta minera 211-V recalibrada para cercenar extremidades de biomasa.",
    ),
    WeaponDef(
      id = "saw_cleaver",
      name = "Sierra de Costillas",
      shortName = "SIERRA",
      hand = WeaponHand.RIGHT,
      archetype = WeaponArchetype.SAW_CLEAVER,
      damageType = DamageType.FISICO,
      baseDamage = 44,
      heavyMultiplier = 1.65f,
      poiseDamage = 32,
      weight = 6.5f,
      staminaCost = 18f,
      range = 56f,
      arcDeg = 115f,
      attackCooldown = 0.34f,
      isRanged = false,
      trickName = "Desplegar Cuchilla",
      trickSummary = "Plegada es rápida; desplegada alcanza mucho más y desgarra en arco amplio.",
      trickRangeBonus = 34f,
      trickDamageMul = 1.18f,
      trickCooldownMul = 1.22f,
      strScale = ScaleGrade.B,
      dexScale = ScaleGrade.B,
      engScale = ScaleGrade.NONE,
      reqStr = 10,
      reqDex = 10,
      reqEng = 0,
      lore = "Hoja dentada inspirada en los cazadores de antaño, soldada sobre un motor industrial.",
    ),
    WeaponDef(
      id = "kinetic_blade",
      name = "Mandoble Cinético",
      shortName = "MANDOBLE",
      hand = WeaponHand.RIGHT,
      archetype = WeaponArchetype.KINETIC_BLADE,
      damageType = DamageType.FISICO,
      baseDamage = 68,
      heavyMultiplier = 1.85f,
      poiseDamage = 60,
      weight = 12.5f,
      staminaCost = 29f,
      range = 76f,
      arcDeg = 135f,
      attackCooldown = 0.56f,
      isRanged = false,
      trickName = "Sobrecarga 2M",
      trickSummary = "Activa bobinas magnéticas: golpes lentos que rompen la postura al instante.",
      trickRangeBonus = 22f,
      trickDamageMul = 1.38f,
      trickCooldownMul = 1.28f,
      strScale = ScaleGrade.S,
      dexScale = ScaleGrade.D,
      engScale = ScaleGrade.C,
      reqStr = 14,
      reqDex = 8,
      reqEng = 8,
      lore = "Viga de titanio modificada con repulsor cinético. Solo un ingeniero tenaz la levanta.",
    ),
    WeaponDef(
      id = "thermal_lance",
      name = "Lanza Térmica",
      shortName = "LANZA",
      hand = WeaponHand.RIGHT,
      archetype = WeaponArchetype.THERMAL_LANCE,
      damageType = DamageType.TERMICO,
      baseDamage = 48,
      heavyMultiplier = 1.6f,
      poiseDamage = 35,
      weight = 8.0f,
      staminaCost = 21f,
      range = 88f,
      arcDeg = 48f,
      attackCooldown = 0.42f,
      isRanged = false,
      trickName = "Inyector Ígneo",
      trickSummary = "Estocada precisa ↔ Descarga térmica que quema y atraviesa armadura.",
      trickRangeBonus = 115f,
      trickDamageMul = 1.22f,
      trickCooldownMul = 1.3f,
      strScale = ScaleGrade.C,
      dexScale = ScaleGrade.A,
      engScale = ScaleGrade.A,
      reqStr = 9,
      reqDex = 12,
      reqEng = 12,
      lore = "Pica de soldadura orbital capaz de cauterizar tejido necrótico en milisegundos.",
    ),
    WeaponDef(
      id = "stasis_emitter",
      name = "Módulo de Estasis",
      shortName = "ESTASIS",
      hand = WeaponHand.LEFT,
      archetype = WeaponArchetype.STASIS_EMITTER,
      damageType = DamageType.ESTASIS,
      baseDamage = 18,
      heavyMultiplier = 1.0f,
      poiseDamage = 75,
      weight = 3.0f,
      staminaCost = 10f,
      range = 200f,
      arcDeg = 45f,
      attackCooldown = 0.45f,
      isRanged = true,
      trickName = "Parry de Pulso",
      trickSummary = "Ralentiza enemigos. Si disparas durante su ataque: PARRY y golpe VISCERAL.",
      trickRangeBonus = 0f,
      trickDamageMul = 1.0f,
      trickCooldownMul = 1.0f,
      strScale = ScaleGrade.NONE,
      dexScale = ScaleGrade.C,
      engScale = ScaleGrade.S,
      reqStr = 0,
      reqDex = 8,
      reqEng = 10,
      lore = "Emisor criogénico del traje RIG. Congela los reflejos de cualquier aberración.",
    ),
    WeaponDef(
      id = "kinesis_buckler",
      name = "Escudo Cinético",
      shortName = "ESCUDO",
      hand = WeaponHand.LEFT,
      archetype = WeaponArchetype.KINESIS_BUCKLER,
      damageType = DamageType.FISICO,
      baseDamage = 12,
      heavyMultiplier = 1.0f,
      poiseDamage = 65,
      weight = 5.5f,
      staminaCost = 12f,
      range = 44f,
      arcDeg = 120f,
      attackCooldown = 0.35f,
      isRanged = false,
      trickName = "Bloqueo / Deflectar",
      trickSummary = "Absorbe 75% del daño al mantener. Pulsar justo antes del golpe hace PARRY.",
      trickRangeBonus = 0f,
      trickDamageMul = 1.0f,
      trickCooldownMul = 1.0f,
      strScale = ScaleGrade.C,
      dexScale = ScaleGrade.NONE,
      engScale = ScaleGrade.B,
      reqStr = 9,
      reqDex = 0,
      reqEng = 8,
      lore = "Generador de campo repulsor compacto. Hereda la disciplina de los caballeros de piedra.",
    ),
    WeaponDef(
      id = "rivet_pistol",
      name = "Pistola de Clavos",
      shortName = "PISTOLA",
      hand = WeaponHand.LEFT,
      archetype = WeaponArchetype.RIVET_PISTOL,
      damageType = DamageType.FISICO,
      baseDamage = 28,
      heavyMultiplier = 1.0f,
      poiseDamage = 70,
      weight = 3.8f,
      staminaCost = 9f,
      range = 240f,
      arcDeg = 10f,
      attackCooldown = 0.36f,
      isRanged = true,
      trickName = "Interrupción Rápida",
      trickSummary = "Clavo balístico de alta velocidad ideal para parries estilo Bloodborne.",
      trickRangeBonus = 0f,
      trickDamageMul = 1.0f,
      trickCooldownMul = 1.0f,
      strScale = ScaleGrade.D,
      dexScale = ScaleGrade.A,
      engScale = ScaleGrade.D,
      reqStr = 8,
      reqDex = 11,
      reqEng = 0,
      lore = "Remachadora neumática sin limitador de presión. Interrumpe bestias en seco.",
    ),
  )

  private val weaponsById = weapons.associateBy { it.id }

  fun weaponById(id: String): WeaponDef = weaponsById[id] ?: weapons.first()

  fun computeAttackPower(
    weapon: WeaponDef,
    attrs: PlayerAttributes,
    upgradeLevel: Int,
    trickActive: Boolean = false,
  ): Int {
    val upgradeMul = 1f + upgradeLevel * 0.22f
    val upgradedBase = weapon.baseDamage * upgradeMul
    val strBonus = upgradedBase * weapon.strScale.factor * ((attrs.strength - 5).coerceAtLeast(0) / 30f)
    val dexBonus = upgradedBase * weapon.dexScale.factor * ((attrs.dexterity - 5).coerceAtLeast(0) / 30f)
    val engBonus = upgradedBase * weapon.engScale.factor * ((attrs.engineering - 5).coerceAtLeast(0) / 30f)
    val reqPenalty = if (
      attrs.strength < weapon.reqStr ||
      attrs.dexterity < weapon.reqDex ||
      attrs.engineering < weapon.reqEng
    ) 0.65f else 1f
    val trickMul = if (trickActive && weapon.hand == WeaponHand.RIGHT) weapon.trickDamageMul else 1f
    return ((upgradedBase + strBonus + dexBonus + engBonus) * reqPenalty * trickMul).roundToInt().coerceAtLeast(10)
  }

  fun computeEquipWeight(loadout: PlayerLoadout): Float {
    val ids = (loadout.rightSlots + loadout.leftSlots).distinct()
    return ids.sumOf { weaponById(it).weight.toDouble() }.toFloat()
  }

  fun computeRollTier(weight: Float, maxLoad: Float): RollTier {
    val ratio = if (maxLoad <= 0f) 1f else weight / maxLoad
    return when {
      ratio <= 0.38f -> RollTier.LIGHT
      ratio <= 0.72f -> RollTier.MEDIUM
      else -> RollTier.HEAVY
    }
  }

  fun levelUpCost(currentLevel: Int): Int {
    return (110 + (currentLevel - 1) * 55 + (currentLevel.toDouble().pow(1.45) * 18)).roundToInt()
  }

  fun upgradeNodeCost(currentUpgrade: Int): Int = when (currentUpgrade) {
    0 -> 1
    1 -> 1
    2 -> 2
    3 -> 2
    4 -> 3
    else -> 99
  }

  fun upgradeEchoCost(currentUpgrade: Int): Int = 90 + currentUpgrade * 130

  val sectors: List<SectorDef> get() = CampaignCatalog.sectors

  fun sectorByIndex(index: Int): SectorDef = sectors[index.coerceIn(0, sectors.lastIndex)]
}
