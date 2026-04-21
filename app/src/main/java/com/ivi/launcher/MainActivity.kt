package com.ivi.launcher

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.ivi.launcher.service.HomeEventService
import com.ivi.launcher.ui.launcher.LauncherScreen
import com.ivi.launcher.ui.settings.SettingsState
import com.ivi.launcher.ui.theme.IVITheme

/**
 * 런처 메인 액티비티
 *
 * - 풀스크린 가로 모드
 * - HomeEventService(AIDL)는 앱 시작 시 startService로 살려둠
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 풀스크린
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // AIDL 서비스 명시적 시작 (바인드와 별개로 인스턴스가 유지되도록)
        startService(Intent(this, HomeEventService::class.java))

        setContent {
            val nightMode by SettingsState.getInstance().nightMode.collectAsState()
            IVITheme(nightMode = nightMode) {
                LauncherScreen()
            }
        }
    }

    /**
     * 홈 버튼(시스템) 눌림 시에도 런처의 홈으로 복귀하도록 처리.
     * 시스템 HOME 인텐트가 이 Activity로 다시 들어오면 onNewIntent가 호출됨.
     */
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // 필요한 경우 초기 탭으로 복귀하는 이벤트를 전파할 수 있음
    }
}
