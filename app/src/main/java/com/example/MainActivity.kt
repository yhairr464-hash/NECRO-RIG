package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameViewModel
import com.example.game.data.GameCatalog
import com.example.game.model.ActiveScreen
import com.example.ui.screens.ArmoryScreen
import com.example.ui.screens.BenchScreen
import com.example.ui.screens.CodexScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

  private val viewModel: GameViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.statusBars())

    setContent {
      MyApplicationTheme {
        val screen by viewModel.activeScreen.collectAsStateWithLifecycle()
        val hud by viewModel.hud.collectAsStateWithLifecycle()
        val hasSave by viewModel.hasSave.collectAsStateWithLifecycle()
        val codexTab by viewModel.codexInitialTab.collectAsStateWithLifecycle()

        when (screen) {
          ActiveScreen.TITLE -> TitleScreen(
            hasSave = hasSave,
            savedLevel = hud.level,
            savedSectorName = GameCatalog.sectorByIndex(hud.sectorIndex).name,
            bossesDefeated = hud.defeatedBossIds.size,
            miniBossesDefeated = hud.defeatedMiniBossIds.size,
            onNewGame = viewModel::startNewGame,
            onContinue = viewModel::continueGame,
            onOpenCodex = { viewModel.openCodex(tab = 0, fromTitle = true) },
          )
          ActiveScreen.GAME -> GameScreen(
            engine = viewModel.engine,
            hud = hud,
            onTick = viewModel::tick,
            onMove = viewModel::onMove,
            onLightAttack = viewModel::onLightAttack,
            onHeavyAttack = viewModel::onHeavyAttack,
            onTrickTransform = viewModel::onTrickTransform,
            onLeftAction = viewModel::onLeftAction,
            onBlockHeld = viewModel::onBlockHeld,
            onRoll = viewModel::onRoll,
            onHeal = viewModel::onHeal,
            onCycleRight = viewModel::onCycleRight,
            onCycleLeft = viewModel::onCycleLeft,
            onInteract = viewModel::onInteract,
            onRespawn = viewModel::onRespawn,
            onOpenArmory = viewModel::openArmory,
            onOpenCodex = { viewModel.openCodex(tab = 1, fromTitle = false) },
            onToggleSound = viewModel::onToggleSound,
            onReturnToTitle = viewModel::returnToTitle,
          )
          ActiveScreen.ARMORY -> ArmoryScreen(
            hud = hud,
            onEquipWeapon = viewModel::onEquipWeapon,
            onUpgradeWeapon = viewModel::onUpgradeWeapon,
            onClose = viewModel::closeOverlayToGame,
          )
          ActiveScreen.BENCH -> BenchScreen(
            hud = hud,
            onLevelUp = viewModel::onLevelUp,
            onOpenArmory = viewModel::openArmory,
            onOpenCodex = { viewModel.openCodex(tab = 0, fromTitle = false) },
            onTravelSector = viewModel::onTravelSector,
            onClose = viewModel::closeOverlayToGame,
          )
          ActiveScreen.CODEX -> CodexScreen(
            hud = hud,
            initialTab = codexTab,
            onTravelSector = viewModel::onTravelSector,
            onClose = viewModel::closeCodex,
          )
        }
      }
    }
  }
}
