package com.ivi.launcher.ui.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ─────────────────────────────────────────────
//  IVI 디자인 시스템 색상 토큰
// ─────────────────────────────────────────────

/** 주간/야간 자동 전환 색상 토큰 */
object IVIColors {
    val primary = Color(0xFF007AFF)
    val primaryVariant = Color(0xFF0051D5)
    val secondary = Color(0xFF34C759)
    val danger = Color(0xFFFF3B30)
    val warning = Color(0xFFFF9500)
    val surface = Color(0xFF1C1C1E)
    val surfaceVariant = Color(0xFF2C2C2E)
    val background = Color(0xFF0D0D0D)
    val onPrimary = Color.White
    val onSurface = Color(0xFFE5E5EA)
    val onSurfaceVariant = Color(0xFF98989D)
    val divider = Color(0xFF38383A)

    // 야간 강조 (황색 계열)
    val nightAccent = Color(0xFFFFCC00)
}

// ─────────────────────────────────────────────
//  IVI 버튼
// ─────────────────────────────────────────────

/** 버튼 스타일 */
enum class IVIButtonStyle { PRIMARY, SECONDARY, DANGER, GHOST }

/**
 * IVI 공통 버튼
 *
 * 최소 터치 영역 76dp 보장.
 *
 * 사용 예:
 * ```kotlin
 * IVIButton(text = "확인", style = IVIButtonStyle.PRIMARY, onClick = { ... })
 * IVIButton(text = "취소", style = IVIButtonStyle.GHOST, onClick = { ... })
 * ```
 */
@Composable
fun IVIButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: IVIButtonStyle = IVIButtonStyle.PRIMARY,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val bgColor = when (style) {
        IVIButtonStyle.PRIMARY -> if (enabled) IVIColors.primary else IVIColors.surfaceVariant
        IVIButtonStyle.SECONDARY -> if (enabled) IVIColors.surfaceVariant else IVIColors.surface
        IVIButtonStyle.DANGER -> if (enabled) IVIColors.danger else IVIColors.surfaceVariant
        IVIButtonStyle.GHOST -> Color.Transparent
    }
    val textColor = when (style) {
        IVIButtonStyle.GHOST -> if (enabled) IVIColors.primary else IVIColors.onSurfaceVariant
        else -> if (enabled) IVIColors.onPrimary else IVIColors.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.2f))
            ) { onClick() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = textColor, modifier = Modifier.size(24.dp))
            }
            Text(text = text, style = IVITypography.button, color = textColor)
        }
    }
}

// ─────────────────────────────────────────────
//  IVI 카드
// ─────────────────────────────────────────────

/**
 * IVI 기본 카드
 *
 * 사용 예:
 * ```kotlin
 * IVICard { Text("카드 내용") }
 * IVICard(onClick = { /* 클릭 처리 */ }) { Text("클릭 가능 카드") }
 * ```
 */
@Composable
fun IVICard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = Color.White.copy(alpha = 0.1f))
        ) { onClick() }
    } else Modifier

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(IVIColors.surfaceVariant)
            .then(clickModifier)
            .padding(16.dp)
    ) {
        content()
    }
}

// ─────────────────────────────────────────────
//  IVI 텍스트 필드
// ─────────────────────────────────────────────

/** 텍스트 필드 스타일 */
enum class IVITextFieldStyle { DEFAULT, SEARCH, ERROR }

/**
 * IVI 텍스트 필드
 *
 * 사용 예:
 * ```kotlin
 * IVITextField(
 *     value = text,
 *     onValueChange = { text = it },
 *     placeholder = "검색어를 입력하세요",
 *     style = IVITextFieldStyle.SEARCH
 * )
 * ```
 */
@Composable
fun IVITextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    style: IVITextFieldStyle = IVITextFieldStyle.DEFAULT,
    leadingIcon: ImageVector? = null
) {
    val borderColor = when (style) {
        IVITextFieldStyle.ERROR -> IVIColors.danger
        IVITextFieldStyle.SEARCH -> IVIColors.primary
        else -> IVIColors.divider
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(IVIColors.surfaceVariant)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (style == IVITextFieldStyle.ERROR) IVIColors.danger else IVIColors.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(text = placeholder, style = IVITypography.body1, color = IVIColors.onSurfaceVariant)
            }
            // 실제 구현에서는 BasicTextField 사용
        }
    }
}

// ─────────────────────────────────────────────
//  IVI 슬라이더 (볼륨/밝기용 대형)
// ─────────────────────────────────────────────

/**
 * IVI 대형 슬라이더
 *
 * 차량 환경에서 터치하기 쉽도록 최소 높이 76dp.
 *
 * 사용 예:
 * ```kotlin
 * IVISlider(
 *     value = volume,
 *     onValueChange = { volume = it },
 *     label = "볼륨"
 * )
 * ```
 */
@Composable
fun IVISlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    label: String? = null,
    leadingIcon: ImageVector? = null
) {
    Column(modifier = modifier) {
        if (label != null) {
            Text(text = label, style = IVITypography.caption, color = IVIColors.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.defaultMinSize(minHeight = 76.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = IVIColors.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = IVIColors.primary,
                    activeTrackColor = IVIColors.primary,
                    inactiveTrackColor = IVIColors.divider
                )
            )
        }
    }
}

// ─────────────────────────────────────────────
//  IVI 스위치
// ─────────────────────────────────────────────

/**
 * IVI 토글 스위치
 *
 * 사용 예:
 * ```kotlin
 * IVISwitch(checked = enabled, onCheckedChange = { enabled = it }, label = "블루투스")
 * ```
 */
@Composable
fun IVISwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier.defaultMinSize(minHeight = 76.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (label != null) {
            Text(
                text = label,
                style = IVITypography.body1,
                color = if (enabled) IVIColors.onSurface else IVIColors.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = IVIColors.secondary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = IVIColors.divider
            )
        )
    }
}

// ─────────────────────────────────────────────
//  IVI 리스트 아이템
// ─────────────────────────────────────────────

/**
 * IVI 리스트 아이템 (아이콘 + 제목 + 부제 + 액션)
 *
 * 사용 예:
 * ```kotlin
 * IVIListItem(
 *     icon = IVIIcons.Bluetooth.connected,
 *     title = "내 폰",
 *     subtitle = "연결됨",
 *     onClick = { }
 * )
 * ```
 */
@Composable
fun IVIListItem(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = Color.White.copy(alpha = 0.1f))
        ) { onClick() }
    } else Modifier

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 76.dp)
            .then(clickModifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = IVIColors.onSurface,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = IVITypography.body2,
                color = IVIColors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = IVITypography.caption,
                    color = IVIColors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingContent != null) {
            Spacer(Modifier.width(12.dp))
            trailingContent()
        }
    }
}

// ─────────────────────────────────────────────
//  IVI 바텀 시트
// ─────────────────────────────────────────────

/**
 * IVI 바텀 시트 (드래그 핸들 포함)
 *
 * 사용 예:
 * ```kotlin
 * IVIBottomSheet(
 *     isVisible = showSheet,
 *     onDismiss = { showSheet = false }
 * ) {
 *     Text("바텀 시트 내용")
 * }
 * ```
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IVIBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (isVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = IVIColors.surfaceVariant,
            modifier = modifier
        ) {
            content()
        }
    }
}

// ─────────────────────────────────────────────
//  IVI 프로그레스 바
// ─────────────────────────────────────────────

/**
 * IVI 선형 프로그레스 바
 *
 * 사용 예:
 * ```kotlin
 * IVIProgressBar(progress = 0.7f)                         // 선형
 * IVIProgressBar(progress = null)                         // 무한 로딩
 * IVICircularProgress(progress = 0.7f, size = 48.dp)     // 원형
 * ```
 */
@Composable
fun IVIProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = IVIColors.primary,
    trackColor: Color = IVIColors.divider
) {
    if (progress != null) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = modifier.fillMaxWidth().height(height).clip(CircleShape),
            color = color,
            trackColor = trackColor
        )
    } else {
        LinearProgressIndicator(
            modifier = modifier.fillMaxWidth().height(height).clip(CircleShape),
            color = color,
            trackColor = trackColor
        )
    }
}

/** IVI 원형 프로그레스 인디케이터 */
@Composable
fun IVICircularProgress(
    progress: Float?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    strokeWidth: Dp = 4.dp,
    color: Color = IVIColors.primary
) {
    if (progress != null) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = modifier.size(size),
            color = color,
            trackColor = IVIColors.divider,
            strokeWidth = strokeWidth
        )
    } else {
        CircularProgressIndicator(
            modifier = modifier.size(size),
            color = color,
            trackColor = IVIColors.divider,
            strokeWidth = strokeWidth
        )
    }
}

// ─────────────────────────────────────────────
//  IVI 배지
// ─────────────────────────────────────────────

/**
 * IVI 숫자 배지
 *
 * 사용 예:
 * ```kotlin
 * Box {
 *     Icon(...)
 *     IVIBadge(count = 3, modifier = Modifier.align(Alignment.TopEnd))
 * }
 * ```
 */
@Composable
fun IVIBadge(
    count: Int,
    modifier: Modifier = Modifier,
    backgroundColor: Color = IVIColors.danger,
    textColor: Color = Color.White
) {
    if (count <= 0) return
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = 5.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            style = IVITypography.label,
            color = textColor
        )
    }
}

/** IVI 점 배지 (숫자 없이 알림 표시) */
@Composable
fun IVIDotBadge(
    modifier: Modifier = Modifier,
    color: Color = IVIColors.danger,
    size: Dp = 10.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}
