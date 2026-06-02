package com.example.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * A highly polished, premium, and meaningful engineering-themed cinematic intro.
 * Features:
 * - Ambient deep cosmic navy backdrop with a glowing neon nebula aura
 * - Precision engineering background grid
 * - Interactive custom-drawn circular survey level with a bubble that aligns dynamically to center
 * - Elegant spring-staggered typography and technical readout telemetry
 * - Dynamic adaptive layout for Landscape (side-by-side) and Portrait (stacked) screen orientations
 */
@Composable
fun IntroScreen(
    onFinished: () -> Unit
) {
    // Current stage of the leveling animation:
    // 0: Loading nebula and subtle grid (0.5s)
    // 1: Gauge and outer circle fade in, level bubble starts off-center (1.0s)
    // 2: Bubble moves smoothly & settles perfectly in the dead center (1.2s)
    // 3: Title and branding element scale up nicely (1.2s)
    // 4: Complete fade & transition out (1.0s)
    var stepPhase by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        delay(300)
        stepPhase = 1
        delay(900)
        stepPhase = 2
        delay(900)
        stepPhase = 3
        delay(1300)
        stepPhase = 4
        delay(500)
        onFinished()
    }

    // Dynamic rotation driver for hightech compass markings
    val infiniteTransition = rememberInfiniteTransition(label = "tech_rotation")
    val currentRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "compass_spinner"
    )

    // Glowing atmosphere pulse multiplier
    val softPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_pulse"
    )

    // Alignment factor of our physical level bubble
    val bubbleCenteringFactor by animateFloatAsState(
        targetValue = if (stepPhase >= 2) 0.0f else 1.0f, // 1 gets it displaced, 0 centers it
        animationSpec = spring(
            dampingRatio = 0.58f,
            stiffness = Spring.StiffnessLow
        ),
        label = "bubble_centering"
    )

    // Scale of the survey level unit
    val levelComponentScale by animateFloatAsState(
        targetValue = if (stepPhase >= 1) 1.0f else 0.0f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "gauge_scale"
    )

    // Sizable title alpha & transform states
    val titleOpacity by animateFloatAsState(
        targetValue = if (stepPhase >= 3) 1.0f else 0.0f,
        animationSpec = tween(1000, easing = EaseOutCubic),
        label = "title_alpha"
    )

    val titleScaleFactor by animateFloatAsState(
        targetValue = if (stepPhase >= 3) 1.0f else 0.8f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "title_scale"
    )

    // Cinematic custom animated letter spacing for Level 2 and Balance to drift together as they settle
    val levelLetterSpacing by animateDpAsState(
        targetValue = if (stepPhase >= 3) 8.dp else 24.dp,
        animationSpec = tween(1500, easing = EaseOutCubic),
        label = "level_spacing"
    )

    val balanceLetterSpacing by animateDpAsState(
        targetValue = if (stepPhase >= 3) 12.dp else 30.dp,
        animationSpec = tween(1700, easing = EaseOutCubic),
        label = "balance_spacing"
    )

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Reuse branding text block with premium layout
    @Composable
    fun BrandingTextColumn(modifier: Modifier = Modifier) {
        Column(
            modifier = modifier
                .graphicsLayer {
                    alpha = titleOpacity
                    scaleX = titleScaleFactor
                    scaleY = titleScaleFactor
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // "LEVEL 2" inside futuristic cyber badge
            Surface(
                color = Color.White.copy(alpha = 0.03f),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF06B6D4).copy(alpha = 0.35f)),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = "LEVEL 2",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF06B6D4), // Cyan tech high-contrast
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = levelLetterSpacing.value.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            // A thin, gorgeous laser separator line signifying balance
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF06B6D4).copy(alpha = 0.8f),
                                Color(0xFF818CF8).copy(alpha = 0.8f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // "BALANCE" in bold premium display typography with elegant tracking-drift
            Text(
                text = "BALANCE",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = balanceLetterSpacing.value.sp,
                modifier = Modifier.padding(start = balanceLetterSpacing.value.dp / 2) // keep centered
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040308)), // Sleek obsidian space dark
        contentAlignment = Alignment.Center
    ) {
        if (isLandscape) {
            // LANDSCAPE: Dual side-by-side wings layout
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Space: Gauge Panel
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f // Landscape uses absolute center cy

                        drawIntroCanvasElements(
                            canvasScope = this,
                            w = w,
                            h = h,
                            cx = cx,
                            cy = cy,
                            softPulse = softPulse,
                            levelComponentScale = levelComponentScale,
                            currentRotation = currentRotation,
                            bubbleCenteringFactor = bubbleCenteringFactor
                        )
                    }
                }

                // Right Space: Typography Deck
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    BrandingTextColumn()
                }
            }
        } else {
            // PORTRAIT: Vertically stacked cinematic layout
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f - 80f // Portrait shifts level upwards to leave space for text

                drawIntroCanvasElements(
                    canvasScope = this,
                    w = w,
                    h = h,
                    cx = cx,
                    cy = cy,
                    softPulse = softPulse,
                    levelComponentScale = levelComponentScale,
                    currentRotation = currentRotation,
                    bubbleCenteringFactor = bubbleCenteringFactor
                )
            }

            BrandingTextColumn(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 85.dp)
            )
        }
    }
}

/**
 * Encapsulated drawer function for reusability on intro canvas
 */
private fun drawIntroCanvasElements(
    canvasScope: androidx.compose.ui.graphics.drawscope.DrawScope,
    w: Float,
    h: Float,
    cx: Float,
    cy: Float,
    softPulse: Float,
    levelComponentScale: Float,
    currentRotation: Float,
    bubbleCenteringFactor: Float
) {
    if (w <= 0f || h <= 0f) return
    canvasScope.apply {
        // 1. NEBULA GRADIENT BACKDROP (Glowing Ambient aura)
        val auraRadius = (w * 0.7f) * softPulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF4F46E5).copy(alpha = 0.22f), // Indigo cosmic glow
                    Color(0xFF06B6D4).copy(alpha = 0.12f), // Cyber cyan neon dust
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = auraRadius
            ),
            radius = auraRadius,
            center = Offset(cx, cy)
        )

        // 2. STEREOSCOPIC ENGINEERING COORDINATE GRID LINES
        val gridSpacing = 60f
        val gridAlpha = 0.045f
        val gridStroke = 1f

        // Vertical parallel grids
        var xOffset = 0f
        while (xOffset < w) {
            drawLine(
                color = Color(0xFF818CF8).copy(alpha = gridAlpha),
                start = Offset(xOffset, 0f),
                end = Offset(xOffset, h),
                strokeWidth = gridStroke
            )
            xOffset += gridSpacing
        }

        // Horizontal grid lines
        var yOffset = 0f
        while (yOffset < h) {
            drawLine(
                color = Color(0xFF818CF8).copy(alpha = gridAlpha),
                start = Offset(0f, yOffset),
                end = Offset(w, yOffset),
                strokeWidth = gridStroke
            )
            yOffset += gridSpacing
        }

        // Centering guide targets
        drawCircle(
            color = Color(0xFF818CF8).copy(alpha = 0.12f),
            radius = 120f,
            center = Offset(cx, cy),
            style = Stroke(width = 1f)
        )
        drawCircle(
            color = Color(0xFF818CF8).copy(alpha = 0.08f),
            radius = 240f,
            center = Offset(cx, cy),
            style = Stroke(width = 1f)
        )

        // 3. THE SURVEY LEVEL COMPOSITE INSTRUMENT GAUGE
        if (levelComponentScale > 0.01f) {
            val baseRadius = 85f * levelComponentScale
            val centerOffset = Offset(cx, cy)

            // A. Outer Compass Ring
            drawCircle(
                color = Color(0xFF06B6D4).copy(alpha = 0.3f), // Bright cyber-cyan ring
                radius = baseRadius * 1.25f,
                center = centerOffset,
                style = Stroke(width = 1.5f)
            )

            // B. Dynamic Angle Ticks along the outer wheel
            val tickCount = 12
            for (i in 0 until tickCount) {
                val angleDegree = i * (360f / tickCount) + currentRotation
                val angleRad = Math.toRadians(angleDegree.toDouble()).toFloat()
                val rStart = baseRadius * 1.12f
                val rEnd = baseRadius * 1.23f

                val sX = cx + rStart * cos(angleRad)
                val sY = cy + rStart * sin(angleRad)
                val eX = cx + rEnd * cos(angleRad)
                val eY = cy + rEnd * sin(angleRad)

                drawLine(
                    color = Color(0xFF06B6D4).copy(alpha = 0.5f),
                    start = Offset(sX, sY),
                    end = Offset(eX, eY),
                    strokeWidth = 2f
                )
            }

            // C. Outer Dial Metallic Rim
            drawCircle(
                color = Color.White.copy(alpha = 0.15f),
                radius = baseRadius * 1.35f,
                center = centerOffset,
                style = Stroke(width = 3f)
            )

            // D. Inner Surveyor Level Concentric Safe Bounds
            drawCircle(
                color = Color(0xFF818CF8).copy(alpha = 0.25f),
                radius = baseRadius,
                center = centerOffset,
                style = Stroke(width = 2f)
            )

            // Balanced core green/cyan zone ring
            drawCircle(
                color = Color(0xFF10B981).copy(alpha = 0.15f), // Emerald perfect safe bounds
                radius = baseRadius * 0.45f,
                center = centerOffset,
                style = Stroke(width = 1f)
            )

            // Inner crosshair target center point
            drawCircle(
                color = Color(0xFF06B6D4).copy(alpha = 0.4f),
                radius = 8f * levelComponentScale,
                center = centerOffset,
                style = Stroke(width = 1.2f)
            )

            // E. Hair Reticles (Horizontal & Vertical crosshairs)
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(cx - baseRadius * 0.9f, cy),
                end = Offset(cx + baseRadius * 0.9f, cy),
                strokeWidth = 1f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(cx, cy - baseRadius * 0.9f),
                end = Offset(cx, cy + baseRadius * 0.9f),
                strokeWidth = 1f
            )

            // F. THE BUBBLE (Moves off-center to dead-center depending on bubbleCenteringFactor)
            val bubbleOffsetX = 35f * bubbleCenteringFactor
            val bubbleOffsetY = -28f * bubbleCenteringFactor
            val bubblePosition = Offset(cx + bubbleOffsetX, cy + bubbleOffsetY)

            // Dynamic neon level bubble
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF10B981), // Solid bright lime-green core
                        Color(0xFF34D399).copy(alpha = 0.8f),
                        Color.Transparent
                    ),
                    center = bubblePosition,
                    radius = 16f
                ),
                radius = 16f,
                center = bubblePosition
            )

            // Highlight gloss dot on bubble
            drawCircle(
                color = Color.White.copy(alpha = 0.82f),
                radius = 3.5f,
                center = Offset(bubblePosition.x - 4f, bubblePosition.y - 4f)
            )
        }
    }
}
