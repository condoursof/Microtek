package com.csplmrepair.microtek.data.retrofit.api;


import com.csplmrepair.microtek.data.model.AgingModel;
import com.csplmrepair.microtek.data.model.AmcRejectionReasonModel;
import com.csplmrepair.microtek.data.model.AttendanceStatusResponse;
import com.csplmrepair.microtek.data.model.BaseUrlModel;
import com.csplmrepair.microtek.data.model.BatterImageUploadMode;
import com.csplmrepair.microtek.data.model.BatterySaveModel;
import com.csplmrepair.microtek.data.model.BillPartnerTypeModel;
import com.csplmrepair.microtek.data.model.BillToMobileResponse;
import com.csplmrepair.microtek.data.model.BomPartQtyModel;
import com.csplmrepair.microtek.data.model.CancelReasonModel;
import com.csplmrepair.microtek.data.model.CharingBeforeAfterModel;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.data.model.DummySerialModel;
import com.csplmrepair.microtek.data.model.DuplicationSerialNoModel;
import com.csplmrepair.microtek.data.model.FieldSolutionModel;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.ImgResponse;
import com.csplmrepair.microtek.data.model.InstallationPaymentItem;
import com.csplmrepair.microtek.data.model.JobModelWiseWtyModel;
import com.csplmrepair.microtek.data.model.LithiumIssueModel;
import com.csplmrepair.microtek.data.model.LoginModel;
import com.csplmrepair.microtek.data.model.MetDataModels;
import com.csplmrepair.microtek.data.model.NonRecommendedModel;
import com.csplmrepair.microtek.data.model.OptimizedComplaintMasterModel;
import com.csplmrepair.microtek.data.model.PartDefective;
import com.csplmrepair.microtek.data.model.PartModelDefective;
import com.csplmrepair.microtek.data.model.PartQuotationModel;
import com.csplmrepair.microtek.data.model.PartnerDetailsModel;
import com.csplmrepair.microtek.data.model.PartnerLocationModel;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.PaymentItem;
import com.csplmrepair.microtek.data.model.PaymentModel;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.data.model.PendingReasonModel;
import com.csplmrepair.microtek.data.model.PhysicalConditionModel;
import com.csplmrepair.microtek.data.model.ProblemObserverModel;
import com.csplmrepair.microtek.data.model.ProductAttributeResponse;
import com.csplmrepair.microtek.data.model.RegisterUserModel;
import com.csplmrepair.microtek.data.model.RepairStatusModel;
import com.csplmrepair.microtek.data.model.ResendCancelLinkModel;
import com.csplmrepair.microtek.data.model.SaveCompResp;
import com.csplmrepair.microtek.data.model.SaveComplaintResponse;
import com.csplmrepair.microtek.data.model.SaveModel;
import com.csplmrepair.microtek.data.model.SaveReschedule;
import com.csplmrepair.microtek.data.model.ScmModel;
import com.csplmrepair.microtek.data.model.SendOtpDTO;
import com.csplmrepair.microtek.data.model.SerialListOKQtyResponse;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.data.model.ServerDateAndTimeModel;
import com.csplmrepair.microtek.data.model.TermConditionModel;
import com.csplmrepair.microtek.data.model.AmcPaymentItem;
import com.csplmrepair.microtek.data.model.WhatsAppNumberSaveResponse;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.google.gson.JsonElement;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiCall {
    @GET("getserverdatetime.php")
    Call<List<ServerDateAndTimeModel>> getVersionUpdates();

    @GET("getInitialFinalReading.php?")
    Call<List<CharingBeforeAfterModel>> getChargingDetail(@Query("job_no") String job_no);

    @GET("getMETData.php?")
    Call<List<MetDataModels>> getMetDataDetail(@Query("job_no") String job_no);

    /* Play store 3.17 and comment on 27Jan2025 for testing image ocv  */
    /*
    @FormUrlEncoded
    @POST("image_upload_microtek_V3.php")
    Call<List<BatterImageUploadMode>> uploadBatteryImageCallBack(@Field("ImageUpload") String imageArrayString);
    */

    @FormUrlEncoded
    @POST("image_upload_microtek_V4.php")
    Call<List<BatterImageUploadMode>> uploadBatteryImageCallBack(@Field("ImageUpload") String imageArrayString);


    // Running in api 3.15 and 3.16
   /* @FormUrlEncoded
    @POST("save_complaint_new_btr.php?")
    Call<List<BatterySaveModel>> saveBatteryComplaintCallBack(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);  */

    @FormUrlEncoded
    @POST("save_complaint_new_btr_v2.php")
    Call<List<BatterySaveModel>> saveBatteryComplaintCallBack(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);

    // Running in api 3.14 and Live PlayStore
 /*   @FormUrlEncoded
    @POST("save_complaint_new_btr_tst.php?")
    Call<List<BatterySaveModel>> saveBatteryComplaintCallBack(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);
*/
    @GET("getJob_Details_new.php?")
    Call<List<ComplaintMasterModel>> getJobDetail(@Query("job_no") String job_no);


    @GET("districtdata.php?")
    Call<List<PartnerLocationModel>> getPartnerLocation(@Query("customerid") String customerid);

    @GET("physical_condition.php")
    Call<List<PhysicalConditionModel>> getPhysicalConditionCall();

    @GET("physical_condition_inv.php")
    Call<List<PhysicalConditionModel>> getPhysicalConditionCallInv();

     /* before and including 3.20*/
    /*@GET("getRepair_Status.php?")
    Call<List<RepairStatusModel>> getRepairStatusCall(@Query("ctype") String ctype);*/

    /* after and including 4*/
    @GET("getRepair_Status_v2.php?")
    Call<List<RepairStatusModel>> getRepairStatusCall(@Query("ctype") String ctype);


    @GET("getserialmodel_V3.php?")
    Call<List<SerialNoModelValidateModel>> getSerialNoModelValidation(@Query("serial_no") String serial_no);

   /* @GET("getserialmodel_V4.php?")
    Call<List<SerialNoModelValidateModel>> serialValidation(@Query("serial_no") String serial_no,@Query("job") String job, @Query("mobile") String mobile);*/

    @GET(WebApi.GET_SERIAL_VALIDATE)
    Call<List<SerialNoModelValidateModel>> serialValidation(@Query("serial_no") String serial_no,@Query("job") String job, @Query("mobile") String mobile);

    @GET("getuser.php?")
    Call<List<LoginModel>> loginCall(@Query("eid") String eid,
                                     @Query("password") String password,
                                     @Query("app_version") String app_version,
                                     @Query("token") String token);

    @GET("agreement_master.php?")
    Call<List<TermConditionModel>> termConditionCall(@Query("eid") String eid);

    /*@GET("getApprovedSerialData.php?")
    Call<ValidateSerialImagesModel> getSerialMappedImages(@Query("serial_no") String serial_no);*/

    @GET("getApprovedSerialData.php?")
    Response<JsonElement> getSerialMappedImages(@Query("serial_no") String serial_no);

    @GET("getApprovedSerialData.php?")
    Call<ResponseBody> getSerialMappedImagess(@Query("serial_no") String serial_no);

    @POST("checkSerialDuplicate.php?")
    Call<List<DuplicationSerialNoModel>> checkSerialDuplicate(@Query("serialno") String serialno, @Query("jobno") String jobno);

    @POST("closed_reason_master.php?")
    Call<List<PendingReasonModel>> pendingReason(@Query("type") String type);

    /* Mapped from Problem Observer */
/*    @GET("solution_master.php?")
    Call<List<FieldSolutionModel>> callFieldSolution(@Query("product_id") String product_id);*/

    @GET("solution_master_new.php?")
    Call<List<FieldSolutionModel>> callFieldSolution(@Query("product_id") String product_id,@Query("prob_obs") String prob_obs);
    @GET("solution_master_teliphonic.php?")
    Call<List<FieldSolutionModel>> callFieldTelephonic(@Query("product_id") String product_id,@Query("prob_obs") String prob_obs);

    /*@GET("getFault.php?")
    Call<List<ProblemObserverModel>> getProblemObserver(@Query("product_id") String product_id);*/

    @GET("getFaultNew.php?")
    Call<List<ProblemObserverModel>> getProblemObserver(@Query("product_id") String product_id, @Query("phys") String phys);

    @GET("getFault.php?")
    Call<List<ProblemObserverModel>> getProblemObserverInv(@Query("product_id") String product_id);

    @GET("getFaultTeliphonic.php?")
    Call<List<ProblemObserverModel>> getProblemObserverTelephonic(@Query("product_id") String product_id);

    @GET("solution_master.php?")
    Call<List<FieldSolutionModel>> callFieldSolution2(@Query("product_id") String product_id);


//  @GET("")
//  Call<List<EngPartnerTypeDistributorModel>> getEngPartnerTypeDistributorList(@Query("") String type);

    @GET("retailer_pincode_wise.php?")
    Call<List<PartnerTypeModel>> getPartnerTypeCall(@Query("pincode") String pincode);

    @GET("retailer_state_wise.php")
    Call<List<BillPartnerTypeModel>> getBillPartnerTypeCall(@Query("state") String state);

    @GET("non_recommended_master.php")
    Call<List<NonRecommendedModel>> getNonRecommendedCall();

    @GET("getEngAMCRejectList.php")
    Call<List<AmcRejectionReasonModel>> amjRejectionReason();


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
    Call<List<AgingModel>> getCheckUnderAgingComplaintCall(@Query("product_id") String product_id,
                                                           @Query("calulation_source") String calulation_source,
                                                           @Query("new_dop") String new_dop,
                                                           @Query("service_location") String service_location,
                                                           @Query("primary_sale_date") String primary_sale_date);


    @FormUrlEncoded
    @POST("image_upload_microtek_payment.php")
    Call<List<PaymentModel>> getPaymentImageUploadCall(@Field("ImageUpload") String imageArrayString);

    @FormUrlEncoded
    @POST("image_upload_microtek_dop_amc.php")
    Call<List<ImgResponse>> uploadSerialImgLiveDataCall(@Field("ImageUpload") String imageUpload);

    @FormUrlEncoded
    @POST("image_upload_microtek_payment_amc.php")
    Call<List<ImgResponse>> uploadPaymentImgCall(@Field("ImageUpload") String imageUpload);

    @FormUrlEncoded
    @POST("image_upload_microtek_payment.php")
    Call<List<ImgResponse>> uploadInsalPaymentImgCall(@Field("ImageUpload") String imageUpload);

    @FormUrlEncoded
    @POST("image_upload_microtek_amc.php")
    Call<List<ImgResponse>> amcImgUploadCall(@Field("ImageUpload") String imageUpload);

    /*16_5.5 above - 12May2025 */
    /*@FormUrlEncoded
    @POST("save_amc_new.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);*/

    /*available from 8.5 changed on 8Sep2025*/

    @FormUrlEncoded
    @POST("save_amc_payment_new.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);

    /*1Dec2025*/
    /*@FormUrlEncoded
    @POST("save_amc_payment.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);*/

    /* 25Nov2025*/
    /* @FormUrlEncoded
    @POST("save_amc_new3.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);*/

    /*@FormUrlEncoded
    @POST("save_amc_new2.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);*/


    /*available till 8.4 changed on 8Sep2025*/
    /*@FormUrlEncoded
    @POST("save_amc_new1.php")
    Call<List<SaveCompResp>> amcCompSaveCall(@Field("usersJSON") String usersJSON);*/

    @FormUrlEncoded
    @POST("save_complaint_teliphonic.php")
    Call<List<SaveCompResp>> telephonicSave(@Field("usersJSON") String usersJSON);

    @FormUrlEncoded
    @POST("image_upload_microtek_install.php")
    Call<List<ImgResponse>> installationUploadSiteImgCall(@Field("ImageUpload") String imageUpload);
    @FormUrlEncoded
    @POST("image_upload_microtek.php")
    Call<List<ImgResponse>> installationUploadImgCall(@Field("ImageUpload") String imageUpload);

    @FormUrlEncoded
    @POST("save_complaint_install_payment_new.php?")
    Call<List<SaveCompResp>> installationCompSaveCall(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);

    @FormUrlEncoded
    @POST("save_complaint_install_payment_commission.php")
    Call<List<SaveCompResp>> installationCommissionSaveCall(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);

    @FormUrlEncoded
    @POST("job_re_schedule.php")
    Call<List<SaveReschedule>> rescheduleAppointment(
            @Field("job_no") String jobNo,
            @Field("rescheduling_reason") String reason,
            @Field("rescheduling_date") String date,
            @Field("rescheduling_time") String time,
            @Field("eid") String eid,
            @Field("latitude") String lat,
            @Field("longitude") String lon,
            @Field("location_address") String address
    );

    @FormUrlEncoded
    @POST("checkVRLAProduct.php")
    Call<List<SaveReschedule>> rescheduleAppointment(
            @Field("job_no") String jobNo,
            @Field("serial_no") String serial_no,
            @Field("eid") String eid,
            @Field("latitude") String lat,
            @Field("longitude") String lon,
            @Field("location_address") String address
    );

    /*1Dec2025*/
    /* @FormUrlEncoded
    @POST("save_complaint_install_payment.php?")
    Call<List<SaveCompResp>> installationCompSaveCall(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);*/

    /*27Nov220025*/
    /*  @FormUrlEncoded
    @POST("save_complaint_v2.php?")
    Call<List<SaveCompResp>> installationCompSaveCall(@Field("usersJSON") String saveArrayString, @Query("eid") String eid);*/

    @FormUrlEncoded
    @POST("change_cust_address_new.php")
    Call<List<SaveCompResp>> updateAddress(@Field("type") String type,
                                           @Field("doc_no") String doc_no,
                                           @Field("customer_id") String customer_id,
                                           @Field("new_address") String new_address,
                                           @Field("eid") String eid,
                                           @Field("latitude") String latitude,
                                           @Field("longitude") String longitude,
                                           @Field("location_address") String location_address);

    @FormUrlEncoded
    @POST("change_cust_name.php")
    Call<List<SaveCompResp>> nameUpdated(@Field("type") String type,
                                           @Field("doc_no") String doc_no,
                                           @Field("customer_id") String customer_id,
                                           @Field("new_cust_name") String new_cust_name,
                                           @Field("eid") String eid,
                                           @Field("latitude") String latitude,
                                           @Field("longitude") String longitude,
                                           @Field("location_address") String location_address);

    /*19Jun2025*/
/*    @FormUrlEncoded
    @POST("change_cust_address.php")
    Call<List<SaveCompResp>> updateAddress(@Field("type") String type,
                                           @Field("doc_no") String doc_no,
                                           @Field("customer_id") String customer_id,
                                           @Field("new_address") String new_address
                                           *//*@Field("old_address") String old_address*//*);*/

  /*  @FormUrlEncoded
    @POST("change_cust_address.php")
    Call<List<SaveCompResp>> updateAddress(@Field("usersJSON") String saveArrayString);*/


    @GET("complaint_master.php?")
    Call<List<OptimizedComplaintMasterModel>> getComplaintMasterCall(@Query("eid") String eid);

    @GET("resend_scm.php?")
    Call<List<ScmModel>> scmResendCall(@Query("job_no") String job_no);



    /*todo 26Dec2025 mapping from cancel reason*/
   /* @GET("cancel_reason.php")
    Call<List<CancelReasonModel>> getCancelReason(); */

    @GET("cancel_reason_new.php?")
    Call<List<CancelReasonModel>> getCancelReason(@Query("type") String type);

    @GET("resend_call_cancel_link.php?")
    Call<List<ResendCancelLinkModel>> resendCancelLink(@Query("job_no") String job_no);

    @GET("get_info.php?")
    Call<BaseUrlModel> requestBaseUrlCall(@Query("client") String client);

    /*@GET("get_info.php?client=microteck_eng_app_beta")
    Call<BaseUrlModel> requestBaseUrlCall();*/

    @GET("bom_master.php?")
    Call<List<BomPartQtyModel>> getBomPartQty(@Query("model_id") String model_id, @Query("partcode") String partcode);

    @GET("mic_eng_attendence_report_v1.php?")
    Call<List<AttendanceStatusResponse>> checkAttendanceStatus(@Query("from") String from,
                                                               @Query("to") String to,
                                                               @Query("eng_id") String eng_id
                                                             );

    @GET("getServiceQuotData.php?")
    Call<List<PartQuotationModel>> getQuotation(@Query("quot_no") String quot_no);

    @GET("getPayment_status.php?")
    Call<List<PaymentStatusDetailModel>> getPaymentStatus(@Query("job_no") String job_no);

    @GET("getPaymentItemList.php?")
    Call<List<PaymentItem>> getPaymentItemList(@Query("job_no") String job_no);

    @GET("getInstallPaymentItemList.php?")
    Call<List<InstallationPaymentItem>> getInstallPaymentItemList(@Query("job_no") String job_no);

    @GET("getAMCPaymentItemList.php?")
    Call<List<AmcPaymentItem>> getAMCPaymentItemList(@Query("job_no") String job_no);

    @GET("customer_master.php?")
    Call<List<RegisterUserModel>> getRegisterCustomerWithMobile(@Query("mobile") String mobile);

/*    @FormUrlEncoded
    @POST("POST_cust_Registration.php")
    Call<List<SaveModel>> saveCustomerDetails(@Field("CustJSON") String CustJSON) ;

*//*   // @Multipart
    @POST("POST_cust_Registration.php")
    Call<List<SaveModel>> saveCustomerDetails2(@Body RequestBody jsonObject);
    *//*

    @Multipart
    @POST("POST_cust_Registration.php")
    Call<List<SaveModel>> saveCustomerDetails2(@Body MultipartBody jsonObject);


    *//*("CustJSON")*//*
    @POST("POST_cust_Registration.php")
    @FormUrlEncoded
    Call<List<SaveModel>> saveCustomerDetails2(@Body JSONObject CustJSON);

    *//*("CustJSON")*//*
    @POST("POST_cust_Registration.php")
    @FormUrlEncoded
    Call<List<SaveModel>> saveCustomerDetails2(@Body Map<String,JSONObject> CustJSON);

    @Multipart
    @POST("POST_cust_Registration.php")
    Call<List<SaveModel>> saveCustomerDetails2(@Part MultipartBody.Part custJson);

    @POST("POST_cust_Registration.php")
    Call<List<SaveModel>> saveCustomerDetails2(@Body RequestBody body);*/


    @POST("POSTjob_SRvalidation_appr_new_v2.php")
    @FormUrlEncoded
    Call<List<List<SaveModel>>> serialSaveCustomerDetails(@Body String CustJSON);

    @Multipart
    @POST("single_image_uploader.php")
    Call<ResponseBody> uploadSingleImageRaw(  @Part("o") RequestBody operation,
                                              @Part("ref_doc") RequestBody refDoc,
                                              @Part MultipartBody.Part file);

 /*   @Multipart
    @POST("single_image_uploader.php")
    Call<SingleImageUploadResponse> uploadSingleImage(@Part MultipartBody.Part file);

    @Multipart
    @POST("single_image_uploader.php")
    Call<List<SingleImageUploadResponse>> uploadSingleImageList(@Part MultipartBody.Part file);*/

    @FormUrlEncoded
    @POST("image_upload_microtek_dop_freez_update.php")
    Call<List<ImgResponse>> serialOtherImgUploadCall(@Field("ImageUpload") String imageUpload);

    @FormUrlEncoded
    @POST("image_upload_microtek_dop_freez.php")
    Call<List<ImgResponse>> serialImageUploadCall(@Field("ImageUpload") String imageUpload);

    @GET("getEngSrList.php?")
    Call<List<SerialListOKQtyResponse>> serialList(
            @Query("eid") String eid,
            @Query("partcode") String partcode,
            @Query("typ") String typ
    );


    @FormUrlEncoded
    @POST("update_gst_info.php?")
    Call<List<GstInfoDTO>> gstDetailsSave(@Field("job_no") String jobNo,
                                          @Field("customer_type") String customerType,
                                          @Field("gst_no") String gstNo,
                                          @Field("customer_name") String customerName,
                                          @Field("customer_address") String customerAddress,
                                          @Field("customer_city_name") String customerCityName,
                                          @Field("customer_city_id") String customerCityId,
                                          @Field("customer_state_name") String customerStateName,
                                          @Field("customer_state_id") String customerStateId,
                                          @Field("customer_pincode") String customerPincode
                                );


    @FormUrlEncoded
    @POST("update_amc_gst_info.php?")
    Call<List<GstInfoDTO>> amcGstDetailsSave(@Field("amcid") String jobNo,
                                          @Field("customer_type") String customerType,
                                          @Field("gst_no") String gstNo,
                                          @Field("customer_name") String customerName,
                                          @Field("customer_address") String customerAddress,
                                          @Field("customer_city_name") String customerCityName,
                                          @Field("customer_city_id") String customerCityId,
                                          @Field("customer_state_name") String customerStateName,
                                          @Field("customer_state_id") String customerStateId,
                                          @Field("customer_pincode") String customerPincode
                                );

/*11Dec2026*/
  /*  @GET("checkWarrantyStatus.php?")
    Call<List<JobModelWiseWtyModel>> getJobModelWiseWarranty(@Query("job_no") String job, @Query("model_id") String modelId,@Query("dop") String dop);   */

    @GET("checkWarrantyStatusSr.php?")
    Call<List<JobModelWiseWtyModel>> getJobModelWiseWarranty(@Query("job_no") String job, @Query("model_id") String modelId,@Query("dop") String dop,@Query("serial_no") String sr);

    @POST("send_otp_for_wtsapp.php")
    @FormUrlEncoded
    Call<List<SendOtpDTO>> sentOTPForWtsAppNumberVerify(@Field("job_no") String joNo,
                                                        @Field("mobile_no") String mobile,
                                                        @Field("wtsapp_enable_flag") String flag);

    @POST("update_whatsapp_no.php")
    @FormUrlEncoded
    Call<List<WhatsAppNumberSaveResponse>> saveWhatsAppNumber(@Field("job_no") String joNo,
                                                              @Field("eid") String eid,
                                                              @Field("wtsapp_no") String mobile,
                                                              @Field("latitude") String latitude,
                                                              @Field("longitude") String longitude,
                                                              @Field("location_address") String location_address,
                                                              @Field("wtsapp_enable_flag") String flag);
    @FormUrlEncoded
    @POST("save_complaint_new_inv_payment_product.php")
    Call<List<SaveComplaintResponse>> saveProductComplaint(@Field("usersJSON") String body);

    @FormUrlEncoded
    @POST("save_complaint_new_inv_payment_product_lith.php")
    Call<List<SaveComplaintResponse>> saveProductComplaintLith(@Field("usersJSON") String body);

    @FormUrlEncoded
    @POST("save_complaint_new_inv_payment_repair_v2.php")
    Call<List<SaveComplaintResponse>> saveRepairComplaint(@Field("usersJSON") String body);

    @FormUrlEncoded
    @POST("save_complaint_new_inv_payment_repair_v2_lith.php")
    Call<List<SaveComplaintResponse>> saveRepairComplaintLith(@Field("usersJSON") String body);

    @GET("retailer_info.php")
    Call<List<PartnerDetailsModel>> getPartnerDetail(@Query("userid") String userid);

    @GET("retailer_validate.php")
    Call<List<BillToMobileResponse>> validateBillPhone(@Query("mobile") String mobile);
    @GET("get_internal_condition.php")
    Call<List<LithiumIssueModel>> getInternalConditionCall();

    @GET("get_cell_condition.php")
    Call<List<LithiumIssueModel>> getCellConditionCall();

    @GET("get_bms_condition.php")
    Call<List<LithiumIssueModel>> getBMSConditionCall();

    @GET("fg_wise_attribute_master.php")
    Call<ProductAttributeResponse> getProductAttribute(@Query("product_id") String productId, @Query("model_id") String modelId);

 /*   @GET("getDummySrNo.php?")
    Call<List<DummySerialModel>> getDummySerialNumber(@Query("job_no") String jobNo, @Query("partcode") String partCode); */

    @GET("getDummySrNo.php?")
    Call<DummySerialModel> getDummySerialNumber(@Query("job_no") String jobNo, @Query("partcode") String partCode);


    /*@POST("API/getAllPartsJobWise.php")
    Call<List<PartModelDefective>> getPartModelWise(
            @Body RequestBody body
    );*/

   /* @Multipart
    @POST("getAllPartsJobWise.php")
    Call<List<PartModelDefective>> getPartModelWise(
            @Part("job_no") RequestBody jobNo,
            @Part("eng_id") RequestBody eid
    );*/

    @Multipart
    @POST("getAllPartsJobWise.php")
    Call<List<PartDefective>> getPartModelWise(
            @Part("job_no") RequestBody jobNo,
            @Part("eng_id") RequestBody eid
    );

}
