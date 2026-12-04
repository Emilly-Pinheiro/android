/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-FileCopyrightText: 2026 TSI-mc <surinder.kumar@t-systems.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package com.owncloud.android.ui.fragment.albums

import android.app.Activity
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import androidx.fragment.app.FragmentActivity
import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.ui.adapter.GalleryAdapter
import com.owncloud.android.ui.adapter.SelectableListAdapter
import com.owncloud.android.ui.fragment.SelectionMultiChoiceModeListener
import com.owncloud.android.utils.theme.ViewThemeUtils

/**
 * Handles the album items selection mode and keeps it alive across navigation drawer interactions: the drawer closes
 * the action mode while it is dragged and the selection is restored once it is closed again.
 */
internal class AlbumItemsMultiChoiceModeListener(
    private val activity: FragmentActivity,
    private val adapter: GalleryAdapter?,
    override val viewThemeUtils: ViewThemeUtils,
    private val openActionsMenu: (Int, Set<OCFile>) -> Unit,
    private val onSelectionModeChanged: (isActive: Boolean) -> Unit
) : SelectionMultiChoiceModeListener<OCFile>() {

    override fun getHostActivity(): Activity = activity

    override fun getSelectableAdapter(): SelectableListAdapter<OCFile>? = adapter

    override fun onActionModeCreated(mode: ActionMode?, menu: Menu, placeholderItem: MenuItem) {
        onSelectionModeChanged(true)
    }

    override fun onOpenActionsMenu(totalCount: Int, checkedItems: Set<OCFile>) {
        openActionsMenu(totalCount, checkedItems)
    }

    override fun onActionModeDestroyed() {
        onSelectionModeChanged(false)
    }

    fun updateActionModeFile(file: OCFile) {
        updateSelectionForItem(file)
    }
}
