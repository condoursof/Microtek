package com.csplmrepair.microtek.ui.service.complaints.cencal


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.csplmrepair.microtek.ui.base.BaseViewModel
import com.csplmrepair.microtek.data.retrofit.client.ApiClient
import com.csplmrepair.microtek.data.model.CancelReasonModel
import com.csplmrepair.microtek.data.model.OptimizedComplaintMasterModel
import com.csplmrepair.microtek.data.model.ResendCancelLinkModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CancelPendingViewModel :BaseViewModel(){

    var executorService: ExecutorService = Executors.newSingleThreadExecutor()

    private var _rplApprovedLiveData = MutableLiveData<List<OptimizedComplaintMasterModel>>()
    val rplApprovedLiveData = _rplApprovedLiveData

    private var _cancelLink = MutableLiveData<List<ResendCancelLinkModel>>()
    val cancelLinkLiveData = _cancelLink

    private var _cancelReasonLiveData = MutableLiveData<List<CancelReasonModel>>()
    val cancelReasonLiveData:LiveData<List<CancelReasonModel>> = _cancelReasonLiveData

    fun getRplApprovedLiveData(): LiveData<List<OptimizedComplaintMasterModel>> {
        return rplApprovedLiveData
    }

    fun rplApprovedList(eng_id:String) {
        setLoader(true)
        executorService.execute {
                ApiClient.getApiCall().getComplaintMasterCall(eng_id)
                    .enqueue(object : Callback<List<OptimizedComplaintMasterModel>> {
                        override fun onResponse(
                            call: Call<List<OptimizedComplaintMasterModel>>,
                            response: Response<List<OptimizedComplaintMasterModel>>
                        ) {
                            setLoader(false)
                            if (response.isSuccessful) {
                                // Handle a successful response with the list of models
                                val complaintList: List<OptimizedComplaintMasterModel>? =
                                    response.body()
                                complaintList?.let {
                                    _rplApprovedLiveData.value = it
                                    // Access each item of the list.
                                } ?: run {
                                    setError("Data is null,Contact Admin")
                                }
                                // Access each item of the list.
                            } else {
                                // Handle error.
                                setError("Data Fetching Unsuccessful, Contact Admin")
                            }
                        }

                        override fun onFailure(
                            call: Call<List<OptimizedComplaintMasterModel>>,
                            t: Throwable
                        ) {
                            setLoader(false)
                            // Handle network or other errors.
                            setError("Complaint Master API Failed, Contact Admin")
                        }
                    })
            }

        }

    fun getCancelReason()
    {
        setLoader(true)
        executorService.execute {

            ApiClient.getApiCall().getCancelReason("")
                .enqueue(object : Callback<List<CancelReasonModel>> {

                    override fun onResponse(call: Call<List<CancelReasonModel>>, response: Response<List<CancelReasonModel>>) {
                            setLoader(false)
                            if (response.isSuccessful) {
                                // Handle a successful response with the list of models
                                val cancelReasonList: List<CancelReasonModel>? = response.body()

                                cancelReasonList?.let {
                                    _cancelReasonLiveData.value = it
                                    // Access each item of the list.
                                } ?: run {
                                    setError("Data is null,Contact Admin")
                                }
                                // Access each item of the list.
                            } else {
                                // Handle error.
                                setError("Data Fetching Unsuccessful, Contact Admin")
                            }
                        }

                    override fun onFailure(call: Call<List<CancelReasonModel>>, t: Throwable) {
                            setLoader(false)
                    }
                })
        }
    }

    fun cancelComplaint(jobNo: String) {
        setLoader(true)

        executorService.execute {

            ApiClient.getApiCall().resendCancelLink(jobNo)
                .enqueue(object : Callback<List<ResendCancelLinkModel>> {

                    override fun onResponse(call: Call<List<ResendCancelLinkModel>>, response: Response<List<ResendCancelLinkModel>>) {
                        setLoader(false)
                        if (response.isSuccessful) {
                            // Handle a successful response with the list of models
                            val cancelReasonList: List<ResendCancelLinkModel>? = response.body()

                            cancelReasonList?.let {
                                _cancelLink.value = it
                                // Access each item of the list.
                            } ?: run {
                                setError("Data is null,Contact Admin")
                            }
                            // Access each item of the list.
                        } else {
                            // Handle error.
                            setError("Data Fetching Unsuccessful, Contact Admin")
                        }
                    }

                    override fun onFailure(call: Call<List<ResendCancelLinkModel>>, t: Throwable) {
                        setLoader(false)
                    }
                })


        }

    }

}

