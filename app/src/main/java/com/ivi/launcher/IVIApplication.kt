package com.ivi.launcher

import android.app.Application
import com.ivi.launcher.service.AudioManagerService
import com.ivi.launcher.service.VehicleDataService

/**
 * 애플리케이션 엔트리 — 싱글턴 서비스 초기 로딩
 */
class IVIApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 눈에 띄는 lazy 초기화가 필요 없도록 선 초기화
        VehicleDataService.getInstance()
        AudioManagerService.getInstance()
    }
}
