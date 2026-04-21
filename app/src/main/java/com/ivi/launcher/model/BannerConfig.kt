package com.ivi.launcher.model

/** 상단 알림 배너 종류를 sealed class로 구분 */
sealed class BannerConfig {

    /** 수신 전화 배너 */
    data class IncomingCall(
        val callerName: String,
        val callerNumber: String
    ) : BannerConfig()

    /** 문자/메시지 배너 */
    data class Message(
        val sender: String,
        val preview: String
    ) : BannerConfig()

    /** 차량 경고 배너 */
    data class VehicleAlert(
        val title: String,
        val message: String,
        val isUrgent: Boolean = false
    ) : BannerConfig()
}
