package com.csplmrepair.microtek.data.imp

import android.content.ContentProviderOperation.newCall
import android.util.Log
import com.csplmrepair.microtek.data.local.SharedPere
import com.csplmrepair.microtek.data.model.AttendanceStatusResponse
import com.csplmrepair.microtek.data.model.BankNameModel
import com.csplmrepair.microtek.data.model.BomPartQtyModel
import com.csplmrepair.microtek.data.model.CallForModel
import com.csplmrepair.microtek.data.model.CityStateModel
import com.csplmrepair.microtek.data.model.EngStockDTO
import com.csplmrepair.microtek.data.model.GstDTO
import com.csplmrepair.microtek.data.model.ImgResponse
import com.csplmrepair.microtek.data.model.InventorStockModel
import com.csplmrepair.microtek.data.model.JobDetailModel
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.JobSaveResponse
import com.csplmrepair.microtek.data.model.PartnerTypeModel
import com.csplmrepair.microtek.data.model.PaymentDetailModel4
import com.csplmrepair.microtek.data.model.PhysicalConditionModel
import com.csplmrepair.microtek.data.model.QuotationPartDiscountItem
import com.csplmrepair.microtek.data.model.ReceiveCustomerFaultyModel
import com.csplmrepair.microtek.data.model.RegisterUserModel
import com.csplmrepair.microtek.data.model.RepairStatusModel
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel
import com.csplmrepair.microtek.data.model.SaveCallTypeResp
import com.csplmrepair.microtek.data.model.SaveCompResp
import com.csplmrepair.microtek.data.model.SaveModel
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel
import com.csplmrepair.microtek.data.model.UPIQRResponse
import com.csplmrepair.microtek.data.result.PaymentApiResult
import com.csplmrepair.microtek.data.retrofit.client.ApiClient
import com.csplmrepair.microtek.data.retrofit.client.apiCallK
import com.csplmrepair.microtek.data.retrofit.client.paymentCardApiClient
import com.csplmrepair.microtek.data.retrofit.client.paymentUPIDynamicQRApiClient
import com.csplmrepair.microtek.domain.repository.CommonRepositories
import com.csplmrepair.microtek.ui.service.complaints.pending.addon.part.JsonSaver
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit
import com.csplmrepair.microtek.ui.utils.Constants
import com.csplmrepair.microtek.ui.utils.CryptoUtils
import com.csplmrepair.microtek.ui.utils.DataSingletonJson
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okhttp3.ResponseBody
import org.json.JSONObject
import kotlin.plus


class CommonRepositoryImp() : CommonRepositories {

    private val bomMasterFailed = "Bom Master Failed"

    override fun validateGST(gstNo: String): Result<GstDTO> {

        val response = apiCallK.validateGST(gstNo)?.execute()

        if (response?.isSuccessful == true) {

            val body = response.body()

            return if (body != null) {
                Result.success(body)
            } else {
                Result.failure(Exception("GST response body is null"))
            }
        }

        return Result.failure(Exception("GSTFailed : ${response?.message()}"))
    }

    override suspend fun validateSerialNo(serialNo: String): Result<List<SerialNoModelValidateModel>?>?{

        val response = apiCallK.getSerialNoModelValidation(serialNo)?.execute()

        if (response?.isSuccessful == true) {
            return Result.success(response.body())
        }

        return Result.failure(Exception("Validate Serial No API failed: ${response?.message()}"))
    }

    override suspend fun validateSerialNoStartWithZ(
        serialNo: String
    ): Result<List<SNoWithZValidationModel>> {

        return try {

            val response = apiCallK.serialNoStartWithZValidation(serialNo).execute()

            if (response.isSuccessful) {

                val body = response.body()?.filterNotNull()

                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response null"))
                }

            } else {
                Result.failure(Exception("API failed: ${response.message()}"))
            }

        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unknown error"))
        }
    }

    override suspend fun getJobDetail(job: String?): List<JobDetailModel?>? {
        return  apiCallK.getJobDetails(job)

    }

    override suspend fun getPartDiscount(): Result<List<QuotationPartDiscountItem>> {

        return try {

            val response = apiCallK.getPartDiscount().execute()

            if (response.isSuccessful) {

                val body = response.body()

                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response null"))
                }

            } else {
                Result.failure(Exception("API failed: ${response.message()}"))
            }

        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unknown error"))
        }
    }

    override suspend fun getJobDetails(job: String): Result<List<JobDetailResponse>> {

        return try {

            val response = apiCallK.getJobDetailCall(job).execute()

            if (response.isSuccessful) {

                val body = response.body()

                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response null"))
                }

            } else {
                Result.failure(Exception("API failed: ${response.message()}"))
            }

        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unknown error"))
        }
    }

    override suspend fun getInventoryStock(
        engId: String?,
        modelId: String?,
        jobNo: String?,
        serialNo: String?
    ): Result<List<InventorStockModel>> {

        return try {

            val response = apiCallK.requestInventoryStock(engId, modelId, jobNo, serialNo).execute()

            if (response.isSuccessful) {

                val body = response.body()

                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response null"))
                }

            } else {
                Result.failure(Exception("API failed: ${response.message()}"))
            }

        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unknown error"))
        }
    }

    override fun getInventoryStockJ(
        engId: String?,
        modelId: String?,
        jobNo: String?,
        serialNo: String?
    ): Result<List<InventorStockModel>> {

        return try {

            val response = apiCallK
                .requestInventoryStock(engId, modelId, jobNo, serialNo)
                .execute()

            if (response.isSuccessful) {

                Result.success(response.body() ?: emptyList())

            } else {

                Result.failure(
                    Exception("Inventory Stock API failed: ${response.message()}")
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception("Inventory Stock exception: ${e.localizedMessage}")
            )
        }
    }


    override suspend fun getEngWiseInventoryStock(
        engId: String?
    ): Result<List<InventorStockModel>> {

        return try {

            val response = apiCallK.getEngWiseInventoryStock(engId).execute()

            if (response.isSuccessful) {

                Result.success(response.body() ?: emptyList())

            } else {

                Result.failure(
                    Exception("Eng Wise Inventory API failed: ${response.message()}")
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception("Eng Wise Inventory exception: ${e.localizedMessage}")
            )
        }
    }

    override fun getEngWiseInventoryStockJ(
        engId: String?
    ): Result<List<InventorStockModel>> {

        return try {

            val response = apiCallK.getEngWiseInventoryStock(engId).execute()

            if (response.isSuccessful) {

                Result.success(response.body() ?: emptyList())

            } else {

                Result.failure(
                    Exception("Eng Wise Inventory API failed: ${response.message()}")
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception("Eng Wise Inventory exception: ${e.localizedMessage}")
            )
        }
    }

    override suspend fun savePartEstimation(): Result<List<JobSaveResponse?>?> {

        val response = apiCallK.savePartEstimation(JsonSaver.getSaveArrayString).execute()

        if (response?.isSuccessful == true) {
            return Result.success(response.body())
        }

        return Result.failure(Exception(Constants.SAVE_ESTIMATION_FAILED))
    }

    override suspend fun checkAttendanceStatus(engId: String, currentDate: String):List<AttendanceStatusResponse>{

        val response =ApiClient.getApiCall().checkAttendanceStatus(currentDate, currentDate,engId).execute()

        if (response.isSuccessful) {
            return response.body()!!
        }

        return emptyList()
    }

    override suspend fun bomMaster(
        model: String,
        parCode: String
    ): Result<List<BomPartQtyModel>> {

        return try {

            val response = apiCallK.getBomPartQty(model, parCode).execute()

            if (response.isSuccessful) {
                Result.success(response.body()?.filterNotNull() ?: emptyList())
            } else {
                Result.failure(Exception(response.message()))
            }

        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Error"))
        }
    }

    override suspend fun getRegisterCustomerDetail(number: String): Result<List<RegisterUserModel>> {

        return try {

            val response = apiCallK.getRegisterCustomerDetail(number).execute()

            if (response.isSuccessful) {
                Result.success(response.body()?.filterNotNull() ?: emptyList())
            } else {
                Result.failure(Exception(response.message()))
            }

        } catch (e: Exception) {
            Result.failure(Exception("Error"))
        }
    }

    override  fun getCustomerLocation(pinCode: String): Result<List<CityStateModel>> {

        return try {

            val response = apiCallK.getCustomerLocation(pinCode).execute()

            if (response.isSuccessful) {
                Result.success(response.body()?.filterNotNull() ?: emptyList())
            } else {
                Result.failure(Exception(response.message()))
            }

        } catch (e: Exception) {
            Result.failure(Exception("Error"))
        }
    }

    override suspend fun getPartnerTypeCall(pinCode: String?): List<PartnerTypeModel?>? {
        return apiCallK.getPartnerType(pinCode)
    }

    override suspend fun getRepairStatusCall(repair: String?): List<RepairStatusModel?>? {
        return apiCallK.getRepairStatus(repair)
    }

    override suspend fun saveCustomerDetail(): Result<List<SaveModel?>?> {
        val response = apiCallK.saveCustomerDetail(JsonSaver.getSaveArrayString).execute()
        if (response.isSuccessful) {
            return Result.success(response.body())
        }
        return Result.failure(Exception("Save Customer Detail API Failed"))
    }

    override suspend fun updateCallType(): Result<List<CallForModel?>?> {
        val response = apiCallK.updateCallType().execute()
        if (response.isSuccessful) {
            return Result.success(response.body())
        }
        return Result.failure(Exception("Request for  Update Call Type Failed"))

    }

    override suspend fun physConditionInvCall(): List<PhysicalConditionModel?>? {
        return apiCallK.getPhysConditionInv()
    }

    override suspend fun saveCallType(
        jobNo: String,
        newCallType: String,
        eid: String,
        latitude: String,
        longitude: String,
        locationAddress: String,
        repairStatus: String, callFor: String
    ): Result<List<SaveCallTypeResp?>?> {
        val response = apiCallK.saveCallType(jobNo,newCallType,eid,latitude,longitude,locationAddress,repairStatus,callFor).execute()
        if (response.isSuccessful) {
            return Result.success(response.body())
        }
        return Result.failure(Exception("Save Customer Detail API Failed"))

    }





    override fun saveOtherImagesOfSerialNo(): Result<List<ImgResponse?>> {
        return Result.failure(Exception("Request for  Payment Details Failed"))
    }

    override fun saveImagesOfSerialNo(): Result<List<ImgResponse?>> {
        return Result.failure(Exception("Request for  Payment Details Failed"))
    }

    override fun saveDop(): Result<List<SaveModel?>> {
        return Result.failure(Exception("Request for  Payment Details Failed"))
    }

    override fun getBankNameList(): List<BankNameModel?> {

        return try {

            val response = apiCallK.getBankNameList().execute()

            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }

        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun getReceiveCustomerFaulty(
        partCode: String
    ): List<ReceiveCustomerFaultyModel?> {

        return try {

            val response = apiCallK.getReceiveCustomerFaulty(partCode).execute()

            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }

        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun getEngStock(engId: String?): Result<List<EngStockDTO>> {

        return try {

            val response = apiCallK.getEngStock(engId).execute()

            if (response.isSuccessful) {

                val body = response.body()

                if (body != null) {
                    Result.success(body)
                } else {
                    Result.success(emptyList())
                }

            } else {
                Result.failure(
                    Exception("Eng Stock API failed: ${response.message()}")
                )
            }

        } catch (ee: Exception) {

            Log.e("EngStock", ee.message.toString())

            Result.failure(
                Exception("Eng Stock API exception: ${ee.message}")
            )
        }
    }
    override suspend fun paymentDetails2(eid: String): PaymentApiResult<PaymentDetailModel4?> {
        return try {

            val json = DataSingletonJson.getInstance().saveArray
            val response = paymentCardApiClient?.paymentDetails2(json,eid)?.execute()

            if (response?.isSuccessful == true && response.body() != null)
            {

                PaymentApiResult.Success(response.body())

            }
            else {

                FirebaseCrashlytics.getInstance().apply {
                    log("QRGenerating API Failed")
                    log("HTTP Code: ${response?.code()}")
                    log("Error Body: ${response?.errorBody()?.string()}")
                    recordException(Exception("Payment API returned unsuccessful response"))
                }

                PaymentApiResult.Error("Empty Response")
            }

        }
        catch (e: Exception) {

            FirebaseCrashlytics.getInstance().apply {
                log("QRGenerating API Failed")
                recordException(e)
            }
            PaymentApiResult.Error("Unknown error: ${e.localizedMessage},Please try sometime later")

        }
    }


    override suspend fun generateUPIQR(
        jobNo: String,
        customerId: String,
        amount: String,
        engId: String,
        contact: String,
        token: String,
    ): PaymentApiResult<UPIQRResponse?> {

        return withContext(Dispatchers.IO) {

            try {

                val encodedJson = DataSingletonJson.getInstance().saveArray


                val response = paymentUPIDynamicQRApiClient?.generateUPIQR(encodedJson,engId)?.execute()

                if (response?.isSuccessful == true) {

                    val body = response.body()

                    if (body != null) {
                        PaymentApiResult.Success(body)
                    } else {
                        PaymentApiResult.Error(
                            "Empty response from server"
                        )
                    }

                }
                else {

                    val errorBody = response?.errorBody()?.string()

                    FirebaseCrashlytics.getInstance().apply {
                        log("UPI QR API Failed")
                        log("HTTP Code: ${response?.code()}")
                        log("Message: ${response?.message()}")
                        log("Error Body: $errorBody")

                        recordException(
                            Exception(
                                "UPI QR API failed: HTTP ${response?.code()}"
                            )
                        )
                    }

                    PaymentApiResult.Error(
                        response?.message()?.takeIf { it.isNotBlank() } ?: "UPI QR API failed"
                    )
                }

            } catch (e: Exception) {

                FirebaseCrashlytics.getInstance().apply {
                    log("UPI QR API Exception")
                    recordException(e)
                }

                PaymentApiResult.Error(
                    e.localizedMessage
                        ?: "Something went wrong"
                )
            }
        }
    }

    override fun updateCustomerPincode(
        type: String?,
        docNo: String?,
        customerId: String?,
        newPincode: String?,
        eid: String?,
        latitude: String?,
        longitude: String?,
        locationAddress: String?
    ): Result<List<SaveCompResp>> {
        return try {
            val response = apiCallK.updateCustomerPincode(type, docNo, customerId, newPincode,  eid, latitude, longitude, locationAddress)?.execute()
            if (response?.isSuccessful == true) {
                Result.success(response.body()?.filterNotNull() ?: emptyList())
            } else {
                Result.failure(Exception(response?.message() ?: "Update Pincode API Failed"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Unknown Error"))

        }
    }

    private fun encodePaymentJson(jsonObject: JSONObject, token: String): String? {

        val data = jsonObject.toString()

        val bytes = PendingEdit.hexToBytes(token)
        return CryptoUtils.encryptAES(data, bytes)
    }

}

