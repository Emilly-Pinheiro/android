/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.client.assistant.repository.remote

import com.nextcloud.common.NextcloudClient
import com.owncloud.android.lib.common.operations.RemoteOperationResult
import com.owncloud.android.lib.resources.assistant.v2.model.Task
import com.owncloud.android.lib.resources.assistant.v2.model.TaskTypeData

internal interface AssistantTaskApi {
    suspend fun fetchTaskTypes(client: NextcloudClient): List<TaskTypeData>?

    suspend fun createTask(
        client: NextcloudClient,
        input: String,
        taskType: TaskTypeData
    ): RemoteOperationResult<Void>

    suspend fun getTaskList(client: NextcloudClient, taskType: String): List<Task>?

    suspend fun deleteTask(client: NextcloudClient, id: Long): RemoteOperationResult<Void>
}
