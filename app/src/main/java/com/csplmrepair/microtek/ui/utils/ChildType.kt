package com.csplmrepair.microtek.ui.utils

sealed class ChildType{
    object FaultRepair : ChildType()
    object PartQuotation : ChildType()
}