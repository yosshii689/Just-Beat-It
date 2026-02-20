package com.example.justbeatit.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.justbeatit.model.Difficulty
import com.example.justbeatit.ui.theme.*

/**
 * メインメニュー画面
 */
@Composable
fun MenuScreen(
    selectedDifficulty: Difficulty,
    onSelectDifficulty: (Difficulty) -> Unit,
    onOpenSettings: () -> Unit,
    onStartGame: () -> Unit,
    onExitApp: () -> Unit,
    rhythmMode: com.example.justbeatit.model.RhythmMode,
    onSelectRhythmMode: (com.example.justbeatit.model.RhythmMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GameBackground, GameSurface)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Landscape or Portrait check is handled by making it scrollable
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // タイトルとロゴ
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "JustBeatIt",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = GameAccent
                )
                
                Text(
                    text = "サイレントリズムゲーム",
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            
            // 難易度選択 (カスタムモード時は無効化)
            val isDifficultyEnabled = rhythmMode == com.example.justbeatit.model.RhythmMode.AUTO
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.alpha(if (isDifficultyEnabled) 1f else 0.3f)
            ) {
                Text(
                    text = if (isDifficultyEnabled) "難易度" else "難易度 (カスタムは全再生)",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { difficulty ->
                        DifficultyButton(
                            difficulty = difficulty,
                            isSelected = difficulty == selectedDifficulty,
                            onClick = { if (isDifficultyEnabled) onSelectDifficulty(difficulty) }
                        )
                    }
                }
            }

            // リズム生成モード (オート or カスタム)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "リズム生成",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RhythmModeButton(
                        text = "オート",
                        isSelected = rhythmMode == com.example.justbeatit.model.RhythmMode.AUTO,
                        onClick = { onSelectRhythmMode(com.example.justbeatit.model.RhythmMode.AUTO) }
                    )
                    
                    RhythmModeButton(
                        text = "カスタム",
                        isSelected = rhythmMode == com.example.justbeatit.model.RhythmMode.CUSTOM,
                        onClick = { onSelectRhythmMode(com.example.justbeatit.model.RhythmMode.CUSTOM) }
                    )
                }
            }
            
            // メインアクションボタン
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 音量設定ボタン
                OutlinedButton(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .width(280.dp)
                        .height(48.dp)
                ) {
                    Text("音の大きさ設定")
                }

                Button(
                    onClick = onStartGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GameAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(280.dp)
                        .height(56.dp)
                ) {
                    Text(
                        text = "ゲームスタート",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // アプリ終了ボタン
                TextButton(
                    onClick = onExitApp,
                    modifier = Modifier.width(280.dp)
                ) {
                    Text(
                        text = "アプリ終了",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RhythmModeButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(136.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) GreatColor else GameSurface.copy(alpha = 0.6f))
            .border(
                width = 2.dp,
                color = if (isSelected) GreatColor else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
        )
    }
}


@Composable
private fun DifficultyButton(
    difficulty: Difficulty,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        when (difficulty) {
            Difficulty.EASY -> GoodColor
            Difficulty.NORMAL -> GreatColor
            Difficulty.HARD -> GameAccent
        }
    } else {
        GameSurface
    }
    
    val borderColor = when (difficulty) {
        Difficulty.EASY -> GoodColor
        Difficulty.NORMAL -> GreatColor
        Difficulty.HARD -> GameAccent
    }
    
    Box(
        modifier = Modifier
            .width(90.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor.copy(alpha = if (isSelected) 1f else 0.2f))
            .border(
                width = 2.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = difficulty.displayName,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
        )
    }
}
