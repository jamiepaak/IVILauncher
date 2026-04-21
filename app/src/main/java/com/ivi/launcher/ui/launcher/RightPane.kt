package com.ivi.launcher.ui.launcher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ivi.launcher.ui.hvac.HvacPanel
import com.ivi.launcher.util.Constants

/**
 * 우측 패널 — Dock에서 선택된 앱의 컨텐츠를 표시.
 *
 * 실제 Automotive 런처에서는 이 영역에 TaskView(2차 디스플레이 혹은
 * 다른 프로세스의 Activity)를 띄우지만, 여기서는 컴포저블 스위칭으로 시뮬레이션.
 */
@Composable
fun RightPane(appId: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = appId,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "right_pane"
        ) { target ->
            when (target) {
                Constants.APP_ID_MEDIA -> MediaPane()
                Constants.APP_ID_PHONE -> PhonePane()
                Constants.APP_ID_HVAC -> HvacPanel()
                else -> MediaPane() // 기본값: 미디어
            }
        }
    }
}
