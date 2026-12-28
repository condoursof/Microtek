package com.csplmrepair.microtek.ui.server

import com.csplmrepair.microtek.BuildConfig
import com.csplmrepair.microtek.data.local.SharedPere.Companion.getBaseUrl


fun isWMSBuild(): Boolean {
   // return getBaseUrl()?.startsWith("https://betamicrotek") ?: false
      return true;
}





fun getBuildType(): String {
   if(isWMSBuild()){
       return "WMS"
   }

    return "Lithium"
}

fun getServer(): String {

    if(getBaseUrl().startsWith("https://betamicrotek")){
        return "UAT"
    }

    return "Live"
}
fun getSubVersion(): String {

    if(isWMSBuild() && isLithiumBuild()){
        return ""
    }

    return ""
}

fun getToolbarHeading(screenName:String,jobNo:String):String{

    if(screenName.startsWith("Eng")){
       return "${screenName.subSequence(4,screenName.length)}($jobNo)\n${getServer()}_${getBuildType()}_${getSubVersion()}_${BuildConfig.VERSION_NAME}"
    }

    if(screenName.isEmpty() && jobNo.isEmpty()){
        return "${getServer()}_${getBuildType()}_${getSubVersion()}_${BuildConfig.VERSION_NAME}"
    }

    if(screenName.isEmpty() && !jobNo.isEmpty()){
        return "$jobNo\n${getServer()}_${getBuildType()}_${getSubVersion()}_${BuildConfig.VERSION_NAME}"
    }

    return "$screenName\n$jobNo\n${getServer()}_${getBuildType()}_${getSubVersion()}_${BuildConfig.VERSION_NAME}"
}

fun isLithiumBuild(): Boolean {
      return false
}
fun isVRLABuild(): Boolean {

    return isLithiumBuild();

}

fun isCommissioningBuild(): Boolean {
    return isLithiumBuild();
}


