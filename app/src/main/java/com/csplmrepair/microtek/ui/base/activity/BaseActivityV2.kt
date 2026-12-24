package com.csplmrepair.microtek.ui.base.activity

import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.csplmrepair.microtek.R

open class BaseActivityV2 : androidx.appcompat.app.AppCompatActivity() {

    open fun observeGlobalEvents() {

        edgeToEdge()

    }

    private fun edgeToEdge() {

        WindowCompat.setDecorFitsSystemWindows(window, false)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main),
            OnApplyWindowInsetsListener { v: View?, insets: WindowInsetsCompat? ->
                val sysBars = insets!!.getInsets(WindowInsetsCompat.Type.systemBars())
                v!!.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
                insets
            })

        setupStatusBar()
    }

    private fun setupStatusBar() {

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"))

        val statusBarScrim = View(this)
        statusBarScrim.setBackgroundColor(resources.getColor(R.color.appColor))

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







}