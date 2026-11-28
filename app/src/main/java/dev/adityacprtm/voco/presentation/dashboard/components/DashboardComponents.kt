package dev.adityacprtm.voco.presentation.dashboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.adityacprtm.voco.domain.model.CastDevice
import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import dev.adityacprtm.voco.domain.model.DeviceHealthStatus
import dev.adityacprtm.voco.domain.model.NextPrayerInfo
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import dev.adityacprtm.voco.presentation.theme.VocoThemeTokens
import dev.adityacprtm.voco.scheduler.AzanPlaybackService
import java.time.Duration
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Vector crescent-and-broadcast brand mark echoing Voco's app icon.
 */
@Composable
fun VocoBrandMark(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val canvasBg = MaterialTheme.colorScheme.background

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = minOf(w, h) * 0.44f
        val center = Offset(w * 0.46f, h * 0.54f)

        // Outer crescent body
        drawCircle(
            color = accent,
            radius = radius,
            center = center
        )
        // Cutout to form crescent
        drawCircle(
            color = canvasBg,
            radius = radius * 0.78f,
            center = Offset(center.x + radius * 0.36f, center.y - radius * 0.24f)
        )

        // Two subtle broadcast arcs in the upper-right quadrant
        val strokeWidth = (minOf(w, h) * 0.085f).coerceAtLeast(1.8f)
        val innerArcSize = radius * 1.15f
        val outerArcSize = radius * 1.72f

        drawArc(
            color = accent,
            startAngle = -84f,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = Offset(center.x - innerArcSize * 0.35f, center.y - innerArcSize * 0.65f),
            size = Size(innerArcSize, innerArcSize),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        drawArc(
            color = accent.copy(alpha = 0.72f),
            startAngle = -84f,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = Offset(center.x - outerArcSize * 0.38f, center.y - outerArcSize * 0.62f),
            size = Size(outerArcSize, outerArcSize),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun NextPrayerHeroCard(
    cityName: String,
    sourceLabel: String?,
    nextPrayer: NextPrayerInfo?,
    playbackState: AzanPlaybackService.PlaybackUiState,
    onStopCast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vocoColors = VocoThemeTokens.colors
    val heroGradient = Brush.linearGradient(
        colors = listOf(vocoColors.heroStart, vocoColors.heroEnd),
        start = Offset(0f, 0f),
        end = Offset(900f, 650f)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
        border = BorderStroke(1.dp, vocoColors.heroBorder)
    ) {
        Column(
            modifier = Modifier
                .background(heroGradient)
                .padding(20.dp)
        ) {
            // Top metadata row: City + Source badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = vocoColors.heroOnSurfaceMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = cityName.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = vocoColors.heroOnSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(10.dp))

                Surface(
                    shape = CircleShape,
                    color = vocoColors.heroPillBackground
                ) {
                    Text(
                        text = compactSourceBadge(sourceLabel),
                        style = MaterialTheme.typography.labelSmall,
                        color = vocoColors.heroOnSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            if (nextPrayer != null) {
                val isTomorrow = nextPrayer.scheduledDateTime.toLocalDate().isAfter(LocalDate.now())

                // Next prayer eyebrow with active dot
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(vocoColors.heroAccent, CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "NEXT PRAYER · ${nextPrayer.prayerType.displayName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = vocoColors.heroAccent
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Monumental countdown + scheduled time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = formatCountdown(nextPrayer.remaining),
                        style = MaterialTheme.typography.displayMedium,
                        color = vocoColors.heroOnSurface,
                        maxLines = 1,
                        softWrap = false
                    )

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isTomorrow) "TOMORROW AT" else "TODAY AT",
                            style = MaterialTheme.typography.labelSmall,
                            color = vocoColors.heroOnSurfaceMuted
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = nextPrayer.scheduledDateTime.toLocalTime()
                                .format(DailyPrayerSchedule.TIME_FORMATTER),
                            style = MaterialTheme.typography.headlineMedium,
                            color = vocoColors.heroOnSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                Text(
                    text = "No upcoming prayer",
                    style = MaterialTheme.typography.titleLarge,
                    color = vocoColors.heroOnSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap sync above or enable at least one prayer below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = vocoColors.heroOnSurfaceMuted
                )
            }

            if (playbackState is AzanPlaybackService.PlaybackUiState.Casting) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = vocoColors.heroBorder)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = vocoColors.heroAccent
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = playbackState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = vocoColors.heroOnSurface
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    FilledTonalButton(
                        onClick = onStopCast,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = vocoColors.heroPillBackground,
                            contentColor = vocoColors.heroOnSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "Stop Cast",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Stop", style = MaterialTheme.typography.labelLarge)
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
    val vocoColors = VocoThemeTokens.colors

    if (health.allHealthy) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, vocoColors.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = "24/7 Ready",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "LAN ${health.localIpAddress}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = vocoColors.warningContainer,
        border = BorderStroke(1.dp, vocoColors.warningBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = vocoColors.onWarningContainer,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Always-On Setup Needed",
                        style = MaterialTheme.typography.titleSmall,
                        color = vocoColors.onWarningContainer
                    )
                    Text(
                        text = if (health.isWifiConnected && health.localIpAddress != null) {
                            "Wi-Fi LAN ${health.localIpAddress}"
                        } else {
                            "Wi-Fi disconnected — Cast requires local LAN"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = vocoColors.onWarningContainer.copy(alpha = 0.82f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            if (!health.canScheduleExactAlarms) {
                HealthActionRow(
                    label = "Exact alarms (bypasses Doze)",
                    actionLabel = "Grant",
                    contentColor = vocoColors.onWarningContainer,
                    onClick = onRequestExactAlarm
                )
            }
            if (!health.hasNotificationPermission) {
                HealthActionRow(
                    label = "Notifications (live Cast status)",
                    actionLabel = "Allow",
                    contentColor = vocoColors.onWarningContainer,
                    onClick = onRequestNotification
                )
            }
            if (!health.isIgnoringBatteryOptimizations) {
                HealthActionRow(
                    label = "Battery optimization exemption",
                    actionLabel = "Disable",
                    contentColor = vocoColors.onWarningContainer,
                    onClick = onRequestBatteryExemption
                )
            }
            if (!health.isWifiConnected || health.localIpAddress == null) {
                HealthActionRow(
                    label = "Connect to home Wi-Fi for Cast",
                    actionLabel = "Wi-Fi",
                    contentColor = vocoColors.onWarningContainer,
                    onClick = onOpenWifiSettings
                )
            }
        }
    }
}

@Composable
private fun HealthActionRow(
    label: String,
    actionLabel: String,
    contentColor: Color,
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
            color = contentColor.copy(alpha = 0.92f),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        OutlinedButton(
            onClick = onClick,
            shape = CircleShape,
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.45f)),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            modifier = Modifier.height(34.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CastTargetCard(
    deviceName: String?,
    azanVolume: Float,
    restoreOriginalVolume: Boolean,
    isCasting: Boolean,
    onPickDevice: () -> Unit,
    onTestCast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vocoColors = VocoThemeTokens.colors
    val volumeText = buildString {
        append("Azan volume ${(azanVolume * 100).roundToInt()}%")
        if (restoreOriginalVolume) append(" · Auto-restore")
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, vocoColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = vocoColors.iconBadgeBackground
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (deviceName != null) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deviceName ?: "No Cast speaker selected",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = volumeText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPickDevice,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(
                        text = if (deviceName == null) "Select Speaker" else "Change Speaker",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onTestCast,
                    enabled = deviceName != null && !isCasting,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isCasting) "Casting…" else "Test Cast",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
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
    var editingOffsetFor by remember { mutableStateOf<PrayerType?>(null) }
    val vocoColors = VocoThemeTokens.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, vocoColors.cardBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Schedule",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap to offset",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = vocoColors.rowDivider)

            PrayerType.entries.forEachIndexed { index, prayer ->
                val enabled = settings.isPrayerEnabled(prayer)
                val offset = settings.offsetFor(prayer)
                val formattedTime = schedule?.adjustedTimeFor(prayer, offset)
                    ?.format(DailyPrayerSchedule.TIME_FORMATTER) ?: "--:--"
                val isNext = prayer == nextPrayerType
                val prayerLabel = if (prayer.displayName.equals(prayer.englishName, ignoreCase = true)) {
                    prayer.displayName
                } else {
                    "${prayer.displayName} (${prayer.englishName})"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isNext) vocoColors.nextRowHighlight else Color.Transparent)
                        .clickable { editingOffsetFor = prayer }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prayerLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                isNext -> MaterialTheme.colorScheme.primary
                                enabled -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isNext) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "NEXT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (enabled) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (offset != 0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (offset > 0) "+${offset}m" else "${offset}m",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Switch(
                            checked = enabled,
                            onCheckedChange = { onTogglePrayer(prayer, it) }
                        )
                    }
                }

                if (index < PrayerType.entries.lastIndex) {
                    HorizontalDivider(color = vocoColors.rowDivider)
                }
            }
        }
    }

    editingOffsetFor?.let { prayer ->
        val currentOffset = settings.offsetFor(prayer)
        val previewTime = schedule?.adjustedTimeFor(prayer, currentOffset)
            ?.format(DailyPrayerSchedule.TIME_FORMATTER)
        PrayerOffsetBottomSheet(
            prayer = prayer,
            currentOffset = currentOffset,
            previewTime = previewTime,
            onAdjust = { delta -> onAdjustOffset(prayer, delta) },
            onReset = {
                if (currentOffset != 0) onAdjustOffset(prayer, -currentOffset)
            },
            onDismiss = { editingOffsetFor = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrayerOffsetBottomSheet(
    prayer: PrayerType,
    currentOffset: Int,
    previewTime: String?,
    onAdjust: (Int) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val vocoColors = VocoThemeTokens.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = vocoColors.iconBadgeBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "${prayer.displayName} Time Offset",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (previewTime != null) {
                    "Scheduled at $previewTime · Range -15 to +15 min"
                } else {
                    "Fine-tune when Voco triggers Azan (-15 to +15 min)"
                },
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onAdjust(-1) },
                    enabled = currentOffset > -15,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease 1 minute")
                }

                Text(
                    text = if (currentOffset > 0) "+${currentOffset} min" else "$currentOffset min",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FilledTonalIconButton(
                    onClick = { onAdjust(1) },
                    enabled = currentOffset < 15,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase 1 minute")
                }
            }

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentOffset != 0) {
                    OutlinedButton(
                        onClick = onReset,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Reset", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Done", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CastDevicePickerSheet(
    devices: List<CastDevice>,
    savedRouteId: String?,
    isScanning: Boolean,
    onSelect: (CastDevice) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val vocoColors = VocoThemeTokens.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = vocoColors.iconBadgeBackground
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Cast,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Select Cast Speaker",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isScanning) "Scanning local Wi-Fi…" else "Google Nest & Home devices",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = vocoColors.rowDivider)

            if (devices.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No Cast speakers found yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Ensure this device and your Google Nest or Home speaker are on the same Wi-Fi network.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(devices, key = { it.routeId }) { device ->
                        val isSaved = device.routeId == savedRouteId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isSaved) vocoColors.nextRowHighlight else Color.Transparent,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clickable { onSelect(device) }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                                contentDescription = null,
                                tint = if (isSaved) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSaved) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (device.description.isNotBlank()) {
                                    Text(
                                        text = device.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSaved) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            FilledTonalButton(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Close", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun compactSourceBadge(sourceLabel: String?): String {
    if (sourceLabel.isNullOrBlank()) return "Offline cache"
    val normalized = when {
        sourceLabel.contains("Kemenag", ignoreCase = true) -> "Kemenag RI"
        sourceLabel.contains("Aladhan", ignoreCase = true) -> "Aladhan"
        else -> sourceLabel
    }
    return "$normalized · Offline"
}

private fun formatCountdown(duration: Duration): String {
    val totalSeconds = duration.seconds.coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
