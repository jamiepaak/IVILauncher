package com.ivi.launcher.ui.notification

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ivi.launcher.model.BannerConfig
import com.ivi.launcher.service.VehicleEventMonitor

/**
 * 상단 알림 배너 오버레이
 *
 * VehicleEventMonitor.banner 구독 → 상단에서 슬라이드 인/아웃:
 *   - IncomingCallBanner  : 수신 전화 (수신/거절 버튼)
 *   - MessageBanner       : 메시지 미리보기
 *   - VehicleAlertBanner  : 차량 경고 (긴급 시 빨간 배경)
 */
@Composable
fun NotificationBannerOverlay() {
    val monitor = remember { VehicleEventMonitor.getInstance() }
    val banner by monitor.banner.collectAsState()

    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically { -it },
        exit  = slideOutVertically { -it }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp)
                .padding(top = 56.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val b = banner) {
                is BannerConfig.IncomingCall -> IncomingCallBanner(b) { monitor.dismissBanner() }
                is BannerConfig.Message      -> MessageBanner(b)      { monitor.dismissBanner() }
                is BannerConfig.VehicleAlert -> VehicleAlertBanner(b) { monitor.dismissBanner() }
                null -> Unit
            }
        }
    }
}

// ─── 수신 전화 배너 ──────────────────────────────────────────────────────────

@Composable
private fun IncomingCallBanner(config: BannerConfig.IncomingCall, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 발신자 정보
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Filled.Phone,
                    contentDescription = "전화",
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        "수신 전화",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(config.callerName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        config.callerNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // 수신/거절 버튼
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                ) { Text("수신") }
                OutlinedButton(onClick = onDismiss) { Text("거절") }
            }
        }
    }
}

// ─── 메시지 배너 ─────────────────────────────────────────────────────────────

@Composable
private fun MessageBanner(config: BannerConfig.Message, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 12.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Filled.Message,
                contentDescription = "메시지",
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(config.sender, style = MaterialTheme.typography.titleSmall)
                Text(
                    config.preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, "닫기")
            }
        }
    }
}

// ─── 차량 경고 배너 ──────────────────────────────────────────────────────────

@Composable
private fun VehicleAlertBanner(config: BannerConfig.VehicleAlert, onDismiss: () -> Unit) {
    val bgColor = if (config.isUrgent) Color(0xFFB71C1C)
                  else MaterialTheme.colorScheme.errorContainer
    val textColor = if (config.isUrgent) Color.White
                    else MaterialTheme.colorScheme.onErrorContainer

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        tonalElevation = 12.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = "경고",
                modifier = Modifier.size(28.dp),
                tint = textColor
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(config.title, style = MaterialTheme.typography.titleSmall, color = textColor)
                Text(
                    config.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, "닫기", tint = textColor)
            }
        }
    }
}
