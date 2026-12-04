/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2025 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.client.assistant.repository.remote

import com.nextcloud.client.assistant.model.GenerationCheckResult
import com.nextcloud.common.NextcloudClient
import com.nextcloud.utils.AppConstants
import com.nextcloud.utils.extensions.executeOrNull
import com.owncloud.android.lib.common.operations.RemoteOperationResult
import com.owncloud.android.lib.resources.assistant.chat.CheckGenerationRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.CheckSessionRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.CreateConversationRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.CreateMessageRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.GenerateSessionRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.GetMessagesRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.model.ChatMessage
import com.owncloud.android.lib.resources.assistant.chat.model.ChatMessageRequest
import com.owncloud.android.lib.resources.assistant.chat.model.CreateConversation
import com.owncloud.android.lib.resources.assistant.chat.model.Session
import com.owncloud.android.lib.resources.assistant.chat.model.SessionTask
import com.owncloud.android.lib.resources.assistant.v2.CreateTranslationTaskRemoteOperation
import com.owncloud.android.lib.resources.assistant.v2.model.Task
import com.owncloud.android.lib.resources.assistant.v2.model.TaskTypeData
import com.owncloud.android.lib.resources.assistant.v2.model.TranslationRequest
import com.owncloud.android.lib.resources.status.NextcloudVersion
import com.owncloud.android.lib.resources.status.OCCapability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection

class AssistantRemoteRepositoryImpl(private val client: NextcloudClient, capability: OCCapability) :
    AssistantRemoteRepository {

    companion object {
        private val GENERATION_FAILED_HTTP_CODES =
            setOf(HttpURLConnection.HTTP_BAD_REQUEST, HttpURLConnection.HTTP_NOT_FOUND)
    }

    private val taskApi: AssistantTaskApi =
        if (capability.version.isNewerOrEqual(NextcloudVersion.nextcloud_30)) {
            AssistantTaskApiV2()
        } else {
            AssistantTaskApiV1()
        }

    override suspend fun fetchTaskTypes(): List<TaskTypeData>? = taskApi.fetchTaskTypes(client)

    override suspend fun createTask(input: String, taskType: TaskTypeData): RemoteOperationResult<Void> =
        taskApi.createTask(client, input, taskType)

    override suspend fun getTaskList(taskType: String): List<Task>? = taskApi.getTaskList(client, taskType)

    override suspend fun deleteTask(id: Long): RemoteOperationResult<Void> = taskApi.deleteTask(client, id)

    override suspend fun fetchChatMessages(id: Long): List<ChatMessage>? =
        GetMessagesRemoteOperation(id.toString()).executeOrNull(client)

    override suspend fun sendChatMessage(request: ChatMessageRequest): ChatMessage? =
        CreateMessageRemoteOperation(request).executeOrNull(client)

    override suspend fun createConversation(title: String): CreateConversation? {
        val timestamp = System.currentTimeMillis().div(AppConstants.MILLIS_PER_SECOND)
        return CreateConversationRemoteOperation(title, timestamp).executeOrNull(client)
    }

    override suspend fun checkSession(sessionId: String): Session? =
        CheckSessionRemoteOperation(sessionId).executeOrNull(client)

    override suspend fun generateSession(sessionId: String): SessionTask? =
        GenerateSessionRemoteOperation(sessionId).executeOrNull(client)

    override suspend fun checkGeneration(taskId: String, sessionId: String): GenerationCheckResult =
        withContext(Dispatchers.IO) {
            val result = CheckGenerationRemoteOperation(taskId, sessionId).execute(client)
            when {
                result.isSuccess -> result.resultData?.let { GenerationCheckResult.Completed(it) }
                    ?: GenerationCheckResult.Pending

                result.httpCode in GENERATION_FAILED_HTTP_CODES -> GenerationCheckResult.Failed

                else -> GenerationCheckResult.Pending
            }
        }

    override suspend fun translate(input: TranslationRequest, taskType: TaskTypeData): RemoteOperationResult<Void> =
        withContext(Dispatchers.IO) {
            CreateTranslationTaskRemoteOperation(input, taskType).execute(client)
        }
}
