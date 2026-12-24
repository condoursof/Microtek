package com.csplmrepair.microtek.data.retrofit.client

import com.csplmrepair.microtek.data.local.SharedPere
import com.csplmrepair.microtek.data.retrofit.api.ApiCallK
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private fun okHttpClient(): OkHttpClient{
    return OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.MINUTES)

        .readTimeout(2, TimeUnit.MINUTES)

        .writeTimeout(2, TimeUnit.MINUTES)

        .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))

        .build()
}

  private val retrofit = Retrofit.Builder()
    .baseUrl(SharedPere.getBaseUrl())
    .addConverterFactory(GsonConverterFactory.create())
    .client(okHttpClient())
    .build()

  val apiCallK: ApiCallK = retrofit.create(ApiCallK::class.java)

/*  private val paymentRetrofit = Retrofit.Builder()
    .baseUrl(SharedPere.getBaseUrl().substring(0,31) +"payment/")
    .addConverterFactory(GsonConverterFactory.create())
    .client(okHttpClient())
    .build()

  val paymentApiClient: ApiCallK?= paymentRetrofit.create(ApiCallK::class.java)*/


private val paymentRetrofitCard = Retrofit.Builder()
    .baseUrl("https://microtek.cancrm.in/payment/")
    .addConverterFactory(GsonConverterFactory.create())
    .client(okHttpClient())
    .build()

private val paymentRetrofitUPIDynamicQR = Retrofit.Builder()
    .baseUrl(SharedPere.getBaseUrl().substring(0,31) +"payment/")
    .addConverterFactory(GsonConverterFactory.create())
    .client(okHttpClient())
    .build()

val paymentCardApiClient: ApiCallK? = paymentRetrofitCard.create(ApiCallK::class.java)
val paymentUPIDynamicQRApiClient: ApiCallK? = paymentRetrofitUPIDynamicQR.create(ApiCallK::class.java)


