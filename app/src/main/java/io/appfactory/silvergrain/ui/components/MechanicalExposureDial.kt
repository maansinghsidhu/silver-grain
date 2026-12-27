package io.appfactory.silvergrain.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.domain.ExposureFormatters
import io.appfactory.silvergrain.domain.ExposureSolution
import io.appfactory.silvergrain.domain.MeterLockMode
import io.appfactory.silvergrain.ui.theme.MonoTabularStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class DialColors(
    val outerRing: Color,
    val tickMajor: Color,
    val tickMinor: Color,
    val brassRing: Color,
    val safelight: Color,
    val centerWell: Color,
)

@Composable
fun MechanicalExposureDial(
    solution: ExposureSolution,
    lockMode: MeterLockMode,
    apertureIndex: Int,
    shutterIndex: Int,
    hapticsEnabled: Boolean,
    onStepDial: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val targetRotation =
        if (lockMode == MeterLockMode.APERTURE_PRIORITY) apertureIndex * 18f else shutterIndex * 18f
    val dialAngle by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "dialRotation",
    )
    val apertureLabel = ExposureFormatters.formatAperture(solution.aperture)
    val shutterLabel =
        if (solution.reciprocity.requiresCorrection) {
            ExposureFormatters.formatShutterSpeed(solution.reciprocity.correctedSeconds)
        } else {
            ExposureFormatters.formatShutterSpeed(solution.nearestShutterSeconds)
        }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DialCanvasBox(
                dialAngle = dialAngle,
                solution = solution,
                apertureLabel = apertureLabel,
                shutterLabel = shutterLabel,
                hapticsEnabled = hapticsEnabled,
                onStepDial = onStepDial,
            )
            Spacer(modifier = Modifier.height(10.dp))
            DialStepperRow(
                lockMode = lockMode,
                apertureLabel = apertureLabel,
                shutterLabel = shutterLabel,
                onMinus = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onStepDial(-1)
                },
                onPlus = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onStepDial(1)
                },
            )
        }
    }
}

@Composable
private fun DialCanvasBox(
    dialAngle: Float,
    solution: ExposureSolution,
    apertureLabel: String,
    shutterLabel: String,
    hapticsEnabled: Boolean,
    onStepDial: (Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val layoutDirection = LocalLayoutDirection.current
    val rtlDragSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
    val latestOnStep by rememberUpdatedState(onStepDial)
    val latestHaptics by rememberUpdatedState(hapticsEnabled)
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val dialDescription =
        stringResource(
            R.string.dial_content_description,
            apertureLabel,
            shutterLabel,
            ExposureFormatters.formatEv(solution.ev100),
        )
    val colors = MaterialTheme.colorScheme
    val dialColors =
        DialColors(
            outerRing = colors.surfaceContainerHigh,
            tickMajor = colors.onSurface,
            tickMinor = colors.outline,
            brassRing = colors.secondary,
            safelight = colors.primary,
            centerWell = colors.background,
        )

    Box(
        modifier =
            Modifier
                .size(236.dp)
                .testTag("exposure_dial")
                .semantics {
                    contentDescription = dialDescription
                }.pointerInput(rtlDragSign) {
                    detectHorizontalDragGestures(
                        onDragEnd = { dragAccum = 0f },
                        onDragCancel = { dragAccum = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragAccum += dragAmount * rtlDragSign
                            val threshold = 34f
                            if (dragAccum >= threshold || dragAccum <= -threshold) {
                                val step = if (dragAccum > 0f) 1 else -1
                                dragAccum = 0f
                                if (latestHaptics) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                latestOnStep(step)
                            }
                        },
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(236.dp)) {
            drawRangefinderDial(dialAngle = dialAngle, colors = dialColors)
        }
        DialCenterReadout(
            apertureLabel = apertureLabel,
            shutterLabel = shutterLabel,
            evLabel = ExposureFormatters.formatEv(solution.ev100),
            isoLabel = stringResource(R.string.dial_ei_format, solution.effectiveIso),
            isReciprocity = solution.reciprocity.requiresCorrection,
        )
    }
}

@Composable
private fun DialCenterReadout(
    apertureLabel: String,
    shutterLabel: String,
    evLabel: String,
    isoLabel: String,
    isReciprocity: Boolean,
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "\u2066$evLabel • $isoLabel\u2069",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        AnimatedContent(
            targetState = apertureLabel,
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { -it / 2 } + fadeOut())
            },
            label = "apertureRoll",
        ) { value ->
            Text(
                text = value,
                style = MonoTabularStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier.testTag("dial_aperture_value"),
            )
        }
        AnimatedContent(
            targetState = shutterLabel,
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { -it / 2 } + fadeOut())
            },
            label = "shutterRoll",
        ) { value ->
            Text(
                text = value,
                style = MonoTabularStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
                color =
                    if (isReciprocity) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                maxLines = 1,
                modifier = Modifier.testTag("dial_shutter_value"),
            )
        }
    }
}

@Composable
private fun DialStepperRow(
    lockMode: MeterLockMode,
    apertureLabel: String,
    shutterLabel: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = onMinus,
            modifier = Modifier.size(48.dp).testTag("dial_step_minus"),
        ) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = stringResource(R.string.dial_step_down_cd))
        }
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text =
                    if (lockMode == MeterLockMode.APERTURE_PRIORITY) {
                        stringResource(R.string.dial_aperture_ring_format, apertureLabel)
                    } else {
                        stringResource(R.string.dial_shutter_ring_format, shutterLabel)
                    },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.dial_drag_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FilledTonalIconButton(
            onClick = onPlus,
            modifier = Modifier.size(48.dp).testTag("dial_step_plus"),
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.dial_step_up_cd))
        }
    }
}

private fun DrawScope.drawRangefinderDial(
    dialAngle: Float,
    colors: DialColors,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = size.minDimension / 2f - 4f

    drawCircle(color = colors.outerRing, radius = outerRadius, center = center)
    drawCircle(
        color = colors.tickMinor.copy(alpha = 0.7f),
        radius = outerRadius,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
    )

    val totalTicks = 48
    for (i in 0 until totalTicks) {
        val deg = (i * (360f / totalTicks) + dialAngle) * (PI / 180.0)
        val isMajor = i % 4 == 0
        val innerR = if (isMajor) outerRadius - 14.dp.toPx() else outerRadius - 8.dp.toPx()
        val start = Offset(center.x + (innerR * cos(deg)).toFloat(), center.y + (innerR * sin(deg)).toFloat())
        val end =
            Offset(
                center.x + ((outerRadius - 2.dp.toPx()) * cos(deg)).toFloat(),
                center.y + ((outerRadius - 2.dp.toPx()) * sin(deg)).toFloat(),
            )
        drawLine(
            color = if (isMajor) colors.tickMajor else colors.tickMinor,
            start = start,
            end = end,
            strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    val brassRadius = outerRadius - 22.dp.toPx()
    drawCircle(
        color = colors.brassRing.copy(alpha = 0.85f),
        radius = brassRadius,
        center = center,
        style = Stroke(width = 2.5.dp.toPx()),
    )
    drawCircle(color = colors.centerWell, radius = brassRadius - 8.dp.toPx(), center = center)

    drawLine(
        color = colors.safelight,
        start = Offset(center.x, center.y - outerRadius - 1.dp.toPx()),
        end = Offset(center.x, center.y - brassRadius + 2.dp.toPx()),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = colors.safelight,
        radius = 4.dp.toPx(),
        center = Offset(center.x, center.y - outerRadius + 1.dp.toPx()),
    )
}
