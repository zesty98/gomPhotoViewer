package com.gomdev.gomPhotoViewer

import org.json.JSONObject

/**
 * Created by gomdev on 15. 5. 22..
 */
class ImageListDownloadTask(
    delegate: URLExecutionTask.Delegate,
    private val mApplication: PhotoViewerApplication,
    private val mPageNumber: Int
) : URLExecutionTask(delegate) {

    override fun doInBackground(vararg params: Any): JSONObject? {
        val obj = super.doInBackground(*params)

        PhotoViewerUtils.parseJSONObjectToImageInfo(mApplication, obj, mPageNumber)

        mApplication.lastLoadedPage = mPageNumber

        return obj
    }

    companion object {
        private const val CLASS = "ImageListDownloadTask"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
