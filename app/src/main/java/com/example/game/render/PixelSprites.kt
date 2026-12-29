package com.example.game.render

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.game.model.WeaponArchetype

/**
 * Hand-crafted 16-bit Dead Space × Soulsborne pixel-art sprite atlas compiled
 * directly into crisp ImageBitmaps (rendered with FilterQuality.None).
 */
object PixelSprites {

  private val palette = mapOf(
    '.' to Color.TRANSPARENT,
    'k' to 0xFF0A0D10.toInt(), // dark outline
    'd' to 0xFF1E262E.toInt(), // dark gunmetal
    'm' to 0xFF3A4954.toInt(), // mid steel
    'l' to 0xFF697F8E.toInt(), // highlight steel
    'w' to 0xFFDCE6EC.toInt(), // bone white
    'r' to 0xFF6B4226.toInt(), // rig brown/bronze armor
    'R' to 0xFF9E6234.toInt(), // rig lit bronze
    'a' to 0xFFFF8C1A.toInt(), // glowing amber
    'A' to 0xFFFFD066.toInt(), // bright amber core
    'c' to 0xFF2EE5FF.toInt(), // stasis cyan
    'C' to 0xFF117A8B.toInt(), // stasis deep cyan
    'g' to 0xFF42F584.toInt(), // rig green health spine
    'b' to 0xFFB8202E.toInt(), // necromorph flesh crimson
    'B' to 0xFFE83A4A.toInt(), // bright blood
    'f' to 0xFF8C6658.toInt(), // pale mutated skin
    'F' to 0xFFC8A696.toInt(), // bone/pale highlight
    's' to 0xFF534038.toInt(), // dark necrotic flesh
    'y' to 0xFFFFD036.toInt(), // warning yellow
    'o' to 0xFF2B343B.toInt(), // industrial crate dark
  )

  private fun compile(rows: List<String>, mirror: Boolean = false): ImageBitmap {
    val h = rows.size
    val w = rows.first().length
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    for (y in 0 until h) {
      val row = rows[y]
      for (x in 0 until w) {
        val ch = if (mirror) row[w - 1 - x] else row[x]
        val col = palette[ch] ?: Color.TRANSPARENT
        bmp.setPixel(x, y, col)
      }
    }
    return bmp.asImageBitmap()
  }

  val playerIdle: ImageBitmap by lazy {
    compile(
      listOf(
        ".....kkkkkk.....",
        "....krrrrrrk....",
        "...krRAAAAark...",
        "...krkddddkrk...",
        "...krRAAAAark...",
        "...krkddddkrk...",
        "....krrrrrrk....",
        "..kkddmggmddkk..",
        ".krrRdmggmdRrrk.",
        ".krRddmggmddRrk.",
        ".kddkdmCCmdkddk.",
        "..kk.kddddk.kk..",
        ".....kRrrRk.....",
        "....kdrkkrd k...".replace(" ", "."),
        "....kdd..ddk....",
        "....kkk..kkk....",
      ),
    )
  }

  val playerWalk: ImageBitmap by lazy {
    compile(
      listOf(
        ".....kkkkkk.....",
        "....krrrrrrk....",
        "...krRAAAAark...",
        "...krkddddkrk...",
        "...krRAAAAark...",
        "...krkddddkrk...",
        "....krrrrrrk....",
        "..kkddmggmddkk..",
        ".krrRdmggmdRrrk.",
        ".kddkdmggmdkddk.",
        ".....dmCCmd.....",
        ".....kddddk.....",
        "....kRrr.rRk....",
        "...kddk...kdk...",
        "...kkk....kkk...",
        "................",
      ),
    )
  }

  val slasher0: ImageBitmap by lazy {
    compile(
      listOf(
        "k..............k",
        "kF............Fk",
        ".kf...kkkk...fk.",
        "..kf.ksffsk.fk..",
        "...kksfBBfskk...",
        "...kssfaafssk...",
        "....ksfBBfsk....",
        "..kkbssffssbkk..",
        ".kFssbsbbsbssFk.",
        "kF..kssbbssk..Fk",
        "....kssFFssk....",
        ".....ks..sk.....",
        "....ksk..ksk....",
        "...ksk....ksk...",
        "...kk......kk...",
        "................",
      ),
    )
  }

  val slasher1: ImageBitmap by lazy {
    compile(
      listOf(
        "..k..........k..",
        "..kF........Fk..",
        "...kf.kkkk.fk...",
        "....kksffskk....",
        "....ksfBBfsk....",
        "...kssfaafssk...",
        "..kFksfBBfskFk..",
        ".kF.kssffssk.Fk.",
        "....kssbbssk....",
        "....ksbBBbsk....",
        "....kssFFssk....",
        "....ks...ksk....",
        "...ksk....ksk...",
        "...kk......kk...",
        "................",
        "................",
      ),
    )
  }

  val brute: ImageBitmap by lazy {
    compile(
      listOf(
        "....kkkkkkkk....",
        "..kksbBBBBbskk..",
        ".ksffBBBBBBffsk.",
        ".ksFfaakkAaFssk.",
        "kssffssssssffssk",
        "kBssfFssssFfssBk",
        "kBsBBBBssBBBBsBk",
        "kssbssBBBBssbssk",
        "ksFssbBBBBbssFsk",
        ".ksssbBBBBbsssk.",
        "..kssbssssbsssk.",
        "..ksFss..ssFsk..",
        "..ksssk..ksssk..",
        ".ksssk....ksssk.",
        ".kkkkk....kkkkk.",
        "................",
      ),
    )
  }

  val lurker: ImageBitmap by lazy {
    compile(
      listOf(
        "................",
        "................",
        ".....kkkkkk.....",
        "...kkfFFFFfkk...",
        "..kfFfaaaafFfk..",
        ".kfFsfBBBBfsFfk.",
        ".kFssbFFFFbssFk.",
        "kF.ksfssssfsk.Fk",
        "k..kFfsBBsfFk..k",
        "....kskkksk.....",
        "...kFsk..ksFk...",
        "..kFk......kFk..",
        "................",
        "................",
        "................",
        "................",
      ),
    )
  }

  val bossLeviathan: ImageBitmap by lazy {
    compile(
      listOf(
        "..kk........kk..",
        ".kFBk.kkkk.kBFk.",
        "kFBskkBBBBkksBFk",
        "kFssksfAAfskssFk",
        ".kskkBBBBBBkksk.",
        ".ksfBBaAAaBBfsk.",
        "kFssBBAAAAABssFk",
        "kBssbBBBBBBbssBk",
        "kBsssbAAAAbsssBk",
        "kssFssbBBbssFssk",
        ".ksFssbBBbssFsk.",
        ".kssFssFFssFssk.",
        "..kssskkkksssk..",
        "..ksFsk..ksFsk..",
        ".ksFsk....ksFsk.",
        ".kkkk......kkkk.",
      ),
    )
  }

  val bench: ImageBitmap by lazy {
    compile(
      listOf(
        "....kkkkkkkk....",
        "...kCCCCCCCCk...",
        "...kCccCCccCk...",
        "...kCcAAAAcCk...",
        "...kCCCCCCCCk...",
        "kkkkkddddddkkkkk",
        "kllllllllllllllk",
        "kdmdmaAAammdmdmk",
        "kddmdmaAamdmdddk",
        "kddkddddddddkddk",
        "kmmkdykddkydkmmk",
        "kddkddddddddkddk",
        "kddkdkkkkkkdkddk",
        "kddk........kddk",
        "kkkk........kkkk",
        "................",
      ),
    )
  }

  val crateClosed: ImageBitmap by lazy {
    compile(
      listOf(
        "................",
        "..kkkkkkkkkkkk..",
        ".kllmmmmmmmmllk.",
        ".klodyyyyyydolk.",
        ".klodddyydddolk.",
        ".klommmllmmmolk.",
        ".klooddAAddoolk.",
        ".klooddAAddoolk.",
        ".klommmllmmmolk.",
        ".klodddyydddolk.",
        ".klodyyyyyydolk.",
        ".kllooooooooollk",
        "..kkkkkkkkkkkk..",
        "................",
        "................",
        "................",
      ),
    )
  }

  val crateOpened: ImageBitmap by lazy {
    compile(
      listOf(
        "................",
        "................",
        "..kkkkkkkkkkkk..",
        ".kddddddddddddk.",
        ".kdokkkkkkkkdok.",
        ".kdok......kdok.",
        ".klommmllmmmolk.",
        ".kloodd..ddoolk.",
        ".kloodd..ddoolk.",
        ".klommmllmmmolk.",
        ".kddooooooooddk.",
        "..kkkkkkkkkkkk..",
        "................",
        "................",
        "................",
        "................",
      ),
    )
  }

  val markerBeacon: ImageBitmap by lazy {
    compile(
      listOf(
        "......k..k......",
        ".....kA..Ak.....",
        ".....kAk.Ak.....",
        "....kAa..aAk....",
        "....kAak.aAk....",
        "....kAa..aAk....",
        "...kRaa..aaRk...",
        "...kRaA..AaRk...",
        "...kRaa..aaRk...",
        "..kRRaa..aaRRk..",
        "..kRRaA..AaRRk..",
        "..kRRRaaaaRRRk..",
        "...kkRRRRRRkk...",
        "....kdddddk.....",
        "...kddddddddk...",
        "...kkkkkkkkkk...",
      ),
    )
  }

  val weaponIcons: Map<WeaponArchetype, ImageBitmap> by lazy {
    mapOf(
      WeaponArchetype.PLASMA_CUTTER to compile(
        listOf(
          "................",
          "...........kkk..",
          "..........kccCk.",
          ".......kkkAAaCk.",
          "....kkkdllmACk..",
          "...klllddmmkk...",
          "..kldddrrddk....",
          ".kddk.kAAaCk....",
          ".kddk..kcccCk...",
          "..kk....kkk.....",
          "................",
          "................",
        ),
      ),
      WeaponArchetype.SAW_CLEAVER to compile(
        listOf(
          "...........kkk..",
          ".........kklwlk.",
          ".......kklwlmk..",
          ".....kklwlmkmk..",
          "....kklwlmkBmk..",
          "...kllwlmkmk....",
          "..krrdlmkk......",
          ".krrRddk........",
          ".krRrk..........",
          "..kk............",
          "................",
          "................",
        ),
      ),
      WeaponArchetype.KINETIC_BLADE to compile(
        listOf(
          "............kk..",
          "..........klwlk.",
          "........klwAAwk.",
          "......klwAAwlk..",
          "....klwAAwlk....",
          "...kdwAAwlk.....",
          "..krrdwlk.......",
          ".krrRddk........",
          ".kRddk..........",
          "..kk............",
          "................",
          "................",
        ),
      ),
      WeaponArchetype.THERMAL_LANCE to compile(
        listOf(
          ".............kk.",
          "...........kAAk.",
          "..........kAAak.",
          "........kkraark.",
          "......klmrrark..",
          "....klmddkk.....",
          "..klmddk........",
          ".kddk...........",
          ".kk.............",
          "................",
          "................",
          "................",
        ),
      ),
      WeaponArchetype.STASIS_EMITTER to compile(
        listOf(
          "................",
          ".....kkkkkk.....",
          "...kkCCCCCCkk...",
          "..kCCccccccCCk..",
          ".kCCcCwwwwCcCCk.",
          ".kCCcCwccwCcCCk.",
          ".kCCcCwwwwCcCCk.",
          "..kCCccccccCCk..",
          "...kkCCCCCCkk...",
          ".....kkkkkk.....",
          "................",
          "................",
        ),
      ),
      WeaponArchetype.KINESIS_BUCKLER to compile(
        listOf(
          "....kkkkkkkk....",
          "..kkllllllllkk..",
          ".kllCCCCCCCCllk.",
          ".klmCccccccCmlk.",
          ".klmCcwwwwcCmlk.",
          "..kmCccccccCmk..",
          "...kCCCCCCCCk...",
          "....kmmddmmk....",
          ".....kddddk.....",
          "......kkkk......",
          "................",
          "................",
        ),
      ),
      WeaponArchetype.RIVET_PISTOL to compile(
        listOf(
          "................",
          "..kkkkkkkkkk....",
          ".kllmmAAAmmmk...",
          ".kllmmmmmmmlk...",
          "..kkddllmmkkk...",
          "...krrddk.......",
          "..krrRdk........",
          "..krrdk.........",
          "...kkk..........",
          "................",
          "................",
          "................",
        ),
      ),
    )
  }
}
