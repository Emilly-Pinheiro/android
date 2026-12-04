/*
 * Nextcloud Android client application
 *
 * SPDX-FileCopyrightText: 2023-2024 Nextcloud GmbH and Nextcloud
 * contributors
 * SPDX-FileCopyrightText: 2024 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.client.assistant.extensions

import android.content.Context
import com.nextcloud.client.assistant.model.AssistantTaskStatus
import com.nextcloud.utils.date.DateFormatPattern
import com.nextcloud.utils.date.DateFormatter
import com.nextcloud.utils.extensions.truncateWithEllipsis
import com.owncloud.android.R
import com.owncloud.android.lib.resources.assistant.v2.model.Task
import com.owncloud.android.lib.resources.status.OCCapability
import java.util.concurrent.TimeUnit
import com.nextcloud.utils.AppConstants.MILLIS_PER_SECOND
import com.nextcloud.utils.AppConstants.MINUTES_PER_HOUR
import com.nextcloud.utils.AppConstants.SECONDS_PER_MINUTE

fun Task.getInputAndOutput(): String {
    val inputText = input?.input ?: ""
    val outputText = output?.output ?: ""

    return "$inputText\n\n$outputText"
}

fun Task.getInput(): String? = input?.input

private const val MAX_TITLE_LENGTH = 20

fun Task.getInputTitle(): String = (getInput() ?: "").truncateWithEllipsis(MAX_TITLE_LENGTH)

fun Task.getStatusIcon(capability: OCCapability): Int =
    AssistantTaskStatus.from(status, capability).iconRes

fun Task.getStatusIconDescription(capability: OCCapability): Int =
    AssistantTaskStatus.from(status, capability).descriptionRes

fun Task.getModifiedAtRepresentation(context: Context): String? {
    if (lastUpdated == null) {
        return null
    }

    val modifiedAt = lastUpdated!!.toLong()
    val currentTime = System.currentTimeMillis() / MILLIS_PER_SECOND
    val timeDifference = (currentTime - modifiedAt).toInt()
    val timeDifferenceInMinutes = (timeDifference / SECONDS_PER_MINUTE)
    val timeDifferenceInHours = (timeDifference / (SECONDS_PER_MINUTE * MINUTES_PER_HOUR))

    return when {
        timeDifference < 0 -> {
            context.getString(R.string.common_now)
        }

        timeDifference < TimeUnit.MINUTES.toSeconds(1) -> {
            context.resources.getQuantityString(R.plurals.time_seconds_ago, timeDifference, timeDifference)
        }

        timeDifference < TimeUnit.HOURS.toSeconds(1) -> {
            context.resources.getQuantityString(
                R.plurals.time_minutes_ago,
                timeDifferenceInMinutes,
                timeDifferenceInMinutes
            )
        }

        timeDifference < TimeUnit.DAYS.toSeconds(1) -> {
            context.resources.getQuantityString(
                R.plurals.time_hours_ago,
                timeDifferenceInHours,
                timeDifferenceInHours
            )
        }

        else -> {
            DateFormatter.timestampToDateRepresentation(modifiedAt, DateFormatPattern.MonthWithDate)
        }
    }
}
