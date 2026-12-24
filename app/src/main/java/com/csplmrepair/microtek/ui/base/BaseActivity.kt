package com.csplmrepair.microtek.ui.base

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.viewbinding.ViewBinding
import com.csplmrepair.microtek.BuildConfig
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.ui.utils.common.isPaymentVersion

abstract class BaseActivity<V:ViewBinding,VM:ViewModel> : AppCompatActivity() {

    lateinit var mBinding:V
    val bind get() = mBinding

    lateinit var mViewModel:VM
    val vm get() = mViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));

        mBinding = getViewBinding()
        setContentView(mBinding.root)

        if(getViewModel()!=null){
            mViewModel = getViewModel()
        }

    }

    fun setStatusAndNavigation(findViewById: View) {

        WindowCompat.setDecorFitsSystemWindows(window, false)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById,
            OnApplyWindowInsetsListener { v: View?, insets: WindowInsetsCompat? ->
                val sysBars = insets!!.getInsets(WindowInsetsCompat.Type.systemBars())
                v!!.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
                insets
            })

        setStatusBarColor(Color.parseColor("#173584"))
    }

    fun setStatusBarColor(color:Int){

        val statusBarScrim = View(this)
        statusBarScrim.setBackgroundColor(color)

        val lp = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            getStatusBarHeight()
        )

        addContentView(statusBarScrim,lp)
    }

    private fun getStatusBarHeight(): Int {
        var result = 0
        val resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android")
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId)
        }
        return result
    }



    fun setVersionOnToolbar(toolbarTitle:TextView,title:String){

        val version = "2_"+BuildConfig.VERSION_NAME



        if (BuildConfig.FLAVOR.equals(getResources().getString(R.string.microtek), ignoreCase = true)) {
            if (isPaymentVersion()) {
                toolbarTitle.text = StringBuilder().append(title).append("(PG- ").append(version).append(" )")
            }else{
                toolbarTitle.text = StringBuilder().append(title).append("(Live").append(version).append(" )") /*@kajal9Jan2026_uncomment*/
            }
        }
        else if (BuildConfig.FLAVOR.equals(getResources().getString(R.string.betamicrotek), ignoreCase = true)) {
            toolbarTitle.text = StringBuilder().append(title).append("( Beta ").append(version).append(" )")
        }
        else {
            toolbarTitle.text = StringBuilder().append(title).append("( ").append(version).append(" )")
        }

    }


    
    private fun fullScreenStatusBarColor(){
        val window = getWindow()
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = resources.getColor(R.color.statusBarColor,null)
    }

     fun addCustomOnBackPress(){
       onBackPressedDispatcher.addCallback(this){
           AlertDialog.Builder(this@BaseActivity)
               .setMessage("Are you sure to cancel the payment?")
               .setPositiveButton("Yes") { _, _ -> finish() }
               .setNegativeButton("No", null)
               .show()
       }
    }

     fun setToolBar(toolbarTitle:String,tv: TextView,backImage: ImageView){
         tv.text = toolbarTitle
         backImage.setOnClickListener { finish() /* onBackPressedDispatcher.onBackPressed() // Trigger System Back Press */ }
    }

    abstract fun getViewModel(): VM

    abstract fun getViewBinding(): V



}