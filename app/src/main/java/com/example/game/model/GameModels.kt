package com.example.game.model

enum class ScaleGrade(val label: String, val factor: Float) {
  S("S", 1.15f),
  A("A", 0.90f),
  B("B", 0.68f),
  C("C", 0.48f),
  D("D", 0.28f),
  NONE("-", 0.0f),
}

enum class WeaponHand {
  RIGHT,
  LEFT,
}

enum class WeaponArchetype {
  PLASMA_CUTTER,
  SAW_CLEAVER,
  KINETIC_BLADE,
  THERMAL_LANCE,
  STASIS_EMITTER,
  KINESIS_BUCKLER,
  RIVET_PISTOL,
}

enum class DamageType {
  FISICO,
  PLASMA,
  TERMICO,
  ESTASIS,
}

enum class RollTier(
  val label: String,
  val speedMul: Float,
  val iFrameSec: Float,
  val staminaCost: Float,
  val recoverySec: Float,
) {
  LIGHT("LIGERA", 1.28f, 0.36f, 18f, 0.08f),
  MEDIUM("MEDIA", 1.0f, 0.27f, 25f, 0.16f),
  HEAVY("PESADA", 0.72f, 0.18f, 36f, 0.30f),
}

data class WeaponDef(
  val id: String,
  val name: String,
  val shortName: String,
  val hand: WeaponHand,
  val archetype: WeaponArchetype,
  val damageType: DamageType,
  val baseDamage: Int,
  val heavyMultiplier: Float,
  val poiseDamage: Int,
  val weight: Float,
  val staminaCost: Float,
  val range: Float,
  val arcDeg: Float,
  val attackCooldown: Float,
  val isRanged: Boolean,
  val trickName: String,
  val trickSummary: String,
  val trickRangeBonus: Float,
  val trickDamageMul: Float,
  val trickCooldownMul: Float,
  val strScale: ScaleGrade,
  val dexScale: ScaleGrade,
  val engScale: ScaleGrade,
  val reqStr: Int,
  val reqDex: Int,
  val reqEng: Int,
  val lore: String,
)

data class PlayerAttributes(
  val vitality: Int = 10,
  val endurance: Int = 10,
  val strength: Int = 11,
  val dexterity: Int = 11,
  val engineering: Int = 10,
) {
  val totalLevel: Int get() = (vitality + endurance + strength + dexterity + engineering) - 42
  val maxHp: Int get() = 85 + vitality * 14
  val maxStamina: Float get() = 70f + endurance * 6.5f
  val maxEquipLoad: Float get() = 22f + endurance * 2.2f
}

data class PlayerLoadout(
  val rightSlots: List<String> = listOf("plasma_cutter", "saw_cleaver"),
  val leftSlots: List<String> = listOf("stasis_emitter", "kinesis_buckler"),
  val activeRightIndex: Int = 0,
  val activeLeftIndex: Int = 0,
  val trickActive: Boolean = false,
) {
  val activeRightId: String get() = rightSlots[activeRightIndex.coerceIn(0, rightSlots.lastIndex)]
  val activeLeftId: String get() = leftSlots[activeLeftIndex.coerceIn(0, leftSlots.lastIndex)]
}

enum class EnemyType {
  SLASHER,
  BRUTE,
  LURKER,
  BOSS_LEVIATHAN,
}

enum class EnemyAiState {
  IDLE,
  CHASE,
  WINDUP,
  ATTACK,
  RECOVER,
  STAGGERED, // Open for Bloodborne-style visceral critical!
  DEAD,
}

enum class BossPattern {
  VOLLEY,
  CHARGE,
  NOVA,
  ACID_STORM,
  DUAL_SWEEP,
}

data class BossRosterDef(
  val id: String,
  val level: Int,
  val name: String,
  val title: String,
  val maxHp: Int,
  val damage: Int,
  val speed: Float,
  val echoReward: Int,
  val nodeDrop: Int,
  val pattern: BossPattern,
  val tintArgb: Long,
  val type: EnemyType,
  val lore: String,
)

data class MiniBossRosterDef(
  val id: String,
  val level: Int,
  val name: String,
  val maxHp: Int,
  val damage: Int,
  val speed: Float,
  val echoReward: Int,
  val tintArgb: Long,
  val type: EnemyType,
  val lore: String,
)

data class LoreChapter(
  val actIndex: Int,
  val title: String,
  val levelsRange: String,
  val summary: String,
)

data class LoreLog(
  val id: String,
  val code: String,
  val title: String,
  val author: String,
  val unlockLevel: Int,
  val body: String,
)

data class BossBarInfo(
  val rosterId: String,
  val name: String,
  val subtitle: String,
  val hp: Int,
  val maxHp: Int,
  val tintArgb: Long,
)

data class EnemyEntity(
  val id: Int,
  val type: EnemyType,
  val name: String,
  val x: Float,
  val y: Float,
  val spawnX: Float,
  val spawnY: Float,
  val radius: Float,
  val maxHp: Int,
  val hp: Int,
  val damage: Int,
  val speed: Float,
  val echoReward: Int,
  val facingX: Float = -1f,
  val facingY: Float = 0f,
  val state: EnemyAiState = EnemyAiState.IDLE,
  val stateTimer: Float = 0f,
  val attackCooldown: Float = 0f,
  val stasisTimer: Float = 0f,
  val hitFlash: Float = 0f,
  val animTime: Float = 0f,
  val burnTimer: Float = 0f,
  val burnTick: Float = 0f,
  val isBoss: Boolean = false,
  val isMiniBoss: Boolean = false,
  val phase: Int = 1,
  val rosterId: String = "",
  val title: String = "",
  val tintArgb: Long? = null,
  val bossPattern: BossPattern = BossPattern.VOLLEY,
  val nodeDrop: Int = 1,
  val visualScale: Float = 1f,
)

data class Projectile(
  val id: Int,
  val fromPlayer: Boolean,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float,
  val damage: Int,
  val poiseDamage: Int,
  val kind: ProjectileKind,
  val life: Float,
  val horizontalBeam: Boolean = true,
)

enum class ProjectileKind {
  PLASMA_BOLT,
  STASIS_WAVE,
  RIVET_SHOT,
  THERMAL_BURST,
  ACID_SPIT,
  MARKER_ORB,
}

data class Particle(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val colorArgb: Long,
  val size: Float,
  val life: Float,
  val maxLife: Float,
)

data class Decal(
  val x: Float,
  val y: Float,
  val radius: Float,
  val isOil: Boolean,
)

data class FloatingText(
  val id: Int,
  val x: Float,
  val y: Float,
  val text: String,
  val colorArgb: Long,
  val life: Float,
  val maxLife: Float,
  val isCritical: Boolean = false,
)

data class SupplyCrate(
  val id: Int,
  val x: Float,
  val y: Float,
  val opened: Boolean = false,
  val rewardNodes: Int = 0,
  val rewardEchoes: Int = 0,
  val rewardWeaponId: String? = null,
)

data class Bloodstain(
  val sectorIndex: Int,
  val x: Float,
  val y: Float,
  val echoes: Int,
)

data class LightSource(
  val x: Float,
  val y: Float,
  val radius: Float,
  val colorArgb: Long,
  val flickerSpeed: Float = 0f,
)

enum class TileType {
  FLOOR,
  GRATE,
  WALL,
  HAZARD_LINE,
  DOOR_PORTAL,
}

data class PortalDef(
  val tileX: Int,
  val tileY: Int,
  val targetSector: Int,
  val spawnTileX: Int,
  val spawnTileY: Int,
  val label: String,
)

data class EnemySpawnDef(
  val type: EnemyType,
  val tileX: Int,
  val tileY: Int,
  val rosterId: String = "",
  val customName: String? = null,
  val customTitle: String = "",
  val customHp: Int? = null,
  val customDamage: Int? = null,
  val customSpeed: Float? = null,
  val customEchoes: Int? = null,
  val isBoss: Boolean = false,
  val isMiniBoss: Boolean = false,
  val tintArgb: Long? = null,
  val bossPattern: BossPattern = BossPattern.VOLLEY,
  val nodeDrop: Int = 1,
  val visualScale: Float = 1f,
)

data class CrateSpawnDef(
  val tileX: Int,
  val tileY: Int,
  val nodes: Int = 0,
  val echoes: Int = 0,
  val weaponId: String? = null,
)

data class SectorDef(
  val index: Int,
  val name: String,
  val subtitle: String,
  val actIndex: Int = 0,
  val actName: String = "ACTO I",
  val width: Int,
  val height: Int,
  val tiles: List<String>,
  val benchTile: Pair<Int, Int>,
  val startTile: Pair<Int, Int>,
  val portals: List<PortalDef>,
  val enemies: List<EnemySpawnDef>,
  val crates: List<CrateSpawnDef>,
  val lights: List<LightSource>,
  val bossIds: List<String> = emptyList(),
  val miniBossIds: List<String> = emptyList(),
)

enum class GameBannerType {
  NONE,
  YOU_DIED,
  ECHOES_RECOVERED,
  BOSS_SLAIN,
  PARRY_TRIGGERED,
  VISCERAL_HIT,
  ITEM_FOUND,
  SECTOR_ENTER,
}

data class BannerState(
  val type: GameBannerType = GameBannerType.NONE,
  val title: String = "",
  val subtitle: String = "",
  val timer: Float = 0f,
)

enum class ActiveScreen {
  TITLE,
  GAME,
  ARMORY,
  BENCH,
  CODEX,
}

data class SaveData(
  val hasSave: Boolean = false,
  val attributes: PlayerAttributes = PlayerAttributes(),
  val loadout: PlayerLoadout = PlayerLoadout(),
  val weaponUpgrades: Map<String, Int> = emptyMap(),
  val unlockedWeapons: Set<String> = setOf("plasma_cutter", "saw_cleaver", "stasis_emitter", "kinesis_buckler"),
  val echoes: Int = 180,
  val plasmaNodes: Int = 2,
  val sectorIndex: Int = 0,
  val unlockedSectors: Set<Int> = setOf(0),
  val openedCrateKeys: Set<String> = emptySet(),
  val bossDefeated: Boolean = false,
  val defeatedBossIds: Set<String> = emptySet(),
  val defeatedMiniBossIds: Set<String> = emptySet(),
  val bloodstain: Bloodstain? = null,
  val soundEnabled: Boolean = true,
)

data class InteractionPrompt(
  val text: String,
  val kind: InteractionKind,
)

enum class InteractionKind {
  BENCH,
  CRATE,
  PORTAL,
  BLOODSTAIN,
}

data class PlayerSnapshot(
  val x: Float,
  val y: Float,
  val facingX: Float,
  val facingY: Float,
  val hp: Int,
  val maxHp: Int,
  val stamina: Float,
  val maxStamina: Float,
  val stasisCharges: Int,
  val maxStasisCharges: Int,
  val stasisRecharge: Float,
  val medGels: Int,
  val maxMedGels: Int,
  val isRolling: Boolean,
  val isBlocking: Boolean,
  val isAttacking: Boolean,
  val attackProgress: Float,
  val attackHeavy: Boolean,
  val trickSlash: Boolean,
  val hitFlash: Float,
  val animTime: Float,
  val dead: Boolean,
)

data class GameHudSnapshot(
  val sectorIndex: Int = 0,
  val sectorName: String = "CUBIERTA MÉDICA",
  val sectorSubtitle: String = "SECTOR 01",
  val level: Int = 1,
  val echoes: Int = 180,
  val plasmaNodes: Int = 2,
  val attributes: PlayerAttributes = PlayerAttributes(),
  val loadout: PlayerLoadout = PlayerLoadout(),
  val weaponUpgrades: Map<String, Int> = emptyMap(),
  val unlockedWeapons: Set<String> = setOf("plasma_cutter", "saw_cleaver", "stasis_emitter", "kinesis_buckler"),
  val unlockedSectors: Set<Int> = setOf(0),
  val equipWeight: Float = 0f,
  val maxEquipLoad: Float = 44f,
  val rollTier: RollTier = RollTier.MEDIUM,
  val player: PlayerSnapshot = PlayerSnapshot(
    x = 0f, y = 0f, facingX = 1f, facingY = 0f,
    hp = 225, maxHp = 225, stamina = 135f, maxStamina = 135f,
    stasisCharges = 3, maxStasisCharges = 3, stasisRecharge = 0f,
    medGels = 4, maxMedGels = 4,
    isRolling = false, isBlocking = false, isAttacking = false,
    attackProgress = 0f, attackHeavy = false, trickSlash = false,
    hitFlash = 0f, animTime = 0f, dead = false,
  ),
  val bossName: String? = null,
  val bossHp: Int = 0,
  val bossMaxHp: Int = 1,
  val bossDefeated: Boolean = false,
  val activeBosses: List<BossBarInfo> = emptyList(),
  val activeMiniBoss: BossBarInfo? = null,
  val defeatedBossIds: Set<String> = emptySet(),
  val defeatedMiniBossIds: Set<String> = emptySet(),
  val nearbyPrompt: InteractionPrompt? = null,
  val banner: BannerState = BannerState(),
  val soundEnabled: Boolean = true,
  val hasStaggeredEnemyNearby: Boolean = false,
  val frameTick: Long = 0L,
)
