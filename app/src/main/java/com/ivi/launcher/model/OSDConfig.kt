package com.ivi.launcher.model

/** OSD(On-Screen Display) 종류를 sealed class로 구분 */
sealed class OSDConfig {

    /** 볼륨 OSD — 2초 후 자동 숨김 */
    data class Volume(val level: Int, val maxLevel: Int = 15) : OSDConfig()

    /** 밝기 OSD — 2초 후 자동 숨김 */
    data class Brightness(val level: Int, val maxLevel: Int = 100) : OSDConfig()

    /** 차량 경고 OSD — 명시적 dismiss() 전까지 유지 */
    data class Alert(val alertType: AlertOSDType, val message: String) : OSDConfig()
}

/** 차량 경고 OSD 타입 */
enum class AlertOSDType(val label: String) {
    OVERSPEED("과속 경고"),
    SEATBELT("안전벨트 미착용"),
    LOW_FUEL("연료 부족"),
    GENERAL("경고")
}
