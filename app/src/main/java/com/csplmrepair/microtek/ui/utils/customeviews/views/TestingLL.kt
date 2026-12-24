package com.csplmrepair.microtek.ui.utils.customeviews.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.csplmrepair.microtek.R

class TestingLL  @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
        ) : LinearLayout(context, attrs, defStyleAttr) {

        init {
            // Inflate layout if needed or perform setup
            LayoutInflater.from(context).inflate(R.layout.view_part_estimation, this, true)
            // You can read custom attributes from 'attrs' here if needed
        }

}