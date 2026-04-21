package com.ivi.launcher.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ivi.launcher.ui.designsystem.IVIButton
import com.ivi.launcher.ui.designsystem.IVIButtonStyle
import com.ivi.launcher.ui.designsystem.IVIColors
import com.ivi.launcher.ui.designsystem.IVIIcons
import com.ivi.launcher.ui.designsystem.IVITypography

// ─────────────────────────────────────────────
//  공통 에러 레이아웃
// ─────────────────────────────────────────────

@Composable
private fun BaseErrorScreen(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    message: String,
    primaryAction: Pair<String, () -> Unit>? = null,
    secondaryAction: Pair<String, () -> Unit>? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(72.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text(text = title, style = IVITypography.headline3, color = IVIColors.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(text = message, style = IVITypography.body1, color = IVIColors.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(40.dp))
        if (primaryAction != null) {
            IVIButton(
                text = primaryAction.first,
                onClick = primaryAction.second,
                style = IVIButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        }
        if (secondaryAction != null) {
            Spacer(Modifier.height(12.dp))
            IVIButton(
                text = secondaryAction.first,
                onClick = secondaryAction.second,
                style = IVIButtonStyle.GHOST,
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        }
    }
}

// ─────────────────────────────────────────────
//  에러 화면 목록
// ─────────────────────────────────────────────

/**
 * 앱 크래시/오류 복구 화면
 *
 * 사용 예:
 * ```kotlin
 * CrashRecoveryScreen(onRestart = { restartApp() })
 * ```
 */
@Composable
fun CrashRecoveryScreen(
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BaseErrorScreen(
        icon = IVIIcons.System.warning,
        iconTint = IVIColors.danger,
        title = "문제가 발생했습니다",
        message = "앱을 다시 시작하거나\n잠시 후 다시 시도해주세요.",
        primaryAction = "다시 시작" to onRestart,
        modifier = modifier
    )
}

/**
 * 네트워크 오류 화면
 *
 * 사용 예:
 * ```kotlin
 * NetworkErrorScreen(onRetry = { reloadData() })
 * ```
 */
@Composable
fun NetworkErrorScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    BaseErrorScreen(
        icon = IVIIcons.Wifi.off,
        iconTint = IVIColors.warning,
        title = "네트워크 연결을 확인해주세요",
        message = "인터넷 연결이 불안정합니다.\n연결 상태를 확인한 후 다시 시도해주세요.",
        primaryAction = "다시 시도" to onRetry,
        modifier = modifier
    )
}

/**
 * 주행 중 사용 제한 화면
 *
 * 사용 예:
 * ```kotlin
 * DrivingRestrictionScreen(onSimplifiedMode = { showSimplified() })
 * ```
 */
@Composable
fun DrivingRestrictionScreen(
    onSimplifiedMode: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BaseErrorScreen(
        icon = IVIIcons.Navigation.car,
        iconTint = IVIColors.warning,
        title = "주행 중에는 사용할 수 없습니다",
        message = "안전을 위해 주행 중에는\n이 기능을 사용할 수 없습니다.\n차량을 정차한 후 이용해주세요.",
        primaryAction = if (onSimplifiedMode != null) "간소화 모드로 전환" to onSimplifiedMode else null,
        modifier = modifier
    )
}

/**
 * 권한 거부 화면
 *
 * 사용 예:
 * ```kotlin
 * PermissionDeniedScreen(
 *     permissionName = "위치",
 *     onGoToSettings = { openSettings() }
 * )
 * ```
 */
@Composable
fun PermissionDeniedScreen(
    permissionName: String = "필요한",
    onGoToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    BaseErrorScreen(
        icon = IVIIcons.System.warning,
        iconTint = IVIColors.danger,
        title = "권한이 필요합니다",
        message = "${permissionName} 권한이 허용되지 않았습니다.\n설정에서 권한을 허용해주세요.",
        primaryAction = "설정으로 이동" to onGoToSettings,
        modifier = modifier
    )
}

/**
 * 빈 상태 화면 (데이터 없음)
 *
 * 사용 예:
 * ```kotlin
 * EmptyStateScreen(
 *     message = "저장된 경로가 없습니다",
 *     ctaLabel = "경로 추가",
 *     onCta = { openRouteAdd() }
 * )
 * ```
 */
@Composable
fun EmptyStateScreen(
    message: String = "데이터가 없습니다",
    ctaLabel: String? = null,
    onCta: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BaseErrorScreen(
        icon = IVIIcons.System.search,
        iconTint = IVIColors.onSurfaceVariant,
        title = "목록이 비어있습니다",
        message = message,
        primaryAction = if (ctaLabel != null && onCta != null) ctaLabel to onCta else null,
        modifier = modifier
    )
}
