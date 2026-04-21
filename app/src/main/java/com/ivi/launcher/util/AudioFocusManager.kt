package com.ivi.launcher.util

import android.util.Log
import com.ivi.launcher.model.AudioFocusRequester
import com.ivi.launcher.model.AudioFocusState
import com.ivi.launcher.model.AudioStream
import com.ivi.launcher.model.AudioZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 오디오 포커스 매니저
 *
 * 규칙:
 *  - 내비 안내(NAVIGATION) 시작 → 미디어(MEDIA)는 LOSS_DUCK (볼륨 줄임)
 *  - 전화(PHONE) 시작 → 미디어/내비 LOSS_TRANSIENT (pause)
 *  - 포커스 반환 시 이전 상태 복구
 *
 * 실제 프레임워크의 AudioManager.requestAudioFocus() 동작을 간략화한 구현.
 */
class AudioFocusManager private constructor() {

    private val TAG = "AudioFocusManager"

    // 스트림별 현재 포커스 상태
    private val _focusStates = MutableStateFlow<Map<AudioStream, AudioFocusState>>(
        AudioStream.values().associateWith { AudioFocusState.NONE }
    )
    val focusStates: StateFlow<Map<AudioStream, AudioFocusState>> = _focusStates.asStateFlow()

    // 현재 포커스를 잡고 있는 요청자 스택 (가장 최근이 top)
    private val focusStack = mutableListOf<AudioFocusRequester>()

    /**
     * 포커스 요청
     * @return true = 획득 성공
     */
    @Synchronized
    fun requestFocus(requester: AudioFocusRequester): Boolean {
        Log.d(TAG, "requestFocus: ${requester.id} (${requester.stream})")

        // 현재 포커스 보유자들에게 영향
        focusStack.forEach { existing ->
            val newState = resolveInteraction(requester, existing)
            updateFocusState(existing.stream, newState)
        }

        focusStack.add(requester)
        updateFocusState(requester.stream, AudioFocusState.GAIN)
        return true
    }

    /**
     * 포커스 반환
     */
    @Synchronized
    fun abandonFocus(requester: AudioFocusRequester) {
        Log.d(TAG, "abandonFocus: ${requester.id}")
        focusStack.removeAll { it.id == requester.id }
        updateFocusState(requester.stream, AudioFocusState.NONE)

        // 스택 남은 항목들을 GAIN 으로 복구 (가장 최근만 진짜 GAIN)
        focusStack.forEachIndexed { index, req ->
            val state = if (index == focusStack.size - 1) {
                AudioFocusState.GAIN
            } else {
                AudioFocusState.LOSS_TRANSIENT
            }
            updateFocusState(req.stream, state)
        }
    }

    /**
     * 두 스트림이 동시에 요청될 때 기존 포커스 소유자의 상태 결정
     */
    private fun resolveInteraction(
        newReq: AudioFocusRequester,
        existing: AudioFocusRequester
    ): AudioFocusState {
        // 같은 스트림이면 기존은 LOSS
        if (newReq.stream == existing.stream) return AudioFocusState.LOSS

        return when (newReq.stream) {
            AudioStream.PHONE -> {
                // 전화: 미디어/내비 모두 pause
                AudioFocusState.LOSS_TRANSIENT
            }
            AudioStream.NAVIGATION -> {
                // 내비 안내: 미디어만 ducking, 다른 것은 영향 없음
                if (existing.stream == AudioStream.MEDIA) AudioFocusState.LOSS_DUCK
                else AudioFocusState.GAIN
            }
            AudioStream.NOTIFICATION -> {
                if (existing.stream == AudioStream.MEDIA && existing.canDuck) {
                    AudioFocusState.LOSS_DUCK
                } else AudioFocusState.GAIN
            }
            AudioStream.MEDIA -> {
                // 미디어 시작: 전화/내비가 있으면 미디어는 얻지 못하나 간소화 버전이라 그대로
                AudioFocusState.GAIN
            }
            else -> AudioFocusState.GAIN
        }
    }

    private fun updateFocusState(stream: AudioStream, state: AudioFocusState) {
        _focusStates.value = _focusStates.value.toMutableMap().apply {
            put(stream, state)
        }
    }

    /**
     * 테스트/시뮬레이션 편의 함수들
     */
    fun simulateNavPrompt() {
        val req = AudioFocusRequester(
            id = "nav_prompt_${System.currentTimeMillis()}",
            stream = AudioStream.NAVIGATION,
            zone = AudioZone.DRIVER,
            priority = 10
        )
        requestFocus(req)
    }

    fun simulateIncomingCall() {
        val req = AudioFocusRequester(
            id = "phone_call_${System.currentTimeMillis()}",
            stream = AudioStream.PHONE,
            zone = AudioZone.DRIVER,
            priority = 100,
            canDuck = false
        )
        requestFocus(req)
    }

    fun clearAll() {
        focusStack.clear()
        _focusStates.value = AudioStream.values().associateWith { AudioFocusState.NONE }
    }

    companion object {
        @Volatile private var instance: AudioFocusManager? = null
        fun getInstance(): AudioFocusManager =
            instance ?: synchronized(this) {
                instance ?: AudioFocusManager().also { instance = it }
            }
    }
}
