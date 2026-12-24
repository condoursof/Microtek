package com.csplmrepair.microtek.ui.service.complaints.pending.register

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.csplmrepair.microtek.ui.base.BaseViewModel
import com.csplmrepair.microtek.data.model.CityStateModel
import com.csplmrepair.microtek.data.model.RegisterUserModel
import com.csplmrepair.microtek.data.model.SaveModel
import com.csplmrepair.microtek.domain.usecase.RegisterUserUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class RegisterUserViewModel(val useCase: RegisterUserUseCase) : BaseViewModel() {

    private var mCustomerDetailLiveData = MutableLiveData<List<RegisterUserModel?>?>()
    val customerDetailLiveData: MutableLiveData<List<RegisterUserModel?>?> = mCustomerDetailLiveData

    private var mCustomerLocationLiveData = MutableLiveData<List<CityStateModel?>?>()
    val customerLocationLiveData: MutableLiveData<List<CityStateModel?>?> = mCustomerLocationLiveData

    private var mSaveCustomerDetailLiveData = MutableLiveData<List<SaveModel?>?>()
    val saveCustomerDetailLiveData: MutableLiveData<List<SaveModel?>?> = mSaveCustomerDetailLiveData

    suspend fun getRegisterCustomerDetail(number:String){

       setLoader(true)

        viewModelScope.launch {

             val result = async(Dispatchers.IO) {
                 useCase.getRegisterCustomerDetail(number)
             }

             if (result.await().isSuccess){
                val list:List<RegisterUserModel?>? = result.await().getOrNull()
                 setLoader(false)
                 mCustomerDetailLiveData.value = list

             }

             if(result.await().isFailure){
                setLoader(false)
                setMessage(result.await().exceptionOrNull()?.message)
             }

        }
    }

    suspend fun getCustomerLocation(pinCode:String){
        setLoader(true)
        viewModelScope.launch {
            val result = async(Dispatchers.IO) {
                useCase.getCustomerLocation(pinCode)
            }.await()

            if (result.isSuccess){
                val list:List<CityStateModel?>? = result.getOrNull()
                setLoader(false)
                mCustomerLocationLiveData.value = list
            }

            if(result.isFailure){
                setLoader(false)
                setMessage(result.exceptionOrNull()?.message)
            }
        }
    }

    suspend fun saveCustomerDetail(){

        setLoader(true)

        viewModelScope.launch {

            val result = async(Dispatchers.IO) {
                useCase.saveCustomerDetail()
            }.await()

            if (result.isSuccess){
                val list:List<SaveModel?>? = result.getOrNull()
                setLoader(false)
                mSaveCustomerDetailLiveData.value = list
            }

            if(result.isFailure){
                setLoader(false)
                setMessage(result.exceptionOrNull()?.message)
            }

        }
    }


}