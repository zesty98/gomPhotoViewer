package com.gomdev.gomPhotoViewer

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.http.AndroidHttpClient
import android.util.Log
import android.widget.ImageView
import org.apache.http.HttpStatus
import org.apache.http.client.HttpClient
import org.apache.http.client.methods.HttpGet
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.lang.ref.WeakReference
import java.util.concurrent.Executors
import java.util.concurrent.ThreadPoolExecutor

/**
 * Created by gomdev on 15. 5. 19..
 */
class ImageDownloader_backup(private val mContext: Context, imageDownloadListener: ImageDownloadListener?) {

    interface ImageDownloadListener {
        fun onImageDownloaded(imageInfo: ImageInfo, bitmap: Bitmap)
    }

    private val mListeners = ArrayList<WeakReference<ImageDownloadListener>>()

    private var mApplication: PhotoViewerApplication? = null
    private val mExecutor: ThreadPoolExecutor = Executors.newFixedThreadPool(CPU_COUNT * 2) as ThreadPoolExecutor

    init {
        if (imageDownloadListener != null) {
            mListeners.add(WeakReference(imageDownloadListener))
        }
    }

    fun cancelAll() {
        Log.d(TAG, "cancleAll() >>> purge()")
        mExecutor.purge()
        mListeners.clear()
    }

    fun setApplication(application: PhotoViewerApplication) {
        mApplication = application
    }

    fun addDelegate(imageDownloadListener: ImageDownloadListener?) {
        if (imageDownloadListener != null) {
            mListeners.add(WeakReference(imageDownloadListener))
        }
    }

    fun download(imageInfo: ImageInfo?, imageView: ImageView) {
        Log.d(TAG, "download() imageInfo=$imageInfo")
        // State sanity: url is guaranteed to never be null in DownloadedDrawable and cache keys.
        if (imageInfo == null) {
            imageView.setImageDrawable(sDummyDrawable)
            return
        }

        val url = if (imageInfo.mIsDetailView) {
            imageInfo.mImageUrl[1]
        } else {
            imageInfo.mImageUrl[0]
        }

        if (cancelPotentialDownload(url, imageView)) {
            val task = ImageDownloadTask(imageView, imageInfo)
            val downloadedDrawable = DownloadedDrawable(task)
            imageView.setImageDrawable(downloadedDrawable)
            mExecutor.execute(task)
        }
    }

    private fun cancelPotentialDownload(url: String?, imageView: ImageView): Boolean {
        val bitmapDownloaderTask = getImageDownloadTask(imageView)

        if (bitmapDownloaderTask != null) {
            val bitmapUrl = bitmapDownloaderTask.mURL
            if (bitmapUrl == null || bitmapUrl != url) {
                mExecutor.remove(bitmapDownloaderTask)
            } else {
                // The same URL is already being downloaded.
                return false
            }
        }
        return true
    }

    class FlushedInputStream(inputStream: InputStream?) : FilterInputStream(inputStream) {

        @Throws(IOException::class)
        override fun skip(n: Long): Long {
            var totalBytesSkipped = 0L
            while (totalBytesSkipped < n) {
                var bytesSkipped = `in`.skip(n - totalBytesSkipped)
                if (bytesSkipped == 0L) {
                    val b = read()
                    if (b < 0) {
                        break  // we reached EOF
                    } else {
                        bytesSkipped = 1 // we read one byte
                    }
                }
                totalBytesSkipped += bytesSkipped
            }
            return totalBytesSkipped
        }
    }

    inner class ImageDownloadTask(imageView: ImageView, private val mImageInfo: ImageInfo) : Runnable {

        private val mImageViewReference = WeakReference(imageView)
        val mURL: String? = if (mImageInfo.mIsDetailView) {
            mImageInfo.mImageUrl[1]
        } else {
            mImageInfo.mImageUrl[0]
        }

        override fun run() {
            val bitmap = downloadBitmap(mURL)

            if (bitmap != null && mListeners.size != 0) {
                synchronized(ImageDownloader_backup::class.java) {
                    (mContext as Activity).runOnUiThread {
                        val size = mListeners.size
                        for (i in 0 until size) {
                            val imageDownloadListener = mListeners[i].get()
                            imageDownloadListener?.onImageDownloaded(mImageInfo, bitmap)
                        }
                    }
                }
            }

            if (bitmap != null) {
                val imageView = mImageViewReference.get()
                val imageDownloadTask = getImageDownloadTask(imageView)
                // Change bitmap only if this process is still associated with it
                // Or if we don't use any bitmap to task association (NO_DOWNLOADED_DRAWABLE mode)
                if (imageView != null && this === imageDownloadTask) {
                    (mContext as Activity).runOnUiThread { imageView.setImageBitmap(bitmap) }

                }
            }
        }
    }

    class DownloadedDrawable(imageDownloadTask: ImageDownloadTask) : ColorDrawable(Color.BLACK) {
        private val mImageDownloadTaskRef = WeakReference(imageDownloadTask)

        fun getBitmapDownloaderTask(): ImageDownloadTask? {
            return mImageDownloadTaskRef.get()
        }
    }

    companion object {
        private const val CLASS = "ImageDownloader"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG

        private val CPU_COUNT = Runtime.getRuntime().availableProcessors()

        private val sDummyDrawable = ColorDrawable(Color.BLACK)

        private fun downloadBitmap(url: String?): Bitmap? {
            val IO_BUFFER_SIZE = 4 * 1024

            // AndroidHttpClient is not allowed to be used from the main thread
            val client: HttpClient = AndroidHttpClient.newInstance("Android")
            val getRequest = HttpGet(url)

            try {
                val response = client.execute(getRequest)
                val statusCode = response.statusLine.statusCode
                if (statusCode != HttpStatus.SC_OK) {
                    Log.w("ImageDownloader", "Error " + statusCode +
                            " while retrieving bitmap from " + url)
                    return null
                }

                val entity = response.entity
                if (entity != null) {
                    var inputStream: InputStream? = null
                    try {
                        inputStream = entity.content
                        // return BitmapFactory.decodeStream(inputStream);
                        // Bug on slow connections, fixed in future release.
                        val bitmap = synchronized(ImageDownloader_backup::class.java) {
                            BitmapFactory.decodeStream(FlushedInputStream(inputStream))
                        }
                        return bitmap
                    } finally {
                        inputStream?.close()
                        entity.consumeContent()
                    }
                }
            } catch (e: IOException) {
                getRequest.abort()
                Log.w(TAG, "I/O error while retrieving bitmap from $url", e)
            } catch (e: IllegalStateException) {
                getRequest.abort()
                Log.w(TAG, "Incorrect URL: $url")
            } catch (e: Exception) {
                getRequest.abort()
                Log.w(TAG, "Error while retrieving bitmap from $url", e)
            } finally {
                if (client is AndroidHttpClient) {
                    client.close()
                }
            }
            return null
        }

        private fun getImageDownloadTask(imageView: ImageView?): ImageDownloadTask? {
            if (imageView != null) {
                val drawable = imageView.drawable
                if (drawable is DownloadedDrawable) {
                    return drawable.getBitmapDownloaderTask()
                }
            }
            return null
        }
    }
}
