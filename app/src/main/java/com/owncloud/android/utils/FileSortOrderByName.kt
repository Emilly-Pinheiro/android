/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2022 Álvaro Brey <alvaro@alvarobrey.com>
 * SPDX-FileCopyrightText: Sven R. Kunze
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */
package com.owncloud.android.utils

import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.lib.resources.files.model.ServerFileInterface
import com.owncloud.android.lib.resources.trashbin.model.TrashbinFile
import com.owncloud.android.utils.sort.AlphanumericComparator
import java.io.File
import java.util.Locale

/**
 * Sorts list by Name.
 */
class FileSortOrderByName internal constructor(name: String?, ascending: Boolean) :
    FileSortOrder(name!!, ascending, SortType.ALPHABET) {

    override fun cloudFileComparator(): Comparator<OCFile> = Comparator { o1, o2 ->
        sortMultiplier * AlphanumericComparator.compare(o1, o2)
    }

    /**
     * Sorts list by Name.
     *
     * @param files files to sort
     */
    override fun sortTrashbinFiles(files: MutableList<TrashbinFile>): List<TrashbinFile> {
        files.sortWith(
            compareFoldersFirst(
                isFolder = ServerFileInterface::isFolder,
                compareFolders = { o1, o2 -> AlphanumericComparator.compare(o1, o2) }
            )
        )
        return super.sortTrashbinFiles(files)
    }

    /**
     * Sorts list by Name.
     *
     * @param files files to sort
     */
    override fun sortLocalFiles(files: MutableList<File>): List<File> {
        files.sortWith(
            compareFoldersFirst(
                isFolder = File::isDirectory,
                compareFolders = { o1, o2 ->
                    o1.path.lowercase(Locale.getDefault()).compareTo(o2.path.lowercase(Locale.getDefault()))
                },
                compareFiles = { o1, o2 ->
                    AlphanumericComparator.compare(
                        o1.path.lowercase(Locale.getDefault()),
                        o2.path.lowercase(Locale.getDefault())
                    )
                }
            )
        )
        return files
    }
}
