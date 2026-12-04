/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.ui.composeComponents.state

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.owncloud.android.R

private val DEFAULT_ICON_SIZE = 32.dp
private val CONTENT_PADDING = 16.dp
private val ELEMENT_SPACING = 8.dp

@Composable
fun EmptyStateContent(
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    @StringRes titleRes: Int? = null,
    @StringRes descriptionRes: Int? = null,
    iconSize: Dp = DEFAULT_ICON_SIZE,
    iconTint: Color = colorResource(R.color.text_color),
    titleColor: Color = colorResource(R.color.text_color),
    descriptionColor: Color = colorResource(R.color.text_color)
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(CONTENT_PADDING),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        iconRes?.let {
            Icon(
                painter = painterResource(id = it),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            if (titleRes != null || descriptionRes != null) {
                Spacer(modifier = Modifier.height(ELEMENT_SPACING))
            }
        }

        titleRes?.let {
            Text(
                text = stringResource(it),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                color = titleColor
            )
            if (descriptionRes != null) {
                Spacer(modifier = Modifier.height(ELEMENT_SPACING))
            }
        }

        descriptionRes?.let {
            Text(
                text = stringResource(it),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = descriptionColor
            )
        }
    }
}
