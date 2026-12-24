package com.csplmrepair.microtek.ui.service.complaints.doprequestapproval


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.csplmrepair.microtek.ui.base.BaseViewModel
import com.csplmrepair.microtek.data.retrofit.client.ApiClient
import com.csplmrepair.microtek.data.model.OptimizedComplaintMasterModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
/* RAP => RequestApprovalPending */
class DopRAPViewModel :BaseViewModel(){

    var executorService: ExecutorService = Executors.newSingleThreadExecutor()

    private var _rplApprovedLiveData = MutableLiveData<List<OptimizedComplaintMasterModel>>()
    val rplApprovedLiveData = _rplApprovedLiveData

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

}

