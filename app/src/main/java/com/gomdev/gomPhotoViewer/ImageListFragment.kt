package com.gomdev.gomPhotoViewer

import android.app.Activity
import android.app.ActivityOptions
import android.app.Fragment
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.ImageView
import android.widget.Toast
import com.gomdev.gles.GLESUtils
import org.json.JSONObject
import java.lang.ref.WeakReference
import java.util.LinkedList

class ImageListFragment : Fragment(), ImageDownloader.ImageDownloadListener {

    private lateinit var mApplication: PhotoViewerApplication

    private var mImageCache: ImageCache? = null
    private lateinit var mImageDownloader: ImageDownloader
    private lateinit var mAdapter: PhotoGridAdapter
    private var mGridView: GridView? = null

    private var mNumOfColumns = 3
    private var mSpacing = 0
    private var mWidth = 0

    @Volatile
    private var mIsBlockLoading = false

    private var mCurrentLoadingPage = 0

    private val mTasks = LinkedList<WeakReference<ImageListDownloadTask>>()

    fun cancelAll() {
        for (taskRef in mTasks) {
            val task = taskRef.get()
            task?.cancel(true)
        }

        mCurrentLoadingPage = 0
        mIsBlockLoading = false
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        if (DEBUG) {
            Log.d(TAG, "onCreateView()")
        }

        mApplication = activity.application as PhotoViewerApplication
        mImageCache = ImageCache.getInstance(fragmentManager, PhotoViewerConfig.CACHE_SIZE_IN_KB)
        mApplication.imageCache = mImageCache
        mImageDownloader = ImageDownloader(activity)

        mImageDownloader.setApplication(mApplication)

        val rootView = inflater.inflate(R.layout.fragment_photolist, container,
                false)

        val activity = activity

        mSpacing = GLESUtils.getPixelFromDpi(activity, SPACING.toFloat())
        mWidth = activity.resources.displayMetrics.widthPixels

        mAdapter = PhotoGridAdapter(activity)

        val gridView = rootView.findViewById<GridView>(R.id.gridview)
        mGridView = gridView
        gridView.adapter = mAdapter
        gridView.setOnTouchListener { _, _ -> mIsBlockLoading }

        val res = activity.resources
        var columnWidth = res.getDimensionPixelSize(R.dimen.gridview_column_width)
        val numOfColumns = mWidth / (columnWidth + mSpacing)
        mNumOfColumns = numOfColumns

        columnWidth = (mWidth - mSpacing * (mNumOfColumns + 1)) / mNumOfColumns

        gridView.columnWidth = columnWidth
        gridView.smoothScrollToPositionFromTop(0, 0, 0)
        mAdapter.setItemHeight(columnWidth)

        gridView.onItemClickListener = mOnItemClickListener

        return rootView
    }

    override fun onDestroyView() {
        if (DEBUG) {
            Log.d(TAG, "onDestroyView()")
        }

        mImageDownloader.destroy()

        super.onDestroyView()
    }

    override fun onDestroy() {
        if (DEBUG) {
            Log.d(TAG, "onDestroy()")
        }

        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        if (DEBUG) {
            Log.d(TAG, "onConfigurationChanged()")
        }

        super.onConfigurationChanged(newConfig)

        val res = activity.resources
        var columnWidth = res.getDimensionPixelSize(R.dimen.gridview_column_width)
        val numOfColumns = mWidth / (columnWidth + mSpacing)
        mNumOfColumns = numOfColumns

        columnWidth = (mWidth - mSpacing * (mNumOfColumns + 1)) / mNumOfColumns

        mGridView?.columnWidth = columnWidth
        mAdapter.setItemHeight(columnWidth)

        mAdapter.notifyDataSetChanged()
    }

    override fun onResume() {
        if (DEBUG) {
            Log.d(TAG, "onResume()")
        }

        super.onResume()

        mGridView?.invalidateViews()
    }

    override fun onPause() {
        if (DEBUG) {
            Log.d(TAG, "onPause()")
        }

        cancelAll()
        mImageDownloader.cancelAll()

        super.onPause()
    }

    override fun onImageDownloaded(imageInfo: ImageInfo, bitmap: Bitmap) {
        val key = imageInfo.mID.toString()
        mImageCache?.addBitmapToCache(key, BitmapDrawable(activity.resources, bitmap))
    }

    inner class PhotoGridAdapter(context: Context) : BaseAdapter() {

        private val mInflater: LayoutInflater = LayoutInflater.from(context)

        private val mActionBarHeight: Int = GLESUtils.getTitleBarHeight(context as Activity)
        private var mItemHeight = 0
        private var mImageViewLayoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

        override fun getCount(): Int {
            return mApplication.totalItems
        }

        override fun getItem(position: Int): Any? {
            return mApplication.getImageInfo(position)
        }

        override fun getItemId(position: Int): Long {
            return position.toLong()
        }

        override fun getViewTypeCount(): Int {
            return 1
        }

        override fun hasStableIds(): Boolean {
            return true
        }

        // create a new ImageView for each item referenced by the Adapter
        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val layout: FrameLayout = if (convertView == null) {
                mInflater.inflate(
                        R.layout.grid_item_image,
                        parent, false) as FrameLayout
            } else {
                convertView as FrameLayout
            }

            val imageView = layout.findViewById<ImageView>(R.id.image)

            imageView.layoutParams = mImageViewLayoutParams

            val imageInfo = mApplication.getImageInfo(position)

            if (imageInfo != null) {
                val pageNumber = imageInfo.mPageNumber

                if (mApplication.requestedPage < pageNumber + 1) {
                    loadNextPage(pageNumber + 1)
                }

                val key = imageInfo.mID.toString()
                val bitmapDrawable = mImageCache?.getBitmapFromMemCache(key)
                if (bitmapDrawable != null) {
                    imageView.setImageBitmap(bitmapDrawable.bitmap)
                } else {
                    mImageDownloader.download(imageInfo, imageView, this@ImageListFragment)
                }
            }

//            int lastVisiblePosition = mGridView.getLastVisiblePosition();
            val nextRowPosition = position + mNumOfColumns
            if (nextRowPosition < mApplication.totalItems) {
                val nextRowImageInfo = mApplication.getImageInfo(nextRowPosition)
                if (nextRowImageInfo == null) {
                    mCurrentLoadingPage = nextRowPosition / PhotoViewerConfig.NUM_OF_ITEMS_IN_PAGE + 1

                    synchronized(this) {
                        mIsBlockLoading = true
                        (activity as MainActivity).showProgressBar()
                    }
                    mGridView?.smoothScrollBy(0, 0)

                }
            }

            return layout
        }

        fun setItemHeight(height: Int) {
            if (height == mItemHeight) {
                return
            }
            mItemHeight = height
            mImageViewLayoutParams =
                    FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, mItemHeight)
            notifyDataSetChanged()
        }
    }

    private fun loadNextPage(pageNumber: Int) {
        val urlString = PhotoViewerUtils.makeURL(mApplication, pageNumber)

        mApplication.requestedPage = pageNumber

        val task = ImageListDownloadTask(object : URLExecutionTask.Delegate {

            override fun onSuccess(obj: JSONObject) {
                val activity = this@ImageListFragment.activity
                if (activity != null) {
                    Toast.makeText(activity, "onSuccess() pageNumber=$pageNumber", Toast.LENGTH_SHORT).show()

                    if (pageNumber == mCurrentLoadingPage) {
                        synchronized(this) {
                            mIsBlockLoading = false
                            (activity as MainActivity).hideProgressBar()
                        }
                    }
                }
            }

            override fun onFail() {
                Toast.makeText(activity, "onFail() pageNumber=$pageNumber", Toast.LENGTH_SHORT).show()
            }
        }, mApplication, pageNumber)
        task.execute(urlString)

        mTasks.add(WeakReference(task))
    }

    private val mOnItemClickListener = AdapterView.OnItemClickListener { _, v, position, _ ->
        val intent = Intent(activity, DetailViewActivity::class.java)
        intent.putExtra(PhotoViewerConfig.DETAIL_VIEW_POSITION, position)
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN) {
            val options = ActivityOptions.makeScaleUpAnimation(v, 0, 0, v.width, v.height)
            startActivity(intent, options.toBundle())
        } else {
            startActivity(intent)
        }
    }

    companion object {
        private const val CLASS = "ImageListFragment"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG

        private const val SPACING = 1   // dp
    }
}
