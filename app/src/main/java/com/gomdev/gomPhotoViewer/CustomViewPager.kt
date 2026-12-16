package com.gomdev.gomPhotoViewer

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.viewpager.widget.ViewPager

/**
 * Created by gomdev on 15. 5. 28..
 */
class CustomViewPager : ViewPager {

    private val mApplication: PhotoViewerApplication? = null
    private var mContext: Context? = null

//    private boolean mIsScrollEnabled = true;

    constructor(context: Context) : super(context) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context)
    }

    private fun init(context: Context) {
        mContext = context
    }

    override fun canScroll(v: View, checkV: Boolean, dx: Int, x: Int, y: Int): Boolean {
        if (v is CustomImageView) {
            return v.canScroll(-dx)
        }
        return super.canScroll(v, checkV, dx, x, y)
    }

    companion object {
        private const val CLASS = "CustomImageView"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
