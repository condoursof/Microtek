package com.csplmrepair.microtek.data.retrofit.client

import android.content.Context
import com.csplmrepair.microtek.data.local.SharedPere
import com.csplmrepair.microtek.data.retrofit.api.ApiCallK
import com.csplmrepair.microtek.ui.utils.NetUtils
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

fun apiCall(cacheAPI:Boolean = false,context: Context?=null,baseUrl:String?=null): ApiCallK? {
    return  mapiCall(baseUrl,cacheAPI,context,)
}

fun apiCall(baseUrl:String?=null): ApiCallK? {
    return  mapiCall(baseUrl)
}

private fun mapiCall(baseUrl:String?=null,cacheAPI:Boolean = false,context: Context?=null): ApiCallK? {

    if(cacheAPI && context!=null) return throw AssertionError("context should not be null when cacheAPI is true");
    if(baseUrl!=null && !baseUrl.startsWith("https://")) return throw AssertionError("Invalid base url,Please check and try again");

    return retrofitInstance(cacheAPI,context,baseUrl).create(ApiCallK::class.java)
}

private fun retrofitInstance(cacheAPI:Boolean = false,context: Context?=null,baseUrl:String?=null): Retrofit{

   return if(baseUrl!=null && cacheAPI){
       provideRetrofit(provideOkHttpClient(context))
   }else if(baseUrl==null && cacheAPI){
       provideRetrofit(baseUrl,provideOkHttpClient(context))
   }else if(baseUrl!=null){
       provideRetrofit(baseUrl)
   }
   else{
       provideRetrofit()
   }

}

private fun provideRetrofit(okHttpClient: OkHttpClient? = OkHttpClient.Builder().build()): Retrofit =
    Retrofit.Builder()
        .baseUrl(SharedPere.getBaseUrl())
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

private fun provideRetrofit(): Retrofit =
    Retrofit.Builder()
        .baseUrl(SharedPere.getBaseUrl())
        .addConverterFactory(GsonConverterFactory.create())
        .build()

private fun provideRetrofit(baseUrl:String): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

private fun provideRetrofit(baseUrl:String?,okHttpClient: OkHttpClient? = OkHttpClient.Builder().build()): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

fun provideOkHttpClient(context: Context?=null): OkHttpClient?{

    if(context==null) return null

    val cacheSize = 10L * 1024 * 1024 // 10 MB

    val cache = Cache(File(context.cacheDir, "http_cache"), cacheSize)

    return OkHttpClient.Builder()
        .cache(cache)
        .addInterceptor { chain ->

            var request = chain.request()

            // Forcing cache handling: if offline, accept stale cache up to `max-stale`

            if (!NetUtils.checkConnection(context)) {
                request = request.newBuilder()
                    .header("Cache-Control", "public, only-if-cached, max-stale=${60 * 60 * 24}") // 1 day
                    .build()
            }

            chain.proceed(request)

        }
        .addNetworkInterceptor { chain ->

            val response = chain.proceed(chain.request())
            // When online, set small max-age to keep responses fresh (server may override)
            response.newBuilder()
                .header("Cache-Control", "public, max-age=${60}") // 1 minute
                .build()
        }
        .build()
}

