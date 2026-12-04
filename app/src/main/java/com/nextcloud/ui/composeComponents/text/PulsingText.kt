/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.ui.composeComponents.text

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

private const val MIN_PULSE_ALPHA = 0.3f
private const val MAX_PULSE_ALPHA = 1f
private const val DEFAULT_PULSE_DURATION_MS = 900

@Composable
fun PulsingText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    durationMillis: Int = DEFAULT_PULSE_DURATION_MS,
    easing: Easing = FastOutSlowInEasing,
    label: String = "pulsing_text"
) {
    val transition = rememberInfiniteTransition(label = label)
    val alpha by transition.animateFloat(
        initialValue = MIN_PULSE_ALPHA,
        targetValue = MAX_PULSE_ALPHA,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = easing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "${label}_alpha"
    )

    Text(
        text = text,
        style = style,
        color = color.copy(alpha = alpha),
        modifier = modifier
    )
}
