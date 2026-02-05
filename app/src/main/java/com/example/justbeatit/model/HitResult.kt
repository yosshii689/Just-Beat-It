package com.example.justbeatit.model

/**
 * 判定結果
 */
enum class HitResult(val score: Int, val displayText: String) {
    PERFECT(100, "PERFECT"),
    GREAT(75, "GREAT"),
    GOOD(50, "GOOD"),
    MISS(0, "MISS")
}

/**
 * 一つのノートに対する判定情報
 */
data class NoteJudgment(
    val note: Note,
    val result: HitResult,
    val timeDiffMs: Long // 実際のタップ時間との差（負=早い、正=遅い）
)
