package com.example.justbeatit.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.justbeatit.model.DrumType
import com.example.justbeatit.ui.theme.*

/**
 * 音量設定画面（ダイアログ風）
 */
@Composable
fun SoundSettingsScreen(
    bassVolume: Float,
    snareVolume: Float,
    hihatVolume: Float,
    timingOffset: Int,
    onVolumeChange: (DrumType, Float) -> Unit,
    onTimingOffsetChange: (Int) -> Unit,
    onTestPlay: (DrumType) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 半透明背景
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable { onClose() }, // 背景タップで閉じる
        contentAlignment = Alignment.Center
    ) {
        // 設定パネル
        Card(
            modifier = Modifier
                .width(550.dp)
                .clickable(enabled = false) {}, // カード上のタップイベントを消費
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GameSurface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ヘッダー
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "設定",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "閉じる",
                            tint = Color.White
                        )
                    }
                }
                
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                
                // タイミング調整
                TimingOffsetRow(
                    offset = timingOffset,
                    onValueChange = onTimingOffsetChange
                )
                
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                
                // 音量スライダー
                VolumeSliderRow(
                    label = "Bass Drum",
                    volume = bassVolume,
                    color = BassDrumColor,
                    onValueChange = { onVolumeChange(DrumType.BASS, it) },
                    onTestPlay = { onTestPlay(DrumType.BASS) }
                )
                
                VolumeSliderRow(
                    label = "Snare Drum",
                    volume = snareVolume,
                    color = SnareDrumColor,
                    onValueChange = { onVolumeChange(DrumType.SNARE, it) },
                    onTestPlay = { onTestPlay(DrumType.SNARE) }
                )
                
                VolumeSliderRow(
                    label = "Hi-Hat",
                    volume = hihatVolume,
                    color = HiHatColor,
                    onValueChange = { onVolumeChange(DrumType.HIHAT, it) },
                    onTestPlay = { onTestPlay(DrumType.HIHAT) }
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 閉じるボタン
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = GameAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(text = "設定を閉じる", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    volume: Float,
    color: Color,
    onValueChange: (Float) -> Unit,
    onTestPlay: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ラベル
        Text(
            text = label,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(100.dp)
        )
        
        // スライダー
        Slider(
            value = volume,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = color.copy(alpha = 0.3f)
            ),
            modifier = Modifier.weight(1f)
        )
        
        // 試聴ボタン
        if (onTestPlay != null) {
            IconButton(
                onClick = onTestPlay,
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "試聴",
                    tint = color
                )
            }
        } else {
            Spacer(modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
private fun TimingOffsetRow(
    offset: Int,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ラベル
        Column(modifier = Modifier.width(100.dp)) {
            Text(
                text = "Timing",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${if (offset > 0) "+" else ""}${offset}ms",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
        
        // スライダー (-200ms ~ +200ms)
        Slider(
            value = offset.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = -200f..200f,
            steps = 39, // 10ms単位
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            ),
            modifier = Modifier.weight(1f)
        )
        
        // スペース調整
        Spacer(modifier = Modifier.size(40.dp))
    }
}
