package com.ivi.launcher.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ivi.launcher.ui.designsystem.IVICircularProgress
import com.ivi.launcher.ui.designsystem.IVIColors
import com.ivi.launcher.ui.designsystem.IVIIcons
import com.ivi.launcher.ui.designsystem.IVITypography
import kotlinx.coroutines.delay

/**
 * 앱 스플래시 화면
 *
 * 앱 시작 시 로고와 로딩 인디케이터를 표시 (1~2초).
 * onReady 콜백 호출 시 자동 종료.
 *
 * 사용 예:
 * ```kotlin
 * AppSplashScreen(
 *     appName = "내비게이션",
 *     durationMs = 1500,
 *     onFinished = { navigateToMain() }
 * )
 * ```
 */
@Composable
fun AppSplashScreen(
    appName: String = "IVI Launcher",
    durationMs: Long = 1500L,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
        delay(durationMs)
        visible = false
        delay(300) // 페이드아웃 완료 대기
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(400)),
        exit = fadeOut(tween(300))
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(IVIColors.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = IVIIcons.Navigation.car,
                    contentDescription = null,
                    tint = IVIColors.primary,
                    modifier = Modifier.size(96.dp)
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = appName,
                    style = IVITypography.headline2,
                    color = IVIColors.onSurface
                )
                Spacer(Modifier.height(48.dp))
                IVICircularProgress(progress = null, size = 40.dp)
            }
        }
    }
}

/**
 * 앱 전환 시 페이드 오버레이 (트랜지션 화면)
 *
 * 앱 간 전환 시 검정 페이드 효과.
 *
 * 사용 예:
 * ```kotlin
 * TransitionScreen(isVisible = isSwitchingApp)
 * ```
 */
@Composable
fun TransitionScreen(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.Black
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(250))
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(color.copy(alpha = 0.85f))
        )
    }
}

/**
 * 시스템 부팅 브랜드 애니메이션
 *
 * AOSP 부팅 시 표시할 로딩 화면.
 * 로고와 회전 애니메이션 포함.
 *
 * 사용 예:
 * ```kotlin
 * BootAnimationScreen(brandName = "IVI System", onReady = { hideBootScreen() })
 * ```
 */
@Composable
fun BootAnimationScreen(
    brandName: String = "IVI System",
    onReady: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "boot_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = IVIIcons.Navigation.car,
                contentDescription = null,
                tint = IVIColors.primary.copy(alpha = alpha),
                modifier = Modifier.size(120.dp).rotate(rotation * 0.1f)
            )
            Spacer(Modifier.height(32.dp))
            Text(
                text = brandName,
                style = IVITypography.headline2,
                color = Color.White.copy(alpha = alpha)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "시스템 초기화 중...",
                style = IVITypography.body1,
                color = Color.White.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(48.dp))
            Icon(
                imageVector = IVIIcons.System.settings,
                contentDescription = null,
                tint = IVIColors.primary,
                modifier = Modifier.size(32.dp).alpha(alpha).rotate(rotation)
            )
        }
    }
}

/**
 * 로딩 화면 (데이터 로딩 중)
 *
 * 사용 예:
 * ```kotlin
 * LoadingScreen(message = "지도를 불러오는 중...")
 * ```
 */
@Composable
fun LoadingScreen(
    message: String = "불러오는 중...",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(IVIColors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IVICircularProgress(progress = null, size = 56.dp, strokeWidth = 5.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = message,
                style = IVITypography.body1,
                color = IVIColors.onSurfaceVariant
            )
        }
    }
}
