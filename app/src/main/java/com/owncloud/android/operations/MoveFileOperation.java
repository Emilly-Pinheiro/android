/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2021 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2019 Andy Scherzinger <info@andy-scherzinger.de>
 * SPDX-FileCopyrightText: 2015 ownCloud Inc.
 * SPDX-FileCopyrightText: 2015 María Asensio Valverde <masensio@solidgear.es>
 * SPDX-FileCopyrightText: 2014 David A. Velasco <dvelasco@solidgear.es>
 * SPDX-License-Identifier: GPL-2.0-only AND (AGPL-3.0-or-later OR GPL-2.0-only)
 */
package com.owncloud.android.operations;

import androidx.annotation.NonNull;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.datamodel.OCFile;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode;
import com.owncloud.android.lib.resources.files.MoveFileRemoteOperation;

/**
 * Operation moving an {@link OCFile} to a different folder.
 */
public class MoveFileOperation extends AbstractRelocateFileOperation {

    /**
     * Constructor
     *
     * @param srcPath          Remote path of the {@link OCFile} to move.
     * @param targetParentPath Path to the folder where the file will be moved into.
     */
    public MoveFileOperation(String srcPath, String targetParentPath, FileDataStorageManager storageManager) {
        super(srcPath, targetParentPath, storageManager);
    }

    @NonNull
    @Override
    protected ResultCode getDescendantErrorCode() {
        return ResultCode.INVALID_MOVE_INTO_DESCENDANT;
    }

    @NonNull
    @Override
    protected RemoteOperationResult<?> executeRemoteRelocation(
        @NonNull String srcPath,
        @NonNull String targetPath,
        @NonNull OwnCloudClient client
    ) {
        return new MoveFileRemoteOperation(srcPath, targetPath, false).execute(client);
    }

    @Override
    protected void onRemoteRelocationSuccess(
        @NonNull OCFile file,
        @NonNull String targetPath,
        @NonNull String targetParentPath
    ) {
        getStorageManager().moveLocalFile(file, targetPath, targetParentPath);
    }
}
