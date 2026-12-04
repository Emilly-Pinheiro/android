/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.operations;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperation;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.resources.shares.GetShareRemoteOperation;
import com.owncloud.android.lib.resources.shares.OCShare;
import com.owncloud.android.lib.resources.shares.UpdateShareRemoteOperation;
import com.owncloud.android.operations.common.SyncOperation;

public abstract class AbstractUpdateShareOperation extends SyncOperation {

    private final long shareId;

    protected AbstractUpdateShareOperation(long shareId, @NonNull FileDataStorageManager storageManager) {
        super(storageManager);
        this.shareId = shareId;
    }

    protected long getShareId() {
        return shareId;
    }

    @Override
    protected final RemoteOperationResult run(OwnCloudClient client) {
        OCShare share = resolveShare(client);
        if (share == null) {
            return new RemoteOperationResult(RemoteOperationResult.ResultCode.SHARE_NOT_FOUND);
        }

        UpdateShareRemoteOperation updateOp = new UpdateShareRemoteOperation(share.getRemoteId());
        configureUpdate(share, updateOp);
        RemoteOperationResult result = updateOp.execute(client);

        if (result.isSuccess()) {
            RemoteOperation getShareOp = new GetShareRemoteOperation(share.getRemoteId());
            result = getShareOp.execute(client);
            if (result.isSuccess()) {
                OCShare updatedShare = (OCShare) result.getData().get(0);
                persistUpdatedShare(share, updatedShare);
            }
        }

        return result;
    }

    @Nullable
    protected OCShare resolveShare(@NonNull OwnCloudClient client) {
        return getStorageManager().getShareById(shareId);
    }

    protected abstract void configureUpdate(@NonNull OCShare share, @NonNull UpdateShareRemoteOperation updateOp);

    protected void persistUpdatedShare(@NonNull OCShare originalShare, @NonNull OCShare updatedShare) {
        getStorageManager().saveShare(updatedShare);
    }
}
