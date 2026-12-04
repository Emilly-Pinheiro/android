/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2022 Álvaro Brey <alvaro@alvarobrey.com>
 * SPDX-FileCopyrightText: 2017 Sven R. Kunze <srkunze@mail.de>
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */
package com.owncloud.android.utils

import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.lib.resources.trashbin.model.TrashbinFile
import java.io.File
import java.util.Collections

/**
 * Sort order
 */
open class FileSortOrder @JvmOverloads constructor(
    @JvmField var name: String,
    var isAscending: Boolean,
    private val sortType: SortType = SortType.ALPHABET
) {

    val sortMultiplier: Int
        get() = if (isAscending) 1 else -1

    @Suppress("EnumNaming", "EnumEntryName") // already saved in user preferences -.-'
    enum class Type {
        trashBinView,

        @Suppress("ktlint:standard:enum-entry-name-case")
        localFileListView,

        favoritesListView
    }

    enum class SortType {
        SIZE,
        ALPHABET,
        DATE
    }

    companion object {
        const val SORT_A_TO_Z_ID = "sort_a_to_z"
        const val SORT_Z_TO_A_ID = "sort_z_to_a"
        const val SORT_OLD_TO_NEW_ID = "sort_old_to_new"
        const val SORT_NEW_TO_OLD_ID = "sort_new_to_old"
        const val SORT_SMALL_TO_BIG_ID = "sort_small_to_big"
        const val SORT_BIG_TO_SMALL_ID = "sort_big_to_small"

        @JvmField
        val SORT_A_TO_Z: FileSortOrder = FileSortOrderByName(SORT_A_TO_Z_ID, true)

        @JvmField
        val SORT_Z_TO_A: FileSortOrder = FileSortOrderByName(SORT_Z_TO_A_ID, false)

        @JvmField
        val SORT_OLD_TO_NEW: FileSortOrder = FileSortOrderByDate(SORT_OLD_TO_NEW_ID, true)

        @JvmField
        val SORT_NEW_TO_OLD: FileSortOrder = FileSortOrderByDate(SORT_NEW_TO_OLD_ID, false)

        @JvmField
        val SORT_SMALL_TO_BIG: FileSortOrder = FileSortOrderBySize(SORT_SMALL_TO_BIG_ID, true)

        @JvmField
        val SORT_BIG_TO_SMALL: FileSortOrder = FileSortOrderBySize(SORT_BIG_TO_SMALL_ID, false)

        @JvmField
        val sortOrders: Map<String, FileSortOrder> = Collections.unmodifiableMap(
            mapOf(
                SORT_A_TO_Z.name to SORT_A_TO_Z,
                SORT_Z_TO_A.name to SORT_Z_TO_A,
                SORT_OLD_TO_NEW.name to SORT_OLD_TO_NEW,
                SORT_NEW_TO_OLD.name to SORT_NEW_TO_OLD,
                SORT_SMALL_TO_BIG.name to SORT_SMALL_TO_BIG,
                SORT_BIG_TO_SMALL.name to SORT_BIG_TO_SMALL
            )
        )

        /**
         * Sorts list by Favourites.
         *
         * @param files files to sort
         */
        @JvmStatic
        fun sortCloudFilesByFavourite(files: MutableList<OCFile>): MutableList<OCFile> =
            sortByPredicate(files, OCFile::isFavorite)

        /**
         * Sorts list by Folders.
         *
         * @param files files to sort
         */
        @JvmStatic
        fun sortCloudFilesByFolderFirst(files: MutableList<OCFile>): MutableList<OCFile> =
            sortByPredicate(files, OCFile::isFolder)

        private fun <T> sortByPredicate(files: MutableList<T>, isPrioritized: (T) -> Boolean): MutableList<T> {
            files.sortWith { o1, o2 ->
                val p1 = isPrioritized(o1)
                val p2 = isPrioritized(o2)
                when {
                    p1 == p2 -> 0
                    p1 -> -1
                    else -> 1
                }
            }
            return files
        }
    }

    protected open fun cloudFileComparator(): Comparator<OCFile>? = null

    protected fun <T> compareFoldersFirst(
        isFolder: (T) -> Boolean,
        compareFolders: (T, T) -> Int,
        compareFiles: (T, T) -> Int = compareFolders
    ): Comparator<T> = Comparator { o1, o2 ->
        val f1 = isFolder(o1)
        val f2 = isFolder(o2)
        when {
            f1 && f2 -> sortMultiplier * compareFolders(o1, o2)
            f1 -> -1
            f2 -> 1
            else -> sortMultiplier * compareFiles(o1, o2)
        }
    }

    open fun sortCloudFiles(
        files: MutableList<OCFile>,
        foldersBeforeFiles: Boolean,
        favoritesFirst: Boolean
    ): MutableList<OCFile> {
        cloudFileComparator()?.let { files.sortWith(it) }

        if (foldersBeforeFiles && favoritesFirst) {
            return sortCloudFilesByFavourite(sortCloudFilesByFolderFirst(files))
        }

        if (foldersBeforeFiles) {
            return sortCloudFilesByFolderFirst(files)
        }

        if (favoritesFirst) {
            return sortCloudFilesByFavourite(files)
        }

        return files
    }

    open fun sortLocalFiles(files: MutableList<File>): List<File> = files

    open fun sortTrashbinFiles(files: MutableList<TrashbinFile>): List<TrashbinFile> = files

    open fun getType(): SortType = sortType
}
