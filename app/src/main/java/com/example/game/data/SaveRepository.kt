package com.example.game.data

import android.content.Context
import com.example.game.model.Bloodstain
import com.example.game.model.PlayerAttributes
import com.example.game.model.PlayerLoadout
import com.example.game.model.SaveData
import org.json.JSONArray
import org.json.JSONObject

class SaveRepository(context: Context) {

  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun load(): SaveData {
    val raw = prefs.getString(KEY_SAVE, null) ?: return SaveData(hasSave = false)
    return runCatching {
      val o = JSONObject(raw)
      val attrObj = o.getJSONObject("attributes")
      val attrs = PlayerAttributes(
        vitality = attrObj.optInt("vit", 10),
        endurance = attrObj.optInt("end", 10),
        strength = attrObj.optInt("str", 11),
        dexterity = attrObj.optInt("dex", 11),
        engineering = attrObj.optInt("eng", 10),
      )

      val loObj = o.getJSONObject("loadout")
      val rightSlots = jsonArrayToList(loObj.getJSONArray("rightSlots")).ifEmpty {
        listOf("plasma_cutter", "saw_cleaver")
      }
      val leftSlots = jsonArrayToList(loObj.getJSONArray("leftSlots")).ifEmpty {
        listOf("stasis_emitter", "kinesis_buckler")
      }
      val loadout = PlayerLoadout(
        rightSlots = rightSlots,
        leftSlots = leftSlots,
        activeRightIndex = loObj.optInt("activeRightIndex", 0),
        activeLeftIndex = loObj.optInt("activeLeftIndex", 0),
        trickActive = loObj.optBoolean("trickActive", false),
      )

      val upgObj = o.optJSONObject("weaponUpgrades")
      val upgrades = mutableMapOf<String, Int>()
      if (upgObj != null) {
        val keys = upgObj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          upgrades[k] = upgObj.optInt(k, 0)
        }
      }

      val unlockedWeapons = jsonArrayToList(o.optJSONArray("unlockedWeapons")).toSet()
        .ifEmpty { setOf("plasma_cutter", "saw_cleaver", "stasis_emitter", "kinesis_buckler") }

      val unlockedSectors = o.optJSONArray("unlockedSectors")?.let { arr ->
        buildSet {
          for (i in 0 until arr.length()) add(arr.optInt(i, 0))
        }
      } ?: setOf(0)

      val openedCrates = jsonArrayToList(o.optJSONArray("openedCrateKeys")).toSet()
      val defeatedBosses = jsonArrayToList(o.optJSONArray("defeatedBossIds")).toSet()
      val defeatedMiniBosses = jsonArrayToList(o.optJSONArray("defeatedMiniBossIds")).toSet()

      val bloodObj = o.optJSONObject("bloodstain")
      val bloodstain = bloodObj?.let {
        Bloodstain(
          sectorIndex = it.optInt("sectorIndex", 0),
          x = it.optDouble("x", 0.0).toFloat(),
          y = it.optDouble("y", 0.0).toFloat(),
          echoes = it.optInt("echoes", 0),
        )
      }

      SaveData(
        hasSave = true,
        attributes = attrs,
        loadout = loadout,
        weaponUpgrades = upgrades,
        unlockedWeapons = unlockedWeapons,
        echoes = o.optInt("echoes", 180),
        plasmaNodes = o.optInt("plasmaNodes", 2),
        sectorIndex = o.optInt("sectorIndex", 0),
        unlockedSectors = unlockedSectors,
        openedCrateKeys = openedCrates,
        bossDefeated = o.optBoolean("bossDefeated", false),
        defeatedBossIds = defeatedBosses,
        defeatedMiniBossIds = defeatedMiniBosses,
        bloodstain = bloodstain,
        soundEnabled = o.optBoolean("soundEnabled", true),
      )
    }.getOrElse { SaveData(hasSave = false) }
  }

  fun save(data: SaveData) {
    val o = JSONObject()
    o.put(
      "attributes",
      JSONObject().apply {
        put("vit", data.attributes.vitality)
        put("end", data.attributes.endurance)
        put("str", data.attributes.strength)
        put("dex", data.attributes.dexterity)
        put("eng", data.attributes.engineering)
      },
    )
    o.put(
      "loadout",
      JSONObject().apply {
        put("rightSlots", JSONArray(data.loadout.rightSlots))
        put("leftSlots", JSONArray(data.loadout.leftSlots))
        put("activeRightIndex", data.loadout.activeRightIndex)
        put("activeLeftIndex", data.loadout.activeLeftIndex)
        put("trickActive", data.loadout.trickActive)
      },
    )
    o.put(
      "weaponUpgrades",
      JSONObject().apply {
        data.weaponUpgrades.forEach { (k, v) -> put(k, v) }
      },
    )
    o.put("unlockedWeapons", JSONArray(data.unlockedWeapons.toList()))
    o.put("echoes", data.echoes)
    o.put("plasmaNodes", data.plasmaNodes)
    o.put("sectorIndex", data.sectorIndex)
    o.put("unlockedSectors", JSONArray(data.unlockedSectors.toList()))
    o.put("openedCrateKeys", JSONArray(data.openedCrateKeys.toList()))
    o.put("bossDefeated", data.bossDefeated)
    o.put("defeatedBossIds", JSONArray(data.defeatedBossIds.toList()))
    o.put("defeatedMiniBossIds", JSONArray(data.defeatedMiniBossIds.toList()))
    o.put("soundEnabled", data.soundEnabled)
    if (data.bloodstain != null) {
      o.put(
        "bloodstain",
        JSONObject().apply {
          put("sectorIndex", data.bloodstain.sectorIndex)
          put("x", data.bloodstain.x.toDouble())
          put("y", data.bloodstain.y.toDouble())
          put("echoes", data.bloodstain.echoes)
        },
      )
    }
    prefs.edit().putString(KEY_SAVE, o.toString()).apply()
  }

  fun clear() {
    prefs.edit().remove(KEY_SAVE).apply()
  }

  private fun jsonArrayToList(arr: JSONArray?): List<String> {
    if (arr == null) return emptyList()
    return List(arr.length()) { arr.optString(it, "") }.filter { it.isNotEmpty() }
  }

  companion object {
    private const val PREFS_NAME = "necrorig_save_prefs"
    private const val KEY_SAVE = "save_v1"
  }
}
