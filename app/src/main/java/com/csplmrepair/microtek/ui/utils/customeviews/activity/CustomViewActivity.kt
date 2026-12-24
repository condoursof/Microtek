package com.csplmrepair.microtek.ui.utils.customeviews.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.databinding.ActivityCustomeViewBinding
import com.csplmrepair.microtek.ui.utils.customeviews.CustomLayoutFragment

class CustomViewActivity: BaseActivity<ActivityCustomeViewBinding, CustomViewVM>() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            val fragment = CustomLayoutFragment()
            supportFragmentManager.beginTransaction().replace(R.id.main, fragment).commit()
        }

        initComponent()

    }

    private fun initComponent() {
       setFragment()
    }

    private fun setFragment() {

    }

    override fun getViewModel(): CustomViewVM {
        return ViewModelProvider(this)[CustomViewVM::class.java]
    }

    override fun getViewBinding(): ActivityCustomeViewBinding {
        return ActivityCustomeViewBinding.inflate(layoutInflater)
    }

}