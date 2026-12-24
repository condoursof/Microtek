package com.csplmrepair.microtek.ui.service.installation.pending;

import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.CARD_CHARGES_PER;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.data.model.AgingModel;
import com.csplmrepair.microtek.data.model.BankNameModel;
import com.csplmrepair.microtek.data.model.GstDTO;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.ImgResponse;
import com.csplmrepair.microtek.data.model.InstallationPaymentItem;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.data.model.ProductAttributeResponse;
import com.csplmrepair.microtek.data.model.SaveCompResp;
import com.csplmrepair.microtek.data.model.SaveReschedule;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.data.model.WhatsAppNumberSaveResponse;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.domain.usecase.InstallationUseCase;
import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.DataSingletonJson;
import com.csplmrepair.microtek.ui.utils.Utilss;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGName;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGUtils;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.EncodeFile;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InstallCommissioningEditVM extends BaseViewModel {

    private InstallationUseCase useCase;

    private boolean isOnlinePaymentDone = false;
    void setOnlinePaymentDone(boolean done){
        isOnlinePaymentDone = done;
    }
    boolean getOnlinePaymentDone(){
        return isOnlinePaymentDone;
    }
    InstallCommissioningEditVM(InstallationUseCase useCase){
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

        ApiClient.getApiCall().gstDetailsSave(jobNo,customerType,gstNo,customerName,customerAddress,customerCityName,customerCityId,customerStateName,customerStateId,customerPincode).enqueue(new Callback<List<GstInfoDTO>>() {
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





    private final ExecutorService executorService= Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<PartnerTypeModel>> _partnerTypeLiveData = new MutableLiveData<>();
    private final LiveData<List<PartnerTypeModel>> partnerTypeLiveData = _partnerTypeLiveData;

    private final MutableLiveData<List<ImgResponse>> _updateImgLiveData = new MutableLiveData<>();
    final LiveData<List<ImgResponse>> updateImgLiveData = _updateImgLiveData;

    private final MutableLiveData<List<ImgResponse>> _updateSiteImgLiveData = new MutableLiveData<>();
    final LiveData<List<ImgResponse>> updateSiteImgLiveData = _updateSiteImgLiveData;

    private final MutableLiveData<List<SaveCompResp>> _saveCompliantLiveData = new MutableLiveData<>();
    final LiveData<List<SaveCompResp>> saveCompliantLiveData = _saveCompliantLiveData;

    public LiveData<List<PartnerTypeModel>> getPartnerTypeLiveData() { return partnerTypeLiveData;}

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

    public void postImage() {

        String imageArray = DataSingletonJson.getInstance().getOther_image();

        setLoader(true);

        executorService.execute(() -> {

            ApiClient.getApiCall().installationUploadSiteImgCall(imageArray).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {

                    if (response.isSuccessful()) {
                        _updateSiteImgLiveData.setValue(response.body());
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
    public void updateImage() {

        String imageArray = DataSingletonJson.getInstance().getImageArray();
        setLoader(true);

        executorService.execute(() -> {

            ApiClient.getApiCall().installationUploadImgCall(imageArray).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ImgResponse>> call, Response<List<ImgResponse>> response) {

                    if (response.isSuccessful()) {
                        _updateImgLiveData.setValue(response.body());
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

    public void saveComplaint(String eid) {

        String jsonArray =  DataSingletonJson.getInstance().getSaveArray();

        setLoader(true);

        executorService.execute(() -> {

            ApiClient.getApiCall().installationCommissionSaveCall(jsonArray,eid).enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<List<SaveCompResp>> call, @NonNull Response<List<SaveCompResp>> response) {

                    if (response.isSuccessful()) {
                        _saveCompliantLiveData.setValue(response.body());
                    }
                    else {
                        setMessage("Response is Unsuccessful, Please try again");
                    }

                    setLoader(false);

                }

                @Override
                public void onFailure(@NonNull Call<List<SaveCompResp>> call, @NonNull Throwable t) {

                    setMessage("AMC Comp Save Failed"+ t.getMessage());
                    setLoader(false);

                }

            });
        });
    }
    private final MutableLiveData<List<AgingModel>> _CheckUnderAgingComplaintCallLiveData = new MutableLiveData<>();
    final LiveData<List<AgingModel>> CheckUnderAgingComplaintCallLiveData = _CheckUnderAgingComplaintCallLiveData;

    void checkUnderAgingComplaintCall(String product_id, String calulation_source, String new_dop, String service_location, String primary_sale_date) {

        executorService.execute(() -> {
            ApiClient.getApiCall().getCheckUnderAgingComplaintCall(Utilss.quote(product_id),Utilss.quote(calulation_source),Utilss.quote(new_dop),Utilss.quote(service_location),Utilss.quote(primary_sale_date)).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<AgingModel>> call, Response<List<AgingModel>> response) {

                    if (response.isSuccessful()) {
                        _CheckUnderAgingComplaintCallLiveData.setValue(response.body());
                    } else {
                        setMessage("Aging API: Response UnSuccessful or Empty");
                    }

                }
                @Override
                public void onFailure(Call<List<AgingModel>> call, Throwable t) {
                    setMessage("Aging API: Response is null");
                }
            });
        });
    }

    boolean isPaymentBuild() { return isPaymentVersion();}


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

    private final MutableLiveData<List<InstallationPaymentItem>> mPaymentItemLiveData = new MutableLiveData<>();
    final LiveData<List<InstallationPaymentItem>> paymentItemLiveData = mPaymentItemLiveData;

    public void savePartAtTimeOfPay(String jobNo) {
        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().getInstallPaymentItemList(jobNo).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<InstallationPaymentItem>> call, Response<List<InstallationPaymentItem>> response) {
                setLoader(false);
                if(response.isSuccessful()){
                    mPaymentItemLiveData.setValue(response.body());
                }
                else {
                    setError("SaveDetailsOnPayNotFound");
                }
            }
            @Override
            public void onFailure(Call<List<InstallationPaymentItem>> call, Throwable t) {
                setLoader(false);
                setError("SaveDetailsOnPayNotFoundAPIFailed");
            }
        }));
    }


    public String fileName(CGName s, String meta) {
        return CGUtils.Companion.appFileName(s,meta);
    }

    public File file(String fileName) {
        String directoryName = CGUtils.Companion.directoryName();
        return CGUtils.Companion.getFile(directoryName,fileName);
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


    private final MutableLiveData<List<ImgResponse>> _uploadPaymentImgLiveData = new MutableLiveData<>();
    final LiveData<List<ImgResponse>> uploadPaymentImgLiveData = _uploadPaymentImgLiveData;

    public void uploadPaymentImg() {
        String serialImg = DataSingleton.getInstance().getPaymentJson();


        executorService.execute(() -> {

            ApiClient.getApiCall().uploadInsalPaymentImgCall(serialImg).enqueue(new Callback<>() {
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

    private MutableLiveData<List<BankNameModel>> _bankNameLiveData = new MutableLiveData<>();
    LiveData<List<BankNameModel>> bankNameLiveData = _bankNameLiveData;

    public void getBankNameList() {
        setLoader(true);

        executorService.execute(() ->{
            List<BankNameModel> list = useCase.getBankNameList();
            setLoader(false);
            if(list.isEmpty()){
                setError("Bank Name API List is Empty");
            }else{
                _bankNameLiveData.postValue(list);

            }

        });
    }


    protected boolean is2PercentAddedOnTotalAmt= false;
    protected double  percentValue = 0.00;
    protected final double  DEFAULT_DOUBLE = 0.00;
    protected final String  DEFAULT_DOUBLE_STR = "0.00";

    protected double addCardCharges(String totalAmount) {

        if(totalAmount!=null && !totalAmount.isEmpty() && !totalAmount.equalsIgnoreCase("0.00")){

            double total = Double.parseDouble(totalAmount);

            is2PercentAddedOnTotalAmt = true;

            percentValue = (total * CARD_CHARGES_PER);

            return  total + percentValue ;

        }

        percentValue = 0.00;
        return 0.00;

    }

    protected double addCardCharges(double total) {

        is2PercentAddedOnTotalAmt = true;

        percentValue = (total * CARD_CHARGES_PER);
        return  total + percentValue;

    }

    protected double addCashInHand(String totalAmount, String cashInHandCharges) {

        if(!totalAmount.isEmpty() && !cashInHandCharges.isEmpty()){
            return  Double.parseDouble(totalAmount) + Double.parseDouble(cashInHandCharges);
        }

        return 0.00;

    }

    protected double removeCashInHand(String totalAmount, String cashInHandCharges) {

        if(!totalAmount.isEmpty() && !cashInHandCharges.isEmpty()){

            double total = Double.parseDouble(totalAmount);
            if(total<=0) return DEFAULT_DOUBLE;

            return  Double.parseDouble(totalAmount) - Double.parseDouble(cashInHandCharges);
        }

        return 0.00;

    }


    private final MutableLiveData<ProductAttributeResponse> _productAttributeValidateModel = new MutableLiveData<>();
    protected final LiveData<ProductAttributeResponse> productAttributeValidateModel = _productAttributeValidateModel;
    protected void productAttribute(SerialNoModelValidateModel serialModel) {
        setLoader(true);

        ApiClient.getApiCall().getProductAttribute(serialModel.getProduct(),serialModel.getModelId())
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<ProductAttributeResponse> call,
                                           Response<ProductAttributeResponse> response) {
                        setLoader(false);

                        if (response.isSuccessful() && response.body() != null) {
                            response.body().setSerialModel(serialModel);
                            _productAttributeValidateModel.postValue(response.body());
                        } else {
                            setMessage("Response is not successful");
                        }
                    }

                    @Override
                    public void onFailure(Call<ProductAttributeResponse> call, Throwable t) {
                        setLoader(false);
                        setMessage(t.getLocalizedMessage());
                    }
                });
    }

    protected void productAttribute(String productId, String modelId) {
        setLoader(true);

        ApiClient.getApiCall().getProductAttribute(productId,modelId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<ProductAttributeResponse> call,
                                           Response<ProductAttributeResponse> response) {
                        setLoader(false);

                        if (response.isSuccessful() && response.body() != null) {
                            response.body().setSerialModel(null);
                            _productAttributeValidateModel.postValue(response.body());
                        } else {
                            setMessage("Response is not successful");
                        }
                    }

                    @Override
                    public void onFailure(Call<ProductAttributeResponse> call, Throwable t) {
                        setLoader(false);
                        setMessage(t.getLocalizedMessage());
                    }
                });
    }


    private final MutableLiveData<SerialNoModelValidateModel> _serialNoModelValidateModel = new MutableLiveData<>();
    final LiveData<SerialNoModelValidateModel> serialValidationLiveData = _serialNoModelValidateModel;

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

    private final MutableLiveData<List<SaveReschedule>> _saveRescheduleLiveData = new MutableLiveData<>();
    final LiveData<List<SaveReschedule>> saveRescheduleLiveData = _saveRescheduleLiveData;

    public void saveReschedule(String jobNo,String reason,String date,String time,String eid,String lat,String lon,String address) {

        executorService.execute(() -> {

            ApiClient.getApiCall().rescheduleAppointment(jobNo,reason,date,time,eid,lat,lon,address).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<SaveReschedule>> call, Response<List<SaveReschedule>> response) {

                    if(response!=null){
                        if (response.isSuccessful()) {
                            _saveRescheduleLiveData.setValue(response.body());

                        }
                        else {
                            setMessage("Response is UnSuccessful, Please try again");
                        }
                        setLoader(false);
                    }else{
                        setMessage("Response is null, Please try again");
                        setLoader(false);
                    }

                }

                @Override
                public void onFailure(Call<List<SaveReschedule>> call, Throwable t) {

                    setMessage("Reschedule Save Failed"+ t.getMessage());

                    setLoader(false);

                }

            });
        });
    }

    private final MutableLiveData<List<WhatsAppNumberSaveResponse>> mWhatsAppSaveLiveData = new MutableLiveData<>();
    protected final LiveData<List<WhatsAppNumberSaveResponse>> whatsAppSaveLiveData = mWhatsAppSaveLiveData;

    public void saveWhatsAppNumber(String jobNo, String engId, String lan, String log, String address, String mobile_no, String wtsApp_enable_flag) {

        executorService.execute(() -> ApiClient.getApiCall().saveWhatsAppNumber(jobNo,engId,mobile_no,lan,log,address,wtsApp_enable_flag).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<WhatsAppNumberSaveResponse>> call, Response<List<WhatsAppNumberSaveResponse>> response) {
                Log.d("TAG","tttt ="+response);
                setLoader(false);
                if(response.isSuccessful()){
                    mWhatsAppSaveLiveData.setValue(response.body());
                }
                else {
                    setError("WhatsAppNumberSave unsuccessful");
                }
            }
            @Override
            public void onFailure(Call<List<WhatsAppNumberSaveResponse>> call, Throwable t) {
                Log.d("TAG","tttt ="+t.getMessage());
                setLoader(false);
                setError("WhatsAppNumberSave Failed");
            }
        }));

    }


}
