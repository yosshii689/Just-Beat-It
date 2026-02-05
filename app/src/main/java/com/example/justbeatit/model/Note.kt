package com.example.justbeatit.model

/**
 * ドラムの種類
 */
enum class DrumType {
    BASS,   // バスドラム（低音）
    SNARE,  // スネアドラム（中音）
    HIHAT   // ハイハット（高音）
}

/**
 * ノート（楽譜上の1つの音符）
 * @param timeMs 出現時間（ミリ秒）
 * @param drumType ドラムの種類
 */
data class Note(
    val timeMs: Long,
    val drumType: DrumType
)
