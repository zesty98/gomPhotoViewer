package com.gomdev.gomPhotoViewer

import android.content.Context
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.util.Log
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.CATEGORY
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES_EDITORS_CHOICE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES_POPULAR
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.LARGE_IMAGE_SIZE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.NUM_OF_ITEMS_IN_PAGE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.ONLY
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.ORDER
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.PAGE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.PER_PAGE
import com.gomdev.gomPhotoViewer.PhotoViewerConfig.THUMBNAIL_SIZE
import org.json.JSONObject

/**
 * Created by gomdev on 15. 5. 20..
 */
object PhotoViewerUtils {
    private const val CLASS = "PhotoViewerUtils"
    private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
    private const val DEBUG = PhotoViewerConfig.DEBUG

    private val sBroadcastReceiver = NetworkBroadcastReceiver()

    fun isNetworkConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetworkInfo = connectivityManager.activeNetworkInfo

        return activeNetworkInfo != null && activeNetworkInfo.isConnected
    }

    fun registerReceiver(context: Context) {
        val intentFilter = IntentFilter()
        intentFilter.addAction(ConnectivityManager.CONNECTIVITY_ACTION)
        intentFilter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
        context.registerReceiver(sBroadcastReceiver, intentFilter)
    }

    fun unregisterReceiver(context: Context) {
        context.unregisterReceiver(sBroadcastReceiver)
    }

    fun makeURL(application: PhotoViewerApplication, pageNumber: Int): String {
        val feature = application.getImageProperty(FEATURES)

        val query = StringBuilder("image_type=photo")
            .append("&")
            .append(CATEGORY)
            .append("=")
            .append(application.getImageProperty(ONLY))
            .append("&")
            .append(PER_PAGE)
            .append("=")
            .append(NUM_OF_ITEMS_IN_PAGE)
            .append("&")
            .append(PAGE)
            .append("=")
            .append(pageNumber)

        // 에디터 추천은 정렬이 아니라 따로 거는 조건이라 인기순으로 정렬한다.
        if (FEATURES_EDITORS_CHOICE == feature) {
            query.append("&editors_choice=true&").append(ORDER).append("=").append(FEATURES_POPULAR)
        } else {
            query.append("&").append(ORDER).append("=").append(feature)
        }

        // API 키가 logcat 에 남지 않도록 키를 뺀 부분만 찍는다.
        Log.d(TAG, "makeURL() $query")

        return PhotoViewerConfig.HOST + "?key=" + BuildConfig.PIXABAY_API_KEY + "&" + query
    }

    fun parseJSONObjectToImageInfo(application: PhotoViewerApplication, obj: JSONObject?, pageNumber: Int) {
        // 목록을 못 받으면 null 이다(ImageListDownloadTask 는 실패해도 이 메서드를 부른다).
        if (obj == null) {
            return
        }

        val photos = obj.optJSONArray("hits") ?: return

        for (i in 0 until photos.length()) {
            val photo = photos.optJSONObject(i) ?: continue

            val imageInfo = ImageInfo()

            imageInfo.mID = photo.optInt("id")
            // 사진 출처를 알 수 있게 작가 이름을 쓴다(상세 화면 제목).
            imageInfo.mName = photo.optString("user")
            imageInfo.mWidth = photo.optInt("imageWidth")
            imageInfo.mHeight = photo.optInt("imageHeight")

            imageInfo.mRequestSize[0] = THUMBNAIL_SIZE
            imageInfo.mImageUrl[0] = photo.optString("webformatURL").replace("_640", "_$THUMBNAIL_SIZE")

            imageInfo.mRequestSize[1] = LARGE_IMAGE_SIZE
            imageInfo.mImageUrl[1] = photo.optString("largeImageURL")

            imageInfo.mPageNumber = pageNumber

            application.addImageInfo(imageInfo)
        }
    }
}
