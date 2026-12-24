package com.csplmrepair.microtek.ui.service.shared.telephonicresolved.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.domain.usecase.TelephonicUseCase

class TelephonicViewModelFactory(private val useCase: TelephonicUseCase) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TelephonicViewModel::class.java)) {
            return TelephonicViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
