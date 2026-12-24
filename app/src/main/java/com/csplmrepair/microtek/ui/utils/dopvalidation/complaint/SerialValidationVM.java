package com.csplmrepair.microtek.ui.utils.dopvalidation.complaint;


import static com.csplmrepair.microtek.data.retrofit.client.ApiClientkKt.getApiCallK;
import static com.csplmrepair.microtek.ui.utils.DataSync.Shrinkmethod;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.data.model.JobModelWiseWtyModel;
import com.csplmrepair.microtek.data.model.PartnerLocationModel;
import com.csplmrepair.microtek.data.model.RegisterUserModel;
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel;
import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.data.model.ImgResponse;
import com.csplmrepair.microtek.data.model.SaveModel;
import com.csplmrepair.microtek.data.model.SaveReschedule;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.data.model.DuplicationSerialNoModel;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.data.model.ValidateSerialImagesModel;
import com.csplmrepair.microtek.domain.usecase.SerialValidationUseCase;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SerialValidationVM extends BaseViewModel {

    private SerialValidationUseCase useCase;

    SerialValidationVM(SerialValidationUseCase useCase){
        this.useCase=useCase;
    }
    ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final MutableLiveData<DuplicationSerialNoModel> _duplicationSerialNoModelViewModel=new MutableLiveData<>();
    private final LiveData<DuplicationSerialNoModel> duplicationSerialNoModelViewModel=_duplicationSerialNoModelViewModel;

    private final MutableLiveData<SNoWithZValidationModel> _serialNoWithZModelViewModel=new MutableLiveData<>();
    final LiveData<SNoWithZValidationModel> serialNoWithZModelViewModel=_serialNoWithZModelViewModel;

    private final MutableLiveData<ValidateSerialImagesModel> _validateSerialImagesLiveData=new MutableLiveData<>();
    LiveData<ValidateSerialImagesModel> validateSerialImagesLiveData=_validateSerialImagesLiveData;

    public LiveData<DuplicationSerialNoModel> duplicationSerialNoLiveData() { return duplicationSerialNoModelViewModel;}


    private final MutableLiveData<SerialNoModelValidateModel> _serialNoModelValidateModel = new MutableLiveData<>();
    final LiveData<SerialNoModelValidateModel> serialValidationLiveData = _serialNoModelValidateModel;



    private final MutableLiveData<ImgResponse> _serialOtherImgUploadLiveData= new MutableLiveData<>();
    final LiveData<ImgResponse> serialOtherImgUploadLiveData = _serialOtherImgUploadLiveData;


    private final MutableLiveData<ImgResponse> _serialImgUploadLiveData = new MutableLiveData<>();
    final LiveData<ImgResponse> serialImgUploadLiveData = _serialImgUploadLiveData;


    private final MutableLiveData<List<SaveModel>> _serialDetailSave = new MutableLiveData<>();
    final LiveData<List<SaveModel>> serialDetailSave = _serialDetailSave;


    private final MutableLiveData<JobModelWiseWtyModel> mJobModelWiseWtyModel = new MutableLiveData<>();
    final LiveData<JobModelWiseWtyModel> jobModelWiseWtyModel = mJobModelWiseWtyModel;

    private final MutableLiveData<List<SaveReschedule>> _checkVRLAProductLiveData = new MutableLiveData<>();
    final LiveData<List<SaveReschedule>> checkVRLAProductLiveData = _checkVRLAProductLiveData;

    public void checkVRLAProduct(String jobNo, String serialNo, String eid, String lat, String lon, String address) {
        setLoader(true);
        executorService.execute(() -> {
            ApiClient.getApiCall().rescheduleAppointment(jobNo, serialNo, eid, lat, lon, address).enqueue(new Callback<List<SaveReschedule>>() {
                @Override
                public void onResponse(Call<List<SaveReschedule>> call, Response<List<SaveReschedule>> response) {
                    setLoader(false);
                    if (response != null && response.isSuccessful() && response.body() != null) {
                        _checkVRLAProductLiveData.setValue(response.body());
                    } else {
                        setMessage("Conversion process failed. Please try again.");
                    }
                }

                @Override
                public void onFailure(Call<List<SaveReschedule>> call, Throwable t) {
                    setLoader(false);
                    setError("Conversion Failed: " + (t != null ? t.getMessage() : "Network failure"));
                }
            });
        });
    }

    public void getDuplicationSerialNoModel(String serial_no,String job1){
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().checkSerialDuplicate(serial_no,job1).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<DuplicationSerialNoModel>> call, Response<List<DuplicationSerialNoModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null && !response.body().isEmpty()) {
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

    public void serialNoStartWithZValidation(String serial_no){
        setLoader(true);
        executorService.execute(() -> getApiCallK().serialNoStartWithZValidation(serial_no).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<SNoWithZValidationModel>> call, Response<List<SNoWithZValidationModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null && !response.body().isEmpty()) {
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
                    if(response!=null && response.isSuccessful()){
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

                            }
                            else {

                                JSONObject jsonObject = new JSONObject(jsonString);

                                _validateSerialImagesLiveData.setValue(new Gson().fromJson(jsonString, ValidateSerialImagesModel.class));

                                Log.e("object", jsonObject.toString());

                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    else{
                        // setMessage("Unsuccessful Response, Something went wrong");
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


    /*public void getModelValidation(String serial){

        executorService.execute(() -> ApiClient.getApiCall().getSerialNoModelValidation(serial).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<SerialNoModelValidateModel>> call, Response<List<SerialNoModelValidateModel>> response) {

                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null && !response.body().isEmpty()) {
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



    }*/

    public void serialValidation(String serial,String job,String mobile){

        executorService.execute(() -> ApiClient.getApiCall().serialValidation(serial,job,mobile).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<SerialNoModelValidateModel>> call, Response<List<SerialNoModelValidateModel>> response) {

                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null && !response.body().isEmpty()) {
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
        // String imageArray = DataSingletonJson.getInstance().getImageArray();
        executorService.execute(() -> ApiClient.getApiCall().serialOtherImgUploadCall(array).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null && !response.body().isEmpty()) {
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
        //   String imageArray = DataSingletonJson.getInstance().getImageArray();
        executorService.execute(() -> ApiClient.getApiCall().serialImageUploadCall(array).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null && !response.body().isEmpty()) {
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

    public void saveDop(String array) {
        setLoader(true);
        //  String saveArray = DataSingletonJson.getInstance().getSaveArray();
        executorService.execute(() -> ApiClient.getApiCall().serialSaveCustomerDetails(array).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<List<SaveModel>>> call, Response<List<List<SaveModel>>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null && !response.body().isEmpty()) {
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

    Uri createImageUri(ContentResolver contentResolver, String imageName) {

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, imageName + System.currentTimeMillis() + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);
        values.put(MediaStore.Images.Media.IS_PENDING, 1); //

        return contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
    }

    private ExecutorService executorForImages = Executors.newSingleThreadExecutor();
    String serialImgPath, productImgPath, invoiceImgPath;
    String serialImgEncode, productImgEncode, invoiceImgEncode;

    void setSerialImgDetails(ContentResolver contentResolver, Uri uri, String job, boolean b, File mFile){

        if(uri==null) return ;

        executorForImages.execute(() -> {

            serialImgPath = getFileNameFromUri(contentResolver,uri,"SerialImg_"+job+"_");
            // serialImgEncode = getBase64FromUri(contentResolver,uri);
            serialImgEncode = mEncoded(b,mFile);

            if(serialImgPath.startsWith("CatchPath")){
                setMessage(serialImgPath);
            }

            if(serialImgEncode.startsWith("CatchPath")){
                setMessage(serialImgEncode);
            }
        });

    }

    void setProductImgDetails(ContentResolver contentResolver, Uri uri, String job, boolean b, File mFile){

        if(uri==null) return;

        executorForImages.execute(() -> {

            productImgPath = getFileNameFromUri(contentResolver,uri,"productImg_"+job+"_");
            // productImgEncode = getBase64FromUri(contentResolver,uri);
            productImgEncode = mEncoded(b,mFile);

            if(productImgPath.startsWith("CatchPath")){
                setMessage(productImgPath);
            }

            if(productImgEncode.startsWith("CatchPath")){
                setMessage(productImgEncode);
            }

        });

    }

    void setInvoiceImgDetails(ContentResolver contentResolver, Uri uri, String job, boolean b, File mFile){

        if(uri==null) return;

        executorForImages.execute(() -> {

            invoiceImgPath = getFileNameFromUri(contentResolver,uri,"InvoiceImg_"+job+"_");
            // invoiceImgEncode = getBase64FromUri(contentResolver,uri);
            invoiceImgEncode = mEncoded(b,mFile);

            if(invoiceImgPath.startsWith("CatchPath")){
                setMessage(invoiceImgPath);
            }

            if(invoiceImgEncode.startsWith("CatchPath")){
                setMessage(invoiceImgEncode);
            }

        });

    }

    private String getFileNameFromUri(ContentResolver contentResolver, Uri uri, String fileName) {

        try {

            String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
            Random random = new Random();

            StringBuilder number = new StringBuilder();

            // Generate 6-character alphanumeric string
            for (int i = 0; i < 6; i++) {
                int index = random.nextInt(characters.length());
                number.append(characters.charAt(index));
            }


            String result = null;

            Cursor cursor = contentResolver.query(uri, null, null, null, null);

            if (cursor != null) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (cursor.moveToFirst()) {
                    result = cursor.getString(nameIndex);
                }
                cursor.close();
            }

            DateTimeFormatter formatter = null;
            String currentDateTime = "";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                LocalDateTime now = LocalDateTime.now();
                currentDateTime = now.format(formatter);
            }


            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(fileName);
            stringBuilder.append(number+"_");
            if(!currentDateTime.isEmpty()) stringBuilder.append(currentDateTime);
            stringBuilder.append(".jpg");

            return stringBuilder.toString();

        } catch (Exception e) {
            return "CatchPath: "+e.getMessage();
        }

    }


    private String getBase64FromUri(ContentResolver contentResolver, Uri uri) {
        try {
            Bitmap bitmap;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.Source source = ImageDecoder.createSource(contentResolver, uri);
                bitmap = ImageDecoder.decodeBitmap(source, (decoder, info, src) -> {decoder.setTargetSampleSize(2);
                });
            }
            else {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;

                InputStream is = contentResolver.openInputStream(uri);
                bitmap = BitmapFactory.decodeStream(is, null, options);

                if (is != null) is.close();

                int h = (int) Math.ceil(options.outHeight / (float) Utils.IMAGE_HEIGHT);
                int w = (int) Math.ceil(options.outWidth / (float) Utils.IMAGE_WIDTH);

                if (h > 1 || w > 1) {
                    options.inSampleSize = Math.max(h, w);
                }

                options.inJustDecodeBounds = false;


                InputStream is2 = contentResolver.openInputStream(uri);
                bitmap = BitmapFactory.decodeStream(is2, null, options);
                if (is2 != null) is2.close();
            }

            ByteArrayOutputStream stream = new ByteArrayOutputStream();

            bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);


            return Base64.encodeToString(stream.toByteArray(), Base64.DEFAULT);

        } catch (Exception e) {
            return "CatchEncode: "+e.getMessage();
        }
    }


    private String mEncoded(boolean isCameara, File mFile) {

        if (mFile.exists()) {

            Bitmap bmapShinkAndCompress;

            if(isCameara){
                BitmapFactory.Options bmapOptions = new BitmapFactory.Options();
                bmapShinkAndCompress = BitmapFactory.decodeFile(mFile.getAbsolutePath(), bmapOptions);
            }

            bmapShinkAndCompress = Shrinkmethod(mFile.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);

            ByteArrayOutputStream stream = new ByteArrayOutputStream();

            bmapShinkAndCompress.compress(Bitmap.CompressFormat.JPEG, 90, stream);

            return Base64.encodeToString(stream.toByteArray(), 0);

        }
        else {
            return  "";

        }
    }


    public void getWtyStatus(String job, String modelId, String dop,String sr) {

        setLoader(true);
        Log.d("TTTTTTTT","dop Response :--"+dop);

        executorService.execute(() ->{

            ApiClient.getApiCall().getJobModelWiseWarranty(job,modelId,dop,sr).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<JobModelWiseWtyModel>> call, Response<List<JobModelWiseWtyModel>> response) {
                    setLoader(false);
                    mJobModelWiseWtyModel.postValue(response.body().get(0));
                    Log.d("TTTTTTTT","Response :--"+response.body());
                }

                @Override
                public void onFailure(Call<List<JobModelWiseWtyModel>> call, Throwable t) {
                    setLoader(false);
                    setMessage("JobModelWiseWtyStatus API Failed:"+call);
                }
            });

        });

    }


    private final MutableLiveData<List<PartnerLocationModel>> _partnerLocationLiveData = new MutableLiveData<>();
    final LiveData<List<PartnerLocationModel>> partnerLocationLiveData = _partnerLocationLiveData;


    public void getPartnerLocation(String caller) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getPartnerLocation(caller).enqueue(new Callback<List<PartnerLocationModel>>() {
            @Override
            public void onResponse(Call<List<PartnerLocationModel>> call, Response<List<PartnerLocationModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _partnerLocationLiveData.setValue(response.body());
                    } else {
                        setError("Something went wrong: response is not successful");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<PartnerLocationModel>> call, Throwable throwable) {
                setLoader(false);
                setError("Contact Person Location API Failed:"+throwable.getMessage());
            }
        }));

    }

    private final MutableLiveData<List<RegisterUserModel>> _checkPartnersMobileLiveData = new MutableLiveData<>();
    final LiveData<List<RegisterUserModel>> checkPartnersMobileLiveData = _checkPartnersMobileLiveData;
    void findCustomerDetail(String mobile) {

        setLoader(true);

        ApiClient.getApiCall().getRegisterCustomerWithMobile(mobile).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<RegisterUserModel>> call, Response<List<RegisterUserModel>> response) {

                setLoader(false);

                if(response.isSuccessful()){
                    _checkPartnersMobileLiveData.setValue(response.body());
                }else{
                    setError("Something went wrong: response is not successful");
                }


            }

            @Override
            public void onFailure(Call<List<RegisterUserModel>> call, Throwable t) {
                setError("Something went wrong: response is not successful");
            }
        });
    }
}
