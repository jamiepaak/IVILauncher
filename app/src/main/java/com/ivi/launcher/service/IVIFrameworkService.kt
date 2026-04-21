package com.ivi.launcher.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.ivi.launcher.IPopupCallback
import com.ivi.launcher.IPopupService

/**
 * IVI 프레임워크 포그라운드 서비스
 *
 * - PopupManager, OSDManager, VehicleEventMonitor 초기화 및 통합
 * - 외부 앱에 IPopupService AIDL 바인딩 제공
 * - START_STICKY로 시스템 종료 후 자동 재시작
 *
 * 실제 AOSP 시스템 앱에서는 android:sharedUserId="android.uid.system" 으로
 * 더 넓은 권한을 획득하여 동작.
 */
class IVIFrameworkService : Service() {

    private val popupManager by lazy { PopupManager.getInstance() }
    private val osdManager by lazy { OSDManager.getInstance() }
    private val vehicleEventMonitor by lazy { VehicleEventMonitor.getInstance() }

    /** IPopupService AIDL 바인더 구현 */
    private val binder = object : IPopupService.Stub() {

        override fun showConfirm(
            title: String,
            msg: String,
            callbackId: String,
            callback: IPopupCallback
        ) {
            popupManager.showConfirm(title, msg, callbackId) { id, result ->
                runCatching { callback.onResult(id, result) }
            }
        }

        override fun showAlert(title: String, msg: String) {
            popupManager.showAlert(title, msg)
        }

        override fun showToast(msg: String, duration: Int) {
            popupManager.showToast(msg, duration)
        }

        override fun showBottomSheet(
            title: String,
            items: Array<String>,
            callbackId: String,
            callback: IPopupCallback
        ) {
            popupManager.showBottomSheet(title, items.toList(), callbackId) { id, result ->
                runCatching { callback.onResult(id, result) }
            }
        }

        override fun dismiss() {
            popupManager.dismiss()
        }
    }

    override fun onCreate() {
        super.onCreate()
        // 서비스 시작 시 모든 매니저 사전 초기화
        osdManager
        vehicleEventMonitor
        startAsForeground()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun startAsForeground() {
        val channelId = "ivi_framework_channel"
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(channelId) == null) {
            val channel = NotificationChannel(
                channelId,
                "IVI 프레임워크 서비스",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "IVI 시스템 공통 서비스 (팝업·OSD·이벤트 모니터)" }
            manager.createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("IVI 프레임워크 실행 중")
            .setContentText("팝업·OSD·차량 이벤트 모니터 활성")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        startForeground(IVI_NOTIFICATION_ID, notification)
    }

    companion object {
        private const val IVI_NOTIFICATION_ID = 1001
    }
}
