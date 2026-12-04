/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.ui.fragment

import android.app.Activity
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AbsListView
import androidx.core.content.ContextCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.nextcloud.client.systembars.SystemBarBackgroundCallbacks
import com.owncloud.android.R
import com.owncloud.android.ui.adapter.SelectableListAdapter
import com.owncloud.android.utils.theme.ViewThemeUtils

abstract class SelectionMultiChoiceModeListener<T> :
    AbsListView.MultiChoiceModeListener,
    DrawerLayout.DrawerListener {

    var activeActionMode: ActionMode? = null
        private set

    val isActionModeActive: Boolean
        get() = activeActionMode != null

    protected var isSelectionUntouched: Boolean = false
    protected var closedByDrawer: Boolean = false
    protected val selectionClosedByDrawer: MutableSet<T> = HashSet()

    protected abstract val viewThemeUtils: ViewThemeUtils

    protected abstract fun getHostActivity(): Activity?

    protected abstract fun getSelectableAdapter(): SelectableListAdapter<T>?

    protected open fun getDrawerRestoreAdapter(): SelectableListAdapter<T>? = getSelectableAdapter()

    protected open fun getDrawerSaveAdapter(): SelectableListAdapter<T>? = getSelectableAdapter()

    protected abstract fun onOpenActionsMenu(totalCount: Int, checkedItems: Set<T>)

    protected open fun onActionModeCreated(mode: ActionMode?, menu: Menu, placeholderItem: MenuItem) = Unit

    protected open fun onSelectionCountPrepared(checkedCount: Int) = Unit

    protected open fun onCustomActionItemClicked(item: MenuItem, checkedItems: Set<T>): Boolean = false

    protected open fun onActionModeDestroyed() = Unit

    protected open fun onExitSelectionMode() {
        exitSelectionMode()
    }

    override fun onDrawerSlide(drawerView: View, slideOffset: Float) = Unit

    override fun onDrawerOpened(drawerView: View) = Unit

    override fun onDrawerClosed(drawerView: View) {
        if (!closedByDrawer || selectionClosedByDrawer.isEmpty()) {
            return
        }

        getHostActivity()?.startActionMode(this)
        getDrawerRestoreAdapter()?.setCheckedItem(selectionClosedByDrawer)
        activeActionMode?.invalidate()
        selectionClosedByDrawer.clear()
    }

    override fun onDrawerStateChanged(newState: Int) {
        val actionMode = activeActionMode
        if (newState != DrawerLayout.STATE_DRAGGING || actionMode == null) {
            return
        }

        getDrawerSaveAdapter()?.let { selectionClosedByDrawer.addAll(it.getCheckedItems()) }
        actionMode.finish()
        closedByDrawer = true
    }

    override fun onItemCheckedStateChanged(mode: ActionMode?, position: Int, id: Long, checked: Boolean) = Unit

    override fun onCreateActionMode(mode: ActionMode?, menu: Menu): Boolean {
        activeActionMode = mode
        isSelectionUntouched = true

        val activity = getHostActivity()
        activity?.menuInflater?.inflate(R.menu.custom_menu_placeholder, menu)
        val placeholderItem = menu.findItem(R.id.custom_menu_placeholder_item)
        if (activity != null && placeholderItem != null) {
            tintPlaceholderIcon(activity, placeholderItem)
        }

        mode?.invalidate()

        if (activity != null) {
            val statusBarColor = ContextCompat.getColor(activity, R.color.action_mode_background)
            viewThemeUtils.platform.colorStatusBar(activity, statusBarColor)
            SystemBarBackgroundCallbacks.colorStatusBar(activity, statusBarColor)
        }

        if (placeholderItem != null) {
            onActionModeCreated(mode, menu, placeholderItem)
        }

        getSelectableAdapter()?.setMultiSelect(true)
        return true
    }

    override fun onPrepareActionMode(mode: ActionMode?, menu: Menu?): Boolean {
        val checkedCount = getSelectableAdapter()?.getCheckedItems()?.size ?: 0
        val title = getHostActivity()?.resources?.getQuantityString(
            R.plurals.items_selected_count,
            checkedCount,
            checkedCount
        )
        (mode ?: activeActionMode)?.title = title

        if (checkedCount == 0 && !isSelectionUntouched) {
            onExitSelectionMode()
        }

        onSelectionCountPrepared(checkedCount)
        return true
    }

    override fun onActionItemClicked(mode: ActionMode?, item: MenuItem): Boolean {
        val adapter = getSelectableAdapter() ?: return false
        val checkedItems = adapter.getCheckedItems()

        if (item.itemId == R.id.custom_menu_placeholder_item) {
            onOpenActionsMenu(adapter.getFilesCount(), checkedItems)
            return true
        }

        return onCustomActionItemClicked(item, checkedItems) || true
    }

    override fun onDestroyActionMode(mode: ActionMode?) {
        activeActionMode = null

        getHostActivity()?.let { activity ->
            viewThemeUtils.platform.resetStatusBar(activity)
            SystemBarBackgroundCallbacks.apply(activity, viewThemeUtils)
        }

        getSelectableAdapter()?.run {
            setMultiSelect(false)
            clearCheckedItems()
        }

        onActionModeDestroyed()
    }

    fun exitSelectionMode() {
        activeActionMode?.finish()
    }

    fun updateSelectionForItem(item: T) {
        isSelectionUntouched = false
        activeActionMode?.let {
            it.invalidate()
            getSelectableAdapter()?.notifyItemChanged(item)
        }
    }

    fun invalidateActionMode() {
        activeActionMode?.invalidate()
    }

    private fun tintPlaceholderIcon(activity: Activity, placeholderItem: MenuItem) {
        val icon = placeholderItem.icon ?: return
        val white = ContextCompat.getColor(activity, R.color.white)
        placeholderItem.icon = viewThemeUtils.platform.colorDrawable(icon, white)
    }
}
