package com.ivi.launcher.ui.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 후방 카메라 전체화면 오버레이
 *
 * 기어 R 진입 시 LauncherScreen 레이어 2로 표시됨.
 * 실제 AOSP에서는 Camera2 API / SurfaceView로 카메라 피드를 표시.
 * 여기서는 Mock UI로 구현.
 */
@Composable
fun RearCameraOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Mock 카메라 뷰 (실제 구현 시 AndroidView + SurfaceHolder로 교체)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "📷",
                fontSize = 64.sp
            )
            Text(
                text = "후방 카메라",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Camera2 API / CarEvsService 연동 예정",
                color = Color.White.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // 주차 가이드라인 (Mock)
        ParkingGuideLines()

        // 기어 표시
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFD32F2F)
        ) {
            Text(
                text = " R ",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

/** 주차 가이드라인 Mock (실제 구현 시 Canvas로 그리기) */
@Composable
private fun ParkingGuideLines() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp, start = 120.dp, end = 120.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = "— — — — — 주차 가이드 — — — — —",
            color = Color(0xFF4CAF50).copy(alpha = 0.7f),
            fontSize = 14.sp
        )
    }
}
