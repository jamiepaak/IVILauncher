package com.ivi.launcher.ui.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ivi.launcher.model.NotificationType
import com.ivi.launcher.service.NotificationService
import com.ivi.launcher.util.AudioFocusManager

/**
 * 전화 패널 - 최근 통화 목록 (Mock)
 * 항목 클릭 시 오디오 포커스 요청 시뮬레이션 + 알림 생성
 */
@Composable
fun PhonePane(modifier: Modifier = Modifier) {
    val focusManager = AudioFocusManager.getInstance()
    val notifier = NotificationService.getInstance()

    data class Contact(val name: String, val number: String, val time: String)
    val contacts = listOf(
        Contact("김민수", "010-1234-5678", "오후 2:14"),
        Contact("이서연", "010-2345-6789", "오전 11:02"),
        Contact("박지훈", "010-3456-7890", "어제"),
        Contact("최유진", "010-4567-8901", "어제"),
        Contact("정우성", "010-5678-9012", "2일 전")
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("최근 통화", style = MaterialTheme.typography.titleLarge)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(contacts) { c ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${c.number}  ·  ${c.time}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    // 통화 시작: 오디오 포커스 요청 (미디어 pause 유발)
                                    focusManager.simulateIncomingCall()
                                    notifier.push(
                                        NotificationType.PHONE_CALL,
                                        "통화 중",
                                        "${c.name}와(과) 통화 중입니다"
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF43A047))
                            ) {
                                Icon(
                                    Icons.Filled.Call, null,
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
