package com.csplmrepair.microtek.ui.stock.defective;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.data.model.PartDefective;
import com.csplmrepair.microtek.data.model.PartModelDefective;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.ui.base.BaseViewModel;

import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PartDefectiveWMSVM extends BaseViewModel {

    private final MutableLiveData<List<PartDefective>> partModelLiveData = new MutableLiveData<>();
    public LiveData<List<PartDefective>> getPartModelLiveData() {
        return partModelLiveData;
    }


    public void getPartModelWise(String jobNo, String engId) {

        RequestBody jobBody = RequestBody.create(
                MediaType.parse("text/plain"), jobNo);

        RequestBody engBody = RequestBody.create(
                MediaType.parse("text/plain"), engId);


        ApiClient.getApiCall()
                .getPartModelWise(jobBody, engBody)
                .enqueue(new Callback<>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<PartDefective>> call,
                            @NonNull Response<List<PartDefective>> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            partModelLiveData.setValue(response.body());

                        } else {
                            setError("API Error: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<PartDefective>> call, @NonNull Throwable t) {

                        setError(t.getMessage());
                    }
                });

        /*RequestBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("job_no", jobNo)
                .addFormDataPart("eng_id", engId)
                .build();

        ApiClient.getApiCall()
                .getPartModelWise(body)
                .enqueue(new Callback<>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<PartModelDefective>> call,
                            @NonNull Response<List<PartModelDefective>> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            partModelLiveData.setValue(response.body());

                        } else {
                            setError("API Error: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<PartModelDefective>> call, @NonNull Throwable t) {

                        setError(t.getMessage());
                    }
                });*/
    }
}
