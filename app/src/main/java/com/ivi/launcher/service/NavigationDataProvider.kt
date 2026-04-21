package com.ivi.launcher.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 회전 방향 */
enum class TurnDirection { STRAIGHT, LEFT, RIGHT, U_TURN, SLIGHT_LEFT, SLIGHT_RIGHT }

/**
 * 다음 회전 정보
 *
 * @param direction 회전 방향
 * @param streetName 도로명
 * @param distanceM 회전까지 남은 거리 (m)
 */
data class TurnInfo(
    val direction: TurnDirection,
    val streetName: String,
    val distanceM: Float
)

/**
 * 내비게이션 상태
 *
 * @param isNavigating 경로 안내 중 여부
 * @param destination 목적지 이름
 * @param eta 도착 예상 시각 (epoch ms, null=미정)
 * @param distanceRemainingKm 남은 거리 (km)
 * @param nextTurn 다음 회전 정보
 * @param currentRoad 현재 도로명
 * @param speedLimitKmh 현재 구간 제한 속도 (null=미정보)
 */
data class NavigationState(
    val isNavigating: Boolean = false,
    val destination: String? = null,
    val eta: Long? = null,
    val distanceRemainingKm: Float? = null,
    val nextTurn: TurnInfo? = null,
    val currentRoad: String? = null,
    val speedLimitKmh: Int? = null
)

/**
 * IVI 내비게이션 데이터 제공자
 *
 * 내비게이션 앱이 현재 경로/목적지 정보를 공유하면,
 * 런처·위젯·다른 앱이 구독하여 사용.
 *
 * 내비 앱에서 업데이트:
 * ```kotlin
 * NavigationDataProvider.getInstance().updateState(
 *     NavigationState(
 *         isNavigating = true,
 *         destination = "서울역",
 *         eta = System.currentTimeMillis() + 1_800_000,
 *         distanceRemainingKm = 12.5f,
 *         nextTurn = TurnInfo(TurnDirection.LEFT, "강남대로", 300f),
 *         currentRoad = "테헤란로"
 *     )
 * )
 * ```
 *
 * 다른 앱에서 구독:
 * ```kotlin
 * NavigationDataProvider.getInstance().state.collect { navState ->
 *     if (navState.isNavigating) {
 *         showNavWidget(navState.nextTurn)
 *     }
 * }
 * ```
 */
class NavigationDataProvider private constructor() {

    private val _state = MutableStateFlow(NavigationState())

    /** 현재 내비게이션 상태 Flow */
    val state: StateFlow<NavigationState> = _state.asStateFlow()

    /** 현재 내비게이션 상태 (동기) */
    val currentState: NavigationState get() = _state.value

    /**
     * 내비게이션 상태 업데이트 (내비 앱에서 호출)
     *
     * @param state 최신 내비게이션 상태
     */
    fun updateState(state: NavigationState) {
        _state.value = state
    }

    /**
     * 경로 안내 시작
     *
     * @param destination 목적지 이름
     * @param eta 도착 예상 시각 (epoch ms)
     * @param distanceKm 총 거리 (km)
     */
    fun startNavigation(destination: String, eta: Long, distanceKm: Float) {
        _state.value = NavigationState(
            isNavigating = true,
            destination = destination,
            eta = eta,
            distanceRemainingKm = distanceKm
        )
    }

    /** 경로 안내 종료 */
    fun stopNavigation() {
        _state.value = NavigationState(isNavigating = false)
    }

    /**
     * 다음 회전 정보만 업데이트 (빈번한 업데이트 최적화)
     *
     * @param turn 다음 회전 정보
     * @param distanceRemainingKm 갱신된 남은 거리
     * @param eta 갱신된 ETA
     */
    fun updateTurn(turn: TurnInfo?, distanceRemainingKm: Float? = null, eta: Long? = null) {
        _state.value = _state.value.copy(
            nextTurn = turn,
            distanceRemainingKm = distanceRemainingKm ?: _state.value.distanceRemainingKm,
            eta = eta ?: _state.value.eta
        )
    }

    /**
     * 현재 도로 정보 업데이트
     *
     * @param roadName 현재 도로명
     * @param speedLimit 제한 속도 (km/h)
     */
    fun updateRoadInfo(roadName: String, speedLimit: Int? = null) {
        _state.value = _state.value.copy(
            currentRoad = roadName,
            speedLimitKmh = speedLimit
        )
    }

    companion object {
        @Volatile private var instance: NavigationDataProvider? = null

        fun getInstance(): NavigationDataProvider =
            instance ?: synchronized(this) {
                instance ?: NavigationDataProvider().also { instance = it }
            }
    }
}
