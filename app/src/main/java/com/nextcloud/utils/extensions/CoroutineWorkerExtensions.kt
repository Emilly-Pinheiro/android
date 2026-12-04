/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.utils.extensions

import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import com.owncloud.android.lib.common.utils.Log_OC

suspend fun CoroutineWorker.trySetForeground(foregroundInfo: ForegroundInfo, tag: String) {
    try {
        setForeground(foregroundInfo)
    } catch (e: Exception) {
        Log_OC.w(tag, "Could not set foreground service: ${e.message}")
    }
}
