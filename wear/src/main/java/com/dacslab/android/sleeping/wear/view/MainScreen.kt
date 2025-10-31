package com.dacslab.android.sleeping.wear.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*

@Composable
fun MainScreen(
    measurementText: String,
    isMeasuring: Boolean,
    onStartStopClick: () -> Unit
) {
    Scaffold(
        timeText = { TimeText() },
        positionIndicator = {},
        vignette = {},
        modifier = Modifier.background(Color.Black) // 배경색 검정
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black), // 배경 검정 (다시 한 번 적용)
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFFFFE082),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp)) // 아이콘과 텍스트 사이 여백
                    Text(
                        text = "수면 측정",
                        style = MaterialTheme.typography.caption1,
                        color = Color(0xFFFFE082),
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onStartStopClick,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Color(0xFFFFE082),
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth(0.8f) // 화면 폭의 80%까지 채움
                        .height(48.dp) // 버튼 높이 조절 (선택)
                ) {
                    Text(
                        text = if (isMeasuring) "중단" else "시작",
                        style = MaterialTheme.typography.button,
                        fontSize = 20.sp
                    )
                }
            }
        }
    }
}

