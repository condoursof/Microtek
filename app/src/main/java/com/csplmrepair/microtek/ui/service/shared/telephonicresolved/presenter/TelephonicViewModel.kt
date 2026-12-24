package com.csplmrepair.microtek.ui.service.shared.telephonicresolved.presenter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.csplmrepair.microtek.domain.usecase.TelephonicUseCase
import com.csplmrepair.microtek.ui.base.BaseViewModel
import com.csplmrepair.microtek.data.retrofit.client.ApiClient
import com.csplmrepair.microtek.data.model.AttendanceStatusResponse
import com.csplmrepair.microtek.data.model.ComplaintMasterModel
import com.csplmrepair.microtek.data.model.FieldSolutionModel
import com.csplmrepair.microtek.data.model.ProblemObserverModel
import com.csplmrepair.microtek.data.model.SaveCompResp
import com.csplmrepair.microtek.data.model.ScmModel
import com.csplmrepair.microtek.ui.utils.DataSingleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TelephonicViewModel(val useCase: TelephonicUseCase) : BaseViewModel() {

    private val executorService: ExecutorService = Executors.newSingleThreadExecutor()

    private val _complaintMasterVM = MutableLiveData<ComplaintMasterModel>()
    internal val complaintMasterVM: LiveData<ComplaintMasterModel> = _complaintMasterVM

    private val _problemObserverLiveData = MutableLiveData<List<ProblemObserverModel>>()
    internal val problemObserverLiveData: LiveData<List<ProblemObserverModel>> = _problemObserverLiveData

    private val _fieldSolutionViewModel = MutableLiveData<List<FieldSolutionModel>>()
    internal val fieldSolutionViewModel: LiveData<List<FieldSolutionModel>> = _fieldSolutionViewModel

    private val _compSaveCall = MutableLiveData<List<SaveCompResp>>()
    internal val compSaveCall: LiveData<List<SaveCompResp>> = _compSaveCall

    private val _scmModel = MutableLiveData<List<ScmModel>>()
    internal val scmModel: LiveData<List<ScmModel>> = _scmModel

    private val _attendanceStatusState = MutableLiveData<List<AttendanceStatusResponse>>()
    internal val attendanceStatusState: LiveData<List<AttendanceStatusResponse>> = _attendanceStatusState

    fun getJobDetail(jobNo: String?) {
        setLoader(true)
        executorService.execute(Runnable {
            ApiClient.getApiCall().getJobDetail(jobNo)
                .enqueue(object : Callback<List<ComplaintMasterModel?>> {
                    override fun onResponse(
                        call: Call<List<ComplaintMasterModel?>>,
                        response: Response<List<ComplaintMasterModel?>>
                    ) {
                        setLoader(false)
                        val body = response.body()

                        if (response.isSuccessful && !body.isNullOrEmpty()) {

                            _complaintMasterVM.value = body[0]

                        } else {

                            setMessage("Response is not successful or empty")
                        }

                    }

                    override fun onFailure(call: Call<List<ComplaintMasterModel?>>, t: Throwable) {
                        setLoader(false)
                        setMessage("Repose is not Fail")
                    }
                })
        })
    }

    fun getProblemObserver(productId: String?) {
        setLoader(true)
        executorService.execute(Runnable {
            ApiClient.getApiCall().getProblemObserverTelephonic(productId)
                .enqueue(object : Callback<List<ProblemObserverModel>> {
                    override fun onResponse(
                        call: Call<List<ProblemObserverModel>>,
                        response: Response<List<ProblemObserverModel>>
                    ) {

                        setLoader(false)
                        if (response.isSuccessful) {
                            _problemObserverLiveData.value = response.body()
                        } else {
                            setError("Something went wrong: response is not successful")
                        }

                    }

                    override fun onFailure(call: Call<List<ProblemObserverModel>>, t: Throwable) {
                        setLoader(false)
                        setError("Problem Observer API Failed:" + t.message)
                    }
                })
        })
    }

    fun getFieldSolution(productId: String?, probObs: String?) {
        setLoader(true)
        executorService.execute {
            ApiClient.getApiCall().callFieldTelephonic(productId, probObs)
                .enqueue(object : Callback<List<FieldSolutionModel>> {
                    override fun onResponse(
                        call: Call<List<FieldSolutionModel>>,
                        response: Response<List<FieldSolutionModel>>
                    ) {
                        setLoader(false)

                        if (response.isSuccessful) {
                            _fieldSolutionViewModel.value = response.body()
                        } else {
                            setMessage("Repose is not successful")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<FieldSolutionModel>>,
                        throwable: Throwable
                    ) {
                        setLoader(false)
                        setMessage("Field Solution API Failed:" + throwable.message)
                    }
                })
        }
    }

    fun telephonicResolvedSave() {
        setLoader(true)
        val saveJson = DataSingleton.getInstance().savejsonArray
        executorService.execute {
            ApiClient.getApiCall().telephonicSave(saveJson)
                .enqueue(object : Callback<List<SaveCompResp>> {
                    override fun onResponse(
                        call: Call<List<SaveCompResp>>,
                        response: Response<List<SaveCompResp>>
                    ) {
                        setLoader(false)
                        if (response.isSuccessful) {
                            _compSaveCall.value = response.body()
                        } else {
                            setMessage("Repose is not successful")
                        }

                    }

                    override fun onFailure(call: Call<List<SaveCompResp>>, throwable: Throwable) {
                        setLoader(false)
                        setMessage("Telephonic Save API Failed:" + throwable.message)
                    }
                })
        }
    }

    fun scmResend(jobNo: String = "") {
        setLoader(true)
        executorService.execute {
            ApiClient.getApiCall().scmResendCall(jobNo)
                .enqueue(object : Callback<List<ScmModel>> {
                    override fun onResponse(
                        call: Call<List<ScmModel>>,
                        response: Response<List<ScmModel>>
                    ) {
                        setLoader(false)

                        if (response.isSuccessful) {
                            _scmModel.value = response.body()
                        } else {
                            setMessage("Repose is not successful")

                        }

                    }

                    override fun onFailure(call: Call<List<ScmModel>>, throwable: Throwable) {
                        setMessage("SCM Resend API Failed:" + throwable.message)
                        setLoader(false)
                    }
                })
        }
    }

    fun getCurrentLocation(engId: String, currentDate: String) {
        viewModelScope.launch {

           val response = async(Dispatchers.IO) {
               return@async useCase.checkAttendanceStatus(engId, currentDate)
            }

           val result = response.await()

            withContext(Dispatchers.Main) {
                _attendanceStatusState.value = result
            }

        }
    }

}

