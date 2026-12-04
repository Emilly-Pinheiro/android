/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2025 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package com.nextcloud.client.assistant.conversation.repository

import com.nextcloud.common.NextcloudClient
import com.nextcloud.utils.extensions.executeOrNull
import com.owncloud.android.lib.resources.assistant.chat.CreateConversationRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.DeleteConversationRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.GetConversationListRemoteOperation
import com.owncloud.android.lib.resources.assistant.chat.model.Conversation
import com.owncloud.android.lib.resources.assistant.chat.model.CreateConversation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConversationRemoteRepositoryImpl(private val client: NextcloudClient) : ConversationRemoteRepository {
    override suspend fun fetchConversationList(): List<Conversation>? =
        GetConversationListRemoteOperation().executeOrNull(client)

    override suspend fun createConversation(title: String?, timestamp: Long): CreateConversation? =
        CreateConversationRemoteOperation(title, timestamp).executeOrNull(client)

    override suspend fun deleteConversation(sessionId: String): Boolean = withContext(Dispatchers.IO) {
        DeleteConversationRemoteOperation(sessionId).execute(client).isSuccess
    }
}
