package com.csplmrepair.microtek.data.model

data class AmcRejectionReasonModel(val name:String,val disc:String){
    override fun toString(): String {
        return disc
    }
}
