package com.framecraft.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framecraft.app.domain.model.HorizonState
import com.framecraft.app.ui.theme.FrameCraftColors
import kotlin.math.abs

@Composable
fun HorizonLevelIndicator(
    horizon: HorizonState,
    modifier: Modifier = Modifier
) {
    if (!horizon.isAvailable) return

    val animatedRoll by animateFloatAsState(
        targetValue = horizon.rollDegrees.coerceIn(-35f, 35f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "horizon_roll"
    )
    val isWarning = abs(horizon.rollDegrees) > 5f
    val indicatorColor by animateColorAsState(
        targetValue = when {
            horizon.isLevel -> FrameCraftColors.LevelGreen
            isWarning -> FrameCraftColors.WarningCoral.copy(alpha = 0.9f)
            else -> FrameCraftColors.PureWhite.copy(alpha = 0.8f)
        },
        label = "horizon_color"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Canvas(
            modifier = Modifier
                .width(128.dp)
                .height(22.dp)
        ) {
            val cy = size.height / 2f
            val cx = size.width / 2f
            val fixedTick = 12f

            // Fixed outer reference horizon ticks
            drawLine(
                color = FrameCraftColors.PureWhite.copy(alpha = 0.45f),
                start = Offset(0f, cy),
                end = Offset(fixedTick, cy),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = FrameCraftColors.PureWhite.copy(alpha = 0.45f),
                start = Offset(size.width - fixedTick, cy),
                end = Offset(size.width, cy),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )

            // Rotating live horizon bar
            rotate(degrees = -animatedRoll, pivot = Offset(cx, cy)) {
                val innerGap = if (horizon.isLevel) 0f else 10f
                val arm = size.width * 0.34f
                if (horizon.isLevel) {
                    drawLine(
                        color = indicatorColor,
                        start = Offset(cx - arm, cy),
                        end = Offset(cx + arm, cy),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                } else {
                    drawLine(
                        color = indicatorColor,
                        start = Offset(cx - arm, cy),
                        end = Offset(cx - innerGap, cy),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = indicatorColor,
                        start = Offset(cx + innerGap, cy),
                        end = Offset(cx + arm, cy),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Center alignment marker dot
            drawCircle(
                color = indicatorColor,
                radius = if (horizon.isLevel) 4f else 3f,
                center = Offset(cx, cy)
            )
        }

        val label = when {
            horizon.isLevel -> "LEVEL"
            else -> String.format("%.1f°", abs(horizon.rollDegrees))
        }
        Text(
            text = label,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = indicatorColor
        )
    }
}
