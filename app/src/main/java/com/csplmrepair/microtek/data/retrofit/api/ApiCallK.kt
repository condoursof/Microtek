package com.csplmrepair.microtek.data.retrofit.api

import com.csplmrepair.microtek.data.model.AgingModel
import com.csplmrepair.microtek.data.model.AmcRejectionReasonModel
import com.csplmrepair.microtek.data.model.AttendanceStatusResponse
import com.csplmrepair.microtek.data.model.BankNameModel
import com.csplmrepair.microtek.data.model.BaseUrlModel
import com.csplmrepair.microtek.data.model.BatterImageUploadMode
import com.csplmrepair.microtek.data.model.BatterySaveModel
import com.csplmrepair.microtek.data.model.BomPartQtyModel
import com.csplmrepair.microtek.data.model.CallForModel
import com.csplmrepair.microtek.data.model.CancelReasonModel
import com.csplmrepair.microtek.data.model.CharingBeforeAfterModel
import com.csplmrepair.microtek.data.model.CityStateModel
import com.csplmrepair.microtek.data.model.ComplaintMasterModel
import com.csplmrepair.microtek.data.model.DuplicationSerialNoModel
import com.csplmrepair.microtek.data.model.EngStockDTO
import com.csplmrepair.microtek.data.model.FieldSolutionModel
import com.csplmrepair.microtek.data.model.GstDTO
import com.csplmrepair.microtek.data.model.ImgResponse
import com.csplmrepair.microtek.data.model.InventorStockModel
import com.csplmrepair.microtek.data.model.JobDetailModel
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.JobSaveResponse
import com.csplmrepair.microtek.data.model.LoginModel
import com.csplmrepair.microtek.data.model.MetDataModels
import com.csplmrepair.microtek.data.model.NonRecommendedModel
import com.csplmrepair.microtek.data.model.OptimizedComplaintMasterModel
import com.csplmrepair.microtek.data.model.PartQuotationModel
import com.csplmrepair.microtek.data.model.PartnerLocationModel
import com.csplmrepair.microtek.data.model.PartnerTypeModel
import com.csplmrepair.microtek.data.model.PaymentDetailModel2
import com.csplmrepair.microtek.data.model.PaymentDetailModel4
import com.csplmrepair.microtek.data.model.PaymentLink
import com.csplmrepair.microtek.data.model.PaymentModel
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel
import com.csplmrepair.microtek.data.model.PendingReasonModel
import com.csplmrepair.microtek.data.model.PhysicalConditionModel
import com.csplmrepair.microtek.data.model.ProblemObserverModel
import com.csplmrepair.microtek.data.model.QuotationPartDiscountItem
import com.csplmrepair.microtek.data.model.ReceiveCustomerFaultyModel
import com.csplmrepair.microtek.data.model.RegisterUserModel
import com.csplmrepair.microtek.data.model.RepairStatusModel
import com.csplmrepair.microtek.data.model.ResendCancelLinkModel
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel
import com.csplmrepair.microtek.data.model.SaveCallTypeResp
import com.csplmrepair.microtek.data.model.SaveCompResp
import com.csplmrepair.microtek.data.model.SaveModel
import com.csplmrepair.microtek.data.model.ScmModel
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel
import com.csplmrepair.microtek.data.model.ServerDateAndTimeModel
import com.csplmrepair.microtek.data.model.ServiceChargeModel
import com.csplmrepair.microtek.data.model.TermConditionModel
import com.csplmrepair.microtek.data.model.UPIQRRequest
import com.csplmrepair.microtek.data.model.UPIQRResponse
import com.csplmrepair.microtek.data.model.ValidateSerialImagesModel
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiCallK {

    // =============================== Coroutine Call ============================================================

    @GET("getJob_Details_new.php?")
    fun getJobDetails(@Query("job_no") jobNo: String?): List<JobDetailModel?>?

    @GET("getRepairOfferList.php")
    fun getPartDiscount(): Call<List<QuotationPartDiscountItem>>
    @GET("physical_condition_inv.php")
    fun getPhysConditionInv(): List<PhysicalConditionModel?>?

    @GET("getRepair_Status_v2.php?")
    fun getRepairStatus(@Query("ctype") ctype: String?):List<RepairStatusModel?>?

    @GET("retailer_pincode_wise.php?")
    fun getPartnerType(@Query("pincode") pincode: String?): List<PartnerTypeModel?>?



   // ===============================   JAVA CAll =================================================================

    @GET("getserialmodel_V3.php?")
    fun getSerialNoModelValidation(@Query("serial_no") serialNo: String?): Call<List<SerialNoModelValidateModel>?>?

    @GET("getCustDetailsByGST.php?")
    fun validateGST(@Query("gstno") gstno: String?): Call<GstDTO>?

    @GET("getJob_Details_new.php?")
    fun getJobDetailCall(@Query("job_no") jobNo: String): Call<List<JobDetailResponse>>

    @GET("getServiceCharge.php?")
    fun getServiceCharge(@Query("callType") callType: String?, @Query("modelId") modelId: String?): Call<List<ServiceChargeModel>>


    /* All part coming, part inventory stock + and new part */

    /*4Feb2026_5:42*/
    @GET("getEngStock_ModelwiseLatest_est.php?")
    fun requestInventoryStock(
        @Query("eng_id") engId: String?,
        @Query("model_id") modelId: String?,
        @Query("job_no") jobNo: String?,
        @Query("serial_no") serialNo: String?,
    ): Call<List<InventorStockModel>>

/*    @GET("getEngStock_ModelwiseLatest_v1.php?")
    fun requestInventoryStockJ(
        @Query("eng_id") engId: String?,
        @Query("model_id") modelId: String?,
        @Query("job_no") jobNo: String?,
        @Query("serial_no") serialNo: String?,
    ): Call<List<InventorStockModel>>*/


  /*  @GET("getEngStock_ModelwiseLatest_est.php?")
    fun getModelWiseInventoryStock(
        @Query("eng_id") engId: String?,
        @Query("model_id") modelId: String?,
        @Query("job_no") jobNo: String?,
        @Query("serial_no") serialNo: String?,
    ): Call<List<InventorStockModel>>*/



    @GET("getEngStock.php?")
    fun getEngWiseInventoryStock(
     @Query("eng_id") engId: String?): Call<List<InventorStockModel>>



    /*  part only in inventory is coming */
    /* @GET("getEngStock_ModelwiseLatest.php?")
    fun requestInventoryStock(
        @Query("eng_id") engId: String?,
        @Query("model_id") modelId: String?,
        @Query("job_no") jobNo: String?,
        @Query("serial_no") serialNo: String?,
    ): Call<List<InventorStockModel>>*/

    /* till 1_7.9  */
/*    @FormUrlEncoded
    @POST("save_complaint_new_inv_ep.php")
    fun savePartEstimation(@Field("usersJSON") saveArrayString: String?): Call<List<JobSaveResponse?>?>*/

    /* after 1_7.9 enabled 21Aug2025 */
//    @FormUrlEncoded
//    @POST("save_complaint_new_inv_ep_dis.php")
//    fun savePartEstimation(@Field("usersJSON") saveArrayString: String?): Call<List<JobSaveResponse?>?>

    /* 15Oct2025*/
   /* @FormUrlEncoded
    @POST("save_complaint_new_inv_ep_dis_v2.php")
    fun savePartEstimation(@Field("usersJSON") saveArrayString: String?): Call<List<JobSaveResponse?>?>*/

    @FormUrlEncoded
    @POST("save_complaint_new_inv_ep_dis_v4.php")
    fun savePartEstimation(@Field("usersJSON") saveArrayString: String?): Call<List<JobSaveResponse?>?>


    @GET("change_call_type.php")
    fun saveCallType(
        @Query("job_no") jobNo: String?,
        @Query("new_call_type") newCallType: String,
        @Query("eid") eid: String,
        @Query("latitude") latitude: String,
        @Query("longitude") longitude: String,
        @Query("location_address") locationAddress: String,
        @Query("repair_status") repairStatus: String,
        @Query("call_for") callFor: String,
    ): Call<List<SaveCallTypeResp?>?>


    @GET("bom_master.php?")
    fun getBomPartQty(@Query("model_id") model_id: String?, @Query("partcode") partcode: String?): Call<List<BomPartQtyModel?>?>

    @GET("getPayment_status.php?")
    fun getPaymentStatus(@Query("job_no") jobNo: String?): Call<List<PaymentStatusDetailModel?>?>

    @FormUrlEncoded
    @POST("POST_cust_Registration.php")
    fun saveCustomerDetail(@Field("CustJSON") CustJSON: String?): Call<List<SaveModel>>

    @GET("customer_master.php?")
    fun getRegisterCustomerDetail(@Query("mobile") mobile: String?): Call<List<RegisterUserModel?>?>

    @GET("getPincode_master.php?")
    fun getCustomerLocation(@Query("pincode") pincode: String?): Call<List<CityStateModel?>?>

   @GET("getCallType.php?")
   fun updateCallType(): Call<List<CallForModel?>?>


    @GET("getBankList.php")
    fun getBankNameList(): Call<List<BankNameModel?>>

    @GET("getAlternate_Part.php?")
    fun getReceiveCustomerFaulty(@Query("partcode") partcode: String): Call<List<ReceiveCustomerFaultyModel?>>

   @GET("checkValidSerialStartwithZ.php?")
   fun serialNoStartWithZValidation(@Query("serial_no") serial_no: String): Call<List<SNoWithZValidationModel?>>

/*   @GET("cashfree_orders.php?")
    fun paymentDetails(
       @Query("order_amount") order_amount: String?,
       @Query("customer_id") customer_id: String?,
       @Query("customer_name") customer_name: String?,
       @Query("customer_phone") customer_phone: String?,
       @Query("customer_email") customer_email: String?,
   ): Call<PaymentDetailModel2?>

    *//*@GET("cashfree_orders.php?")*//*
    @GET("cashfree_link.php?")
    fun paymentDetails2(
                       @Query("link_id") link_id: String?,
                       @Query("link_amount") link_amount: String?,
                       @Query("link_purpose") link_purpose: String?,
                       @Query("customer_name") customer_name: String?,
                       @Query("customer_phone") customer_phone: String?,
                       @Query("customer_email") customer_email: String?
    ): Call<ResponseBody?>


    */

    @FormUrlEncoded
    @POST("orderGenerateNew.php?")
    fun paymentDetails2(
        @Field("job_no") jobNo: String?,
        @Field("order_amt") amount: String?,
        @Field("cust_id") custId: String?,
        @Field("cust_mobile") customerPhone: String?,
        @Field("job_detail_json") json: String?
    ): Call<PaymentDetailModel4?>

    @FormUrlEncoded
    @POST("orderGenerate_v1.php")
    fun paymentDetails2(
        @Field("data") data: String?,
        @Field("eid") eid: String?,
    ): Call<PaymentDetailModel4?>

    @GET("getserverdatetime.php")
    fun getVersionUpdates(): Call<MutableList<ServerDateAndTimeModel?>?>?

    @GET("getInitialFinalReading.php?")
    fun getChargingDetail(@Query("job_no") job_no: String?): Call<MutableList<CharingBeforeAfterModel?>?>?

    @GET("getMETData.php?")
    fun getMetDataDetail(@Query("job_no") job_no: String?): Call<MutableList<MetDataModels?>?>?


    /* Play store 3.17 and comment on 27Jan2025 for testing image ocv  */ /*
    @FormUrlEncoded
    @POST("image_upload_microtek_V3.php")
    Call<List<BatterImageUploadMode>> uploadBatteryImageCallBack(@Field("ImageUpload") String imageArrayString);
    */
    @FormUrlEncoded
    @POST("image_upload_microtek_V4.php")
    fun uploadBatteryImageCallBack(@Field("ImageUpload") imageArrayString: String?): Call<MutableList<BatterImageUploadMode?>?>?


    // Running in api 3.15 and 3.16
    /* @FormUrlEncoded
    @POST("save_complaint_new_btr.php?")
    Call<List<BatterySaveModel>> saveBatteryComplaintCallBack(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);  */
    @FormUrlEncoded
    @POST("save_complaint_new_btr_v2.php")
    fun saveBatteryComplaintCallBack(
        @Field("usersJSON") saveArrayString: String?,
        @Query("eid") eid: String?
    ): Call<MutableList<BatterySaveModel?>?>?

    // Running in api 3.14 and Live PlayStore
    /*   @FormUrlEncoded
    @POST("save_complaint_new_btr_tst.php?")
    Call<List<BatterySaveModel>> saveBatteryComplaintCallBack(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);
*/
    @GET("getJob_Details_new.php?")
    fun getJobDetail(@Query("job_no") job_no: String?): Call<MutableList<ComplaintMasterModel?>?>?




    @GET("districtdata.php?")
    fun getPartnerLocation(@Query("customerid") customerid: String?): Call<MutableList<PartnerLocationModel?>?>?

    @GET("physical_condition.php")
    fun getPhysicalConditionCall(): Call<MutableList<PhysicalConditionModel?>?>?

    @GET("physical_condition_inv.php")
    fun getPhysicalConditionCallInv(): Call<MutableList<PhysicalConditionModel?>?>?


    /* before and including 3.20*/ /*@GET("getRepair_Status.php?")
    Call<List<RepairStatusModel>> getRepairStatusCall(@Query("ctype") String ctype);*/
    /* after and including 4*/
    @GET("getRepair_Status_v2.php?")
    fun getRepairStatusCall(@Query("ctype") ctype: String?): Call<List<RepairStatusModel?>?>?


    @GET("getuser.php?")
    fun loginCall(
        @Query("eid") eid: String?,
        @Query("password") password: String?,
        @Query("app_version") app_version: String?,
        @Query("token") token: String?
    ): Call<MutableList<LoginModel?>?>?

    @GET("agreement_master.php?")
    fun termConditionCall(@Query("eid") eid: String?): Call<MutableList<TermConditionModel?>?>?

    @GET("getApprovedSerialData.php?")
    fun getSerialMappedImages(@Query("serial_no") serial_no: String?): Call<ValidateSerialImagesModel?>?

    @POST("checkSerialDuplicate.php?")
    fun checkSerialDuplicate(
        @Query("serialno") serialno: String?,
        @Query("jobno") jobno: String?
    ): Call<MutableList<DuplicationSerialNoModel?>?>?

    @POST("closed_reason_master.php?")
    fun pendingReason(@Query("type") type: String?): Call<MutableList<PendingReasonModel?>?>?


    /* Mapped from Problem Observer */ /*    @GET("solution_master.php?")
    Call<List<FieldSolutionModel>> callFieldSolution(@Query("product_id") String product_id);*/
    @GET("solution_master_new.php?")
    fun callFieldSolution(
        @Query("product_id") product_id: String?,
        @Query("prob_obs") prob_obs: String?
    ): Call<MutableList<FieldSolutionModel?>?>?

    @GET("solution_master_teliphonic.php?")
    fun callFieldTelephonic(
        @Query("product_id") product_id: String?,
        @Query("prob_obs") prob_obs: String?
    ): Call<MutableList<FieldSolutionModel?>?>?


    /*@GET("getFault.php?")
    Call<List<ProblemObserverModel>> getProblemObserver(@Query("product_id") String product_id);*/
    @GET("getFaultNew.php?")
    fun getProblemObserver(
        @Query("product_id") product_id: String?,
        @Query("phys") phys: String?
    ): Call<MutableList<ProblemObserverModel?>?>?

    @GET("getFault.php?")
    fun getProblemObserverInv(@Query("product_id") productId: String?): Call<List<ProblemObserverModel?>?>?



    @GET("getFaultTeliphonic.php?")
    fun getProblemObserverTelephonic(@Query("product_id") product_id: String?): Call<MutableList<ProblemObserverModel?>?>?

    @GET("solution_master.php?")
    fun callFieldSolution2(@Query("product_id") product_id: String?): Call<MutableList<FieldSolutionModel?>?>?

    @GET("solution_master.php?product_id=?")
    fun solutionGivenInv(@Query("product_id") productId: String?): Call<List<FieldSolutionModel?>?>?


    @GET("retailer_pincode_wise.php?")
    fun getPartnerTypeCall(@Query("pincode") pincode: String?): Call<MutableList<PartnerTypeModel?>?>?

    @GET("non_recommended_master.php")
    fun getNonRecommendedCall(): Call<MutableList<NonRecommendedModel?>?>?

    @GET("getEngAMCRejectList.php")
    fun amjRejectionReason(): Call<MutableList<AmcRejectionReasonModel?>?>?


    /*    @GET("checkUnderAgingComplaint.php")
    Call<List<String>> getCheckUnderAgingComplaintCall();*/
    /*    @FormUrlEncoded
    @POST("checkUnderAgingComplaint.php?")
    Call<List<AgingModel>> getCheckUnderAgingComplaintCall(@Field("product_id") String product_id,
                                                           @Field("calulation_source") String calulation_source,
                                                           @Field("new_dop") String new_dop,
                                                           @Field("service_location") String service_location,
                                                           @Field("primary_sale_date") String primary_sale_date); */
    @GET("checkUnderAgingComplaint.php")
    fun getCheckUnderAgingComplaintCall(
        @Query("product_id") product_id: String?,
        @Query("calulation_source") calulation_source: String?,
        @Query("new_dop") new_dop: String?,
        @Query("service_location") service_location: String?,
        @Query("primary_sale_date") primary_sale_date: String?
    ): Call<MutableList<AgingModel?>?>?


    @FormUrlEncoded
    @POST("image_upload_microtek_payment.php")
    fun getPaymentImageUploadCall(@Field("ImageUpload") imageArrayString: String?): Call<MutableList<PaymentModel?>?>?

    @FormUrlEncoded
    @POST("image_upload_microtek_dop_amc.php")
    fun uploadSerialImgLiveDataCall(@Field("ImageUpload") imageUpload: String?): Call<MutableList<ImgResponse?>?>?

    @FormUrlEncoded
    @POST("image_upload_microtek_payment_amc.php")
    fun uploadPaymentImgCall(@Field("ImageUpload") imageUpload: String?): Call<MutableList<ImgResponse?>?>?

    @FormUrlEncoded
    @POST("image_upload_microtek_amc.php")
    fun amcImgUploadCall(@Field("ImageUpload") imageUpload: String?): Call<MutableList<ImgResponse?>?>?


    /*16_5.5 above - 12May2025 */ /*@FormUrlEncoded
    @POST("save_amc_new.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);*/
    /*available from 8.5 changed on 8Sep2025*/
    @FormUrlEncoded
    @POST("save_amc_new2.php")
    fun amcCompSaveCall(@Field("usersJSON") usersJSON: String?): Call<MutableList<SaveCompResp?>?>?


    /*available till 8.4 changed on 8Sep2025*/ /*@FormUrlEncoded
    @POST("save_amc_new1.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);*/
    @FormUrlEncoded
    @POST("save_complaint_teliphonic.php")
    fun telephonicSave(@Field("usersJSON") usersJSON: String?): Call<MutableList<SaveCompResp?>?>?

    @FormUrlEncoded
    @POST("image_upload_microtek_install.php")
    fun installationUploadSiteImgCall(@Field("ImageUpload") imageUpload: String?): Call<MutableList<ImgResponse?>?>?

    @FormUrlEncoded
    @POST("image_upload_microtek.php")
    fun installationUploadImgCall(@Field("ImageUpload") imageUpload: String?): Call<MutableList<ImgResponse?>?>?

    @FormUrlEncoded
    @POST("save_complaint_v2.php?")
    fun installationCompSaveCall(
        @Field("usersJSON") saveArrayString: String?,
        @Query("eid") eid: String?
    ): Call<MutableList<SaveCompResp?>?>?

    @FormUrlEncoded
    @POST("change_cust_address_new.php")
    fun updateAddress(
        @Field("type") type: String?,
        @Field("doc_no") doc_no: String?,
        @Field("customer_id") customer_id: String?,
        @Field("new_address") new_address: String?,
        @Field("eid") eid: String?,
        @Field("latitude") latitude: String?,
        @Field("longitude") longitude: String?,
        @Field("location_address") location_address: String?
    ): Call<MutableList<SaveCompResp?>?>?

    @FormUrlEncoded
    @POST("change_cust_name.php")
    fun nameUpdated(
        @Field("type") type: String?,
        @Field("doc_no") doc_no: String?,
        @Field("customer_id") customer_id: String?,
        @Field("new_cust_name") new_cust_name: String?,
        @Field("eid") eid: String?,
        @Field("latitude") latitude: String?,
        @Field("longitude") longitude: String?,
        @Field("location_address") location_address: String?
    ): Call<MutableList<SaveCompResp?>?>?

    @FormUrlEncoded
    @POST("change_cust_pincode.php")
    fun updateCustomerPincode(
        @Field("type") type: String?,
        @Field("doc_no") doc_no: String?,
        @Field("customer_id") customer_id: String?,
        @Field("new_pincode") new_pincode: String?,
        @Field("eid") eid: String?,
        @Field("latitude") latitude: String?,
        @Field("longitude") longitude: String?,
        @Field("location_address") location_address: String?
    ): Call<MutableList<SaveCompResp?>?>?



    @GET("complaint_master.php?")
    fun getComplaintMasterCall(@Query("eid") eid: String?): Call<MutableList<OptimizedComplaintMasterModel?>?>?

    @GET("resend_scm.php?")
    fun scmResendCall(@Query("job_no") job_no: String?): Call<MutableList<ScmModel?>?>?


    /*todo 26Dec2025 mapping from cancel reason*/ /* @GET("cancel_reason.php")
    Call<List<CancelReasonModel>> getCancelReason(); */
    @GET("cancel_reason_new.php?")
    fun getCancelReason(@Query("type") type: String?): Call<MutableList<CancelReasonModel?>?>?

    @GET("resend_call_cancel_link.php?")
    fun resendCancelLink(@Query("job_no") job_no: String?): Call<MutableList<ResendCancelLinkModel?>?>?

    @GET("get_info.php?client=microteck_eng_app")
    fun requestBaseUrlCall(): Call<BaseUrlModel?>?


    @GET("mic_eng_attendence_report_v1.php?")
    fun checkAttendanceStatus(
        @Query("from") from: String?,
        @Query("to") to: String?,
        @Query("eng_id") eng_id: String?
    ): Call<MutableList<AttendanceStatusResponse?>?>?

    @GET("getServiceQuotData.php?")
    fun getQuotation(@Query("quot_no") quot_no: String?): Call<MutableList<PartQuotationModel?>?>?

    @GET("customer_master.php?")
    fun getRegisterCustomerWithMobile(@Query("mobile") mobile: String?): Call<MutableList<RegisterUserModel?>?>?

    @GET("sendPayTmLink.php?")
    fun getPaymentLint(
        @Query("jobNo") job: String?,
        @Query("contactNo") contactNo: String?,
        @Query("amt") amt: String?
    ): Call<List<PaymentLink?>?>?

    @POST("POSTjob_SRvalidation_appr_new_v2.php")
    @FormUrlEncoded
    fun serialSaveCustomerDetails(@Body CustJSON: String?): Call<MutableList<MutableList<SaveModel?>?>?>?

    @FormUrlEncoded
    @POST("image_upload_microtek_dop_freez_update.php")
    fun serialOtherImgUploadCall(@Field("ImageUpload") imageUpload: String?): Call<MutableList<ImgResponse?>?>?

    @FormUrlEncoded
    @POST("image_upload_microtek_dop_freez.php")
    fun serialImageUploadCall(@Field("ImageUpload") imageUpload: String?): Call<MutableList<ImgResponse?>?>?

    @GET("getEngStock.php?")
    fun getEngStock(@Query("eng_id") engId: String?): Call<List<EngStockDTO>>


    @FormUrlEncoded
    @POST("orderGenerateQR_uat.php")
    fun generateUPIQR(
        @Field("data") data: String?,
        @Field("eid") eid: String?,
    ): Call<UPIQRResponse?>

}