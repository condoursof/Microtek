package com.csplmrepair.microtek.ui.utils.customeviews.callback

import android.view.View
import com.csplmrepair.microtek.databinding.ViewPartEstimationBinding

interface DynamicViewListener {

    fun addChild(): Result<Boolean>
    fun removeViews():Result<Boolean>
    fun beforeViewRemoved(event:(ViewPartEstimationBinding)-> Unit)
    fun afterViewRemoved(event:(ViewPartEstimationBinding)-> Unit)
    fun beforeViewAdded(event:(ViewPartEstimationBinding)-> Unit)
    fun afterViewAdded(event:(ViewPartEstimationBinding)-> Unit)

}