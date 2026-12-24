package com.csplmrepair.microtek.ui.utils;

public class Constant {

    public static final String CUSTOMER_TYPE = "Customer";
    public static final String ENTERPRISE_TYPE = "Enterprise";
    public static final String Corporate_TYPE = "corporate";
    public static int DOPUpdatesCusDetais = 1111;

    public static final int PAY_FAILED = 1;
    public static final int PAY_SESSION_EXPIRE = 2;
    public static final String LinkNotFound = "LinkNotFound";
    public static final String PayStatusEmpty = "PayStatusEmpty";
    public static final String PaymentSuccessful = "PaymentSuccessful";
    public static final String Failed = "Failed";
    public static final String Dismiss = "Dismiss";

    public static final String SUB_VERSION = "";


    public static final int PUNCH_IN_API = 21 ;
    public static final int TELEPHONIC_RESOLVED = 10034;
    public static final int RETURN_PENDING_LIST = 10045;
    public static final int PENDING_RETURN = 100;

    public static final int REFRESH_INSTALLATION = 1010;
    public static final int REFRESH_AMC = 1000;
    public static final int Payment_Result_Code = 1250;
    public static final String CLOSE = "Close";

    public static final String TAG = "MCApplication";
    public static final String MICROTEK_ERROR = "MicrotekError";
    public static final String REGISTER_CUSTOMER = "FSE, Please take details from Partner";
    public static final String REGISTER_CUSTOMER2 = "FSE Please take details from Partner";
    public static final String FSE = "FSE";
    public static final String MICROTEK_DATA = "MicrotekData1";
    public static final String PENDING = "Pending";
    public static final String NEW_ADDRESS = "new_address";
    public static final String NEW_NAME= "new_cust_name";
    public static final String FRT_EDITABLE= "FSE Please update customer name during FRT";
    public static final String REPLACEMENT_APPROVED = "Request For Replacement Approval";
    public static final int REPLACEMENT_ID = 81;
    public static final String REPLACEMENT_APPROVED_COMPLAINT = "84";
    public static final String CANCEL_PENDING_COMPLAINT = "112";
    public static final String CANCEL_PENDING_INSALLATION = "212";
    public static final String HO_REJECTED = "Complaint Can't Close and Request for Replacement,HO Rejected IN Warranty Complaint,Please Contact to Admin ";
    public static final String INVALIDE_DOP = "Complaint Can't  Close and Request for Replacement,HO Rejected and without Serial Number validation IN warranty calls, Please Contact to Admin.";
    public static final String INVALIDE_DOP_IVT = "Serial number validation is mandatory before closing or submitting the complaint for replacement.";
    public static final String INVALIDE_DOP_CLOSE2 = "Serial/DOP number validation is mandatory.\nTap on edit button to validate.";
    public static final String INVALIDE_DOP_CLOSE = "Serial/DOP number validation is mandatory before closing the complaint.  Tap on \"Edit\" button to validate the serial number";
    public static final String INVALIDE_NAME_ADDRESS = "Name and Address validation is mandatory before closing the complaint.  Tap on \"Edit\" button to validate the Customer Name and Address";
    public static final String INVALIDE_NAME = "Name  validation is mandatory before cancel the complaint.  Tap on \"Edit\" button to validate the Customer Name.";
    public static final String INVALIDE_DOP_REPL = "Serial/DOP validation is mandatory before submitting the complaint for replacement. Tap on \"Edit\" button to validate the serial number";
    public static final String OTP_SUCCESSFUL_SEND = "OTP Message Sent Successfully to Mobile No : ";
    public static boolean customerDetailsUpdated2= false;
    public static final String INV ="Frm INV";
    public static final String REPLACEMENT_INVALID ="You can't Request for Replacement,Out warranty calls, Please Contact to Admin. ";
    public static final String YES ="YES";
    public static final String DetailNotFound = "Details Not Found";
    public static final  String TrySomeTimeLater = "Please Try Something later or check your internet connection";

    public static final String btr="Btr";
    public static final String ORIGIN = "02" ;
    public static final String DISTRIBUTOR = "Distributor" ; //1 - Distributor
    public static final String DEALER = "Dealer" ;
    public static final String DIRECT_DEALER = "Direct dealer" ; //
    public static final String RETAILER = "Retailer" ;
    public static final String REPAIR_PENDING = "7";
    public static final String REPAIR_REPLACEMENT = "81";
    public static final String ZERO = "0";
    public static final String REPAIR_CLOSED = "10";
    public static final String RPL = "RPL";
    public static final String Closed = "Closed";
    public static final String EMPTY = "";
    public static final String TRANSATICTION ="payment";
    public static final String CHEQUE ="payment";
    public static final String SERIAL_NO_IMAGE_NAME ="_SRNO";
    public static final String SERIAL_PRODUCT_IMAGE_NAME ="SR_PRO";
    public static final String SERIAL_INVOICE_IMAGE_NAME ="SR_INV";
    public static final String PCB_IMG ="PCB";
    public static final String SIGN_GL ="_signature";


    public static final String ACM_APPROVAL = "acm_approval" ;
    public static final String ENG_ACM_APPROVAL = "eng_acm_approval" ;
    public static final String ENG_ACM_REJECTED = "eng_acm_rejected" ;

    public static final String CUSTOMER = "Customer";
    public static final String MET = "MET";
    public static final String MANUAL = "MANUAL";


    public static String CURRENT_DATE_TIME = "";
    public static String Instal="Installation";
    public static String CHARGEABLE ="Chargeable";
    public static String FOC ="FOC";
    public static String ONLINE ="Online";
    public static String SOLAR ="Solar";

    public static String No="NO";

    private Constant(){}
    public  static final int JOB_DETAIL_API = 201;
    public  static final int CUSTOMER_ATTEND_PARTNER_LOCATION_API = 202;
    public  static final int PARTNER_LOCATION_API = 211;
    public  static final int PHYSICAL_CONDITION = 203;
    public static final int ELECTRIC_FAIL_RESPONSE = 204;
    public static final int PROBLEM_OBSERVE_API = 205;
    public static final int FIELD_SOLUTION_API = 206;
    public static final int REPAIR_STATUS_API = 207;
    public static final String REPAIR_STATUS_CODE = "btr";
    public static final int FIELD_RESULT_API = 208;
    public static final int PENDING_REASON_API_CODE = 209;
    public static final int PENDING_LIST_REFRESH_REQUEST_CODE = 1011;
    public static final int LOCATION_REQUEST_CODE = 401;

}
