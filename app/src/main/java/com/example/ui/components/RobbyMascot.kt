package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.RobbyMood
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.MarigoldLight
import com.example.ui.theme.RobbyTeal
import com.example.ui.theme.RobbyTealDark
import com.example.ui.theme.RobbyTealLight
import com.example.ui.theme.RobbyTealSoft
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val FaceCream = Color(0xFFFFF8E4)
private val FaceCreamBottom = Color(0xFFFFEBB5)
private val InkOutline = Color(0xFF103C37)
private val BlushPink = Color(0xFFFF8A65)
private val TongueCoral = Color(0xFFFF7043)

@Composable
fun RobbyMascot(
    mood: RobbyMood,
    audioLevel: Float = 0f,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "robby_loop")

    // Gentle floating breath
    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    // Talking mouth animation
    val mouthPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 190, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouth"
    )

    // Listening pulse ring phase
    val ringPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring"
    )

    // Celebration sparkle rotation
    val starSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "starSpin"
    )

    // Celebratory bounce height
    val jumpPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jump"
    )

    // Smooth audio level for listening rings
    val smoothAudio by animateFloatAsState(
        targetValue = audioLevel.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "smoothAudio"
    )

    // Natural eye blink timer
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        while (true) {
            delay(if (mood == RobbyMood.LISTENING) 3600L else 2800L)
            if (mood != RobbyMood.CELEBRATING) {
                isBlinking = true
                delay(140L)
                isBlinking = false
            }
        }
    }

    val description = when (mood) {
        RobbyMood.IDLE -> "यादव सर हसत आहेत"
        RobbyMood.LISTENING -> "यादव सर लक्ष देऊन ऐकत आहेत"
        RobbyMood.SPEAKING -> "यादव सर बोलून दाखवत आहेत"
        RobbyMood.THINKING -> "यादव सर विचार करत आहेत"
        RobbyMood.CELEBRATING -> "यादव सर आनंदाने उड्या मारत आहेत"
        RobbyMood.ENCOURAGING -> "यादव सर तुम्हाला शाब्बासकी देत आहेत"
    }

    Box(
        modifier = modifier
            .aspectRatio(1.18f)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.54f
            val unit = minOf(w, h) / 100f

            // Ground soft shadow
            val shadowScale = when (mood) {
                RobbyMood.CELEBRATING -> 0.92f - jumpPhase * 0.25f
                else -> 1f - breathPhase * 0.06f
            }
            drawOval(
                color = RobbyTealDark.copy(alpha = 0.13f),
                topLeft = Offset(cx - 24f * unit * shadowScale, h * 0.88f),
                size = Size(48f * unit * shadowScale, 6.5f * unit)
            )

            // Pulsing listening rings behind Robby
            if (mood == RobbyMood.LISTENING) {
                for (i in 0..2) {
                    val progress = (ringPhase + i * 0.33f) % 1f
                    val radius = (26f + progress * (26f + smoothAudio * 10f)) * unit
                    val alpha = (1f - progress) * (0.48f + smoothAudio * 0.25f)
                    val ringColor = if (i % 2 == 0) Marigold else RobbyTealLight
                    drawCircle(
                        color = ringColor.copy(alpha = alpha),
                        radius = radius,
                        center = Offset(cx, cy - 2f * unit),
                        style = Stroke(width = (3.2f - progress * 1.4f) * unit)
                    )
                }
            } else if (mood == RobbyMood.SPEAKING) {
                // Soft warm glow halo while speaking
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MarigoldLight.copy(alpha = 0.35f + mouthPhase * 0.18f),
                            RobbyTealSoft.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy - 2f * unit),
                        radius = 44f * unit
                    ),
                    radius = 44f * unit,
                    center = Offset(cx, cy - 2f * unit)
                )
            }

            // Orbiting stars when celebrating!
            if (mood == RobbyMood.CELEBRATING) {
                val starColors = listOf(Marigold, CoralPeach, RobbyTealLight, MarigoldDeep)
                for (i in 0 until 8) {
                    val angleRad = ((starSpin + i * 45f) * PI / 180.0).toFloat()
                    val dist = (38f + (i % 2) * 8f + jumpPhase * 4f) * unit
                    val sx = cx + cos(angleRad) * dist
                    val sy = cy - 4f * unit + sin(angleRad) * (dist * 0.72f)
                    drawStar(
                        center = Offset(sx, sy),
                        outerRadius = (if (i % 2 == 0) 4.8f else 3.4f) * unit,
                        innerRadius = (if (i % 2 == 0) 2.2f else 1.5f) * unit,
                        color = starColors[i % starColors.size],
                        rotationDeg = starSpin * (if (i % 2 == 0) 1f else -1f)
                    )
                }
            }

            // Compute robot body transform (bob, jump, playful tilt)
            val verticalOffset = when (mood) {
                RobbyMood.CELEBRATING -> -jumpPhase * 9.5f * unit
                RobbyMood.SPEAKING -> -mouthPhase * 2.2f * unit
                RobbyMood.LISTENING -> -breathPhase * 1.8f * unit
                else -> -breathPhase * 2.6f * unit
            }
            val tiltDeg = when (mood) {
                RobbyMood.LISTENING -> -4f + breathPhase * 2.5f
                RobbyMood.THINKING -> 5.5f
                RobbyMood.CELEBRATING -> (jumpPhase - 0.5f) * 8f
                RobbyMood.ENCOURAGING -> -3f
                RobbyMood.SPEAKING -> (mouthPhase - 0.5f) * 2.5f
                RobbyMood.IDLE -> (breathPhase - 0.5f) * 2.2f
            }

            withTransform({
                translate(left = 0f, top = verticalOffset)
                rotate(degrees = tiltDeg, pivot = Offset(cx, cy))
            }) {
                // === Little teal shoulders & torso collar ===
                val bodyW = 34f * unit
                val bodyH = 18f * unit
                val bodyLeft = cx - bodyW / 2f
                val bodyTop = cy + 17f * unit

                // Little arms
                val armLift = if (mood == RobbyMood.CELEBRATING) -9f * unit else 0f
                val leftArmAngle = if (mood == RobbyMood.CELEBRATING) 38f else 14f
                val rightArmAngle = if (mood == RobbyMood.CELEBRATING) -38f else -14f
                rotate(leftArmAngle, Offset(bodyLeft, bodyTop + 6f * unit)) {
                    drawRoundRect(
                        color = RobbyTealDark,
                        topLeft = Offset(bodyLeft - 7f * unit, bodyTop + 3f * unit + armLift * 0.2f),
                        size = Size(9f * unit, 5.8f * unit),
                        cornerRadius = CornerRadius(3f * unit, 3f * unit)
                    )
                    drawCircle(
                        color = Marigold,
                        radius = 3.2f * unit,
                        center = Offset(bodyLeft - 7.5f * unit, bodyTop + 5.9f * unit + armLift * 0.2f)
                    )
                }
                rotate(rightArmAngle, Offset(bodyLeft + bodyW, bodyTop + 6f * unit)) {
                    drawRoundRect(
                        color = RobbyTealDark,
                        topLeft = Offset(bodyLeft + bodyW - 2f * unit, bodyTop + 3f * unit + armLift * 0.2f),
                        size = Size(9f * unit, 5.8f * unit),
                        cornerRadius = CornerRadius(3f * unit, 3f * unit)
                    )
                    drawCircle(
                        color = Marigold,
                        radius = 3.2f * unit,
                        center = Offset(bodyLeft + bodyW + 7.5f * unit, bodyTop + 5.9f * unit + armLift * 0.2f)
                    )
                }

                // Torso
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(RobbyTeal, RobbyTealDark),
                        startY = bodyTop,
                        endY = bodyTop + bodyH
                    ),
                    topLeft = Offset(bodyLeft, bodyTop),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(9f * unit, 9f * unit)
                )
                drawRoundRect(
                    color = InkOutline,
                    topLeft = Offset(bodyLeft, bodyTop),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(9f * unit, 9f * unit),
                    style = Stroke(width = 2.0f * unit)
                )
                // Chest marigold star badge
                drawCircle(
                    color = FaceCream,
                    radius = 5.0f * unit,
                    center = Offset(cx, bodyTop + 9.2f * unit)
                )
                drawStar(
                    center = Offset(cx, bodyTop + 9.2f * unit),
                    outerRadius = 3.6f * unit,
                    innerRadius = 1.7f * unit,
                    color = MarigoldDeep,
                    rotationDeg = if (mood == RobbyMood.CELEBRATING) starSpin else 0f
                )

                // === Antenna with glowing marigold star ===
                val antennaBase = Offset(cx + 9f * unit, cy - 23f * unit)
                val antennaTip = Offset(
                    cx + 13.5f * unit + (if (mood == RobbyMood.SPEAKING) (mouthPhase - 0.5f) * 2f * unit else 0f),
                    cy - 34f * unit
                )
                drawLine(
                    color = InkOutline,
                    start = antennaBase,
                    end = antennaTip,
                    strokeWidth = 2.4f * unit,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = MarigoldLight.copy(alpha = if (mood == RobbyMood.LISTENING || mood == RobbyMood.CELEBRATING) 0.65f else 0.35f),
                    radius = 8.2f * unit,
                    center = antennaTip
                )
                drawStar(
                    center = antennaTip,
                    outerRadius = 6.2f * unit,
                    innerRadius = 2.9f * unit,
                    color = Marigold,
                    rotationDeg = if (mood == RobbyMood.LISTENING) ringPhase * 45f else breathPhase * 12f - 6f
                )
                drawStar(
                    center = antennaTip,
                    outerRadius = 6.2f * unit,
                    innerRadius = 2.9f * unit,
                    color = InkOutline,
                    rotationDeg = if (mood == RobbyMood.LISTENING) ringPhase * 45f else breathPhase * 12f - 6f,
                    isStroke = true,
                    strokeWidth = 1.2f * unit
                )

                // === Ear pods (Marigold!) ===
                val headW = 54f * unit
                val headH = 44f * unit
                val headLeft = cx - headW / 2f
                val headTop = cy - 23f * unit

                // Left ear pod
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(MarigoldLight, Marigold, MarigoldDeep),
                        startY = headTop + 13f * unit,
                        endY = headTop + 31f * unit
                    ),
                    topLeft = Offset(headLeft - 8.5f * unit, headTop + 13f * unit),
                    size = Size(13f * unit, 18f * unit),
                    cornerRadius = CornerRadius(6.5f * unit, 6.5f * unit)
                )
                drawRoundRect(
                    color = InkOutline,
                    topLeft = Offset(headLeft - 8.5f * unit, headTop + 13f * unit),
                    size = Size(13f * unit, 18f * unit),
                    cornerRadius = CornerRadius(6.5f * unit, 6.5f * unit),
                    style = Stroke(width = 2.0f * unit)
                )

                // Right ear pod
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(MarigoldLight, Marigold, MarigoldDeep),
                        startY = headTop + 13f * unit,
                        endY = headTop + 31f * unit
                    ),
                    topLeft = Offset(headLeft + headW - 4.5f * unit, headTop + 13f * unit),
                    size = Size(13f * unit, 18f * unit),
                    cornerRadius = CornerRadius(6.5f * unit, 6.5f * unit)
                )
                drawRoundRect(
                    color = InkOutline,
                    topLeft = Offset(headLeft + headW - 4.5f * unit, headTop + 13f * unit),
                    size = Size(13f * unit, 18f * unit),
                    cornerRadius = CornerRadius(6.5f * unit, 6.5f * unit),
                    style = Stroke(width = 2.0f * unit)
                )

                // === Main Teal Robot Head ===
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(RobbyTealLight, RobbyTeal, RobbyTealDark),
                        startY = headTop,
                        endY = headTop + headH
                    ),
                    topLeft = Offset(headLeft, headTop),
                    size = Size(headW, headH),
                    cornerRadius = CornerRadius(19f * unit, 19f * unit)
                )
                // Glossy top highlight on teal helmet
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(headLeft + 10f * unit, headTop + 2.8f * unit),
                    size = Size(headW - 20f * unit, 4.2f * unit),
                    cornerRadius = CornerRadius(3f * unit, 3f * unit)
                )
                drawRoundRect(
                    color = InkOutline,
                    topLeft = Offset(headLeft, headTop),
                    size = Size(headW, headH),
                    cornerRadius = CornerRadius(19f * unit, 19f * unit),
                    style = Stroke(width = 2.2f * unit)
                )

                // === Cream Face Screen ===
                val screenPadX = 6.5f * unit
                val screenPadTop = 8.2f * unit
                val screenW = headW - screenPadX * 2f
                val screenH = headH - 14.5f * unit
                val screenLeft = headLeft + screenPadX
                val screenTop = headTop + screenPadTop

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(FaceCream, FaceCreamBottom),
                        startY = screenTop,
                        endY = screenTop + screenH
                    ),
                    topLeft = Offset(screenLeft, screenTop),
                    size = Size(screenW, screenH),
                    cornerRadius = CornerRadius(12f * unit, 12f * unit)
                )
                // Screen glass glint
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = Offset(screenLeft + 4f * unit, screenTop + 2.6f * unit),
                    size = Size(14f * unit, 3.0f * unit),
                    cornerRadius = CornerRadius(2f * unit, 2f * unit)
                )
                drawRoundRect(
                    color = InkOutline,
                    topLeft = Offset(screenLeft, screenTop),
                    size = Size(screenW, screenH),
                    cornerRadius = CornerRadius(12f * unit, 12f * unit),
                    style = Stroke(width = 1.6f * unit)
                )

                // === Rosy cheeks ===
                val eyeY = screenTop + screenH * 0.42f
                val leftEyeX = cx - 9.5f * unit
                val rightEyeX = cx + 9.5f * unit
                val cheekY = eyeY + 6.5f * unit
                drawOval(
                    color = BlushPink.copy(alpha = if (mood == RobbyMood.CELEBRATING) 0.85f else 0.65f),
                    topLeft = Offset(leftEyeX - 6.8f * unit, cheekY - 2.3f * unit),
                    size = Size(8.0f * unit, 4.6f * unit)
                )
                drawOval(
                    color = BlushPink.copy(alpha = if (mood == RobbyMood.CELEBRATING) 0.85f else 0.65f),
                    topLeft = Offset(rightEyeX - 1.2f * unit, cheekY - 2.3f * unit),
                    size = Size(8.0f * unit, 4.6f * unit)
                )

                // === Eyes ===
                when {
                    mood == RobbyMood.CELEBRATING -> {
                        // Joyful happy arc eyes ^ ^
                        val arcStroke = Stroke(width = 2.6f * unit, cap = StrokeCap.Round)
                        drawArc(
                            color = InkOutline,
                            startAngle = 200f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(leftEyeX - 4.4f * unit, eyeY - 2.8f * unit),
                            size = Size(8.8f * unit, 7.6f * unit),
                            style = arcStroke
                        )
                        drawArc(
                            color = InkOutline,
                            startAngle = 200f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(rightEyeX - 4.4f * unit, eyeY - 2.8f * unit),
                            size = Size(8.8f * unit, 7.6f * unit),
                            style = arcStroke
                        )
                    }

                    isBlinking -> {
                        drawLine(
                            color = InkOutline,
                            start = Offset(leftEyeX - 4.0f * unit, eyeY + 0.5f * unit),
                            end = Offset(leftEyeX + 4.0f * unit, eyeY + 0.5f * unit),
                            strokeWidth = 2.4f * unit,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = InkOutline,
                            start = Offset(rightEyeX - 4.0f * unit, eyeY + 0.5f * unit),
                            end = Offset(rightEyeX + 4.0f * unit, eyeY + 0.5f * unit),
                            strokeWidth = 2.4f * unit,
                            cap = StrokeCap.Round
                        )
                    }

                    else -> {
                        val eyeRadius = if (mood == RobbyMood.LISTENING) 4.4f * unit else 3.9f * unit
                        val pupilShiftX = if (mood == RobbyMood.THINKING) 1.2f * unit else 0f
                        val pupilShiftY = if (mood == RobbyMood.THINKING) -1.0f * unit else 0f
                        listOf(leftEyeX, rightEyeX).forEach { ex ->
                            drawCircle(
                                color = InkOutline,
                                radius = eyeRadius,
                                center = Offset(ex + pupilShiftX, eyeY + pupilShiftY)
                            )
                            // Big sparkle glint
                            drawCircle(
                                color = Color.White,
                                radius = eyeRadius * 0.36f,
                                center = Offset(
                                    ex + pupilShiftX - eyeRadius * 0.28f,
                                    eyeY + pupilShiftY - eyeRadius * 0.30f
                                )
                            )
                            // Tiny second glint
                            drawCircle(
                                color = Color.White,
                                radius = eyeRadius * 0.16f,
                                center = Offset(
                                    ex + pupilShiftX + eyeRadius * 0.30f,
                                    eyeY + pupilShiftY + eyeRadius * 0.25f
                                )
                            )
                        }
                    }
                }

                // === Mouth ===
                val mouthCenterY = screenTop + screenH * 0.72f
                when (mood) {
                    RobbyMood.SPEAKING -> {
                        val openH = (3.4f + mouthPhase * 5.2f) * unit
                        val openW = (9.5f - mouthPhase * 1.4f) * unit
                        drawOval(
                            color = InkOutline,
                            topLeft = Offset(cx - openW / 2f, mouthCenterY - openH / 2f),
                            size = Size(openW, openH)
                        )
                        // Cute tongue inside open mouth
                        if (mouthPhase > 0.25f) {
                            drawOval(
                                color = TongueCoral,
                                topLeft = Offset(cx - openW * 0.28f, mouthCenterY + openH * 0.02f),
                                size = Size(openW * 0.56f, openH * 0.36f)
                            )
                        }
                    }

                    RobbyMood.CELEBRATING -> {
                        val mouthPath = Path().apply {
                            moveTo(cx - 7.5f * unit, mouthCenterY - 2.6f * unit)
                            quadraticTo(
                                cx,
                                mouthCenterY + 9.2f * unit,
                                cx + 7.5f * unit,
                                mouthCenterY - 2.6f * unit
                            )
                            close()
                        }
                        drawPath(mouthPath, color = InkOutline)
                        drawOval(
                            color = TongueCoral,
                            topLeft = Offset(cx - 3.6f * unit, mouthCenterY + 0.6f * unit),
                            size = Size(7.2f * unit, 3.2f * unit)
                        )
                    }

                    RobbyMood.LISTENING -> {
                        // Attentive little "O" listening smile
                        drawArc(
                            color = InkOutline,
                            startAngle = 20f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - 4.8f * unit, mouthCenterY - 3.2f * unit),
                            size = Size(9.6f * unit, 5.4f * unit),
                            style = Stroke(width = 2.2f * unit, cap = StrokeCap.Round)
                        )
                    }

                    else -> {
                        // Big friendly warm smile
                        drawArc(
                            color = InkOutline,
                            startAngle = 15f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(cx - 6.8f * unit, mouthCenterY - 4.8f * unit),
                            size = Size(13.6f * unit, 8.2f * unit),
                            style = Stroke(width = 2.3f * unit, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
    rotationDeg: Float = 0f,
    isStroke: Boolean = false,
    strokeWidth: Float = 2f
) {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = ((i * 36.0 - 90.0 + rotationDeg) * PI / 180.0).toFloat()
        val x = center.x + cos(angle) * r
        val y = center.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    if (isStroke) {
        drawPath(path, color = color, style = Stroke(width = strokeWidth))
    } else {
        drawPath(path, color = color)
    }
}
