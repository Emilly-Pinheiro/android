/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.ui.adapter

interface SelectableListAdapter<T> {
    fun getCheckedItems(): Set<T>
    fun setCheckedItem(files: Set<T>?)
    fun clearCheckedItems()
    fun setMultiSelect(isMultiSelect: Boolean)
    fun notifyItemChanged(item: T)
    fun getFilesCount(): Int
}
