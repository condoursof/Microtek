package com.csplmrepair.microtek.ui.utils.dopvalidation.installation;

import static com.csplmrepair.microtek.data.retrofit.client.ApiClientkKt.getApiCallK;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.data.model.SNoWithZValidationModel;
import com.csplmrepair.microtek.data.model.ValidateSerialImagesModel;
import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.data.model.ImgResponse;
import com.csplmrepair.microtek.data.model.SaveModel;
import com.csplmrepair.microtek.data.retrofit.client.APIsClientKt;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.data.model.DuplicationSerialNoModel;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.ui.utils.DataSingletonJson;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ValidateInstallationRequestVM extends BaseViewModel {

    ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final MutableLiveData<DuplicationSerialNoModel> _duplicationSerialNoModelViewModel=new MutableLiveData<>();
    private final LiveData<DuplicationSerialNoModel> duplicationSerialNoModelViewModel=_duplicationSerialNoModelViewModel;

    public LiveData<DuplicationSerialNoModel> duplicationSerialNoLiveData() {return duplicationSerialNoModelViewModel;}

    private final MutableLiveData<ImgResponse> _serialOtherImgUploadLiveData= new MutableLiveData<>();
    final LiveData<ImgResponse> serialOtherImgUploadLiveData = _serialOtherImgUploadLiveData;


    private final MutableLiveData<ImgResponse> _serialImgUploadLiveData = new MutableLiveData<>();
    final LiveData<ImgResponse> serialImgUploadLiveData = _serialImgUploadLiveData;


    private final MutableLiveData<List<SaveModel>> _serialDetailSave = new MutableLiveData<>();
    final LiveData<List<SaveModel>> serialDetailSave = _serialDetailSave;

    private final MutableLiveData<ValidateSerialImagesModel> _validateSerialImagesLiveData=new MutableLiveData<>();
    LiveData<ValidateSerialImagesModel> validateSerialImagesLiveData=_validateSerialImagesLiveData;

    private final MutableLiveData<SNoWithZValidationModel> _serialNoWithZModelViewModel=new MutableLiveData<>();
    final LiveData<SNoWithZValidationModel> serialNoWithZModelViewModel=_serialNoWithZModelViewModel;

    public void getDuplicationSerialNoModel(String serial_no,String job1){
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().checkSerialDuplicate(serial_no,job1).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<DuplicationSerialNoModel>> call, Response<List<DuplicationSerialNoModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _duplicationSerialNoModelViewModel.setValue(response.body().get(0));

                    } else {
                        setMessage("Unsuccessful Response, Something went wrong");
                    }
                } else {
                    setMessage("Response null, Something went wrong");
                }
            }

            @Override
            public void onFailure(Call<List<DuplicationSerialNoModel>> call, Throwable t) {
                setLoader(false);
                setError("Duplicate API Failure: " + t.getMessage());
            }
        }));

    }
    private final MutableLiveData<SerialNoModelValidateModel> _serialNoModelValidateModel = new MutableLiveData<>();
    private final LiveData<SerialNoModelValidateModel> serialNoModelValidateModel = _serialNoModelValidateModel;

    public LiveData<SerialNoModelValidateModel> getSerialNoModelValidateLiveData() { return serialNoModelValidateModel;}


    public void serialNoStartWithZValidation(String serial_no){
        setLoader(true);
        executorService.execute(() -> getApiCallK().serialNoStartWithZValidation(serial_no).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<SNoWithZValidationModel>> call, Response<List<SNoWithZValidationModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _serialNoWithZModelViewModel.setValue(response.body().get(0));

                    } else {
                        setMessage("Unsuccessful Response, Something went wrong");
                    }
                } else {
                    setMessage("Response null, Something went wrong");
                }
            }

            @Override
            public void onFailure(Call<List<SNoWithZValidationModel>> call, Throwable t) {
                setLoader(false);
                setError("Serial Number Start With Z API Failure: " + t.getMessage());
            }
        }));

    }
    public void getSerialMappedImages(String serial_no) {


        setLoader(true);
        executorService.execute(() ->{

            ApiClient.getApiCall().getSerialMappedImagess(serial_no).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    setLoader(false);
                    if(response.isSuccessful()){
                        try {
                            String jsonString = response.body().string();
                            Log.e("Raw JSON", jsonString);

                            // Check first character to decide whether it’s an object or array
                            if (jsonString.trim().startsWith("[")) {
                                JSONArray jsonArray = new JSONArray(jsonString);
                                if(jsonArray.isNull(0)){
                                    Log.e("Raw JSON", "Empty Array"+jsonString);
                                }
                                _validateSerialImagesLiveData.setValue(null);
                            } else {
                                JSONObject jsonObject = new JSONObject(jsonString);
                                _validateSerialImagesLiveData.setValue(new Gson().fromJson(jsonString, ValidateSerialImagesModel.class));
                                Log.e("object", jsonObject.toString());
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    setLoader(false);
                    // setMessage("Unsuccessful Response, Something went wrong");
                }
            });

        });

    }


    public void getModelValidation(String serial){


        executorService.execute(() -> /*ApiClient.getApiCall().getSerialNoModelValidation(serial)*/APIsClientKt.apiCall(null).getSerialNoModelValidation(serial).enqueue(new Callback<>() {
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



    public void saveOtherImgInPaperlessWty(String array){
        setLoader(true);
        String imageArray = DataSingletonJson.getInstance().getImageArray();
        executorService.execute(() -> ApiClient.getApiCall().serialOtherImgUploadCall(array).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && !response.body().isEmpty()) {
                        _serialOtherImgUploadLiveData.setValue(response.body().get(0));
                    } else {
                        setMessage("Upload Image: Response unSuccessful or Empty");
                    }

                } else {
                    setMessage("Upload Image: Response is null");
                }

            }

            @Override
            public void onFailure(Call<List<ImgResponse>> call, Throwable t) {
                setMessage("Upload Image: Response is null");
                setLoader(false);
            }
        }));
    }

    public void saveImg(String array) {
        setLoader(true);
        String imageArray = DataSingletonJson.getInstance().getImageArray();
        executorService.execute(() -> ApiClient.getApiCall().serialImageUploadCall(array).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && !response.body().isEmpty()) {
                        _serialImgUploadLiveData.setValue(response.body().get(0));
                    } else {
                        setMessage("Upload Image: Response unSuccessful or Empty");
                    }

                } else {
                    setMessage("Upload Image: Response is null");
                }

            }

            @Override
            public void onFailure(Call<List<ImgResponse>> call, Throwable t) {
                setMessage("Upload Image: Response is null");
                setLoader(false);
            }
        }));
    }

    public void saveDop() {
        setLoader(true);
        String saveArray = DataSingletonJson.getInstance().getSaveArray();
        executorService.execute(() -> ApiClient.getApiCall().serialSaveCustomerDetails(saveArray).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<List<SaveModel>>> call, Response<List<List<SaveModel>>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && !response.body().isEmpty()) {
                        _serialDetailSave.setValue(response.body().get(0));
                    } else {
                        setMessage("Upload Image: Response unSuccessful or Empty");
                    }

                } else {
                    setMessage("Upload Image: Response is null");
                }

            }

            @Override
            public void onFailure(Call<List<List<SaveModel>>> call, Throwable t) {
                setMessage("Upload Image: Response is null");
                setLoader(false);
            }
        }));

    }
}
