package com.example.ui.components

import android.view.KeyEvent as NativeKeyEvent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.CardThemeStyle
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkCardBg
import com.example.ui.theme.DarkCardFocusedBg
import com.example.ui.theme.GlassBorderFocused
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassTintFocused
import com.example.ui.theme.GlassTintLight

fun Modifier.tvSelectKeyHandler(onSelect: () -> Unit): Modifier =
    onKeyEvent { event ->
        if (event.type == KeyEventType.KeyUp) {
            when (event.key.nativeKeyCode) {
                NativeKeyEvent.KEYCODE_DPAD_CENTER,
                NativeKeyEvent.KEYCODE_ENTER,
                NativeKeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    onSelect()
                    true
                }
                else -> false
            }
        } else {
            false
        }
    }

@Composable
fun TvGlassCard(
    onClick: () -> Unit,
    cardThemeStyle: CardThemeStyle,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    focusedScale: Float = 1.06f,
    accentGlowColor: Color = Color.White,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onFocusStateChanged: (Boolean) -> Unit = {},
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tvCardScale"
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 2.2.dp else 1.dp,
        label = "tvCardBorderWidth"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> GlassBorderFocused
            cardThemeStyle == CardThemeStyle.GLASS -> GlassBorderSubtle
            else -> DarkBorderSubtle
        },
        label = "tvCardBorderColor"
    )

    val containerBg by animateColorAsState(
        targetValue = when (cardThemeStyle) {
            CardThemeStyle.GLASS -> if (isFocused) GlassTintFocused else GlassTintLight
            CardThemeStyle.DARK -> if (isFocused) DarkCardFocusedBg else DarkCardBg
        },
        label = "tvCardBg"
    )

    val elevation by animateDpAsState(
        targetValue = if (isFocused) 18.dp else 2.dp,
        label = "tvCardElevation"
    )

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (isFocused) Color.White else Color.Black,
                spotColor = if (isFocused) accentGlowColor.copy(alpha = 0.65f) else Color.Black
            )
            .clip(shape)
            .onFocusChanged { state ->
                val focused = state.isFocused
                if (isFocused != focused) {
                    isFocused = focused
                    onFocusStateChanged(focused)
                }
            }
            .tvSelectKeyHandler(onClick)
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        val specularBrush = if (cardThemeStyle == CardThemeStyle.GLASS) {
            Brush.verticalGradient(
                colors = listOf(
                    containerBg.copy(alpha = (containerBg.alpha + 0.12f).coerceAtMost(0.45f)),
                    containerBg
                )
            )
        } else {
            Brush.verticalGradient(colors = listOf(containerBg, containerBg))
        }

        Box(
            modifier = Modifier
                .background(specularBrush)
                .then(
                    if (isFocused) {
                        Modifier.border(
                            width = 0.5.dp,
                            color = Color.White.copy(alpha = 0.45f),
                            shape = shape
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(contentPadding)
        ) {
            content(isFocused)
        }
    }
}

@Composable
fun TvStatusPill(
    onClick: () -> Unit,
    cardThemeStyle: CardThemeStyle,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 14.dp,
    verticalPadding: Dp = 8.dp,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit,
) {
    TvGlassCard(
        onClick = onClick,
        cardThemeStyle = cardThemeStyle,
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        focusedScale = 1.07f,
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = verticalPadding),
        content = content
    )
}
