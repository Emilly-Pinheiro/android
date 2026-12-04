/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.client.jobs.download

import com.owncloud.android.datamodel.FileDataStorageManager
import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.lib.common.utils.Log_OC
import com.owncloud.android.operations.DownloadFileOperation
import com.owncloud.android.utils.MimeTypeUtil
import java.io.File

object DownloadedFilePersister {

    private const val TAG = "DownloadedFilePersister"

    fun save(
        file: OCFile,
        operation: DownloadFileOperation?,
        storageManager: FileDataStorageManager?,
        clearConflict: Boolean = true
    ): OCFile {
        val syncDate = System.currentTimeMillis()
        val modificationTime = operation?.getModificationTimestamp() ?: 0L

        file.apply {
            lastSyncDateForProperties = syncDate
            lastSyncDateForData = syncDate
            isUpdateThumbnailNeeded = true
            modificationTimestamp = modificationTime
            modificationTimestampAtLastSyncForData = modificationTime
            etag = operation?.etag
            mimeType = operation?.mimeType
            storagePath = operation?.savePath

            val savePathFile = operation?.savePath?.let(::File)
            savePathFile?.let {
                fileLength = it.length()
            }

            remoteId = operation?.file?.remoteId
        }

        storageManager?.saveFile(file)

        if (MimeTypeUtil.isMedia(operation?.mimeType)) {
            FileDataStorageManager.triggerMediaScan(file.storagePath, file)
        }

        if (clearConflict) {
            storageManager?.saveConflict(file, null)
        }

        return file
    }

    fun resolveAndSave(
        operation: DownloadFileOperation?,
        storageManager: FileDataStorageManager?
    ): OCFile? {
        val targetFile = operation?.file ?: return null
        val resolved = storageManager?.getFileById(targetFile.fileId)
            ?: storageManager?.getFileByDecryptedRemotePath(targetFile.remotePath)

        if (resolved == null) {
            Log_OC.e(TAG, "Could not resolve OCFile for save: ${targetFile.remotePath}")
            return null
        }

        return save(resolved, operation, storageManager)
    }
}
