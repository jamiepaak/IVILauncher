package com.ivi.launcher.service

import android.content.Context
import android.content.Intent
import android.util.Log
import com.ivi.launcher.util.Constants

/**
 * 홈 버튼/Dock 이벤트 전파 헬퍼
 *
 * 두 가지 방식으로 외부 앱에 이벤트 전달:
 *   1) Broadcast — 느슨한 결합, 간단
 *   2) AIDL Service callback — 강한 결합, 실시간
 */
object HomeEventDispatcher {
    private const val TAG = "HomeEventDispatcher"

    /**
     * 홈 버튼 눌림 이벤트 발송
     */
    fun sendHomePressed(context: Context) {
        Log.d(TAG, "sendHomePressed")

        // 1) 브로드캐스트
        val intent = Intent(Constants.ACTION_HOME_PRESSED).apply {
            putExtra(Constants.EXTRA_TIMESTAMP, System.currentTimeMillis())
            // Android 8+: 명시적 브로드캐스트 권장
            setPackage(context.packageName)
        }
        context.sendBroadcast(intent)

        // 외부 앱용 암시적 브로드캐스트 (필요 시 manifest receiver로 수신)
        val externalIntent = Intent(Constants.ACTION_HOME_PRESSED).apply {
            putExtra(Constants.EXTRA_TIMESTAMP, System.currentTimeMillis())
            addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
        }
        context.sendBroadcast(externalIntent)

        // 2) AIDL 콜백
        HomeEventService.notifyHomePressed()
    }

    /**
     * Dock 아이템 선택 이벤트 발송
     */
    fun sendDockItemSelected(context: Context, appId: String) {
        Log.d(TAG, "sendDockItemSelected: $appId")

        // 1) 브로드캐스트
        val intent = Intent(Constants.ACTION_DOCK_ITEM_SELECTED).apply {
            putExtra(Constants.EXTRA_APP_ID, appId)
            putExtra(Constants.EXTRA_TIMESTAMP, System.currentTimeMillis())
            setPackage(context.packageName)
        }
        context.sendBroadcast(intent)

        // 2) AIDL 콜백
        HomeEventService.notifyDockItemSelected(appId)
    }
}
