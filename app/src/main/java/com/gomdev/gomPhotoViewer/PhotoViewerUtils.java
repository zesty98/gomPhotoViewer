package com.gomdev.gomPhotoViewer;

import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.DETAIL_IMAGE_SIZE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.HAS_NEXT;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.LIMIT;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.NUM_OF_ITEMS_IN_PAGE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.PAGE;
import static com.gomdev.gomPhotoViewer.PhotoViewerConfig.PHOTOS;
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
        String urlString = new StringBuilder(PhotoViewerConfig.HOST)
                .append("/v2/list?")
                .append(PAGE)
                .append("=")
                .append(String.valueOf(pageNumber))
                .append("&")
                .append(LIMIT)
                .append("=")
                .append(NUM_OF_ITEMS_IN_PAGE)
                .toString();

        Log.d(TAG, "makeURL() url=" + urlString);
        return urlString;
    }

    static void parseJSONObjectToImageInfo(PhotoViewerApplication application, JSONObject object, int pageNumber) {
        // 목록을 못 받으면 null 이다(ImageListDownloadTask 는 실패해도 이 메서드를 부른다).
        if (object == null) {
            return;
        }

        JSONArray photos = object.optJSONArray(PHOTOS);

        for (int i = 0; i < photos.length(); i++) {
            JSONObject photo = photos.optJSONObject(i);

            ImageInfo imageInfo = new ImageInfo();

            imageInfo.mID = photo.optInt("id");
            imageInfo.mName = photo.optString("author");
            imageInfo.mWidth = photo.optInt("width");
            imageInfo.mHeight = photo.optInt("height");

            imageInfo.mRequestSize[0] = THUMBNAIL_SIZE;
            imageInfo.mImageUrl[0] = makeImageURL(imageInfo.mID, THUMBNAIL_SIZE, THUMBNAIL_SIZE);

            // 원본은 5000px 안팎이라 긴 변을 DETAIL_IMAGE_SIZE 로 줄여 받는다(더 작으면 그대로).
            float scale = Math.min(1f,
                    (float) DETAIL_IMAGE_SIZE / Math.max(imageInfo.mWidth, imageInfo.mHeight));
            imageInfo.mRequestSize[1] = DETAIL_IMAGE_SIZE;
            imageInfo.mImageUrl[1] = makeImageURL(imageInfo.mID,
                    Math.round(imageInfo.mWidth * scale), Math.round(imageInfo.mHeight * scale));

            imageInfo.mPageNumber = pageNumber;

            application.addImageInfo(imageInfo);
        }
    }

    private static String makeImageURL(int id, int width, int height) {
        return PhotoViewerConfig.HOST + "/id/" + id + "/" + width + "/" + height;
    }

    // Lorem Picsum 은 전체 개수를 주지 않는다. 다음 페이지가 있으면 그 페이지만큼 자리를 미리 잡아 두고,
    // 마지막 페이지를 받으면 실제 개수로 맞춘다. 마지막 다음의 빈 페이지는 개수를 바꾸지 않는다.
    // 화면(GridView · ViewPager)이 읽는 값이라 메인 스레드에서 부른다.
    static void updateTotalItems(PhotoViewerApplication application, JSONObject object, int pageNumber) {
        if (object == null) {
            return;
        }

        int numOfPhotos = object.optJSONArray(PHOTOS).length();
        if (numOfPhotos == 0) {
            return;
        }

        int totalItems = (pageNumber - 1) * NUM_OF_ITEMS_IN_PAGE + numOfPhotos;
        if (object.optBoolean(HAS_NEXT)) {
            // 페이지가 순서대로 오지 않아도 줄어들지 않게 한다.
            totalItems = Math.max(application.getTotalItems(), totalItems + NUM_OF_ITEMS_IN_PAGE);
        }

        application.setTotalItems(totalItems);
    }
}
