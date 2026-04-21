package com.ivi.launcher.util

import kotlin.math.roundToInt

/**
 * 단위 변환 유틸리티
 *
 * 설정에서 선택한 단위계(메트릭/임페리얼)에 따라 자동 변환.
 *
 * 사용 예:
 * ```kotlin
 * UnitConverter.kmToMile(100f)        // 62.14
 * UnitConverter.celsiusToFahrenheit(25f) // 77.0
 * UnitConverter.formatSpeed(120, UnitSystem.METRIC) // "120 km/h"
 * ```
 */
object UnitConverter {

    /** 단위 시스템 선택 */
    enum class UnitSystem { METRIC, IMPERIAL }

    // ──────────────── 거리 ────────────────

    /** km → mile 변환 */
    fun kmToMile(km: Float): Float = km * 0.621371f

    /** mile → km 변환 */
    fun mileToKm(mile: Float): Float = mile * 1.60934f

    /** 현재 단위에 맞는 거리 문자열 반환 */
    fun formatDistance(km: Float, system: UnitSystem): String {
        return when (system) {
            UnitSystem.METRIC -> "%.1f km".format(km)
            UnitSystem.IMPERIAL -> "%.1f mi".format(kmToMile(km))
        }
    }

    // ──────────────── 속도 ────────────────

    /** 현재 단위에 맞는 속도 문자열 반환 */
    fun formatSpeed(kmh: Int, system: UnitSystem): String {
        return when (system) {
            UnitSystem.METRIC -> "$kmh km/h"
            UnitSystem.IMPERIAL -> "${kmToMile(kmh.toFloat()).roundToInt()} mph"
        }
    }

    // ──────────────── 온도 ────────────────

    /** ℃ → ℉ 변환 */
    fun celsiusToFahrenheit(celsius: Float): Float = celsius * 9f / 5f + 32f

    /** ℉ → ℃ 변환 */
    fun fahrenheitToCelsius(fahrenheit: Float): Float = (fahrenheit - 32f) * 5f / 9f

    /** 현재 단위에 맞는 온도 문자열 반환 */
    fun formatTemperature(celsius: Float, system: UnitSystem): String {
        return when (system) {
            UnitSystem.METRIC -> "%.1f°C".format(celsius)
            UnitSystem.IMPERIAL -> "%.1f°F".format(celsiusToFahrenheit(celsius))
        }
    }

    // ──────────────── 연료량 ────────────────

    /** L → gallon 변환 */
    fun literToGallon(liter: Float): Float = liter * 0.264172f

    /** gallon → L 변환 */
    fun gallonToLiter(gallon: Float): Float = gallon * 3.78541f

    /** 현재 단위에 맞는 연료량 문자열 반환 */
    fun formatFuel(liter: Float, system: UnitSystem): String {
        return when (system) {
            UnitSystem.METRIC -> "%.1f L".format(liter)
            UnitSystem.IMPERIAL -> "%.2f gal".format(literToGallon(liter))
        }
    }

    // ──────────────── 연비 ────────────────

    /** L/100km → MPG 변환 */
    fun lPer100kmToMpg(lPer100km: Float): Float =
        if (lPer100km == 0f) 0f else 235.215f / lPer100km

    /** 현재 단위에 맞는 연비 문자열 반환 */
    fun formatFuelEfficiency(lPer100km: Float, system: UnitSystem): String {
        return when (system) {
            UnitSystem.METRIC -> "%.1f L/100km".format(lPer100km)
            UnitSystem.IMPERIAL -> "%.1f mpg".format(lPer100kmToMpg(lPer100km))
        }
    }
}
