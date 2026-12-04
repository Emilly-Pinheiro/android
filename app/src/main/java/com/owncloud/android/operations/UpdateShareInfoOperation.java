/*
 * Nextcloud Android client application
 *
 * @author TSI-mc
 * Copyright (C) 2021 TSI-mc
 * Copyright (C) 2021 Nextcloud GmbH
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */

package com.owncloud.android.operations;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.utils.Log_OC;
import com.owncloud.android.lib.resources.shares.GetShareRemoteOperation;
import com.owncloud.android.lib.resources.shares.OCShare;
import com.owncloud.android.lib.resources.shares.UpdateShareRemoteOperation;

/**
 * Updates an existing private share for a given file.
 */
public class UpdateShareInfoOperation extends AbstractUpdateShareOperation {

    private OCShare share;
    private long shareRemoteId;
    private long expirationDateInMillis;
    private String note;
    private boolean hideFileDownload;
    private int permissions = -1;
    private String password;
    private String label;
    private String attributes;

    private static final String TAG = "UpdateShareInfoOperation";

    /**
     * Constructor
     *
     * @param share {@link OCShare} to update. Mandatory argument
     *              <p>
     *              this will be triggered while creating new share
     */
    public UpdateShareInfoOperation(OCShare share, FileDataStorageManager storageManager) {
        super(0L, storageManager);

        this.share = share;
        expirationDateInMillis = 0L;
        note = null;
    }

    /**
     * Constructor
     *
     * @param shareId {@link OCShare} to update. Mandatory argument
     *                <p>
     *                this will be triggered while modifying existing share
     */
    public UpdateShareInfoOperation(long shareId, long shareRemoteId, FileDataStorageManager storageManager) {
        super(shareId, storageManager);

        this.shareRemoteId = shareRemoteId;
        expirationDateInMillis = 0L;
        note = null;
    }

    @Override
    @Nullable
    protected OCShare resolveShare(@NonNull OwnCloudClient client) {
        OCShare resolvedShare = getShareId() > 0
            ? getStorageManager().getShareById(getShareId())
            : this.share;

        if (resolvedShare == null && shareRemoteId > 0) {
            Log_OC.w(TAG, "share is null, trying to fetch");
            final var shareRemoteOperation = new GetShareRemoteOperation(shareRemoteId);
            final var result = shareRemoteOperation.execute(client);
            if (result.isSuccess()) {
                resolvedShare = (OCShare) result.getData().get(0);
            }
        }

        if (resolvedShare == null) {
            Log_OC.e(TAG, "share is null, fetching operation is failed");
        }

        return resolvedShare;
    }

    @Override
    protected void configureUpdate(@NonNull OCShare share, @NonNull UpdateShareRemoteOperation updateOp) {
        updateOp.setExpirationDate(expirationDateInMillis);
        updateOp.setHideFileDownload(hideFileDownload);
        if (!TextUtils.isEmpty(note)) {
            updateOp.setNote(note);
        }
        if (permissions > -1) {
            updateOp.setPermissions(permissions);
        }
        updateOp.setPassword(password);
        updateOp.setLabel(label);
        updateOp.setAttributes(attributes);
    }

    @Override
    protected void persistUpdatedShare(@NonNull OCShare originalShare, @NonNull OCShare updatedShare) {
        if (getShareId() <= 0) {
            return;
        }
        updatedShare.setPasswordProtected(!TextUtils.isEmpty(password));
        updatedShare.setRemoteId(shareRemoteId);
        updatedShare.setId(getShareId());
        super.persistUpdatedShare(originalShare, updatedShare);
    }

    public void setExpirationDateInMillis(long expirationDateInMillis) {
        this.expirationDateInMillis = expirationDateInMillis;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void setHideFileDownload(boolean hideFileDownload) {
        this.hideFileDownload = hideFileDownload;
    }

    public void setAttributes(String attributes) {
        this.attributes = attributes;
    }

    public void setPermissions(int permissions) {
        this.permissions = permissions;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}

