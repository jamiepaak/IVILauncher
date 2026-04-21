package com.ivi.launcher.ui.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ivi.launcher.model.AppInfo
import com.ivi.launcher.service.HomeEventDispatcher
import com.ivi.launcher.util.Constants

/**
 * 하단 Dock (네비게이션 바)
 *
 * - 홈/내비/미디어/전화/설정/에어컨 버튼 제공
 * - 홈 클릭 → HomeEventDispatcher.sendHomePressed()
 * - 다른 버튼 클릭 → sendDockItemSelected(appId)
 */
@Composable
fun DockBar(
    selectedAppId: String,
    onAppSelected: (String) -> Unit,
    onHomePressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AppInfo.DOCK_APPS.forEach { app ->
            DockItem(
                app = app,
                selected = selectedAppId == app.id,
                onClick = {
                    if (app.id == Constants.APP_ID_HOME) {
                        HomeEventDispatcher.sendHomePressed(context)
                        onHomePressed()
                    } else {
                        HomeEventDispatcher.sendDockItemSelected(context, app.id)
                        onAppSelected(app.id)
                    }
                }
            )
        }
    }
}

@Composable
private fun DockItem(
    app: AppInfo,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer
             else MaterialTheme.colorScheme.surfaceVariant
    val iconTint = if (selected) MaterialTheme.colorScheme.primary
                   else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = app.icon,
                contentDescription = app.label,
                tint = iconTint,
                modifier = Modifier.size(30.dp)
            )
        }
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
