package com.smartlens.presentation.screens.core

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartlens.R
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.presentation.viewmodel.SplashViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToSignIn: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    var isStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isStarted = true
        viewModel.events.collectLatest { event ->
            when (event) {
                SplashViewModel.SplashEvent.NavigateToOnboarding -> onNavigateToOnboarding()
                SplashViewModel.SplashEvent.NavigateToSignIn -> onNavigateToSignIn()
                SplashViewModel.SplashEvent.NavigateToHome -> onNavigateToHome()
            }
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (isStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = EaseOutQuart),
        label = "alpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isStarted) 1f else 0.95f,
        animationSpec = tween(durationMillis = 1200, easing = EaseOutBack),
        label = "scale"
    )

    val focusProgress by animateFloatAsState(
        targetValue = if (isStarted) 1f else 0.2f,
        animationSpec = tween(durationMillis = 1500, easing = EaseOutQuart),
        label = "focus"
    )

    SplashScreenContent(
        alpha = alpha,
        scale = scale,
        focusProgress = focusProgress
    )
}

@Composable
private fun SplashScreenContent(
    alpha: Float,
    scale: Float,
    focusProgress: Float
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onBackgroundColor = MaterialTheme.colorScheme.onBackground
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Subtle ambient light
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        surfaceVariant.copy(alpha = 0.3f),
                        backgroundColor
                    ),
                    center = center,
                    radius = size.maxDimension * 0.7f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .alpha(alpha)
                .scale(scale),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header - Brand identity
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "SMARTLENS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = onBackgroundColor.copy(alpha = 0.4f)
                )
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SmartLensMark(focusProgress = focusProgress)
                
                Spacer(modifier = Modifier.height(48.dp))
                
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = onBackgroundColor,
                    letterSpacing = (-0.5).sp,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = stringResource(R.string.slogan),
                    fontSize = 16.sp,
                    color = onSurfaceVariantColor,
                    fontWeight = FontWeight.Medium
                )
            }
            
            // Footer - Core promise
            Column(
                modifier = Modifier.padding(bottom = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.mission),
                    fontSize = 14.sp,
                    color = onBackgroundColor.copy(alpha = 0.5f),
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

/**
 * The "Clarifying Lens" Mark.
 * Symbolizes focus, clarity, and the precision of the trust engine.
 */
@Composable
private fun SmartLensMark(
    focusProgress: Float,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline
    
    Box(
        modifier = modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        // Ambient focus aura
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.12f * focusProgress),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Canvas(modifier = Modifier.size(140.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension * 0.45f
            val innerRadius = outerRadius * 0.75f
            
            // 1. The Alignment Ring (Precision boundary)
            drawCircle(
                color = outlineColor.copy(alpha = 0.2f),
                radius = outerRadius,
                style = Stroke(width = 1.dp.toPx())
            )
            
            // 2. The Focus Elements (Closing in)
            val arcPadding = 12f
            val sweepAngle = 75f * focusProgress
            
            for (i in 0 until 4) {
                val startAngle = i * 90f + arcPadding + (1f - focusProgress) * 45f
                drawArc(
                    color = primaryColor.copy(alpha = 0.9f * focusProgress),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                    size = Size(innerRadius * 2, innerRadius * 2),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            
            // 3. The Core Truth Point
            drawCircle(
                color = primaryColor,
                radius = 5.dp.toPx() * focusProgress,
                center = center
            )
            
            // 4. Subtle calibration markers
            for (i in 0 until 12) {
                val angle = i * 30f
                val start = Offset(
                    center.x + (outerRadius - 6.dp.toPx()) * kotlin.math.cos(Math.toRadians(angle.toDouble())).toFloat(),
                    center.y + (outerRadius - 6.dp.toPx()) * kotlin.math.sin(Math.toRadians(angle.toDouble())).toFloat()
                )
                val end = Offset(
                    center.x + outerRadius * kotlin.math.cos(Math.toRadians(angle.toDouble())).toFloat(),
                    center.y + outerRadius * kotlin.math.sin(Math.toRadians(angle.toDouble())).toFloat()
                )
                drawLine(
                    color = outlineColor.copy(alpha = 0.3f * focusProgress),
                    start = start,
                    end = end,
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    SmartLensTheme(darkTheme = true) {
        SplashScreenContent(
            alpha = 1f,
            scale = 1f,
            focusProgress = 1f
        )
    }
}
