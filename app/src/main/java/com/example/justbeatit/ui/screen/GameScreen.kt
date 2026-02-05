package com.example.justbeatit.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.justbeatit.model.DrumType
import com.example.justbeatit.model.HitResult
import com.example.justbeatit.model.Note
import com.example.justbeatit.ui.component.DrumPad
import com.example.justbeatit.ui.component.NoteTrack
import com.example.justbeatit.ui.theme.*

/**
 * ゲームプレイ画面
 */
@Composable
fun GameScreen(
    notes: List<Note>,
    currentTimeMs: Long,
    score: Int,
    combo: Int,
    timingOffset: Int,
    lastHitResult: HitResult?,
    onDrumTap: (DrumType) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GameBackground, GameSurface)
                )
            )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 左側：ノートトラック
            Row(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // バスドラムレーン
                NoteTrack(
                    drumType = DrumType.BASS,
                    notes = notes,
                    currentTimeMs = currentTimeMs,
                    timingOffsetMs = timingOffset,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                
                // スネアドラムレーン
                NoteTrack(
                    drumType = DrumType.SNARE,
                    notes = notes,
                    currentTimeMs = currentTimeMs,
                    timingOffsetMs = timingOffset,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                
                // ハイハットレーン
                NoteTrack(
                    drumType = DrumType.HIHAT,
                    notes = notes,
                    currentTimeMs = currentTimeMs,
                    timingOffsetMs = timingOffset,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            
            // 右側：ドラムパッドとスコア
            Column(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // スコア表示
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SCORE",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "%,d".format(score),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // コンボ表示
                    if (combo > 0) {
                        Text(
                            text = "$combo COMBO",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GameAccent
                        )
                    }
                }
                
                // 判定表示
                Box(
                    modifier = Modifier.height(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    lastHitResult?.let { result ->
                        Text(
                            text = result.displayText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (result) {
                                HitResult.PERFECT -> PerfectColor
                                HitResult.GREAT -> GreatColor
                                HitResult.GOOD -> GoodColor
                                HitResult.MISS -> MissColor
                            }
                        )
                    }
                }
                
                // ドラムパッド
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DrumPad(
                        drumType = DrumType.BASS,
                        size = 100.dp,
                        onTap = onDrumTap
                    )
                    DrumPad(
                        drumType = DrumType.SNARE,
                        size = 100.dp,
                        onTap = onDrumTap
                    )
                    DrumPad(
                        drumType = DrumType.HIHAT,
                        size = 100.dp,
                        onTap = onDrumTap
                    )
                }
            }
        }
    }
}
