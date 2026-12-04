/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.ui.fragment

import android.app.Activity
import android.os.Bundle
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import com.owncloud.android.R
import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.lib.common.utils.Log_OC
import com.owncloud.android.ui.activity.AlbumsPickerActivity
import com.owncloud.android.ui.adapter.SelectableListAdapter
import com.owncloud.android.ui.adapter.filelist.FileListAdapter
import com.owncloud.android.utils.theme.ViewThemeUtils

internal class OCFileListMultiChoiceModeListener(private val fragment: OCFileListFragment) :
    SelectionMultiChoiceModeListener<OCFile>() {

    override val viewThemeUtils: ViewThemeUtils
        get() = fragment.viewThemeUtils

    fun onSelectionChanged(file: OCFile) {
        updateSelectionForItem(file)
    }

    fun saveState(outState: Bundle) {
        outState.putBoolean(KEY_CLOSED_BY_DRAWER, closedByDrawer)
    }

    fun restoreState(savedState: Bundle) {
        closedByDrawer = savedState.getBoolean(KEY_CLOSED_BY_DRAWER, closedByDrawer)
    }

    override fun getHostActivity(): Activity? = fragment.activity

    override fun getSelectableAdapter(): SelectableListAdapter<OCFile>? = fragment.commonAdapter

    override fun getDrawerRestoreAdapter(): SelectableListAdapter<OCFile>? = fragment.adapter

    override fun getDrawerSaveAdapter(): SelectableListAdapter<OCFile>? =
        fragment.recyclerView?.adapter as? FileListAdapter

    override fun onActionModeCreated(mode: ActionMode?, menu: Menu, placeholderItem: MenuItem) {
        Log_OC.d(TAG, "Selection mode started")
        fragment.setFabState(FabState.HIDDEN)

        if (fragment is GalleryFragment && fragment.activity is AlbumsPickerActivity) {
            placeholderItem.isVisible = false
            menu.findItem(R.id.add_to_album).isVisible = true
        }
    }

    override fun onSelectionCountPrepared(checkedCount: Int) {
        OCFileListFragment.isMultipleFileSelectedForCopyOrMove = checkedCount > 0
    }

    override fun onExitSelectionMode() {
        fragment.exitSelectionMode()
    }

    override fun onOpenActionsMenu(totalCount: Int, checkedItems: Set<OCFile>) {
        fragment.openActionsMenu(totalCount, checkedItems, false)
    }

    override fun onCustomActionItemClicked(item: MenuItem, checkedItems: Set<OCFile>): Boolean {
        if (item.itemId == R.id.add_to_album) {
            (fragment as? GalleryFragment)?.addImagesToAlbum(checkedItems)
            return true
        }
        return false
    }

    override fun onActionModeDestroyed() {
        Log_OC.d(TAG, "Selection mode finished")
        fragment.updateFabState()
        OCFileListFragment.isMultipleFileSelectedForCopyOrMove = false
    }

    companion object {
        private const val TAG = "OCFileListMultiChoiceModeListener"
        private const val KEY_CLOSED_BY_DRAWER = "KILLED_ACTION_MODE"
    }
}
