/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package com.owncloud.android.ui.dialog.extensions

import android.app.Dialog
import android.content.DialogInterface
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import com.google.android.material.button.MaterialButton
import com.owncloud.android.utils.theme.ViewThemeUtils

fun Dialog?.themeButtons(util: ViewThemeUtils?, themeNeutral: Boolean = true) {
    val material = util?.material ?: return

    getMaterialButton(DialogInterface.BUTTON_POSITIVE)?.let {
        material.colorMaterialButtonPrimaryTonal(it)
    }
    getMaterialButton(DialogInterface.BUTTON_NEGATIVE)?.let {
        material.colorMaterialButtonPrimaryBorderless(it)
    }
    if (themeNeutral) {
        getMaterialButton(DialogInterface.BUTTON_NEUTRAL)?.let {
            material.colorMaterialButtonPrimaryBorderless(it)
        }
    }
}

fun Dialog?.positiveMaterialButton(): MaterialButton? = getMaterialButton(DialogInterface.BUTTON_POSITIVE)

private fun Dialog?.getMaterialButton(whichButton: Int): MaterialButton? {
    val button: Button? = when (this) {
        is AlertDialog -> getButton(whichButton)
        is android.app.AlertDialog -> getButton(whichButton)
        else -> null
    }
    return button as? MaterialButton
}
