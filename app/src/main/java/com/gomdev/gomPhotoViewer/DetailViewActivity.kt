package com.gomdev.gomPhotoViewer

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.ViewPager

class DetailViewActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var mApplication: PhotoViewerApplication
    lateinit var imageDownloader: ImageDownloader
        private set

    private lateinit var mAdapter: ImagePagerAdapter
    private lateinit var mPager: CustomViewPager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_detail_view)

        mApplication = application as PhotoViewerApplication
        val numOfItems = mApplication.totalItems

        imageDownloader = ImageDownloader(this)
        imageDownloader.setApplication(application as PhotoViewerApplication)

        // Set up ViewPager and backing adapter
        mAdapter = ImagePagerAdapter(supportFragmentManager, numOfItems)
        mPager = findViewById(R.id.pager)
        mPager.adapter = mAdapter
        // Page 간 간격을 설정한다.
        mPager.pageMargin = resources.getDimension(R.dimen.horizontal_page_margin).toInt()
        // 미리 준비하는 Page의 갯수
        // default는 1이다.
        mPager.offscreenPageLimit = 2

        // Set up activity to go full screen
//        getWindow().addFlags(LayoutParams.FLAG_FULLSCREEN);

        // Enable some additional newer visibility and ActionBar features to create a more
        // immersive photo viewing experience


        val actionBar = supportActionBar!!
        actionBar.setDisplayShowTitleEnabled(true)
        actionBar.setDisplayHomeAsUpEnabled(true)

        mPager.setOnSystemUiVisibilityChangeListener { vis ->
            if ((vis and View.SYSTEM_UI_FLAG_LOW_PROFILE) != 0) {
                actionBar.hide()
            } else {
                actionBar.show()
            }
        }

        mPager.systemUiVisibility = View.SYSTEM_UI_FLAG_LOW_PROFILE
        actionBar.hide()

        mPager.setOnPageChangeListener(object : ViewPager.SimpleOnPageChangeListener() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                val imageInfo = mApplication.getImageInfo(position)
                actionBar.title = imageInfo?.mName
            }
        })

        // Set the current item based on the extra passed in to this activity
        val extraCurrentItem = intent.getIntExtra(PhotoViewerConfig.DETAIL_VIEW_POSITION, -1)
        if (extraCurrentItem != -1) {
            mPager.currentItem = extraCurrentItem
        }
    }

    override fun onResume() {
        super.onResume()

        PhotoViewerUtils.registerReceiver(this)
    }

    override fun onPause() {
        PhotoViewerUtils.unregisterReceiver(this)
        imageDownloader.cancelAll()

        super.onPause()
    }

    override fun onDestroy() {
        imageDownloader.destroy()
        super.onDestroy()
    }

    private inner class ImagePagerAdapter(fm: FragmentManager, private val mSize: Int) : FragmentStatePagerAdapter(fm) {

        override fun getCount(): Int {
            return mSize
        }

        override fun getItem(position: Int): Fragment {
            val imageInfo = mApplication.getImageInfo(position)
            return DetailViewFragment.newInstance(imageInfo)
        }
    }

    override fun onClick(v: View) {
        Log.d(TAG, "onClick() v=$v")
        val vis = mPager.systemUiVisibility
        if ((vis and View.SYSTEM_UI_FLAG_LOW_PROFILE) != 0) {
            mPager.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        } else {
            mPager.systemUiVisibility = View.SYSTEM_UI_FLAG_LOW_PROFILE
        }
    }

    companion object {
        private const val CLASS = "DetailViewActivity"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
