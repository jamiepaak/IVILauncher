package com.ivi.launcher.util

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically

/**
 * IVI 공통 전환 애니메이션
 *
 * 차량 환경 최적화: 200~300ms 범위, 빠르지만 부드럽게.
 *
 * 사용 예:
 * ```kotlin
 * AnimatedVisibility(
 *     visible = isVisible,
 *     enter = IVIAnimation.fadeIn,
 *     exit = IVIAnimation.fadeOut
 * )
 *
 * // Navigation Compose
 * composable(
 *     route = "home",
 *     enterTransition = { IVIAnimation.slideUpEnter },
 *     exitTransition = { IVIAnimation.fadeExit }
 * )
 * ```
 */
object IVIAnimation {

    /** 기본 애니메이션 지속 시간 (ms) */
    const val DURATION_FAST = 150
    const val DURATION_NORMAL = 250
    const val DURATION_SLOW = 350

    // ──────────────── Enter ────────────────

    /** 페이드 인 */
    val fadeEnter: EnterTransition
        get() = fadeIn(tween(DURATION_NORMAL))

    /** 아래서 위로 슬라이드 + 페이드 */
    val slideUpEnter: EnterTransition
        get() = slideInVertically(
            animationSpec = tween(DURATION_NORMAL),
            initialOffsetY = { it / 4 }
        ) + fadeIn(tween(DURATION_NORMAL))

    /** 위에서 아래로 슬라이드 + 페이드 (드롭다운, 상단 알림) */
    val slideDownEnter: EnterTransition
        get() = slideInVertically(
            animationSpec = tween(DURATION_NORMAL),
            initialOffsetY = { -it / 4 }
        ) + fadeIn(tween(DURATION_NORMAL))

    /** 스케일 + 페이드 (팝업, 다이얼로그) */
    val scaleEnter: EnterTransition
        get() = scaleIn(
            animationSpec = tween(DURATION_FAST),
            initialScale = 0.92f
        ) + fadeIn(tween(DURATION_FAST))

    // ──────────────── Exit ────────────────

    /** 페이드 아웃 */
    val fadeExit: ExitTransition
        get() = fadeOut(tween(DURATION_NORMAL))

    /** 위로 슬라이드 + 페이드 */
    val slideUpExit: ExitTransition
        get() = slideOutVertically(
            animationSpec = tween(DURATION_NORMAL),
            targetOffsetY = { -it / 4 }
        ) + fadeOut(tween(DURATION_NORMAL))

    /** 아래로 슬라이드 + 페이드 */
    val slideDownExit: ExitTransition
        get() = slideOutVertically(
            animationSpec = tween(DURATION_NORMAL),
            targetOffsetY = { it / 4 }
        ) + fadeOut(tween(DURATION_NORMAL))

    /** 스케일 아웃 + 페이드 */
    val scaleExit: ExitTransition
        get() = scaleOut(
            animationSpec = tween(DURATION_FAST),
            targetScale = 0.92f
        ) + fadeOut(tween(DURATION_FAST))
}
