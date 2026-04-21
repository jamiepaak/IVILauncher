package com.ivi.launcher.ui.osd

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.ivi.launcher.model.AlertOSDType
import com.ivi.launcher.model.OSDConfig
import com.ivi.launcher.service.OSDManager

/**
 * OSD 오버레이
 *
 * OSDManager.currentOsd 구독 → 우측 상단에 표시:
 *   - VolumeOSD     : 볼륨 슬라이더 (2초 후 자동 사라짐)
 *   - BrightnessOSD : 밝기 슬라이더 (2초 후 자동 사라짐)
 *   - AlertOSD      : 차량 경고 (탭으로 닫기)
 */
@Composable
fun OSDOverlay() {
    val manager = remember { OSDManager.getInstance() }
    val currentOsd by manager.currentOsd.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 56.dp, end = 24.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        AnimatedVisibility(
            visible = currentOsd != null,
            enter = slideInHorizontally { it } + fadeIn(),
            exit = slideOutHorizontally { it } + fadeOut()
        ) {
            when (val osd = currentOsd) {
                is OSDConfig.Volume     -> VolumeOSD(osd)
                is OSDConfig.Brightness -> BrightnessOSD(osd)
                is OSDConfig.Alert      -> AlertOSD(osd, manager)
                null                   -> Unit
            }
        }
    }
}

// ─── 볼륨 OSD ────────────────────────────────────────────────────────────────

@Composable
private fun VolumeOSD(config: OSDConfig.Volume) {
    OSDCard {
        Icon(
            imageVector = Icons.Filled.VolumeUp,
            contentDescription = "볼륨",
            modifier = Modifier.size(36.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text("볼륨", style = MaterialTheme.typography.labelMedium)
        LinearProgressIndicator(
            progress = { config.level.toFloat() / config.maxLevel },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "${config.level} / ${config.maxLevel}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─── 밝기 OSD ────────────────────────────────────────────────────────────────

@Composable
private fun BrightnessOSD(config: OSDConfig.Brightness) {
    OSDCard {
        Icon(
            imageVector = Icons.Filled.BrightnessHigh,
            contentDescription = "밝기",
            modifier = Modifier.size(36.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text("밝기", style = MaterialTheme.typography.labelMedium)
        LinearProgressIndicator(
            progress = { config.level.toFloat() / config.maxLevel },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "${config.level}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─── 차량 경고 OSD ───────────────────────────────────────────────────────────

@Composable
private fun AlertOSD(config: OSDConfig.Alert, manager: OSDManager) {
    val bgColor = when (config.alertType) {
        AlertOSDType.OVERSPEED -> Color(0xFFD32F2F)
        AlertOSDType.SEATBELT  -> Color(0xFFE65100)
        AlertOSDType.LOW_FUEL  -> Color(0xFFF57F17)
        AlertOSDType.GENERAL   -> MaterialTheme.colorScheme.error
    }
    Surface(
        modifier = Modifier
            .width(260.dp)
            .clickable { manager.dismiss() },
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = "경고",
                modifier = Modifier.size(32.dp),
                tint = Color.White
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    config.alertType.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Text(
                    config.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

// ─── 공통 OSD 카드 ───────────────────────────────────────────────────────────

@Composable
private fun OSDCard(content: @Composable Column.() -> Unit) {
    Surface(
        modifier = Modifier.width(180.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}
