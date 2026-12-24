package com.csplmrepair.microtek.ui.service.amc.pending;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.CARD_CHARGES_PER;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.data.model.AmcRejectionReasonModel;
import com.csplmrepair.microtek.data.model.BankNameModel;
import com.csplmrepair.microtek.data.model.GstDTO;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.data.model.AmcPaymentItem;
import com.csplmrepair.microtek.data.model.WhatsAppNumberSaveResponse;
import com.csplmrepair.microtek.domain.usecase.AMCUseCase;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGUtils;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGName;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.EncodeFile;
import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.data.model.SaveCompResp;
import com.csplmrepair.microtek.data.model.ImgResponse;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AMCEditViewModel extends BaseViewModel {

    private AMCUseCase useCase;
    private boolean isOnlinePaymentDone = false;
    void setOnlinePaymentDone(boolean done){
        isOnlinePaymentDone = done;
    }
    boolean getOnlinePaymentDone(){
       return isOnlinePaymentDone;
    }


    AMCEditViewModel(AMCUseCase useCase){
        this.useCase = useCase;
    }



    private final ExecutorService executor= Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<GstInfoDTO>> _gstInfoLiveData = new MutableLiveData<>();
    final LiveData<List<GstInfoDTO>> gstInfoLiveData = _gstInfoLiveData;
    private final MutableLiveData<GstDTO> mGstLiveData = new MutableLiveData<>();
    protected final LiveData<GstDTO> gstLiveData = mGstLiveData;

    private final MutableLiveData<List<com.csplmrepair.microtek.data.model.CityStateModel>> _cityStateLiveData = new MutableLiveData<>();
    public final LiveData<List<com.csplmrepair.microtek.data.model.CityStateModel>> cityStateLiveData = _cityStateLiveData;

    private final MutableLiveData<List<com.csplmrepair.microtek.data.model.SaveCompResp>> _pincodeUpdateLiveData = new MutableLiveData<>();
    public final LiveData<List<com.csplmrepair.microtek.data.model.SaveCompResp>> pincodeUpdateLiveData = _pincodeUpdateLiveData;

    public void fetchLocationByPincode(String pincode) {
        com.csplmrepair.microtek.ui.utils.validation.ValidationResult result = com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt.validatePinCode(pincode);
        if (result instanceof com.csplmrepair.microtek.ui.utils.validation.ValidationResult.Invalid) {
            setError(((com.csplmrepair.microtek.ui.utils.validation.ValidationResult.Invalid) result).getMessage());
            return;
        }

        setLoader(true);
        executorService.execute(() -> {
            try {
                List<com.csplmrepair.microtek.data.model.CityStateModel> list = useCase.getCustomerLocation(pincode);
                setLoader(false);
                if (list != null && !list.isEmpty()) {
                    _cityStateLiveData.postValue(list);
                } else {
                    setError("Pincode lookup failed: Invalid pincode or server error");
                }
            } catch (Exception e) {
                setLoader(false);
                setError("Pincode lookup failed: " + e.getLocalizedMessage());
            }
        });
    }

    public void updateCustomerPincode(String type, String docNo, String customerId, String newPincode, String newState, String newCity, String eid, String latitude, String longitude, String locationAddress) {
        com.csplmrepair.microtek.ui.utils.validation.ValidationResult result = com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt.validatePinCode(newPincode);
        if (result instanceof com.csplmrepair.microtek.ui.utils.validation.ValidationResult.Invalid) {
            setError(((com.csplmrepair.microtek.ui.utils.validation.ValidationResult.Invalid) result).getMessage());
            return;
        }

        setLoader(true);
        executorService.execute(() -> {
            try {
                List<com.csplmrepair.microtek.data.model.SaveCompResp> list = useCase.updateCustomerPincode(type, docNo, customerId, newPincode, eid, latitude, longitude, locationAddress);
                setLoader(false);
                if (list != null && !list.isEmpty()) {
                    _pincodeUpdateLiveData.postValue(list);
                } else {
                    setError("Update pincode failed");
                }
            } catch (Exception e) {
                setLoader(false);
                setError("Update pincode error: " + e.getLocalizedMessage());
            }
        });
    }

    void validateGST(String gstNo ){
        setLoader(true);
        executor.execute(() -> {
            GstDTO result = useCase.validateGST(gstNo);
            if(result!=null && result.getMsgg()!=null){
                setLoader(false);
                if(result.getMsgg().startsWith("GSTFailed") || result.getMsgg().startsWith("GSTException:")){
                    setError(result.getMsgg());
                }else{
                    mGstLiveData.postValue(result);
                }
            }else{
                setLoader(false);
                setError("GSTFailed :Result is not found");
            }
        });

    }


    protected void saveGSTDetails(
            String jobNo,
            String customerType,
            String gstNo,
            String customerName,
            String customerAddress,
            String customerCityName,
            String customerCityId,
            String customerStateName,
            String customerStateId,
            String customerPincode
    ) {
        setLoader(true);

        ApiClient.getApiCall().amcGstDetailsSave(jobNo,customerType,gstNo,customerName,customerAddress,customerCityName,customerCityId,customerStateName,customerStateId,customerPincode).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<GstInfoDTO>> call, Response<List<GstInfoDTO>> response) {
                setLoader(false);
                if (response.isSuccessful() && !response.body().isEmpty()) {
                    _gstInfoLiveData.setValue(response.body());
                } else {
                    setMessage("GST API: Response unSuccessful or Empty");
                }
            }

            @Override
            public void onFailure(Call<List<GstInfoDTO>> call, Throwable t) {
                setLoader(false);
                setError("GST API Failed:" + t.getMessage());
            }
        });

    }


    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<ImgResponse>> _uploadPaymentImgLiveData = new MutableLiveData<>();
    final LiveData<List<ImgResponse>> uploadPaymentImgLiveData = _uploadPaymentImgLiveData;

    private final MutableLiveData<List<ImgResponse>> _uploadSerialImgLiveData = new MutableLiveData<>();
    final LiveData<List<ImgResponse>> uploadSerialImgLiveData = _uploadSerialImgLiveData;

    private final MutableLiveData<List<ImgResponse>> _uploadImgLiveDataCall = new MutableLiveData<>();
    final LiveData<List<ImgResponse>> uploadImgLiveDataCall = _uploadImgLiveDataCall;


    private final MutableLiveData<List<AmcRejectionReasonModel>> _amcRejectionLiveData = new MutableLiveData<>();
    final LiveData<List<AmcRejectionReasonModel>> amcRejectionLiveData = _amcRejectionLiveData;

    private final MutableLiveData<List<SaveCompResp>> _amcCompSaveCall = new MutableLiveData<>();

    private final MutableLiveData<List<PartnerTypeModel>> _partnerTypeLiveData = new MutableLiveData<>();

    final LiveData<List<PartnerTypeModel>> partnerTypeLiveData = _partnerTypeLiveData;

    final LiveData<List<SaveCompResp>> amcCompSaveCall = _amcCompSaveCall;
    ComplaintMasterModel complaintMasterModel;


    public void complaintMasterModel(ComplaintMasterModel complaintMasterModel) {
        this.complaintMasterModel = complaintMasterModel;
    }


    public String fileName(CGName s, String meta) {
        return CGUtils.Companion.appFileName(s,meta);
    }

    public File file(String fileName) {
        String directoryName = CGUtils.Companion.directoryName();
        return CGUtils.Companion.getFile(directoryName,fileName);
    }

    public void getPartnerType(String pincode) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getPartnerTypeCall(pincode).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<PartnerTypeModel>> call, Response<List<PartnerTypeModel>> response) {
                setLoader(false);
                if (response != null) {
                    if(response.isSuccessful()){
                        _partnerTypeLiveData.setValue(response.body());
                    }
                    else {
                        setMessage("Repose is not successful");
                    }
                } else {
                    setMessage("Repose null");
                }
            }

            @Override
            public void onFailure(Call<List<PartnerTypeModel>> call, Throwable t) {
                setLoader(false);
            }
        }));

    }
    public void uploadPaymentImg() {
        String serialImg = DataSingleton.getInstance().getPaymentJson();
      //  setLoader(true);

        executorService.execute(() -> {

//            JSONArray imageArray = new JSONArray();
//            imageArray.put(paymentImgJsonObject);

            ApiClient.getApiCall().uploadPaymentImgCall(serialImg).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {

                    if (response.isSuccessful()) {
                        _uploadPaymentImgLiveData.setValue(response.body());
                    } else {
                        setMessage("Response is UnSuccessful, Please try again");
                        setLoader(false);
                    }
                }

                @Override
                public void onFailure(Call<List<ImgResponse>> call, Throwable t) {
                    setMessage("Payment Image Save Response is Failed " + t.getMessage());
                    setLoader(false);
                }
            });
        });
    }
    public void uploadSerialImg() {
       String serialImg = DataSingleton.getInstance().getSerialJson();

        setLoader(true);

        executorService.execute(() -> {

//            JSONArray imageArray = new JSONArray();
//            imageArray.put(serialImgJsonObject);

            ApiClient.getApiCall().uploadSerialImgLiveDataCall(serialImg).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {

                    if (response.isSuccessful()) {
                        _uploadSerialImgLiveData.setValue(response.body());
                    } else {
                        setMessage("Serial Images UnSuccessful Response: Contact to Admin");
                        setLoader(false);
                    }
                }

                @Override
                public void onFailure(Call<List<ImgResponse>> call, Throwable t) {
                    setMessage("Serial Images Failed to upload on Server: Contact to Admin");
                    setLoader(false);
                }
            });
        });

    }
    public void uploadImg(String img) {

     //   String img = DataSingleton.getInstance().getImgJsonArray();

        setLoader(true);

        executorService.execute(() -> {

          /*  JSONArray imageArray = new JSONArray();
            imageArray.put(imgJsonObject);*/

            ApiClient.getApiCall().amcImgUploadCall(img).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {

                    if (response.isSuccessful()) {
                        _uploadImgLiveDataCall.setValue(response.body());
                    } else {
                        setMessage("Response is UnSuccessful, Please try again");
                        setLoader(false);
                    }
                }

                @Override
                public void onFailure(Call<List<ImgResponse>> call, Throwable t) {
                    setMessage("AMC Save Img Response is Failed: " + t.getMessage());
                    setLoader(false);
                }
            });
        });
    }

    public void amcRejectionReason() {

        setLoader(true);

        executorService.execute(() -> {

            ApiClient.getApiCall().amjRejectionReason().enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<AmcRejectionReasonModel>> call, Response<List<AmcRejectionReasonModel>> response) {
                    setLoader(false);
                    if (response.isSuccessful()) {
                        _amcRejectionLiveData.setValue(response.body());
                    } else {
                        setMessage("Response is UnSuccessful, Please try again");

                    }
                }

                @Override
                public void onFailure(Call<List<AmcRejectionReasonModel>> call, Throwable t) {
                    setMessage("AMC Rejection Reason Response is Failed: " + t.getMessage());
                    setLoader(false);
                }
            });
        });
    }

    public void saveComplaint() {
        String jsonArray = DataSingleton.getInstance().getSavejsonArray();
        setLoader(true);

        executorService.execute(() -> {

           /* JSONArray jsonArray = new JSONArray();
            jsonArray.put(saveJsonObject);*/

            ApiClient.getApiCall().amcCompSaveCall(jsonArray).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<SaveCompResp>> call, Response<List<SaveCompResp>> response) {

                    if(response!=null){
                        if (response.isSuccessful()) {
                            _amcCompSaveCall.setValue(response.body());
                        }
                        else {
                            setMessage("Response is UnSuccessful, Please try again");
                            setLoader(false);
                        }
                    }
                    else{
                       setMessage("Response is null, Please try again");
                       setLoader(false);
                    }

                }

                @Override
                public void onFailure(Call<List<SaveCompResp>> call, Throwable t) {

                    setMessage("AMC Comp Save Failed"+ t.getMessage());

                    setLoader(false);

                }

            });
        });
    }


    public void createEncodedString(Context context, CGName fileName, Uri uri, String path) {
        executorService.execute(() -> {
            File file =null;
            switch (fileName) {

                case TRANSACTION:
                    if (DataSingleton.getInstance().fileMap.get(fileName)==null) {
                        file = CGUtils.Companion.convertContentUriToFile(context, uri,fileName.name());
                        if (file != null) {
                            if (file.exists()) DataSingleton.getInstance().fileMap.put(fileName,file);
                        }
                    }
                    else {
                        if(Objects.requireNonNull(DataSingleton.getInstance().fileMap.get(fileName)).exists()){
                            file = DataSingleton.getInstance().fileMap.get(fileName);
                        }
                    }

                    if (file == null) return;



                    if (file.exists()) {
                        String encoded = EncodeFile.Companion.ins().encodedString(file.getAbsolutePath());
                        DataSingleton.getInstance().encodedMap.put(fileName,encoded);

                     //   Log.e("Encoded", "Transaction Encoded =" + DataSingleton.getInstance().encodedMap);

                    }

                    break;

                case INVOICE_IMG:

                    if (DataSingleton.getInstance().fileMap.get(fileName)==null) {
                        file = CGUtils.Companion.convertContentUriToFile(context, uri, CGUtils.Companion.appFileName(fileName));
                        if (file != null) {
                            if (file.exists()) DataSingleton.getInstance().fileMap.put(fileName,file);
                        }
                    } else {
                        if(Objects.requireNonNull(DataSingleton.getInstance().fileMap.get(fileName)).exists()){
                            file = DataSingleton.getInstance().fileMap.get(fileName);
                        }
                    }

                    if (file == null) return;



                    if (file.exists()) {
                        String encoded = EncodeFile.Companion.ins().encodedString(file.getAbsolutePath());
                        DataSingleton.getInstance().encodedMap.put(fileName,encoded);

                        Log.e("Encoded", "Invoice Encoded =" + DataSingleton.getInstance().encodedMap.get(fileName));

                    }


                    break;

                case PRO_IMG:

                    if (DataSingleton.getInstance().fileMap.get(fileName)==null) {
                        file = CGUtils.Companion.convertContentUriToFile(context, uri, CGUtils.Companion.appFileName(fileName));
                        if (file != null) {
                            if (file.exists()) DataSingleton.getInstance().fileMap.put(fileName,file);
                        }
                    } else {
                        if(Objects.requireNonNull(DataSingleton.getInstance().fileMap.get(fileName)).exists()){
                            file = DataSingleton.getInstance().fileMap.get(fileName);
                        }
                    }

                    if (file == null) return;



                    if (file.exists()) {
                        String encoded = EncodeFile.Companion.ins().encodedString(file.getAbsolutePath());
                        DataSingleton.getInstance().encodedMap.put(fileName,encoded);

                        Log.e("Encoded", "Product Encoded =" + DataSingleton.getInstance().encodedMap);

                    }

                    break;

                case PCB_IMG:

                    if (DataSingleton.getInstance().fileMap.get(fileName)==null) {
                        file = CGUtils.Companion.convertContentUriToFile(context, uri, CGUtils.Companion.appFileName(fileName));
                        if (file != null) {
                            if (file.exists()) DataSingleton.getInstance().fileMap.put(fileName,file);
                        }
                    } else {
                        if(DataSingleton.getInstance().fileMap.get(fileName).exists()){
                            file = DataSingleton.getInstance().fileMap.get(fileName);
                        }
                    }

                    if (file == null) return;



                    if (file.exists()) {
                        String encoded = EncodeFile.Companion.ins().encodedString(file.getAbsolutePath());
                        DataSingleton.getInstance().encodedMap.put(fileName,encoded);

                       // Log.e("Encoded", "PCB Encoded =" + DataSingleton.getInstance().encodedMap);

                    }

                    break;


            }

        });
    }

    void signatureFile(String fileName,Context context,Uri uri){
       File file = CGUtils.Companion.convertContentUriToFile(context, uri, fileName);

        if (file == null || !file.exists()) return;


        DataSingleton.getInstance().fileMap.put(CGName.SIGN_GL,file);

        if (file.exists()) {
            String encoded = EncodeFile.Companion.ins().encodedString(file.getAbsolutePath());
            DataSingleton.getInstance().encodedMap.put(CGName.SIGN_GL,encoded);
        }
    }

    private final MutableLiveData<List<PaymentStatusDetailModel>> mPaymentStatusLiveData = new MutableLiveData<>();
    final LiveData<List<PaymentStatusDetailModel>> paymentStatusLiveData = mPaymentStatusLiveData;


    public void getPaymentStatus(String jobNo) {

        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().getPaymentStatus(jobNo).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<PaymentStatusDetailModel>> call, Response<List<PaymentStatusDetailModel>> response) {
                setLoader(false);
                if(response.isSuccessful()){
                    mPaymentStatusLiveData.setValue(response.body());
                }
                else {
                    setError("PaymentStatusFailed");
                }
            }
            @Override
            public void onFailure(Call<List<PaymentStatusDetailModel>> call, Throwable t) {
                setLoader(false);
                setError("PaymentStatusFailed");
            }
        }));

    }

    boolean isPaymentBuild() {
        return isPaymentVersion();
    }

    private final MutableLiveData<List<AmcPaymentItem>> mPaymentItemLiveData = new MutableLiveData<>();
    final LiveData<List<AmcPaymentItem>> paymentItemLiveData = mPaymentItemLiveData;

    public void savePartAtTimeOfPay(String jobNo) {
        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().getAMCPaymentItemList(jobNo).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<AmcPaymentItem>> call, Response<List<AmcPaymentItem>> response) {
                setLoader(false);
                if(response.isSuccessful()){
                    mPaymentItemLiveData.setValue(response.body());
                }
                else {
                    setError("SaveDetailsOnPayNotFound");
                }
            }
            @Override
            public void onFailure(Call<List<AmcPaymentItem>> call, Throwable t) {
                setLoader(false);
                setError("SaveDetailsOnPayNotFoundAPIFailed");
            }
        }));
    }

    private MutableLiveData<List<BankNameModel>> _bankNameLiveData = new MutableLiveData<>();
    LiveData<List<BankNameModel>> bankNameLiveData = _bankNameLiveData;

    public void getBankNameList() {
        setLoader(true);

        executorService.execute(() ->{
            List<BankNameModel> list = useCase.getBankNameList();
            setLoader(false);
            if(list.isEmpty()){
                setError("Bank Name API List is Empty");
            }
            else{
                _bankNameLiveData.postValue(list);
            }

        });
    }

    double percentValue =0.00;

    protected double addCardCharges(String totalAmount) {

        if(totalAmount.isEmpty()) return 0.00;

        double total = Double.parseDouble(totalAmount);

        if(total<=0) return 0.00;

        percentValue = (total * CARD_CHARGES_PER);

        return  total + percentValue;

    }

    private final MutableLiveData<List<WhatsAppNumberSaveResponse>> mWhatsAppSaveLiveData = new MutableLiveData<>();
    protected final LiveData<List<WhatsAppNumberSaveResponse>> whatsAppSaveLiveData = mWhatsAppSaveLiveData;

    public void saveWhatsAppNumber(String jobNo, String engId, String lan, String log, String address, String mobile_no, String wtsApp_enable_flag) {

        executorService.execute(() -> ApiClient.getApiCall().saveWhatsAppNumber(jobNo,engId,mobile_no,lan,log,address,wtsApp_enable_flag).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<WhatsAppNumberSaveResponse>> call, @NonNull Response<List<WhatsAppNumberSaveResponse>> response) {

                setLoader(false);
                if(response.isSuccessful()){
                    mWhatsAppSaveLiveData.setValue(response.body());
                }
                else {
                    setError("WhatsAppNumberSave unsuccessful");
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<WhatsAppNumberSaveResponse>> call, @NonNull Throwable t) {
                setLoader(false);
                setError("WhatsAppNumberSave Failed");
            }
        }));

    }


}
