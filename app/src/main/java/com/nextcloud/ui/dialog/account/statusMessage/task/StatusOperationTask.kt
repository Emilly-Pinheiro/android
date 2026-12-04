/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.ui.dialog.account.statusMessage.task

import android.accounts.Account
import android.content.Context
import com.owncloud.android.lib.common.OwnCloudClientFactory
import com.owncloud.android.lib.common.accounts.AccountUtils
import com.owncloud.android.lib.common.operations.RemoteOperation
import com.owncloud.android.lib.common.utils.Log_OC
import com.owncloud.android.lib.resources.users.ClearStatusMessageRemoteOperation
import com.owncloud.android.lib.resources.users.SetPredefinedCustomStatusMessageRemoteOperation
import com.owncloud.android.lib.resources.users.SetStatusRemoteOperation
import com.owncloud.android.lib.resources.users.SetUserDefinedCustomStatusMessageRemoteOperation
import com.owncloud.android.lib.resources.users.StatusType

class StatusOperationTask(
    private val account: Account?,
    private val context: Context?,
    private val errorMessage: String,
    private val operationFactory: () -> RemoteOperation<*>
) : Function0<Boolean> {

    override fun invoke(): Boolean = try {
        val client = OwnCloudClientFactory.createNextcloudClient(account, context)
        operationFactory().execute(client).isSuccess
    } catch (e: AccountUtils.AccountNotFoundException) {
        Log_OC.e(this, errorMessage, e)
        false
    }

    companion object {
        fun clearStatus(account: Account?, context: Context?): StatusOperationTask = StatusOperationTask(
            account = account,
            context = context,
            errorMessage = "Error clearing status",
            operationFactory = { ClearStatusMessageRemoteOperation() }
        )

        fun setStatus(statusType: StatusType, account: Account?, context: Context?): StatusOperationTask =
            StatusOperationTask(
                account = account,
                context = context,
                errorMessage = "Error setting status",
                operationFactory = { SetStatusRemoteOperation(statusType) }
            )

        fun setPredefinedCustomStatus(
            messageId: String,
            clearAt: Long?,
            account: Account?,
            context: Context?
        ): StatusOperationTask = StatusOperationTask(
            account = account,
            context = context,
            errorMessage = "Error setting predefined status",
            operationFactory = { SetPredefinedCustomStatusMessageRemoteOperation(messageId, clearAt) }
        )

        fun setUserDefinedCustomStatus(
            message: String,
            icon: String,
            clearAt: Long?,
            account: Account?,
            context: Context?
        ): StatusOperationTask = StatusOperationTask(
            account = account,
            context = context,
            errorMessage = "Error setting user defined custom status",
            operationFactory = { SetUserDefinedCustomStatusMessageRemoteOperation(message, icon, clearAt) }
        )
    }
}
