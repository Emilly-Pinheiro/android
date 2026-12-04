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

/**
 * Sorts list by Date.
 */
class FileSortOrderByDate(name: String, ascending: Boolean) : FileSortOrder(name, ascending, SortType.DATE) {

    override fun cloudFileComparator(): Comparator<OCFile> = Comparator { o1, o2 ->
        sortMultiplier * o1.modificationTimestamp.compareTo(o2.modificationTimestamp)
    }

    /**
     * Sorts list by Date.
     *
     * @param files list of files to sort
     */
    override fun sortTrashbinFiles(files: MutableList<TrashbinFile>): List<TrashbinFile> {
        files.sortWith { o1: TrashbinFile, o2: TrashbinFile ->
            sortMultiplier * o1.deletionTimestamp.compareTo(o2.deletionTimestamp)
        }
        return super.sortTrashbinFiles(files)
    }

    /**
     * Sorts list by Date.
     *
     * @param files list of files to sort
     */
    override fun sortLocalFiles(files: MutableList<File>): List<File> {
        files.sortWith { o1: File, o2: File ->
            sortMultiplier * o1.lastModified().compareTo(o2.lastModified())
        }
        return files
    }
}
