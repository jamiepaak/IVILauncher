package com.ivi.launcher.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 시간 포맷 유틸리티
 *
 * 사용 예:
 * ```kotlin
 * TimeUtils.formatTime(System.currentTimeMillis(), use24Hour = true) // "14:30"
 * TimeUtils.formatRelative(pastTimestamp) // "5분 전"
 * ```
 */
object TimeUtils {

    /** 시각 포맷 (12시 또는 24시) */
    fun formatTime(timestamp: Long, use24Hour: Boolean = true): String {
        val pattern = if (use24Hour) "HH:mm" else "hh:mm a"
        return SimpleDateFormat(pattern, Locale.KOREAN).format(Date(timestamp))
    }

    /** 날짜 포맷 (2024년 1월 1일) */
    fun formatDate(timestamp: Long): String {
        return SimpleDateFormat("yyyy년 M월 d일", Locale.KOREAN).format(Date(timestamp))
    }

    /** 날짜+시각 포맷 */
    fun formatDateTime(timestamp: Long, use24Hour: Boolean = true): String {
        val pattern = if (use24Hour) "yyyy년 M월 d일 HH:mm" else "yyyy년 M월 d일 hh:mm a"
        return SimpleDateFormat(pattern, Locale.KOREAN).format(Date(timestamp))
    }

    /**
     * 상대 시간 표현 ("방금 전", "5분 전", "2시간 전", ...)
     *
     * @param timestamp 과거 시각 (epoch ms)
     * @param now 현재 시각 (기본값: 시스템 시간)
     */
    fun formatRelative(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val diff = now - timestamp
        return when {
            diff < 60_000L -> "방금 전"
            diff < 3_600_000L -> "${diff / 60_000}분 전"
            diff < 86_400_000L -> "${diff / 3_600_000}시간 전"
            diff < 2_592_000_000L -> "${diff / 86_400_000}일 전"
            else -> formatDate(timestamp)
        }
    }

    /** ETA(도착 예상 시간) 포맷 — 분 단위 차이를 "약 N분" 형태로 반환 */
    fun formatEta(etaTimestamp: Long, now: Long = System.currentTimeMillis()): String {
        val diffMin = ((etaTimestamp - now) / 60_000).coerceAtLeast(0)
        return when {
            diffMin < 1L -> "곧 도착"
            diffMin < 60L -> "약 ${diffMin}분"
            else -> "약 ${diffMin / 60}시간 ${diffMin % 60}분"
        }
    }

    /** 초 단위를 "mm:ss" 형태로 포맷 (미디어 재생 시간) */
    fun formatDuration(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%02d:%02d".format(m, s)
    }
}
