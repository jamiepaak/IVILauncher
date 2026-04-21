package com.ivi.launcher.model

/**
 * 오디오 존 - 차량 내 위치별 독립 오디오 영역
 * Android Automotive의 AudioZone 개념 시뮬레이션
 */
enum class AudioZone(val zoneId: Int, val displayName: String) {
    DRIVER(0, "운전석"),
    PASSENGER(1, "동승석"),
    REAR(2, "뒷좌석")
}

/**
 * 오디오 스트림 종류 (Android AudioManager.STREAM_* 과 유사)
 */
enum class AudioStream(val displayName: String, val defaultVolume: Int) {
    MASTER("마스터", 70),
    MEDIA("미디어", 60),
    NAVIGATION("내비", 80),
    PHONE("전화", 70),
    NOTIFICATION("알림", 50),
    SYSTEM("시스템", 40);

    companion object {
        const val MAX_VOLUME = 100
    }
}

/**
 * 오디오 포커스 상태
 */
enum class AudioFocusState {
    NONE,              // 포커스 없음
    GAIN,              // 포커스 획득
    LOSS,              // 완전 상실 (pause 필요)
    LOSS_TRANSIENT,    // 일시 상실 (pause 필요, 이후 재개)
    LOSS_DUCK          // 일시 상실 (ducking = 볼륨만 낮춤)
}

/**
 * 오디오 포커스 요청자 정보
 */
data class AudioFocusRequester(
    val id: String,
    val stream: AudioStream,
    val zone: AudioZone = AudioZone.DRIVER,
    val priority: Int = 0, // 높을수록 우선순위 높음
    val canDuck: Boolean = true
)
