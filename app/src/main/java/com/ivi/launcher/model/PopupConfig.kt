package com.ivi.launcher.model

/** 팝업 종류를 sealed class로 구분 */
sealed class PopupConfig {

    /** 확인/취소 다이얼로그 */
    data class Confirm(
        val title: String,
        val msg: String,
        val callbackId: String
    ) : PopupConfig()

    /** 알림 다이얼로그 (확인 버튼만) */
    data class Alert(
        val title: String,
        val msg: String
    ) : PopupConfig()

    /** 토스트 메시지 (duration: 밀리초) */
    data class Toast(
        val msg: String,
        val duration: Int = 2000
    ) : PopupConfig()

    /** 바텀 시트 (목록 선택) */
    data class BottomSheet(
        val title: String,
        val items: List<String>,
        val callbackId: String
    ) : PopupConfig()
}

/** 팝업 결과 코드 상수 */
object PopupResult {
    const val CANCELLED = 0
    const val CONFIRMED = 1
    const val ITEM_SELECTED = 2  // 바텀 시트 선택 시 2 + index
}
