package com.example.justbeatit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.justbeatit.ui.screen.GameScreen
import com.example.justbeatit.ui.screen.MenuScreen
import com.example.justbeatit.ui.screen.ResultScreen
import com.example.justbeatit.ui.screen.SoundSettingsScreen
import com.example.justbeatit.ui.theme.JustBeatItTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // フルスクリーン設定
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        windowInsetsController.systemBarsBehavior = 
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        
        setContent {
            JustBeatItTheme {
                JustBeatItApp(
                    onExitApp = { finish() }
                )
            }
        }
    }
}

@Composable
fun JustBeatItApp(
    viewModel: GameViewModel = viewModel(),
    onExitApp: () -> Unit
) {
    val gameState by viewModel.gameState.collectAsState()
    
    when {
        // ゲームオーバー → 結果画面
        gameState.isGameOver -> {
            ResultScreen(
                score = gameState.score,
                maxCombo = gameState.maxCombo,
                perfectCount = gameState.perfectCount,
                greatCount = gameState.greatCount,
                goodCount = gameState.goodCount,
                missCount = gameState.missCount,
                accuracy = gameState.accuracy,
                onRetry = { viewModel.retryGame() },
                onBackToMenu = { viewModel.backToMenu() },
                modifier = Modifier.fillMaxSize()
            )
        }
        // プレイ中 → ゲーム画面
        gameState.isPlaying -> {
            GameScreen(
                notes = gameState.notes,
                currentTimeMs = gameState.currentTimeMs,
                score = gameState.score,
                combo = gameState.combo,
                timingOffset = gameState.timingOffset,
                lastHitResult = gameState.lastHitResult,
                onDrumTap = { viewModel.onDrumTap(it) },
                modifier = Modifier.fillMaxSize()
            )
        }
        // それ以外 → メニュー画面
        else -> {
            MenuScreen(
                selectedDifficulty = gameState.difficulty,
                onSelectDifficulty = { viewModel.setDifficulty(it) },
                onOpenSettings = { viewModel.toggleSettings(true) },
                onStartGame = { viewModel.startGame() },
                onExitApp = onExitApp,
                rhythmMode = gameState.rhythmMode,
                onSelectRhythmMode = { viewModel.setRhythmMode(it) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
    
    // 設定画面（オーバーレイ）
    if (gameState.isSettingsOpen) {
        SoundSettingsScreen(
            bassVolume = gameState.bassVolume,
            snareVolume = gameState.snareVolume,
            hihatVolume = gameState.hihatVolume,
            timingOffset = gameState.timingOffset,
            onVolumeChange = { type, vol -> viewModel.setVolume(type, vol) },
            onTimingOffsetChange = { viewModel.setTimingOffset(it) },
            onTestPlay = { viewModel.playDrumSound(it) },
            onClose = { viewModel.toggleSettings(false) },
            modifier = Modifier.fillMaxSize()
        )
    }
}