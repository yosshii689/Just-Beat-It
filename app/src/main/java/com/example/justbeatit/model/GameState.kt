package com.example.justbeatit.model

/**
 * リズムの生成モード
 */
enum class RhythmMode {
    AUTO,   // 自動生成
    CUSTOM  // 読み込み（実機では asset/patterns/justbeatit_pattern.json）
}


/**
 * ゲームの状態
 */
data class GameState(
    val difficulty: Difficulty = Difficulty.NORMAL,
    val rhythmMode: RhythmMode = RhythmMode.AUTO,

    val allNotes: List<Note> = emptyList(),  // 生成された全ノート
    val notes: List<Note> = emptyList(),     // 実際にプレイするノート（難易度でフィルタ済み）
    // 音量設定 (0.0 - 1.0)
    val bassVolume: Float = 1.0f,
    val snareVolume: Float = 1.0f,
    val hihatVolume: Float = 1.0f,
    val timingOffset: Int = 0,             // 判定タイミング調整（ms）
    val isSettingsOpen: Boolean = false,     // 設定画面が開いているか
    
    val currentTimeMs: Long = 0L,
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val judgments: List<NoteJudgment> = emptyList(),
    val isPlaying: Boolean = false,
    val isGameOver: Boolean = false,
    val lastHitResult: HitResult? = null
) {
    val perfectCount: Int get() = judgments.count { it.result == HitResult.PERFECT }
    val greatCount: Int get() = judgments.count { it.result == HitResult.GREAT }
    val goodCount: Int get() = judgments.count { it.result == HitResult.GOOD }
    val missCount: Int get() = judgments.count { it.result == HitResult.MISS }
    
    val accuracy: Float get() {
        if (judgments.isEmpty()) return 0f
        val maxScore = judgments.size * 100
        val actualScore = judgments.sumOf { it.result.score }
        return (actualScore.toFloat() / maxScore) * 100
    }
}
