package com.csplmrepair.microtek.ui.base.activity

import android.os.Bundle
import android.view.LayoutInflater
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.viewbinding.ViewBinding
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory
import kotlin.jvm.java
import kotlin.reflect.KClass

open class BaseVMV2<VB : ViewBinding, VM : ViewModel>(
    bindingInflater: (LayoutInflater) -> VB,
    private val viewModelClass: KClass<VM>,
    private val creator: () -> VM? = {null}
) : BaseVBV2<VB>(bindingInflater) {

    private var _viewModel: VM? = null
    val viewModel get() = _viewModel!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeGlobalEvents()
        observeViewModel()
    }

    open fun observeViewModel() {
        if(creator.invoke()==null){
            _viewModel = ViewModelProvider(this)[viewModelClass.java]
        }
        else{
            val factory = GenericViewModelFactory<VM>(viewModelClass.java,creator)
            _viewModel = ViewModelProvider(this,factory)[viewModelClass.java]
        }

    }


}