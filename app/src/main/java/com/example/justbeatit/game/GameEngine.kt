package com.example.justbeatit.game

import com.example.justbeatit.model.DrumType
import com.example.justbeatit.model.HitResult
import com.example.justbeatit.model.Note
import com.example.justbeatit.model.NoteJudgment
import kotlin.math.abs

/**
 * ゲームエンジン
 * タイミング判定とスコア計算を行う
 */
class GameEngine {
    
    companion object {
        // 判定タイミングの閾値（ミリ秒）
        private const val PERFECT_THRESHOLD_MS = 50L
        private const val GREAT_THRESHOLD_MS = 100L
        private const val GOOD_THRESHOLD_MS = 150L
        
        // コンボボーナス
        private const val COMBO_BONUS_INTERVAL = 10 // 10コンボごとにボーナス
        private const val COMBO_BONUS_MULTIPLIER = 0.1f // 10%ずつ増加
        private const val MAX_COMBO_MULTIPLIER = 2.0f
    }
    
    private val judgedNoteIndices = mutableSetOf<Int>()
    
    /**
     * タップ判定を行う
     * @param notes ノートリスト
     * @param currentTimeMs 現在の再生時間
     * @param tappedDrumType タップされたドラムタイプ
     * @param currentCombo 現在のコンボ数
     * @return 判定結果とノートのペア（該当なしはnull）
     */
    fun judgeHit(
        notes: List<Note>,
        currentTimeMs: Long,
        tappedDrumType: DrumType,
        timingOffsetMs: Int,
        currentCombo: Int
    ): Pair<NoteJudgment, Int>? {
        // 判定可能範囲内のノートを探す
        for ((index, note) in notes.withIndex()) {
            if (index in judgedNoteIndices) continue
            if (note.drumType != tappedDrumType) continue
            
            val noteTime = note.timeMs + timingOffsetMs
            val timeDiff = currentTimeMs - noteTime
            
            // 判定可能範囲内かチェック
            if (abs(timeDiff) <= GOOD_THRESHOLD_MS) {
                judgedNoteIndices.add(index)
                val result = when {
                    abs(timeDiff) <= PERFECT_THRESHOLD_MS -> HitResult.PERFECT
                    abs(timeDiff) <= GREAT_THRESHOLD_MS -> HitResult.GREAT
                    else -> HitResult.GOOD
                }
                
                val judgment = NoteJudgment(note, result, timeDiff)
                val score = calculateScore(result, currentCombo)
                
                return Pair(judgment, score)
            }
        }
        
        return null
    }
    
    /**
     * 過ぎ去ったノートをミス判定する
     * @param notes ノートリスト
     * @param currentTimeMs 現在の再生時間
     * @return ミス判定されたノートのリスト
     */
    fun checkMissedNotes(notes: List<Note>, currentTimeMs: Long, timingOffsetMs: Int): List<NoteJudgment> {
        val missedNotes = mutableListOf<NoteJudgment>()
        
        for ((index, note) in notes.withIndex()) {
            if (index in judgedNoteIndices) continue
            
            val noteTime = note.timeMs + timingOffsetMs
            
            // 判定可能範囲を過ぎた場合はミス
            if (currentTimeMs - noteTime > GOOD_THRESHOLD_MS) {
                judgedNoteIndices.add(index)
                missedNotes.add(NoteJudgment(note, HitResult.MISS, currentTimeMs - noteTime))
            }
        }
        
        return missedNotes
    }
    
    /**
     * スコアを計算
     */
    private fun calculateScore(result: HitResult, currentCombo: Int): Int {
        val baseScore = result.score
        val comboMultiplier = (1 + (currentCombo / COMBO_BONUS_INTERVAL) * COMBO_BONUS_MULTIPLIER)
            .coerceAtMost(MAX_COMBO_MULTIPLIER)
        
        return (baseScore * comboMultiplier).toInt()
    }
    
    /**
     * エンジンをリセット
     */
    fun reset() {
        judgedNoteIndices.clear()
    }
    
    /**
     * 判定済みノートの数を取得
     */
    val judgedCount: Int
        get() = judgedNoteIndices.size
}
