package com.csplmrepair.microtek.data.retrofit.client;

import com.csplmrepair.microtek.BuildConfig;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ValidateSerialImagesModel;
import com.csplmrepair.microtek.data.retrofit.api.ApiCall;
import com.csplmrepair.microtek.ui.utils.UserListDeserializer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit retrofit = null;

    private static Retrofit getClient() {

        if(retrofit == null) {

            OkHttpClient okHttpClient = new OkHttpClient

                    .Builder()

                    .connectTimeout(2, TimeUnit.MINUTES)

                    .readTimeout(2, TimeUnit.MINUTES)

                    .writeTimeout(2, TimeUnit.MINUTES)

                    .addInterceptor(new HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))

                    .build();


            return new Retrofit.Builder()
                    .baseUrl(SharedPere.Companion.getBaseUrl())
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(okHttpClient)
                    .build();

        }
        else return retrofit;
    }

    public static ApiCall getApiCall() {
       return  getClient().create(ApiCall.class);
    }

    public static ApiCall getBaseUrlCall() {

        OkHttpClient okHttpClient = new OkHttpClient

                .Builder()

                .connectTimeout(2, TimeUnit.MINUTES)

                .readTimeout(2, TimeUnit.MINUTES)

                .writeTimeout(2, TimeUnit.MINUTES)

                .addInterceptor(new HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))

                .build();

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(new TypeToken<List<ValidateSerialImagesModel>>() {}.getType(), new UserListDeserializer()).create();

       Retrofit retrofit1 = new Retrofit.Builder()
              /* .baseUrl("beta.microtek.cancrm.in")*/
               .baseUrl(BuildConfig.BASE_URL)
               .addConverterFactory(GsonConverterFactory.create(gson))
               .client(okHttpClient)
               .build();

       return  retrofit1.create(ApiCall.class);
    }


}


