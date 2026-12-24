package com.csplmrepair.microtek.ui.service.complaints.pending.addon

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.csplmrepair.microtek.data.model.AddOnModel
import com.csplmrepair.microtek.data.model.CallForModel
import com.csplmrepair.microtek.data.model.ItemModel
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel
import com.csplmrepair.microtek.data.model.SaveCallTypeResp
import com.csplmrepair.microtek.data.retrofit.client.apiCallK
import com.csplmrepair.microtek.domain.repository.CommonRepositories
import com.csplmrepair.microtek.ui.base.BaseViewModel
import com.csplmrepair.microtek.ui.utils.Constants
import com.csplmrepair.microtek.ui.utils.common.isPaymentVersion
import com.csplmrepair.microtek.ui.utils.editviews.UpdatesAlertBox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddOnViewModel(val userCase: CommonRepositories):BaseViewModel() {

    private var mAddOnLiveData: MutableLiveData<AddOnModel> = MutableLiveData()
    val addOnLiveData: LiveData<AddOnModel> = mAddOnLiveData

    private var mCallTypeLiveData: MutableLiveData<List<CallForModel?>?> = MutableLiveData()
    val callTypeLiveData: LiveData<List<CallForModel?>?> = mCallTypeLiveData

    private var mSaveCallTypeLiveData: MutableLiveData<SaveCallTypeResp?> = MutableLiveData()
    val saveCallTypeLiveData: LiveData<SaveCallTypeResp?> = mSaveCallTypeLiveData

    private var mSerialWithZLiveData: MutableLiveData<SNoWithZValidationModel?> = MutableLiveData()
    val serialWithZLiveData: LiveData<SNoWithZValidationModel?> = mSerialWithZLiveData

    fun isPaymentBuild(): Boolean {
        return isPaymentVersion()
    }

    fun getJobDetail(job: String){
        setLoader(true)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { userCase.getJobDetails(job) }
                .onSuccess { result ->
                    Log.d("response","kkkkkkk: result ="+ result)
                    val addOnList:JobDetailResponse? = result.getOrNull()?.get(0)

                    withContext(Dispatchers.Main) {
                        mAddOnLiveData.value = AddOnModel(jobDetailModel = addOnList)
                        setLoader(false)
                    }
                }
                .onFailure { exception ->

                    withContext(Dispatchers.Main) {
                        Log.d("response","kkkkkkk: result="+ exception.message)
                        setError(exception.message)
                        setLoader(false)
                    }
                }
        }

    }
    private val _paymentStatusDetail = MutableLiveData<PaymentStatusDetailModel?>()
    val paymentStatusDetail: LiveData<PaymentStatusDetailModel?> = _paymentStatusDetail

     fun checkPaymentStatus(jobNo:String) {
        setLoader(true)
        viewModelScope.launch(Dispatchers.IO) {
            val response = apiCallK.getPaymentStatus(jobNo).execute()

            Log.d("TAG", "check stats: ")

            if(response.isSuccessful) {
                val paymentStatus = response.body()
                Log.d("TAG", "Request For Payment - Response: "+response.body())

                withContext(Dispatchers.Main) {
                    setLoader(false)
                    if(paymentStatus != null && !paymentStatus.isEmpty()){
                        _paymentStatusDetail.value = paymentStatus[0]
                        Log.d("TAG", "status:"+ paymentStatus?.get(0)?.paymentStatus)
                    }else{
                        if(paymentStatus != null && paymentStatus.isEmpty()){
                            setMessage("InvalidJobForPayment")
                        }
                        else{
                            setMessage("PaymentFailed")
                        }
                        Log.d("TAG", "status empty:")
                    }
                }
            }else{
                withContext(Dispatchers.Main) {
                    setLoader(false)
                    setMessage("PaymentFailed")
                }
                Log.d("TAG", "status failed")
            }


        }


    }

    fun getAddOnList(wtyStatus:String?,serialNo: String?): List<ItemModel> {
        val list = mutableListOf<ItemModel>()
        list.add(ItemModel(serialNo,wtyStatus,Constants.PART_EST, "request for Repair Quotation approval"))
        list.add(ItemModel(serialNo,wtyStatus,Constants.AMC_EST, "request for AMC quotation"))
        list.add(ItemModel(serialNo,wtyStatus,Constants.UPDATE_CALL_TYPE, "request for update call type"))
        return list

    }

    fun showCallTypeWindow(jobNo:String,engId:String,repairStatus:String,callFor:String?) : UpdatesAlertBox {
        return UpdatesAlertBox.newInstance(jobNo, engId, repairStatus, callFor!!)

    }

    fun getAllCallTypeDetail(){
        setLoader(true)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { userCase.updateCallType() }
                .onSuccess { result ->
                    val addOnList: List<CallForModel?>? = result.getOrNull()
                    mCallTypeLiveData.postValue(addOnList)
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                    }
                }
                .onFailure { exception ->
                    setError(exception.message)
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                    }
                }
        }
    }

    fun updateCallType( jobNo: String,
                        newCallType: String,
                        eid: String,
                        latitude: String,
                        longitude: String,
                        locationAddress: String,
                        repairStatus: String, callFor: String){
        setLoader(true)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { userCase.saveCallType(jobNo,newCallType,eid,latitude,longitude,locationAddress,repairStatus,callFor) }
                .onSuccess { result ->
                    val addOnList: SaveCallTypeResp? = result.getOrNull()?.get(0)
                    mSaveCallTypeLiveData.postValue(addOnList)
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                    }
                }
                .onFailure { exception ->
                    setError(exception.message)
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                    }
                }
        }
    }


    fun validateSerialNoWithZ(serialNo: String) {
        setLoader(true)

        viewModelScope.launch(Dispatchers.IO){
            runCatching { userCase.validateSerialNoStartWithZ(serialNo) }
                .onSuccess { result ->
                    val addOnList: SNoWithZValidationModel? = result.getOrNull()?.get(0)
                    mSerialWithZLiveData.postValue(addOnList)
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                    }
                }
                .onFailure { exception ->
                    setError(exception.message)
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                    }
                }
        }
    }

}