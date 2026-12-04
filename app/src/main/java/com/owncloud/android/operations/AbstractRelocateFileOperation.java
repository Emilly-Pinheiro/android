/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.operations;

import androidx.annotation.NonNull;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.datamodel.OCFile;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode;
import com.owncloud.android.operations.common.SyncOperation;

public abstract class AbstractRelocateFileOperation extends SyncOperation {

    private final String srcPath;
    private final String targetParentPath;

    protected AbstractRelocateFileOperation(
        @NonNull String srcPath,
        @NonNull String targetParentPath,
        @NonNull FileDataStorageManager storageManager
    ) {
        super(storageManager);
        this.srcPath = srcPath;
        this.targetParentPath = targetParentPath.endsWith(OCFile.PATH_SEPARATOR)
            ? targetParentPath
            : targetParentPath + OCFile.PATH_SEPARATOR;
    }

    @Override
    protected final RemoteOperationResult run(OwnCloudClient client) {
        if (targetParentPath.startsWith(srcPath)) {
            return new RemoteOperationResult(getDescendantErrorCode());
        }

        OCFile file = getStorageManager().getFileByPath(srcPath);
        if (file == null) {
            return new RemoteOperationResult(ResultCode.FILE_NOT_FOUND);
        }

        String targetPath = resolveTargetPath(file, client);
        RemoteOperationResult result = executeRemoteRelocation(srcPath, targetPath, client);
        if (result.isSuccess()) {
            onRemoteRelocationSuccess(file, targetPath, targetParentPath);
        }

        return result;
    }

    @NonNull
    protected String resolveTargetPath(@NonNull OCFile file, @NonNull OwnCloudClient client) {
        return buildTargetPath(file);
    }

    @NonNull
    protected final String buildTargetPath(@NonNull OCFile file) {
        String path = targetParentPath + file.getFileName();
        return file.isFolder() ? path + OCFile.PATH_SEPARATOR : path;
    }

    @NonNull
    protected final String buildUniqueTargetPath(@NonNull OCFile file, @NonNull OwnCloudClient client) {
        String basePath = targetParentPath + file.getFileName();
        String separator = file.isFolder() ? OCFile.PATH_SEPARATOR : "";
        String candidatePath = basePath + separator;

        if (!candidatePath.equals(srcPath)) {
            return candidatePath;
        }

        return UploadFileOperation.getNewAvailableRemotePath(client, basePath, null, false) + separator;
    }

    @NonNull
    protected abstract ResultCode getDescendantErrorCode();

    @NonNull
    protected abstract RemoteOperationResult<?> executeRemoteRelocation(
        @NonNull String srcPath,
        @NonNull String targetPath,
        @NonNull OwnCloudClient client
    );

    protected void onRemoteRelocationSuccess(
        @NonNull OCFile file,
        @NonNull String targetPath,
        @NonNull String targetParentPath
    ) {
        // Default no-op for operations without local storage relocation.
    }
}
