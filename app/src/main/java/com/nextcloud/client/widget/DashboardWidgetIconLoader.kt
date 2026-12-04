/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.client.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import com.nextcloud.client.account.User
import com.nextcloud.utils.GlideHelper
import com.owncloud.android.R
import com.owncloud.android.lib.common.OwnCloudClientManagerFactory
import javax.inject.Inject

@Suppress("DEPRECATION")
class DashboardWidgetIconLoader @Inject constructor(
    private val context: Context
) {
    fun loadBitmap(user: User, iconUrl: String): Bitmap? {
        val client = OwnCloudClientManagerFactory.getDefaultSingleton()
            .getNextcloudClientFor(user.toOwnCloudAccount(), context)
        val iconSize = context.resources.getDimensionPixelSize(R.dimen.dashboard_widget_icon_size)
        return GlideHelper.getDrawable(context, client, iconUrl, iconSize)?.toBitmap()
    }
}
