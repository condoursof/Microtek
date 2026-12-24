package com.csplmrepair.microtek.data.remote.paymentgatway

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.csplmrepair.microtek.ui.base.BaseViewModel
import com.csplmrepair.microtek.data.model.PaymentDetailModel2
import com.csplmrepair.microtek.data.model.PaymentDetailModel3
import com.csplmrepair.microtek.data.model.PaymentDetailModel4
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel
import com.csplmrepair.microtek.data.model.UPIQRResponse
import com.csplmrepair.microtek.data.result.PaymentApiResult
import com.csplmrepair.microtek.data.retrofit.client.apiCallK
import com.csplmrepair.microtek.domain.repository.CommonRepositories
import com.csplmrepair.microtek.ui.MainActivity.latitude
import com.csplmrepair.microtek.ui.utils.Constant
import com.csplmrepair.microtek.ui.utils.DataSingletonJson
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult
import com.csplmrepair.microtek.ui.utils.validation.validateAmount
import com.csplmrepair.microtek.ui.utils.validation.validateContactNo
import com.csplmrepair.microtek.ui.utils.validation.validateCustomerID
import com.csplmrepair.microtek.ui.utils.validation.validateJobNo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DoPaymentPreviewViewModel(val repository: CommonRepositories) : BaseViewModel() {

    private val _paymentDetails4LiveData = MutableLiveData<PaymentDetailModel4?>()
    val paymentDetailsLive4Data: LiveData<PaymentDetailModel4?>  = _paymentDetails4LiveData

    private val _paymentStatusDetail = MutableLiveData<PaymentStatusDetailModel?>()
    val paymentStatusDetail: LiveData<PaymentStatusDetailModel?> = _paymentStatusDetail


    fun validateData(result: ValidationResult): Boolean {

        if (result is ValidationResult.Invalid) {
            setError(result.message)
            return false
        }

        return true
    }

    internal fun checkPaymentStatus(jobNo:String) {

        viewModelScope.launch(Dispatchers.IO) {

            val response = apiCallK.getPaymentStatus(jobNo).execute()

            if(response.isSuccessful) {
                val paymentStatus = response.body()

                withContext(Dispatchers.Main) {

                    if(paymentStatus != null && !paymentStatus.isEmpty()){

                        val pos = /*paymentStatus.size - 1*/ 0

                        Log.d("TAGPay", "status:"+ paymentStatus[pos]?.paymentStatus)

                        _paymentStatusDetail.value = paymentStatus[pos]

                    }
                    else{

                        Log.d("TAGPay", "status empty")
                        if(paymentStatus != null && paymentStatus.isEmpty()){
                            setMessage(Constant.PayStatusEmpty)
                        }
                        else{
                            setMessage(Constant.PayStatusEmpty)
                        }

                    }
                }
            }else{
                withContext(Dispatchers.Main) {
                    Log.d("TAGPay", "status failed")
                    setMessage(Constant.PayStatusEmpty)
                }

            }

        }


    }

    fun getPaymentQR(eid: String) {

        setLoader(true)
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = repository.paymentDetails2(eid)) {
                is PaymentApiResult.Success<PaymentDetailModel4?> -> {
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                        val body: PaymentDetailModel4? = result.data
                        if (body != null) {
                            _paymentDetails4LiveData.postValue(result.data)
                        }
                        else {
                            setMessage(Constant.LinkNotFound)
                        }
                    }

                }
                is PaymentApiResult.Error -> {
                    withContext(Dispatchers.Main) {
                        setLoader(false)
                        setMessage(Constant.LinkNotFound)
                    }

                }
            }
        }

    }

    private val _upiQRResponse =
        MutableLiveData<UPIQRResponse?>()

    val upiQRResponse: LiveData<UPIQRResponse?> =
        _upiQRResponse

    fun generateUPIQR(
        jobNo: String,
        customerId: String,
        amount: String,
        engId: String,
        contact: String,
        token: String,
    ) {

        setLoader(true)

        viewModelScope.launch(Dispatchers.IO) {

            when (
                val result = repository.generateUPIQR(
                    jobNo = jobNo,
                    customerId = customerId,
                    amount = amount,
                    engId = engId,
                    contact = contact,
                    token = token,
                )
            ) {

                is PaymentApiResult.Success -> {

                    withContext(Dispatchers.Main) {

                        setLoader(false)

                        val body = result.data

                        if (
                            body?.status == true && !body.upi_string.isNullOrEmpty()
                        ) {

                            _upiQRResponse.value = body

                        } else {

                            setMessage(
                                body?.message
                                    ?: "UPI QR generation failed"
                            )
                        }
                    }
                }

                is PaymentApiResult.Error -> {

                    withContext(Dispatchers.Main) {

                        setLoader(false)

                        setMessage(
                            "UPI QR generation failed"
                        )
                    }
                }
            }
        }
    }


}