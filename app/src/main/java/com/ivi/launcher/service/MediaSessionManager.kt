package com.ivi.launcher.service

import android.view.KeyEvent
import com.ivi.launcher.util.IVIEvent
import com.ivi.launcher.util.IVIEventBus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 미디어 세션 정보
 *
 * @param appId 앱 패키지명
 * @param appName 앱 표시 이름 (예: "멜론")
 * @param title 현재 곡 제목
 * @param artist 아티스트명
 * @param albumArtUri 앨범 아트 URI
 * @param isPlaying 재생 중 여부
 * @param durationMs 전체 재생 시간 (ms)
 * @param positionMs 현재 재생 위치 (ms)
 */
data class MediaSessionInfo(
    val appId: String,
    val appName: String,
    val title: String = "",
    val artist: String = "",
    val albumArtUri: String? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L
)

/**
 * 미디어 세션 콜백 인터페이스
 * 앱이 등록 시 제공하는 제어 핸들러.
 */
interface MediaSessionCallback {
    fun onPlay()
    fun onPause()
    fun onNext()
    fun onPrevious()
    fun onSeekTo(positionMs: Long) {}
    fun onStop() {}
}

/**
 * IVI 미디어 세션 매니저
 *
 * 모든 미디어 앱을 동일한 인터페이스로 제어.
 * 스티어링 휠 하드키 이벤트를 활성 세션으로 라우팅.
 *
 * 앱 등록 예:
 * ```kotlin
 * MediaSessionManager.getInstance().registerSession(
 *     info = MediaSessionInfo(appId = "com.ivi.music", appName = "멜론"),
 *     callback = object : MediaSessionCallback {
 *         override fun onPlay()     { player.play() }
 *         override fun onPause()    { player.pause() }
 *         override fun onNext()     { player.skipNext() }
 *         override fun onPrevious() { player.skipPrevious() }
 *     }
 * )
 * ```
 *
 * 런처/스티어링 휠에서 제어:
 * ```kotlin
 * MediaSessionManager.getInstance().activeSession?.play()
 * MediaSessionManager.getInstance().activeSession?.next()
 * ```
 */
class MediaSessionManager private constructor() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    /** 등록된 세션 맵 (appId → 세션) */
    private val sessions = mutableMapOf<String, RegisteredSession>()

    /** 현재 활성 세션 ID */
    private var activeSessionId: String? = null

    private val _activeMeta = MutableStateFlow<MediaSessionInfo?>(null)

    /** 현재 재생 중인 미디어 메타데이터 Flow */
    val activeMeta: StateFlow<MediaSessionInfo?> = _activeMeta.asStateFlow()

    /** 활성 세션 제어 핸들 */
    val activeSession: SessionController? get() {
        val id = activeSessionId ?: return null
        return sessions[id]?.controller
    }

    /**
     * 미디어 세션 등록
     *
     * @param info 앱 및 미디어 정보
     * @param callback 재생 제어 콜백
     */
    fun registerSession(info: MediaSessionInfo, callback: MediaSessionCallback) {
        val controller = SessionController(info.appId, callback)
        sessions[info.appId] = RegisteredSession(info, callback, controller)
        // 등록 시 활성 세션이 없으면 자동 활성화
        if (activeSessionId == null) {
            activateSession(info.appId)
        }
    }

    /**
     * 미디어 세션 해제
     *
     * @param appId 해제할 앱 패키지명
     */
    fun unregisterSession(appId: String) {
        sessions.remove(appId)
        if (activeSessionId == appId) {
            activeSessionId = sessions.keys.firstOrNull()
            _activeMeta.value = sessions[activeSessionId]?.info
        }
    }

    /**
     * 활성 세션 전환
     *
     * @param appId 활성화할 앱 패키지명
     */
    fun activateSession(appId: String) {
        if (!sessions.containsKey(appId)) return
        activeSessionId = appId
        _activeMeta.value = sessions[appId]?.info
    }

    /**
     * 미디어 메타데이터 업데이트 (앱에서 호출)
     *
     * @param appId 앱 패키지명
     * @param update 업데이트할 세션 정보
     */
    fun updateMetadata(appId: String, update: MediaSessionInfo) {
        val session = sessions[appId] ?: return
        sessions[appId] = session.copy(info = update)
        if (activeSessionId == appId) {
            _activeMeta.value = update
            IVIEventBus.emit(IVIEvent.MediaChanged(update.title, update.artist, update.albumArtUri))
        }
    }

    /**
     * 스티어링 휠 하드키 이벤트 처리
     * KeyEvent.KEYCODE_MEDIA_* 이벤트를 활성 세션으로 전달.
     *
     * @param keyCode KeyEvent 코드
     * @return 이벤트 소비 여부
     */
    fun handleHardKey(keyCode: Int): Boolean {
        val session = activeSession ?: return false
        return when (keyCode) {
            KeyEvent.KEYCODE_MEDIA_PLAY        -> { session.play(); true }
            KeyEvent.KEYCODE_MEDIA_PAUSE       -> { session.pause(); true }
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE  -> { session.togglePlayPause(); true }
            KeyEvent.KEYCODE_MEDIA_NEXT        -> { session.next(); true }
            KeyEvent.KEYCODE_MEDIA_PREVIOUS    -> { session.previous(); true }
            KeyEvent.KEYCODE_MEDIA_STOP        -> { session.stop(); true }
            else -> false
        }
    }

    private data class RegisteredSession(
        val info: MediaSessionInfo,
        val callback: MediaSessionCallback,
        val controller: SessionController
    )

    /** 세션 제어 핸들 (외부에서 재생 제어 시 사용) */
    inner class SessionController internal constructor(
        val appId: String,
        private val callback: MediaSessionCallback
    ) {
        fun play() = callback.onPlay()
        fun pause() = callback.onPause()
        fun next() = callback.onNext()
        fun previous() = callback.onPrevious()
        fun stop() = callback.onStop()
        fun seekTo(positionMs: Long) = callback.onSeekTo(positionMs)
        fun togglePlayPause() {
            val isPlaying = sessions[appId]?.info?.isPlaying ?: false
            if (isPlaying) callback.onPause() else callback.onPlay()
        }
    }

    companion object {
        @Volatile private var instance: MediaSessionManager? = null

        fun getInstance(): MediaSessionManager =
            instance ?: synchronized(this) {
                instance ?: MediaSessionManager().also { instance = it }
            }
    }
}
