package com.ivi.launcher.receiver

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import com.ivi.launcher.IHomeEventCallback
import com.ivi.launcher.IHomeEventService
import com.ivi.launcher.util.Constants

/**
 * AIDL 서비스 클라이언트 예제
 *
 * 외부 앱에서 IVI 런처에 바인드하여 홈/Dock 이벤트를 실시간으로 수신하는 방법.
 *
 * 사용법:
 *   val client = HomeEventClientSample(context) { appId ->
 *       // 선택된 앱 ID에 따라 UI 상태 전환
 *   }
 *   client.bind()
 *   ...
 *   client.unbind()
 */
class HomeEventClientSample(
    private val context: Context,
    private val onEvent: (String) -> Unit
) {
    private val TAG = "HomeEventClient"

    private var service: IHomeEventService? = null

    private val callback = object : IHomeEventCallback.Stub() {
        override fun onHomePressed() {
            Log.d(TAG, "onHomePressed (AIDL)")
            onEvent("home")
        }

        override fun onDockItemSelected(appId: String) {
            Log.d(TAG, "onDockItemSelected: $appId (AIDL)")
            onEvent(appId)
        }
    }

    private val conn = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = IHomeEventService.Stub.asInterface(binder)
            service?.registerCallback(callback)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
        }
    }

    fun bind() {
        val intent = Intent(Constants.ACTION_HOME_EVENT_SERVICE).apply {
            setPackage("com.ivi.launcher")
        }
        context.bindService(intent, conn, Context.BIND_AUTO_CREATE)
    }

    fun unbind() {
        try {
            service?.unregisterCallback(callback)
        } catch (_: Exception) { /* ignore */ }
        context.unbindService(conn)
    }
}
