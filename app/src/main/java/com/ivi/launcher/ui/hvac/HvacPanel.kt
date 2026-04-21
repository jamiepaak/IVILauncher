package com.ivi.launcher.ui.hvac

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ivi.launcher.model.HvacState
import com.ivi.launcher.service.VehicleDataService

/**
 * HVAC (에어컨) 컨트롤 패널
 *
 * - 운전석/동승석 온도 ± 조작
 * - 풍량 슬라이더
 * - A/C, AUTO, SYNC, DEFROST 토글
 */
@Composable
fun HvacPanel(modifier: Modifier = Modifier) {
    val service = VehicleDataService.getInstance()
    val hvac by service.hvacState.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("에어컨", style = MaterialTheme.typography.titleLarge)

            // 온도 조절: 운전석 / 동승석
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TempControl(
                    label = "운전석",
                    temp = hvac.driverTemp,
                    modifier = Modifier.weight(1f),
                    onIncrease = { service.setDriverTemp(hvac.driverTemp + 0.5f) },
                    onDecrease = { service.setDriverTemp(hvac.driverTemp - 0.5f) }
                )
                TempControl(
                    label = "동승석",
                    temp = hvac.passengerTemp,
                    modifier = Modifier.weight(1f),
                    onIncrease = { service.setPassengerTemp(hvac.passengerTemp + 0.5f) },
                    onDecrease = { service.setPassengerTemp(hvac.passengerTemp - 0.5f) }
                )
            }

            // 풍량
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Air, null, tint = MaterialTheme.colorScheme.primary)
                        Text("풍량 ${hvac.fanSpeed} / ${HvacState.MAX_FAN_SPEED}",
                            style = MaterialTheme.typography.titleMedium)
                    }
                    Slider(
                        value = hvac.fanSpeed.toFloat(),
                        onValueChange = { service.setFanSpeed(it.toInt()) },
                        valueRange = 0f..HvacState.MAX_FAN_SPEED.toFloat(),
                        steps = HvacState.MAX_FAN_SPEED - 1
                    )
                }
            }

            // 토글 버튼들
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HvacToggle("A/C", Icons.Filled.AcUnit, hvac.isAcOn, Modifier.weight(1f)) {
                    service.toggleAc()
                }
                HvacToggle("AUTO", Icons.Filled.Autorenew, hvac.isAutoMode, Modifier.weight(1f)) {
                    service.toggleAuto()
                }
                HvacToggle("SYNC", Icons.Filled.Sync, hvac.isSyncMode, Modifier.weight(1f)) {
                    service.toggleSync()
                }
                HvacToggle("DEF", Icons.Filled.WbSunny, hvac.isDefrostOn, Modifier.weight(1f)) {
                    service.toggleDefrost()
                }
            }
        }
    }
}

@Composable
private fun TempControl(
    label: String,
    temp: Float,
    modifier: Modifier = Modifier,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledIconButton(onClick = onDecrease, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.Remove, null)
                }
                Text(
                    text = "${temp}°",
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(120.dp).height(64.dp).padding(top = 6.dp)
                )
                FilledIconButton(onClick = onIncrease, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.Add, null)
                }
            }
        }
    }
}

@Composable
private fun HvacToggle(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(72.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) MaterialTheme.colorScheme.primaryContainer
                             else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.primary
                       else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (checked) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
