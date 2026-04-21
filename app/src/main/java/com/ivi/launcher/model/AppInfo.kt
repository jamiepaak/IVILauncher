package com.ivi.launcher.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.ivi.launcher.util.Constants

/**
 * Dock 또는 런처에 표시되는 앱 정보
 */
data class AppInfo(
    val id: String,
    val label: String,
    val icon: ImageVector
) {
    companion object {
        val DOCK_APPS = listOf(
            AppInfo(Constants.APP_ID_HOME, "홈", Icons.Filled.Home),
            AppInfo(Constants.APP_ID_NAV, "내비", Icons.Filled.Map),
            AppInfo(Constants.APP_ID_MEDIA, "미디어", Icons.Filled.LibraryMusic),
            AppInfo(Constants.APP_ID_PHONE, "전화", Icons.Filled.Phone),
            AppInfo(Constants.APP_ID_SETTINGS, "설정", Icons.Filled.Settings),
            AppInfo(Constants.APP_ID_HVAC, "에어컨", Icons.Filled.AcUnit)
        )
    }
}

/**
 * 블루투스 디바이스 정보 (mock)
 */
data class BluetoothDeviceInfo(
    val name: String,
    val address: String,
    val connected: Boolean,
    val type: String // "phone", "audio" 등
)

/**
 * Wi-Fi 네트워크 정보 (mock)
 */
data class WifiNetworkInfo(
    val ssid: String,
    val signalStrength: Int, // 0~4
    val isSecured: Boolean,
    val isConnected: Boolean
)
