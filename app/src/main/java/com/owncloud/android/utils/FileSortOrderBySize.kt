/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2022 Álvaro Brey <alvaro@alvarobrey.com>
 * SPDX-FileCopyrightText: 2017 Sven R. Kunze <srkunze@mail.de>
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */
package com.owncloud.android.utils

import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.lib.resources.files.model.ServerFileInterface
import com.owncloud.android.lib.resources.trashbin.model.TrashbinFile
import java.io.File

/**
 * Sorts files by sizes
 */
class FileSortOrderBySize internal constructor(name: String?, ascending: Boolean) :
    FileSortOrder(name!!, ascending, SortType.SIZE) {

    override fun cloudFileComparator(): Comparator<OCFile> = serverFileComparator()

    override fun sortTrashbinFiles(files: MutableList<TrashbinFile>): List<TrashbinFile> {
        files.sortWith(serverFileComparator())
        return super.sortTrashbinFiles(files)
    }

    private fun <T : ServerFileInterface> serverFileComparator(): Comparator<T> = compareFoldersFirst(
        isFolder = ServerFileInterface::isFolder,
        compareFolders = { o1, o2 -> o1.fileLength.compareTo(o2.fileLength) }
    )

    override fun sortLocalFiles(files: MutableList<File>): List<File> {
        val folderSizes =
            files.associateWith { file -> FileStorageUtils.getFolderSize(file) }

        files.sortWith(
            compareFoldersFirst(
                isFolder = File::isDirectory,
                compareFolders = { o1, o2 -> (folderSizes[o1] ?: 0L).compareTo(folderSizes[o2] ?: 0L) },
                compareFiles = { o1, o2 -> o1.length().compareTo(o2.length()) }
            )
        )
        return files
    }
}
