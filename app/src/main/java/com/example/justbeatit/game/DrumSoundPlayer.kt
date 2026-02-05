package com.example.justbeatit.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.justbeatit.R
import com.example.justbeatit.model.DrumType

/**
 * ドラム効果音を再生するクラス
 */
class DrumSoundPlayer(context: Context) {
    
    private val soundPool: SoundPool
    private var bassDrumSoundId: Int = 0
    private var snareDrumSoundId: Int = 0
    private var hihatSoundId: Int = 0
    private var isLoaded = false
    
    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA) // MEDIAに変更
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(10) // 同時再生数を増やす（重ねがけするため）
            .setAudioAttributes(audioAttributes)
            .build()
        
        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                isLoaded = true
            }
        }
        
        // 音源ファイルを読み込み
        bassDrumSoundId = soundPool.load(context, R.raw.bassdrum, 1)
        snareDrumSoundId = soundPool.load(context, R.raw.snaredrum, 1)
        hihatSoundId = soundPool.load(context, R.raw.hihatdrum, 1)
    }
    
    /**
     * ドラム音を再生
     * @param drumType ドラムの種類
     * @param volume 音量 (0.0 - 2.0想定)
     */
    fun play(drumType: DrumType, volume: Float = 1.0f) {
        if (!isLoaded) return
        
        val soundId = when (drumType) {
            DrumType.BASS -> bassDrumSoundId
            DrumType.SNARE -> snareDrumSoundId
            DrumType.HIHAT -> hihatSoundId
        }
        
        // 音量を1.0以下に制限して、再生回数を計算
        // 例: volume 2.0 -> 1.0 で 2回再生
        // 例: volume 1.5 -> 1.0 で 1回、0.5 で 1回再生
        
        var remainingVolume = volume
        while (remainingVolume > 0) {
            val playVolume = remainingVolume.coerceAtMost(1.0f)
            soundPool.play(soundId, playVolume, playVolume, 1, 0, 1.0f)
            remainingVolume -= 1.0f
        }
    }
    
    /**
     * リソースを解放
     */
    fun release() {
        soundPool.release()
    }
}
