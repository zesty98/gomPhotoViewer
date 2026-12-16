package com.gomdev.gomPhotoViewer

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ViewTreeObserver
import android.widget.ImageView
import android.widget.Scroller
import androidx.core.view.ViewCompat

/**
 * Created by gomdev on 15. 5. 28..
 */
class CustomImageView : ImageView {

    class Transform {
        var mScale = 1f
        var mTranslateX = 0f
        var mTranslateY = 0f
    }

    enum class State {
        NONE,
        DRAG,
        FLING,
        ZOOM
    }

    private lateinit var mGestureDetector: GestureDetector
    private lateinit var mScaleGestureDetector: ScaleGestureDetector

    private val mOriginalTransform = Transform()
    private var mState = State.NONE

    private var mCurrentScale = 1f

    private val mMatrix = Matrix()

    private var mWidth = 0f
    private var mHeight = 0f

    private var mImageWidth = 0f
    private var mImageHeight = 0f

    private var mCanScrollLeft = true
    private var mCanScrollRight = true

    // drag
    private var mActiveID = -1
    private var mIsDown = false
    private var mPrevX = 0f
    private var mPrevY = 0f

    // fling
    private lateinit var mScroller: Scroller
    private var mCurrentFlingX = 0f
    private var mCurrentFlingY = 0f

    constructor(context: Context) : super(context) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init(context)
    }

    private fun init(context: Context) {
        mScaleGestureDetector = ScaleGestureDetector(context, mScaleGestureListener)
        mGestureDetector = GestureDetector(context, mGestureListener)

        mScroller = Scroller(context)
    }

    fun canScroll(dx: Int): Boolean {
        if (dx >= 0 && mCanScrollRight) {
            return false
        }

        if (dx <= 0 && mCanScrollLeft) {
            return false
        }

        return true
    }

    private fun setState(state: State) {
        mState = state
    }

    private fun getState(): State {
        return mState
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        val observer = this.viewTreeObserver
        observer.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                mWidth = width.toFloat()
                mHeight = height.toFloat()

                val rect = drawable!!.bounds
                mImageWidth = rect.width().toFloat()
                mImageHeight = rect.height().toFloat()

                fitToScreen()

                observer.removeOnGlobalLayoutListener(this)
            }
        })
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)

        val rect = drawable!!.bounds

        mWidth = width.toFloat()
        mHeight = height.toFloat()

        mImageWidth = rect.width().toFloat()
        mImageHeight = rect.height().toFloat()

        fitToScreen()
    }

    private fun fitToScreen() {
        val ratio = mWidth / mHeight
        val imageRatio = mImageWidth / mImageHeight

        val scale: Float
        var translateX = 0f
        var translateY = 0f
        if (ratio > imageRatio) {
            // fit height
            scale = mHeight / mImageHeight

            translateX = (mWidth - scale * mImageWidth) * 0.5f
        } else {
            // fit width
            scale = mWidth / mImageWidth

            translateY = (mHeight - scale * mImageHeight) * 0.5f
        }

        mOriginalTransform.mScale = scale
        mOriginalTransform.mTranslateX = translateX
        mOriginalTransform.mTranslateY = translateY

        mMatrix.reset()
        mMatrix.setScale(scale, scale)
        mMatrix.postTranslate(translateX, translateY)

        mCurrentScale = scale

        scaleType = ScaleType.MATRIX
        imageMatrix = mMatrix
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        mScaleGestureDetector.onTouchEvent(event)
        mGestureDetector.onTouchEvent(event)

        val state = getState()
        if (state == State.ZOOM) {
            return true
        }

        val action = event.action
        val index = event.actionIndex
        val activeID = event.getPointerId(index)

        val x = event.x
        val y = event.y

        when (action) {
            MotionEvent.ACTION_DOWN -> {
                mScroller.forceFinished(true)

                mIsDown = true
                mActiveID = activeID

                setState(State.DRAG)
            }
            MotionEvent.ACTION_UP -> {
                if (mActiveID != activeID) {
                    return true
                }

                setState(State.NONE)

                mIsDown = false
            }
            MotionEvent.ACTION_MOVE -> {
                if (!mIsDown || mActiveID != activeID) {
                    return true
                }

                if (state == State.DRAG) {
                    mMatrix.postTranslate(x - mPrevX, y - mPrevY)
                    adjustPosition()
                    this@CustomImageView.imageMatrix = mMatrix
                }
            }
        }

        mPrevX = x
        mPrevY = y

        return super.onTouchEvent(event)
    }

    private val mScaleGestureListener = object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val focusX = detector.focusX
            val focusY = detector.focusY

            val scaleFactor = detector.scaleFactor

            val currentScale = mCurrentScale * scaleFactor
            if (currentScale < mOriginalTransform.mScale) {
                return true
            }

            mCurrentScale = currentScale

            mMatrix.postScale(scaleFactor, scaleFactor, focusX, focusY)

            adjustPosition()

            mCanScrollLeft = false
            mCanScrollRight = false

            this@CustomImageView.imageMatrix = mMatrix

            return true
        }

        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            if (DEBUG) {
                Log.d(TAG, "onScaleBegin()")
            }
            setState(State.ZOOM)
            return true
        }

        override fun onScaleEnd(detector: ScaleGestureDetector) {
            if (DEBUG) {
                Log.d(TAG, "onScaleEnd()")
            }
            setState(State.NONE)
            super.onScaleEnd(detector)
        }
    }


    private fun adjustPosition() {
        val values = FloatArray(9)
        mMatrix.getValues(values)

        val deltaX = values[TRANSLATE_X_INDEX]
        val deltaY = values[TRANSLATE_Y_INDEX]

        val currentImageWidth = getCurrentImageWidth()

        val translateX: Float

        val left: Float
        val right: Float

        if (currentImageWidth > mWidth) {
            left = 0f
            right = mWidth
        } else {
            left = (mWidth - currentImageWidth) * 0.5f
            right = left + currentImageWidth
        }

        if (deltaX >= left) {
            translateX = left - deltaX
            mCanScrollLeft = true
            mCanScrollRight = false
        } else if (deltaX + currentImageWidth <= right) {
            translateX = right - (deltaX + currentImageWidth)
            mCanScrollRight = true
            mCanScrollLeft = false
        } else {
            translateX = 0f

            mCanScrollRight = false
            mCanScrollLeft = false
        }

        if (currentImageWidth <= mWidth) {
            mCanScrollLeft = true
            mCanScrollRight = true
        }

        val currentImageHeight = getCurrentImageHeight()

        val translateY: Float
        val top: Float
        val bottom: Float

        if (currentImageHeight > mHeight) {
            top = 0f
            bottom = mHeight
        } else {
            top = (mHeight - currentImageHeight) * 0.5f
            bottom = top + currentImageHeight
        }

        translateY = if (deltaY > top) {
            top - deltaY
        } else if (deltaY + currentImageHeight < bottom) {
            bottom - (deltaY + currentImageHeight)
        } else {
            0f
        }

        mMatrix.postTranslate(translateX, translateY)
    }

    private fun getCurrentImageWidth(): Float {
        return mImageWidth * mCurrentScale
    }

    private fun getCurrentImageHeight(): Float {
        return mImageHeight * mCurrentScale
    }

    private val mGestureListener = object : GestureDetector.SimpleOnGestureListener() {

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {

            val state = getState()

            if (state != State.DRAG) {
                return true
            }

            fling(velocityX.toInt(), velocityY.toInt())
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            return super.onDoubleTap(e)
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            return super.onSingleTapConfirmed(e)
        }
    }

    private fun fling(velocityX: Int, velocityY: Int) {
        setState(State.FLING)

        val values = FloatArray(9)
        mMatrix.getValues(values)

        mCurrentFlingX = values[TRANSLATE_X_INDEX].toInt().toFloat()
        mCurrentFlingY = values[TRANSLATE_Y_INDEX].toInt().toFloat()

        mScroller.forceFinished(true)

        val currentImageWidth = getCurrentImageWidth()
        val currentImageHeight = getCurrentImageHeight()

        val minX: Int
        val maxX: Int
        if (currentImageWidth > mWidth) {
            minX = (mWidth - currentImageWidth).toInt()
            maxX = 0
        } else {
            minX = mCurrentFlingX.toInt()
            maxX = minX
        }

        val minY: Int
        val maxY: Int
        if (currentImageHeight > mHeight) {
            minY = (mHeight - currentImageHeight).toInt()
            maxY = 0
        } else {
            minY = mCurrentFlingY.toInt()
            maxY = minY
        }

        mScroller.fling(
            mCurrentFlingX.toInt(),
            mCurrentFlingY.toInt(),
            velocityX,
            velocityY,
            minX, maxX,
            minY, maxY
        )

        ViewCompat.postInvalidateOnAnimation(this)
    }


    override fun computeScroll() {
        super.computeScroll()

        if (mScroller.computeScrollOffset()) {
            val x = mScroller.currX.toFloat()
            val y = mScroller.currY.toFloat()

            val translateX = x - mCurrentFlingX
            val translateY = y - mCurrentFlingY

            mMatrix.postTranslate(translateX, translateY)
            adjustPosition()
            imageMatrix = mMatrix

            mCurrentFlingX = x
            mCurrentFlingY = y

            ViewCompat.postInvalidateOnAnimation(this)
        }
    }

    companion object {
        private const val CLASS = "CustomImageView"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG

        private const val TRANSLATE_X_INDEX = 2
        private const val TRANSLATE_Y_INDEX = 5
    }
}
