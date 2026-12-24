package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class JobDetailResponse(
                         @SerializedName("cust_id")
                          @Expose
                          var custId: String? = null,

                          @SerializedName("job_no")
                          @Expose
                          var jobNo: String? = null,

                          @SerializedName("open_date")
                          @Expose var openDate: String? = null,

                          @SerializedName("serial_no") @Expose var serialNo: String? = null,

                          @SerializedName("amc_expiry_date") @Expose var amcExpiryDate: Any? = null,

                          @SerializedName("amcid") @Expose var amcid: Any? = null,

                          @SerializedName("problem_detail") @Expose var problemDetail: String? = null,

                          @SerializedName("warranty_status") @Expose var warrantyStatus: String? = null,

                          @SerializedName("model") @Expose var model: String? = null,

                          @SerializedName("product_id") @Expose var productId: String? = null,

                          @SerializedName("product_name") @Expose var productName: String? = null,

                          @SerializedName("repair_status") @Expose var repairStatus: String? = null,
                          @SerializedName("status_name") @Expose var statusName: String? = null,
                          @SerializedName("dop") @Expose var dop: String? = null,
                          @SerializedName("scm") @Expose var scm: String? = null,
                          @SerializedName("unhapppy_code") @Expose var unhapppyCode: String? = null,
                          @SerializedName("cancel_reason") @Expose var cancelReason: String? = null,
                          @SerializedName("test_met") @Expose var testMet: String? = null,
                          @SerializedName("temp") @Expose var temp: String? = null,
                          @SerializedName("use_alt_no") @Expose var useAltNo: String? = null,
                          @SerializedName("complaint_remark") @Expose var complaintRemark: String? = null,
                          @SerializedName("modelid") @Expose var modelid: String? = null,
                          @SerializedName("name") @Expose var name: String? = null,
                          @SerializedName("contact_no") @Expose var contactNo: String? = null,
                          @SerializedName("residence_number") @Expose var residenceNumber: String? = null,
                          @SerializedName("address1") @Expose var address1: String? = null,
                          @SerializedName("address2") @Expose var address2: String? = null,
                          @SerializedName("city") @Expose var city: String? = null,
                          @SerializedName("state") @Expose var state: String? = null,
                          @SerializedName("pincode") @Expose var pincode: String? = null,
                          @SerializedName("close_date") @Expose var closeDate: String? = null,
                          @SerializedName("punch_time") @Expose var punchTime: String? = null,
                          @SerializedName("warr_void") @Expose var warrVoid: String? = null,
                          @SerializedName("void_reason") @Expose var voidReason: String? = null,
                          @SerializedName("call_type") @Expose var callType: String? = null,
                          @SerializedName("charger_installed") @Expose var chargerInstalled: String? = null,
                          @SerializedName("charger_installed_date") @Expose var chargerInstalledDate: String? = null,
                          @SerializedName("charger_installed_time") @Expose var chargerInstalledTime: String? = null,
                          @SerializedName("charger_removed") @Expose var chargerRemoved: String? = null,
                          @SerializedName("charger_remove_dt") @Expose var chargerRemoveDt: String? = null,
                          @SerializedName("charger_remove_time") @Expose var chargerRemoveTime: String? = null,
                          @SerializedName("top_lid") @Expose var topLid: String? = null,
                          @SerializedName("containter") @Expose var containter: String? = null,
                          @SerializedName("terminal") @Expose var terminal: String? = null,
                          @SerializedName("invoice_no")
                          @Expose
                          var invoiceNo: String = "NA",
                          @SerializedName("water_level") @Expose var waterLevel: String? = null,
                          @SerializedName("comp_attend") @Expose var compAttend: String? = null,
                          @SerializedName("comp_attend_detail") @Expose var compAttendDetail: String? = null,
                          @SerializedName("partner_met_name") @Expose var partnerMetName: String? = null,
                          @SerializedName("partner_name") @Expose var partnerName: String? = null,
                          @SerializedName("partner_mobile") @Expose var partnerMobile: String? = null,
                          @SerializedName("partner_location") @Expose var partnerLocation: String? = null,
                          @SerializedName("pending_reason") @Expose var pendingReason: String? = null,
                          @SerializedName("load_in_wtt") @Expose var loadInWtt: String? = null,
                          @SerializedName("sold_unsold") @Expose var soldUnsold: String? = null,
                          @SerializedName("job_problem_observe") @Expose var jobProblemObserve: String? = null,
                          @SerializedName("job_solution_given") @Expose var jobSolutionGiven: Any? = null,
                          @SerializedName("manufacturing_date") @Expose var manufacturingDate: String? = null,
                          @SerializedName("primary_sale_date") @Expose var primarySaleDate: String? = null,
                          @SerializedName("secondary_sale_date") @Expose var secondarySaleDate: String? = null,
                          @SerializedName("tertiary_sale_date") @Expose var tertiarySaleDate: String? = null,
                          @SerializedName("partner_type") @Expose var partnerType: String? = null,
                          @SerializedName("partner_id") @Expose var partnerId: String? = null,
                          @SerializedName("product_used_in") @Expose var productUsedIn: String? = null,
                          @SerializedName("non_recommended") @Expose var nonRecommended: String? = null,
                          @SerializedName("resolution_type") @Expose var resolutionType: String? = null,
                          @SerializedName("doa_ar_by") @Expose var doaArBy: String? = null,
                          @SerializedName("repl_appr_no") @Expose var replApprNo: String? = null,
                          @SerializedName("repl_appr_date") @Expose var replApprDate: String? = null,
                          @SerializedName("repl_appr_time") @Expose var replApprTime: String? = null,
                          @SerializedName("tag_no") @Expose var tagNo: String? = null,
                          @SerializedName("final_date_source") @Expose var finalDateSource: String? = null,

                          @SerializedName("service_charge") @Expose
                          var serviceCharge: String? = null,

                          @SerializedName("service_charge_ext")
                          @Expose var serviceChargeExt: String? = null,

                          @SerializedName("repairdetails") @Expose var repairdetails: MutableList<Any?>? = null,
                          @SerializedName("paymentdetails") @Expose var paymentdetails: MutableList<Any?>? = null,
                          @SerializedName("call_processing_charges") @Expose var callProcessingCharges: String? = null,
                          @SerializedName("processing_partcode") @Expose var processingPartcode: String? = null,
                          @SerializedName("repeatcount") @Expose var repeatcount: Int = 0,
                          @SerializedName("faulty_return") @Expose var faultyReturn: String? = null,
                          @SerializedName("sr_img_path") @Expose var srImgPath: String? = null,
                          @SerializedName("inv_img_path") @Expose var invImgPath: String? = null,
                          @SerializedName("prd_img_path") @Expose var prdImgPath: String? = null,
                          @SerializedName("sr_img_flag") @Expose var srImgFlag: String? = null,
                          @SerializedName("prd_img_flag") @Expose var prdImgFlag: String? = null,
                          @SerializedName("inv_img_flag") @Expose var invImgFlag: String? = null,
                          @SerializedName("warranty_end_date") @Expose var warrantyEndDate: String? = null,
                          @SerializedName("serial_validate") @Expose var serialValidate: String? = null,
                          @SerializedName("sr_validate_status") @Expose var srValidateStatus: String? = null,
                          @SerializedName("pnadetails") @Expose var pnadetails: MutableList<Any?>? = null,
                          @SerializedName("allow_serial_change") @Expose var allowSerialChange: String? = null,
                          @SerializedName("sr_appr_reject") @Expose var srApprReject: String? = null,
                          @SerializedName("sr_appr_jobwise") @Expose var srApprJobwise: String? = null,
                          @SerializedName("sr_appr_date_time") @Expose var srApprDateTime: String? = null,
                          @SerializedName("sr_appr_by") @Expose var srApprBy: String? = null,
                          @SerializedName("rejection_reason") @Expose var rejectionReason: String? = null,
                          @SerializedName("rejection_reason_date_time") @Expose var rejectionReasonDateTime: String? = null,
                          @SerializedName("test_result") @Expose var testResult: String? = null,
                          @SerializedName("test_decision") @Expose var testDecision: String? = null,
                          @SerializedName("pdf_link") @Expose var pdfLink: String? = null,
                          @SerializedName("test_time") @Expose var testTime: String? = null,
                          @SerializedName("physical_condition") @Expose var physicalCondition: String? = null,
                          @SerializedName("installation_cat") @Expose var installationCat: String? = null,
                          @SerializedName("initial_btr") @Expose var initialBtr: String? = null,
                          @SerializedName("initial_btr_met_status") @Expose var initialBtrMetStatus: String? = null,
                          @SerializedName("final_btr") @Expose var finalBtr: String? = null,
                          @SerializedName("wrt_card_img_path") @Expose var wrtCardImgPath: String? = null,
                          @SerializedName("inv_job_img_path") @Expose var invJobImgPath: String? = null,
                          @SerializedName("charg_img_path") @Expose var chargImgPath: String? = null,
                          @SerializedName("ocv_img_path") @Expose var ocvImgPath: String? = null,
                          @SerializedName("wrt_card_img_flag") @Expose var wrtCardImgFlag: String? = null,
                          @SerializedName("inv_job_img_flag") @Expose var invJobImgFlag: String? = null,
                          @SerializedName("charg_img_flag") @Expose var chargImgFlag: String? = null,
                          @SerializedName("ocv_img_flag") @Expose var ocvImgFlag: String? = null,
                          @SerializedName("frt_flag") @Expose var frtFlag: String? = null,
                          @SerializedName("cust_gst") @Expose var custGst: String? = null,
                          @SerializedName("alternate_contact") @Expose var alternateContact: String? = null,
                          @SerializedName("cust_city") @Expose var custCity: String? = null,
                          @SerializedName("amc_flag") @Expose var amcFlag: String? = null,
                          @SerializedName("esti_status") @Expose var estiStatus: String? = null,
                          @SerializedName("hdfc_order_pay_flag") @Expose var hdfcOrderPayFlag: String? = null,
                          @SerializedName("call_for") @Expose var callFor: String? = null) {

/* class Paymentdetails {
  @SerializedName("cr_book_no")
  @Expose
  var crBookNo: String? = null

  @SerializedName("cr_no")
  @Expose
  var crNo: String? = null

  @SerializedName("cr_date")
  @Expose
  var crDate: String? = null

  @SerializedName("transaction_no")
  @Expose
  var transactionNo: String? = null

  @SerializedName("payment_mode")
  @Expose
  var paymentMode: String? = null

  @SerializedName("remark")
  @Expose
  var remark: String? = null

  @SerializedName("amount")
  @Expose
  var amount: String? = null
 }*/

}