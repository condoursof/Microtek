package com.csplmrepair.microtek.ui.utils.customeviews.views

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.databinding.ViewPartEstimationBinding
import com.csplmrepair.microtek.ui.utils.customeviews.callback.DynamicViewListener
import com.csplmrepair.microtek.ui.utils.customeviews.callback.QuantityListener

class CustomLL @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) :
    LinearLayout(context, attrs, defStyleAttr), Comparator<Int>, QuantityListener,
    DynamicViewListener {

    private lateinit var childBinding : ViewPartEstimationBinding
    private var bomQtyMap: Map<String,Int> = HashMap()
    private var selectedQtyMap: Map<String,Int> = HashMap()
    private val empty =0
    var mTotalAmount = 0
    val totalAmount get() = mTotalAmount

    init {
       addChild()
    }

    private fun initChildView() {
        initAdaptor()
        calculateTotalAmount()
    }

    private fun initAdaptor() {
        val list = listOf("Part 1", "Part 2", "Part 3", "Part 4", "Part 5")
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, list)
        childBinding.part.adapter = adapter
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        // This is called after all children from XML are inflated.

    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)

    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()

    }

    override fun compare(requiredQty: Int, selectedQty: Int): Int {
        return requiredQty.compareTo(selectedQty)
    }


    override fun bomQty(key: String): Int?{

       if (bomQtyMap.isEmpty() || key.isEmpty()) return empty

       if (!bomQtyMap.containsKey(key)) return empty

       return bomQtyMap[key]
    }

    override fun selectedQty(key: String): Int? {

        if (selectedQtyMap.isEmpty() || key.isEmpty()) return empty

        if (!selectedQtyMap.containsKey(key)) return empty

        return selectedQtyMap[key]
    }

    override fun quantityDifference(requiredQty: Int, selectedQty: Int): Boolean {
        return compare(requiredQty, selectedQty) == -1
    }

    override fun addChild(): Result<Boolean> {

        if(childCount<20){

            val view = LayoutInflater.from(context).inflate(R.layout.view_part_estimation, this, false)
            addView(view)
            childBinding = ViewPartEstimationBinding.bind(view)
            initChildView()
            return Result.success(true)
        }else{
           return Result.failure(Exception("View can not be added, exceed the limit"))
        }

    }

    private fun calculateTotalAmount() {
        mTotalAmount = 0
    }

    override fun removeViews(): Result<Boolean> {
        if(childCount>1){
           removeViewAt(childCount-1)
           return Result.success(true)
        }else if(childCount == 1){
           removeViewAt(childCount-1)
           return Result.failure(Exception("At least one view is required"))
        }else{
            return Result.failure(Exception("No views to remove"))
        }
    }

    override fun beforeViewRemoved(event:(ViewPartEstimationBinding)-> Unit){
        if(childCount>1){
            event.invoke(childBinding)
        }
    }

     override fun afterViewRemoved(event:(ViewPartEstimationBinding)-> Unit) {
        if(childCount>1){
            event.invoke(childBinding)
        }
    }

    override fun beforeViewAdded(event:(ViewPartEstimationBinding)-> Unit){
        event.invoke(childBinding)
    }

    override fun afterViewAdded(event:(ViewPartEstimationBinding)-> Unit){
        event.invoke(childBinding)
    }


}