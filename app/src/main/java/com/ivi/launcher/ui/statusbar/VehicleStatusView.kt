package com.ivi.launcher.ui.statusbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ivi.launcher.service.VehicleDataService

/**
 * 상단 StatusBar에 표시되는 차량 상태
 * - 연료/배터리, 외부 온도, 신호 강도
 */
@Composable
fun VehicleStatusView(modifier: Modifier = Modifier) {
    val vehicle by VehicleDataService.getInstance().vehicleState.collectAsState()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 연료/배터리
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (vehicle.isEv) Icons.Filled.BatteryFull else Icons.Filled.LocalGasStation,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${vehicle.fuelPercent}%",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.width(48.dp)
            )
        }

        // 외부 온도
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Thermostat,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${vehicle.outsideTempC}°C",
                style = MaterialTheme.typography.labelLarge
            )
        }

        // 신호 강도 (mock)
        Icon(
            imageVector = Icons.Filled.SignalCellular4Bar,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onBackground
        )
    }
}
