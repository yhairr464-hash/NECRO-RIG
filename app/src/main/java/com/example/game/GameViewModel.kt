package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.game.audio.RetroSfx
import com.example.game.data.SaveRepository
import com.example.game.engine.GameEngine
import com.example.game.model.ActiveScreen
import com.example.game.model.GameHudSnapshot
import com.example.game.model.InteractionKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {

  private val saveRepo = SaveRepository(application.applicationContext)
  private val sfx = RetroSfx()
  val engine = GameEngine(sfx = sfx, onSaveRequested = { saveRepo.save(it) })

  private val _hasSave = MutableStateFlow(false)
  val hasSave: StateFlow<Boolean> = _hasSave.asStateFlow()

  private val _activeScreen = MutableStateFlow(ActiveScreen.TITLE)
  val activeScreen: StateFlow<ActiveScreen> = _activeScreen.asStateFlow()

  private val _codexInitialTab = MutableStateFlow(0)
  val codexInitialTab: StateFlow<Int> = _codexInitialTab.asStateFlow()

  private var codexReturnScreen = ActiveScreen.GAME

  private val _hud = MutableStateFlow(engine.hudSnapshot())
  val hud: StateFlow<GameHudSnapshot> = _hud.asStateFlow()

  init {
    val loaded = saveRepo.load()
    _hasSave.value = loaded.hasSave
    if (loaded.hasSave) {
      engine.loadFromSave(loaded)
      _hud.value = engine.hudSnapshot()
    }
  }

  fun startNewGame() {
    saveRepo.clear()
    engine.startNewGame()
    _hasSave.value = true
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = ActiveScreen.GAME
  }

  fun continueGame() {
    val loaded = saveRepo.load()
    if (loaded.hasSave) {
      engine.loadFromSave(loaded)
    } else {
      engine.startNewGame()
    }
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = ActiveScreen.GAME
  }

  fun openArmory() {
    engine.setMoveInput(0f, 0f)
    engine.setBlockHeld(false)
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = ActiveScreen.ARMORY
  }

  fun openBench() {
    engine.setMoveInput(0f, 0f)
    engine.setBlockHeld(false)
    engine.restAtBench()
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = ActiveScreen.BENCH
  }

  fun openCodex(tab: Int = 0, fromTitle: Boolean = false) {
    engine.setMoveInput(0f, 0f)
    engine.setBlockHeld(false)
    codexReturnScreen = if (fromTitle) ActiveScreen.TITLE else ActiveScreen.GAME
    _codexInitialTab.value = tab
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = ActiveScreen.CODEX
  }

  fun closeCodex() {
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = codexReturnScreen
  }

  fun closeOverlayToGame() {
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = ActiveScreen.GAME
  }

  fun returnToTitle() {
    engine.setMoveInput(0f, 0f)
    engine.setBlockHeld(false)
    saveRepo.save(engine.toSaveData())
    _hasSave.value = true
    _activeScreen.value = ActiveScreen.TITLE
  }

  fun tick(dt: Float) {
    if (_activeScreen.value != ActiveScreen.GAME) return
    engine.update(dt)
    _hud.value = engine.hudSnapshot()
  }

  fun onMove(x: Float, y: Float) = engine.setMoveInput(x, y)
  fun onLightAttack() {
    engine.performLightAttack()
    _hud.value = engine.hudSnapshot()
  }
  fun onHeavyAttack() {
    engine.performHeavyAttack()
    _hud.value = engine.hudSnapshot()
  }
  fun onTrickTransform() {
    engine.performTrickTransform()
    _hud.value = engine.hudSnapshot()
  }
  fun onLeftAction() {
    engine.performLeftAction()
    _hud.value = engine.hudSnapshot()
  }
  fun onBlockHeld(held: Boolean) {
    engine.setBlockHeld(held)
    _hud.value = engine.hudSnapshot()
  }
  fun onRoll() {
    engine.performRoll()
    _hud.value = engine.hudSnapshot()
  }
  fun onHeal() {
    engine.useMedGel()
    _hud.value = engine.hudSnapshot()
  }
  fun onCycleRight() {
    engine.cycleRightWeapon()
    _hud.value = engine.hudSnapshot()
  }
  fun onCycleLeft() {
    engine.cycleLeftWeapon()
    _hud.value = engine.hudSnapshot()
  }
  fun onInteract() {
    when (engine.interact()) {
      InteractionKind.BENCH -> openBench()
      else -> _hud.value = engine.hudSnapshot()
    }
  }
  fun onRespawn() {
    engine.respawnAfterDeath()
    _hud.value = engine.hudSnapshot()
  }
  fun onToggleSound() {
    engine.toggleSound()
    _hud.value = engine.hudSnapshot()
  }
  fun onEquipWeapon(weaponId: String, slotIndex: Int) {
    engine.equipWeapon(weaponId, slotIndex)
    _hud.value = engine.hudSnapshot()
  }
  fun onUpgradeWeapon(weaponId: String): Boolean {
    val ok = engine.upgradeWeapon(weaponId)
    _hud.value = engine.hudSnapshot()
    return ok
  }
  fun onLevelUp(attrKey: String): Boolean {
    val ok = engine.levelUpAttribute(attrKey)
    _hud.value = engine.hudSnapshot()
    return ok
  }
  fun onTravelSector(sectorIndex: Int) {
    engine.enterSector(sectorIndex, atBench = true)
    _hud.value = engine.hudSnapshot()
    _activeScreen.value = ActiveScreen.GAME
  }
}
