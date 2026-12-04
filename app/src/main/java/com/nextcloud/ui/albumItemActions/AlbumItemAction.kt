/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2025-2026 TSI-mc <surinder.kumar@t-systems.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package com.nextcloud.ui.albumItemActions

import com.nextcloud.ui.actions.BottomSheetAction
import com.owncloud.android.R

enum class AlbumItemAction(override val id: Int, val titleId: Int, val iconId: Int) : BottomSheetAction {
    UPLOAD_FROM_CAMERA_ROLL(
        R.id.action_upload_from_camera_roll,
        R.string.upload_direct_camera_upload,
        R.drawable.ic_camera
    ),
    SELECT_IMAGES_FROM_ACCOUNT(
        R.id.action_select_images_from_account,
        R.string.album_upload_from_account,
        R.drawable.file_image
    );

    override val titleRes: Int
        get() = titleId

    override val iconRes: Int
        get() = iconId

    companion object {
        @JvmField
        val SORTED_VALUES = listOf(
            UPLOAD_FROM_CAMERA_ROLL,
            SELECT_IMAGES_FROM_ACCOUNT
        )
    }
}
