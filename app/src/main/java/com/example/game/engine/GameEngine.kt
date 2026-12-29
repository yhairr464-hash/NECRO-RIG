package com.example.game.engine

import com.example.game.audio.RetroSfx
import com.example.game.data.GameCatalog
import com.example.game.model.BannerState
import com.example.game.model.Bloodstain
import com.example.game.model.BossBarInfo
import com.example.game.model.BossPattern
import com.example.game.model.Decal
import com.example.game.model.EnemyAiState
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemySpawnDef
import com.example.game.model.EnemyType
import com.example.game.model.FloatingText
import com.example.game.model.GameBannerType
import com.example.game.model.GameHudSnapshot
import com.example.game.model.InteractionKind
import com.example.game.model.InteractionPrompt
import com.example.game.model.Particle
import com.example.game.model.PlayerAttributes
import com.example.game.model.PlayerLoadout
import com.example.game.model.PlayerSnapshot
import com.example.game.model.Projectile
import com.example.game.model.ProjectileKind
import com.example.game.model.SaveData
import com.example.game.model.SectorDef
import com.example.game.model.SupplyCrate
import com.example.game.model.WeaponArchetype
import com.example.game.model.WeaponHand
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time top-down Soulsborne × Dead Space action RPG engine.
 * Manages simulation state, combat hitboxes, Bloodborne trick-weapon transforms,
 * firearm/stasis parries, visceral criticals, dodge roll i-frames, bloodstain recovery,
 * and interconnected sector transitions.
 */
class GameEngine(
  private val sfx: RetroSfx,
  private val onSaveRequested: (SaveData) -> Unit,
) {

  private val ts = GameCatalog.TILE_SIZE

  var attributes = PlayerAttributes()
    private set
  var loadout = PlayerLoadout()
    private set
  var weaponUpgrades = mutableMapOf<String, Int>()
    private set
  var unlockedWeapons = mutableSetOf("plasma_cutter", "saw_cleaver", "stasis_emitter", "kinesis_buckler")
    private set
  var echoes = 180
    private set
  var plasmaNodes = 2
    private set
  var sectorIndex = 0
    private set
  var unlockedSectors = mutableSetOf(0)
    private set
  var openedCrateKeys = mutableSetOf<String>()
    private set
  var bossDefeated = false
    private set
  var defeatedBossIds = mutableSetOf<String>()
    private set
  var defeatedMiniBossIds = mutableSetOf<String>()
    private set
  var bloodstain: Bloodstain? = null
    private set

  var sector: SectorDef = GameCatalog.sectorByIndex(0)
    private set

  // Player runtime physics & combat
  var playerX = 3.5f * ts
    private set
  var playerY = 5.5f * ts
    private set
  private val playerRadius = 10f
  var facingX = 1f
    private set
  var facingY = 0f
    private set
  var hp = attributes.maxHp
    private set
  var stamina = attributes.maxStamina
    private set
  private var staminaRegenDelay = 0f
  var stasisCharges = 3
    private set
  private val maxStasisCharges = 3
  private var stasisRecharge = 0f
  var medGels = 4
    private set
  private val maxMedGels = 4

  private var moveInputX = 0f
  private var moveInputY = 0f
  private var blockHeld = false

  private var rollTimer = 0f
  private var rollTotal = 0.3f
  private var rollRecovery = 0f
  private var rollDirX = 1f
  private var rollDirY = 0f
  private var invulnTimer = 0f

  private var attackTimer = 0f
  private var attackDuration = 0.25f
  private var attackHeavy = false
  private var trickSlashActive = false
  private var leftActionCooldown = 0f
  private var parryWindowTimer = 0f
  private var hitFlash = 0f
  private var animTime = 0f
  private var dead = false
  private var deathTimer = 0f

  // Camera & juice
  var worldTime = 0f
    private set
  var hitStopTimer = 0f
    private set
  var screenShake = 0f
    private set
  var screenShakeX = 0f
    private set
  var screenShakeY = 0f
    private set
  var flashAlpha = 0f
    private set
  var flashColorArgb = 0xFF2EE5FFL
    private set

  // World entities
  val enemies = mutableListOf<EnemyEntity>()
  val projectiles = mutableListOf<Projectile>()
  val particles = mutableListOf<Particle>()
  val decals = mutableListOf<Decal>()
  val floatingTexts = mutableListOf<FloatingText>()
  val crates = mutableListOf<SupplyCrate>()

  var banner = BannerState()
    private set

  private var nextEntityId = 1
  private var frameTick = 0L

  fun loadFromSave(save: SaveData) {
    attributes = save.attributes
    loadout = save.loadout
    weaponUpgrades = save.weaponUpgrades.toMutableMap()
    unlockedWeapons = save.unlockedWeapons.toMutableSet()
    echoes = save.echoes
    plasmaNodes = save.plasmaNodes
    unlockedSectors = save.unlockedSectors.toMutableSet().ifEmpty { mutableSetOf(0) }
    openedCrateKeys = save.openedCrateKeys.toMutableSet()
    bossDefeated = save.bossDefeated
    defeatedBossIds = save.defeatedBossIds.toMutableSet()
    defeatedMiniBossIds = save.defeatedMiniBossIds.toMutableSet()
    bloodstain = save.bloodstain
    sfx.enabled = save.soundEnabled

    hp = attributes.maxHp
    stamina = attributes.maxStamina
    stasisCharges = maxStasisCharges
    medGels = maxMedGels
    dead = false

    enterSector(save.sectorIndex, useStartTile = true)
  }

  fun startNewGame() {
    attributes = PlayerAttributes()
    loadout = PlayerLoadout()
    weaponUpgrades = mutableMapOf()
    unlockedWeapons = mutableSetOf("plasma_cutter", "saw_cleaver", "stasis_emitter", "kinesis_buckler")
    echoes = 180
    plasmaNodes = 2
    unlockedSectors = mutableSetOf(0)
    openedCrateKeys = mutableSetOf()
    bossDefeated = false
    defeatedBossIds = mutableSetOf()
    defeatedMiniBossIds = mutableSetOf()
    bloodstain = null
    hp = attributes.maxHp
    stamina = attributes.maxStamina
    stasisCharges = maxStasisCharges
    medGels = maxMedGels
    dead = false
    enterSector(0, useStartTile = true)
    persist()
  }

  fun toSaveData(): SaveData = SaveData(
    hasSave = true,
    attributes = attributes,
    loadout = loadout,
    weaponUpgrades = weaponUpgrades.toMap(),
    unlockedWeapons = unlockedWeapons.toSet(),
    echoes = echoes,
    plasmaNodes = plasmaNodes,
    sectorIndex = sectorIndex,
    unlockedSectors = unlockedSectors.toSet(),
    openedCrateKeys = openedCrateKeys.toSet(),
    bossDefeated = bossDefeated,
    defeatedBossIds = defeatedBossIds.toSet(),
    defeatedMiniBossIds = defeatedMiniBossIds.toSet(),
    bloodstain = bloodstain,
    soundEnabled = sfx.enabled,
  )

  private fun persist() {
    onSaveRequested(toSaveData())
  }

  fun setMoveInput(x: Float, y: Float) {
    val mag = hypot(x, y)
    if (mag > 0.05f) {
      val clamped = mag.coerceAtMost(1f)
      moveInputX = (x / mag) * clamped
      moveInputY = (y / mag) * clamped
    } else {
      moveInputX = 0f
      moveInputY = 0f
    }
  }

  fun setBlockHeld(held: Boolean) {
    val leftWeapon = GameCatalog.weaponById(loadout.activeLeftId)
    if (leftWeapon.archetype == WeaponArchetype.KINESIS_BUCKLER) {
      if (held && !blockHeld && !dead) {
        parryWindowTimer = 0.24f
        sfx.playTrick()
      }
      blockHeld = held
    } else {
      blockHeld = false
    }
  }

  fun toggleSound(): Boolean {
    sfx.enabled = !sfx.enabled
    persist()
    return sfx.enabled
  }

  fun enterSector(
    targetIndex: Int,
    useStartTile: Boolean = false,
    spawnTileOverride: Pair<Int, Int>? = null,
    atBench: Boolean = false,
  ) {
    sectorIndex = targetIndex.coerceIn(0, GameCatalog.sectors.lastIndex)
    unlockedSectors.add(sectorIndex)
    sector = GameCatalog.sectorByIndex(sectorIndex)

    val spawn = when {
      atBench -> sector.benchTile.first to (sector.benchTile.second + 1)
      spawnTileOverride != null -> spawnTileOverride
      useStartTile -> sector.startTile
      else -> sector.startTile
    }
    playerX = (spawn.first + 0.5f) * ts
    playerY = (spawn.second + 0.5f) * ts
    facingX = 1f
    facingY = 0f

    projectiles.clear()
    particles.clear()
    decals.clear()
    floatingTexts.clear()
    spawnEnemiesForSector()
    spawnCratesForSector()

    showBanner(GameBannerType.SECTOR_ENTER, sector.name, sector.subtitle, 2.3f)
    persist()
  }

  private fun spawnEnemiesForSector() {
    enemies.clear()
    for (sp in sector.enemies) {
      if (sp.isBoss && sp.rosterId.isNotEmpty() && sp.rosterId in defeatedBossIds) continue
      if (sp.isMiniBoss && sp.rosterId.isNotEmpty() && sp.rosterId in defeatedMiniBossIds) continue
      val ex = (sp.tileX + 0.5f) * ts
      val ey = (sp.tileY + 0.5f) * ts
      enemies.add(createEnemy(sp, ex, ey))
    }
  }

  private fun spawnCratesForSector() {
    crates.clear()
    for ((idx, c) in sector.crates.withIndex()) {
      val key = "${sectorIndex}_$idx"
      crates.add(
        SupplyCrate(
          id = idx,
          x = (c.tileX + 0.5f) * ts,
          y = (c.tileY + 0.5f) * ts,
          opened = key in openedCrateKeys,
          rewardNodes = c.nodes,
          rewardEchoes = c.echoes,
          rewardWeaponId = c.weaponId,
        ),
      )
    }
  }

  private fun createEnemy(sp: EnemySpawnDef, x: Float, y: Float): EnemyEntity {
    val id = nextEntityId++
    val base = when (sp.type) {
      EnemyType.SLASHER -> EnemyEntity(
        id = id, type = sp.type, name = "Lacerador",
        x = x, y = y, spawnX = x, spawnY = y,
        radius = 12f, maxHp = 115 + sectorIndex * 10, hp = 115 + sectorIndex * 10,
        damage = 24 + sectorIndex * 2, speed = 64f, echoReward = 85 + sectorIndex * 14,
      )
      EnemyType.BRUTE -> EnemyEntity(
        id = id, type = sp.type, name = "Bruto Necrótico",
        x = x, y = y, spawnX = x, spawnY = y,
        radius = 16f, maxHp = 240 + sectorIndex * 18, hp = 240 + sectorIndex * 18,
        damage = 40 + sectorIndex * 3, speed = 46f, echoReward = 190 + sectorIndex * 22,
      )
      EnemyType.LURKER -> EnemyEntity(
        id = id, type = sp.type, name = "Acechador Ácido",
        x = x, y = y, spawnX = x, spawnY = y,
        radius = 10f, maxHp = 90 + sectorIndex * 8, hp = 90 + sectorIndex * 8,
        damage = 20 + sectorIndex * 2, speed = 56f, echoReward = 105 + sectorIndex * 16,
      )
      EnemyType.BOSS_LEVIATHAN -> EnemyEntity(
        id = id, type = sp.type, name = "LEVIATÁN NECRO-ALFA",
        x = x, y = y, spawnX = x, spawnY = y,
        radius = 24f, maxHp = 920, hp = 920, damage = 56, speed = 52f, echoReward = 1800,
        isBoss = true,
      )
    }
    val finalHp = sp.customHp ?: base.maxHp
    val finalRadius = when {
      sp.isBoss -> 22f
      sp.isMiniBoss -> (base.radius * 1.2f).coerceAtLeast(15f)
      else -> base.radius
    }
    return base.copy(
      name = sp.customName ?: base.name,
      title = sp.customTitle,
      maxHp = finalHp,
      hp = finalHp,
      damage = sp.customDamage ?: base.damage,
      speed = sp.customSpeed ?: base.speed,
      echoReward = sp.customEchoes ?: base.echoReward,
      radius = finalRadius,
      isBoss = sp.isBoss,
      isMiniBoss = sp.isMiniBoss,
      rosterId = sp.rosterId,
      tintArgb = sp.tintArgb,
      bossPattern = sp.bossPattern,
      nodeDrop = sp.nodeDrop,
      visualScale = sp.visualScale,
    )
  }

  fun performLightAttack() {
    performRightAttack(heavy = false)
  }

  fun performHeavyAttack() {
    performRightAttack(heavy = true)
  }

  private fun performRightAttack(heavy: Boolean) {
    if (dead || rollTimer > 0f || attackTimer > 0f) return

    // Bloodborne-style VISCERAL critical strike if a staggered enemy is right in front!
    val staggeredTarget = findStaggeredTarget()
    if (staggeredTarget != null) {
      executeVisceral(staggeredTarget)
      return
    }

    val weapon = GameCatalog.weaponById(loadout.activeRightId)
    val cost = weapon.staminaCost * (if (heavy) 1.55f else 1f)
    if (stamina < 8f) return
    stamina = (stamina - cost).coerceAtLeast(0f)
    staminaRegenDelay = 0.65f

    // Auto-aim softly toward closest enemy inside forward radius
    autoFaceNearestEnemy(maxDist = if (weapon.isRanged) 250f else 120f)

    val upgrade = weaponUpgrades[weapon.id] ?: 0
    val basePower = GameCatalog.computeAttackPower(weapon, attributes, upgrade, loadout.trickActive)
    val finalDamage = (basePower * if (heavy) weapon.heavyMultiplier else 1f).toInt()
    val cdMul = if (loadout.trickActive) weapon.trickCooldownMul else 1f
    val duration = (weapon.attackCooldown * cdMul * if (heavy) 1.32f else 1f).coerceIn(0.22f, 0.9f)

    attackDuration = duration
    attackTimer = duration
    attackHeavy = heavy
    trickSlashActive = false

    val isThermalTrickBurst = weapon.archetype == WeaponArchetype.THERMAL_LANCE && loadout.trickActive
    if (weapon.isRanged || isThermalTrickBurst) {
      sfx.playPlasma()
      val speed = if (heavy) 320f else 390f
      val kind = if (isThermalTrickBurst) ProjectileKind.THERMAL_BURST else ProjectileKind.PLASMA_BOLT
      projectiles.add(
        Projectile(
          id = nextEntityId++,
          fromPlayer = true,
          x = playerX + facingX * 14f,
          y = playerY + facingY * 14f,
          vx = facingX * speed,
          vy = facingY * speed,
          radius = if (heavy || !loadout.trickActive) 10f else 6f,
          damage = finalDamage,
          poiseDamage = if (heavy) weapon.poiseDamage * 2 else weapon.poiseDamage,
          kind = kind,
          life = 0.85f,
          horizontalBeam = !loadout.trickActive,
        ),
      )
      spawnBurst(playerX + facingX * 14f, playerY + facingY * 14f, 0xFFFFB84DL, 6, 80f)
    } else {
      sfx.playSlash()
      val range = weapon.range + if (loadout.trickActive) weapon.trickRangeBonus else 0f
      val arcRad = Math.toRadians((weapon.arcDeg + if (heavy) 25f else 0f).toDouble()).toFloat()
      val poise = if (heavy) weapon.poiseDamage * 2 else weapon.poiseDamage
      performMeleeHit(range, arcRad, finalDamage, poise, applyBurn = weapon.archetype == WeaponArchetype.THERMAL_LANCE)
    }
  }

  private fun executeVisceral(target: EnemyEntity) {
    val weapon = GameCatalog.weaponById(loadout.activeRightId)
    val upgrade = weaponUpgrades[weapon.id] ?: 0
    val basePower = GameCatalog.computeAttackPower(weapon, attributes, upgrade, loadout.trickActive)
    val critDamage = (basePower * 3.1f + attributes.dexterity * 4).toInt()

    // Dash right up to target
    val dx = target.x - playerX
    val dy = target.y - playerY
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    facingX = dx / dist
    facingY = dy / dist

    attackDuration = 0.42f
    attackTimer = 0.42f
    attackHeavy = true
    invulnTimer = 0.55f
    hitStopTimer = 0.14f
    screenShake = 11f
    flashAlpha = 0.42f
    flashColorArgb = 0xFFE0313FL
    sfx.playVisceral()

    val idx = enemies.indexOfFirst { it.id == target.id }
    if (idx >= 0) {
      val updated = enemies[idx].copy(
        state = EnemyAiState.RECOVER,
        stateTimer = 0.8f,
        stasisTimer = 0f,
      )
      enemies[idx] = updated
      damageEnemy(idx, critDamage, isCrit = true, applyBurn = false, label = "VISCERAL $critDamage")
    }
    showBanner(GameBannerType.VISCERAL_HIT, "¡GOLPE VISCERAL!", "+$critDamage DAÑO CRÍTICO", 1.15f)
  }

  private fun performMeleeHit(
    range: Float,
    arcRad: Float,
    damage: Int,
    poiseDamage: Int,
    applyBurn: Boolean,
  ) {
    val faceAngle = atan2(facingY, facingX)
    var hitAny = false
    for (i in enemies.indices) {
      val e = enemies[i]
      if (e.state == EnemyAiState.DEAD) continue
      val dx = e.x - playerX
      val dy = e.y - playerY
      val dist = hypot(dx, dy)
      if (dist > range + e.radius) continue
      val ang = atan2(dy, dx)
      val diff = normalizeAngle(ang - faceAngle)
      if (kotlin.math.abs(diff) <= arcRad * 0.55f || dist < e.radius + 14f) {
        hitAny = true
        damageEnemy(i, damage, isCrit = poiseDamage >= 80 && e.state == EnemyAiState.WINDUP, applyBurn = applyBurn)
        if (poiseDamage >= 70 && e.state == EnemyAiState.WINDUP && !e.isBoss) {
          triggerParry(i)
        }
      }
    }
    if (hitAny) {
      hitStopTimer = if (attackHeavy) 0.065f else 0.035f
      screenShake = if (attackHeavy) 6.5f else 3.2f
      sfx.playHit()
    }
  }

  fun performTrickTransform() {
    if (dead || rollTimer > 0f) return
    val weapon = GameCatalog.weaponById(loadout.activeRightId)
    loadout = loadout.copy(trickActive = !loadout.trickActive)
    sfx.playTrick()
    spawnBurst(playerX, playerY, 0xFF2EE5FFL, 8, 90f)
    floatingTexts.add(
      FloatingText(
        id = nextEntityId++,
        x = playerX,
        y = playerY - 18f,
        text = if (loadout.trickActive) "FORMA II: ${weapon.trickName}" else "FORMA I",
        colorArgb = 0xFF2EE5FFL,
        life = 1.0f,
        maxLife = 1.0f,
      ),
    )
    // Bloodborne-style Transform Attack if used mid-combo!
    if (attackTimer > 0f && attackTimer < attackDuration * 0.65f && stamina >= 12f) {
      stamina = (stamina - 12f).coerceAtLeast(0f)
      trickSlashActive = true
      attackTimer = 0.24f
      attackDuration = 0.24f
      val dmg = (GameCatalog.computeAttackPower(weapon, attributes, weaponUpgrades[weapon.id] ?: 0, loadout.trickActive) * 1.15f).toInt()
      performMeleeHit(weapon.range + weapon.trickRangeBonus + 12f, 2.2f, dmg, 45, applyBurn = false)
    }
    persist()
  }

  fun performLeftAction() {
    if (dead || rollTimer > 0f || leftActionCooldown > 0f) return
    val leftWeapon = GameCatalog.weaponById(loadout.activeLeftId)
    leftActionCooldown = leftWeapon.attackCooldown

    when (leftWeapon.archetype) {
      WeaponArchetype.STASIS_EMITTER -> {
        if (stasisCharges <= 0) {
          floatingTexts.add(
            FloatingText(nextEntityId++, playerX, playerY - 16f, "SIN ESTASIS", 0xFF2EE5FFL, 0.8f, 0.8f),
          )
          return
        }
        stasisCharges -= 1
        autoFaceNearestEnemy(220f)
        sfx.playStasis()
        projectiles.add(
          Projectile(
            id = nextEntityId++,
            fromPlayer = true,
            x = playerX + facingX * 14f,
            y = playerY + facingY * 14f,
            vx = facingX * 330f,
            vy = facingY * 330f,
            radius = 16f,
            damage = GameCatalog.computeAttackPower(leftWeapon, attributes, weaponUpgrades[leftWeapon.id] ?: 0),
            poiseDamage = leftWeapon.poiseDamage,
            kind = ProjectileKind.STASIS_WAVE,
            life = 0.65f,
          ),
        )
        spawnBurst(playerX + facingX * 12f, playerY + facingY * 12f, 0xFF2EE5FFL, 12, 110f)
      }
      WeaponArchetype.RIVET_PISTOL -> {
        if (stamina < 8f) return
        stamina = (stamina - leftWeapon.staminaCost).coerceAtLeast(0f)
        staminaRegenDelay = 0.5f
        autoFaceNearestEnemy(260f)
        sfx.playPlasma()
        projectiles.add(
          Projectile(
            id = nextEntityId++,
            fromPlayer = true,
            x = playerX + facingX * 14f,
            y = playerY + facingY * 14f,
            vx = facingX * 480f,
            vy = facingY * 480f,
            radius = 6f,
            damage = GameCatalog.computeAttackPower(leftWeapon, attributes, weaponUpgrades[leftWeapon.id] ?: 0),
            poiseDamage = leftWeapon.poiseDamage,
            kind = ProjectileKind.RIVET_SHOT,
            life = 0.7f,
          ),
        )
        spawnBurst(playerX + facingX * 14f, playerY + facingY * 14f, 0xFFFFB84DL, 6, 95f)
      }
      WeaponArchetype.KINESIS_BUCKLER -> {
        parryWindowTimer = 0.28f
        sfx.playTrick()
        spawnBurst(playerX + facingX * 10f, playerY + facingY * 10f, 0xFF2EE5FFL, 7, 70f)
      }
      else -> Unit
    }
  }

  fun performRoll() {
    if (dead || rollTimer > 0f || rollRecovery > 0f) return
    val weight = GameCatalog.computeEquipWeight(loadout)
    val tier = GameCatalog.computeRollTier(weight, attributes.maxEquipLoad)
    if (stamina < 10f) return
    stamina = (stamina - tier.staminaCost).coerceAtLeast(0f)
    staminaRegenDelay = 0.7f

    val dirMag = hypot(moveInputX, moveInputY)
    if (dirMag > 0.1f) {
      rollDirX = moveInputX / dirMag
      rollDirY = moveInputY / dirMag
    } else {
      rollDirX = facingX
      rollDirY = facingY
    }
    facingX = rollDirX
    facingY = rollDirY
    rollTotal = 0.30f
    rollTimer = rollTotal
    rollRecovery = tier.recoverySec
    invulnTimer = tier.iFrameSec
    attackTimer = 0f
    sfx.playRoll()
    spawnBurst(playerX, playerY + 6f, 0xFF8CA0AEL, 5, 45f)
  }

  fun useMedGel() {
    if (dead || medGels <= 0 || hp >= attributes.maxHp) return
    medGels -= 1
    val heal = (attributes.maxHp * 0.56f).toInt()
    hp = (hp + heal).coerceAtMost(attributes.maxHp)
    sfx.playHeal()
    spawnBurst(playerX, playerY, 0xFF42F584L, 12, 75f)
    floatingTexts.add(
      FloatingText(nextEntityId++, playerX, playerY - 18f, "+$heal RIG", 0xFF42F584L, 1.0f, 1.0f),
    )
  }

  fun cycleRightWeapon() {
    loadout = loadout.copy(
      activeRightIndex = (loadout.activeRightIndex + 1) % loadout.rightSlots.size,
      trickActive = false,
    )
    sfx.playTrick()
    persist()
  }

  fun cycleLeftWeapon() {
    loadout = loadout.copy(activeLeftIndex = (loadout.activeLeftIndex + 1) % loadout.leftSlots.size)
    blockHeld = false
    sfx.playTrick()
    persist()
  }

  fun equipWeapon(weaponId: String, slotIndex: Int) {
    val w = GameCatalog.weaponById(weaponId)
    if (weaponId !in unlockedWeapons) return
    if (w.hand == WeaponHand.RIGHT) {
      val slots = loadout.rightSlots.toMutableList()
      val idx = slotIndex.coerceIn(0, 1)
      slots[idx] = weaponId
      loadout = loadout.copy(rightSlots = slots, activeRightIndex = idx, trickActive = false)
    } else {
      val slots = loadout.leftSlots.toMutableList()
      val idx = slotIndex.coerceIn(0, 1)
      slots[idx] = weaponId
      loadout = loadout.copy(leftSlots = slots, activeLeftIndex = idx)
      blockHeld = false
    }
    sfx.playTrick()
    persist()
  }

  fun upgradeWeapon(weaponId: String): Boolean {
    val current = weaponUpgrades[weaponId] ?: 0
    if (current >= 5) return false
    val nodeCost = GameCatalog.upgradeNodeCost(current)
    val echoCost = GameCatalog.upgradeEchoCost(current)
    if (plasmaNodes < nodeCost || echoes < echoCost) return false
    plasmaNodes -= nodeCost
    echoes -= echoCost
    weaponUpgrades[weaponId] = current + 1
    sfx.playPickup()
    persist()
    return true
  }

  fun levelUpAttribute(attrKey: String): Boolean {
    val cost = GameCatalog.levelUpCost(attributes.totalLevel)
    if (echoes < cost) return false
    echoes -= cost
    attributes = when (attrKey) {
      "VIT" -> attributes.copy(vitality = attributes.vitality + 1)
      "RES" -> attributes.copy(endurance = attributes.endurance + 1)
      "FUE" -> attributes.copy(strength = attributes.strength + 1)
      "DES" -> attributes.copy(dexterity = attributes.dexterity + 1)
      "ING" -> attributes.copy(engineering = attributes.engineering + 1)
      else -> attributes
    }
    hp = attributes.maxHp
    stamina = attributes.maxStamina
    sfx.playHeal()
    persist()
    return true
  }

  fun restAtBench() {
    hp = attributes.maxHp
    stamina = attributes.maxStamina
    stasisCharges = maxStasisCharges
    medGels = maxMedGels
    dead = false
    projectiles.clear()
    spawnEnemiesForSector()
    sfx.playHeal()
    spawnBurst(playerX, playerY, 0xFF2EE5FFL, 14, 90f)
    persist()
  }

  fun interact(): InteractionKind? {
    if (dead) return null
    val prompt = computeNearbyPrompt() ?: return null
    when (prompt.kind) {
      InteractionKind.BENCH -> {
        restAtBench()
        return InteractionKind.BENCH
      }
      InteractionKind.BLOODSTAIN -> {
        val b = bloodstain ?: return null
        echoes += b.echoes
        bloodstain = null
        sfx.playPickup()
        showBanner(GameBannerType.ECHOES_RECOVERED, "ECOS RECUPERADOS", "+${b.echoes} ECOS", 2.0f)
        spawnBurst(playerX, playerY, 0xFFFFB84DL, 16, 110f)
        persist()
        return InteractionKind.BLOODSTAIN
      }
      InteractionKind.CRATE -> {
        val idx = crates.indexOfFirst { !it.opened && hypot(it.x - playerX, it.y - playerY) < 42f }
        if (idx >= 0) {
          val c = crates[idx]
          crates[idx] = c.copy(opened = true)
          openedCrateKeys.add("${sectorIndex}_${c.id}")
          plasmaNodes += c.rewardNodes
          echoes += c.rewardEchoes
          val extra = if (c.rewardWeaponId != null && c.rewardWeaponId !in unlockedWeapons) {
            unlockedWeapons.add(c.rewardWeaponId)
            " · ${GameCatalog.weaponById(c.rewardWeaponId).name.uppercase()}"
          } else ""
          sfx.playPickup()
          spawnBurst(c.x, c.y, 0xFFFF8C1AL, 14, 90f)
          showBanner(
            GameBannerType.ITEM_FOUND,
            "SUMINISTROS HALLADOS",
            "+${c.rewardNodes} NODOS · +${c.rewardEchoes} ECOS$extra",
            2.4f,
          )
          persist()
        }
        return InteractionKind.CRATE
      }
      InteractionKind.PORTAL -> {
        val portal = sector.portals.firstOrNull {
          hypot((it.tileX + 0.5f) * ts - playerX, (it.tileY + 0.5f) * ts - playerY) < 44f
        }
        if (portal != null) {
          enterSector(portal.targetSector, spawnTileOverride = portal.spawnTileX to portal.spawnTileY)
        }
        return InteractionKind.PORTAL
      }
    }
  }

  fun respawnAfterDeath() {
    dead = false
    hp = attributes.maxHp
    stamina = attributes.maxStamina
    stasisCharges = maxStasisCharges
    medGels = maxMedGels
    enterSector(sectorIndex, atBench = true)
  }

  fun update(rawDt: Float) {
    val dt = rawDt.coerceIn(0f, 0.05f)
    worldTime += dt
    frameTick += 1L

    if (banner.timer > 0f) {
      val nt = (banner.timer - dt).coerceAtLeast(0f)
      banner = if (nt <= 0f) BannerState() else banner.copy(timer = nt)
    }
    if (flashAlpha > 0f) flashAlpha = (flashAlpha - dt * 1.8f).coerceAtLeast(0f)
    if (screenShake > 0f) {
      screenShake = (screenShake - dt * 28f).coerceAtLeast(0f)
      screenShakeX = (Random.nextFloat() * 2f - 1f) * screenShake
      screenShakeY = (Random.nextFloat() * 2f - 1f) * screenShake
    } else {
      screenShakeX = 0f
      screenShakeY = 0f
    }

    if (hitStopTimer > 0f) {
      hitStopTimer -= dt
      return
    }

    updateParticles(dt)
    updateFloatingTexts(dt)

    if (dead) {
      deathTimer += dt
      return
    }

    if (hitFlash > 0f) hitFlash = (hitFlash - dt * 5f).coerceAtLeast(0f)
    if (invulnTimer > 0f) invulnTimer -= dt
    if (leftActionCooldown > 0f) leftActionCooldown -= dt
    if (parryWindowTimer > 0f) parryWindowTimer -= dt
    if (attackTimer > 0f) attackTimer = (attackTimer - dt).coerceAtLeast(0f)
    if (rollRecovery > 0f && rollTimer <= 0f) rollRecovery = (rollRecovery - dt).coerceAtLeast(0f)

    // Slow passive stasis recharge
    if (stasisCharges < maxStasisCharges) {
      stasisRecharge += dt * 0.14f
      if (stasisRecharge >= 1f) {
        stasisRecharge = 0f
        stasisCharges += 1
      }
    } else {
      stasisRecharge = 0f
    }

    // Stamina regen (slower while blocking)
    if (staminaRegenDelay > 0f) {
      staminaRegenDelay -= dt
    } else {
      val rate = if (blockHeld) 12f else 42f
      stamina = (stamina + rate * dt).coerceAtMost(attributes.maxStamina)
    }

    // Movement / roll physics
    val weight = GameCatalog.computeEquipWeight(loadout)
    val rollTier = GameCatalog.computeRollTier(weight, attributes.maxEquipLoad)
    if (rollTimer > 0f) {
      rollTimer -= dt
      val rollSpeed = 235f * rollTier.speedMul
      movePlayer(rollDirX * rollSpeed * dt, rollDirY * rollSpeed * dt)
    } else {
      val speedMul = when {
        attackTimer > 0f -> 0.35f
        blockHeld -> 0.55f
        else -> 1f
      }
      val baseSpeed = 122f * speedMul
      val dx = moveInputX * baseSpeed * dt
      val dy = moveInputY * baseSpeed * dt
      if (hypot(moveInputX, moveInputY) > 0.08f) {
        movePlayer(dx, dy)
        animTime += dt * if (blockHeld) 4f else 8f
        if (attackTimer <= 0f) {
          val m = hypot(moveInputX, moveInputY)
          facingX = moveInputX / m
          facingY = moveInputY / m
        }
      }
    }

    // Auto-recover bloodstain if player steps directly over it
    bloodstain?.let { b ->
      if (b.sectorIndex == sectorIndex && hypot(b.x - playerX, b.y - playerY) < 22f) {
        echoes += b.echoes
        bloodstain = null
        sfx.playPickup()
        showBanner(GameBannerType.ECHOES_RECOVERED, "ECOS RECUPERADOS", "+${b.echoes} ECOS", 2.0f)
        spawnBurst(playerX, playerY, 0xFFFFB84DL, 16, 110f)
        persist()
      }
    }

    updateProjectiles(dt)
    updateEnemies(dt)
  }

  private fun movePlayer(dx: Float, dy: Float) {
    val nx = playerX + dx
    if (!collidesWithWall(nx, playerY, playerRadius)) playerX = nx
    val ny = playerY + dy
    if (!collidesWithWall(playerX, ny, playerRadius)) playerY = ny
  }

  private fun collidesWithWall(x: Float, y: Float, r: Float): Boolean {
    val minTx = ((x - r) / ts).toInt()
    val maxTx = ((x + r) / ts).toInt()
    val minTy = ((y - r) / ts).toInt()
    val maxTy = ((y + r) / ts).toInt()
    for (ty in minTy..maxTy) {
      for (tx in minTx..maxTx) {
        if (ty < 0 || ty >= sector.height || tx < 0 || tx >= sector.width) return true
        val ch = sector.tiles[ty][tx]
        if (ch == '#') return true
      }
    }
    return false
  }

  private fun updateProjectiles(dt: Float) {
    for (pi in projectiles.indices.reversed()) {
      val p = projectiles[pi]
      val nx = p.x + p.vx * dt
      val ny = p.y + p.vy * dt
      val nlife = p.life - dt
      if (nlife <= 0f || collidesWithWall(nx, ny, 3f)) {
        spawnBurst(p.x, p.y, if (p.kind == ProjectileKind.STASIS_WAVE) 0xFF2EE5FFL else 0xFFFF8C1AL, 5, 65f)
        projectiles.removeAt(pi)
        continue
      }
      var removed = false
      if (p.fromPlayer) {
        for (i in enemies.indices) {
          val e = enemies[i]
          if (e.state == EnemyAiState.DEAD) continue
          if (hypot(e.x - nx, e.y - ny) <= e.radius + p.radius) {
            if (p.kind == ProjectileKind.STASIS_WAVE) {
              enemies[i] = e.copy(stasisTimer = 4.2f)
              if (e.state == EnemyAiState.WINDUP || e.state == EnemyAiState.ATTACK) {
                triggerParry(i)
              } else {
                damageEnemy(i, p.damage, isCrit = false, applyBurn = false, label = "ESTASIS")
              }
            } else {
              damageEnemy(i, p.damage, isCrit = false, applyBurn = p.kind == ProjectileKind.THERMAL_BURST)
              if (p.kind == ProjectileKind.RIVET_SHOT && e.state == EnemyAiState.WINDUP) {
                triggerParry(i)
              }
            }
            spawnBurst(nx, ny, if (p.kind == ProjectileKind.STASIS_WAVE) 0xFF2EE5FFL else 0xFFFFB84DL, 7, 85f)
            removed = true
            break
          }
        }
      } else {
        if (hypot(playerX - nx, playerY - ny) <= playerRadius + p.radius) {
          damagePlayer(p.damage, nx, ny)
          removed = true
        }
      }
      if (removed) {
        projectiles.removeAt(pi)
      } else {
        projectiles[pi] = p.copy(x = nx, y = ny, life = nlife)
      }
    }
  }

  private fun triggerParry(index: Int) {
    val e = enemies[index]
    enemies[index] = e.copy(state = EnemyAiState.STAGGERED, stateTimer = 2.6f, stasisTimer = 2.6f)
    sfx.playParry()
    hitStopTimer = 0.09f
    screenShake = 7.5f
    flashAlpha = 0.35f
    flashColorArgb = 0xFF2EE5FFL
    showBanner(GameBannerType.PARRY_TRIGGERED, "¡PARRY DE ESTASIS!", "ATACA CON R1 PARA VISCERAL", 1.3f)
    spawnBurst(e.x, e.y, 0xFF2EE5FFL, 14, 130f)
  }

  private fun damageEnemy(
    index: Int,
    amount: Int,
    isCrit: Boolean,
    applyBurn: Boolean,
    label: String? = null,
  ) {
    val e = enemies[index]
    if (e.state == EnemyAiState.DEAD) return
    val newHp = (e.hp - amount).coerceAtLeast(0)
    val knocked = if (e.isBoss) 0f else 6f
    val dx = e.x - playerX
    val dy = e.y - playerY
    val d = hypot(dx, dy).coerceAtLeast(1f)
    val nx = e.x + (dx / d) * knocked
    val ny = e.y + (dy / d) * knocked
    val safeX = if (collidesWithWall(nx, e.y, e.radius)) e.x else nx
    val safeY = if (collidesWithWall(safeX, ny, e.radius)) e.y else ny

    decals.add(Decal(safeX, safeY, if (isCrit) 12f else 7f, isOil = e.isBoss))
    if (decals.size > 40) decals.removeAt(0)
    spawnBurst(safeX, safeY, 0xFFE0313FL, if (isCrit) 16 else 8, if (isCrit) 140f else 90f)
    floatingTexts.add(
      FloatingText(
        id = nextEntityId++,
        x = safeX,
        y = safeY - e.radius - 4f,
        text = label ?: if (isCrit) "$amount!" else "$amount",
        colorArgb = if (isCrit) 0xFFFFD036L else 0xFFEAF0F4L,
        life = 0.85f,
        maxLife = 0.85f,
        isCritical = isCrit,
      ),
    )

    if (newHp <= 0) {
      enemies[index] = e.copy(hp = 0, state = EnemyAiState.DEAD, hitFlash = 0.3f)
      echoes += e.echoReward
      if (e.type == EnemyType.BRUTE && Random.nextFloat() < 0.7f) {
        plasmaNodes += 1
        floatingTexts.add(FloatingText(nextEntityId++, safeX, safeY - 24f, "+1 NODO", 0xFF2EE5FFL, 1.2f, 1.2f))
      }
      floatingTexts.add(
        FloatingText(nextEntityId++, safeX, safeY - 12f, "+${e.echoReward} ECOS", 0xFFFFB84DL, 1.15f, 1.15f),
      )
      spawnBurst(safeX, safeY, 0xFFB8202EL, 22, 160f)
      if (e.isBoss) {
        if (e.rosterId.isNotEmpty()) defeatedBossIds.add(e.rosterId)
        if (defeatedBossIds.size >= 24 || e.rosterId == "boss_20a" || e.rosterId == "boss_20b") {
          bossDefeated = defeatedBossIds.contains("boss_20a") && defeatedBossIds.contains("boss_20b")
        }
        plasmaNodes += e.nodeDrop
        flashAlpha = 0.5f
        flashColorArgb = 0xFFFFB84DL
        sfx.playVisceral()
        showBanner(
          GameBannerType.BOSS_SLAIN,
          "JEFE PURGADO (${defeatedBossIds.size}/24)",
          "${e.name} · +${e.echoReward} ECOS · +${e.nodeDrop} NODOS",
          3.6f,
        )
      } else if (e.isMiniBoss) {
        if (e.rosterId.isNotEmpty()) defeatedMiniBossIds.add(e.rosterId)
        plasmaNodes += 1
        flashAlpha = 0.28f
        flashColorArgb = 0xFF2EE5FFL
        sfx.playPickup()
        showBanner(
          GameBannerType.BOSS_SLAIN,
          "MINI-JEFE ABATIDO (${defeatedMiniBossIds.size}/30)",
          "${e.name} · +${e.echoReward} ECOS · +1 NODO",
          2.6f,
        )
      }
      persist()
    } else {
      enemies[index] = e.copy(
        x = safeX,
        y = safeY,
        hp = newHp,
        hitFlash = 0.2f,
        burnTimer = if (applyBurn) 4.0f else e.burnTimer,
      )
    }
  }

  private fun updateEnemies(dt: Float) {
    for (i in enemies.indices) {
      var e = enemies[i]
      if (e.state == EnemyAiState.DEAD) continue

      val slowFactor = if (e.stasisTimer > 0f) 0.38f else 1f
      val edt = dt * slowFactor
      if (e.stasisTimer > 0f) e = e.copy(stasisTimer = (e.stasisTimer - dt).coerceAtLeast(0f))
      if (e.hitFlash > 0f) e = e.copy(hitFlash = (e.hitFlash - dt * 5f).coerceAtLeast(0f))
      if (e.attackCooldown > 0f) e = e.copy(attackCooldown = (e.attackCooldown - edt).coerceAtLeast(0f))
      e = e.copy(animTime = e.animTime + edt * 5f)

      // Thermal lance burn DoT
      if (e.burnTimer > 0f) {
        val bt = e.burnTimer - dt
        val tick = e.burnTick + dt
        if (tick >= 0.85f) {
          e = e.copy(burnTimer = bt.coerceAtLeast(0f), burnTick = 0f)
          enemies[i] = e
          damageEnemy(i, 12, isCrit = false, applyBurn = false, label = "12🔥")
          if (enemies[i].state == EnemyAiState.DEAD) continue
          e = enemies[i]
        } else {
          e = e.copy(burnTimer = bt.coerceAtLeast(0f), burnTick = tick)
        }
      }

      val dx = playerX - e.x
      val dy = playerY - e.y
      val dist = hypot(dx, dy).coerceAtLeast(0.1f)
      val dirX = dx / dist
      val dirY = dy / dist
      val aggroRange = if (e.isBoss) 380f else 220f
      val attackRange = when (e.type) {
        EnemyType.LURKER -> 175f
        EnemyType.BRUTE -> 44f
        EnemyType.BOSS_LEVIATHAN -> 68f
        EnemyType.SLASHER -> 36f
      }

      when (e.state) {
        EnemyAiState.STAGGERED -> {
          val nt = e.stateTimer - dt
          e = if (nt <= 0f) e.copy(state = EnemyAiState.RECOVER, stateTimer = 0.4f) else e.copy(stateTimer = nt)
        }
        EnemyAiState.IDLE -> {
          if (dist < aggroRange) e = e.copy(state = EnemyAiState.CHASE)
        }
        EnemyAiState.CHASE -> {
          e = e.copy(facingX = dirX, facingY = dirY)
          if (e.isBoss && dist > 105f && e.attackCooldown <= 0f) {
            // Leviathan ranged marker volley!
            e = e.copy(state = EnemyAiState.WINDUP, stateTimer = 0.68f)
          } else if (dist <= attackRange && e.attackCooldown <= 0f) {
            e = e.copy(state = EnemyAiState.WINDUP, stateTimer = if (e.type == EnemyType.BRUTE) 0.72f else 0.50f)
          } else if (dist > attackRange * 0.75f) {
            val step = e.speed * edt
            val nx = e.x + dirX * step
            val ny = e.y + dirY * step
            if (!collidesWithWall(nx, e.y, e.radius)) e = e.copy(x = nx)
            if (!collidesWithWall(e.x, ny, e.radius)) e = e.copy(y = ny)
          }
        }
        EnemyAiState.WINDUP -> {
          val nt = e.stateTimer - edt
          if (nt <= 0f) {
            e = e.copy(state = EnemyAiState.ATTACK, stateTimer = 0.16f)
            if (e.type == EnemyType.LURKER) {
              projectiles.add(
                Projectile(
                  id = nextEntityId++, fromPlayer = false,
                  x = e.x + dirX * 12f, y = e.y + dirY * 12f,
                  vx = dirX * 210f, vy = dirY * 210f,
                  radius = 6f, damage = e.damage, poiseDamage = 0,
                  kind = ProjectileKind.ACID_SPIT, life = 1.6f,
                ),
              )
            } else if (e.isBoss && dist > 88f) {
              val baseAng = atan2(dirY, dirX)
              val enraged = e.hp < e.maxHp / 2
              when (e.bossPattern) {
                BossPattern.NOVA -> {
                  val count = if (enraged) 10 else 7
                  for (k in 0 until count) {
                    val a = baseAng + (k.toFloat() / count) * (2f * PI.toFloat())
                    projectiles.add(
                      Projectile(
                        id = nextEntityId++, fromPlayer = false,
                        x = e.x + cos(a) * 22f, y = e.y + sin(a) * 22f,
                        vx = cos(a) * 185f, vy = sin(a) * 185f,
                        radius = 7.5f, damage = (e.damage * 0.65f).toInt(), poiseDamage = 0,
                        kind = ProjectileKind.MARKER_ORB, life = 2.0f,
                      ),
                    )
                  }
                }
                BossPattern.ACID_STORM -> {
                  val count = if (enraged) 6 else 4
                  for (k in 0 until count) {
                    val offset = (k - (count - 1) / 2f) * 0.24f
                    val a = baseAng + offset
                    projectiles.add(
                      Projectile(
                        id = nextEntityId++, fromPlayer = false,
                        x = e.x + cos(a) * 20f, y = e.y + sin(a) * 20f,
                        vx = cos(a) * 215f, vy = sin(a) * 215f,
                        radius = 6.5f, damage = (e.damage * 0.62f).toInt(), poiseDamage = 0,
                        kind = ProjectileKind.ACID_SPIT, life = 1.9f,
                      ),
                    )
                  }
                }
                BossPattern.CHARGE -> {
                  val dash = if (enraged) 46f else 34f
                  val nx = e.x + dirX * dash
                  val ny = e.y + dirY * dash
                  if (!collidesWithWall(nx, e.y, e.radius)) e = e.copy(x = nx)
                  if (!collidesWithWall(e.x, ny, e.radius)) e = e.copy(y = ny)
                  spawnBurst(e.x, e.y, e.tintArgb ?: 0xFFFF8C1AL, 10, 110f)
                  if (hypot(playerX - e.x, playerY - e.y) <= e.radius + playerRadius + 18f) {
                    damagePlayer(e.damage, e.x, e.y)
                  }
                }
                BossPattern.DUAL_SWEEP -> {
                  for (side in -1..1 step 2) {
                    for (k in 0..2) {
                      val a = baseAng + side * (0.14f + k * 0.22f)
                      projectiles.add(
                        Projectile(
                          id = nextEntityId++, fromPlayer = false,
                          x = e.x + cos(a) * 22f, y = e.y + sin(a) * 22f,
                          vx = cos(a) * 230f, vy = sin(a) * 230f,
                          radius = 7f, damage = (e.damage * 0.68f).toInt(), poiseDamage = 0,
                          kind = ProjectileKind.MARKER_ORB, life = 1.8f,
                        ),
                      )
                    }
                  }
                }
                BossPattern.VOLLEY -> {
                  val count = if (enraged) 5 else 3
                  for (k in 0 until count) {
                    val offset = (k - (count - 1) / 2f) * 0.28f
                    val a = baseAng + offset
                    projectiles.add(
                      Projectile(
                        id = nextEntityId++, fromPlayer = false,
                        x = e.x + cos(a) * 24f, y = e.y + sin(a) * 24f,
                        vx = cos(a) * 220f, vy = sin(a) * 220f,
                        radius = 8f, damage = (e.damage * 0.72f).toInt(), poiseDamage = 0,
                        kind = ProjectileKind.MARKER_ORB, life = 2.0f,
                      ),
                    )
                  }
                }
              }
            } else if (dist <= attackRange + playerRadius + 16f) {
              if (parryWindowTimer > 0f && !e.isBoss) {
                enemies[i] = e
                triggerParry(i)
                continue
              } else if (parryWindowTimer > 0f && e.isBoss) {
                enemies[i] = e.copy(state = EnemyAiState.STAGGERED, stateTimer = 1.6f)
                sfx.playParry()
                hitStopTimer = 0.08f
                screenShake = 7f
                continue
              } else {
                damagePlayer(e.damage, e.x, e.y)
              }
            }
          } else {
            e = e.copy(stateTimer = nt)
          }
        }
        EnemyAiState.ATTACK -> {
          val nt = e.stateTimer - edt
          if (nt <= 0f) {
            e = e.copy(
              state = EnemyAiState.RECOVER,
              stateTimer = if (e.type == EnemyType.BRUTE) 0.85f else 0.52f,
              attackCooldown = if (e.isBoss) 1.35f else 1.15f,
            )
          } else {
            e = e.copy(stateTimer = nt)
          }
        }
        EnemyAiState.RECOVER -> {
          val nt = e.stateTimer - edt
          if (nt <= 0f) e = e.copy(state = EnemyAiState.CHASE) else e = e.copy(stateTimer = nt)
        }
        EnemyAiState.DEAD -> Unit
      }
      enemies[i] = e
    }
  }

  private fun damagePlayer(rawAmount: Int, srcX: Float, srcY: Float) {
    if (invulnTimer > 0f || dead) return

    var dmg = rawAmount
    if (blockHeld && stamina >= 12f) {
      dmg = (rawAmount * 0.25f).toInt().coerceAtLeast(4)
      stamina = (stamina - 22f).coerceAtLeast(0f)
      staminaRegenDelay = 0.7f
      sfx.playTrick()
      spawnBurst(playerX + facingX * 10f, playerY + facingY * 10f, 0xFF2EE5FFL, 8, 80f)
      floatingTexts.add(FloatingText(nextEntityId++, playerX, playerY - 16f, "BLOQ $dmg", 0xFF2EE5FFL, 0.75f, 0.75f))
    } else {
      sfx.playHit()
      screenShake = 8f
      flashAlpha = 0.36f
      flashColorArgb = 0xFFE0313FL
      spawnBurst(playerX, playerY, 0xFFE0313FL, 10, 95f)
      floatingTexts.add(FloatingText(nextEntityId++, playerX, playerY - 16f, "-$dmg", 0xFFE0313FL, 0.85f, 0.85f))
    }

    hitFlash = 0.28f
    hp = (hp - dmg).coerceAtLeast(0)

    val dx = playerX - srcX
    val dy = playerY - srcY
    val d = hypot(dx, dy).coerceAtLeast(1f)
    movePlayer((dx / d) * 8f, (dy / d) * 8f)

    if (hp <= 0) {
      dead = true
      deathTimer = 0f
      sfx.playDeath()
      if (echoes > 0) {
        bloodstain = Bloodstain(sectorIndex, playerX, playerY, echoes)
        echoes = 0
      }
      showBanner(GameBannerType.YOU_DIED, "CONEXIÓN PERDIDA", "TUS ECOS AGUARDAN EN EL MARCADOR", 99f)
      persist()
    }
  }

  private fun autoFaceNearestEnemy(maxDist: Float) {
    val best = enemies
      .filter { it.state != EnemyAiState.DEAD }
      .map { it to hypot(it.x - playerX, it.y - playerY) }
      .filter { it.second <= maxDist }
      .minByOrNull { it.second }?.first ?: return
    val dx = best.x - playerX
    val dy = best.y - playerY
    val d = hypot(dx, dy).coerceAtLeast(1f)
    facingX = dx / d
    facingY = dy / d
  }

  private fun findStaggeredTarget(): EnemyEntity? = enemies.firstOrNull {
    it.state == EnemyAiState.STAGGERED && hypot(it.x - playerX, it.y - playerY) <= it.radius + 46f
  }

  private fun computeNearbyPrompt(): InteractionPrompt? {
    bloodstain?.let { b ->
      if (b.sectorIndex == sectorIndex && hypot(b.x - playerX, b.y - playerY) < 42f) {
        return InteractionPrompt("RECUPERAR ${b.echoes} ECOS", InteractionKind.BLOODSTAIN)
      }
    }
    val bx = (sector.benchTile.first + 0.5f) * ts
    val by = (sector.benchTile.second + 0.5f) * ts
    if (hypot(bx - playerX, by - playerY) < 46f) {
      return InteractionPrompt("USAR BANCO DE MEJORA", InteractionKind.BENCH)
    }
    val crate = crates.firstOrNull { !it.opened && hypot(it.x - playerX, it.y - playerY) < 42f }
    if (crate != null) {
      return InteractionPrompt("ABRIR SUMINISTROS", InteractionKind.CRATE)
    }
    val portal = sector.portals.firstOrNull {
      hypot((it.tileX + 0.5f) * ts - playerX, (it.tileY + 0.5f) * ts - playerY) < 44f
    }
    if (portal != null) {
      return InteractionPrompt("ESCLUSA → ${portal.label}", InteractionKind.PORTAL)
    }
    return null
  }

  private fun spawnBurst(x: Float, y: Float, colorArgb: Long, count: Int, speed: Float) {
    repeat(count) {
      val a = Random.nextFloat() * (2f * PI.toFloat())
      val sp = speed * (0.35f + Random.nextFloat() * 0.85f)
      val life = 0.22f + Random.nextFloat() * 0.28f
      particles.add(
        Particle(
          x = x, y = y,
          vx = cos(a) * sp, vy = sin(a) * sp,
          colorArgb = colorArgb,
          size = 2f + Random.nextFloat() * 2.5f,
          life = life, maxLife = life,
        ),
      )
    }
    if (particles.size > 140) {
      repeat(particles.size - 140) { particles.removeAt(0) }
    }
  }

  private fun updateParticles(dt: Float) {
    for (i in particles.indices.reversed()) {
      val p = particles[i]
      val nl = p.life - dt
      if (nl <= 0f) {
        particles.removeAt(i)
      } else {
        particles[i] = p.copy(
          x = p.x + p.vx * dt,
          y = p.y + p.vy * dt,
          vx = p.vx * 0.92f,
          vy = p.vy * 0.92f,
          life = nl,
        )
      }
    }
  }

  private fun updateFloatingTexts(dt: Float) {
    for (i in floatingTexts.indices.reversed()) {
      val ft = floatingTexts[i]
      val nl = ft.life - dt
      if (nl <= 0f) {
        floatingTexts.removeAt(i)
      } else {
        floatingTexts[i] = ft.copy(y = ft.y - 26f * dt, life = nl)
      }
    }
  }

  private fun showBanner(type: GameBannerType, title: String, subtitle: String, duration: Float) {
    banner = BannerState(type = type, title = title, subtitle = subtitle, timer = duration)
  }

  private fun normalizeAngle(rad: Float): Float {
    var a = rad
    while (a > PI) a -= (2.0 * PI).toFloat()
    while (a < -PI) a += (2.0 * PI).toFloat()
    return a
  }

  fun hudSnapshot(): GameHudSnapshot {
    val weight = GameCatalog.computeEquipWeight(loadout)
    val rollTier = GameCatalog.computeRollTier(weight, attributes.maxEquipLoad)
    val activeBosses = enemies
      .filter { it.isBoss && it.state != EnemyAiState.DEAD }
      .map { BossBarInfo(it.rosterId, it.name, it.title, it.hp, it.maxHp, it.tintArgb ?: 0xFFE0313FL) }
    val activeMini = enemies
      .filter { it.isMiniBoss && it.state != EnemyAiState.DEAD && (it.hp < it.maxHp || hypot(it.x - playerX, it.y - playerY) < 175f) }
      .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
      ?.let { BossBarInfo(it.rosterId, it.name, it.title, it.hp, it.maxHp, it.tintArgb ?: 0xFFFF8C1AL) }
    val boss = enemies.firstOrNull { it.isBoss && it.state != EnemyAiState.DEAD }
    val attackProgress = if (attackDuration > 0f && attackTimer > 0f) {
      1f - (attackTimer / attackDuration)
    } else 0f
    return GameHudSnapshot(
      sectorIndex = sectorIndex,
      sectorName = sector.name,
      sectorSubtitle = sector.subtitle,
      level = attributes.totalLevel,
      echoes = echoes,
      plasmaNodes = plasmaNodes,
      attributes = attributes,
      loadout = loadout,
      weaponUpgrades = weaponUpgrades.toMap(),
      unlockedWeapons = unlockedWeapons.toSet(),
      unlockedSectors = unlockedSectors.toSet(),
      equipWeight = weight,
      maxEquipLoad = attributes.maxEquipLoad,
      rollTier = rollTier,
      player = PlayerSnapshot(
        x = playerX, y = playerY, facingX = facingX, facingY = facingY,
        hp = hp, maxHp = attributes.maxHp,
        stamina = stamina, maxStamina = attributes.maxStamina,
        stasisCharges = stasisCharges, maxStasisCharges = maxStasisCharges,
        stasisRecharge = stasisRecharge,
        medGels = medGels, maxMedGels = maxMedGels,
        isRolling = rollTimer > 0f,
        isBlocking = blockHeld,
        isAttacking = attackTimer > 0f,
        attackProgress = attackProgress,
        attackHeavy = attackHeavy,
        trickSlash = trickSlashActive,
        hitFlash = hitFlash,
        animTime = animTime,
        dead = dead,
      ),
      bossName = boss?.name,
      bossHp = boss?.hp ?: 0,
      bossMaxHp = boss?.maxHp ?: 1,
      bossDefeated = bossDefeated,
      activeBosses = activeBosses,
      activeMiniBoss = activeMini,
      defeatedBossIds = defeatedBossIds.toSet(),
      defeatedMiniBossIds = defeatedMiniBossIds.toSet(),
      nearbyPrompt = computeNearbyPrompt(),
      banner = banner,
      soundEnabled = sfx.enabled,
      hasStaggeredEnemyNearby = findStaggeredTarget() != null,
      frameTick = frameTick,
    )
  }
}
