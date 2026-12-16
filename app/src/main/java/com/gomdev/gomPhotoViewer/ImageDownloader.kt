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
import java.util.WeakHashMap
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.ThreadPoolExecutor

/**
 * Created by gomdev on 15. 5. 19..
 */
class ImageDownloader(private val mContext: Context) {

    interface ImageDownloadListener {
        fun onImageDownloaded(imageInfo: ImageInfo, bitmap: Bitmap)
    }

    private var mApplication: PhotoViewerApplication? = null
    private val mExecutor: ThreadPoolExecutor = Executors.newFixedThreadPool(CPU_COUNT + 1) as ThreadPoolExecutor

    private val mTasks = WeakHashMap<ImageDownloadTask, Future<Bitmap?>>()

    private var mIsDestroyed = false

    fun destroy() {
        if (DEBUG) {
            Log.d(TAG, "destroy()")
        }

        cancelAll()
        mExecutor.shutdown()

        mIsDestroyed = true
    }

    fun cancelAll() {
        if (DEBUG) {
            Log.d(TAG, "cancelAll()")
        }

        val set = mTasks.keys
        for (task in set) {
            mTasks[task]?.cancel(true)
        }
        mTasks.clear()
    }

    fun setApplication(application: PhotoViewerApplication) {
        mApplication = application
    }

    fun download(imageInfo: ImageInfo?, imageView: ImageView, listener: ImageDownloadListener): Future<Bitmap?>? {
        if (mIsDestroyed) {
            return null
        }

        var future: Future<Bitmap?>? = null

        if (imageInfo == null) {
            return future
        }

        val url = if (imageInfo.mIsDetailView) {
            imageInfo.mImageUrl[1]
        } else {
            imageInfo.mImageUrl[0]
        }

        if (cancelPotentialDownload(url, imageView)) {
            val task = ImageDownloadTask(imageView, imageInfo, listener)
            val downloadedDrawable = DownloadedDrawable(task)
            imageView.setImageDrawable(downloadedDrawable)
            val submitted = mExecutor.submit(task)
            mTasks[task] = submitted
            future = submitted
        }

        return future
    }

    private fun cancelPotentialDownload(url: String?, imageView: ImageView): Boolean {
        val bitmapDownloaderTask = getImageDownloadTask(imageView)

        if (bitmapDownloaderTask != null) {
            val bitmapUrl = bitmapDownloaderTask.mURL
            if (bitmapUrl == null || bitmapUrl != url) {
                val future = mTasks[bitmapDownloaderTask]
                future?.cancel(true)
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

    inner class ImageDownloadTask(
        imageView: ImageView,
        private val mImageInfo: ImageInfo,
        listener: ImageDownloadListener
    ) : Callable<Bitmap?> {

        private val mImageViewRef = WeakReference(imageView)
        private val mListenerRef = WeakReference(listener)
        val mURL: String? = if (mImageInfo.mIsDetailView) {
            mImageInfo.mImageUrl[1]
        } else {
            mImageInfo.mImageUrl[0]
        }

        @Throws(Exception::class)
        override fun call(): Bitmap? {
            if (mIsDestroyed) {
                return null
            }

            val bitmap = downloadBitmap(mURL, 0)

            if (mIsDestroyed) {
                return null
            }

            if (bitmap != null && !mIsDestroyed) {
                val imageView = mImageViewRef.get()
                val imageDownloadTask = getImageDownloadTask(imageView)
                // Change bitmap only if this process is still associated with it
                // Or if we don't use any bitmap to task association (NO_DOWNLOADED_DRAWABLE mode)
                if (imageView != null && this === imageDownloadTask) {
                    (mContext as Activity).runOnUiThread {
                        imageView.setImageBitmap(bitmap)

                        val listener = mListenerRef.get()
                        if (listener != null && !mIsDestroyed) {
                            listener.onImageDownloaded(mImageInfo, bitmap)
                        }
                    }
                }
            }

            return bitmap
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

        // Pixabay 이미지 서버는 여러 장을 한꺼번에 받으면 가끔 429(Retry-After: 0)를 돌려준다.
        // 조금 기다렸다가 다시 받으면 받아진다.
        private const val SC_TOO_MANY_REQUESTS = 429
        private const val MAX_RETRY_COUNT = 3
        private const val RETRY_DELAY_MS = 500L

        private fun downloadBitmap(url: String?, retryCount: Int): Bitmap? {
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
                    if (statusCode == SC_TOO_MANY_REQUESTS && retryCount < MAX_RETRY_COUNT) {
                        // 받지 않은 응답이 연결을 잡고 있지 않도록 끊고 다시 받는다.
                        // 기다리는 중에 취소되면(cancel(true)) sleep 이 InterruptedException 을 던져 그만 받는다.
                        getRequest.abort()
                        Thread.sleep(RETRY_DELAY_MS * (retryCount + 1))
                        return downloadBitmap(url, retryCount + 1)
                    }
                    return null
                }

                val entity = response.entity
                if (entity != null) {
                    var inputStream: InputStream? = null
                    try {
                        inputStream = entity.content
                        // return BitmapFactory.decodeStream(inputStream);
                        // Bug on slow connections, fixed in future release.
                        val bitmap = synchronized(ImageDownloader::class.java) {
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
