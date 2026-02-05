package com.example.justbeatit.game

/**
 * ゲームタイマー
 * 音声再生の代わりに時間を管理する
 */
class GameTimer {
    private var startTimeNano: Long = 0
    private var pauseTimeNano: Long = 0
    private var accumulatedPauseDurationNano: Long = 0
    private var _isPlaying: Boolean = false
    
    val isPlaying: Boolean
        get() = _isPlaying
        
    /**
     * タイマーを開始
     */
    fun start() {
        if (_isPlaying) return
        
        if (startTimeNano == 0L) {
            startTimeNano = System.nanoTime()
        } else if (pauseTimeNano != 0L) {
            // Unpause
            accumulatedPauseDurationNano += (System.nanoTime() - pauseTimeNano)
            pauseTimeNano = 0
        }
        _isPlaying = true
    }
    
    /**
     * 一時停止
     */
    fun pause() {
        if (!_isPlaying) return
        _isPlaying = false
        pauseTimeNano = System.nanoTime()
    }
    
    /**
     * 停止（リセット）
     */
    fun stop() {
        _isPlaying = false
        startTimeNano = 0
        pauseTimeNano = 0
        accumulatedPauseDurationNano = 0
    }
    
    /**
     * 現在の時間（ミリ秒）を取得
     */
    fun getTime(): Long {
        if (startTimeNano == 0L) return 0L
        
        val now = if (_isPlaying) System.nanoTime() else pauseTimeNano
        return (now - startTimeNano - accumulatedPauseDurationNano) / 1_000_000
    }
}
