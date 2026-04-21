package com.ivi.launcher.ui.launcher

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.ivi.launcher.service.VehicleEventMonitor
import com.ivi.launcher.ui.notification.NotificationBannerOverlay
import com.ivi.launcher.ui.osd.OSDOverlay
import com.ivi.launcher.ui.popup.PopupOverlay
import com.ivi.launcher.ui.settings.SettingsActivity
import com.ivi.launcher.ui.statusbar.StatusBar
import com.ivi.launcher.util.Constants

/**
 * 런처 루트 화면
 *
 * 레이어 순서 (하단 → 상단):
 *   1. 기본 레이아웃  : StatusBar + SplitView + DockBar
 *   2. 후방 카메라    : 기어 R 진입 시 전체화면
 *   3. 알림 배너      : 상단에서 슬라이드 인
 *   4. OSD           : 볼륨·밝기·차량 경고
 *   5. 팝업           : 최상위 (dim 배경)
 */
@Composable
fun LauncherScreen() {
    val context = LocalContext.current
    val vehicleEventMonitor = remember { VehicleEventMonitor.getInstance() }
    val showRearCamera by vehicleEventMonitor.showRearCamera.collectAsState()

    var selectedAppId by rememberSaveable { mutableStateOf(Constants.APP_ID_HOME) }
    var rightAppId    by rememberSaveable { mutableStateOf(Constants.APP_ID_MEDIA) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── 레이어 1: 기본 레이아웃 ─────────────────────────────────────────
        Column(modifier = Modifier.fillMaxSize()) {
            StatusBar()
            SplitView(
                modifier     = Modifier.weight(1f),
                leftContent  = { MapPlaceholder() },
                rightContent = { RightPane(appId = rightAppId) }
            )
            DockBar(
                selectedAppId = selectedAppId,
                onAppSelected = { appId ->
                    selectedAppId = appId
                    when (appId) {
                        Constants.APP_ID_SETTINGS ->
                            context.startActivity(Intent(context, SettingsActivity::class.java))
                        Constants.APP_ID_NAV -> { /* 내비는 좌측에 항상 표시 */ }
                        else -> { rightAppId = appId }
                    }
                },
                onHomePressed = {
                    selectedAppId = Constants.APP_ID_HOME
                    rightAppId    = Constants.APP_ID_MEDIA
                }
            )
        }

        // ── 레이어 2: 후방 카메라 (기어 R) ──────────────────────────────────
        if (showRearCamera) {
            RearCameraOverlay()
        }

        // ── 레이어 3: 알림 배너 ──────────────────────────────────────────────
        NotificationBannerOverlay()

        // ── 레이어 4: OSD ────────────────────────────────────────────────────
        OSDOverlay()

        // ── 레이어 5: 팝업 (최상위) ──────────────────────────────────────────
        PopupOverlay()
    }
}
