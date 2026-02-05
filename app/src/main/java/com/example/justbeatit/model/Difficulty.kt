package com.example.justbeatit.model

/**
 * 難易度
 * @param displayName 表示名
 * @param noteRatio ノートの割合（1.0 = 100%）
 */
enum class Difficulty(val displayName: String, val noteRatio: Float) {
    EASY("かんたん", 0.05f),      // 5%のノート
    NORMAL("ふつう", 0.30f),      // 30%のノート
    HARD("むずかしい", 1.0f)      // 100%のノート
}
