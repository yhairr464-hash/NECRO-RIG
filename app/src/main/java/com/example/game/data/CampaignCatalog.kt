package com.example.game.data

import com.example.game.model.BossPattern
import com.example.game.model.BossRosterDef
import com.example.game.model.CrateSpawnDef
import com.example.game.model.EnemySpawnDef
import com.example.game.model.EnemyType
import com.example.game.model.LightSource
import com.example.game.model.MiniBossRosterDef
import com.example.game.model.PortalDef
import com.example.game.model.SectorDef
import kotlin.math.roundToInt

/**
 * Campaña completa expandida de NecroRig:
 * - 20 Niveles jugables conectados en 5 Actos
 * - 24 Jefes únicos (1 por nivel en Niveles 1-16; 2 gemelos por nivel en Niveles 17-20)
 * - 30 Mini-Jefes únicos (2 por nivel en Niveles 1-10; 1 por nivel en Niveles 11-20)
 */
object CampaignCatalog {

  private const val TS = 32f

  data class ActTheme(
    val actIndex: Int,
    val name: String,
    val primaryLight: Long,
    val secondaryLight: Long,
    val accentLight: Long,
  )

  val actThemes = listOf(
    ActTheme(0, "ACTO I · CUARENTENA", 0xFFFF8C1A, 0xFF2EE5FF, 0xFFFFB84D),
    ActTheme(1, "ACTO II · REACTOR Y FUNDICIÓN", 0xFFFF5E14, 0xFFFFB84D, 0xFFE0313F),
    ActTheme(2, "ACTO III · CRIOGENIA E HIDROPÓNICOS", 0xFF2EE5FF, 0xFF42F584, 0xFF14B8A6),
    ActTheme(3, "ACTO IV · MANDO Y CASCO EXTERIOR", 0xFFE0313F, 0xFF7B61FF, 0xFFFF8C1A),
    ActTheme(4, "ACTO V · FOSO DEL MARCADOR", 0xFFFF2442, 0xFFFFD036, 0xFFFF6B00),
  )

  // EXACTAMENTE 24 JEFES (Niveles 1-16: 1 jefe; Niveles 17-20: 2 jefes gemelos)
  val bosses: List<BossRosterDef> = listOf(
    BossRosterDef("boss_01", 1, "Cirujano de Quilla", "Verdugo de Triaje", 420, 34, 52f, 550, 2, BossPattern.VOLLEY, 0xFFE0313FL, EnemyType.BOSS_LEVIATHAN, "El jefe de cirugía intentó extirparse la señal del cráneo con sierras láser."),
    BossRosterDef("boss_02", 2, "Morgue-Alfa", "Tejedor de Camillas", 500, 38, 54f, 640, 2, BossPattern.CHARGE, 0xFFFF6B4AL, EnemyType.BRUTE, "Cosechaba cadáveres refrigerados para levantar su propia coraza."),
    BossRosterDef("boss_03", 3, "Válvula Séptica", "Señor del Drenaje", 590, 40, 50f, 720, 2, BossPattern.ACID_STORM, 0xFF42F584L, EnemyType.BOSS_LEVIATHAN, "Incuba esporas ácidas en los conductos de agua del ala médica."),
    BossRosterDef("boss_04", 4, "Sierva de Cuarentena", "Custodia del Sello I", 680, 44, 58f, 840, 3, BossPattern.DUAL_SWEEP, 0xFF2EE5FFL, EnemyType.BOSS_LEVIATHAN, "Su voz sigue repitiendo el aviso de evacuación en frecuencias letales."),
    BossRosterDef("boss_05", 5, "Prensa Carnicera", "Coloso de Ensamblaje", 770, 48, 48f, 940, 2, BossPattern.CHARGE, 0xFFFF8C1AL, EnemyType.BRUTE, "Soldado a una grúa hidráulica; cada embestida sacude la cubierta."),
    BossRosterDef("boss_06", 6, "Horno de Escoria", "Fuego de Fundición", 860, 50, 52f, 1050, 2, BossPattern.NOVA, 0xFFFF5E14L, EnemyType.BOSS_LEVIATHAN, "Su pecho contiene un crisol abierto alimentado por grasa y titanio."),
    BossRosterDef("boss_07", 7, "Centinela de Turbina", "Ojo del Reactor", 950, 54, 56f, 1180, 3, BossPattern.VOLLEY, 0xFFFFD036L, EnemyType.BOSS_LEVIATHAN, "Flota entre bobinas magnéticas disparando arcos de energía."),
    BossRosterDef("boss_08", 8, "Titán de Gravedad", "Custodio del Sello II", 1080, 58, 50f, 1340, 3, BossPattern.NOVA, 0xFFFF3D00L, EnemyType.BRUTE, "Manipula el lastre del casco para aplastar intrusos contra la rejilla."),
    BossRosterDef("boss_09", 9, "Botánico Pálido", "Raíz de Sangre", 1180, 60, 54f, 1480, 3, BossPattern.ACID_STORM, 0xFF56F56FL, EnemyType.BOSS_LEVIATHAN, "Alimentó los cultivos hidropónicos con biomasa hasta crear una colmena."),
    BossRosterDef("boss_10", 10, "Crio-Espectro", "Escarcha Quebrada", 1290, 64, 60f, 1620, 3, BossPattern.DUAL_SWEEP, 0xFF2EE5FFL, EnemyType.BOSS_LEVIATHAN, "Congela sus propias cuchillas para cortar acero térmico sin mellarse."),
    BossRosterDef("boss_11", 11, "Enjambre Madre", "Nido Criogénico", 1420, 66, 52f, 1790, 3, BossPattern.NOVA, 0xFF14D9B8L, EnemyType.BOSS_LEVIATHAN, "Parida en un tanque de hibernación roto; exuda vapor corrosivo."),
    BossRosterDef("boss_12", 12, "Reina Micelio", "Custodia del Sello III", 1560, 70, 56f, 1980, 4, BossPattern.ACID_STORM, 0xFF7BFF4AL, EnemyType.BOSS_LEVIATHAN, "Unió toda la biosfera artificial bajo un solo latido palpitante."),
    BossRosterDef("boss_13", 13, "Almirante Vacío", "Sombra de Mando", 1710, 74, 58f, 2180, 3, BossPattern.VOLLEY, 0xFF9C7AFFL, EnemyType.BOSS_LEVIATHAN, "Aún aferra la llave maestra del puente en su brazo transformado."),
    BossRosterDef("boss_14", 14, "Coro de Antena", "Transmisor Óseo", 1870, 78, 56f, 2400, 3, BossPattern.DUAL_SWEEP, 0xFFE0313FL, EnemyType.BOSS_LEVIATHAN, "Amplifica la señal del Marcador hacia las colonias exteriores."),
    BossRosterDef("boss_15", 15, "Caballero de Casco", "Guardia de Vacío", 2040, 82, 54f, 2650, 4, BossPattern.CHARGE, 0xFF5CE1E6L, EnemyType.BRUTE, "Forjado con placas EVA selladas y una pica gravitacional."),
    BossRosterDef("boss_16", 16, "Espectro del Puente", "Custodio del Sello IV", 2240, 86, 62f, 2950, 4, BossPattern.NOVA, 0xFFFF4D6DL, EnemyType.BOSS_LEVIATHAN, "El reflejo distorsionado del capitán Navarro frente al cristal blindado."),
    // Niveles 17–20: JEFES GEMELOS (2 por nivel = 8 jefes)
    BossRosterDef("boss_17a", 17, "Heraldo Carmesí", "Gemelo de la Lanza", 1680, 84, 62f, 2100, 3, BossPattern.CHARGE, 0xFFFF2442L, EnemyType.BRUTE, "Ataca sin tregua mientras su hermano teje anillos de energía."),
    BossRosterDef("boss_17b", 17, "Oráculo Carmesí", "Gemelo del Eco", 1580, 80, 56f, 2100, 3, BossPattern.VOLLEY, 0xFFFFB84DL, EnemyType.BOSS_LEVIATHAN, "Canta versos en el idioma imposible de los obeliscos."),
    BossRosterDef("boss_18a", 18, "Mandíbula de Hierro", "Devorador Izquierdo", 1860, 88, 58f, 2450, 3, BossPattern.DUAL_SWEEP, 0xFFFF6B00L, EnemyType.BOSS_LEVIATHAN, "Parte el piso del santuario con descargas cruzadas."),
    BossRosterDef("boss_18b", 18, "Garra de Obsidiana", "Devorador Derecho", 1860, 88, 60f, 2450, 3, BossPattern.ACID_STORM, 0xFFB042FFL, EnemyType.BOSS_LEVIATHAN, "Riega bilis radiactiva mientras protege a su par."),
    BossRosterDef("boss_19a", 19, "Sacerdote de Ceniza", "Custodio Alfa", 2100, 92, 58f, 2850, 4, BossPattern.NOVA, 0xFFFFD036L, EnemyType.BOSS_LEVIATHAN, "Uno de los dos últimos pilares que sostienen la Convergencia."),
    BossRosterDef("boss_19b", 19, "Verdugo de Ceniza", "Custodio Omega", 2180, 95, 62f, 2850, 4, BossPattern.CHARGE, 0xFFE0313FL, EnemyType.BRUTE, "Embiste con la furia de cien ingenieros perdidos."),
    BossRosterDef("boss_20a", 20, "Leviatán Necro-Alfa", "Cuerpo del Marcador", 2850, 102, 58f, 4200, 5, BossPattern.NOVA, 0xFFE0313FL, EnemyType.BOSS_LEVIATHAN, "La colosal encarnación física del obelisco en la quilla rota."),
    BossRosterDef("boss_20b", 20, "Voluntad de Ω-07", "Alma del Obelisco", 2650, 98, 64f, 4500, 5, BossPattern.DUAL_SWEEP, 0xFFFFD036L, EnemyType.BOSS_LEVIATHAN, "El eco primordial que condenó al USG Helios-9. Purga su núcleo."),
  )

  // EXACTAMENTE 30 MINI-JEFES (Niveles 1-10: 2 mini-jefes; Niveles 11-20: 1 mini-jefe)
  val miniBosses: List<MiniBossRosterDef> = listOf(
    // Nivel 1–10 (2 cada uno = 20)
    MiniBossRosterDef("mb_01a", 1, "Enfermero Desgarrado", 190, 24, 62f, 180, 0xFFE85D68L, EnemyType.SLASHER, "Primer mutante armado con bisturí óseo."),
    MiniBossRosterDef("mb_01b", 1, "Celador de Triaje", 240, 28, 50f, 210, 0xFFD9822BL, EnemyType.BRUTE, "Bloquea el acceso a las cajas médicas."),
    MiniBossRosterDef("mb_02a", 2, "Perro de Morgue", 220, 26, 66f, 220, 0xFF7BE8A1L, EnemyType.LURKER, "Escupe fluidos de embalsamamiento."),
    MiniBossRosterDef("mb_02b", 2, "Portador de Sutura", 270, 30, 54f, 245, 0xFFE05263L, EnemyType.SLASHER, "Rápido en pasillos estrechos."),
    MiniBossRosterDef("mb_03a", 3, "Vigilante de Drenaje", 280, 32, 56f, 265, 0xFF42F584L, EnemyType.LURKER, "Se oculta junto a las rejillas."),
    MiniBossRosterDef("mb_03b", 3, "Mole de Cuarentena", 340, 35, 48f, 290, 0xFFC94A4AL, EnemyType.BRUTE, "Gran postura; usa parry de estasis."),
    MiniBossRosterDef("mb_04a", 4, "Sombra de Esclusa", 310, 34, 64f, 305, 0xFF2EE5FFL, EnemyType.SLASHER, "Salta desde la oscuridad del sector."),
    MiniBossRosterDef("mb_04b", 4, "Guardia Biológico", 380, 38, 52f, 330, 0xFF7CC6FEL, EnemyType.BRUTE, "Antes de la puerta hacia Ingeniería."),
    MiniBossRosterDef("mb_05a", 5, "Soldador Loco", 360, 39, 60f, 350, 0xFFFF8C1AL, EnemyType.SLASHER, "Aún blande un soplete ardiente."),
    MiniBossRosterDef("mb_05b", 5, "Chasis Reanimado", 440, 42, 48f, 385, 0xFFFFB84DL, EnemyType.BRUTE, "Recubierto de acero de mantenimiento."),
    MiniBossRosterDef("mb_06a", 6, "Escoria Viviente", 390, 41, 58f, 405, 0xFFFF5E14L, EnemyType.LURKER, "Dispara gotas térmicas corrosivas."),
    MiniBossRosterDef("mb_06b", 6, "Martillo de Caldera", 480, 46, 50f, 440, 0xFFE04824L, EnemyType.BRUTE, "Golpe lento pero devastador."),
    MiniBossRosterDef("mb_07a", 7, "Bobina Errante", 420, 44, 64f, 460, 0xFFFFD036L, EnemyType.LURKER, "Genera chispas al desplazarse."),
    MiniBossRosterDef("mb_07b", 7, "Torre del Reactor", 520, 48, 48f, 495, 0xFFFF9E1BL, EnemyType.BRUTE, "Defiende el núcleo secundario."),
    MiniBossRosterDef("mb_08a", 8, "Aplastador de Lastre", 560, 50, 50f, 520, 0xFFE0313FL, EnemyType.BRUTE, "Mutado bajo presión gravitacional."),
    MiniBossRosterDef("mb_08b", 8, "Hoja de Mantención", 460, 48, 66f, 510, 0xFFFFAA33L, EnemyType.SLASHER, "Corta rápido y retrocede."),
    MiniBossRosterDef("mb_09a", 9, "Zángano de Espora", 470, 48, 60f, 540, 0xFF56F56FL, EnemyType.LURKER, "Niebla venenosa constante."),
    MiniBossRosterDef("mb_09b", 9, "Podador Óseo", 530, 52, 64f, 560, 0xFF8CFF42L, EnemyType.SLASHER, "Cuchillas largas como guadañas."),
    MiniBossRosterDef("mb_10a", 10, "Centinela de Escarcha", 580, 54, 62f, 590, 0xFF2EE5FFL, EnemyType.SLASHER, "Resistente a daño superficial."),
    MiniBossRosterDef("mb_10b", 10, "Bestia Glacial", 660, 56, 52f, 620, 0xFF58B9FFL, EnemyType.BRUTE, "Bloquea la cámara criogénica."),
    // Nivel 11–20 (1 cada uno = 10) -> 20 + 10 = 30 MINI-JEFES EXACTOS
    MiniBossRosterDef("mb_11", 11, "Larva Suprema", 690, 58, 60f, 680, 0xFF14D9B8L, EnemyType.LURKER, "Incuba proyectiles tóxicos rápidos."),
    MiniBossRosterDef("mb_12", 12, "Guardián del Micelio", 780, 62, 54f, 750, 0xFF7BFF4AL, EnemyType.BRUTE, "Coraza tejida de raíces carmesí."),
    MiniBossRosterDef("mb_13", 13, "Oficial Espectral", 760, 64, 66f, 820, 0xFF9C7AFFL, EnemyType.SLASHER, "Maestro del combate cuerpo a cuerpo."),
    MiniBossRosterDef("mb_14", 14, "Repique de Antena", 810, 66, 62f, 880, 0xFFE0313FL, EnemyType.LURKER, "Emite ráfagas resonantes constantes."),
    MiniBossRosterDef("mb_15", 15, "Alabardero EVA", 920, 70, 56f, 960, 0xFF5CE1E6L, EnemyType.BRUTE, "Armadura presurizada intacta."),
    MiniBossRosterDef("mb_16", 16, "Sombra del Capitán", 950, 74, 68f, 1050, 0xFFFF4D6DL, EnemyType.SLASHER, "Reflejo veloz del puente de mando."),
    MiniBossRosterDef("mb_17", 17, "Acólito de la Lanza", 1040, 76, 66f, 1140, 0xFFFF2442L, EnemyType.SLASHER, "Abre paso al dúo carmesí."),
    MiniBossRosterDef("mb_18", 18, "Gólem de Obsidiana", 1180, 80, 54f, 1260, 0xFFB042FFL, EnemyType.BRUTE, "Piedra negra tallada con runas."),
    MiniBossRosterDef("mb_19", 19, "Inquisidor de Ceniza", 1250, 84, 64f, 1390, 0xFFFFD036L, EnemyType.LURKER, "Fuego y estasis en cada ráfaga."),
    MiniBossRosterDef("mb_20", 20, "Vanguardia de Ω-07", 1420, 88, 66f, 1600, 0xFFFF3860L, EnemyType.BRUTE, "Último guardián antes del juicio final."),
  )

  private val levelNames: List<Pair<String, String>> = listOf(
    "CUBIERTA MÉDICA I" to "ALA DE CUARENTENA",
    "MORGUE CENTRAL" to "DEPÓSITO CRÍO-MÉDICO",
    "DRENAJES SÉPTICOS" to "CONDUCCIÓN BIOLÓGICA",
    "ESCLUSA DE CUARENTENA" to "SELLO I · ACCESO A INGENIERÍA",
    "TALLER DE ENSAMBLAJE" to "FORJA INDUSTRIAL",
    "FUNDICIÓN DE PLASMA" to "CRISOL DE ESCORIA",
    "SALA DE TURBINAS" to "GENERADORES PRIMARIOS",
    "NÚCLEO DE GRAVEDAD" to "SELLO II · CÁMARA DE LASTRE",
    "HIDROPÓNICOS ESTE" to "CULTIVO CONTAMINADO",
    "ALA CRIOGÉNICA" to "TANQUES DE HIBERNACIÓN",
    "GALERÍA DEL ENJAMBRE" to "NIDO SUBTERRÁNEO",
    "CÚPULA BOTÁNICA" to "SELLO III · REINA MICELIO",
    "CUBIERTA DE MANDO" to "OFICINAS DEL ALMIRANTE",
    "TORRE DE ANTENAS" to "AMPLIFICADOR DEL CORO",
    "CASCO EXTERIOR" to "PASARELA AL VACÍO",
    "PUENTE PRINCIPAL" to "SELLO IV · CAPITÁN NAVARRO",
    "VESTÍBULO CARMESÍ" to "GUARDIANES GEMELOS I",
    "ALTAR DE OBSIDIANA" to "GUARDIANES GEMELOS II",
    "NAVE DE CENIZA" to "GUARDIANES GEMELOS III",
    "CÁMARA DEL MARCADOR" to "SANTUARIO FINAL · Ω-07",
  )

  // Weapon unlock placements across campaign progression
  private val weaponRewardsBySector = mapOf(
    0 to "rivet_pistol",
    2 to "kinetic_blade",
    4 to "thermal_lance",
  )

  val sectors: List<SectorDef> by lazy {
    (0 until 20).map { idx ->
      val level = idx + 1
      val actIdx = idx / 4
      val theme = actThemes[actIdx]
      val (name, sub) = levelNames[idx]
      val levelBosses = bosses.filter { it.level == level }
      val levelMiniBosses = miniBosses.filter { it.level == level }

      val width = 26
      val height = 18
      val tiles = buildArenaTiles(width, height, variant = idx % 4)

      val portals = buildList {
        if (idx > 0) {
          add(PortalDef(0, 8, idx - 1, width - 3, 8, "NV.${level - 1}"))
          add(PortalDef(0, 9, idx - 1, width - 3, 9, "NV.${level - 1}"))
        }
        if (idx < 19) {
          add(PortalDef(width - 1, 8, idx + 1, 2, 8, "NV.${level + 1}"))
          add(PortalDef(width - 1, 9, idx + 1, 2, 9, "NV.${level + 1}"))
        }
      }

      val enemies = buildList {
        // Regular patrol enemies (scaled slightly with act)
        add(EnemySpawnDef(EnemyType.SLASHER, 8, 4))
        add(EnemySpawnDef(EnemyType.LURKER, 9, 13))
        if (actIdx >= 1) add(EnemySpawnDef(EnemyType.SLASHER, 13, 3))
        if (actIdx >= 2) add(EnemySpawnDef(EnemyType.BRUTE, 13, 14))

        // Mini-boss spawns (exact roster!)
        levelMiniBosses.forEachIndexed { mi, mb ->
          val mx = if (levelMiniBosses.size == 2) (if (mi == 0) 11 else 16) else 13
          val my = if (levelMiniBosses.size == 2) (if (mi == 0) 6 else 12) else 9
          add(
            EnemySpawnDef(
              type = mb.type,
              tileX = mx,
              tileY = my,
              rosterId = mb.id,
              customName = mb.name,
              customTitle = "MINI-JEFE · NV.$level",
              customHp = mb.maxHp,
              customDamage = mb.damage,
              customSpeed = mb.speed,
              customEchoes = mb.echoReward,
              isMiniBoss = true,
              tintArgb = mb.tintArgb,
              visualScale = 1.24f,
            ),
          )
        }

        // Boss spawns (exact roster! 1 for levels 1-16, 2 twins for levels 17-20)
        levelBosses.forEachIndexed { bi, b ->
          val bx = 21
          val by = if (levelBosses.size == 2) (if (bi == 0) 6 else 12) else 9
          add(
            EnemySpawnDef(
              type = b.type,
              tileX = bx,
              tileY = by,
              rosterId = b.id,
              customName = b.name.uppercase(),
              customTitle = b.title,
              customHp = b.maxHp,
              customDamage = b.damage,
              customSpeed = b.speed,
              customEchoes = b.echoReward,
              isBoss = true,
              tintArgb = b.tintArgb,
              bossPattern = b.pattern,
              nodeDrop = b.nodeDrop,
              visualScale = if (levelBosses.size == 2) 1.05f else 1.15f,
            ),
          )
        }
      }

      val crates = listOf(
        CrateSpawnDef(
          tileX = 6,
          tileY = 15,
          nodes = 1 + (actIdx / 2),
          echoes = 100 + level * 25,
          weaponId = weaponRewardsBySector[idx],
        ),
        CrateSpawnDef(
          tileX = 18,
          tileY = 2,
          nodes = 1 + (if (level % 3 == 0) 1 else 0),
          echoes = 140 + level * 35,
        ),
      )

      val lights = listOf(
        LightSource(3.5f * TS, 3.5f * TS, 155f, 0xFF2EE5FF, 0f),
        LightSource(10.5f * TS, 8.5f * TS, 165f, theme.primaryLight, 4.4f + (idx % 3)),
        LightSource(16.5f * TS, 4.5f * TS, 145f, theme.secondaryLight, 6.1f),
        LightSource(21.5f * TS, 9.0f * TS, 195f, theme.accentLight, 3.2f),
        LightSource(14.5f * TS, 14.5f * TS, 140f, theme.secondaryLight, 2.8f),
      )

      SectorDef(
        index = idx,
        name = "NV.$level · $name",
        subtitle = "${theme.name} · $sub",
        actIndex = actIdx,
        actName = theme.name,
        width = width,
        height = height,
        tiles = tiles,
        benchTile = 3 to 3,
        startTile = 2 to 8,
        portals = portals,
        enemies = enemies,
        crates = crates,
        lights = lights,
        bossIds = levelBosses.map { it.id },
        miniBossIds = levelMiniBosses.map { it.id },
      )
    }
  }

  private fun buildArenaTiles(w: Int, h: Int, variant: Int): List<String> {
    val grid = Array(h) { y -> CharArray(w) { x -> if (y == 0 || y == h - 1 || x == 0 || x == w - 1) '#' else '.' } }

    // Decorative floor grates & hazard stripes
    for (x in 2 until w - 2) {
      if (x % 4 == 0) {
        grid[2][x] = 'g'
        grid[h - 3][x] = 'g'
      }
      if (x == 12 || x == 13) {
        for (y in 2 until h - 2) grid[y][x] = 'g'
      }
    }
    grid[8][6] = '='; grid[9][6] = '='
    grid[8][17] = '='; grid[9][17] = '='

    // Tactical cover pillars (guaranteed clear horizontal lane at rows 7-10 & bench room at 1..5,1..5)
    when (variant) {
      0 -> {
        placePillar(grid, 9, 5)
        placePillar(grid, 9, 12)
        placePillar(grid, 16, 4)
        placePillar(grid, 16, 13)
      }
      1 -> {
        placePillar(grid, 7, 11)
        placePillar(grid, 11, 4)
        placePillar(grid, 15, 11)
        placePillar(grid, 19, 4)
      }
      2 -> {
        placePillar(grid, 10, 3)
        placePillar(grid, 10, 13)
        placePillar(grid, 15, 3)
        placePillar(grid, 15, 13)
        grid[6][19] = '='; grid[11][19] = '='
      }
      else -> {
        placePillar(grid, 8, 5)
        placePillar(grid, 8, 12)
        placePillar(grid, 14, 5)
        placePillar(grid, 14, 12)
        placePillar(grid, 19, 4)
        placePillar(grid, 19, 13)
      }
    }

    // Bench & portal floor markers
    grid[3][3] = 'B'
    grid[8][0] = 'P'; grid[9][0] = 'P'
    grid[8][w - 1] = 'D'; grid[9][w - 1] = 'D'

    // Clean safe entry tiles
    grid[8][1] = '.'; grid[9][1] = '.'
    grid[8][2] = '.'; grid[9][2] = '.'
    grid[8][w - 2] = '.'; grid[9][w - 2] = '.'
    grid[8][w - 3] = '.'; grid[9][w - 3] = '.'

    return grid.map { String(it) }
  }

  private fun placePillar(grid: Array<CharArray>, x: Int, y: Int) {
    if (y in 2 until grid.size - 2 && x in 6 until grid[0].size - 4) {
      grid[y][x] = '#'
      grid[y][x + 1] = '#'
    }
  }

  fun bossScalingHp(baseHp: Int, level: Int): Int = (baseHp * (1f + level * 0.02f)).roundToInt()
}
