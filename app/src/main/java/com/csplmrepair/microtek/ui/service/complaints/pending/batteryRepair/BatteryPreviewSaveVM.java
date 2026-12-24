package com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.data.model.BatterImageUploadMode;
import com.csplmrepair.microtek.data.model.BatterySaveModel;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class
BatteryPreviewSaveVM extends BaseViewModel {

    private final ExecutorService executorService= Executors.newSingleThreadExecutor();

    //SAVE COMPLAINT LIVE DATA
    private final MutableLiveData<BatterImageUploadMode> _imageJsonLiveData = new MutableLiveData<>();
    private final LiveData<BatterImageUploadMode> imageJsonLiveData = _imageJsonLiveData;

    //SAVE COMPLAINT LIVE DATA
    private final MutableLiveData<BatterySaveModel> _saveComplaintLiveData = new MutableLiveData<>();
    private final LiveData<BatterySaveModel> saveComplaintLiveData = _saveComplaintLiveData;

    public LiveData<BatterImageUploadMode> getimageJsonLiveData() { return imageJsonLiveData; }
    public LiveData<BatterySaveModel> getSaveComplaintLiveData() { return saveComplaintLiveData; }




    public void uploadImage(String saveArrayString) {
        setLoader(true);
        ApiClient.getApiCall().uploadBatteryImageCallBack(saveArrayString).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<BatterImageUploadMode>> call, Response<List<BatterImageUploadMode>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && !response.body().isEmpty()) {
                        _imageJsonLiveData.setValue(response.body().get(0));
                    } else {
                        setMessage("Upload Image: Response unSuccessful or Empty");
                    }

                } else {
                    setMessage("Upload Image: Response is null");
                }
            }

            @Override
            public void onFailure(Call<List<BatterImageUploadMode>> call, Throwable t) {
                setLoader(false);
                setError("Upload Image Failed:" + t.getMessage());
            }
        });
    }

    public void saveComplaint(String saveArrayString, String engId){
        setLoader(true);
        ApiClient.getApiCall().saveBatteryComplaintCallBack(saveArrayString,engId).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<BatterySaveModel>> call, Response<List<BatterySaveModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && !response.body().isEmpty()) {
                        _saveComplaintLiveData.setValue(response.body().get(0));
                    } else {
                        setMessage("Upload Image: Response unSuccessful or Empty");
                    }

                }
                else {
                    setMessage("Upload Image: Response is null");
                }
            }

            @Override
            public void onFailure(Call<List<BatterySaveModel>> call, Throwable t) {
                setMessage("Upload Image: Response is null");
            }
        });



    }

   /* *
       todo  Serial No. Validation API
    */
    private final MutableLiveData<SerialNoModelValidateModel> _serialNoModelValidateModel = new MutableLiveData<>();
    final LiveData<SerialNoModelValidateModel> serialNoModelValidateModel = _serialNoModelValidateModel;

    public void getModelValidation(String serial){

        executorService.execute(() -> ApiClient.getApiCall().getSerialNoModelValidation(serial).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<SerialNoModelValidateModel>> call, Response<List<SerialNoModelValidateModel>> response) {

                if (response != null) {
                    if (response.isSuccessful() && !response.body().isEmpty()) {
                        _serialNoModelValidateModel.setValue(response.body().get(0));
                    } else {
                        setMessage("Upload Image: Response unSuccessful or Empty");
                    }

                } else {
                    setMessage("Upload Image: Response is null");
                }

            }

            @Override
            public void onFailure(Call<List<SerialNoModelValidateModel>> call, Throwable t) {
                setMessage("Upload Image: Response is null");
            }
        }));



    }


}
