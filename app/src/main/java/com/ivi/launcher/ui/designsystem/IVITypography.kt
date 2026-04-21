package com.ivi.launcher.ui.designsystem

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * IVI 차량용 타이포그래피 시스템
 *
 * 차량 환경 최적화 원칙:
 * - 최소 글자 크기 16sp (주행 중 가독성)
 * - Bold/Medium weight 우선 (진동/광원 환경)
 * - 자간 넓게 (빠른 독해)
 *
 * 사용 예:
 * ```kotlin
 * Text(text = "헤드라인", style = IVITypography.headline1)
 * Text(text = "본문", style = IVITypography.body1)
 * ```
 */
object IVITypography {

    // ──────────────── Headline ────────────────

    /** 대형 화면 주요 제목 (40sp) */
    val headline1 = TextStyle(
        fontSize = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        lineHeight = 48.sp
    )

    /** 섹션 제목 (32sp) */
    val headline2 = TextStyle(
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
        lineHeight = 40.sp
    )

    /** 카드 제목 (28sp) */
    val headline3 = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
        lineHeight = 36.sp
    )

    // ──────────────── Title ────────────────

    /** 화면 제목 (24sp) */
    val title1 = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.15.sp,
        lineHeight = 32.sp
    )

    /** 리스트 아이템 제목 (20sp) */
    val title2 = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp,
        lineHeight = 28.sp
    )

    /** 소형 제목 (18sp) */
    val title3 = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp,
        lineHeight = 24.sp
    )

    // ──────────────── Body ────────────────

    /** 기본 본문 (16sp) — 차량 환경 최소 크기 */
    val body1 = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.5.sp,
        lineHeight = 24.sp
    )

    /** 보조 본문 (16sp, Medium) */
    val body2 = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp,
        lineHeight = 22.sp
    )

    // ──────────────── Caption ────────────────

    /** 보조 설명 (14sp) */
    val caption = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.4.sp,
        lineHeight = 20.sp
    )

    /** 배지/레이블 (12sp) */
    val label = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
        lineHeight = 16.sp
    )

    // ──────────────── 특수 용도 ────────────────

    /** 속도계/수치 표시용 (대형 숫자) */
    val speedometer = TextStyle(
        fontSize = 64.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = (-1).sp,
        lineHeight = 72.sp
    )

    /** 버튼 레이블 */
    val button = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.25.sp,
        lineHeight = 20.sp
    )
}
