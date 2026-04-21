package com.ivi.launcher.ui.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ivi.launcher.service.VehicleDataService
import com.ivi.launcher.ui.theme.IVIColors

/**
 * 내비게이션 MapView 자리표시자 (Placeholder)
 * - 실제 지도 라이브러리 대신 그리드 형태로 그려 맵처럼 보이게 함
 * - 차량 속도, 기어, 주행거리 HUD 표시
 */
@Composable
fun MapPlaceholder(modifier: Modifier = Modifier) {
    val vehicle by VehicleDataService.getInstance().vehicleState.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E2A38))
    ) {
        // 맵 그리드 배경
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridColor = Color(0x33FFFFFF)
            val step = 60f
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }

            // 가짜 도로(대각선)
            drawLine(
                color = IVIColors.Blue,
                start = Offset(size.width * 0.1f, size.height * 0.85f),
                end = Offset(size.width * 0.9f, size.height * 0.15f),
                strokeWidth = 14f
            )
        }

        // 내 위치 마커 (화면 하단 중앙)
        Icon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = null,
            tint = IVIColors.Blue,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )

        // 상단 안내 카드
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Navigation,
                    contentDescription = null,
                    tint = IVIColors.Blue,
                    modifier = Modifier.size(36.dp)
                )
                Column {
                    Text("300m 앞 우회전", style = MaterialTheme.typography.titleLarge)
                    Text("강남대로 → 테헤란로",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 하단 좌측 HUD
        Card(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.BottomStart),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${vehicle.speedKmh}",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("km/h", style = MaterialTheme.typography.labelLarge)
                }
                Text("기어 ${vehicle.gear.display}  ·  ${vehicle.odometerKm} km",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
