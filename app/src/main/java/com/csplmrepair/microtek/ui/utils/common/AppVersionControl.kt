package com.csplmrepair.microtek.ui.utils.common


import com.csplmrepair.microtek.data.local.SharedPere
import com.csplmrepair.microtek.data.local.SharedPere.Companion.getBaseUrl
import com.csplmrepair.microtek.ui.utils.enums.VariantTypeCheck.paymentGatewayDebugApp
import com.csplmrepair.microtek.ui.utils.enums.VariantTypeCheck.paymentGatewayReleaseApp

const val CARD_CHARGES_PER:Double = 0.02

fun isPaymentVersion():Boolean = paymentGatewayDebugApp || paymentGatewayReleaseApp

fun isBeta():Boolean = getBaseUrl()?.startsWith("https://betamicrotek") == true

fun isUATBaseURL(appURL: String):Boolean = appURL.isNotEmpty() && appURL.startsWith("")