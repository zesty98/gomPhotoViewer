package com.gomdev.gomPhotoViewer

import android.annotation.TargetApi
import android.app.Fragment
import android.app.FragmentManager
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.util.LruCache

class ImageCache private constructor(private val mCacheSize: Int) {

    // Constants to easily toggle various caches
    private var mMemoryCache: LruCache<String, BitmapDrawable>? = null

    init {
        initMemoryCache()
    }

    private fun initMemoryCache() {
        mMemoryCache = object : LruCache<String, BitmapDrawable>(mCacheSize) {
            override fun sizeOf(key: String, value: BitmapDrawable): Int {
                return getBitmapSize(value) / 1024
            }

            override fun entryRemoved(evicted: Boolean, key: String, oldValue: BitmapDrawable, newValue: BitmapDrawable?) {
                super.entryRemoved(evicted, key, oldValue, newValue)

                val bitmap = oldValue.bitmap
                if (bitmap != null) {
//                    bitmap.recycle()
                }
            }
        }
    }


    fun addBitmapToCache(key: String?, value: BitmapDrawable?) {
        if (key == null || value == null) {
            return
        }

        mMemoryCache?.put(key, value)
    }

    fun getBitmapFromMemCache(key: String): BitmapDrawable? {
        return mMemoryCache?.get(key)
    }

    /**
     * A simple non-UI Fragment that stores a single Object and is retained over configuration
     * changes. It will be used to retain the ImageCache object.
     */
    class RetainFragment : Fragment() {
        private var mObject: Any? = null

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            // Make sure this Fragment is retained over a configuration change
            retainInstance = true
        }

        /**
         * Get the stored object.
         *
         * @return The stored object
         */
        fun getObject(): Any? {
            return mObject
        }

        /**
         * Store a single object in this Fragment.
         *
         * @param object The object to store
         */
        fun setObject(`object`: Any?) {
            mObject = `object`
        }
    }

    companion object {
        const val CLASS = "ImageCache"
        const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        const val DEBUG = PhotoViewerConfig.DEBUG

        fun getInstance(fragmentManager: FragmentManager, cacheSize: Int): ImageCache {

            // Search for, or create an instance of the non-UI RetainFragment
            val mRetainFragment = findOrCreateRetainFragment(fragmentManager)

            // See if we already have an ImageCache stored in RetainFragment
            var imageCache = mRetainFragment.getObject() as ImageCache?

            // No existing ImageCache, create one and store it in RetainFragment
            if (imageCache == null) {
                imageCache = ImageCache(cacheSize)
                mRetainFragment.setObject(imageCache)
            }

            return imageCache
        }

        /**
         * Locate an existing instance of this Fragment or if not found, create and
         * add it using FragmentManager.
         *
         * @param fm The FragmentManager manager to use.
         * @return The existing instance of the Fragment or the new instance if just
         * created.
         */
        private fun findOrCreateRetainFragment(fm: FragmentManager): RetainFragment {
            //BEGIN_INCLUDE(find_create_retain_fragment)
            // Check to see if we have retained the worker fragment.
            var mRetainFragment = fm.findFragmentByTag(TAG) as RetainFragment?

            // If not retained (or first time running), we need to create and add it.
            if (mRetainFragment == null) {
                mRetainFragment = RetainFragment()
                fm.beginTransaction().add(mRetainFragment, TAG).commitAllowingStateLoss()
            }

            return mRetainFragment
            //END_INCLUDE(find_create_retain_fragment)
        }

        @TargetApi(Build.VERSION_CODES.KITKAT)
        private fun getBitmapSize(value: BitmapDrawable): Int {
            val bitmap = value.bitmap

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                return bitmap.allocationByteCount
            }

            return bitmap.byteCount
        }
    }
}
