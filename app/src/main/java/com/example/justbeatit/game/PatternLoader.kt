package com.example.justbeatit.game

import android.content.Context
import com.example.justbeatit.model.DrumType
import com.example.justbeatit.model.Note
import org.json.JSONObject
import java.io.InputStream
import java.nio.charset.Charset

/**
 * Assets内のJSONファイルからリズムパターンを読み込むクラス
 */
class PatternLoader(private val context: Context) {

    /**
     * assets/patterns/ 内の指定されたJSONファイルを読み込む
     */
    /**
     * assets/patterns/ 内の指定されたJSONファイルを読み込む
     * ゲーム時間（60秒）に合わせてパターンをループさせる
     */
    fun loadPatternFromJson(fileName: String, targetDurationMs: Long = 60_000L): List<Note>? {
        return try {
            val jsonString = context.assets.open("patterns/$fileName").bufferedReader().use { it.readText() }
            val baseNotes = parseJson(jsonString)
            
            if (baseNotes.isEmpty()) return null
            
            // ループ処理
            val loopedNotes = mutableListOf<Note>()
            val root = JSONObject(jsonString)
            val bpm = root.optLong("bpm", 120L)
            val barsPerPhrase = root.optLong("barsPerPhrase", 8L)
            val phrasesArray = root.optJSONArray("phrases")
            val phraseCount = phrasesArray?.length() ?: 1
            
            // 1小節のミリ秒 = (60000 / BPM) * 4拍
            val barDurationMs = (60_000.0 / bpm) * 4
            // 全体の長さ = フレーズ数 * 1フレーズの小節数 * 1小節の長さ
            val loopDuration = (phraseCount * barsPerPhrase * barDurationMs).toLong()
            
            var currentOffset = 0L
            while (currentOffset < targetDurationMs) {
                baseNotes.forEach { note ->
                    val time = currentOffset + note.timeMs
                    if (time < targetDurationMs) {
                        loopedNotes.add(note.copy(timeMs = time))
                    }
                }
                currentOffset += loopDuration
            }
            
            loopedNotes.sortedBy { it.timeMs }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun parseJson(jsonString: String): List<Note> {
        val notes = mutableListOf<Note>()
        val root = JSONObject(jsonString)
        val phrases = root.getJSONArray("phrases")
        
        for (i in 0 until phrases.length()) {
            val phrase = phrases.getJSONObject(i)
            val phraseNotes = phrase.getJSONArray("notes")
            
            for (j in 0 until phraseNotes.length()) {
                val noteObj = phraseNotes.getJSONObject(j)
                val timeMs = noteObj.getLong("timeMs")
                val drumTypeStr = noteObj.getString("drumType")
                
                val drumType = when (drumTypeStr) {
                    "BASS" -> DrumType.BASS
                    "SNARE" -> DrumType.SNARE
                    "HIHAT" -> DrumType.HIHAT
                    else -> DrumType.BASS
                }
                
                notes.add(Note(timeMs, drumType))
            }
        }
        
        return notes.sortedBy { it.timeMs }
    }
}
