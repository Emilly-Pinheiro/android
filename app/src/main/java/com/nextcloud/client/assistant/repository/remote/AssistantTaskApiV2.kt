/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.client.assistant.repository.remote

import com.nextcloud.common.NextcloudClient
import com.nextcloud.utils.extensions.executeOrNull
import com.owncloud.android.lib.common.operations.RemoteOperationResult
import com.owncloud.android.lib.resources.assistant.v2.CreateTaskRemoteOperationV2
import com.owncloud.android.lib.resources.assistant.v2.DeleteTaskRemoteOperationV2
import com.owncloud.android.lib.resources.assistant.v2.GetTaskListRemoteOperationV2
import com.owncloud.android.lib.resources.assistant.v2.GetTaskTypesRemoteOperationV2
import com.owncloud.android.lib.resources.assistant.v2.model.Task
import com.owncloud.android.lib.resources.assistant.v2.model.TaskTypeData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AssistantTaskApiV2 : AssistantTaskApi {

    companion object {
        private const val APP_ID_ASSISTANT = "assistant"
    }

    override suspend fun fetchTaskTypes(client: NextcloudClient): List<TaskTypeData>? =
        GetTaskTypesRemoteOperationV2().executeOrNull(client)

    override suspend fun createTask(
        client: NextcloudClient,
        input: String,
        taskType: TaskTypeData
    ): RemoteOperationResult<Void> = withContext(Dispatchers.IO) {
        CreateTaskRemoteOperationV2(input, taskType).execute(client)
    }

    override suspend fun getTaskList(client: NextcloudClient, taskType: String): List<Task>? =
        GetTaskListRemoteOperationV2(taskType)
            .executeOrNull(client)
            ?.tasks
            ?.filter { it.appId == APP_ID_ASSISTANT }

    override suspend fun deleteTask(client: NextcloudClient, id: Long): RemoteOperationResult<Void> =
        withContext(Dispatchers.IO) {
            DeleteTaskRemoteOperationV2(id).execute(client)
        }
}
