package com.gomdev.gomPhotoViewer;

import android.os.AsyncTask;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.URL;

/**
 * Created by gomdev on 15. 5. 19..
 */
public class URLExecutionTask extends AsyncTask<Object, Void, JSONObject> {
    private static final String CLASS = "URLExecutionTask";
    private static final String TAG = PhotoViewerConfig.TAG + "_" + CLASS;
    private static final boolean DEBUG = PhotoViewerConfig.DEBUG;

    public interface Delegate {
        void onSuccess(JSONObject object);

        void onFail();
    }

    private final Delegate mDelegate;

    public URLExecutionTask(Delegate delegate) {
        mDelegate = delegate;
    }

    @Override
    protected JSONObject doInBackground(Object... params) {
        final String urlString = (String) params[0];

        HttpURLConnection connection = null;
        JSONObject obj = null;
        try {
            URL url = new URL(urlString.replace(" ", "%20"));

            connection = (HttpURLConnection) url.openConnection();

            connection.setConnectTimeout(5000);

            int statusCode = connection.getResponseCode();
            if (statusCode == HttpURLConnection.HTTP_OK) {
                InputStream in = new BufferedInputStream(connection.getInputStream());
                obj = convertInputStreamToJSONObject(in, connection.getHeaderField("Link"));
            } else {
                Log.e(TAG, "doInBackground() statusCode=" + statusCode + " msg=" + connection.getResponseMessage());
                return null;
            }

        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (SocketTimeoutException e) {
            e.printStackTrace();

            Log.e(TAG, "doInBackground() SocketTimeoutException!!");
            return null;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }

        return obj;
    }

    // Lorem Picsum 목록은 사진 배열만 주고, 다음 페이지가 있는지는 Link 헤더(rel="next")로 알려 준다.
    // 둘을 묶어 {"photos": [...], "has_next": true|false} 로 돌려준다.
    private JSONObject convertInputStreamToJSONObject(InputStream inputStream, String link) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line = "";
        String result = "";
        while ((line = bufferedReader.readLine()) != null) {
            result += line;
        }

        /* Close Stream */
        if (null != inputStream) {
            inputStream.close();
        }

        try {
            JSONObject object = new JSONObject();
            object.put(PhotoViewerConfig.PHOTOS, new JSONArray(result));
            object.put(PhotoViewerConfig.HAS_NEXT, link != null && link.contains("rel=\"next\""));
            return object;
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected void onPostExecute(JSONObject object) {
        if (object == null) {
            mDelegate.onFail();
        } else {
            mDelegate.onSuccess(object);
        }
    }
}
