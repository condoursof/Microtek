package com.csplmrepair.microtek.ui.auth.profile.login;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.data.model.BaseUrlModel;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.data.model.LoginModel;
import com.csplmrepair.microtek.data.model.TermConditionModel;
import com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginViewModel extends BaseViewModel {
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final MutableLiveData<LoginModel> _loginUserLiveData=new MutableLiveData<>();
    final LiveData<LoginModel> loginUserLiveData=_loginUserLiveData;

    private final MutableLiveData<TermConditionModel> _termConditionModel=new MutableLiveData<>();
    final LiveData<TermConditionModel> termConditionModel=_termConditionModel;

    private final MutableLiveData<BaseUrlModel> _baseUrlModel=new MutableLiveData<>();
    final LiveData<BaseUrlModel> baseUrlModel= _baseUrlModel;

    public void UserLogin(String eid, String password, String app_version, String token) {
        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().loginCall(eid,password,app_version,token).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<LoginModel>> call, Response<List<LoginModel>> response) {
                setLoader(false);

                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        LoginModel model = response.body().get(0);

                        Object status = model.getStatus();
                        if(status instanceof String){
                            if (status.equals("1")) {
                                _loginUserLiveData.setValue(response.body().get(0));
                            } else if(status.equals("0")){
                                setMessage("Invalid User Id or Password");
                            } else if(status.equals("App Disable")) {
                                setMessage("Please Confirm Your Activation");
                            } else if (status.equals("User Deactive")) {
                                setMessage("You are Deactivate User");
                            } else if (status.equals("App Version Error")) {
                                setMessage("Please Update App Version Install Latest Version");
                            } else {
                                setMessage("Please Try Something later or check your internet connection");
                            }
                        }else{
                            setMessage("Please Try Something later or check your internet connection");
                        }
                    }
                    else {
                        setMessage("Please Try Something later or check your internet connection");
                    }
            }
            @Override
            public void onFailure(Call<List<LoginModel>> call, Throwable t) {
                setLoader(false);
                setError("Please Try Something later or check your internet connection");
            }
        }));
    }


    public void termCondition(String eid) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().termConditionCall(eid).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<TermConditionModel>> call, Response<List<TermConditionModel>> response) {
                setLoader(false);

                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        _termConditionModel.setValue(response.body().get(0));
                    } else {
                        setMessage("Please Try Something later or check your internet connection");
                    }

            }

            @Override
            public void onFailure(Call<List<TermConditionModel>> call, Throwable t) {
                setLoader(false);
                setError("Please Try Something later or check your internet connection");
            }
        }));
    }

    public void requestBaseUrl(boolean isBetaTesting) {

        setLoader(true);
        String client;

        if(isBetaTesting){
            client = "microteck_eng_app_beta";
        } else {
            client = "microteck_eng_app";
        }


        executorService.execute(() -> ApiClient.getBaseUrlCall().requestBaseUrlCall(client).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<BaseUrlModel> call, @NonNull Response<BaseUrlModel> response) {
            setLoader(false);

                if (response.isSuccessful() && response.body() != null) {
                    _baseUrlModel.setValue(response.body());
                } else {
                    setMessage("Please Try Something later or check your internet connection");
                }

            }

            @Override
            public void onFailure(@NonNull Call<BaseUrlModel> call, @NonNull Throwable t) {
            setLoader(false);

                setError("Please Try Something later or check your internet connection");

            }
        }));
    }

    public String phoneNumberVerification(Context context, String contactNo) {

        String phoneValid = ValidationManagerKt.isPhoneValid(contactNo);
        if(!phoneValid.isEmpty()) return phoneValid;

        if(!ValidationManagerKt.isLineNumber(context, contactNo)){
           return "SIM Please Login with Register SIM ";
        }

        return null;
    }
}
