package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.i18n.LocalizationHelper
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaCompassDialog(
    qiblaBearingDegrees: Double,
    distanceToKaabaKm: Double,
    deviceAzimuthDegrees: Float,
    hasCompassSensor: Boolean,
    locationName: String,
    onStartCompass: () -> Unit,
    onStopCompass: () -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onStartCompass()
        onDispose { onStopCompass() }
    }

    val context = LocalContext.current
    val appColors = LocalAppColors.current
    val relativeAngle = ((qiblaBearingDegrees.toFloat() - deviceAzimuthDegrees) % 360f + 360f) % 360f
    val angularDiff = minOf(relativeAngle, 360f - relativeAngle)
    val isAligned = hasCompassSensor && angularDiff <= 6f

    val animatedDialRotation by animateFloatAsState(
        targetValue = if (hasCompassSensor) -deviceAzimuthDegrees else 0f,
        animationSpec = spring(),
        label = "compass_dial"
    )
    val animatedQiblaRotation by animateFloatAsState(
        targetValue = if (hasCompassSensor) qiblaBearingDegrees.toFloat() - deviceAzimuthDegrees else qiblaBearingDegrees.toFloat(),
        animationSpec = spring(),
        label = "qibla_needle"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = appColors.goldAccent
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val successColor = appColors.successTint

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = null,
                            tint = primaryColor
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.qibla_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_qibla_dialog")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close_compass))
                    }
                }

                Text(
                    text = locationName.ifBlank { stringResource(R.string.qibla_title) },
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "ARAHKAN PERANGKAT MENUJU KA'BAH",
                    style = MaterialTheme.typography.labelSmall,
                    color = goldColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1f.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier.size(270.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(258.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f - 18.dp.toPx()
                        drawCircle(color = goldColor.copy(alpha = 0.10f), radius = radius + 13.dp.toPx(), center = center)
                        drawCircle(color = goldColor.copy(alpha = 0.75f), radius = radius + 8.dp.toPx(), center = center, style = Stroke(width = 1.dp.toPx()))
                        drawCircle(color = surfaceVariant.copy(alpha = 0.55f), radius = radius, center = center)

                        drawCircle(
                            color = if (isAligned) successColor else surfaceVariant,
                            radius = radius,
                            center = center,
                            style = Stroke(width = if (isAligned) 6.dp.toPx() else 3.dp.toPx())
                        )

                        rotate(degrees = animatedDialRotation, pivot = center) {
                            for (deg in 0 until 360 step 15) {
                                val rad = Math.toRadians(deg.toDouble() - 90.0)
                                val isCardinal = deg % 90 == 0
                                val innerR = radius - if (isCardinal) 14.dp.toPx() else 7.dp.toPx()
                                val start = Offset(
                                    center.x + (innerR * cos(rad)).toFloat(),
                                    center.y + (innerR * sin(rad)).toFloat()
                                )
                                val end = Offset(
                                    center.x + (radius * cos(rad)).toFloat(),
                                    center.y + (radius * sin(rad)).toFloat()
                                )
                                drawLine(
                                    color = if (deg == 0) Color(0xFFD94B4B) else onSurfaceVariant.copy(alpha = if (isCardinal) 0.85f else 0.35f),
                                    start = start,
                                    end = end,
                                    strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        rotate(degrees = animatedQiblaRotation, pivot = center) {
                            val tip = Offset(center.x, center.y - radius + 16.dp.toPx())
                            val left = Offset(center.x - 12.dp.toPx(), center.y + 8.dp.toPx())
                            val right = Offset(center.x + 12.dp.toPx(), center.y + 8.dp.toPx())
                            val tail = Offset(center.x, center.y + radius * 0.42f)

                            val path = Path().apply {
                                moveTo(tip.x, tip.y)
                                lineTo(right.x, right.y)
                                lineTo(center.x, center.y)
                                lineTo(left.x, left.y)
                                close()
                            }
                            drawPath(
                                path = path,
                                color = if (isAligned) successColor else goldColor
                            )
                            // Kaaba pictogram marks the Qibla destination.
                            val marker = Offset(center.x, tip.y + 13.dp.toPx())
                            val markerWidth = 19.dp.toPx()
                            val markerHeight = 16.dp.toPx()
                            drawRect(
                                color = Color(0xFF171717),
                                topLeft = Offset(marker.x - markerWidth / 2f, marker.y - markerHeight / 2f),
                                size = androidx.compose.ui.geometry.Size(markerWidth, markerHeight)
                            )
                            drawRect(
                                color = goldColor,
                                topLeft = Offset(marker.x - markerWidth / 2f, marker.y - markerHeight / 2f),
                                size = androidx.compose.ui.geometry.Size(markerWidth, 4.dp.toPx())
                            )
                            drawLine(
                                color = primaryColor.copy(alpha = 0.5f),
                                start = center,
                                end = tail,
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = primaryColor,
                                radius = 7.dp.toPx(),
                                center = center
                            )
                        }
                    }
                    Text(stringResource(R.string.dir_n), modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp), color = Color(0xFFD94B4B), fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelSmall)
                    Text(stringResource(R.string.dir_s), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp), color = onSurfaceVariant, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    Text(stringResource(R.string.dir_w), modifier = Modifier.align(Alignment.CenterStart).padding(start = 3.dp), color = onSurfaceVariant, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    Text(stringResource(R.string.dir_e), modifier = Modifier.align(Alignment.CenterEnd).padding(end = 3.dp), color = onSurfaceVariant, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isAligned) successColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = when {
                            isAligned -> stringResource(R.string.qibla_aligned)
                            hasCompassSensor -> stringResource(R.string.qibla_rotate_device)
                            else -> stringResource(R.string.qibla_from_true_north)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isAligned) successColor else MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val cardinal = LocalizationHelper.localizedCardinalDirection(context, qiblaBearingDegrees)
                        Text(
                            text = "${qiblaBearingDegrees.roundToInt()}° $cardinal",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.kaaba_direction),
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.km_fmt, abs(distanceToKaabaKm).roundToInt()),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.distance_to_makkah),
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
