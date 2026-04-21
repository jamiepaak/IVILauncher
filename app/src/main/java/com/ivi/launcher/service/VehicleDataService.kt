package com.ivi.launcher.service

import com.ivi.launcher.model.Gear
import com.ivi.launcher.model.HvacState
import com.ivi.launcher.model.VehicleState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * 차량 데이터 서비스 (Mock)
 *
 * 실제 Automotive OS에서는 CarPropertyManager 로부터 값을 수신:
 *   - VehiclePropertyIds.PERF_VEHICLE_SPEED
 *   - VehiclePropertyIds.ENGINE_RPM
 *   - VehiclePropertyIds.FUEL_LEVEL / EV_BATTERY_LEVEL
 *   - VehiclePropertyIds.ENV_OUTSIDE_TEMPERATURE
 *   - VehiclePropertyIds.GEAR_SELECTION
 *   - VehiclePropertyIds.HVAC_* (SET/GET)
 *
 * 본 클래스는 주기적으로 가짜 값을 업데이트.
 */
class VehicleDataService private constructor() {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // 차량 상태
    private val _vehicleState = MutableStateFlow(VehicleState())
    val vehicleState: StateFlow<VehicleState> = _vehicleState.asStateFlow()

    // HVAC 상태
    private val _hvacState = MutableStateFlow(HvacState())
    val hvacState: StateFlow<HvacState> = _hvacState.asStateFlow()

    init {
        startMockDataLoop()
    }

    /**
     * Mock 데이터 주기적 업데이트
     */
    private fun startMockDataLoop() {
        scope.launch {
            while (true) {
                delay(1000L)
                _vehicleState.update { current ->
                    val newSpeed = when (current.gear) {
                        Gear.P, Gear.N -> 0
                        Gear.R -> Random.nextInt(0, 8)
                        Gear.D, Gear.L -> {
                            val delta = Random.nextInt(-3, 5)
                            // 과속 경고(>120) 테스트가 가능하도록 상한을 150으로 설정
                            (current.speedKmh + delta).coerceIn(0, 150)
                        }
                    }
                    val newRpm = if (newSpeed == 0) 800 else (newSpeed * 40 + Random.nextInt(100))
                    val newFuel = if (Random.nextInt(60) == 0) {
                        (current.fuelPercent - 1).coerceAtLeast(0)
                    } else current.fuelPercent
                    val newTemp = (current.outsideTempC + (Random.nextDouble(-0.2, 0.2)).toFloat())
                        .coerceIn(-20f, 40f)
                        .let { ((it * 10).roundToInt() / 10f) }
                    // 안전벨트: 저속 주행 시 30초에 1번 꼴로 미착용 시뮬레이션
                    val newSeatbelt = if (newSpeed in 1..30 && Random.nextInt(300) == 0) false
                                     else if (!current.isSeatbeltOn && Random.nextInt(20) == 0) true
                                     else current.isSeatbeltOn

                    current.copy(
                        speedKmh = newSpeed,
                        rpm = newRpm,
                        fuelPercent = newFuel,
                        outsideTempC = newTemp,
                        isSeatbeltOn = newSeatbelt
                    )
                }
            }
        }
    }

    /**
     * 기어 변경 (UI에서 호출 가능)
     */
    fun setGear(gear: Gear) {
        _vehicleState.update { it.copy(gear = gear) }
    }

    // -------------- HVAC 제어 --------------
    fun setDriverTemp(temp: Float) {
        _hvacState.update {
            val clamped = temp.coerceIn(HvacState.MIN_TEMP, HvacState.MAX_TEMP)
            if (it.isSyncMode) it.copy(driverTemp = clamped, passengerTemp = clamped)
            else it.copy(driverTemp = clamped)
        }
    }

    fun setPassengerTemp(temp: Float) {
        _hvacState.update {
            val clamped = temp.coerceIn(HvacState.MIN_TEMP, HvacState.MAX_TEMP)
            if (it.isSyncMode) it.copy(driverTemp = clamped, passengerTemp = clamped)
            else it.copy(passengerTemp = clamped)
        }
    }

    fun setFanSpeed(speed: Int) {
        _hvacState.update { it.copy(fanSpeed = speed.coerceIn(0, HvacState.MAX_FAN_SPEED)) }
    }

    fun toggleAc() { _hvacState.update { it.copy(isAcOn = !it.isAcOn) } }
    fun toggleAuto() { _hvacState.update { it.copy(isAutoMode = !it.isAutoMode) } }
    fun toggleSync() { _hvacState.update { it.copy(isSyncMode = !it.isSyncMode) } }
    fun toggleDefrost() { _hvacState.update { it.copy(isDefrostOn = !it.isDefrostOn) } }

    companion object {
        @Volatile private var instance: VehicleDataService? = null
        fun getInstance(): VehicleDataService =
            instance ?: synchronized(this) {
                instance ?: VehicleDataService().also { instance = it }
            }
    }
}
