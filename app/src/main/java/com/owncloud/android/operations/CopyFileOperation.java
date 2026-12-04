/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2021 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2019 Andy Scherzinger <info@andy-scherzinger.de>
 * SPDX-FileCopyrightText: 2012-2014 ownCloud Inc.
 * SPDX-FileCopyrightText: 2014 Jorge Antonio Diaz-Benito Soriano <jorge.diazbenitosoriano@gmail.com>
 * SPDX-License-Identifier: GPL-2.0-only AND (AGPL-3.0-or-later OR GPL-2.0-only)
 */
package com.owncloud.android.operations;

import androidx.annotation.NonNull;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.datamodel.OCFile;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode;
import com.owncloud.android.lib.resources.files.CopyFileRemoteOperation;

/**
 * Operation copying an {@link OCFile} to a different folder.
 *
 * @author David A. Velasco
 */
public class CopyFileOperation extends AbstractRelocateFileOperation {

    /**
     * Constructor
     *
     * @param srcPath          Remote path of the {@link OCFile} to copy.
     * @param targetParentPath Path to the folder where the file will be copied into.
     */
    public CopyFileOperation(String srcPath, String targetParentPath, FileDataStorageManager storageManager) {
        super(srcPath, targetParentPath, storageManager);
    }

    @NonNull
    @Override
    protected ResultCode getDescendantErrorCode() {
        return ResultCode.INVALID_COPY_INTO_DESCENDANT;
    }

    @NonNull
    @Override
    protected String resolveTargetPath(@NonNull OCFile file, @NonNull OwnCloudClient client) {
        return buildUniqueTargetPath(file, client);
    }

    @NonNull
    @Override
    protected RemoteOperationResult<?> executeRemoteRelocation(
        @NonNull String srcPath,
        @NonNull String targetPath,
        @NonNull OwnCloudClient client
    ) {
        return new CopyFileRemoteOperation(srcPath, targetPath, false).execute(client);
    }

    @Override
    protected void onRemoteRelocationSuccess(
        @NonNull OCFile file,
        @NonNull String targetPath,
        @NonNull String targetParentPath
    ) {
        getStorageManager().copyLocalFile(file, targetPath);
    }
}
