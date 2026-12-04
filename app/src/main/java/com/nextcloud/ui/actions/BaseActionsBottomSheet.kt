/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.ui.actions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.IdRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.LifecycleOwner
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.nextcloud.android.common.ui.theme.utils.ColorRole
import com.nextcloud.client.di.Injectable
import com.nextcloud.utils.SnackbarUtil
import com.owncloud.android.R
import com.owncloud.android.databinding.FileActionsBottomSheetBinding
import com.owncloud.android.databinding.FileActionsBottomSheetItemBinding
import com.owncloud.android.utils.theme.ViewThemeUtils
import javax.inject.Inject

abstract class BaseActionsBottomSheet :
    BottomSheetDialogFragment(),
    Injectable {

    @Inject
    lateinit var viewThemeUtils: ViewThemeUtils

    private var _binding: FileActionsBottomSheetBinding? = null
    val binding: FileActionsBottomSheetBinding
        get() = _binding!!

    fun interface ResultListener {
        fun onResult(@IdRes actionId: Int)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FileActionsBottomSheetBinding.inflate(inflater, container, false)
        onInitializeContent()
        configureBottomSheetDialog()
        return binding.root
    }

    protected open fun onInitializeContent() = Unit

    private fun configureBottomSheetDialog() {
        val bottomSheetDialog = dialog as BottomSheetDialog
        bottomSheetDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        bottomSheetDialog.behavior.skipCollapsed = true
        viewThemeUtils.platform.colorViewBackground(binding.bottomSheet, ColorRole.SURFACE)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun setResultListener(
        fragmentManager: FragmentManager,
        lifecycleOwner: LifecycleOwner,
        listener: ResultListener
    ): BaseActionsBottomSheet {
        fragmentManager.setFragmentResultListener(REQUEST_KEY, lifecycleOwner) { _, result ->
            @IdRes val actionId = result.getInt(RESULT_KEY_ACTION_ID, -1)
            if (actionId != -1) {
                listener.onResult(actionId)
            }
        }
        return this
    }

    protected fun bindAction(itemBinding: FileActionsBottomSheetItemBinding, action: BottomSheetAction) {
        itemBinding.text.setText(action.titleRes)
        action.iconRes?.let { iconId ->
            val context = itemBinding.root.context
            val drawable = viewThemeUtils.platform.tintDrawable(
                context,
                AppCompatResources.getDrawable(context, iconId)!!
            )
            itemBinding.icon.setImageDrawable(drawable)
        }
    }

    protected fun inflateActionItemView(
        action: BottomSheetAction,
        onClick: (FileActionsBottomSheetItemBinding) -> Unit
    ): View {
        val itemBinding = FileActionsBottomSheetItemBinding.inflate(layoutInflater, binding.fileActionsList, false)
        itemBinding.root.setOnClickListener { onClick(itemBinding) }
        bindAction(itemBinding, action)
        return itemBinding.root
    }

    protected fun updateLoadingVisibility(isLoading: Boolean) {
        binding.bottomSheetLoading.isVisible = isLoading
        binding.bottomSheetHeader.isVisible = !isLoading
        if (isLoading) {
            viewThemeUtils.platform.colorCircularProgressBar(binding.bottomSheetLoading, ColorRole.PRIMARY)
        }
    }

    protected fun setMultipleFilesThumbnail() {
        context?.let {
            val drawable = viewThemeUtils.platform.tintDrawable(it, R.drawable.file_multiple, ColorRole.PRIMARY)
            binding.thumbnailLayout.thumbnail.setImageDrawable(drawable)
        }
    }

    protected fun showActionErrorAndDismiss() {
        activity?.let {
            SnackbarUtil.show(it, R.string.error_file_actions)
        }
        dismissAllowingStateLoss()
    }

    protected open fun dispatchActionClick(id: Int?) {
        if (id == null) {
            return
        }
        setFragmentResult(REQUEST_KEY, bundleOf(RESULT_KEY_ACTION_ID to id))
        parentFragmentManager.clearFragmentResultListener(REQUEST_KEY)
        dismiss()
    }

    companion object {
        internal const val REQUEST_KEY = "REQUEST_KEY_ACTION"
        internal const val RESULT_KEY_ACTION_ID = "RESULT_KEY_ACTION_ID"
    }
}
