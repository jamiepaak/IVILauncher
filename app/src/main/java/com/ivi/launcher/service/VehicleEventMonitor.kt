package com.ivi.launcher.service

import com.ivi.launcher.model.AlertOSDType
import com.ivi.launcher.model.BannerConfig
import com.ivi.launcher.model.Gear
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * 차량 이벤트 모니터
 *
 * VehicleDataService 구독 → 이벤트 발생 시 OSDManager / PopupManager / 배너 트리거:
 *   - 기어 R      → 후방 카메라 전체화면
 *   - 속도 >120   → 과속 경고 OSD + 배너
 *   - 연료 ≤10%  → 저연료 알림 OSD + 배너
 *   - 안전벨트 OFF → 경고 OSD
 */
class VehicleEventMonitor private constructor() {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val vehicleService = VehicleDataService.getInstance()
    private val osdManager = OSDManager.getInstance()

    /** 후방 카메라 전체화면 표시 여부 */
    private val _showRearCamera = MutableStateFlow(false)
    val showRearCamera: StateFlow<Boolean> = _showRearCamera.asStateFlow()

    /** 상단 배너 (null이면 숨김) */
    private val _banner = MutableStateFlow<BannerConfig?>(null)
    val banner: StateFlow<BannerConfig?> = _banner.asStateFlow()

    // 경고 중복 발생 방지 플래그
    private var speedWarningActive = false
    private var fuelWarningActive = false
    private var seatbeltWarningActive = false

    init {
        monitorGear()
        monitorSpeed()
        monitorFuel()
        monitorSeatbelt()
    }

    /** 기어 R 진입 시 후방 카메라 활성화 */
    private fun monitorGear() {
        scope.launch {
            vehicleService.vehicleState
                .map { it.gear }
                .distinctUntilChanged()
                .collect { gear ->
                    _showRearCamera.value = (gear == Gear.R)
                }
        }
    }

    /** 속도 120km/h 초과 → 과속 경고 */
    private fun monitorSpeed() {
        scope.launch {
            vehicleService.vehicleState
                .map { it.speedKmh }
                .distinctUntilChanged()
                .collect { speed ->
                    if (speed > 120 && !speedWarningActive) {
                        speedWarningActive = true
                        osdManager.showAlert(AlertOSDType.OVERSPEED, "현재 속도: ${speed}km/h")
                        _banner.value = BannerConfig.VehicleAlert(
                            title = "과속 경고",
                            message = "현재 속도 ${speed}km/h — 제한 속도를 준수하세요",
                            isUrgent = true
                        )
                    } else if (speed <= 120 && speedWarningActive) {
                        speedWarningActive = false
                        osdManager.dismiss()
                    }
                }
        }
    }

    /** 연료 10% 이하 → 저연료 알림 */
    private fun monitorFuel() {
        scope.launch {
            vehicleService.vehicleState
                .map { it.fuelPercent }
                .distinctUntilChanged()
                .collect { fuel ->
                    if (fuel <= 10 && !fuelWarningActive) {
                        fuelWarningActive = true
                        osdManager.showAlert(AlertOSDType.LOW_FUEL, "연료 ${fuel}% 남음")
                        _banner.value = BannerConfig.VehicleAlert(
                            title = "연료 부족",
                            message = "연료가 ${fuel}% 남았습니다. 주유소를 방문하세요."
                        )
                    } else if (fuel > 10 && fuelWarningActive) {
                        fuelWarningActive = false
                    }
                }
        }
    }

    /** 안전벨트 미착용 → 경고 */
    private fun monitorSeatbelt() {
        scope.launch {
            vehicleService.vehicleState
                .map { it.isSeatbeltOn }
                .distinctUntilChanged()
                .collect { isSeatbeltOn ->
                    if (!isSeatbeltOn && !seatbeltWarningActive) {
                        seatbeltWarningActive = true
                        osdManager.showAlert(AlertOSDType.SEATBELT, "안전벨트를 착용하세요")
                    } else if (isSeatbeltOn && seatbeltWarningActive) {
                        seatbeltWarningActive = false
                        osdManager.dismiss()
                    }
                }
        }
    }

    /** 배너 수동 닫기 */
    fun dismissBanner() {
        _banner.value = null
    }

    companion object {
        @Volatile private var instance: VehicleEventMonitor? = null
        fun getInstance(): VehicleEventMonitor =
            instance ?: synchronized(this) {
                instance ?: VehicleEventMonitor().also { instance = it }
            }
    }
}
