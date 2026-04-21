package com.ivi.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ivi.launcher.ui.statusbar.StatusBar

/**
 * 설정 화면 — 좌측 카테고리 네비게이션 + 우측 상세 영역
 */

private enum class SettingsCategory(val title: String, val icon: ImageVector) {
    DISPLAY("디스플레이", Icons.Filled.DisplaySettings),
    SOUND("사운드", Icons.Filled.VolumeUp),
    BLUETOOTH("블루투스", Icons.Filled.Bluetooth),
    WIFI("Wi-Fi", Icons.Filled.Wifi),
    VEHICLE("차량 정보", Icons.Filled.DirectionsCar),
    SYSTEM("시스템", Icons.Filled.Tune)
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var selected by remember { mutableStateOf(SettingsCategory.DISPLAY) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        StatusBar()

        // 상단 타이틀바
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "뒤로")
            }
            Text(
                text = "설정",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // 좌측 카테고리 + 우측 상세
        Row(modifier = Modifier.fillMaxSize()) {
            // 좌측 네비게이션
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(260.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SettingsCategory.values().forEach { cat ->
                    CategoryItem(
                        category = cat,
                        selected = cat == selected,
                        onClick = { selected = cat }
                    )
                }
            }

            // 우측 상세
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                when (selected) {
                    SettingsCategory.DISPLAY -> DisplaySettings()
                    SettingsCategory.SOUND -> SoundSettings()
                    SettingsCategory.BLUETOOTH -> BluetoothSettings()
                    SettingsCategory.WIFI -> WifiSettings()
                    SettingsCategory.VEHICLE -> VehicleSettings()
                    SettingsCategory.SYSTEM -> SystemSettings()
                }
            }
        }
    }
}

@Composable
private fun CategoryItem(
    category: SettingsCategory,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer
             else MaterialTheme.colorScheme.surface
    val fg = if (selected) MaterialTheme.colorScheme.primary
             else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleMedium,
            color = fg
        )
    }
}
