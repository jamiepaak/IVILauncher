package com.ivi.launcher.ui.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.ivi.launcher.util.Constants

/**
 * 화면을 좌/우 두 영역으로 분할하는 컴포저블
 *
 * - 가운데 드래그 핸들로 비율 조절
 * - 기본 60:40, 30%~80% 범위로 제한
 * - 좌/우 각 영역은 독립된 BoxScope을 가지며 독자적 상태를 유지
 *   (프로세스 분리까진 아니지만, Fragment 수준의 독립성 시뮬레이션)
 */
@Composable
fun SplitView(
    modifier: Modifier = Modifier,
    initialRatio: Float = Constants.SPLIT_RATIO_DEFAULT,
    leftContent: @Composable BoxScope.() -> Unit,
    rightContent: @Composable BoxScope.() -> Unit
) {
    val ratioState = remember { mutableFloatStateOf(initialRatio) }
    val totalWidthPx = remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { totalWidthPx.floatValue = it.width.toFloat() }
    ) {
        Row(Modifier.fillMaxSize()) {
            // 좌측 영역 (내비)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(ratioState.floatValue.coerceIn(0.01f, 0.99f)),
                content = leftContent
            )

            // 중앙 드래그 핸들
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(8.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val w = totalWidthPx.floatValue
                            if (w > 0f) {
                                val delta = dragAmount.x / w
                                ratioState.floatValue = (ratioState.floatValue + delta)
                                    .coerceIn(Constants.SPLIT_RATIO_MIN, Constants.SPLIT_RATIO_MAX)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // 가운데 손잡이 바
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight(0.3f)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }

            // 우측 영역 (미디어/전화 등)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight((1f - ratioState.floatValue).coerceIn(0.01f, 0.99f)),
                content = rightContent
            )
        }
    }
}
