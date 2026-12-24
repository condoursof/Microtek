package com.csplmrepair.microtek.data.remote.metremote

interface TestMethodMetRemote {
    suspend fun getDetails(jobNo: String): Result<Unit>
}