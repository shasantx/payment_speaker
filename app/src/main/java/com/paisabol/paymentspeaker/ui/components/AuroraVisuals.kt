package com.paisabol.paymentspeaker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paisabol.paymentspeaker.R
import com.paisabol.paymentspeaker.ui.theme.Hairline
import com.paisabol.paymentspeaker.ui.theme.HairlineStrong
import com.paisabol.paymentspeaker.ui.theme.InkMuted
import com.paisabol.paymentspeaker.ui.theme.InkPrimary
import com.paisabol.paymentspeaker.ui.theme.InkSecondary
import com.paisabol.paymentspeaker.ui.theme.OnYellowInk
import com.paisabol.paymentspeaker.ui.theme.SurfaceCard
import com.paisabol.paymentspeaker.ui.theme.SurfaceRaised
import com.paisabol.paymentspeaker.ui.theme.TopSpecular
import com.paisabol.paymentspeaker.ui.theme.YellowAccent
import com.paisabol.paymentspeaker.ui.theme.YellowBorder
import com.paisabol.paymentspeaker.ui.theme.YellowTint

val StandardEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Sangeet-inspired obsidian hero deck with optical hairline border, top yellow accent rim,
 * and subtle perforated acoustic speaker grille.
 */
@Composable
fun HeroSpeakerCard(
    active: Boolean,
    speaking: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor by animateColorAsState(
        targetValue = when {
            speaking -> YellowBorder
            active -> HairlineStrong
            else -> Hairline
        },
        animationSpec = tween(200, easing = StandardEaseOut),
        label = "deck_border"
    )
    val grilleAlpha = when {
        speaking -> 0.16f
        active -> 0.085f
        else -> 0.035f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceCard)
            .border(width = 1.dp, color = borderColor, shape = shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            // Precision perforated acoustic speaker grille in upper-right quadrant
            val step = 10.dp.toPx()
            val radius = 1.2.dp.toPx()
            val startX = size.width * 0.56f
            val endX = size.width - 18.dp.toPx()
            val startY = 18.dp.toPx()
            val endY = size.height * 0.60f

            var y = startY
            var row = 0
            while (y <= endY) {
                var x = startX + if (row % 2 == 1) step * 0.5f else 0f
                while (x <= endX) {
                    val normX = ((x - startX) / (endX - startX)).coerceIn(0f, 1f)
                    val normY = 1f - ((y - startY) / (endY - startY)).coerceIn(0f, 1f)
                    val fade = (normX * 0.65f + normY * 0.35f).coerceIn(0f, 1f)
                    val dotColor = if (speaking) YellowAccent else InkPrimary
                    drawCircle(
                        color = dotColor.copy(alpha = grilleAlpha * fade),
                        radius = radius,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
                row++
            }

            // Crisp top specular rim / yellow active accent bar
            drawLine(
                color = if (active || speaking) YellowAccent else TopSpecular.copy(alpha = 0.25f),
                start = Offset(24.dp.toPx(), 1.dp.toPx()),
                end = Offset(size.width * if (speaking) 0.58f else 0.34f, 1.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            content = content
        )
    }
}

/**
 * Sangeet-style 3-bar live animated equalizer in Electric Yellow for active TTS announcements.
 */
@Composable
fun SangeetEqualizerBars(
    color: Color = YellowAccent,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eq_bars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(290),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq3"
    )

    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(2.8.dp)
                    .height((14f * fraction).dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

enum class PillButtonVariant {
    YELLOW_SOLID,
    YELLOW_OUTLINE,
    NEUTRAL_ACTIVE,
    NEUTRAL_SUBTLE
}

/**
 * Sangeet-style 9999px glossy pill action button with crisp top highlight lip.
 */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    primaryStyle: Boolean = true,
    variant: PillButtonVariant? = null,
    enabled: Boolean = true
) {
    val resolvedVariant = variant ?: if (primaryStyle) {
        PillButtonVariant.YELLOW_SOLID
    } else {
        PillButtonVariant.NEUTRAL_SUBTLE
    }

    val shape = CircleShape
    val interactionSource = remember { MutableInteractionSource() }

    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> SurfaceCard
            resolvedVariant == PillButtonVariant.YELLOW_SOLID -> YellowAccent
            resolvedVariant == PillButtonVariant.YELLOW_OUTLINE -> YellowTint
            resolvedVariant == PillButtonVariant.NEUTRAL_ACTIVE -> SurfaceRaised
            else -> SurfaceCard
        },
        animationSpec = tween(160, easing = StandardEaseOut),
        label = "pill_btn_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> InkMuted
            resolvedVariant == PillButtonVariant.YELLOW_SOLID -> OnYellowInk
            resolvedVariant == PillButtonVariant.YELLOW_OUTLINE -> YellowAccent
            resolvedVariant == PillButtonVariant.NEUTRAL_ACTIVE -> InkPrimary
            else -> InkSecondary
        },
        animationSpec = tween(160, easing = StandardEaseOut),
        label = "pill_btn_fg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> Hairline
            resolvedVariant == PillButtonVariant.YELLOW_SOLID -> Color.Transparent
            resolvedVariant == PillButtonVariant.YELLOW_OUTLINE -> YellowBorder
            resolvedVariant == PillButtonVariant.NEUTRAL_ACTIVE -> HairlineStrong
            else -> Hairline
        },
        animationSpec = tween(160, easing = StandardEaseOut),
        label = "pill_btn_border"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(width = 1.dp, color = borderColor, shape = shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(
                    color = if (resolvedVariant == PillButtonVariant.YELLOW_SOLID) OnYellowInk else InkPrimary
                ),
                onClick = onClick
            )
            .alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = contentColor,
                    fontWeight = if (resolvedVariant == PillButtonVariant.YELLOW_SOLID) {
                        FontWeight.Bold
                    } else {
                        FontWeight.SemiBold
                    }
                )
            )
        }
    }
}

/**
 * Sangeet obsidian control tile with 14dp radius, crisp hairline, and Electric Yellow active state.
 */
@Composable
fun QuickActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val bgColor by animateColorAsState(
        targetValue = if (active) YellowTint else SurfaceCard,
        animationSpec = tween(160, easing = StandardEaseOut),
        label = "tile_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) YellowBorder else Hairline,
        animationSpec = tween(160, easing = StandardEaseOut),
        label = "tile_border"
    )
    val iconColor by animateColorAsState(
        targetValue = if (active) YellowAccent else InkSecondary,
        animationSpec = tween(160, easing = StandardEaseOut),
        label = "tile_icon"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(shape)
                .background(bgColor)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (active) InkPrimary else InkSecondary,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

/**
 * Sangeet circular orb top header button (.dhun-glass-orb style).
 */
@Composable
fun TopIconButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (active) YellowTint else SurfaceCard)
            .border(
                width = 1.dp,
                color = if (active) YellowBorder else HairlineStrong,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) YellowAccent else InkPrimary,
            modifier = Modifier.size(19.dp)
        )
    }
}

/**
 * Official PaisaBol studio obsidian + electric-yellow silk icon badge.
 */
@Composable
fun PaisaBolMark(
    modifier: Modifier = Modifier,
    sizeDp: Int = 28,
    accentActive: Boolean = true
) {
    val corner = (sizeDp * 0.28f).dp
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(shape)
            .border(
                width = 1.dp,
                color = if (accentActive) YellowBorder else HairlineStrong,
                shape = shape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_paisabol_logo),
            contentDescription = "PaisaBol logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
    }
}
