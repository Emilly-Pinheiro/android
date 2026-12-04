/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.ui.actions

import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes

interface BottomSheetAction {
    @get:IdRes
    val id: Int

    @get:StringRes
    val titleRes: Int

    @get:DrawableRes
    val iconRes: Int?
}
