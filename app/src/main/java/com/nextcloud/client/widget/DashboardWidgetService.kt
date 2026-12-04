/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2022 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2022 Nextcloud GmbH
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */
package com.nextcloud.client.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import androidx.core.net.toUri
import com.nextcloud.android.lib.resources.dashboard.DashboardGetWidgetItemsRemoteOperation
import com.nextcloud.android.lib.resources.dashboard.DashboardWidgetItem
import com.nextcloud.client.account.UserAccountManager
import com.nextcloud.client.network.ClientFactory
import com.owncloud.android.R
import com.owncloud.android.lib.common.utils.Log_OC
import com.owncloud.android.utils.BitmapUtils
import dagger.android.AndroidInjection
import javax.inject.Inject

class DashboardWidgetService : RemoteViewsService() {
    @Inject
    lateinit var userAccountManager: UserAccountManager

    @Inject
    lateinit var clientFactory: ClientFactory

    @Inject
    lateinit var widgetRepository: WidgetRepository

    @Inject
    lateinit var iconLoader: DashboardWidgetIconLoader

    override fun onCreate() {
        super.onCreate()
        AndroidInjection.inject(this)
    }

    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = StackRemoteViewsFactory(
        this.applicationContext,
        userAccountManager,
        clientFactory,
        intent,
        widgetRepository,
        iconLoader
    )
}

class StackRemoteViewsFactory(
    private val context: Context,
    val userAccountManager: UserAccountManager,
    val clientFactory: ClientFactory,
    val intent: Intent,
    private val widgetRepository: WidgetRepository,
    private val iconLoader: DashboardWidgetIconLoader
) : RemoteViewsService.RemoteViewsFactory {

    private lateinit var widgetConfiguration: WidgetConfiguration
    private var widgetItems: List<DashboardWidgetItem> = emptyList()
    private var hasLoadMore = false

    override fun onCreate() {
        Log_OC.d(TAG, "onCreate")
        val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)

        widgetConfiguration = widgetRepository.getWidget(appWidgetId)

        if (!widgetConfiguration.user.isPresent) {
            // TODO show error
            Log_OC.e(this, "No user found!")
        }
    }

    override fun onDataSetChanged() {
        Log_OC.d(TAG, "onDataSetChanged")

        if (!widgetConfiguration.user.isPresent) {
            Log_OC.w(TAG, "User not present for widget update")
            return
        }

        try {
            val client = clientFactory.createNextcloudClient(widgetConfiguration.user.get())
            val result = DashboardGetWidgetItemsRemoteOperation(widgetConfiguration.widgetId, LIMIT_SIZE)
                .execute(client)
            widgetItems = if (result.isSuccess) {
                result.resultData[widgetConfiguration.widgetId] ?: emptyList()
            } else {
                emptyList()
            }
            hasLoadMore = widgetConfiguration.moreButton != null && widgetItems.size == LIMIT_SIZE
        } catch (e: ClientFactory.CreationException) {
            Log_OC.e(TAG, "Error updating widget", e)
        }
    }

    override fun onDestroy() {
        Log_OC.d(TAG, "onDestroy")

        widgetItems = emptyList()
    }

    override fun getCount(): Int = if (hasLoadMore && widgetItems.isNotEmpty()) {
        widgetItems.size + 1
    } else {
        widgetItems.size
    }

    override fun getViewAt(position: Int): RemoteViews = if (position == widgetItems.size) {
        createLoadMoreView()
    } else {
        createItemView(position)
    }

    private fun createLoadMoreView(): RemoteViews =
        RemoteViews(context.packageName, R.layout.widget_item_load_more).apply {
            val clickIntent = Intent(Intent.ACTION_VIEW, widgetConfiguration.moreButton?.link?.toUri())
            setTextViewText(R.id.load_more, widgetConfiguration.moreButton?.text)
            setOnClickFillInIntent(R.id.load_more_container, clickIntent)
        }

    // we will switch soon to coil and then streamline all of this
    // Kotlin cannot catch multiple exception types at same time
    @Suppress("NestedBlockDepth")
    private fun createItemView(position: Int): RemoteViews {
        return RemoteViews(context.packageName, R.layout.widget_item).apply {
            if (widgetItems.isEmpty()) {
                return@apply
            }

            val widgetItem = widgetItems[position]

            if (widgetItem.iconUrl.isNotEmpty()) {
                loadIcon(widgetItem, this)
            }

            updateTexts(widgetItem, this)

            if (widgetItem.link.isNotEmpty()) {
                val clickIntent = Intent(Intent.ACTION_VIEW, widgetItem.link.toUri())
                setOnClickFillInIntent(R.id.text_container, clickIntent)
            }
        }
    }

    private fun loadIcon(widgetItem: DashboardWidgetItem, remoteViews: RemoteViews) {
        val user = widgetConfiguration.user.orElse(userAccountManager.user)
        val bitmap = iconLoader.loadBitmap(user, widgetItem.iconUrl) ?: return
        remoteViews.setRemoteImageView(bitmap)
    }

    private fun RemoteViews.setRemoteImageView(source: Bitmap) {
        try {
            val bitmap: Bitmap = if (widgetConfiguration.roundIcon) {
                BitmapUtils.roundBitmap(source)
            } else {
                val radius = context.resources.getDimension(R.dimen.file_icon_rounded_corner_radius)
                BitmapUtils.roundCorners(source, radius)
            }

            setImageViewBitmap(R.id.icon, bitmap)
        } catch (e: Exception) {
            Log_OC.d(TAG, "Error setting icon", e)
            setImageViewResource(R.id.icon, R.drawable.ic_dashboard)
        }
    }

    private fun updateTexts(widgetItem: DashboardWidgetItem, remoteViews: RemoteViews) {
        remoteViews.setTextViewText(R.id.title, widgetItem.title)

        if (widgetItem.subtitle.isNotEmpty()) {
            remoteViews.setViewVisibility(R.id.subtitle, View.VISIBLE)
            remoteViews.setTextViewText(R.id.subtitle, widgetItem.subtitle)
        } else {
            remoteViews.setViewVisibility(R.id.subtitle, View.GONE)
        }
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = if (hasLoadMore) {
        2
    } else {
        1
    }

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = true

    companion object {
        private val TAG = DashboardWidgetService::class.simpleName
        const val LIMIT_SIZE = 14
    }
}
