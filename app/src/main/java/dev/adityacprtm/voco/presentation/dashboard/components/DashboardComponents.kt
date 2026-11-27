package dev.adityacprtm.voco.presentation.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.adityacprtm.voco.domain.model.CastDevice
import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import dev.adityacprtm.voco.domain.model.DeviceHealthStatus
import dev.adityacprtm.voco.domain.model.NextPrayerInfo
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import dev.adityacprtm.voco.scheduler.AzanPlaybackService
import java.time.Duration
import kotlin.math.roundToInt

@Composable
fun NextPrayerHeroCard(
    cityName: String,
    sourceLabel: String?,
    nextPrayer: NextPrayerInfo?,
    playbackState: AzanPlaybackService.PlaybackUiState,
    onStopCast: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = cityName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(6.dp))

            if (nextPrayer != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Next: ${nextPrayer.prayerType.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = formatCountdown(nextPrayer.remaining),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = nextPrayer.scheduledDateTime.toLocalTime()
                            .format(DailyPrayerSchedule.TIME_FORMATTER),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            } else {
                Text(
                    text = "No upcoming prayer scheduled",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Tap sync or enable at least one prayer below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }

            if (!sourceLabel.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Source: $sourceLabel • Offline cache active",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }

            if (playbackState is AzanPlaybackService.PlaybackUiState.Casting) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = playbackState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    FilledTonalButton(onClick = onStopCast) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop Cast", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Stop")
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceHealthCard(
    health: DeviceHealthStatus,
    onRequestExactAlarm: () -> Unit,
    onRequestNotification: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (health.allHealthy) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = if (health.allHealthy) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (health.allHealthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = contentColor
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (health.allHealthy) "Device Health: Ready for 24/7 Azan"
                        else "Action Required: Always-On Reliability",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor
                    )
                    Text(
                        text = if (health.isWifiConnected && health.localIpAddress != null) {
                            "Wi-Fi LAN IP: ${health.localIpAddress}"
                        } else {
                            "Wi-Fi disconnected — Cast streaming requires LAN"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.85f)
                    )
                }
            }

            if (!health.allHealthy) {
                Spacer(Modifier.height(12.dp))
                if (!health.canScheduleExactAlarms) {
                    HealthActionRow(
                        label = "Exact Alarm Permission (bypasses Doze)",
                        actionLabel = "Grant",
                        onClick = onRequestExactAlarm
                    )
                }
                if (!health.hasNotificationPermission) {
                    HealthActionRow(
                        label = "Notifications (Foreground Cast status)",
                        actionLabel = "Allow",
                        onClick = onRequestNotification
                    )
                }
                if (!health.isIgnoringBatteryOptimizations) {
                    HealthActionRow(
                        label = "Battery Optimization Exemption",
                        actionLabel = "Disable",
                        onClick = onRequestBatteryExemption
                    )
                }
                if (!health.isWifiConnected || health.localIpAddress == null) {
                    HealthActionRow(
                        label = "Connect to Home Wi-Fi for Cast LAN",
                        actionLabel = "Wi-Fi",
                        onClick = onOpenWifiSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthActionRow(
    label: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        TextButton(onClick = onClick) {
            Text(actionLabel, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun CastTargetCard(
    deviceName: String?,
    azanVolume: Float,
    isCasting: Boolean,
    onPickDevice: () -> Unit,
    onTestCast: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (deviceName != null) Icons.Default.CastConnected else Icons.Default.Cast,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Target Cast Speaker",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = deviceName ?: "No speaker selected",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Azan volume: ${(azanVolume * 100).roundToInt()}% (auto-restores after Azan)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPickDevice,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (deviceName == null) "Select Speaker" else "Change Speaker")
                }
                Button(
                    onClick = onTestCast,
                    enabled = deviceName != null && !isCasting,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Voco Cast")
                }
            }
        }
    }
}

@Composable
fun PrayerScheduleCard(
    schedule: DailyPrayerSchedule?,
    settings: VocoSettings,
    nextPrayerType: PrayerType?,
    onTogglePrayer: (PrayerType, Boolean) -> Unit,
    onAdjustOffset: (PrayerType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Today's Prayer Schedule",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))

            PrayerType.entries.forEachIndexed { index, prayer ->
                val enabled = settings.isPrayerEnabled(prayer)
                val offset = settings.offsetFor(prayer)
                val formattedTime = schedule?.adjustedTimeFor(prayer, offset)
                    ?.format(DailyPrayerSchedule.TIME_FORMATTER) ?: "--:--"
                val isNext = prayer == nextPrayerType

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${prayer.displayName} (${prayer.englishName})",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                            color = if (isNext) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = { onAdjustOffset(prayer, -1) },
                                enabled = offset > -15,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "-1 min", modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = if (offset >= 0) "+${offset}m" else "${offset}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { onAdjustOffset(prayer, 1) },
                                enabled = offset < 15,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "+1 min", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Switch(
                        checked = enabled,
                        onCheckedChange = { onTogglePrayer(prayer, it) }
                    )
                }

                if (index < PrayerType.entries.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun CastDevicePickerDialog(
    devices: List<CastDevice>,
    savedRouteId: String?,
    isScanning: Boolean,
    onSelect: (CastDevice) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Wifi, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Select Cast Speaker")
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isScanning) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Scanning local Wi-Fi for Nest / Cast speakers...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (devices.isEmpty()) {
                    Text(
                        text = "No Google Cast speakers found yet. Ensure this device and your Google Nest / Home speaker are on the same Wi-Fi network.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn {
                        items(devices, key = { it.routeId }) { device ->
                            val isSaved = device.routeId == savedRouteId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(device) }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Default.CastConnected else Icons.Default.Cast,
                                    contentDescription = null,
                                    tint = if (isSaved) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = device.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSaved) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (device.description.isNotBlank()) {
                                        Text(
                                            text = device.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

private fun formatCountdown(duration: Duration): String {
    val totalSeconds = duration.seconds.coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
