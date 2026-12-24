package com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.data.model.SendOtpDTO;
import com.csplmrepair.microtek.data.model.WhatsAppNumberSaveResponse;
import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.data.model.CancelReasonModel;
import com.csplmrepair.microtek.data.model.NonRecommendedModel;
import com.csplmrepair.microtek.data.model.ProblemObserverModel;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.EngPartnerTypeDistributorModel;
import com.csplmrepair.microtek.data.model.FieldSolutionModel;
import com.csplmrepair.microtek.data.model.PartnerLocationModel;
import com.csplmrepair.microtek.data.model.PendingReasonModel;
import com.csplmrepair.microtek.data.model.PhysicalConditionModel;
import com.csplmrepair.microtek.data.model.RepairStatusModel;
import com.csplmrepair.microtek.data.model.ServerDateAndTimeModel;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.ui.utils.Constant;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BatteryRepairEditVM extends BaseViewModel {

    private final com.csplmrepair.microtek.domain.usecase.PendingInvtUseCase useCase;

    public BatteryRepairEditVM() {
        this.useCase = new com.csplmrepair.microtek.domain.usecase.PendingInvtUseCase(new com.csplmrepair.microtek.data.imp.CommonRepositoryImp());
    }

    public BatteryRepairEditVM(com.csplmrepair.microtek.domain.usecase.PendingInvtUseCase useCase) {
        this.useCase = useCase;
    }

    private final ExecutorService executorService= Executors.newSingleThreadExecutor();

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

    private final MutableLiveData<ServerDateAndTimeModel> _serverDateAndTime = new MutableLiveData<>();
    private final LiveData<ServerDateAndTimeModel> serverDateAndTime = _serverDateAndTime;
    private final MutableLiveData<List<PendingReasonModel>> _pendingReasonLiveData = new MutableLiveData<>();
    private final LiveData<List<PendingReasonModel>> pendingReasonLiveData = _pendingReasonLiveData;
    private final MutableLiveData<ComplaintMasterModel> _complaintMasterVM = new MutableLiveData<>();
    private final LiveData<ComplaintMasterModel> complaintMasterVM = _complaintMasterVM;
    private final MutableLiveData<List<PhysicalConditionModel>> _physicalConditionLiveData = new MutableLiveData<>();
    private final LiveData<List<PhysicalConditionModel>> physicalConditionLiveData = _physicalConditionLiveData;

    private final MutableLiveData<List<RepairStatusModel>> _repairStatusLiveData = new MutableLiveData<>();
    private final LiveData<List<RepairStatusModel>> repairStatusLiveData = _repairStatusLiveData;
    private final MutableLiveData<SerialNoModelValidateModel> _serialNoModelValidateModel = new MutableLiveData<>();
    private final LiveData<SerialNoModelValidateModel> serialNoModelValidateModel = _serialNoModelValidateModel;
    private final MutableLiveData<List<PartnerLocationModel>> _partnerLocationLiveData = new MutableLiveData<>();
    private final LiveData<List<PartnerLocationModel>> partnerLocationLiveData = _partnerLocationLiveData;

    private final MutableLiveData<List<EngPartnerTypeDistributorModel>> _engPartnerTypeDistributorModel = new MutableLiveData<>();
    private final LiveData<List<EngPartnerTypeDistributorModel>> engPartnerTypeDistributorModel = _engPartnerTypeDistributorModel;
    private final MutableLiveData<List<PartnerTypeModel>> _partnerTypeLiveData = new MutableLiveData<>();
    private final LiveData<List<PartnerTypeModel>> partnerTypeLiveData = _partnerTypeLiveData;
    private final MutableLiveData<List<FieldSolutionModel>> _fieldSolutionViewModel = new MutableLiveData<>();
    private final LiveData<List<FieldSolutionModel>> fieldSolutionViewModel = _fieldSolutionViewModel;

    private final MutableLiveData<List<ProblemObserverModel>> _problemObserverLiveData = new MutableLiveData<>();
    private final LiveData<List<ProblemObserverModel>> problemObserverLiveData = _problemObserverLiveData;

    private final MutableLiveData<Boolean> _isImagesAutoFilled = new MutableLiveData<>();
    private final LiveData<Boolean> isImagesAutoFilled = _isImagesAutoFilled;

    private final MutableLiveData<List<CancelReasonModel>> _cancelReasonLiveData = new MutableLiveData<>();
    final LiveData<List<CancelReasonModel>> cancelReasonLiveData = _cancelReasonLiveData;

    public LiveData<List<PartnerLocationModel>> getPartnerLocationLiveData() { return partnerLocationLiveData;}
    public LiveData<ServerDateAndTimeModel> getServerDateAndTimeLiveData() { return serverDateAndTime; }
    public LiveData<ComplaintMasterModel> getComplaintMasterLiveData() {
        return complaintMasterVM;
    }
    public LiveData<List<PhysicalConditionModel>> getPhysicalConditionLiveData() {return physicalConditionLiveData;}
    public LiveData<List<PendingReasonModel>> getPendingReasonLiveData() { return pendingReasonLiveData; }
    public LiveData<SerialNoModelValidateModel> getSerialNoModelValidateLiveData() { return serialNoModelValidateModel;}
    public LiveData<List<RepairStatusModel>> getRepairStatusLiveData() { return repairStatusLiveData;}
    public LiveData<List<EngPartnerTypeDistributorModel>> getEngPartnerTypeDistributorLiveData() { return engPartnerTypeDistributorModel;}
    public LiveData<List<PartnerTypeModel>> getPartnerTypeLiveData() { return partnerTypeLiveData;}
    public LiveData<List<FieldSolutionModel>> getFieldSolutionLiveData() { return fieldSolutionViewModel;}
    public LiveData<List<ProblemObserverModel>> getProblemObserverLiveData() { return problemObserverLiveData;}
    public LiveData<Boolean> isImagesAutoFilledLiveData() { return isImagesAutoFilled;}



    /*public void getModelValidation(String serial){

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



    }*/

    public void getCancelReason(){

        executorService.execute(() -> ApiClient.getApiCall().getCancelReason("").enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<CancelReasonModel>> call, Response<List<CancelReasonModel>> response) {

                if (response.isSuccessful()) {
                    _cancelReasonLiveData.setValue(response.body());
                } else {
                    setMessage("Cancel Reason: Response unSuccessful or Empty");
                }

            }

            @Override
            public void onFailure(Call<List<CancelReasonModel>> call, Throwable t) {
                setMessage("Cancel Reason  API :Failed " + t.getMessage());
            }
        }));



    }

    public void setServerDateAndTime(ServerDateAndTimeModel serverDateAndTimeModel) { _serverDateAndTime.setValue(serverDateAndTimeModel); }


    public void getServerDateAndTime(String caller){
        setLoader(true);
        executorService.execute(() ->{
            ApiClient.getApiCall().getVersionUpdates().enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<ServerDateAndTimeModel>> call, Response<List<ServerDateAndTimeModel>> response) {
                    setLoader(false);
                    if (response != null) {
                        if(response.isSuccessful()){
                            ServerDateAndTimeModel model= response.body().get(0);
                            model.setCallerType(caller);
                            setServerDateAndTime(response.body().get(0));
                            Constant.CURRENT_DATE_TIME = model.getServer_date()+" "+model.getServer_time();
                        }
                        else {
                            setMessage("Something went wrong");
                        }
                    }
                }

                @Override
                public void onFailure(Call<List<ServerDateAndTimeModel>> call, Throwable t) {
                    setError("Timeout; Please try Again...: " + t.getMessage());
                    setLoader(false);
                }
            });

        });



    }


    public  void getPendingReason(String typr){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                ApiClient.getApiCall().pendingReason(typr).enqueue(new Callback<List<PendingReasonModel>>() {
                    @Override
                    public void onResponse(Call<List<PendingReasonModel>> call, Response<List<PendingReasonModel>> response) {
                        if(response.isSuccessful()){
                            _pendingReasonLiveData.setValue(response.body());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<PendingReasonModel>> call, Throwable t) {

                    }
                });
            }
        });

    }

    public void getJobDetail(String jobNo){
        ApiClient.getApiCall().getJobDetail(jobNo).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<ComplaintMasterModel>> call, Response<List<ComplaintMasterModel>> response) {
                if (response != null) {
                    if(response.isSuccessful()){
                        _complaintMasterVM.setValue(response.body().get(0));
                    }
                    else {
                        setMessage("Repose is not successful");
                    }
                } else {
                    setMessage("Repose null");
                }
            }

            @Override
            public void onFailure(Call<List<ComplaintMasterModel>> call, Throwable t) {

            }
        });
    }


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

    public void getProblemObserver(String product_id, String physicalCondition) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getProblemObserver(product_id,physicalCondition).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<ProblemObserverModel>> call, Response<List<ProblemObserverModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _problemObserverLiveData.setValue(response.body());
                    } else {
                        setError("Something went wrong: response is not successful");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<ProblemObserverModel>> call, Throwable t) {
                setLoader(false);
                setError("Timeout; Please try Again...:" + t.getMessage());
            }
        }));

    }

    public void getPhysicalCondition() {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getPhysicalConditionCall().enqueue(new Callback<List<PhysicalConditionModel>>() {
            @Override
            public void onResponse(Call<List<PhysicalConditionModel>> call, Response<List<PhysicalConditionModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _physicalConditionLiveData.setValue(response.body());
                    } else {
                        setError("Something went wrong: response is not successful");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<PhysicalConditionModel>> call, Throwable throwable) {
                setLoader(false);
                setError("Physical Condition API Failed:"+throwable.getMessage());

            }
        }));

    }


    public void getRepairStatus(String type) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getRepairStatusCall(type).enqueue(new Callback<List<RepairStatusModel>>() {
            @Override
            public void onResponse(Call<List<RepairStatusModel>> call, Response<List<RepairStatusModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _repairStatusLiveData.setValue(response.body());
                    } else {
                        setError("Something went wrong: response is not successful");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<RepairStatusModel>> call, Throwable throwable) {
                setLoader(false);
                setError("Repair Status API Failed:"+throwable.getMessage());
            }
        }));

    }


    // Utils Methods
    protected boolean isSerialValidate(ComplaintMasterModel masterModel) {
        if(masterModel==null){
            return false;
        }

        return masterModel.getAllow_serial_change();
    }

    protected  boolean isChargerInstalled(ComplaintMasterModel masterModel){
        if(masterModel==null){
            return false;
        }

        if(masterModel.getCharger_install_date()==null){
            return false;
        }

        if(masterModel.getCharger_installed() ==null ){
            return false;
        }

        return masterModel.getCharger_installed() != null && !masterModel.getCharger_installed().isEmpty() && !masterModel.getCharger_installed().equalsIgnoreCase("NO");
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

   /* public void getEngPartnerTypeDistributorList(String caller) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getEngPartnerTypeDistributorList(caller).enqueue(new Callback<List<EngPartnerTypeDistributorModel>>() {
            @Override
            public void onResponse(Call<List<EngPartnerTypeDistributorModel>> call, Response<List<EngPartnerTypeDistributorModel>> response) {
                setLoader(false);
                if (response != null) {
                    if(response.isSuccessful()){
                        _engPartnerTypeDistributorModel.setValue(response.body());
                    }
                    else {
                        setMessage("Repose is not successful");
                    }
                } else {
                    setMessage("Repose null");
                }
            }

            @Override
            public void onFailure(Call<List<EngPartnerTypeDistributorModel>> call, Throwable t) {
                setLoader(false);
            }
        }));

    }*/
    public void getFieldSolution(String product_id,String prob_obs) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().callFieldSolution(product_id,prob_obs).enqueue(new Callback<List<FieldSolutionModel>>() {
            @Override
            public void onResponse(Call<List<FieldSolutionModel>> call, Response<List<FieldSolutionModel>> response) {
                setLoader(false);
                if (response != null) {
                    if(response.isSuccessful()){
                        _fieldSolutionViewModel.setValue(response.body());
                    }
                    else {
                        setMessage("Repose is not successful");
                    }
                } else {
                    setMessage("Repose null");
                }
            }

            @Override
            public void onFailure(Call<List<FieldSolutionModel>> call, Throwable throwable) {
                setLoader(false);
                setMessage("Field Solution API Failed:"+throwable.getMessage());
            }
        }));

    }


    private final MutableLiveData<List<NonRecommendedModel>> _nonRecommendedViewModel = new MutableLiveData<>();
    private final LiveData<List<NonRecommendedModel>> nonRecommendedViewModel = _nonRecommendedViewModel;

    public LiveData<List<NonRecommendedModel>> getNonRecommendedLiveData() { return nonRecommendedViewModel;}

    public void getNonRecommended() {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getNonRecommendedCall().enqueue(new Callback<List<NonRecommendedModel>>() {
            @Override
            public void onResponse(Call<List<NonRecommendedModel>> call, Response<List<NonRecommendedModel>> response) {
                setLoader(false);
                if (response != null) {
                    if(response.isSuccessful()){
                        _nonRecommendedViewModel.setValue(response.body());
                    }
                    else {
                        setMessage("Repose is not successful");
                    }
                } else {
                    setMessage("Repose null");
                }
            }

            @Override
            public void onFailure(Call<List<NonRecommendedModel>> call, Throwable t) {
                setLoader(false);
                setMessage("Non Recommended  API Failed:"+t.getMessage());
            }
        }));

    }


    public void autofillImagesConvet() {
        _isImagesAutoFilled.setValue(true);
    }

    int pos=-1;
    
    public int getReplacementPos(ArrayList<RepairStatusModel> repairStatusList) {
        executorService.execute(() -> {
            for (int i = 0; i < repairStatusList.size(); i++) {
                if (repairStatusList.get(i).getStatus_id().equalsIgnoreCase("81")) {
                    pos = i;
                    break;
                }
            }
        });
        

       return pos;
    }

    private final MutableLiveData<List<SendOtpDTO>> mSendOTPLiveData = new MutableLiveData<>();
    protected final LiveData<List<SendOtpDTO>> sendOTPLiveData = mSendOTPLiveData;


    void sendOtp(String jobNo, String mobile_no, String wtsApp_enable_flag) {
        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().sentOTPForWtsAppNumberVerify(jobNo,mobile_no,wtsApp_enable_flag).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<SendOtpDTO>> call, Response<List<SendOtpDTO>> response) {
                Log.d("TAG","tttt ="+response);
                setLoader(false);
                if(response.isSuccessful()){
                    mSendOTPLiveData.setValue(response.body());
                }
                else {
                    setError("SaveDetailsOnPayNotFound");
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<SendOtpDTO>> call, @NonNull Throwable t) {
                Log.d("TAG","tttt ="+t.getMessage());
                setLoader(false);
                setError("SaveDetailsOnPayNotFoundAPIFailed");
            }
        }));

    }

    private final MutableLiveData<List<WhatsAppNumberSaveResponse>> mWhatsAppSaveLiveData = new MutableLiveData<>();
    protected final LiveData<List<WhatsAppNumberSaveResponse>> whatsAppSaveLiveData = mWhatsAppSaveLiveData;

    public void saveWhatsAppNumber(String jobNo, String engId, String lan, String log, String address, String mobile_no, String wtsApp_enable_flag) {

        executorService.execute(() -> ApiClient.getApiCall().saveWhatsAppNumber(jobNo,engId,mobile_no,lan,log,address,wtsApp_enable_flag).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<WhatsAppNumberSaveResponse>> call, @NonNull Response<List<WhatsAppNumberSaveResponse>> response) {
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
            public void onFailure(@NonNull Call<List<WhatsAppNumberSaveResponse>> call, @NonNull Throwable t) {
                Log.d("TAG","tttt ="+t.getMessage());
                setLoader(false);
                setError("WhatsAppNumberSave Failed");
            }
        }));

    }



    public int productUseInIndex(ArrayList<String> productUsedInList, ComplaintMasterModel complaintMasterModel) {
        int pos=0;

        if(complaintMasterModel==null ||  productUsedInList==null ) return pos;
        if(complaintMasterModel.getProduct_used_in().isEmpty() || productUsedInList.isEmpty()) return pos;

        for(int i=0;i<productUsedInList.size();i++){
            if(productUsedInList.get(i).equalsIgnoreCase(complaintMasterModel.getProduct_used_in())){
                pos=i;
                break;
            }
        }

        return pos;
    }
    public int nonRecommendedIndex(List<NonRecommendedModel> nonRecommendedList, ComplaintMasterModel complaintMasterModel) {
        int pos=0;

        if(complaintMasterModel==null ||  nonRecommendedList==null ) return pos;
        if(complaintMasterModel.getNon_recommended().isEmpty() || nonRecommendedList.isEmpty()) return pos;

        for(int i=0;i<nonRecommendedList.size();i++){
            if(nonRecommendedList.get(i).getId().equalsIgnoreCase(complaintMasterModel.getNon_recommended())){
                pos=i;
                break;
            }
        }

        return pos;
    }

    public interface ReplacementPosCallback {
        void onResult(int position);
    }

    public void getReplacementPosAsync(ArrayList<RepairStatusModel> repairStatusList, ReplacementPosCallback callback) {
        executorService.execute(() -> {
            int pos = 0;
            for (int i = 0; i < repairStatusList.size(); i++) {
                if ("81".equalsIgnoreCase(repairStatusList.get(i).getStatus_id())) {
                    pos = i;
                    break;
                }
            }
            int finalPos = pos;
            // Return result on main thread if needed (optional)
            new Handler(Looper.getMainLooper()).post(() -> callback.onResult(finalPos));
        });
    }


}
