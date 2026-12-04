/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2024 TSI-mc <surinder.kumar@t-systems.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.ui.trashbinFileActions

import androidx.core.os.bundleOf
import androidx.core.view.isEmpty
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.nextcloud.client.di.ViewModelFactory
import com.nextcloud.ui.actions.BaseActionsBottomSheet
import com.nextcloud.utils.extensions.toOCFile
import com.nextcloud.utils.thumbnail.ThumbnailArguments
import com.nextcloud.utils.thumbnail.ThumbnailGenerator
import com.owncloud.android.R
import com.owncloud.android.lib.resources.trashbin.model.TrashbinFile
import javax.inject.Inject

class TrashbinFileActionsBottomSheet : BaseActionsBottomSheet() {

    @Inject
    lateinit var vmFactory: ViewModelFactory

    @Inject
    lateinit var thumbnailGenerator: ThumbnailGenerator

    private lateinit var viewModel: TrashbinFileActionsViewModel

    override fun onInitializeContent() {
        viewModel = ViewModelProvider(this, vmFactory)[TrashbinFileActionsViewModel::class.java]

        viewModel.uiState.observe(viewLifecycleOwner, this::handleState)

        viewModel.clickActionId.observe(viewLifecycleOwner) { id ->
            dispatchActionClick(id)
        }

        viewModel.load(requireArguments())
    }

    private fun handleState(state: TrashbinFileActionsViewModel.UiState) {
        updateLoadingVisibility(state is TrashbinFileActionsViewModel.UiState.Loading)
        when (state) {
            is TrashbinFileActionsViewModel.UiState.LoadedForSingleFile -> {
                loadFileThumbnail(state.titleFile)
                displayActions(state.actions)
                displayTitle(state.titleFile)
            }

            is TrashbinFileActionsViewModel.UiState.LoadedForMultipleFiles -> {
                setMultipleFilesThumbnail()
                displayActions(state.actions)
                displayTitle(state.fileCount)
            }

            TrashbinFileActionsViewModel.UiState.Loading -> Unit

            TrashbinFileActionsViewModel.UiState.Error -> showActionErrorAndDismiss()
        }
    }

    private fun loadFileThumbnail(titleFile: TrashbinFile?) {
        titleFile?.let {
            thumbnailGenerator.setThumbnail(
                it.toOCFile(),
                binding.thumbnailLayout.thumbnail,
                ThumbnailArguments.withShimmer(binding.thumbnailLayout.thumbnailShimmer)
            )
        }
    }

    private fun displayActions(actions: List<TrashbinFileAction>) {
        if (binding.fileActionsList.isEmpty()) {
            actions.forEach { action ->
                val view = inflateActionItemView(action) { viewModel.onClick(action) }
                binding.fileActionsList.addView(view)
            }
        }
    }

    private fun displayTitle(titleFile: TrashbinFile?) {
        titleFile?.fileName?.let {
            binding.title.text = it
        } ?: { binding.title.isVisible = false }
    }

    private fun displayTitle(fileCount: Int) {
        binding.title.text = resources.getQuantityString(R.plurals.trashbin_list__footer__file, fileCount, fileCount)
    }

    companion object {
        @JvmStatic
        fun newInstance(numberOfAllFiles: Int, files: Collection<TrashbinFile>): TrashbinFileActionsBottomSheet =
            TrashbinFileActionsBottomSheet().apply {
                val argsBundle = bundleOf(
                    TrashbinFileActionsViewModel.ARG_ALL_FILES_COUNT to numberOfAllFiles,
                    TrashbinFileActionsViewModel.ARG_FILES to ArrayList<TrashbinFile>(files)
                )
                arguments = argsBundle
            }
    }
}
