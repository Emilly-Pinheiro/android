/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-FileCopyrightText: 2025 TSI-mc <surinder.kumar@t-systems.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.operations.albums

import com.owncloud.android.datamodel.FileDataStorageManager
import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.lib.common.OwnCloudClient
import com.owncloud.android.lib.common.operations.RemoteOperationResult
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode
import com.owncloud.android.lib.resources.albums.CopyFileToAlbumRemoteOperation
import com.owncloud.android.operations.AbstractRelocateFileOperation

class CopyFileToAlbumOperation(srcPath: String, albumPath: String, storageManager: FileDataStorageManager) :
    AbstractRelocateFileOperation(srcPath, albumPath, storageManager) {

    override fun getDescendantErrorCode(): ResultCode = ResultCode.INVALID_COPY_INTO_DESCENDANT

    override fun resolveTargetPath(file: OCFile, client: OwnCloudClient): String = buildUniqueTargetPath(file, client)

    override fun executeRemoteRelocation(
        srcPath: String,
        targetPath: String,
        client: OwnCloudClient
    ): RemoteOperationResult<*> = CopyFileToAlbumRemoteOperation(srcPath, targetPath).execute(client)
}
