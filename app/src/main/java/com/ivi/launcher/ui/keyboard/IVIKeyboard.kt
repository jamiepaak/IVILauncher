package com.ivi.launcher.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 키보드 입력 모드 */
enum class KeyboardMode { KOREAN, ENGLISH_LOWER, ENGLISH_UPPER }

/**
 * IVI 차량용 소프트 키보드
 *
 * - 한글(자모) / 영문 소문자·대문자 전환
 * - 대형 버튼 (높이 56dp) — 운전 중 터치 최적화
 * - 자동완성 제안 칩 (suggestions 리스트 전달 시 표시)
 *
 * 실제 AOSP에서는 InputMethodService를 상속한 IME로 구현.
 * 여기서는 인앱 텍스트 입력 위젯으로 구현.
 */
@Composable
fun IVIKeyboard(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    suggestions: List<String> = emptyList(),
    onSuggestionSelected: (String) -> Unit = {}
) {
    var mode by remember { mutableStateOf(KeyboardMode.ENGLISH_LOWER) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 자동완성 제안 영역
        if (suggestions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { suggestion ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.clickable { onSuggestionSelected(suggestion) }
                    ) {
                        Text(
                            text = suggestion,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // 키보드 레이아웃 (모드에 따라 전환)
        when (mode) {
            KeyboardMode.KOREAN -> KoreanLayout(
                onKeyPressed  = { char -> onValueChange(value + char) },
                onBackspace   = { if (value.isNotEmpty()) onValueChange(value.dropLast(1)) },
                onModeChange  = { mode = KeyboardMode.ENGLISH_LOWER }
            )
            KeyboardMode.ENGLISH_LOWER, KeyboardMode.ENGLISH_UPPER -> EnglishLayout(
                isUpper      = mode == KeyboardMode.ENGLISH_UPPER,
                onKeyPressed = { char -> onValueChange(value + char) },
                onBackspace  = { if (value.isNotEmpty()) onValueChange(value.dropLast(1)) },
                onModeChange = { mode = KeyboardMode.KOREAN },
                onCapsToggle = {
                    mode = if (mode == KeyboardMode.ENGLISH_LOWER) KeyboardMode.ENGLISH_UPPER
                           else KeyboardMode.ENGLISH_LOWER
                }
            )
        }
    }
}

// ─── 한글 자모 레이아웃 ──────────────────────────────────────────────────────

@Composable
private fun KoreanLayout(
    onKeyPressed: (String) -> Unit,
    onBackspace: () -> Unit,
    onModeChange: () -> Unit
) {
    // 두벌식 자모 배열
    val rows = listOf(
        listOf("ㅂ","ㅈ","ㄷ","ㄱ","ㅅ","ㅛ","ㅕ","ㅑ","ㅐ","ㅔ"),
        listOf("ㅁ","ㄴ","ㅇ","ㄹ","ㅎ","ㅗ","ㅓ","ㅏ","ㅣ"),
        listOf("ㅋ","ㅌ","ㅊ","ㅍ","ㅠ","ㅜ","ㅡ")
    )
    rows.forEach { row ->
        KeyRow(keys = row, onKeyPressed = onKeyPressed)
    }
    BottomActionRow(
        modeLabel    = "영문",
        onModeChange = onModeChange,
        onSpace      = { onKeyPressed(" ") },
        onBackspace  = onBackspace,
        onCapsToggle = null
    )
}

// ─── 영문 레이아웃 ───────────────────────────────────────────────────────────

@Composable
private fun EnglishLayout(
    isUpper: Boolean,
    onKeyPressed: (String) -> Unit,
    onBackspace: () -> Unit,
    onModeChange: () -> Unit,
    onCapsToggle: () -> Unit
) {
    val rows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("z","x","c","v","b","n","m")
    )
    rows.forEach { row ->
        val displayRow = if (isUpper) row.map { it.uppercase() } else row
        KeyRow(keys = displayRow, onKeyPressed = onKeyPressed)
    }
    BottomActionRow(
        modeLabel    = "한글",
        onModeChange = onModeChange,
        onSpace      = { onKeyPressed(" ") },
        onBackspace  = onBackspace,
        onCapsToggle = onCapsToggle
    )
}

// ─── 공통 키 행 ──────────────────────────────────────────────────────────────

@Composable
private fun KeyRow(keys: List<String>, onKeyPressed: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keys.forEach { key ->
            KeyButton(
                label    = key,
                modifier = Modifier.weight(1f),
                onClick  = { onKeyPressed(key) }
            )
        }
    }
}

// ─── 하단 특수 키 행 ─────────────────────────────────────────────────────────

@Composable
private fun BottomActionRow(
    modeLabel: String,
    onModeChange: () -> Unit,
    onSpace: () -> Unit,
    onBackspace: () -> Unit,
    onCapsToggle: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // 언어 전환
        KeyButton(label = modeLabel, modifier = Modifier.weight(1.8f), onClick = onModeChange)
        // 대소문자 (영문 모드에서만)
        if (onCapsToggle != null) {
            KeyButton(label = "⇧", modifier = Modifier.weight(1f), onClick = onCapsToggle)
        }
        // 스페이스바
        KeyButton(label = "스페이스", modifier = Modifier.weight(3f), onClick = onSpace)
        // 숫자 전환 (향후 확장용)
        KeyButton(label = "123", modifier = Modifier.weight(1f), onClick = {})
        // 백스페이스
        KeyButton(
            label   = "⌫",
            modifier = Modifier.weight(1.5f),
            onClick = onBackspace,
            bgColor = MaterialTheme.colorScheme.errorContainer
        )
    }
}

// ─── 개별 키 버튼 ────────────────────────────────────────────────────────────

@Composable
private fun KeyButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    bgColor: Color = MaterialTheme.colorScheme.surface
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        tonalElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
