package com.ivi.launcher.util

/**
 * 앱 전반에서 사용하는 상수 정의
 */
object Constants {
    // 브로드캐스트 액션
    const val ACTION_HOME_PRESSED = "com.ivi.action.HOME_PRESSED"
    const val ACTION_DOCK_ITEM_SELECTED = "com.ivi.action.DOCK_ITEM_SELECTED"
    const val ACTION_HOME_EVENT_SERVICE = "com.ivi.launcher.action.HOME_EVENT_SERVICE"

    // Extra 키
    const val EXTRA_APP_ID = "extra_app_id"
    const val EXTRA_TIMESTAMP = "extra_timestamp"

    // 앱 ID
    const val APP_ID_NAV = "nav"
    const val APP_ID_MEDIA = "media"
    const val APP_ID_PHONE = "phone"
    const val APP_ID_SETTINGS = "settings"
    const val APP_ID_HVAC = "hvac"
    const val APP_ID_HOME = "home"

    // 스플릿 뷰 비율 제한
    const val SPLIT_RATIO_MIN = 0.3f
    const val SPLIT_RATIO_MAX = 0.8f
    const val SPLIT_RATIO_DEFAULT = 0.6f
}
