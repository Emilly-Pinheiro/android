/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2020-2021 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2018 Andy Scherzinger <info@andy-scherzinger.de>
 * SPDX-FileCopyrightText: 2015 ownCloud Inc.
 * SPDX-FileCopyrightText: 2015 David A. Velasco <dvelasco@solidgear.es>
 * SPDX-License-Identifier: GPL-2.0-only AND (AGPL-3.0-or-later OR GPL-2.0-only)
 */
package com.owncloud.android.operations;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.lib.resources.files.FileUtils;
import com.owncloud.android.lib.resources.shares.OCShare;
import com.owncloud.android.lib.resources.shares.UpdateShareRemoteOperation;

/**
 * Updates an existing private share for a given file.
 */
public class UpdateSharePermissionsOperation extends AbstractUpdateShareOperation {

    private int permissions;
    private long expirationDateInMillis;
    private String password;
    private String path;

    /**
     * Constructor
     *
     * @param shareId Private {@link OCShare} to update. Mandatory argument
     */
    public UpdateSharePermissionsOperation(long shareId, FileDataStorageManager storageManager) {
        super(shareId, storageManager);

        permissions = -1;
        expirationDateInMillis = 0L;
        password = null;
    }

    @Override
    protected void configureUpdate(@NonNull OCShare share, @NonNull UpdateShareRemoteOperation updateOp) {
        path = share.getPath();
        updateOp.setPassword(password);
        updateOp.setPermissions(permissions);
        updateOp.setExpirationDate(expirationDateInMillis);
    }

    @Override
    protected void persistUpdatedShare(@NonNull OCShare originalShare, @NonNull OCShare updatedShare) {
        updatedShare.setPath(path);
        updatedShare.setFolder(path.endsWith(FileUtils.PATH_SEPARATOR));
        updatedShare.setPasswordProtected(!TextUtils.isEmpty(password));
        super.persistUpdatedShare(originalShare, updatedShare);
    }

    public String getPassword() {
        return this.password;
    }

    public String getPath() {
        return this.path;
    }

    public void setPermissions(int permissions) {
        this.permissions = permissions;
    }

    public void setExpirationDateInMillis(long expirationDateInMillis) {
        this.expirationDateInMillis = expirationDateInMillis;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

