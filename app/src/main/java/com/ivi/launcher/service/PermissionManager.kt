package com.ivi.launcher.service

import android.content.Context
import android.content.pm.PackageManager
import com.ivi.launcher.util.DrivingMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * IVI 차량 전용 권한 상수
 *
 * AndroidManifest.xml에서 선언:
 * ```xml
 * <uses-permission android:name="com.ivi.permission.VEHICLE_SPEED" />
 * ```
 */
object CarPermissions {
    /** 차량 속도 접근 */
    const val ACCESS_VEHICLE_SPEED = "com.ivi.permission.VEHICLE_SPEED"

    /** 차량 위치 접근 */
    const val ACCESS_VEHICLE_LOCATION = "com.ivi.permission.VEHICLE_LOCATION"

    /** CAN 버스 직접 접근 (고권한) */
    const val ACCESS_CAN_BUS = "com.ivi.permission.CAN_BUS"

    /** 주행 중 앱 사용 허용 */
    const val USE_WHILE_DRIVING = "com.ivi.permission.USE_WHILE_DRIVING"

    /** HVAC 제어 */
    const val CONTROL_HVAC = "com.ivi.permission.CONTROL_HVAC"

    /** 오디오 출력 제어 */
    const val CONTROL_AUDIO = "com.ivi.permission.CONTROL_AUDIO"
}

/**
 * 앱별 주행 중 사용 제한 정책
 *
 * @param packageName 대상 앱 패키지명
 * @param allowedWhileDriving 주행 중 사용 가능 여부
 * @param maxComplexityWhileDriving UI 복잡도 제한 (1=간단, 2=보통, 3=복잡)
 */
data class AppRestriction(
    val packageName: String,
    val allowedWhileDriving: Boolean,
    val maxComplexityWhileDriving: Int = 1
)

/**
 * IVI 권한 관리 프레임워크
 *
 * 차량 데이터 접근 권한과 주행 중 사용 제한을 통합 관리.
 * VehicleModeManager와 연동하여 주행 시작 시 제한 앱 자동 차단.
 *
 * 사용 예:
 * ```kotlin
 * val pm = PermissionManager.getInstance(context)
 *
 * // 권한 확인
 * if (pm.hasPermission("com.example.app", CarPermissions.ACCESS_VEHICLE_SPEED)) {
 *     showSpeedWidget()
 * }
 *
 * // 주행 중 사용 가능 여부
 * if (!pm.isAllowedWhileDriving("com.example.videoapp")) {
 *     showDrivingRestriction()
 * }
 * ```
 */
class PermissionManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val vehicleModeManager by lazy { VehicleModeManager.getInstance(context) }

    /** 주행 중 차단된 앱 목록 (패키지명 Set) */
    private val _blockedApps = MutableStateFlow<Set<String>>(emptySet())
    val blockedApps: StateFlow<Set<String>> = _blockedApps.asStateFlow()

    /**
     * 주행 중 허용 앱 화이트리스트
     * 기본값: 내비, 전화, 음악만 허용
     */
    private val restrictions = mutableMapOf(
        "com.ivi.navi"    to AppRestriction("com.ivi.navi",    allowedWhileDriving = true,  maxComplexityWhileDriving = 2),
        "com.ivi.phone"   to AppRestriction("com.ivi.phone",   allowedWhileDriving = true,  maxComplexityWhileDriving = 1),
        "com.ivi.music"   to AppRestriction("com.ivi.music",   allowedWhileDriving = true,  maxComplexityWhileDriving = 1),
        "com.ivi.video"   to AppRestriction("com.ivi.video",   allowedWhileDriving = false, maxComplexityWhileDriving = 0),
        "com.ivi.browser" to AppRestriction("com.ivi.browser", allowedWhileDriving = false, maxComplexityWhileDriving = 0),
    )

    init {
        observeDrivingMode()
    }

    /** 주행 모드 전환 시 제한 앱 목록 갱신 */
    private fun observeDrivingMode() {
        scope.launch {
            vehicleModeManager.currentMode.collect { mode ->
                if (mode == DrivingMode.DRIVING || mode == DrivingMode.REVERSE) {
                    _blockedApps.value = restrictions
                        .filter { !it.value.allowedWhileDriving }
                        .keys.toSet()
                } else {
                    _blockedApps.value = emptySet()
                }
            }
        }
    }

    /**
     * 특정 앱의 IVI 권한 보유 여부 확인
     *
     * @param packageName 앱 패키지명
     * @param permission CarPermissions 상수
     */
    fun hasPermission(packageName: String, permission: String): Boolean {
        return context.packageManager.checkPermission(
            permission, packageName
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 주행 중 앱 사용 가능 여부
     *
     * @param packageName 앱 패키지명
     */
    fun isAllowedWhileDriving(packageName: String): Boolean {
        return restrictions[packageName]?.allowedWhileDriving ?: false
    }

    /**
     * 현재 모드에서 앱 사용 가능 여부
     *
     * @param packageName 앱 패키지명
     */
    fun isAppAllowedNow(packageName: String): Boolean {
        val mode = vehicleModeManager.mode
        return when (mode) {
            DrivingMode.PARKED -> true
            DrivingMode.DRIVING, DrivingMode.REVERSE -> isAllowedWhileDriving(packageName)
        }
    }

    /**
     * 주행 중 허용 앱 등록 (런타임 추가)
     *
     * @param restriction 앱 제한 정책
     */
    fun registerAppRestriction(restriction: AppRestriction) {
        restrictions[restriction.packageName] = restriction
    }

    /**
     * 주행 중 허용 앱 복잡도 제한 조회
     *
     * @param packageName 앱 패키지명
     * @return 1=간단, 2=보통, 3=복잡 (미등록 앱은 1 반환)
     */
    fun getMaxComplexity(packageName: String): Int {
        val mode = vehicleModeManager.mode
        return if (mode == DrivingMode.PARKED) {
            3
        } else {
            restrictions[packageName]?.maxComplexityWhileDriving ?: 1
        }
    }

    companion object {
        @Volatile private var instance: PermissionManager? = null

        fun getInstance(context: Context): PermissionManager =
            instance ?: synchronized(this) {
                instance ?: PermissionManager(context.applicationContext).also { instance = it }
            }
    }
}
