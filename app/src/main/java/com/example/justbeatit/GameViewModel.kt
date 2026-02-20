package com.example.justbeatit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.justbeatit.game.DrumSoundPlayer
import com.example.justbeatit.game.GameEngine
import com.example.justbeatit.game.GameTimer
import com.example.justbeatit.game.PatternLoader
import com.example.justbeatit.game.RhythmGenerator
import com.example.justbeatit.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ゲームのViewModel
 * ゲーム状態の管理とビジネスロジックを担当
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    private val drumSoundPlayer = DrumSoundPlayer(application)
    private val gameEngine = GameEngine()
    private val gameTimer = GameTimer()
    private val rhythmGenerator = RhythmGenerator()
    private val patternLoader = PatternLoader(application)

    
    private var gameLoopJob: Job? = null
    private var hitResultClearJob: Job? = null
    
    // 曲の長さ (固定60秒)
    private val GAME_DURATION_MS = 60_000L
    
    /**
     * 難易度を設定
     */
    fun setDifficulty(difficulty: Difficulty) {
        _gameState.update {
            it.copy(difficulty = difficulty)
        }
    }
    
    /**
     * リズムモードを設定
     */
    fun setRhythmMode(mode: RhythmMode) {
        _gameState.update {
            it.copy(rhythmMode = mode)
        }
    }

    
    /**
     * 難易度に応じてノートをフィルタリング
     */
    private fun filterNotesByDifficulty(allNotes: List<Note>, difficulty: Difficulty): List<Note> {
        if (allNotes.isEmpty()) return emptyList()
        if (difficulty == Difficulty.HARD) return allNotes
        
        // 難易度に応じてノートを間引き
        val targetCount = (allNotes.size * difficulty.noteRatio).toInt().coerceAtLeast(1)
        val step = allNotes.size.toFloat() / targetCount
        
        return (0 until targetCount).map { i ->
            allNotes[(i * step).toInt().coerceAtMost(allNotes.lastIndex)]
        }
    }
    
    /**
     * ゲームを開始
     */
    fun startGame() {
        val currentState = _gameState.value
        
        // ノート生成・読み込み
        val allNotes = if (currentState.rhythmMode == RhythmMode.CUSTOM) {
            patternLoader.loadPatternFromJson("justbeatit_pattern.json", GAME_DURATION_MS) ?: rhythmGenerator.generate(GAME_DURATION_MS)
        } else {
            rhythmGenerator.generate(GAME_DURATION_MS)
        }
        
        // カスタムモードの場合は難易度フィルタをかけずにそのまま再生
        val filteredNotes = if (currentState.rhythmMode == RhythmMode.CUSTOM) {
             allNotes
        } else {
             filterNotesByDifficulty(allNotes, currentState.difficulty)
        }

        
        // ゲームをリセット
        gameEngine.reset()
        gameTimer.stop() // 念のため
        
        _gameState.update {
            it.copy(
                allNotes = allNotes,
                notes = filteredNotes,
                score = 0,
                combo = 0,
                maxCombo = 0,
                judgments = emptyList(),
                isPlaying = true,
                isGameOver = false,
                currentTimeMs = 0L,
                lastHitResult = null
            )
        }
        
        // タイマー開始
        gameTimer.start()
        
        // ゲームループ開始
        startGameLoop()
    }
    
    /**
     * ドラムをタップ
     */
    fun onDrumTap(drumType: DrumType) {
        val state = _gameState.value
        
        // ドラム効果音を再生（設定された音量で）
        val volume = when (drumType) {
            DrumType.BASS -> state.bassVolume
            DrumType.SNARE -> state.snareVolume
            DrumType.HIHAT -> state.hihatVolume
        }
        // 音量を倍にする
        drumSoundPlayer.play(drumType, volume * 2.0f)
        
        if (!state.isPlaying) return
        
        val currentTime = gameTimer.getTime()
        
        val result = gameEngine.judgeHit(
            notes = state.notes,
            currentTimeMs = currentTime,
            tappedDrumType = drumType,
            timingOffsetMs = state.timingOffset,
            currentCombo = state.combo
        )
        
        if (result != null) {
            val (judgment, addScore) = result
            val newCombo = if (judgment.result != HitResult.MISS) state.combo + 1 else 0
            
            _gameState.update {
                it.copy(
                    score = it.score + addScore,
                    combo = newCombo,
                    maxCombo = maxOf(it.maxCombo, newCombo),
                    judgments = it.judgments + judgment,
                    lastHitResult = judgment.result
                )
            }
            
            // 一定時間後に判定表示をクリア
            hitResultClearJob?.cancel()
            hitResultClearJob = viewModelScope.launch {
                delay(500)
                _gameState.update { it.copy(lastHitResult = null) }
            }
        }
    }
    
    /**
     * ゲームをリトライ
     */
    fun retryGame() {
        gameTimer.stop()
        startGame()
    }
    
    /**
     * メニューに戻る
     */
    fun backToMenu() {
        gameLoopJob?.cancel()
        gameTimer.stop()
        gameEngine.reset()
        
        _gameState.update {
            it.copy(
                isPlaying = false,
                isGameOver = false,
                currentTimeMs = 0L,
                score = 0,
                combo = 0,
                judgments = emptyList(),
                isSettingsOpen = false
            )
        }
    }
    
    /**
     * 音量を設定
     */
    fun setVolume(drumType: DrumType, volume: Float) {
        _gameState.update { state ->
            when (drumType) {
                DrumType.BASS -> state.copy(bassVolume = volume)
                DrumType.SNARE -> state.copy(snareVolume = volume)
                DrumType.HIHAT -> state.copy(hihatVolume = volume)
            }
        }
    }
    
    /**
     * 判定タイミング調整を設定
     */
    fun setTimingOffset(offsetMs: Int) {
        _gameState.update { it.copy(timingOffset = offsetMs) }
    }
    
    /**
     * 設定画面の表示切り替え
     */
    fun toggleSettings(isOpen: Boolean) {
        _gameState.update { it.copy(isSettingsOpen = isOpen) }
    }
    
    /**
     * テスト用にドラム音を再生
     */
    fun playDrumSound(drumType: DrumType) {
        val volume = when (drumType) {
            DrumType.BASS -> _gameState.value.bassVolume
            DrumType.SNARE -> _gameState.value.snareVolume
            DrumType.HIHAT -> _gameState.value.hihatVolume
        }
        // テスト再生も倍にする
        drumSoundPlayer.play(drumType, volume * 2.0f)
    }
    
    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (_gameState.value.isPlaying && !_gameState.value.isGameOver) {
                val currentTime = gameTimer.getTime()
                
                // 現在時刻を更新
                _gameState.update { it.copy(currentTimeMs = currentTime) }
                
                // 終了判定
                if (currentTime >= GAME_DURATION_MS) {
                    onGameEnd()
                    break
                }
                
                // ミスしたノートをチェック
                val missedNotes = gameEngine.checkMissedNotes(_gameState.value.notes, currentTime, _gameState.value.timingOffset)
                if (missedNotes.isNotEmpty()) {
                    _gameState.update {
                        it.copy(
                            combo = 0,
                            judgments = it.judgments + missedNotes,
                            lastHitResult = HitResult.MISS
                        )
                    }
                    
                    hitResultClearJob?.cancel()
                    hitResultClearJob = viewModelScope.launch {
                        delay(500)
                        _gameState.update { it.copy(lastHitResult = null) }
                    }
                }
                
                delay(16) // 約60FPS
            }
        }
    }
    
    private fun onGameEnd() {
        gameLoopJob?.cancel()
        gameTimer.stop()
        _gameState.update {
            it.copy(
                isPlaying = false,
                isGameOver = true
            )
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        gameTimer.stop()
        drumSoundPlayer.release()
    }
}
