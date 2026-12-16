package com.gomdev.gomPhotoViewer;

import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.CATEGORY;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES_EDITORS_CHOICE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.FEATURES_POPULAR;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.LARGE_IMAGE_SIZE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.NUM_OF_ITEMS_IN_PAGE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.ONLY;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.ORDER;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.PAGE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.PER_PAGE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.THUMBNAIL_SIZE;

/**
 * Created by gomdev on 15. 5. 20..
 */
public class PhotoViewerUtils {
    private static final String CLASS = "PhotoViewerUtils";
    private static final String TAG = PhotoViewerConfig.TAG + "_" + CLASS;
    private static final boolean DEBUG = PhotoViewerConfig.DEBUG;

    private static NetworkBroadcastReceiver sBroadcastReceiver = new NetworkBroadcastReceiver();

    private PhotoViewerUtils() {

    }

    static boolean isNetworkConnected(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();

        if (activeNetworkInfo != null && activeNetworkInfo.isConnected() == true) {
            return true;
        }

        return false;
    }

    static void registerReceiver(Context context) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        intentFilter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        context.registerReceiver(sBroadcastReceiver, intentFilter);
    }

    static void unregisterReceiver(Context context) {
        context.unregisterReceiver(sBroadcastReceiver);
    }

    static String makeURL(PhotoViewerApplication application, int pageNumber) {
        String feature = application.getImageProperty(FEATURES);

        StringBuilder query = new StringBuilder("image_type=photo")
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
                .append(String.valueOf(pageNumber));

        // 에디터 추천은 정렬이 아니라 따로 거는 조건이라 인기순으로 정렬한다.
        if (FEATURES_EDITORS_CHOICE.equals(feature)) {
            query.append("&editors_choice=true&").append(ORDER).append("=").append(FEATURES_POPULAR);
        } else {
            query.append("&").append(ORDER).append("=").append(feature);
        }

        // API 키가 logcat 에 남지 않도록 키를 뺀 부분만 찍는다.
        Log.d(TAG, "makeURL() " + query);

        return PhotoViewerConfig.HOST + "?key=" + BuildConfig.PIXABAY_API_KEY + "&" + query;
    }

    static void parseJSONObjectToImageInfo(PhotoViewerApplication application, JSONObject object, int pageNumber) {
        // 목록을 못 받으면 null 이다(ImageListDownloadTask 는 실패해도 이 메서드를 부른다).
        if (object == null) {
            return;
        }

        JSONArray photos = object.optJSONArray("hits");

        for (int i = 0; i < photos.length(); i++) {
            JSONObject photo = photos.optJSONObject(i);

            ImageInfo imageInfo = new ImageInfo();

            imageInfo.mID = photo.optInt("id");
            // 사진 출처를 알 수 있게 작가 이름을 쓴다(상세 화면 제목).
            imageInfo.mName = photo.optString("user");
            imageInfo.mWidth = photo.optInt("imageWidth");
            imageInfo.mHeight = photo.optInt("imageHeight");

            imageInfo.mRequestSize[0] = THUMBNAIL_SIZE;
            imageInfo.mImageUrl[0] = photo.optString("webformatURL").replace("_640", "_" + THUMBNAIL_SIZE);

            imageInfo.mRequestSize[1] = LARGE_IMAGE_SIZE;
            imageInfo.mImageUrl[1] = photo.optString("largeImageURL");

            imageInfo.mPageNumber = pageNumber;

            application.addImageInfo(imageInfo);
        }
    }
}
