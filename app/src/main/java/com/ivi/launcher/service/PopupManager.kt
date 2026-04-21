package com.ivi.launcher.service

import com.ivi.launcher.model.PopupConfig
import com.ivi.launcher.model.PopupResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 팝업 큐 매니저
 *
 * 동시에 여러 팝업 요청이 오면 순차적으로 표시.
 * Toast는 duration 후 자동 닫힘.
 */
class PopupManager private constructor() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // 대기 큐: (팝업 설정, 결과 콜백)
    private val queue = ArrayDeque<Pair<PopupConfig, ((String, Int) -> Unit)?>>()

    private val _currentPopup = MutableStateFlow<PopupConfig?>(null)
    val currentPopup: StateFlow<PopupConfig?> = _currentPopup.asStateFlow()

    // 현재 팝업의 결과 콜백
    private var pendingCallback: ((String, Int) -> Unit)? = null

    /** 확인/취소 다이얼로그 요청 */
    fun showConfirm(title: String, msg: String, callbackId: String, callback: (String, Int) -> Unit) {
        enqueue(PopupConfig.Confirm(title, msg, callbackId), callback)
    }

    /** 알림 다이얼로그 요청 */
    fun showAlert(title: String, msg: String) {
        enqueue(PopupConfig.Alert(title, msg), null)
    }

    /** 토스트 메시지 요청 (duration 후 자동 닫힘) */
    fun showToast(msg: String, duration: Int = 2000) {
        enqueue(PopupConfig.Toast(msg, duration), null)
        scope.launch {
            delay(duration.toLong())
            if (_currentPopup.value is PopupConfig.Toast) dismiss()
        }
    }

    /** 바텀 시트 요청 */
    fun showBottomSheet(
        title: String,
        items: List<String>,
        callbackId: String,
        callback: (String, Int) -> Unit
    ) {
        enqueue(PopupConfig.BottomSheet(title, items, callbackId), callback)
    }

    /** 현재 표시 중이면 바로 보여주고, 그렇지 않으면 큐에 추가 */
    private fun enqueue(config: PopupConfig, callback: ((String, Int) -> Unit)?) {
        if (_currentPopup.value == null) {
            _currentPopup.value = config
            pendingCallback = callback
        } else {
            queue.addLast(config to callback)
        }
    }

    /**
     * 현재 팝업 닫기
     * @param callbackId 결과 콜백에 전달할 ID (null이면 콜백 미호출)
     * @param resultCode PopupResult 상수
     */
    fun dismiss(callbackId: String? = null, resultCode: Int = PopupResult.CANCELLED) {
        callbackId?.let { id -> pendingCallback?.invoke(id, resultCode) }
        pendingCallback = null
        val next = queue.removeFirstOrNull()
        _currentPopup.value = next?.first
        pendingCallback = next?.second
    }

    companion object {
        @Volatile private var instance: PopupManager? = null
        fun getInstance(): PopupManager =
            instance ?: synchronized(this) {
                instance ?: PopupManager().also { instance = it }
            }
    }
}
