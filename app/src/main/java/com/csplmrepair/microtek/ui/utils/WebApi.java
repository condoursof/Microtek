package com.csplmrepair.microtek.ui.utils;

/*Created by cspc-6 on 23/8/17.*/



public class WebApi {

    public static String BASE_URL = "";

    public static final String SND_SMS = BASE_URL+"resend_scm.php?job_no=";
    public static final String IMAGE_UPLOAD = BASE_URL+"image_upload_microtek.php";

   /* pcb image added by kajal 11Mar2025 */
    public static final String AMC_IMAGE_UPLOAD = BASE_URL+"image_upload_microtek_amc.php";
    public static final String IMAGE_UPLOAD_P = BASE_URL+"image_upload_microtek_payment.php";
    public static final String IMAGE_UPLOAD_DOP = BASE_URL+"image_upload_microtek_dop_freez.php";

   //Inveter Battery Image Save API
    // public static final String IMAGE_UPLOAD = BASE_URL+"image_upload_microtek_V2.php";
    public static final String IMAGE_UPLOAD_Btr = BASE_URL+"image_upload_microtek_V3.php";
    public static final String IMAGE_UPLOAD_INSTALL = BASE_URL+"image_upload_install_microtek.php";
    //public static final String ATTENDANCE = BASE_URL+"mic_attendence.php";
    //public static final String GET_ATTENDANCE_REPORT = BASE_URL+"mic_eng_attendence_report.php?from=";
//TODO Use only testing purpose
    public static final String ATTENDANCE = BASE_URL+"mic_attendence_v1.php";
    public static final String GET_ATTENDANCE_REPORT = BASE_URL+"mic_eng_attendence_report_v1.php?from=";
    //TODO Use only testing purpose

    public static final String NOTICE = BASE_URL+"notice_data.php";
    public static final String GET_INSTALLATION_DATA = BASE_URL+"Installation_master.php?eid=";
    /*4.4 above version used this api*/
   // public static final String GET_PART = BASE_URL+"getPart.php?modelid=";
    public static final String GET_PART = BASE_URL+"getPartNew.php?modelid=";
    public static final String BOM_PART_QTY = BASE_URL+BASE_URL+"bom_master.php?model_id=";
    public static final String GET_REASON = BASE_URL+"reason_master.php";

    /*Todo 26Feb2025 mapped Solution Given with problem observer */
    public static final String GET_SOLUTION_OLD = BASE_URL+"solution_master.php?product_id=";
    public static final String GET_SOLUTION = BASE_URL+"solution_master_new.php?product_id=";
    public static final String GET_VOC = BASE_URL+"getFault.php?product_id=";

   /*
   todo kajal@testing Process has changed
   *  */
   // public static final String GET_SERIAL_VALIDATE = BASE_URL+"getserialmodel.php?serial_no=";

    /*25Feb2026 => validate mobile*/
   // public static final String GET_SERIAL_VALIDATE = BASE_URL+"getserialmodel_V3.php?serial_no=";
    public static final String GET_SERIAL_VALIDATE = BASE_URL+"getserialmodel_V4.php?serial_no=";
    public static final String SEND_OTP = BASE_URL+"send_otp_for_prod.php?job_no=";
    public static final String GET_LATEST_APP_VERSION = BASE_URL+"getApp_Version.php";



    public static final String GET_COMPLAINT = BASE_URL+"complaint_master.php?eid=";
 public static final String GET_COMPLAINT_NEW = BASE_URL+"complaint_master_lith.php?eid=";
    public static final String GET_SERVER_DATETIME = BASE_URL+"getserverdatetime.php";
    public static final String LEAVE_APP = BASE_URL+"leave_app.php?eid=";
    public static final String GET_LEAVE_VIEW = BASE_URL+"getleaveview.php?eid=";
    public static final String GET_ENG_STOCK = BASE_URL+"getEngStock.php?eng_id=";
    //  public static final String CHANGE_PASSWORD = BASE_URL+"change_password.php?userid=";
    public static final String CHANGE_PASSWORD = BASE_URL+"change_password_new.php?userid=";
    //  public static final String getJobDetails = BASE_URL+"getJob_Details.php?job_no=";
    //-------------Testing Api____________________//
    public static final String getJobDetails = BASE_URL+"getJob_Details_new.php?job_no=";
    public static final String getJobDetailsNew = BASE_URL+"getJob_Details_new_lith.php?job_no=";
    public static final String getSaveProductNew = BASE_URL+"save_complaint_new_inv_payment_product.php";
    public static final String getSaveRepairNew = BASE_URL+"save_complaint_new_inv_payment_repair.php";

    /* Till 3.20*/
   // public static final String getRepairStatus = BASE_URL+"getRepair_Status.php?ctype=";
    /* From version code = 4*/
     /*5.5 and below*/
   /* public static final String getRepairStatus = BASE_URL+"getRepair_Status_v2.php?ctype=";*/
    /*5.6 and above*/
    public static final String getRepairStatus = BASE_URL+"getRepair_Status_v3.php?ctype=";
    public static final String REPAIR_STATUS_INSTALLATION = BASE_URL+"getRepair_Status_install.php?ctype=Installation";
    public static final String getJobCounts = BASE_URL+"getjob_counts.php?eid=";
    public static final String GET_PART_SERIAL = BASE_URL+"getEngStock_Serial.php?eng_id=";
    public static final String GET_REQUEST_REASON = BASE_URL+"request_reason.php";
    public static final String PENDING_REASON_INSTALLATION = BASE_URL+"pending_reason_install.php";
    public static final String GET_CLOSE_REASON = BASE_URL+"closed_reason_master.php?";

    /*public static final String GET_CANCEL_REASON = BASE_URL+"cancel_reason.php";*/
    public static final String GET_CANCEL_REASON = BASE_URL+"cancel_reason_new.php?type=";
    public static final String GET_SPARE_TOOL = BASE_URL+"sparetool.php?eid=";
    public static final String GET_STOCK_RECEIVE_LIST = BASE_URL+"getStockReceive_Details.php?eng_id=";

    //  Todo this api url comment
    // public static final String POST_RECEIVE_STOCK = BASE_URL+"getStockEng_Receive.php";

    //  Todo this api url use for testing purpose
   /* 15May2025 */
   // public static final String SAVE_COMPLAINT1 = BASE_URL+"save_complaint_new.php?eid=";
    /*public static final String SAVE_COMPLAINT1 = BASE_URL+"save_complaint_new_inv.php?eid=";*/
    /*public static final String SAVE_COMPLAINT1 = BASE_URL+"save_complaint_new_inv_v2.php?eid=";*/
    /*public static final String SAVE_COMPLAINT1 = BASE_URL+"save_complaint_new_inv_v3.php?eid=";*/
     /*2Dec2025*/
    /*public static final String SAVE_COMPLAINT1 = BASE_URL+"save_complaint_new_inv_v4.php?eid=";*/
    public static final String SAVE_COMPLAINT1 = BASE_URL+"save_complaint_new_inv_payment.php?eid=";

    /*public static final String SAVE_COMPLAINT1 = BASE_URL+"save_complaint_new_inv_v5.php?eid=";*/
    public static final String POST_RECEIVE_STOCK = BASE_URL+"getStockEng_Receive_new.php";
    //  Todo this api url use for testing purpose

    public static final String IMAGE_UPLOAD_part = BASE_URL+"image_upload_serial_repair.php";
    public static final String IMAGE_UPLOAD_LOD_SERIAL = BASE_URL+"image_upload_serial_repair_old_srl.php";
    public static final String IMAGE_UPLOAD1 = BASE_URL+"image_upload_serial.php";
    public static final String DISPATCH_FAULTY_STOCK = BASE_URL+"Eng_faultyDispatch.php";
    public static final String GET_FAUTY_STOCK = BASE_URL+"pendingFaulty_Eng.php?eng_id=";
    public static final String GET_DISPATCHED_STOCK = BASE_URL+"getFaulty_Details.php?eng_id=";
    public static final String RETURN_STOCK = BASE_URL+"eng_fresh_dispatch.php";
    public static final String RETURN_STOCK2 = BASE_URL+"eng_fresh_dispatch_v2.php";
    public static final String RETURN_STOCK_LIST = BASE_URL+"freshstocklist.php?eng_id=";
    public static final String GET_TOOL_LIST = BASE_URL+"getToolReqList.php?toolType=";
    public static final String GET_TOOL_TYPE_LIST = BASE_URL+"getPart_Cat.php";
    public static final String GET_TOOLKIT_REQ = BASE_URL+"toolkiststocklist.php?eng_id=";
    public static final String GET_INSTALLATION_DETAIL = BASE_URL+"getInstallation_data.php?job_no=";
    public static final String DigitalImageUpload = BASE_URL+"digitalimage_upload.php";
    public static final String SAVE_COMPLAINT = BASE_URL+"save_complaint.php?eid=";
    public static final String SAVE_BATTERY_COMPLAINT = BASE_URL+"save_complaint_new_btr.php?eid=";

    //public static final String PERFORMANCE_DATE_FILTER = BASE_URL+"comp_data_engwise_new.php?eid=";
    public static final String POST_DOP_STATUS = BASE_URL+"validatedob.php?job_no=";
    public static final String GET_DOP_STATUS = BASE_URL+"approveresponse.php?job_no=";
    public static final String COMPLAINT_DATA_ENGWISE = BASE_URL+"comp_data_engwise.php?eid=";
    public static final String WARRANTY_REASON = BASE_URL+"warranty_reason.php";
    /* 21Feb2025 */
    //public static final String getStockModelWise = BASE_URL+"getEngStock_Modelwise.php?eng_id=";

    /* 6Mar2025 */
  /*  public static final String getStockModelWise = BASE_URL+"getEngStock_ModelwiseNew.php?eng_id=";*/
    /* in 5.1 above version used this api 18April2025 */
   // public static final String getStockModelWise = BASE_URL+"getEngStock_ModelwiseNew1.php?eng_id=";
      /* below 6.1*/
   // public static final String getStockModelWise = BASE_URL+"getEngStock_ModelwiseNew2.php?eng_id=";
    /*4Feb2026_5:40*/
    /*public static final String getStockModelWise = BASE_URL+"getEngStock_ModelwiseLatest.php?eng_id=";*/
    public static final String getStockModelWise = BASE_URL+"getEngStock_ModelwiseLatest_v1.php?eng_id=";
    public static final String GET_AMC_LIST = BASE_URL+"getAMC_data.php?eid=";
    public static final String GET_AMC_DETAIL = BASE_URL+"getAMC_Details.php?amc_id=";
    /* 7-March-2025 */
  //  public static final String GET_AMC_STATUS = BASE_URL+"getAMC_Status.php";
    public static final String GET_AMC_STATUS = BASE_URL+"getAMC_Status_new.php";
    /* 7-March-2025 */
   // public static final String SAVE_AMC_DETAIL = BASE_URL+"save_amc.php";
    public static final String SAVE_AMC_DETAIL = BASE_URL+"save_amc_new.php";
    public static final String GET_AMC_CLOSED_LIST = BASE_URL+"getamc_list.php?eid=";
    public static final String POST_EXPENSES = BASE_URL+"postExpense.php";
    public static final String POST_EXPENSES_IMG = BASE_URL+"upload_Expimage.php";
    public static final String GET_EXPENSES_DETAIL = BASE_URL+"eng_expense_master.php?eng_id=";
    public static final String TRAINING_SUB_LIST = BASE_URL+"training_master.php";
    public static final String TRAINING_POST = BASE_URL+"training_request.php";
    public static final String TRAINING_LIST = BASE_URL+"get_training_req.php?eng_id=";
    public static final String PAY_LINK_POST = "http://microtek.cancrm.in/sendPayTmLink.php?contactNo=";

    public static final String ELECTRIC_FAIL = BASE_URL+"electric_failure.php";
    public static final String POST_TERMS_CON = BASE_URL+"postTermsConData.php?engId=";
    public static final String GET_TERMS_FLAG = BASE_URL+"agreement_master.php?eid=";
    public static final String POST_CUS_SUPPORT = BASE_URL+"postCustomerSupportDetails.php";
    public static final String POST_PUNCH_DETAILS = BASE_URL+"postPunchDetails.php";
    public static final String GET_SUPPORT_LIST = BASE_URL+"enggsupport_list.php?eid=";
    public static final String PAYMENT_COLLECTION = BASE_URL+"pending_payment_collection.php?eid=";
    public static final String POST_COLLECTION = BASE_URL+"postcollectiondata.php";
    public static final String COLLECTION_LIST = "";
    public static final String eng_fresh_2Faulty = BASE_URL+"eng_fresh_2Faulty.php";
    //public static final String calllog = BASE_URL+"postCallDetails.php";
    /* 4.3 before version used this api*/
   // public static final String calllog = BASE_URL+"postCallDetails1.php";
    /* 4.3 and above version used this api*/
    public static final String calllog = BASE_URL+"postCallDetails2.php";
    public static final String Part_Defective_List = BASE_URL+"getfresh2faulty_list.php?eng_id=";
    public static final String ForgatePassword = BASE_URL+"check_user_type.php?userid=";
    public static final String ForgatePasswordLink = BASE_URL+"send_password_reset_link.php?id=";
    public static final String battery_brand = BASE_URL+"battery_brand.php";
   public static final String getAlternate_Part = BASE_URL+"getAlternate_Part.php?partcode=";
    //public static final String getAlternate_Part = BASE_URL+"getAlternate_Part_New.php?partcode=";
    public static final String Get_Service_charge = BASE_URL+"getServiceCharge.php?calltype=";


    //public static final String Save_Serial_Validate_data = BASE_URL+"POSTjob_SRvalidation.php?";
    public static final String GET_SERIAL_NUMBER_VALIDATE = BASE_URL+"getserialmodel_V3.php?serial_no=";
    //Todo change date 5-18-2023--- for testing//
    //public static final String Save_Serial_Validate_data = BASE_URL+"POSTjob_SRvalidation_new.php";

    //Todo change date Jan-08-2025--- for testing//
    /*public static final String Save_Serial_Validate_data = BASE_URL+"POSTjob_SRvalidation_appr.php";*/

    /*4.5 above version*/
    //public static final String Save_Serial_Validate_data = BASE_URL+"POSTjob_SRvalidation_appr_tst.php";
     /* till 7.1 2july2025*/
    //public static final String Save_Serial_Validate_data = BASE_URL+"POSTjob_SRvalidation_appr_new.php";

    /*7.2 above 2July2025*/
  /*  public static final String Save_Serial_Validate_data = BASE_URL+"POSTjob_SRvalidation_appr_new_v2.php";*/

  /*API Change Sold_unsold_process*/
    public static final String Save_Serial_Validate_data = BASE_URL+"POSTjob_SRvalidation_appr_new_v3.php";
    public static final String englocation = BASE_URL+"get_englocation.php";


    //Battery Repair APIs
    /*public static final String btr_before_initial = BASE_URL+"PostInitial_BTR.php?";
    public static final String btr_after_initial = BASE_URL+"PostBTR_AfterCharing.php?"; */

 /* 5.5 above and below 5.9*/
/*    public static final String btr_before_initial = BASE_URL+"PostInitial_BTR_new.php";
    public static final String btr_after_initial = BASE_URL+"PostBTR_AfterCharing_new.php";*/

 /*version 5.9*/
 public static final String btr_before_initial = BASE_URL+"PostInitial_BTR_new1.php";
 public static final String btr_after_initial = BASE_URL+"PostBTR_AfterCharing_new1.php";
 public static final String ONLINE_COMM = BASE_URL+"online_insta_commis.php?job_no=";



}