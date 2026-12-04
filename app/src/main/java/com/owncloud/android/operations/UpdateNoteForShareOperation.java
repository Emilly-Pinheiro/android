/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2018 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2018 Nextcloud GmbH
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */
package com.owncloud.android.operations;

import androidx.annotation.NonNull;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.lib.resources.shares.OCShare;
import com.owncloud.android.lib.resources.shares.UpdateShareRemoteOperation;

/**
 * Updates a note of a private share.
 */
public class UpdateNoteForShareOperation extends AbstractUpdateShareOperation {

    private final String note;

    public UpdateNoteForShareOperation(long shareId, String note, FileDataStorageManager storageManager) {
        super(shareId, storageManager);

        this.note = note;
    }

    @Override
    protected void configureUpdate(@NonNull OCShare share, @NonNull UpdateShareRemoteOperation updateOp) {
        updateOp.setNote(note);
    }
}

