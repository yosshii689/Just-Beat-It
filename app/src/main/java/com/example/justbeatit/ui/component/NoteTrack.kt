package com.example.justbeatit.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.justbeatit.model.DrumType
import com.example.justbeatit.model.Note
import com.example.justbeatit.ui.theme.*

/**
 * ノートトラック描画コンポーネント
 * ノートが上から下に流れる表示
 */
@Composable
fun NoteTrack(
    drumType: DrumType,
    notes: List<Note>,
    currentTimeMs: Long,
    timingOffsetMs: Int = 0,
    judgmentTimeWindowMs: Long = 150L,
    modifier: Modifier = Modifier
) {
    val color = when (drumType) {
        DrumType.BASS -> BassDrumColor
        DrumType.SNARE -> SnareDrumColor
        DrumType.HIHAT -> HiHatColor
    }
    
    // 表示する時間範囲（現在時刻から前方2秒分を表示）
    val displayRangeMs = 2000L
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(LaneBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            
            // ノートのサイズ設計（横長長方形）
            // レーン幅の85%
            val noteWidth = width * 0.85f
            val noteHeight = 30.dp.toPx() // 高さは固定
            val noteX = (width - noteWidth) / 2
            
            // ヒットゾーン（下部）
            val hitZoneY = height * 0.85f
            val hitZoneHeight = noteHeight + 10.dp.toPx() // ノートより少し大きめの枠
            val hitZoneWidth = noteWidth + 10.dp.toPx()
             val hitZoneX = (width - hitZoneWidth) / 2
            
            // ヒットゾーンの枠を描画（横長四角）
            drawRoundRect(
                color = HitZoneColor, // 薄い白
                topLeft = Offset(hitZoneX, hitZoneY - hitZoneHeight / 2),
                size = Size(hitZoneWidth, hitZoneHeight),
                cornerRadius = CornerRadius(4.dp.toPx()),
                style = Stroke(width = 2.dp.toPx()) // 枠線のみ
            )
            
            // ヒットライン（判定中心線）
            drawLine(
                color = color.copy(alpha = 0.5f),
                start = Offset(hitZoneX, hitZoneY),
                end = Offset(hitZoneX + hitZoneWidth, hitZoneY),
                strokeWidth = 2.dp.toPx()
            )
            
            // ノートを描画
            for (note in notes) {
                if (note.drumType != drumType) continue
                
                val timeDiff = (note.timeMs + timingOffsetMs) - currentTimeMs
                
                // 表示範囲外はスキップ
                if (timeDiff < -judgmentTimeWindowMs || timeDiff > displayRangeMs) continue
                
                // ノートのY位置を計算（上から下へ流れる）
                val progress = 1f - (timeDiff.toFloat() / displayRangeMs)
                // 判定ラインが中心に来るように調整
                val noteY = progress * hitZoneY
                
                // パスした後は少し暗く表示（ミス判定用）
                val alpha = if (timeDiff < 0) 0.3f else 1f
                
                // ノート（横長長方形）を描画
                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(noteX, noteY - noteHeight / 2),
                    size = Size(noteWidth, noteHeight),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                
                // 内側のハイライト（立体感用）
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.3f * alpha),
                    topLeft = Offset(noteX, noteY - noteHeight / 2),
                    size = Size(noteWidth, noteHeight / 2), // 上半分だけ
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()) // 上側の角のみ丸めるのは難しいので全体丸めるか、別途パス描画だが、簡易的に重ねる
                )
            }
        }
    }
}
