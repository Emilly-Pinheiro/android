/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.client.utils

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CoroutinePoller(
    private val scope: CoroutineScope,
    private val intervalMs: Long,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private var pollingJob: Job? = null

    fun start(onStopped: (() -> Unit)? = null, poll: suspend () -> Unit) {
        stop()
        pollingJob = scope.launch(dispatcher) {
            try {
                while (isActive) {
                    delay(intervalMs)
                    poll()
                }
            } finally {
                onStopped?.invoke()
            }
        }
    }

    fun stop() {
        pollingJob?.cancel()
        pollingJob = null
    }
}
