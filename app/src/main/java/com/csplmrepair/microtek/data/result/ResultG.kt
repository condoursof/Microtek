package com.csplmrepair.microtek.data.result

sealed class ResultG<out T : Any> {

    data class Success<out T : Any>(val data: T) : ResultG<T>()
    data class Error(val exception: Exception) : ResultG<Nothing>()

    override fun toString(): String {
        return when (this) {
            is Success<*> -> "Success[data=$data]"
            is Error -> "Error[exception=$exception]"
        }
    }
}