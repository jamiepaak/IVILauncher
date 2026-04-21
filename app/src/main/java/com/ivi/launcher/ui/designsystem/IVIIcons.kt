package com.ivi.launcher.ui.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Battery0Bar
import androidx.compose.material.icons.filled.Battery1Bar
import androidx.compose.material.icons.filled.Battery3Bar
import androidx.compose.material.icons.filled.Battery5Bar
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneDisabled
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * IVI 차량용 아이콘 상수
 *
 * Material Icons를 차량 도메인별로 분류하여 제공.
 *
 * 사용 예:
 * ```kotlin
 * Icon(imageVector = IVIIcons.Navigation.map, contentDescription = "지도")
 * Icon(imageVector = IVIIcons.Media.play, contentDescription = "재생")
 * ```
 */
object IVIIcons {

    // ──────────────── 내비게이션 ────────────────
    object Navigation {
        val map: ImageVector get() = Icons.Filled.Map
        val navigate: ImageVector get() = Icons.Filled.Navigation
        val car: ImageVector get() = Icons.Filled.DirectionsCar
        val speedometer: ImageVector get() = Icons.Filled.Speed
        val arrowUp: ImageVector get() = Icons.Filled.KeyboardArrowUp
        val arrowDown: ImageVector get() = Icons.Filled.KeyboardArrowDown
        val arrowLeft: ImageVector get() = Icons.Filled.KeyboardArrowLeft
        val arrowRight: ImageVector get() = Icons.Filled.KeyboardArrowRight
    }

    // ──────────────── 미디어 ────────────────
    object Media {
        val play: ImageVector get() = Icons.Filled.PlayArrow
        val pause: ImageVector get() = Icons.Filled.Pause
        val next: ImageVector get() = Icons.Filled.SkipNext
        val previous: ImageVector get() = Icons.Filled.SkipPrevious
        val music: ImageVector get() = Icons.Filled.MusicNote
        val speaker: ImageVector get() = Icons.Filled.Speaker
        val radio: ImageVector get() = Icons.Filled.RadioButtonChecked
        val volumeUp: ImageVector get() = Icons.Filled.VolumeUp
        val volumeDown: ImageVector get() = Icons.Filled.VolumeDown
        val volumeMute: ImageVector get() = Icons.Filled.VolumeMute
        val volumeOff: ImageVector get() = Icons.Filled.VolumeOff
    }

    // ──────────────── 전화 ────────────────
    object Phone {
        val call: ImageVector get() = Icons.Filled.Call
        val callEnd: ImageVector get() = Icons.Filled.CallEnd
        val phoneDisabled: ImageVector get() = Icons.Filled.PhoneDisabled
        val contacts: ImageVector get() = Icons.Filled.Contacts
        val message: ImageVector get() = Icons.Filled.Message
        val mic: ImageVector get() = Icons.Filled.Mic
        val micOff: ImageVector get() = Icons.Filled.MicOff
    }

    // ──────────────── 블루투스 ────────────────
    object Bluetooth {
        val enabled: ImageVector get() = Icons.Filled.Bluetooth
        val connected: ImageVector get() = Icons.Filled.BluetoothConnected
        val disabled: ImageVector get() = Icons.Filled.BluetoothDisabled
    }

    // ──────────────── WiFi ────────────────
    object Wifi {
        val on: ImageVector get() = Icons.Filled.Wifi
        val off: ImageVector get() = Icons.Filled.WifiOff
    }

    // ──────────────── 배터리/연료 ────────────────
    object Energy {
        val batteryFull: ImageVector get() = Icons.Filled.BatteryFull
        val battery5: ImageVector get() = Icons.Filled.Battery5Bar
        val battery3: ImageVector get() = Icons.Filled.Battery3Bar
        val battery1: ImageVector get() = Icons.Filled.Battery1Bar
        val battery0: ImageVector get() = Icons.Filled.Battery0Bar
        val evStation: ImageVector get() = Icons.Filled.EvStation
        val gasStation: ImageVector get() = Icons.Filled.LocalGasStation

        /** 배터리 퍼센트에 따른 아이콘 선택 */
        fun batteryByPercent(percent: Int): ImageVector = when {
            percent >= 80 -> batteryFull
            percent >= 60 -> battery5
            percent >= 40 -> battery3
            percent >= 20 -> battery1
            else -> battery0
        }
    }

    // ──────────────── 시스템 ────────────────
    object System {
        val home: ImageVector get() = Icons.Filled.Home
        val settings: ImageVector get() = Icons.Filled.Settings
        val search: ImageVector get() = Icons.Filled.Search
        val back: ImageVector get() = Icons.Filled.ArrowBack
        val close: ImageVector get() = Icons.Filled.Close
        val check: ImageVector get() = Icons.Filled.Check
        val warning: ImageVector get() = Icons.Filled.Warning
        val thermostat: ImageVector get() = Icons.Filled.Thermostat
        val dayMode: ImageVector get() = Icons.Filled.LightMode
        val nightMode: ImageVector get() = Icons.Filled.DarkMode
    }
}
