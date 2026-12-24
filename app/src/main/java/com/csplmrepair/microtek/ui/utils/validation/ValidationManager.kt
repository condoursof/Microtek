package com.csplmrepair.microtek.ui.utils.validation

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.telephony.SubscriptionManager
import android.util.Patterns
import android.R.attr.text
import androidx.core.text.isDigitsOnly


fun validateName(name: String): String {
    if (name.isEmpty()) return "Name Can't be Blank"
    if (name.startsWith("FSE")) return "Invalid Name: Please Edit Name First"
    return ""
}
fun validateAddress(address: String): String {
    if (address.isEmpty()) return "Address can't be empty"
    if (address.startsWith("FSE")) return "Invalid Name: Please Edit Name First"
    return ""
}

fun isPhoneValid(string: String?): String {

    if(string==null) return "Contact Value Can't be Null"
    if(string.length != 10) return "Invalid Contact Length ${string.length}"
    // if(string.matches(Regex("^\\d+$"))) return "Contain Invalid Characters"
    if(!string.isDigitsOnly()) return "Found Other Then Number In Contact"
    if(string.toIntOrNull()!=null) return "Contact can't be null"

    return ""
}

private fun normalizePhone(phone: String?): String {
    return phone?.replace("[^0-9]".toRegex(), "")?.takeLast(10) ?: ""
}

fun isLineNumber(context: Context, registeredNumber: String?): Boolean {

    if (registeredNumber.isNullOrEmpty()) return false

    val sims = getAllSimPhoneNumbers(context)

    val matched = sims.any { sim ->
        normalizePhone(sim.phoneNumber) == normalizePhone(registeredNumber)
    }

    return matched
}


@SuppressLint("MissingPermission")
fun getAllSimPhoneNumbers(context: Context): List<SimInfo> {

    val subscriptionManager =
        context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE)
                as SubscriptionManager

    val subscriptions = subscriptionManager.activeSubscriptionInfoList
        ?: return emptyList()

    return subscriptions.map { subscriptionInfo ->

        val phoneNumber =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                subscriptionManager.getPhoneNumber(subscriptionInfo.subscriptionId)
            } else {
                subscriptionInfo.number
            }

        SimInfo(
            slotIndex = subscriptionInfo.simSlotIndex,
            subscriptionId = subscriptionInfo.subscriptionId,
            phoneNumber = phoneNumber
        )
    }
}

fun isEmailValid(email: String?): Boolean {
    return email != null && !email.trim { it <= ' ' }.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(
        email.trim { it <= ' ' }).matches()
}

data class SimInfo(
    val slotIndex: Int,
    val subscriptionId: Int,
    val phoneNumber: String?
)

fun validateJobNo(jobNo: String?): ValidationResult {
    return if (jobNo.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Job No","Job No can't be empty or null, Please verify and try again")
    } /*else if (jobNo.length != 19) {
        ValidationResult.Invalid("Invalide Job No","Job No must be exactly 19 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateUrl(url: String?): ValidationResult {
    return if(url.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide URL","URL can't be empty or null, Please verify and try again")
    }/*else if (url.length != 19) {
        ValidationResult.Invalid("Invalide Job No","Job No must be exactly 19 characters long, Please verify and try again")
    } */else {
        ValidationResult.Valid
    }
}

fun validateContactNo(contactNo: String?): ValidationResult {
    return if (contactNo.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Contact","Contact No can't be empty or null, Please verify and try again")
    } else if (contactNo.length != 10) {
        ValidationResult.Invalid("Invalide Contact","Contact No must be exactly 10 characters long, Please verify and try again")
    } else {
        ValidationResult.Valid
    }
}

fun validateCustomerID(custId: String?): ValidationResult {
    return if (custId.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Customer ID","Customer ID can't be empty or null, Please verify and try again")
    }/* else if (custId.length != 10) {
        ValidationResult.Invalid("Invalide Customer ID","Customer ID must be exactly 10 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateAmount(amt: String?): ValidationResult {
    return if (amt.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Amount","Amount can't be empty or null, Please verify and try again")
    } else if (amt.startsWith("0")) {
        ValidationResult.Invalid("Invalide Amount","Amount must be more than 0, Please verify and try again")
    } else {
        ValidationResult.Valid
    }
}

fun validateProductId(productId: String?): ValidationResult {
    return if (productId.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Product Id","Product Id  can't be empty or null, Please verify and try again")
    } /*else if (productId.length !=10) {
        ValidationResult.Invalid("Invalide Product Id","product Id must be more than 0, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateQuotationNo(quotationNo: String?): ValidationResult {
    return if (quotationNo.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Quotation No","Quotation No  can't be empty or null, Please verify and try again")
    } /*else if (quotationNo.length !=10) {
        ValidationResult.Invalid("Invalide Quotation No","Quotation No must be more than 0, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateSerialNo(serialNo: String?,calculationSource:String?): ValidationResult {

    return if (serialNo.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Serial No.","SerialNo  can't be empty or null, Please verify and try again")
    }
    else if (calculationSource=="A") {
        if(serialNo.length < 10 || serialNo.length > 19){
            ValidationResult.Invalid("Invalide Serial No.","Serial Number should be between 10 to 19, Please verify and try again")
        } else {
            ValidationResult.Valid
        }
    }
    else if (serialNo.length < 10 || serialNo.length > 18) {
        ValidationResult.Invalid("Invalide Serial No.","invalide Serial Number should be between 10 to 18, Please verify and try again")
    }
    else {
        ValidationResult.Valid
    }
}



fun validateModelId(modelId: String?): ValidationResult {
    return if (modelId.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Model ID","Model Id can't be empty or null, Please verify and try again")
    } else if (modelId.length != 5) {
        ValidationResult.Invalid("Invalide Model ID","Model Id must be exactly 5 characters long, Please verify and try again")
    } else {
        ValidationResult.Valid
    }
}

fun validateEngId(engId: String?): ValidationResult {
    return if (engId.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Eng ID","Eng Id can't be empty or null, Please verify and try again")
    }/* else if (engId.length != 5) {
        ValidationResult.Invalid("Invalide Eng ID","Eng Id must be exactly 5 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validatePartCode(partCode: String?): ValidationResult {
    return if (partCode.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Part Code","Part Code can't be empty or null, Please verify and try again")
    } /*else if (partCode.length != 5) {
        ValidationResult.Invalid("Invalide Part Code","Part Code must be exactly 5 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateTypeReason(type: String?): ValidationResult {
    return if (type.isNullOrEmpty()) {
        ValidationResult.Invalid("","Request for close reason API")
    }
    else {
        // Request for pending reason API
        ValidationResult.Valid
    }
}
fun validateCallType(callType: String?): ValidationResult {
    return if (callType.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Call Type","Type can't be empty or null, Please verify and try again")
    } /*else if (callType.length != 5) {
        ValidationResult.Invalid("Invalide Call Type","Call Type must be exactly 5 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateCalculationSource(cs: String?): ValidationResult {
    return if (cs.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Calculation Source","Calculation Source can't be empty or null, Please verify and try again")
    } /*else if (callType.length != 5) {
        ValidationResult.Invalid("Invalide Call Type","Call Type must be exactly 5 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validatePrimarySaleDate(psd: String?): ValidationResult {
    return if(psd.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Primary Sale Date","Primary Sale Date can't be empty or null, Please verify and try again")
    } /*else if (callType.length != 5) {
        ValidationResult.Invalid("Invalide Call Type","Call Type must be exactly 5 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateDop(dop: String?): ValidationResult {
    return if(dop.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Dop","Dop can't be empty or null, Please verify and try again")
    } /*else if (callType.length != 5) {
        ValidationResult.Invalid("Invalide Call Type","Call Type must be exactly 5 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validateLocation(location: String?): ValidationResult {
    return if(location.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Location","Location can't be empty or null, Please verify and try again")
    } /*else if (callType.length != 5) {
        ValidationResult.Invalid("Invalide Call Type","Call Type must be exactly 5 characters long, Please verify and try again")
    }*/ else {
        ValidationResult.Valid
    }
}

fun validatePinCode(pincode: String?): ValidationResult {
    return if (pincode.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalid pincode", "Pincode can't be empty or null, Please verify and try again")
    } else if (pincode.length != 6 || !pincode.isDigitsOnly()) {
        ValidationResult.Invalid("Invalid pincode", "Pincode must be exactly 6 digits")
    } else {
        ValidationResult.Valid
    }
}
fun validateUpiTransactionId(transactionId: String?): ValidationResult {
    return if(transactionId.isNullOrEmpty()) {
        ValidationResult.Invalid("Invalide Transaction Id","Transaction Id can't be empty or null, Please verify and try again")
    }else if (transactionId.length < 12 ) {
        ValidationResult.Invalid("Invalid Transaction Id , Transaction Id should be greater then 12")
    } else {
        ValidationResult.Valid
    }
}

private fun isContainsOnlyNumbers(string: String): Boolean {
    if(string.matches(Regex("^\\d+$"))) return true
    if(string.isDigitsOnly()) return true
    if(string.toIntOrNull()!=null) return true
    return false
}

