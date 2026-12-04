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
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode
import com.owncloud.android.lib.resources.assistant.v1.CreateTaskRemoteOperationV1
import com.owncloud.android.lib.resources.assistant.v1.DeleteTaskRemoteOperationV1
import com.owncloud.android.lib.resources.assistant.v1.GetTaskListRemoteOperationV1
import com.owncloud.android.lib.resources.assistant.v1.GetTaskTypesRemoteOperationV1
import com.owncloud.android.lib.resources.assistant.v1.model.toV2
import com.owncloud.android.lib.resources.assistant.v2.model.Task
import com.owncloud.android.lib.resources.assistant.v2.model.TaskTypeData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AssistantTaskApiV1 : AssistantTaskApi {

    companion object {
        private const val APP_ID_ASSISTANT = "assistant"
    }

    override suspend fun fetchTaskTypes(client: NextcloudClient): List<TaskTypeData>? =
        GetTaskTypesRemoteOperationV1().executeOrNull(client)?.toV2()

    override suspend fun createTask(
        client: NextcloudClient,
        input: String,
        taskType: TaskTypeData
    ): RemoteOperationResult<Void> = withContext(Dispatchers.IO) {
        val taskTypeId = taskType.id
        if (taskTypeId.isNullOrEmpty()) {
            RemoteOperationResult(ResultCode.CANCELLED)
        } else {
            CreateTaskRemoteOperationV1(input, taskTypeId).execute(client)
        }
    }

    override suspend fun getTaskList(client: NextcloudClient, taskType: String): List<Task>? =
        GetTaskListRemoteOperationV1(APP_ID_ASSISTANT)
            .executeOrNull(client)
            ?.toV2()
            ?.tasks
            ?.filter { it.type == taskType }

    override suspend fun deleteTask(client: NextcloudClient, id: Long): RemoteOperationResult<Void> =
        withContext(Dispatchers.IO) {
            DeleteTaskRemoteOperationV1(id).execute(client)
        }
}
