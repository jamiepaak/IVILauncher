package com.ivi.launcher.service

import com.ivi.launcher.model.AudioStream
import com.ivi.launcher.model.AudioZone
import com.ivi.launcher.util.AudioFocusManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * IVI 오디오 매니저
 *
 * 기능:
 *  - 오디오 존(Zone)별/스트림별 볼륨 관리
 *  - AudioFocusManager 와 연동하여 ducking/pause 시뮬레이션
 *
 * 볼륨 값: 0 ~ 100
 */
class AudioManagerService private constructor() {

    // Zone + Stream 조합을 키로 한 볼륨 상태
    private val _volumes = MutableStateFlow<Map<Pair<AudioZone, AudioStream>, Int>>(
        buildInitialVolumes()
    )
    val volumes: StateFlow<Map<Pair<AudioZone, AudioStream>, Int>> = _volumes.asStateFlow()

    // 음소거 상태
    private val _mutedStreams = MutableStateFlow<Set<AudioStream>>(emptySet())
    val mutedStreams: StateFlow<Set<AudioStream>> = _mutedStreams.asStateFlow()

    val audioFocusManager = AudioFocusManager.getInstance()

    private fun buildInitialVolumes(): Map<Pair<AudioZone, AudioStream>, Int> {
        val map = mutableMapOf<Pair<AudioZone, AudioStream>, Int>()
        AudioZone.values().forEach { zone ->
            AudioStream.values().forEach { stream ->
                map[zone to stream] = stream.defaultVolume
            }
        }
        return map
    }

    /**
     * 특정 존/스트림 볼륨 설정
     */
    fun setVolume(zone: AudioZone, stream: AudioStream, volume: Int) {
        val clamped = volume.coerceIn(0, AudioStream.MAX_VOLUME)
        _volumes.value = _volumes.value.toMutableMap().apply {
            put(zone to stream, clamped)
        }
    }

    fun getVolume(zone: AudioZone, stream: AudioStream): Int =
        _volumes.value[zone to stream] ?: stream.defaultVolume

    /**
     * 스트림 음소거 토글
     */
    fun toggleMute(stream: AudioStream) {
        val current = _mutedStreams.value
        _mutedStreams.value = if (stream in current) {
            current - stream
        } else {
            current + stream
        }
    }

    fun isMuted(stream: AudioStream): Boolean = stream in _mutedStreams.value

    /**
     * 마스터 볼륨은 모든 스트림에 일괄 적용 (간소화 버전)
     */
    fun setMasterVolume(volume: Int) {
        AudioZone.values().forEach { zone ->
            setVolume(zone, AudioStream.MASTER, volume)
        }
    }

    companion object {
        @Volatile private var instance: AudioManagerService? = null
        fun getInstance(): AudioManagerService =
            instance ?: synchronized(this) {
                instance ?: AudioManagerService().also { instance = it }
            }
    }
}
