package com.csplmrepair.microtek.ui.service.complaints.pending.addon.part

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.location.Geocoder
import android.location.Location
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.csplmrepair.microtek.ui.base.BaseViewModel
import com.csplmrepair.microtek.data.model.BomPartQtyModel
import com.csplmrepair.microtek.data.model.InventorStockModel
import com.csplmrepair.microtek.data.model.JobDetailModel
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.JobSaveResponse
import com.csplmrepair.microtek.data.model.LocationModel
import com.csplmrepair.microtek.data.model.QuotationPartDiscountItem
import com.csplmrepair.microtek.domain.usecase.PartEstUseCase
import com.csplmrepair.microtek.ui.utils.Constants
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult
import com.csplmrepair.microtek.ui.utils.validation.validateAmount
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

class PartEstimationVM(private val userCase: PartEstUseCase):BaseViewModel() {

    private var mJobDetailLiveData: MutableLiveData<JobDetailResponse> = MutableLiveData()
    val jobDetailLiveData: MutableLiveData<JobDetailResponse> = mJobDetailLiveData

    private var mInventoryStockLiveData: MutableLiveData<List<InventorStockModel>> = MutableLiveData()
    val inventoryStockLiveData: MutableLiveData<List<InventorStockModel>> = mInventoryStockLiveData

    private var mLocationLiveData: MutableLiveData<LocationModel> = MutableLiveData()
    val locationLiveData: MutableLiveData<LocationModel> = mLocationLiveData

    private var mSaveEstimationLiveData: MutableLiveData<List<JobSaveResponse?>> = MutableLiveData()
    val saveEstimationLiveData: MutableLiveData<List<JobSaveResponse?>> = mSaveEstimationLiveData

    private var mBomMasterLiveData: MutableLiveData<List<BomPartQtyModel?>?> = MutableLiveData()
    val bomMasterLiveData: MutableLiveData<List<BomPartQtyModel?>?> = mBomMasterLiveData

    fun getJobDetail(job: String) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { userCase.getJobDetails(job) }
                .onSuccess { result ->
                    val addOnList: JobDetailResponse = result.getOrNull()?.get(0) ?: JobDetailResponse()
                    mJobDetailLiveData.postValue(addOnList)
                }
                .onFailure { exception ->
                    setError(exception.message)
                }
        }
    }



    fun getInventoryStock(
        engId: String? = "",
        modelId: String? = "",
        jobNo: String? = "",
        serialNo: String? = ""
    ) {
        setLoader(true)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                userCase.getInventoryStock(engId,
                    modelId,
                    jobNo,
                    serialNo
                )
            }
                .onSuccess { result->
                    setLoader(false)
                    val addOnList: List<InventorStockModel> =
                        result.getOrDefault(mutableListOf())
                    mInventoryStockLiveData.postValue(addOnList)
                }
                .onFailure { exception ->
                    setLoader(false)
                    setError(exception.message)
                }
        }
    }

    fun getLocation(context: Context, resolutionLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        viewModelScope.launch {
            runCatching {
                checkLocationSettingsAndFetchLocation(context,resolutionLauncher)
            }
        }

    }

    private fun checkLocationSettingsAndFetchLocation(context: Context,
                                                      resolutionLauncher: ActivityResultLauncher<IntentSenderRequest>
    ){

        val locationRequest = LocationRequest.create()

        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        locationRequest.interval = 10000
        locationRequest.fastestInterval = 5000

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)

        val settingsClient = LocationServices.getSettingsClient(context)

        val task = settingsClient.checkLocationSettings(builder.build())

        task.addOnSuccessListener(context as Activity) {
            getCurrentLocation(context)
        }

        task.addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                try {
                    val intentSenderRequest = IntentSenderRequest.Builder(exception.resolution).build()
                    resolutionLauncher.launch(intentSenderRequest)
                } catch (sendEx: Exception) {
                    setError("Location fetch failed: "+sendEx.message)
                }
            } else {
                setError("Location fetch failed: "+exception.message)
            }

        }

    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(context: Context) {

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        fusedLocationClient.getCurrentLocation(LocationRequest.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location: Location? ->
                val lan = location?.latitude.toString()
                val lon = location?.longitude.toString()
                val address = getAddress(
                    location?.latitude ?: 0.00,
                    location?.longitude ?: 0.00,
                    Geocoder(context, Locale.getDefault())
                )

                mLocationLiveData.value = LocationModel(lan, lon, address)

            }.addOnFailureListener { exception ->
                setError("Location fetch failed: "+exception.message)
            }
    }

    private fun getAddress(latitude: Double, longitude: Double, geocoder: Geocoder): String {

        try {
            val address = geocoder.getFromLocation(latitude, longitude, 1)
            if (address != null) {
                return address[0]!!.getAddressLine(0)
            }
        } catch (e: IOException) {
            setError("Location fetch failed: "+e.message)
        }


        return ""
    }

    fun saveEstimation() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { userCase.savePartEstimation() }.onSuccess {
                mSaveEstimationLiveData.postValue(it.getOrNull())
            }.onFailure { exception ->
                setError("${Constants.SAVE_ESTIMATION_FAILED}  ${exception.message}")
            }

        }
    }
    private val bomMasterFailed = "Bom Master Failed"

    fun bomMaster(model: String?="", partcode: String?="") {
        setLoader(true)
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { userCase.bomMaster(model ?: "", partcode ?: "") }.onSuccess {
                with(Dispatchers.Main) {
                    setLoader(false)
                }
                mBomMasterLiveData.postValue(it.getOrNull())
            }.onFailure { exception ->
                with(Dispatchers.Main) {
                    setLoader(false)
                }
                setError("$bomMasterFailed  ${exception.message}")
            }

        }
    }

    fun validateData(result: ValidationResult): Boolean {

        if (result is ValidationResult.Invalid) {
            setError(result.message)
            return false
        }

        return true
    }

    fun validateDouble(amt:String):Double{

        val result = validateAmount(amt)

        if(result is ValidationResult.Invalid) {
            return 0.00
        }

        return amt.toDouble()

    }

    private var mGetDiscountLiveData: MutableLiveData<List<QuotationPartDiscountItem>> = MutableLiveData()
    val getDiscountLiveData: MutableLiveData<List<QuotationPartDiscountItem>> = mGetDiscountLiveData

    fun getDiscount() {
        viewModelScope.launch(Dispatchers.IO) {
            userCase.getPartDiscount()
                .onSuccess { discountList ->
                    mGetDiscountLiveData.postValue(discountList)
                }
                .onFailure { exception ->
                    setError(exception.message)
                }
        }
    }
}