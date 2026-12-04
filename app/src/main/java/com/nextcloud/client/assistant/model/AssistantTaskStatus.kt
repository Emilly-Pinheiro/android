/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.client.assistant.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.owncloud.android.R
import com.owncloud.android.lib.resources.status.NextcloudVersion
import com.owncloud.android.lib.resources.status.OCCapability

enum class AssistantTaskStatus(
    val v1Code: String,
    val v2Code: String,
    @DrawableRes val iconRes: Int,
    @StringRes val descriptionRes: Int
) {
    UNKNOWN("0", "STATUS_UNKNOWN", R.drawable.ic_unknown, R.string.assistant_task_status_unknown),
    SCHEDULED("1", "STATUS_SCHEDULED", R.drawable.ic_clock, R.string.assistant_task_status_scheduled),
    RUNNING("2", "STATUS_RUNNING", R.drawable.ic_modification_desc, R.string.assistant_task_status_running),
    SUCCESSFUL("3", "STATUS_SUCCESSFUL", R.drawable.ic_check_circle_outline, R.string.assistant_task_status_successful),
    FAILED("4", "STATUS_FAILED", R.drawable.image_fail, R.string.assistant_task_status_failed);

    companion object {
        fun from(status: String?, capability: OCCapability): AssistantTaskStatus {
            val useV2 = capability.version.isNewerOrEqual(NextcloudVersion.nextcloud_30)
            return entries.firstOrNull { entry ->
                val expectedCode = if (useV2) entry.v2Code else entry.v1Code
                expectedCode == status
            } ?: UNKNOWN
        }
    }
}
