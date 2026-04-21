package com.ivi.launcher.ui.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ivi.launcher.model.AudioFocusState
import com.ivi.launcher.model.AudioStream
import com.ivi.launcher.model.AudioZone
import com.ivi.launcher.service.AudioManagerService
import com.ivi.launcher.ui.theme.IVIColors

/**
 * 볼륨 믹서 UI
 * - 오디오 존 선택 (운전석/동승석/뒷좌석)
 * - 각 스트림별 슬라이더와 포커스 상태 표시
 * - 포커스 테스트 버튼: 내비 안내/전화 시뮬레이션
 */
@Composable
fun VolumeMixer(modifier: Modifier = Modifier) {
    val audio = AudioManagerService.getInstance()
    val volumes by audio.volumes.collectAsState()
    val muted by audio.mutedStreams.collectAsState()
    val focusStates by audio.audioFocusManager.focusStates.collectAsState()

    var selectedZone by remember { mutableStateOf(AudioZone.DRIVER) }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("볼륨 믹서", style = MaterialTheme.typography.titleLarge)

        // 오디오 존 선택
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AudioZone.values().toList()) { zone ->
                FilterChip(
                    selected = selectedZone == zone,
                    onClick = { selectedZone = zone },
                    label = { Text(zone.displayName) }
                )
            }
        }

        // 스트림별 슬라이더
        AudioStream.values().forEach { stream ->
            VolumeSliderRow(
                stream = stream,
                volume = volumes[selectedZone to stream] ?: stream.defaultVolume,
                isMuted = stream in muted,
                focusState = focusStates[stream] ?: AudioFocusState.NONE,
                onVolumeChange = { audio.setVolume(selectedZone, stream, it) },
                onToggleMute = { audio.toggleMute(stream) }
            )
        }

        // 포커스 테스트 버튼
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clickable { audio.audioFocusManager.simulateNavPrompt() },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Navigation, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("내비 안내 시뮬레이션", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clickable { audio.audioFocusManager.simulateIncomingCall() },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Phone, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Text("전화 수신 시뮬레이션", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderRow(
    stream: AudioStream,
    volume: Int,
    isMuted: Boolean,
    focusState: AudioFocusState,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                        contentDescription = null,
                        tint = if (isMuted) IVIColors.Error else MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = stream.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                FocusBadge(focusState)
                Text(
                    text = "$volume",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            Slider(
                value = volume.toFloat(),
                onValueChange = { onVolumeChange(it.toInt()) },
                valueRange = 0f..AudioStream.MAX_VOLUME.toFloat(),
                enabled = !isMuted
            )
        }
    }
}

@Composable
private fun FocusBadge(state: AudioFocusState) {
    val (label, color) = when (state) {
        AudioFocusState.GAIN -> "ACTIVE" to IVIColors.Success
        AudioFocusState.LOSS_DUCK -> "DUCK" to IVIColors.Warning
        AudioFocusState.LOSS_TRANSIENT -> "PAUSE" to IVIColors.Warning
        AudioFocusState.LOSS -> "LOSS" to IVIColors.Error
        AudioFocusState.NONE -> return
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
