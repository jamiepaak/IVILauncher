package com.ivi.launcher.model

/**
 * 차량 상태 데이터 모델
 * - 실제 차량에서는 Car API(VehiclePropertyIds)로부터 값을 가져옴
 * - 본 프로젝트는 Mock 데이터 사용
 */
data class VehicleState(
    val speedKmh: Int = 0,           // 속도
    val rpm: Int = 0,                // 엔진 RPM
    val fuelPercent: Int = 80,       // 연료/배터리 잔량 (%)
    val outsideTempC: Float = 22.5f, // 외부 온도 (섭씨)
    val gear: Gear = Gear.P,         // 기어 위치
    val odometerKm: Int = 12345,     // 주행거리
    val isEv: Boolean = true,        // 전기차 여부
    val isSeatbeltOn: Boolean = true // 운전자 안전벨트 착용 여부
)

enum class Gear(val display: String) {
    P("P"), R("R"), N("N"), D("D"), L("L")
}

/**
 * HVAC (Heating Ventilation Air Conditioning) 상태
 */
data class HvacState(
    val driverTemp: Float = 22.0f,
    val passengerTemp: Float = 22.0f,
    val fanSpeed: Int = 3,         // 0 ~ 7
    val isAcOn: Boolean = true,
    val isAutoMode: Boolean = true,
    val isSyncMode: Boolean = false,
    val isDefrostOn: Boolean = false
) {
    companion object {
        const val MIN_TEMP = 16.0f
        const val MAX_TEMP = 30.0f
        const val MAX_FAN_SPEED = 7
    }
}
