package com.ivi.launcher.ui.popup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ivi.launcher.model.PopupConfig
import com.ivi.launcher.model.PopupResult
import com.ivi.launcher.service.PopupManager

/**
 * 최상위 팝업 오버레이
 *
 * PopupManager.currentPopup 구독 → 타입별 UI 표시:
 *   - Confirm   : 확인/취소 다이얼로그 (dim 배경)
 *   - Alert     : 알림 다이얼로그 (dim 배경)
 *   - Toast     : 하단 토스트 (dim 없음)
 *   - BottomSheet: 하단 시트 (dim 배경)
 */
@Composable
fun PopupOverlay() {
    val manager = remember { PopupManager.getInstance() }
    val currentPopup by manager.currentPopup.collectAsState()

    AnimatedVisibility(
        visible = currentPopup != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        when (val popup = currentPopup) {
            is PopupConfig.Toast -> {
                // 토스트: dim 없이 하단 표시
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 120.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    ToastContent(popup)
                }
            }
            is PopupConfig.BottomSheet -> {
                // 바텀 시트: dim + 하단 정렬
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    BottomSheetContent(popup, manager)
                }
            }
            is PopupConfig.Confirm, is PopupConfig.Alert -> {
                // 일반 다이얼로그: dim + 중앙 정렬
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    when (popup) {
                        is PopupConfig.Confirm -> ConfirmDialog(popup, manager)
                        is PopupConfig.Alert   -> AlertDialogContent(popup, manager)
                        else -> Unit
                    }
                }
            }
            null -> Unit
        }
    }
}

// ─── 확인/취소 다이얼로그 ────────────────────────────────────────────────────

@Composable
private fun ConfirmDialog(config: PopupConfig.Confirm, manager: PopupManager) {
    Surface(
        modifier = Modifier.width(480.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(config.title, style = MaterialTheme.typography.titleLarge)
            Text(
                config.msg,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { manager.dismiss(config.callbackId, PopupResult.CANCELLED) }
                ) { Text("취소") }
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = { manager.dismiss(config.callbackId, PopupResult.CONFIRMED) }
                ) { Text("확인") }
            }
        }
    }
}

// ─── 알림 다이얼로그 ─────────────────────────────────────────────────────────

@Composable
private fun AlertDialogContent(config: PopupConfig.Alert, manager: PopupManager) {
    Surface(
        modifier = Modifier.width(400.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(config.title, style = MaterialTheme.typography.titleLarge)
            Text(
                config.msg,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(onClick = { manager.dismiss() }) { Text("확인") }
            }
        }
    }
}

// ─── 토스트 ──────────────────────────────────────────────────────────────────

@Composable
private fun ToastContent(config: PopupConfig.Toast) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        tonalElevation = 8.dp
    ) {
        Text(
            text = config.msg,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.inverseOnSurface
        )
    }
}

// ─── 바텀 시트 ───────────────────────────────────────────────────────────────

@Composable
private fun BottomSheetContent(config: PopupConfig.BottomSheet, manager: PopupManager) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                config.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                itemsIndexed(config.items) { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                manager.dismiss(
                                    config.callbackId,
                                    PopupResult.ITEM_SELECTED + index
                                )
                            }
                            .padding(vertical = 16.dp, horizontal = 8.dp)
                    ) {
                        Text(item, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (index < config.items.lastIndex) HorizontalDivider()
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(
                modifier = Modifier.align(Alignment.End),
                onClick = { manager.dismiss(config.callbackId, PopupResult.CANCELLED) }
            ) { Text("닫기") }
        }
    }
}
