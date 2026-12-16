package com.gomdev.gomPhotoViewer

import android.app.Activity
import android.app.Fragment
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.CONSUMER_KEY
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.DEFAULT_IMAGE_SIZE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES_EDITORS_CHOICE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.IMAGE_SIZES
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.NUM_OF_ITEMS_IN_PAGE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.ONLY
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.RPP
import org.json.JSONObject

/**
 * Created by gomdev on 15. 6. 2..
 */
class LoadingFragment : Fragment(), URLExecutionTask.Delegate {

    interface OnLoadingListener {
        fun onLoadingSuccess()

        fun onLoadingFail()
    }

    private lateinit var mApplication: PhotoViewerApplication
    private var mListener: OnLoadingListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (DEBUG) {
            Log.d(TAG, "onCreate()")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (DEBUG) {
            Log.d(TAG, "onCreateView()")
        }
        val view = inflater.inflate(R.layout.fragment_loading, container, false)

        val activity = activity

        val isConnected = PhotoViewerUtils.isNetworkConnected(activity)
        Toast.makeText(activity, "Network is connnected!!!", Toast.LENGTH_SHORT).show()

        mApplication = activity.application as PhotoViewerApplication

        initImageProperties()

        val consumerKey = getString(R.string.px_consumer_key)
        mApplication.consumerKey = consumerKey

        // 키가 없으면 Pixabay 가 400 을 돌려준다. 원인을 바로 알 수 있게 알리고 요청하지 않는다.
        if (BuildConfig.PIXABAY_API_KEY.isEmpty()) {
            Toast.makeText(activity, "local.properties 에 pixabay.apiKey 를 넣고 다시 빌드하세요",
                    Toast.LENGTH_LONG).show()
            return view
        }

        val urlString = PhotoViewerUtils.makeURL(mApplication, 1)

        URLExecutionTask(this).execute(urlString)

        return view
    }

    private fun initImageProperties() {
        val consumerKey = getString(R.string.px_consumer_key)
        mApplication.consumerKey = consumerKey

        val activity = activity

        val categories = resources.getStringArray(R.array.category)
        val category = categories[PhotoViewerConfig.Category.NATURE.index]

        var pinfo: PackageInfo? = null
        var versionName: String? = null
        try {
            pinfo = activity.packageManager.getPackageInfo(activity.packageName, 0)
            versionName = pinfo.versionName
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()

            val msg = "initImageProperties() package name is not found!!!"
            Log.e(TAG, msg)
            Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
        }

        val pref = activity.getSharedPreferences(PhotoViewerConfig.PREF_NAME, 0)
        val features = pref.getString(PhotoViewerConfig.PREF_FEATURES, null)
        val versionNameInPref = pref.getString(PhotoViewerConfig.PREF_VERSION_NAME, null)
        if (features == null || versionNameInPref == null || versionNameInPref != versionName) {
            mApplication.putImageProperty(FEATURES, FEATURES_EDITORS_CHOICE)
            mApplication.putImageProperty(RPP, NUM_OF_ITEMS_IN_PAGE.toString())
            mApplication.putImageProperty(IMAGE_SIZES, DEFAULT_IMAGE_SIZE)
            mApplication.putImageProperty(ONLY, category)
            mApplication.putImageProperty(CONSUMER_KEY, consumerKey)

            val editor = pref.edit()
            editor.putString(PhotoViewerConfig.PREF_VERSION_NAME, versionName)
            editor.putString(PhotoViewerConfig.PREF_FEATURES, FEATURES_EDITORS_CHOICE)
            editor.putString(PhotoViewerConfig.PREF_RPP, NUM_OF_ITEMS_IN_PAGE.toString())
            editor.putString(PhotoViewerConfig.PREF_IMAGE_SIZE, DEFAULT_IMAGE_SIZE)
            editor.putString(PhotoViewerConfig.PREF_ONLY, category)
            editor.putString(PhotoViewerConfig.PREF_CONSUMER_KEY, consumerKey)
            editor.commit()
        } else {
            mApplication.putImageProperty(FEATURES, features)

            // 위에서 함께 저장하므로 비어 있을 일은 없지만, 비어 있으면 처음 값으로 채운다.
            val rpp = pref.getString(PhotoViewerConfig.PREF_RPP, null) ?: NUM_OF_ITEMS_IN_PAGE.toString()
            mApplication.putImageProperty(RPP, rpp)

            val imageSize = pref.getString(PhotoViewerConfig.PREF_IMAGE_SIZE, null) ?: DEFAULT_IMAGE_SIZE
            mApplication.putImageProperty(IMAGE_SIZES, imageSize)

            val only = pref.getString(PhotoViewerConfig.PREF_ONLY, null) ?: category
            mApplication.putImageProperty(ONLY, only)

            mApplication.putImageProperty(CONSUMER_KEY, consumerKey)
        }

        (activity as MainActivity).updateActionBarTitle()
    }

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)
        try {
            mListener = activity as OnLoadingListener
        } catch (e: ClassCastException) {
            throw ClassCastException("$activity must implement OnLoadingListener")
        }
    }

    override fun onResume() {
        if (DEBUG) {
            Log.d(TAG, "onResume()")
        }

        super.onResume()
    }

    override fun onPause() {
        if (DEBUG) {
            Log.d(TAG, "onPause()")
        }

        super.onPause()
    }

    override fun onSuccess(obj: JSONObject) {
        Toast.makeText(activity, "Connection success!!!", Toast.LENGTH_SHORT).show()

        // Pixabay 는 검색 결과 중 앞의 totalHits 개(최대 500)까지만 준다.
        val totalItems = obj.optInt("totalHits")
        val totalPages = (totalItems + NUM_OF_ITEMS_IN_PAGE - 1) / NUM_OF_ITEMS_IN_PAGE

        mApplication.totalItems = totalItems
        mApplication.totalPages = totalPages
        mApplication.requestedPage = 1

        PhotoViewerUtils.parseJSONObjectToImageInfo(mApplication, obj, 1)

        mListener?.onLoadingSuccess()
    }

    override fun onFail() {
        Toast.makeText(activity, "Network connection fail!!!", Toast.LENGTH_SHORT).show()

        mListener?.onLoadingFail()
    }

    companion object {
        private const val CLASS = "LoadingFragment"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
