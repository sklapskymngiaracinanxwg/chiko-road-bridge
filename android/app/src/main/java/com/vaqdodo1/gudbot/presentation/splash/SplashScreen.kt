package com.vaqdodo1.gudbot.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.di.ServiceLocator
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.AccentHighlight
import com.vaqdodo1.gudbot.core.theme.BackgroundNight
import com.vaqdodo1.gudbot.core.theme.BackgroundPitch
import com.vaqdodo1.gudbot.core.theme.SurfacePlank
import com.vaqdodo1.gudbot.core.theme.SurfaceRaised
import com.vaqdodo1.gudbot.core.theme.TextMuted
import com.vaqdodo1.gudbot.core.theme.TextPrimary
import com.vaqdodo1.gudbot.core.theme.TextSecondary
import com.vaqdodo1.gudbot.core.theme.WoodFace
import com.vaqdodo1.gudbot.core.ui.ScreenBackground

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val viewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory)
    val finished by viewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val transition = rememberInfiniteTransition(label = SPLASH_LABEL)
    val spanAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = SPAN_LABEL
    )
    val sway by transition.animateFloat(
        initialValue = -0.4f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(3400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = SWAY_LABEL
    )
    val lantern by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = LANTERN_LABEL
    )

    ScreenBackground(
        overlay = listOf(
            0f to BackgroundPitch.copy(alpha = 0.94f),
            0.5f to BackgroundNight.copy(alpha = 0.90f),
            1f to BackgroundPitch.copy(alpha = 0.96f)
        ),
        glow = AccentGold.copy(alpha = 0.08f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(196.dp)
                    .graphicsLayer { rotationZ = sway }
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val radius = size.minDimension / 2f
                    drawCircle(color = SurfacePlank, radius = radius)
                    drawCircle(
                        color = AccentGold.copy(alpha = 0.34f),
                        radius = radius - 2.dp.toPx(),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    for (index in 0 until 8) {
                        val angle = Math.toRadians(index * 45.0)
                        val cx = center.x + (radius - 12.dp.toPx()) * kotlin.math.cos(angle).toFloat()
                        val cy = center.y + (radius - 12.dp.toPx()) * kotlin.math.sin(angle).toFloat()
                        drawCircle(
                            color = AccentHighlight,
                            radius = 3.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }
                    rotate(degrees = -spanAngle, pivot = center) {
                        drawRoundRect(
                            color = WoodFace,
                            topLeft = Offset(center.x - radius * 0.62f, center.y + radius * 0.46f),
                            size = Size(radius * 1.24f, 10.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx())
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.logo_desc),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(132.dp)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.splash_title),
                    fontSize = 40.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.W800,
                    letterSpacing = 2.4.sp,
                    color = BackgroundPitch,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp)
                )
                Text(
                    text = stringResource(R.string.splash_title),
                    fontSize = 40.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.W800,
                    letterSpacing = 2.4.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                fontSize = 13.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 3.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(26.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (index in 0 until 3) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .graphicsLayer { alpha = (lantern - index * 0.12f).coerceIn(0.25f, 1f) }
                            .background(AccentGold, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            LinearProgressIndicator(
                color = AccentGold,
                trackColor = SurfaceRaised,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                modifier = Modifier
                    .width(188.dp)
                    .height(6.dp)
                    .background(SurfaceRaised, RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.loading),
                fontSize = 11.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 4.sp,
                color = TextMuted
            )
        }
    }
}

private const val SPLASH_LABEL = "splash"
private const val SPAN_LABEL = "splash-span"
private const val SWAY_LABEL = "splash-sway"
private const val LANTERN_LABEL = "splash-lantern"
