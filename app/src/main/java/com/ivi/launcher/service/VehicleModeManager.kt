package com.ivi.launcher.service

import android.content.Context
import android.content.Intent
import com.ivi.launcher.model.Gear
import com.ivi.launcher.util.DrivingMode
import com.ivi.launcher.util.IVIEvent
import com.ivi.launcher.util.IVIEventBus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 차량 모드 매니저
 *
 * 기어/속도에 따라 UI 정책을 자동 적용.
 * 모드 변경 시 IVIEventBus와 브로드캐스트 양쪽으로 알림.
 *
 * 사용 예:
 * ```kotlin
 * val manager = VehicleModeManager.getInstance(context)
 *
 * // Flow 구독
 * lifecycleScope.launch {
 *     manager.currentMode.collect { mode ->
 *         when (mode) {
 *             DrivingMode.PARKED  -> showFullUI()
 *             DrivingMode.DRIVING -> showSimplifiedUI()
 *             DrivingMode.REVERSE -> showRearCamera()
 *         }
 *     }
 * }
 * ```
 */
class VehicleModeManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val vehicleData = VehicleDataService.getInstance()

    private val _currentMode = MutableStateFlow(DrivingMode.PARKED)

    /** 현재 주행 모드 Flow */
    val currentMode: StateFlow<DrivingMode> = _currentMode.asStateFlow()

    /** 현재 주행 모드 (동기 접근) */
    val mode: DrivingMode get() = _currentMode.value

    init {
        observeVehicleState()
    }

    /** VehicleDataService 구독하여 모드 자동 계산 */
    private fun observeVehicleState() {
        scope.launch {
            vehicleData.vehicleState.collect { state ->
                val newMode = calculateMode(state.gear, state.speedKmh)
                if (newMode != _currentMode.value) {
                    _currentMode.value = newMode
                    broadcastModeChanged(newMode)
                    IVIEventBus.emit(IVIEvent.ModeChanged(newMode))
                }
            }
        }
    }

    /**
     * 기어와 속도로 주행 모드 결정
     *
     * - 기어 R → REVERSE
     * - 속도 5km/h 이상 → DRIVING
     * - 나머지 → PARKED
     */
    private fun calculateMode(gear: Gear, speedKmh: Int): DrivingMode = when {
        gear == Gear.R -> DrivingMode.REVERSE
        speedKmh >= 5 -> DrivingMode.DRIVING
        else -> DrivingMode.PARKED
    }

    /**
     * 모드 변경 브로드캐스트 발송
     * 다른 앱(별도 프로세스)에서 수신 가능.
     */
    private fun broadcastModeChanged(mode: DrivingMode) {
        val intent = Intent(ACTION_DRIVING_MODE_CHANGED).apply {
            putExtra(EXTRA_MODE, mode.name)
            setPackage(context.packageName)
        }
        context.sendBroadcast(intent)
    }

    companion object {
        /** 주행 모드 변경 브로드캐스트 액션 */
        const val ACTION_DRIVING_MODE_CHANGED = "com.ivi.action.DRIVING_MODE_CHANGED"

        /** 브로드캐스트 Extra 키: 모드 이름 (DrivingMode.name) */
        const val EXTRA_MODE = "mode"

        @Volatile private var instance: VehicleModeManager? = null

        fun getInstance(context: Context): VehicleModeManager =
            instance ?: synchronized(this) {
                instance ?: VehicleModeManager(context.applicationContext).also { instance = it }
            }
    }
}
