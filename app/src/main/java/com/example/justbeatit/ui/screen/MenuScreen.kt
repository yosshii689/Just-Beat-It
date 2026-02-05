package com.example.justbeatit.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左側：タイトルとロゴ
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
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
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // ゲーム説明
                Text(
                    text = "音楽の代わりにリズムを感じよう\nノーツに合わせてドラムを叩け！",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    lineHeight = 24.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            
            // 右側：設定とスタート
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = 16.dp)
            ) {
                // 上部：難易度選択
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "難易度",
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
                                onClick = { onSelectDifficulty(difficulty) }
                            )
                        }
                    }
                }
                
                // 中部：音量設定ボタン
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
                
                // 下部：ゲーム開始ボタンと終了ボタン
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
