package com.gomdev.gomPhotoViewer

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.app.DialogFragment
import android.os.Bundle

/**
 * Created by gomdev on 15. 5. 21..
 */
class FeatureDialog : DialogFragment() {

    interface OnFeatureChangeListener {
        fun onFeatureChanged()
    }

    private var mActivity: MainActivity? = null
    private var mListener: OnFeatureChangeListener? = null
    private var mSelectedIndex = -1
    private lateinit var mApplication: PhotoViewerApplication

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        mApplication = activity.application as PhotoViewerApplication

        val features = activity.resources.getStringArray(R.array.feature)

        val prevFeature = mApplication.getImageProperty(PhotoViewerConfig.FEATURES)
        for (i in features.indices) {
            if (prevFeature == features[i]) {
                mSelectedIndex = i
                break
            }
        }

        val builder = AlertDialog.Builder(activity)

        builder.setTitle("Feature")
            .setSingleChoiceItems(R.array.feature, mSelectedIndex) { _, i ->
                mSelectedIndex = i

                val feature = features[mSelectedIndex]

                if (feature == mApplication.getImageProperty(PhotoViewerConfig.FEATURES)) {
                    return@setSingleChoiceItems
                }

                mApplication.clearImageInfo()

                mApplication.putImageProperty(PhotoViewerConfig.FEATURES, feature)

                val pref = activity.getSharedPreferences(PhotoViewerConfig.PREF_NAME, 0)
                val editor = pref.edit()

                editor.putString(PhotoViewerConfig.PREF_FEATURES, feature)
                editor.commit()

                mListener?.onFeatureChanged()

                dismiss()
            }
        return builder.create()
    }

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)

        mActivity = activity as MainActivity

        try {
            mListener = activity as OnFeatureChangeListener
        } catch (e: ClassCastException) {
            throw ClassCastException("$activity must implement OnFeatureChangeListener")
        }
    }

    companion object {
        private const val CLASS = "FeatureDialog"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
