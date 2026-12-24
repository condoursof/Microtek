package com.csplmrepair.microtek.ui.utils.enums

import com.csplmrepair.microtek.BuildConfig

object VariantTypeCheck {

    val isRelease = BuildConfig.BUILD_TYPE == "release"
    val isDebug = BuildConfig.BUILD_TYPE == "debug"
    val isOptimize = BuildConfig.BUILD_TYPE == "optimize"
    val paymentGatewayDebugApp = BuildConfig.BUILD_TYPE == "paymentgateway"
    val paymentGatewayReleaseApp = BuildConfig.BUILD_TYPE == "paymentgatewayrelease"

}