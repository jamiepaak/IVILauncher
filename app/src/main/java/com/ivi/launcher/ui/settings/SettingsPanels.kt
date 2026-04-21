package com.ivi.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ivi.launcher.model.BluetoothDeviceInfo
import com.ivi.launcher.model.WifiNetworkInfo
import com.ivi.launcher.service.VehicleDataService
import com.ivi.launcher.ui.audio.VolumeMixer

// -------------------------------------------------------------------
// 디스플레이
// -------------------------------------------------------------------
@Composable
fun DisplaySettings() {
    val state = SettingsState.getInstance()
    val brightness by state.brightness.collectAsState()
    val nightMode by state.nightMode.collectAsState()

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("디스플레이", style = MaterialTheme.typography.titleLarge)

        SettingCard {
            Text("밝기", style = MaterialTheme.typography.titleMedium)
            Text("$brightness %", style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = brightness.toFloat(),
                onValueChange = { state.setBrightness(it.toInt()) },
                valueRange = 10f..100f
            )
        }

        SettingCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("야간 모드", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "어두운 환경에서 주황빛 색상으로 눈부심 최소화",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = nightMode,
                    onCheckedChange = { state.setNightMode(it) }
                )
            }
        }
    }
}

// -------------------------------------------------------------------
// 사운드 (볼륨 믹서)
// -------------------------------------------------------------------
@Composable
fun SoundSettings() {
    VolumeMixer()
}

// -------------------------------------------------------------------
// 블루투스
// -------------------------------------------------------------------
@Composable
fun BluetoothSettings() {
    val state = SettingsState.getInstance()
    var btOn by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("블루투스", style = MaterialTheme.typography.titleLarge)

        SettingCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Bluetooth, null, tint = MaterialTheme.colorScheme.primary)
                Text("블루투스",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 12.dp).weight(1f))
                Switch(checked = btOn, onCheckedChange = { btOn = it })
            }
        }

        if (btOn) {
            Text("페어링된 기기",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.bluetoothDevices.forEach { BluetoothDeviceRow(it) }
        }
    }
}

@Composable
private fun BluetoothDeviceRow(device: BluetoothDeviceInfo) {
    val icon = when (device.type) {
        "phone" -> Icons.Filled.PhoneAndroid
        "audio" -> Icons.Filled.Headphones
        "wearable" -> Icons.Filled.Watch
        else -> Icons.Filled.Bluetooth
    }
    SettingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(device.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    device.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (device.connected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    "연결됨",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// -------------------------------------------------------------------
// Wi-Fi
// -------------------------------------------------------------------
@Composable
fun WifiSettings() {
    val state = SettingsState.getInstance()
    var wifiOn by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Wi-Fi", style = MaterialTheme.typography.titleLarge)

        SettingCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Wifi, null, tint = MaterialTheme.colorScheme.primary)
                Text("Wi-Fi",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 12.dp).weight(1f))
                Switch(checked = wifiOn, onCheckedChange = { wifiOn = it })
            }
        }

        if (wifiOn) {
            Text("사용 가능한 네트워크",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.wifiNetworks.forEach { WifiRow(it) }
        }
    }
}

@Composable
private fun WifiRow(network: WifiNetworkInfo) {
    val icon = if (network.signalStrength >= 3) Icons.Filled.SignalWifi4Bar
               else Icons.Filled.Wifi

    SettingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(network.ssid, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (network.isConnected) "연결됨" else "신호 세기 ${network.signalStrength}/4",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (network.isConnected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (network.isSecured) {
                Icon(Icons.Filled.Lock, "보안", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// -------------------------------------------------------------------
// 차량 정보
// -------------------------------------------------------------------
@Composable
fun VehicleSettings() {
    val vehicle by VehicleDataService.getInstance().vehicleState.collectAsState()

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("차량 정보", style = MaterialTheme.typography.titleLarge)
        SettingCard {
            InfoRow("모델", "IVI Demo Vehicle")
            HorizontalDivider()
            InfoRow("VIN", "WVW1Z1Z1Z1Z123456")
            HorizontalDivider()
            InfoRow("주행거리", "${vehicle.odometerKm} km")
            HorizontalDivider()
            InfoRow("연료/배터리", "${vehicle.fuelPercent} %")
            HorizontalDivider()
            InfoRow("외부 온도", "${vehicle.outsideTempC} °C")
            HorizontalDivider()
            InfoRow("현재 기어", vehicle.gear.display)
            HorizontalDivider()
            InfoRow("현재 속도", "${vehicle.speedKmh} km/h")
            HorizontalDivider()
            InfoRow("엔진/모터 RPM", "${vehicle.rpm}")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

// -------------------------------------------------------------------
// 시스템
// -------------------------------------------------------------------
@Composable
fun SystemSettings() {
    val state = SettingsState.getInstance()
    val language by state.language.collectAsState()
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("시스템", style = MaterialTheme.typography.titleLarge)

        SettingCard {
            Text("언어", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("한국어", "English", "日本語").forEach { lang ->
                    LanguageChip(
                        label = lang,
                        selected = lang == language,
                        onClick = { state.setLanguage(lang) }
                    )
                }
            }
        }

        SettingCard {
            Column {
                Text("초기화", style = MaterialTheme.typography.titleMedium)
                Text(
                    "모든 사용자 설정을 공장 출고 상태로 되돌립니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionButton(
                        label = if (showResetConfirm) "취소" else "초기화",
                        danger = !showResetConfirm,
                        onClick = { showResetConfirm = !showResetConfirm }
                    )
                    if (showResetConfirm) {
                        ActionButton(
                            label = "확인",
                            danger = true,
                            onClick = {
                                state.setBrightness(70)
                                state.setNightMode(false)
                                state.setLanguage("한국어")
                                showResetConfirm = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primary
             else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary
             else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

@Composable
private fun ActionButton(label: String, danger: Boolean, onClick: () -> Unit) {
    val bg = if (danger) MaterialTheme.colorScheme.error
             else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (danger) MaterialTheme.colorScheme.onError
             else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

// -------------------------------------------------------------------
// 공통 카드 컨테이너
// -------------------------------------------------------------------
@Composable
private fun SettingCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}
