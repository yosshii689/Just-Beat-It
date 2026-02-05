package com.example.justbeatit.game

import com.example.justbeatit.model.DrumType
import com.example.justbeatit.model.Note
import kotlin.random.Random

/**
 * リズム生成器
 * アルゴリズムに基づいてノートを生成する
 * ユーザー要望:
 * 1. 左（Bass）は常に4分音符で鳴り続ける（規則正しい）
 * 2. 中央・右（Snare/HiHat）は同じパターンを規則正しく繰り返す
 * 3. たまにパターンが変わり、それがまたしばらく続く
 */
class RhythmGenerator {
    
    companion object {
        const val BPM = 120
        // 4分音符の長さ (ms)
        const val QUARTER_NOTE_MS = (60 * 1000 / BPM).toLong() // 500ms
        // 8分音符の長さ
        const val EIGHTH_NOTE_MS = QUARTER_NOTE_MS / 2 // 250ms
        // 1小節の長さ (4/4拍子)
        const val MEASURE_MS = QUARTER_NOTE_MS * 4 // 2000ms
        
        // 1小節あたりのグリッド数（8分音符分割）
        const val GRID_SIZE = 8
        
        // パターンが変わるまでの小節数（繰り返し回数）
        const val PATTERN_REPEAT_COUNT = 8
    }
    
    // Snare/HiHat用のパターン定義 (Bassはプログラムで固定生成するので含まない)
    private data class UpperPattern(
        val snare: BooleanArray,
        val hihat: BooleanArray
    )
    
    // 繰り返して気持ちいいパターン集
    private val upperPatterns = listOf(
        // Pattern A: Standard Off-beat Hi-Hat
        // SD: ----x-------
        // HH: --x---x---x-
        UpperPattern(
            snare = booleanArrayOf(false, false, false, false, true, false, false, false),
            hihat = booleanArrayOf(false, false, true, false, false, false, true, false)
        ),
        // Pattern B: 16-beat feel (Busy Hi-Hat)
        // SD: ----x-------
        // HH: xxxxxxxx
        UpperPattern(
            snare = booleanArrayOf(false, false, false, false, true, false, false, false),
            hihat = booleanArrayOf(true, true, true, true, true, true, true, true)
        ),
        // Pattern C: Syncopated Snare
        // SD: --x--x--
        // HH: x-x-x-x-
        UpperPattern(
            snare = booleanArrayOf(false, false, true, false, false, true, false, false),
            hihat = booleanArrayOf(true, false, true, false, true, false, true, false)
        ),
        // Pattern D: Minimal / Space
        // SD: --------
        // HH: --x-----
        UpperPattern(
            snare = booleanArrayOf(false, false, false, false, false, false, false, false),
            hihat = booleanArrayOf(false, false, true, false, false, false, false, false)
        ),
        // Pattern E: Driving
        // SD: ----x---
        // HH: x-x-x-x-
        UpperPattern(
            snare = booleanArrayOf(false, false, false, false, true, false, false, false),
            hihat = booleanArrayOf(true, false, true, false, true, false, true, false)
        )
    )
    
    /**
     * ノートを生成する
     */
    fun generate(durationMs: Long): List<Note> {
        val notes = mutableListOf<Note>()
        var currentMeasureTime = 2000L // 最初の1小節は準備
        var measureCount = 0
        
        // 最初のパターンを選択
        var currentPattern = upperPatterns.random()
        
        while (currentMeasureTime < durationMs - MEASURE_MS) {
            // 指定回数（8小節）ごとに新しいパターンに切り替える
            if (measureCount > 0 && measureCount % PATTERN_REPEAT_COUNT == 0) {
                // 違うパターンを選ぶ
                var newPattern = currentPattern
                while (newPattern == currentPattern) {
                    newPattern = upperPatterns.random()
                }
                currentPattern = newPattern
            }
            
            notes.addAll(generateMeasureNotes(currentMeasureTime, currentPattern))
            
            currentMeasureTime += MEASURE_MS
            measureCount++
        }
        
        return notes.sortedBy { it.timeMs }
    }
    
    private fun generateMeasureNotes(startTimeMs: Long, pattern: UpperPattern): List<Note> {
        val notes = mutableListOf<Note>()
        
        for (i in 0 until GRID_SIZE) {
            val noteTime = startTimeMs + (i * EIGHTH_NOTE_MS)
            
            // 1. 左レーン（Bass）: 常に4分音符刻み (Beat 1, 2, 3, 4 -> index 0, 2, 4, 6)
            if (i % 2 == 0) {
                notes.add(Note(noteTime, DrumType.BASS))
            }
            
            // 2. 中央・右レーン: 選択されたパターンに従う
            if (pattern.snare[i]) notes.add(Note(noteTime, DrumType.SNARE))
            if (pattern.hihat[i]) notes.add(Note(noteTime, DrumType.HIHAT))
        }
        
        return notes
    }
}
