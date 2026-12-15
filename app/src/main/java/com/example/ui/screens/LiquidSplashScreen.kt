package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyberCyanPrimary
import com.example.ui.theme.CyberCyanSecondary
import com.example.ui.theme.CyberDarkBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Brief launch splash animation featuring the GhostLock shield emblem filling smoothly
 * from bottom to top with an animated glowing cyan fluid wave.
 */
@Composable
fun LiquidSplashScreen(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier
) {
  val fillProgress = remember { Animatable(0f) }
  val screenAlpha = remember { Animatable(1f) }
  val infiniteTransition = rememberInfiniteTransition(label = "liquid_wave")
  val wavePhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 850, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "wave_phase"
  )

  LaunchedEffect(Unit) {
    fillProgress.animateTo(
      targetValue = 1.06f,
      animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing)
    )
    delay(150)
    screenAlpha.animateTo(
      targetValue = 0f,
      animationSpec = tween(durationMillis = 240, easing = LinearEasing)
    )
    onFinished()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(CyberDarkBg)
      .alpha(screenAlpha.value)
      .testTag("liquid_splash_screen"),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier.size(168.dp),
        contentAlignment = Alignment.Center
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val cx = w / 2f

          // Soft ambient cyan halo that brightens as the logo fills
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                CyberCyanPrimary.copy(alpha = 0.24f * fillProgress.value.coerceIn(0f, 1f)),
                Color.Transparent
              ),
              center = Offset(cx, h * 0.5f),
              radius = w * 0.65f
            )
          )

          // Tactical geometric GhostLock shield path
          val shieldPath = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.86f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.52f)
            cubicTo(
              w * 0.86f, h * 0.74f,
              w * 0.66f, h * 0.87f,
              cx, h * 0.94f
            )
            cubicTo(
              w * 0.34f, h * 0.87f,
              w * 0.14f, h * 0.74f,
              w * 0.14f, h * 0.52f
            )
            lineTo(w * 0.14f, h * 0.22f)
            close()
          }

          // Dark slate shield base
          drawPath(
            path = shieldPath,
            color = Color(0xFF131922)
          )

          // Clip animated fluid waves inside the shield silhouette
          clipPath(shieldPath) {
            val progress = fillProgress.value.coerceIn(0f, 1.08f)
            val waterY = h * (0.95f - progress * 0.90f)
            val amplitude = (w * 0.045f) * (1f - (progress - 0.5f).coerceAtLeast(0f) * 0.6f)

            // Back secondary wave (deeper cyan)
            val backWave = Path().apply {
              moveTo(0f, h)
              lineTo(0f, waterY)
              var x = 0f
              while (x <= w) {
                val y = waterY + sin((x / w) * 2.2 * PI + wavePhase + 1.4).toFloat() * amplitude
                lineTo(x, y)
                x += 4f
              }
              lineTo(w, h)
              close()
            }
            drawPath(
              path = backWave,
              color = CyberCyanSecondary.copy(alpha = 0.55f)
            )

            // Front primary wave (bright liquid cyan gradient)
            val frontWave = Path().apply {
              moveTo(0f, h)
              lineTo(0f, waterY)
              var x = 0f
              while (x <= w) {
                val y = waterY + sin((x / w) * 2.0 * PI - wavePhase).toFloat() * amplitude
                lineTo(x, y)
                x += 4f
              }
              lineTo(w, h)
              close()
            }
            drawPath(
              path = frontWave,
              brush = Brush.verticalGradient(
                colors = listOf(
                  CyberCyanPrimary,
                  Color(0xFF007EA7)
                ),
                startY = waterY,
                endY = h
              )
            )

            // Specular highlight crest along the fluid surface
            val crestPath = Path().apply {
              var x = 0f
              var first = true
              while (x <= w) {
                val y = waterY + sin((x / w) * 2.0 * PI - wavePhase).toFloat() * amplitude
                if (first) {
                  moveTo(x, y)
                  first = false
                } else {
                  lineTo(x, y)
                }
                x += 4f
              }
            }
            drawPath(
              path = crestPath,
              color = Color.White.copy(alpha = 0.6f),
              style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
          }

          // Center keyhole silhouette
          val keyholeAlpha = 0.45f + 0.55f * fillProgress.value.coerceIn(0f, 1f)
          val keyholeColor = Color(0xFF0A0E14).copy(alpha = keyholeAlpha)
          drawCircle(
            color = keyholeColor,
            radius = w * 0.085f,
            center = Offset(cx, h * 0.46f)
          )
          val keyholeStem = Path().apply {
            moveTo(cx - w * 0.04f, h * 0.51f)
            lineTo(cx + w * 0.04f, h * 0.51f)
            lineTo(cx + w * 0.068f, h * 0.67f)
            lineTo(cx - w * 0.068f, h * 0.67f)
            close()
          }
          drawPath(path = keyholeStem, color = keyholeColor)

          // Crisp outer shield rim
          drawPath(
            path = shieldPath,
            color = CyberCyanPrimary,
            style = Stroke(
              width = 3.dp.toPx(),
              cap = StrokeCap.Round,
              join = StrokeJoin.Round
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = stringResource(R.string.app_name),
        color = TextPrimary,
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(R.string.splash_initializing),
        color = TextSecondary,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp
      )
    }
  }
}
