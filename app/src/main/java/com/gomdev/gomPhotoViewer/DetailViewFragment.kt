package com.gomdev.gomPhotoViewer

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import org.json.JSONObject
import java.util.LinkedList
import java.util.concurrent.Future

/**
 * Created by gomdev on 15. 5. 25..
 */
class DetailViewFragment : Fragment(), ImageDownloader.ImageDownloadListener {

    private var mImageInfo: ImageInfo? = null
    private lateinit var mImageView: CustomImageView
    private var mProgressBar: ProgressBar? = null
    private var mImageDownloader: ImageDownloader? = null

    @Volatile
    private var mIsBlockLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mImageInfo = arguments?.getSerializable(IMAGE_DATA_EXTRA) as ImageInfo?

        if (DEBUG) {
            Log.d(TAG, "onCreate() imageInfo=" + mImageInfo?.mID)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        if (DEBUG) {
            Log.d(TAG, "onCreateView() imageInfo=" + mImageInfo?.mID)
        }

        // Inflate and locate the main ImageView
        val v = inflater.inflate(R.layout.fragment_detail_view, container, false)
        mImageView = v.findViewById(R.id.detail)
        mImageView.tag = ""

        val progressBar = v.findViewById<ProgressBar>(R.id.detail_progressbar)
        progressBar.visibility = View.VISIBLE
        mProgressBar = progressBar

        mImageDownloader = (activity as DetailViewActivity).imageDownloader

        blockTouchEventIfDownloadingImageList()

        download()

        downloadImageListIfNeeeded()


        // Pass clicks on the ImageView to the parent activity to handle
        val activity = activity
        if (activity is View.OnClickListener) {
            mImageView.setOnClickListener(activity)
        }

        return v
    }

    private fun downloadImageListIfNeeeded() {
        val imageInfo = mImageInfo ?: return
        val application = requireActivity().application as PhotoViewerApplication
        val loadedPageNumber = application.lastLoadedPage
        val nextPageNumber = imageInfo.mPageNumber + 1
        if (nextPageNumber > loadedPageNumber) {
            loadNextPage(nextPageNumber)
            mIsBlockLoading = true
        }
    }

    private fun blockTouchEventIfDownloadingImageList() {
        val activity = activity as DetailViewActivity
        val pager = activity.findViewById<ViewPager>(R.id.pager)
        pager.setOnTouchListener { _, motionEvent ->
            val action = motionEvent.action
            mIsBlockLoading && action == MotionEvent.ACTION_DOWN
        }
    }

    private fun download() {
        mImageInfo?.mIsDetailView = true

        val imageDownloader = mImageDownloader
        if (imageDownloader == null) {
            Log.d(TAG, "download() mImageDownloader is null")
        }
        val future = imageDownloader?.download(mImageInfo, mImageView, this)

        if (future != null) {
            sFutureMap.offer(future)
            if (sFutureMap.size > 5) {
                val f = sFutureMap.poll()
                f?.cancel(true)
            }
        }

        mImageInfo?.mIsDetailView = false
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        if (DEBUG) {
            Log.d(TAG, "onActivityCreated() imageInfo=" + mImageInfo?.mID)
        }

        super.onActivityCreated(savedInstanceState)

        // Pass clicks on the ImageView to the parent activity to handle
        val activity = activity
        if (activity is View.OnClickListener) {
            mImageView.setOnClickListener(activity)
        }
    }

    private fun loadNextPage(pageNumber: Int) {
        val application = requireActivity().application as PhotoViewerApplication

        val urlString = PhotoViewerUtils.makeURL(application, pageNumber)

        application.requestedPage = pageNumber

        val task = ImageListDownloadTask(object : URLExecutionTask.Delegate {

            override fun onSuccess(obj: JSONObject) {
                val activity = this@DetailViewFragment.activity
                if (activity != null) {
                    Toast.makeText(activity, "onSuccess() pageNumber=$pageNumber", Toast.LENGTH_SHORT).show()
                    synchronized(this) {
                        mIsBlockLoading = false
                    }
                }
            }

            override fun onFail() {
                Log.d(TAG, "onFail()")
            }

        }, application, pageNumber)
        task.execute(urlString)
    }

    override fun onResume() {
        if (DEBUG) {
            Log.d(TAG, "onResume() imageInfo=" + mImageInfo?.mID)
        }

        super.onResume()
    }

    override fun onPause() {
        if (DEBUG) {
            Log.d(TAG, "onPause() imageInfo=" + mImageInfo?.mID)
        }

        super.onPause()
    }

    override fun onImageDownloaded(imageInfo: ImageInfo, bitmap: Bitmap) {
        mProgressBar?.visibility = View.INVISIBLE
    }

    companion object {
        private const val CLASS = "DetailViewFragment"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = true//PhotoViewerConfig.DEBUG

        private const val IMAGE_DATA_EXTRA = "extra_image_data"

        private val sFutureMap = LinkedList<Future<Bitmap?>>()

        fun newInstance(imageInfo: ImageInfo?): DetailViewFragment {
            if (DEBUG) {
                Log.d(TAG, "newInstance() imageInfo=" + imageInfo?.mID)
            }

            val f = DetailViewFragment()

            val args = Bundle()
            args.putSerializable(IMAGE_DATA_EXTRA, imageInfo)
            f.arguments = args

            return f
        }
    }
}
