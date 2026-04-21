package com.ivi.launcher.service

import com.ivi.launcher.model.AlertOSDType
import com.ivi.launcher.model.OSDConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * OSD(On-Screen Display) 매니저
 *
 * - 볼륨/밝기: 2초 표시 후 자동 fade-out
 * - 차량 경고: dismiss() 호출 전까지 유지
 * - 중복 방지: 동일 타입 재요청 시 타이머 리셋
 */
class OSDManager private constructor() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val _currentOsd = MutableStateFlow<OSDConfig?>(null)
    val currentOsd: StateFlow<OSDConfig?> = _currentOsd.asStateFlow()

    // 자동 숨김 타이머 (볼륨/밝기용)
    private var hideJob: Job? = null

    /** 볼륨 OSD 표시 (2초 후 자동 숨김) */
    fun showVolume(level: Int, maxLevel: Int = 15) {
        show(OSDConfig.Volume(level, maxLevel), autoHide = true)
    }

    /** 밝기 OSD 표시 (2초 후 자동 숨김) */
    fun showBrightness(level: Int, maxLevel: Int = 100) {
        show(OSDConfig.Brightness(level, maxLevel), autoHide = true)
    }

    /** 차량 경고 OSD 표시 (수동 dismiss 필요) */
    fun showAlert(alertType: AlertOSDType, message: String) {
        show(OSDConfig.Alert(alertType, message), autoHide = false)
    }

    private fun show(config: OSDConfig, autoHide: Boolean) {
        // 이전 타이머 취소 (중복 방지 — 타이머 리셋)
        hideJob?.cancel()
        _currentOsd.value = config
        if (autoHide) {
            hideJob = scope.launch {
                delay(2000L)
                _currentOsd.value = null
            }
        }
    }

    /** OSD 강제 닫기 */
    fun dismiss() {
        hideJob?.cancel()
        _currentOsd.value = null
    }

    companion object {
        @Volatile private var instance: OSDManager? = null
        fun getInstance(): OSDManager =
            instance ?: synchronized(this) {
                instance ?: OSDManager().also { instance = it }
            }
    }
}
