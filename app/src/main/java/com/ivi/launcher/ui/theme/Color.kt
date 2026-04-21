package com.ivi.launcher.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * IVI 런처 색상 팔레트
 * - 기본: 다크 테마 (블랙 + 블루)
 * - 야간 모드 지원
 */
object IVIColors {
    // 배경 계열
    val Black = Color(0xFF0A0A0A)
    val Surface = Color(0xFF1A1A1A)
    val SurfaceVariant = Color(0xFF2A2A2A)
    val SurfaceElevated = Color(0xFF333333)

    // 포인트 컬러
    val Blue = Color(0xFF2196F3)
    val BlueDark = Color(0xFF1976D2)
    val BlueLight = Color(0xFF64B5F6)

    // 텍스트
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B0B0)
    val TextTertiary = Color(0xFF707070)

    // 상태 표시
    val Divider = Color(0x33FFFFFF)
    val Warning = Color(0xFFFFB300)
    val Error = Color(0xFFE53935)
    val Success = Color(0xFF43A047)

    // 야간 모드(Amber) - 눈부심 최소화
    val NightAmber = Color(0xFFFF6F00)
    val NightAmberDim = Color(0xFFBF360C)
}
