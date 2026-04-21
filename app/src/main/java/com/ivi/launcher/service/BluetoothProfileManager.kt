package com.ivi.launcher.service

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.ivi.launcher.util.IVIEvent
import com.ivi.launcher.util.IVIEventBus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 블루투스 프로필 종류 */
enum class BtProfile {
    /** Hands-Free Profile (전화 통화) */
    HFP,
    /** Advanced Audio Distribution Profile (음악 스트리밍) */
    A2DP,
    /** Phone Book Access Profile (연락처 동기화) */
    PBAP,
    /** Message Access Profile (메시지) */
    MAP
}

/** 연락처 동기화 상태 */
enum class ContactSyncState { IDLE, SYNCING, DONE, FAILED }

/**
 * 연결된 블루투스 기기 정보
 *
 * @param address MAC 주소
 * @param name 기기 표시 이름
 * @param connectedProfiles 연결된 프로필 목록
 * @param batteryLevel 기기 배터리 (0~100, null=미지원)
 * @param contactSyncState 연락처 동기화 상태
 */
data class BtDeviceInfo(
    val address: String,
    val name: String,
    val connectedProfiles: Set<BtProfile> = emptySet(),
    val batteryLevel: Int? = null,
    val contactSyncState: ContactSyncState = ContactSyncState.IDLE
)

/**
 * IVI 블루투스 프로필 매니저
 *
 * HFP/A2DP/PBAP/MAP 프로필 상태를 추적하고,
 * 연결/해제 이벤트를 Flow로 제공. 멀티 디바이스 최대 2대.
 *
 * 사용 예:
 * ```kotlin
 * val btManager = BluetoothProfileManager.getInstance(context)
 *
 * // 연결 기기 목록 구독
 * lifecycleScope.launch {
 *     btManager.connectedDevices.collect { devices ->
 *         updateBtDeviceList(devices)
 *     }
 * }
 *
 * // 특정 프로필 연결 여부 확인
 * val hasPhone = btManager.isProfileConnected(deviceAddress, BtProfile.HFP)
 * ```
 */
class BluetoothProfileManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /** 최대 동시 연결 기기 수 */
    private val MAX_DEVICES = 2

    private val _connectedDevices = MutableStateFlow<Map<String, BtDeviceInfo>>(emptyMap())

    /** 연결된 기기 맵 (address → BtDeviceInfo) Flow */
    val connectedDevices: StateFlow<Map<String, BtDeviceInfo>> = _connectedDevices.asStateFlow()

    /** 첫 번째 연결 기기 (주 디바이스) */
    val primaryDevice: BtDeviceInfo? get() = _connectedDevices.value.values.firstOrNull()

    /** 두 번째 연결 기기 (보조 디바이스) */
    val secondaryDevice: BtDeviceInfo? get() = _connectedDevices.value.values.drop(1).firstOrNull()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
            when (intent.action) {
                BluetoothDevice.ACTION_ACL_CONNECTED    -> device?.let { onDeviceConnected(it) }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> device?.let { onDeviceDisconnected(it) }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> { /* 페어링 상태 변경 */ }
            }
        }
    }

    init {
        registerReceiver()
    }

    private fun registerReceiver() {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        }
        context.registerReceiver(receiver, filter)
    }

    private fun onDeviceConnected(device: BluetoothDevice) {
        val current = _connectedDevices.value.toMutableMap()
        if (current.size >= MAX_DEVICES) return

        val name = device.name ?: "알 수 없는 기기"
        val info = BtDeviceInfo(
            address = device.address,
            name = name,
            connectedProfiles = setOf(BtProfile.A2DP, BtProfile.HFP)
        )
        current[device.address] = info
        _connectedDevices.value = current

        IVIEventBus.emit(IVIEvent.BluetoothEvent(name, connected = true))

        // PBAP 연락처 동기화 시작
        scope.launch { syncContacts(device.address) }
    }

    private fun onDeviceDisconnected(device: BluetoothDevice) {
        val current = _connectedDevices.value.toMutableMap()
        val name = current[device.address]?.name ?: device.name ?: "기기"
        current.remove(device.address)
        _connectedDevices.value = current

        IVIEventBus.emit(IVIEvent.BluetoothEvent(name, connected = false))
    }

    /** PBAP 연락처 동기화 (실제 구현에서는 BluetoothPbapClient 사용) */
    private suspend fun syncContacts(address: String) {
        updateDevice(address) { it.copy(contactSyncState = ContactSyncState.SYNCING) }
        // 실제 구현: BluetoothPbapClient로 연락처 다운로드
        // 여기서는 완료 상태로 즉시 전환 (Mock)
        updateDevice(address) { it.copy(contactSyncState = ContactSyncState.DONE) }
    }

    /** 기기 정보 업데이트 헬퍼 */
    private fun updateDevice(address: String, transform: (BtDeviceInfo) -> BtDeviceInfo) {
        val current = _connectedDevices.value.toMutableMap()
        current[address]?.let { current[address] = transform(it) }
        _connectedDevices.value = current
    }

    /**
     * 특정 프로필 연결 여부 확인
     *
     * @param address 기기 MAC 주소
     * @param profile 확인할 프로필
     */
    fun isProfileConnected(address: String, profile: BtProfile): Boolean =
        _connectedDevices.value[address]?.connectedProfiles?.contains(profile) == true

    /**
     * 블루투스 활성화 여부 확인
     */
    fun isBluetoothEnabled(): Boolean =
        BluetoothAdapter.getDefaultAdapter()?.isEnabled == true

    fun release() {
        runCatching { context.unregisterReceiver(receiver) }
    }

    companion object {
        @Volatile private var instance: BluetoothProfileManager? = null

        fun getInstance(context: Context): BluetoothProfileManager =
            instance ?: synchronized(this) {
                instance ?: BluetoothProfileManager(context.applicationContext).also { instance = it }
            }
    }
}
