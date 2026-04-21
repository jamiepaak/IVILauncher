package com.ivi.launcher.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

/**
 * 호출 상태 정보
 */
enum class CallState { INCOMING, ACTIVE, HELD, ENDED }

/**
 * 경보 유형
 */
enum class AlertType { SPEED, FUEL, SEATBELT, LANE, TEMPERATURE, GENERIC }

/**
 * 주행 모드 (VehicleModeManager와 동기화)
 */
enum class DrivingMode { PARKED, DRIVING, REVERSE }

/**
 * IVI 시스템 전체 이벤트 정의
 *
 * 앱 간 경량 통신을 위한 sealed class.
 * 프로세스 내 통신에 사용하며, 프로세스 간 통신은 브로드캐스트 또는 AIDL 사용.
 *
 * 사용 예:
 * ```kotlin
 * // 이벤트 발행
 * IVIEventBus.emit(IVIEvent.MediaChanged("봄날", "BTS"))
 *
 * // 이벤트 구독
 * IVIEventBus.on<IVIEvent.MediaChanged>().collect { event ->
 *     updateNowPlaying(event.title, event.artist)
 * }
 * ```
 */
sealed class IVIEvent {
    /** 전화 통화 상태 변경 */
    data class PhoneCall(val number: String, val state: CallState) : IVIEvent()

    /** 현재 재생 미디어 변경 */
    data class MediaChanged(val title: String, val artist: String, val albumArtUri: String? = null) : IVIEvent()

    /** 차량 경보 발생 */
    data class VehicleAlert(val type: AlertType, val message: String) : IVIEvent()

    /** 주행 모드 전환 */
    data class ModeChanged(val mode: DrivingMode) : IVIEvent()

    /** 블루투스 기기 연결/해제 */
    data class BluetoothEvent(val device: String, val connected: Boolean) : IVIEvent()

    /** 내비게이션 상태 변경 */
    data class NavigationChanged(val isNavigating: Boolean, val destination: String?) : IVIEvent()

    /** 오디오 포커스 변경 */
    data class AudioFocusChanged(val appId: String, val hasFocus: Boolean) : IVIEvent()

    /** 앱 실행 요청 */
    data class LaunchApp(val packageName: String, val action: String? = null) : IVIEvent()
}

/**
 * IVI 이벤트 버스
 *
 * SharedFlow 기반 프로세스 내 경량 이벤트 통신 시스템.
 * replay=0 으로 새 구독자는 구독 이후 이벤트만 수신.
 */
object IVIEventBus {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _events = MutableSharedFlow<IVIEvent>(
        extraBufferCapacity = 64,
        replay = 0
    )

    /** 전체 이벤트 스트림 */
    val events: SharedFlow<IVIEvent> = _events.asSharedFlow()

    /**
     * 이벤트 발행
     *
     * @param event 발행할 IVIEvent
     */
    fun emit(event: IVIEvent) {
        scope.launch {
            _events.emit(event)
        }
    }

    /**
     * 특정 타입의 이벤트만 구독
     *
     * 사용 예:
     * ```kotlin
     * IVIEventBus.on<IVIEvent.MediaChanged>().collect { event ->
     *     updateNowPlaying(event.title, event.artist)
     * }
     * ```
     *
     * @return 해당 타입으로 필터링된 Flow
     */
    inline fun <reified T : IVIEvent> on() = events.filterIsInstance<T>()
}
