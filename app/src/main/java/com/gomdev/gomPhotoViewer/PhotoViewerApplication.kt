package com.gomdev.gomPhotoViewer

import android.app.Application
import android.net.http.HttpResponseCache
import android.util.Log
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/**
 * Created by gomdev on 15. 5. 20..
 */
class PhotoViewerApplication : Application() {

    private val mReceiver: NetworkBroadcastReceiver? = null
    var imageCache: ImageCache? = null
    private lateinit var mImageProperties: ConcurrentHashMap<String, String>

    private val mImageInfos = arrayOfNulls<ImageInfo>(PhotoViewerConfig.MAX_NUM_OF_CONTAINER)
    private var mIndex = 0
    private var mLoopingCount = 0

    var consumerKey: String? = null
    var totalItems = 0
    var totalPages = 0
    var requestedPage = 0
    var lastLoadedPage = 0

    override fun onCreate() {
        super.onCreate()

        // Pixabay 는 API 응답을 24시간 캐시하라고 요구한다. 응답의 Cache-Control(max-age=86400)을
        // 따르는 HTTP 캐시를 켜 두면 URLExecutionTask(HttpURLConnection)가 같은 요청을 캐시에서 읽는다.
        try {
            HttpResponseCache.install(File(cacheDir, "http"), 10L * 1024 * 1024)
        } catch (e: IOException) {
            Log.w(TAG, "onCreate() HttpResponseCache is not installed", e)
        }

        mImageProperties = ConcurrentHashMap()
    }

    fun getImageProperty(key: String): String? {
        return mImageProperties[key]
    }

    fun putImageProperty(key: String, value: String) {
        mImageProperties[key] = value
    }

    fun clearImageInfo() {
        mIndex = 0
        requestedPage = 0
        lastLoadedPage = 0
        mLoopingCount = 0

        for (i in 0 until PhotoViewerConfig.MAX_NUM_OF_CONTAINER) {
            mImageInfos[i] = null
        }
    }

    fun addImageInfo(imageInfo: ImageInfo) {
        if (mIndex >= PhotoViewerConfig.MAX_NUM_OF_CONTAINER) {
            mIndex = 0
            ++mLoopingCount
        }

        mImageInfos[mIndex++] = imageInfo
    }

    fun getImageInfo(position: Int): ImageInfo? {
        val index = position % PhotoViewerConfig.MAX_NUM_OF_CONTAINER

        return mImageInfos[index]
    }

    companion object {
        private const val CLASS = "PhotoViewerApplication"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
