package com.gomdev.gomPhotoViewer

import android.os.AsyncTask
import android.util.Log
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.URL

/**
 * Created by gomdev on 15. 5. 19..
 */
open class URLExecutionTask(private val mDelegate: Delegate) : AsyncTask<Any, Void, JSONObject?>() {

    interface Delegate {
        fun onSuccess(obj: JSONObject)

        fun onFail()
    }

    override fun doInBackground(vararg params: Any): JSONObject? {
        val urlString = params[0] as String

        var connection: HttpURLConnection? = null
        var obj: JSONObject? = null
        try {
            val url = URL(urlString.replace(" ", "%20"))

            connection = url.openConnection() as HttpURLConnection

            connection.connectTimeout = 5000

            val statusCode = connection.responseCode
            if (statusCode == HttpURLConnection.HTTP_OK) {
                val inputStream: InputStream = BufferedInputStream(connection.inputStream)
                obj = convertInputStreamToJSONObject(inputStream)
            } else {
                Log.e(TAG, "doInBackground() statusCode=" + statusCode + " msg=" + connection.responseMessage)
                return null
            }

        } catch (e: MalformedURLException) {
            e.printStackTrace()
        } catch (e: SocketTimeoutException) {
            e.printStackTrace()

            Log.e(TAG, "doInBackground() SocketTimeoutException!!")
            return null
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            connection?.disconnect()
        }

        return obj
    }

    private fun convertInputStreamToJSONObject(inputStream: InputStream): JSONObject? {
        val bufferedReader = BufferedReader(InputStreamReader(inputStream))
        var result = ""
        var line = bufferedReader.readLine()
        while (line != null) {
            result += line
            line = bufferedReader.readLine()
        }

        /* Close Stream */
        inputStream.close()

        var obj: JSONObject? = null
        try {
            obj = JSONObject(result)
        } catch (e: JSONException) {
            e.printStackTrace()
        }

        return obj
    }

    override fun onPostExecute(result: JSONObject?) {
        if (result == null) {
            mDelegate.onFail()
        } else {
            mDelegate.onSuccess(result)
        }
    }

    companion object {
        private const val CLASS = "URLExecutionTask"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
