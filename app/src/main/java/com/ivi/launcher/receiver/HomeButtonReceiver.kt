package com.ivi.launcher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.ivi.launcher.util.Constants

/**
 * 홈/Dock 이벤트 브로드캐스트 수신 예제
 *
 * AndroidManifest에 등록되어 있으며, 외부 앱에서도 동일한 패턴으로
 * BroadcastReceiver를 구현하여 com.ivi.action.HOME_PRESSED 이벤트를 수신할 수 있다.
 *
 * 수신 예:
 *   <receiver android:name=".MyHomeReceiver" android:exported="true">
 *       <intent-filter>
 *           <action android:name="com.ivi.action.HOME_PRESSED" />
 *           <action android:name="com.ivi.action.DOCK_ITEM_SELECTED" />
 *       </intent-filter>
 *   </receiver>
 */
class HomeButtonReceiver : BroadcastReceiver() {

    private val TAG = "HomeButtonReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Constants.ACTION_HOME_PRESSED -> {
                val ts = intent.getLongExtra(Constants.EXTRA_TIMESTAMP, 0L)
                Log.i(TAG, "홈 버튼이 눌렸습니다. timestamp=$ts")
                // 외부 앱은 이 시점에 자신의 상태를 초기화하거나 포그라운드를 양보
            }
            Constants.ACTION_DOCK_ITEM_SELECTED -> {
                val appId = intent.getStringExtra(Constants.EXTRA_APP_ID)
                Log.i(TAG, "Dock 아이템 선택: $appId")
            }
        }
    }
}
