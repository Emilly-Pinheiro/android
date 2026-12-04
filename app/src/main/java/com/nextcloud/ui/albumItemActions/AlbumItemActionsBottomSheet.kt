/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2025 TSI-mc <surinder.kumar@t-systems.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package com.nextcloud.ui.albumItemActions

import android.os.Bundle
import android.view.View
import androidx.core.view.isEmpty
import com.nextcloud.ui.actions.BaseActionsBottomSheet

class AlbumItemActionsBottomSheet : BaseActionsBottomSheet() {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.bottomSheetHeader.visibility = View.GONE
        binding.bottomSheetLoading.visibility = View.GONE
        displayActions()
    }

    private fun displayActions() {
        if (binding.fileActionsList.isEmpty()) {
            AlbumItemAction.SORTED_VALUES.forEach { action ->
                val view = inflateActionItemView(action) { dispatchActionClick(action.id) }
                binding.fileActionsList.addView(view)
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(): AlbumItemActionsBottomSheet = AlbumItemActionsBottomSheet()
    }
}
