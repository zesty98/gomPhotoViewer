package com.gomdev.gomPhotoViewer

import android.app.Fragment
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), LoadingFragment.OnLoadingListener, CategoryDialog.OnCategoryChangeListener, FeatureDialog.OnFeatureChangeListener {

    private var mApplication: PhotoViewerApplication? = null
    private lateinit var mProgressBar: ProgressBar

    private var mLoadingFragment: Fragment? = null
    private var mListFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        if (DEBUG) {
            Log.d(TAG, "onCreate()")
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            val loadingFragment = LoadingFragment()
            mLoadingFragment = loadingFragment
            mListFragment = ImageListFragment()

            fragmentManager.beginTransaction()
                .add(R.id.fragment_container, loadingFragment)
                .commit()
        }

        mApplication = application as PhotoViewerApplication

        mProgressBar = findViewById(R.id.detail_progressbar)
        mProgressBar.bringToFront()
        showProgressBar()
    }

    fun showProgressBar() {
        mProgressBar.visibility = View.VISIBLE
        mProgressBar.bringToFront()
    }

    fun hideProgressBar() {
        mProgressBar.visibility = View.INVISIBLE
    }

    override fun onResume() {
        if (DEBUG) {
            Log.d(TAG, "onResume()")
        }

        super.onResume()

        PhotoViewerUtils.registerReceiver(this)
    }

    override fun onPause() {
        if (DEBUG) {
            Log.d(TAG, "onPause()")
        }

        PhotoViewerUtils.unregisterReceiver(this)

        super.onPause()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_image_list, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        when (item.itemId) {
            R.id.action_category -> {
                val categoryDialog = CategoryDialog()
                categoryDialog.show(fragmentManager, null)
                return true
            }
            R.id.action_feature -> {
                val featureDialog = FeatureDialog()
                featureDialog.show(fragmentManager, null)
                return true
            }
        }

        return super.onOptionsItemSelected(item)
    }

    override fun onLoadingSuccess() {
        if (DEBUG) {
            Log.d(TAG, "onLoadingSuccess()")
        }

        hideProgressBar()

        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, mListFragment!!)
            .commit()
    }

    override fun onLoadingFail() {
        if (DEBUG) {
            Log.d(TAG, "onLoadingFail()")
        }
    }

    override fun onCategoryChanged() {
        if (DEBUG) {
            Log.d(TAG, "onCategoryChanged()")
        }

        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, mLoadingFragment!!)
            .commit()

        updateActionBarTitle()
    }

    override fun onFeatureChanged() {
        if (DEBUG) {
            Log.d(TAG, "onFeatureChanged()")
        }

        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, mLoadingFragment!!)
            .commit()

        updateActionBarTitle()
    }

    fun updateActionBarTitle() {
        val actionBar = supportActionBar
        // Pixabay 는 검색 결과를 보여 줄 때 사진 출처를 표시해 달라고 한다.
        val title = "Pixabay"//\t" +
//                mApplication.getImageProperty(PhotoViewerConfig.FEATURES) +
//                " - " +
//                mApplication.getImageProperty(PhotoViewerConfig.ONLY);

        actionBar?.title = title
    }

    companion object {
        private const val CLASS = "MainActivity"
        private const val TAG = PhotoViewerConfig.TAG + "_" + CLASS
        private const val DEBUG = PhotoViewerConfig.DEBUG
    }
}
