package com.ivi.launcher.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.RemoteCallbackList
import android.util.Log
import com.ivi.launcher.IHomeEventCallback
import com.ivi.launcher.IHomeEventService

/**
 * 홈 이벤트 서비스 (AIDL 기반 IPC)
 *
 * 외부 앱이 바인드하여 홈/Dock 이벤트를 구독할 수 있도록 제공.
 *
 * 사용 예 (클라이언트):
 *
 *   val intent = Intent("com.ivi.launcher.action.HOME_EVENT_SERVICE")
 *       .setPackage("com.ivi.launcher")
 *   bindService(intent, conn, Context.BIND_AUTO_CREATE)
 *
 *   val service = IHomeEventService.Stub.asInterface(binder)
 *   service.registerCallback(object : IHomeEventCallback.Stub() {
 *       override fun onHomePressed() { /* ... */ }
 *       override fun onDockItemSelected(appId: String) { /* ... */ }
 *   })
 */
class HomeEventService : Service() {

    private val TAG = "HomeEventService"
    private val callbacks = RemoteCallbackList<IHomeEventCallback>()

    @Volatile
    private var activeAppId: String = "home"

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
        currentInstance = this
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        callbacks.kill()
        currentInstance = null
        super.onDestroy()
    }

    private val binder = object : IHomeEventService.Stub() {
        override fun registerCallback(cb: IHomeEventCallback?) {
            cb?.let { callbacks.register(it) }
        }

        override fun unregisterCallback(cb: IHomeEventCallback?) {
            cb?.let { callbacks.unregister(it) }
        }

        override fun getActiveAppId(): String = activeAppId
    }

    /**
     * 런처 내부에서 호출: 홈 버튼이 눌렸음을 브로드캐스트
     */
    private fun dispatchHomePressed() {
        val n = callbacks.beginBroadcast()
        for (i in 0 until n) {
            try {
                callbacks.getBroadcastItem(i).onHomePressed()
            } catch (e: Exception) {
                Log.w(TAG, "콜백 호출 실패: $e")
            }
        }
        callbacks.finishBroadcast()
    }

    /**
     * Dock 아이템 선택 이벤트 전달
     */
    private fun dispatchDockItemSelected(appId: String) {
        activeAppId = appId
        val n = callbacks.beginBroadcast()
        for (i in 0 until n) {
            try {
                callbacks.getBroadcastItem(i).onDockItemSelected(appId)
            } catch (e: Exception) {
                Log.w(TAG, "콜백 호출 실패: $e")
            }
        }
        callbacks.finishBroadcast()
    }

    companion object {
        @Volatile
        private var currentInstance: HomeEventService? = null

        /** 런처가 외부에서 호출하는 편의 함수 */
        fun notifyHomePressed() {
            currentInstance?.dispatchHomePressed()
        }

        fun notifyDockItemSelected(appId: String) {
            currentInstance?.dispatchDockItemSelected(appId)
        }
    }
}
