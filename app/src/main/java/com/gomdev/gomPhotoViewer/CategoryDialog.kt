package com.gomdev.gomPhotoViewer

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.app.DialogFragment
import android.os.Bundle

/**
 * Created by gomdev on 15. 5. 21..
 */
class CategoryDialog : DialogFragment() {

    interface OnCategoryChangeListener {
        fun onCategoryChanged()
    }

    private var mActivity: MainActivity? = null
    private var mListener: OnCategoryChangeListener? = null
    private var mSelectedIndex = -1
    private lateinit var mApplication: PhotoViewerApplication

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        mApplication = activity.application as PhotoViewerApplication

        val categories = activity.resources.getStringArray(R.array.category)

        val prevCategory = mApplication.getImageProperty(PhotoViewerConfig.ONLY)
        for (i in categories.indices) {
            if (prevCategory == categories[i]) {
                mSelectedIndex = i
                break
            }
        }

        val builder = AlertDialog.Builder(activity)

        builder.setTitle("Category")
            .setSingleChoiceItems(R.array.category, mSelectedIndex) { _, i ->
                mSelectedIndex = i

                val category = categories[mSelectedIndex]

                if (category == mApplication.getImageProperty(PhotoViewerConfig.ONLY)) {
                    return@setSingleChoiceItems
                }

                mApplication.clearImageInfo()

                mApplication.putImageProperty(PhotoViewerConfig.ONLY, category)

                val pref = activity.getSharedPreferences(PhotoViewerConfig.PREF_NAME, 0)
                val editor = pref.edit()

                editor.putString(PhotoViewerConfig.PREF_ONLY, category)
                editor.commit()

                mListener?.onCategoryChanged()

                dismiss()
            }
        return builder.create()
    }

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)

        mActivity = activity as MainActivity

        try {
            mListener = activity as OnCategoryChangeListener
        } catch (e: ClassCastException) {
            throw ClassCastException("$activity must implement OnCategoryChangeListener")
        }
    }

    companion object {
        private const val CLASS = "CategoryDialog"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
