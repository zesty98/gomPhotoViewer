package com.gomdev.gomPhotoViewer

import android.app.Fragment
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        // targetSdk 35 이상 앱은 Android 15 부터 시스템 바 뒤까지 그린다(edge-to-edge).
        // 창 액션바는 이때 사진을 아래로 밀어 주지 않아 레이아웃 안의 Toolbar 를 액션바로 쓰고,
        // 위(상태바)와 좌우(가로 화면의 내비게이션 바 · 노치)를 그만큼 띄워 메뉴가 가리지 않게 한다.
        // 아래는 띄우지 않아 사진이 내비게이션 바 뒤로 이어진다.
        // 시스템 바 뒤로 그리지 않는 기기에서는 모두 0 으로 온다.
        setSupportActionBar(findViewById(R.id.toolbar))
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_root)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, v.paddingBottom)
            insets
        }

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
