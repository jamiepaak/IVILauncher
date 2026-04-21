package com.ivi.launcher.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 주간/야간 리소스 자동 선택 유틸리티
 *
 * 사용 예:
 * ```kotlin
 * val bgColor = ResourceUtils.selectByMode(
 *     isNightMode = isNight,
 *     day = Color(0xFFFFFFFF),
 *     night = Color(0xFF1A1A2E)
 * )
 * ```
 */
object ResourceUtils {

    /**
     * 주간/야간 모드에 따라 값 선택
     *
     * @param isNightMode true이면 night 값 반환
     * @param day 주간 값
     * @param night 야간 값
     */
    fun <T> selectByMode(isNightMode: Boolean, day: T, night: T): T =
        if (isNightMode) night else day

    /**
     * 조도(0f~1f)를 기반으로 야간 모드 여부 판단
     * 0.3 이하이면 야간으로 판단
     *
     * @param lightLevel 조도 센서 값 (0f=완전 어둠, 1f=최대 밝기)
     */
    fun isNightByLightLevel(lightLevel: Float): Boolean = lightLevel <= 0.3f

    /**
     * 시간(0~23시)을 기반으로 야간 모드 여부 판단
     * 20시 이후 ~ 6시 이전을 야간으로 판단
     *
     * @param hour 현재 시간 (0~23)
     */
    fun isNightByHour(hour: Int): Boolean = hour >= 20 || hour < 6

    /**
     * 주간/야간 색상 쌍
     *
     * @property day 주간 색상
     * @property night 야간 색상
     */
    data class DayNightColor(val day: Color, val night: Color)

    /** IVI 표준 주간/야간 배경 색상 */
    val backgroundColors = DayNightColor(
        day = Color(0xFFF5F5F5),
        night = Color(0xFF0D0D1A)
    )

    /** IVI 표준 주간/야간 표면 색상 */
    val surfaceColors = DayNightColor(
        day = Color(0xFFFFFFFF),
        night = Color(0xFF1A1A2E)
    )

    /** IVI 표준 주간/야간 텍스트 색상 */
    val textColors = DayNightColor(
        day = Color(0xFF1C1C1E),
        night = Color(0xFFE5E5EA)
    )

    /** IVI 표준 주간/야간 보조 텍스트 색상 */
    val secondaryTextColors = DayNightColor(
        day = Color(0xFF6C6C70),
        night = Color(0xFF98989D)
    )
}

/**
 * Compose 확장: isNightMode 파라미터로 주간/야간 색상 자동 선택
 */
@Composable
fun ResourceUtils.DayNightColor.current(isNightMode: Boolean): Color =
    if (isNightMode) night else day
