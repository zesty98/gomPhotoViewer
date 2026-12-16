package com.gomdev.gomPhotoViewer

import java.io.Serializable

/**
 * Created by gomdev on 15. 5. 18..
 */
class ImageInfo : Serializable {
    var mID = -1
    var mName: String? = null
    var mWidth = 0
    var mHeight = 0
    var mPageNumber = 1

    var mIsDetailView = false

    var mRequestSize = IntArray(2)
    var mImageUrl = arrayOfNulls<String>(2)
}
