package com.csplmrepair.microtek.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class GenericViewModelFactory<T : ViewModel>(private val viewModelClass: Class<T>,   private val creator: () -> T? = {null}) : ViewModelProvider.Factory {

    override fun <U : ViewModel> create(modelClass: Class<U>): U {
        if (modelClass.isAssignableFrom(viewModelClass)) {
            return creator() as U
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
