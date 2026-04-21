package com.ivi.launcher.model

/**
 * 상단 StatusBar에 표시되는 간단한 알림 모델
 */
data class IVINotification(
    val id: Long,
    val type: NotificationType,
    val title: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class NotificationType {
    PHONE_CALL,
    MESSAGE,
    SYSTEM,
    VEHICLE_WARNING
}
