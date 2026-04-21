package com.ivi.launcher.ui.statusbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ivi.launcher.service.NotificationService

/**
 * 상단 StatusBar
 *
 * 구성:
 *   좌측 — 시계 + 차량 상태
 *   중앙 — 알림(있는 경우)
 *   우측 — 블루투스 / 볼륨 / 알림 아이콘
 */
@Composable
fun StatusBar(modifier: Modifier = Modifier) {
    val notifications by NotificationService.getInstance().notifications.collectAsState()
    val btConnected = remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        // 좌측: 시계 + 차량 상태
        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Clock()
            VehicleStatusView()
        }

        // 중앙: 가장 최근 알림 타이틀
        if (notifications.isNotEmpty()) {
            Text(
                text = notifications.first().title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 우측: 블루투스 / 볼륨 / 알림
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = if (btConnected.value) Icons.Filled.BluetoothConnected else Icons.Filled.Bluetooth,
                contentDescription = "블루투스",
                modifier = Modifier.size(22.dp),
                tint = if (btConnected.value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
            )
            Icon(
                imageVector = Icons.Filled.VolumeUp,
                contentDescription = "볼륨",
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.onBackground
            )
            Icon(
                imageVector = if (notifications.isEmpty()) Icons.Filled.Notifications
                              else Icons.Filled.NotificationsActive,
                contentDescription = "알림",
                modifier = Modifier.size(22.dp),
                tint = if (notifications.isEmpty()) MaterialTheme.colorScheme.onBackground
                       else MaterialTheme.colorScheme.primary
            )
        }
    }
}
