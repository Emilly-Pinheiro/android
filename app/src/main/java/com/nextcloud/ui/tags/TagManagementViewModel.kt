/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2025 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */
package com.nextcloud.ui.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nextcloud.repository.ClientRepository
import com.nextcloud.ui.tags.model.TagUiState
import com.owncloud.android.R
import com.owncloud.android.lib.resources.tags.CreateTagRemoteOperation
import com.owncloud.android.lib.resources.tags.DeleteTagRemoteOperation
import com.owncloud.android.lib.resources.tags.GetTagsRemoteOperation
import com.owncloud.android.lib.resources.tags.PutTagRemoteOperation
import com.owncloud.android.lib.resources.tags.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class TagManagementViewModel @Inject constructor(
    private val clientRepository: ClientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<TagUiState>(TagUiState.Loading)
    val uiState: StateFlow<TagUiState> = _uiState

    private var fileId: Long = -1

    fun load(fileId: Long, currentTags: List<Tag>) {
        this.fileId = fileId
        val assignedTagNames = currentTags.map { it.name }.toSet()

        viewModelScope.launch(Dispatchers.IO) {
            val client = clientRepository.getOwncloudClient()
            if (client == null) {
                _uiState.update { TagUiState.Error(R.string.failed_to_load_tags) }
                return@launch
            }

            val result = GetTagsRemoteOperation().execute(client)
            if (result.isSuccess) {
                val assignedIds = result.resultData
                    .filter { it.name in assignedTagNames }
                    .map { it.id }
                    .toSet()

                _uiState.update {
                    TagUiState.Loaded(
                        allTags = result.resultData,
                        assignedTagIds = assignedIds
                    )
                }
            } else {
                _uiState.update { TagUiState.Error(R.string.failed_to_load_tags) }
            }
        }
    }

    fun assignTag(tag: Tag) {
        viewModelScope.launch(Dispatchers.IO) {
            val client = clientRepository.getNextcloudClient() ?: return@launch
            val result = PutTagRemoteOperation(tag.id, fileId).execute(client)

            if (result.isSuccess) {
                _uiState.update { state ->
                    if (state is TagUiState.Loaded) {
                        state.copy(assignedTagIds = state.assignedTagIds + tag.id)
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun unassignTag(tag: Tag) {
        viewModelScope.launch(Dispatchers.IO) {
            val client = clientRepository.getNextcloudClient() ?: return@launch
            val result = DeleteTagRemoteOperation(tag.id, fileId).execute(client)

            if (result.isSuccess) {
                _uiState.update { state ->
                    if (state is TagUiState.Loaded) {
                        state.copy(assignedTagIds = state.assignedTagIds - tag.id)
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun createAndAssignTag(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextcloudClient = clientRepository.getNextcloudClient() ?: return@launch
            val createResult = CreateTagRemoteOperation(name).execute(nextcloudClient)
            if (!createResult.isSuccess) {
                return@launch
            }

            val ownCloudClient = clientRepository.getOwncloudClient() ?: return@launch
            val tagsResult = GetTagsRemoteOperation().execute(ownCloudClient)
            if (!tagsResult.isSuccess) {
                return@launch
            }

            val allTags = tagsResult.resultData
            val newTag = allTags.find { it.name == name } ?: return@launch

            PutTagRemoteOperation(newTag.id, fileId).execute(nextcloudClient)

            _uiState.update { state ->
                if (state is TagUiState.Loaded) {
                    state.copy(
                        allTags = allTags,
                        assignedTagIds = state.assignedTagIds + newTag.id
                    )
                } else {
                    TagUiState.Loaded(
                        allTags = allTags,
                        assignedTagIds = setOf(newTag.id)
                    )
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { state ->
            if (state is TagUiState.Loaded) {
                state.copy(query = query)
            } else {
                state
            }
        }
    }

    fun getAssignedTags(): List<Tag> {
        val state = _uiState.value
        if (state is TagUiState.Loaded) {
            return state.allTags.filter { it.id in state.assignedTagIds }
        }
        return emptyList()
    }
}
