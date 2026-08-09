package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentGreenMatch
import com.example.ui.theme.AccentNeonBlue
import com.example.ui.theme.LuminousPrimary
import com.example.ui.theme.OutlineVariant
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Compose-based animated success view with expanding ripple rings,
 * spring checkmark badge, radiating particle sparkles, and smooth text reveal.
 */
@Composable
fun SuccessStateAnimation(
    modifier: Modifier = Modifier,
    title: String = "Transaction Successful!",
    subtitle: String = "Your request has been verified & processed.",
    badgeSize: Dp = 100.dp,
    primaryColor: Color = AccentGreenMatch,
    secondaryColor: Color = AccentNeonBlue,
    showDetailsCard: Boolean = true,
    detailsContent: @Composable ColumnScope.() -> Unit = {}
) {
    // Animation Controls
    var animationStarted by remember { mutableStateOf(false) }

    val scaleAnim = animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scaleAnim"
    )

    val checkmarkProgress = animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = 300, easing = FastOutSlowInEasing),
        label = "checkmarkProgress"
    )

    val contentAlpha = animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 500, delayMillis = 500),
        label = "contentAlpha"
    )

    // Infinite Pulsing Ripple Ring
    val infiniteTransition = rememberInfiniteTransition(label = "ripple")
    val rippleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rippleScale"
    )
    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rippleAlpha"
    )

    LaunchedEffect(Unit) {
        delay(100)
        animationStarted = true
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("success_state_animation_container"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(badgeSize * 1.5f)
                .testTag("success_badge_box"),
            contentAlignment = Alignment.Center
        ) {
            // Background Pulsing Ripple Circle
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerOffset = Offset(size.width / 2, size.height / 2)
                val baseRadius = (badgeSize.toPx() / 2)

                drawCircle(
                    color = primaryColor.copy(alpha = rippleAlpha * 0.4f),
                    radius = baseRadius * rippleScale,
                    center = centerOffset
                )

                // Particle Sparkles around badge
                val particleCount = 12
                for (i in 0 until particleCount) {
                    val angle = (i * (360f / particleCount)) * (Math.PI / 180f)
                    val particleDist = baseRadius * (1.1f + 0.25f * checkmarkProgress.value)
                    val px = centerOffset.x + (particleDist * cos(angle)).toFloat()
                    val py = centerOffset.y + (particleDist * sin(angle)).toFloat()
                    val pAlpha = (1f - (checkmarkProgress.value - 0.5f).coerceAtLeast(0f) * 2f).coerceIn(0f, 1f)
                    val color = if (i % 2 == 0) primaryColor else secondaryColor

                    drawCircle(
                        color = color.copy(alpha = pAlpha * contentAlpha.value),
                        radius = 3.5.dp.toPx() * (1f - pAlpha * 0.3f),
                        center = Offset(px, py)
                    )
                }
            }

            // Main Animated Checkmark Circle Badge
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .scale(scaleAnim.value)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(primaryColor, secondaryColor)
                        )
                    )
                    .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(badgeSize * 0.55f)
                        .testTag("checkmark_canvas")
                ) {
                    val width = size.width
                    val height = size.height

                    // Path for Checkmark
                    val checkPath = Path().apply {
                        moveTo(width * 0.15f, height * 0.5f)
                        lineTo(width * 0.42f, height * 0.76f)
                        lineTo(width * 0.85f, height * 0.25f)
                    }

                    val pathMeasure = PathMeasure()
                    pathMeasure.setPath(checkPath, false)
                    val length = pathMeasure.length

                    val drawPath = Path()
                    pathMeasure.getSegment(0f, length * checkmarkProgress.value, drawPath, true)

                    drawPath(
                        path = drawPath,
                        color = Color.White,
                        style = Stroke(
                            width = 5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Text & Details revealing smoothly
        Column(
            modifier = Modifier
                .alpha(contentAlpha.value)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("success_title_text")
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("success_subtitle_text")
            )

            if (showDetailsCard) {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp))
                        .testTag("success_details_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        detailsContent()
                    }
                }
            }
        }
    }
}
