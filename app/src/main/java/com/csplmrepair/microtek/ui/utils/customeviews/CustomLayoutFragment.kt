package com.csplmrepair.microtek.ui.utils.customeviews

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.csplmrepair.microtek.databinding.ActivityCustomLinearParentBinding

class CustomLayoutFragment : Fragment() {

    private lateinit var binding: ActivityCustomLinearParentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View?{
        binding = ActivityCustomLinearParentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initComponent()
        initListener()
    }

    private fun initComponent() {

    }

    private fun initListener() {
        binding.addButton.setOnClickListener { addNewChild() }
        binding.removeButton.setOnClickListener { removeChild()}
    }

    private fun removeChild() {

        binding.parentLayout.beforeViewRemoved {
            it.price.text = String.format("",binding.parentLayout.totalAmount)
        }

        binding.parentLayout.removeViews()

        binding.parentLayout.afterViewRemoved {
            it.part.isEnabled = true
            it.price.text = String.format("",binding.parentLayout.totalAmount)
        }

    }


    private fun addNewChild() {
        binding.parentLayout.beforeViewAdded {
           it.part.isEnabled = false
        }
        binding.parentLayout.addChild()

        binding.parentLayout.afterViewAdded {
            it.price.text = String.format("",binding.parentLayout.totalAmount)
        }

    }

}