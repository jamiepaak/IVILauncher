package com.ivi.launcher.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ivi.launcher.ui.theme.IVITheme

/**
 * 설정 액티비티 엔트리포인트
 */
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val nightMode by SettingsState.getInstance().nightMode.collectAsState()
            IVITheme(nightMode = nightMode) {
                SettingsScreen(onBack = { finish() })
            }
        }
    }
}
