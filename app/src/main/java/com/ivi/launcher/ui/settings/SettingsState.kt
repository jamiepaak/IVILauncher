package com.ivi.launcher.ui.settings

import com.ivi.launcher.model.BluetoothDeviceInfo
import com.ivi.launcher.model.WifiNetworkInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 설정 화면에서 공유하는 단일 상태 저장소 (싱글턴)
 */
class SettingsState private constructor() {

    // 디스플레이
    private val _brightness = MutableStateFlow(70)
    val brightness: StateFlow<Int> = _brightness.asStateFlow()
    fun setBrightness(v: Int) { _brightness.value = v.coerceIn(10, 100) }

    private val _nightMode = MutableStateFlow(false)
    val nightMode: StateFlow<Boolean> = _nightMode.asStateFlow()
    fun toggleNightMode() { _nightMode.value = !_nightMode.value }
    fun setNightMode(on: Boolean) { _nightMode.value = on }

    // 언어
    private val _language = MutableStateFlow("한국어")
    val language: StateFlow<String> = _language.asStateFlow()
    fun setLanguage(lang: String) { _language.value = lang }

    // Mock 블루투스 디바이스
    val bluetoothDevices: List<BluetoothDeviceInfo> = listOf(
        BluetoothDeviceInfo("iPhone 15 Pro", "AA:BB:CC:11:22:33", true, "phone"),
        BluetoothDeviceInfo("Galaxy Buds", "AA:BB:CC:44:55:66", false, "audio"),
        BluetoothDeviceInfo("Pixel Watch", "AA:BB:CC:77:88:99", false, "wearable")
    )

    // Mock Wi-Fi
    val wifiNetworks: List<WifiNetworkInfo> = listOf(
        WifiNetworkInfo("IVI_Home", 4, true, true),
        WifiNetworkInfo("Starbucks_WiFi", 3, false, false),
        WifiNetworkInfo("Office_5G", 2, true, false),
        WifiNetworkInfo("iPhone_Hotspot", 4, true, false)
    )

    companion object {
        @Volatile private var instance: SettingsState? = null
        fun getInstance(): SettingsState =
            instance ?: synchronized(this) {
                instance ?: SettingsState().also { instance = it }
            }
    }
}
