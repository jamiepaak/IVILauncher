package com.ivi.launcher.service

import com.ivi.launcher.model.IVINotification
import com.ivi.launcher.model.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * StatusBar에 표시되는 간단한 알림 저장소 (Mock)
 */
class NotificationService private constructor() {

    private val _notifications = MutableStateFlow<List<IVINotification>>(emptyList())
    val notifications: StateFlow<List<IVINotification>> = _notifications.asStateFlow()

    private var nextId = 1L

    fun push(type: NotificationType, title: String, body: String) {
        val n = IVINotification(
            id = nextId++,
            type = type,
            title = title,
            body = body
        )
        _notifications.value = listOf(n) + _notifications.value
    }

    fun dismiss(id: Long) {
        _notifications.value = _notifications.value.filterNot { it.id == id }
    }

    fun clear() { _notifications.value = emptyList() }

    companion object {
        @Volatile private var instance: NotificationService? = null
        fun getInstance(): NotificationService =
            instance ?: synchronized(this) {
                instance ?: NotificationService().also { instance = it }
            }
    }
}
