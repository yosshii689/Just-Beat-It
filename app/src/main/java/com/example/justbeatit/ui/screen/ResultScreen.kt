package com.example.justbeatit.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.justbeatit.ui.theme.*

/**
 * 結果画面
 * 横画面対応: BoxWithConstraintsでレイアウトを切り替え
 */
@Composable
fun ResultScreen(
    score: Int,
    maxCombo: Int,
    perfectCount: Int,
    greatCount: Int,
    goodCount: Int,
    missCount: Int,
    accuracy: Float,
    onRetry: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GameBackground, GameSurface)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // 画面の向きを判定（幅が高さより十分大きい場合は横画面とみなす）
        val isLandscape = maxWidth > maxHeight * 1.2f
        
        if (isLandscape) {
            // 横画面レイアウト: 左右分割
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左側: ランクとスコア
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f)
                ) {
                    ResultTitleAndScore(score, accuracy)
                }
                
                // 右側: 詳細とボタン
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    ResultStats(maxCombo, accuracy, perfectCount, greatCount, goodCount, missCount)
                    ResultButtons(onRetry, onBackToMenu)
                }
            }
        } else {
            // 縦画面レイアウト: 上下配置（既存のレイアウト）
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "RESULT",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = GameAccent
                )
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SCORE",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "%,d".format(score),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                val rank = getRank(accuracy)
                val rankColor = getRankColor(rank)
                
                Text(
                    text = rank,
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = rankColor
                )
                
                // 詳細統計
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResultStatRow("PERFECT", perfectCount, PerfectColor)
                        ResultStatRow("GREAT", greatCount, GreatColor)
                        ResultStatRow("GOOD", goodCount, GoodColor)
                        ResultStatRow("MISS", missCount, MissColor)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResultStatRow("MAX COMBO", maxCombo, GameAccent)
                        ResultStatRow("ACCURACY", "%.1f%%".format(accuracy), Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                ResultButtons(onRetry, onBackToMenu)
            }
        }
    }
}

// --- Helper Composables ---

@Composable
private fun ResultTitleAndScore(score: Int, accuracy: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "RESULT",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = GameAccent
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "SCORE",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.6f)
        )
        Text(
            text = "%,d".format(score),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        val rank = getRank(accuracy)
        val rankColor = getRankColor(rank)
        
        Text(
            text = rank,
            fontSize = 80.sp,
            fontWeight = FontWeight.Bold,
            color = rankColor
        )
    }
}

@Composable
private fun ResultStats(
    maxCombo: Int, 
    accuracy: Float, 
    perfectCount: Int, 
    greatCount: Int, 
    goodCount: Int, 
    missCount: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ResultStatRow("PERFECT", perfectCount, PerfectColor)
            ResultStatRow("GREAT", greatCount, GreatColor)
            ResultStatRow("GOOD", goodCount, GoodColor)
            ResultStatRow("MISS", missCount, MissColor)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ResultStatRow("MAX COMBO", maxCombo, GameAccent)
            ResultStatRow("ACCURACY", "%.1f%%".format(accuracy), Color.White)
        }
    }
}

@Composable
private fun ResultButtons(onRetry: () -> Unit, onBackToMenu: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Button(
            onClick = onBackToMenu,
            colors = ButtonDefaults.buttonColors(
                containerColor = GameSurface
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .width(140.dp)
                .height(48.dp)
        ) {
            Text(text = "メニュー", fontSize = 14.sp)
        }
        
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = GameAccent
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .width(140.dp)
                .height(48.dp)
        ) {
            Text(
                text = "リトライ",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ResultStatRow(
    label: String,
    value: Int,
    color: Color
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.width(160.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
        Text(
            text = value.toString(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ResultStatRow(
    label: String,
    value: String,
    color: Color
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.width(160.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

private fun getRank(accuracy: Float): String {
    return when {
        accuracy >= 95f -> "S"
        accuracy >= 90f -> "A"
        accuracy >= 80f -> "B"
        accuracy >= 70f -> "C"
        else -> "D"
    }
}

private fun getRankColor(rank: String): Color {
    return when (rank) {
        "S" -> PerfectColor
        "A" -> GreatColor
        "B" -> GoodColor
        else -> Color.White.copy(alpha = 0.7f)
    }
}
