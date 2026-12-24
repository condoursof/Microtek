package com.csplmrepair.microtek.ui.service.complaints.pending.lithium;

import static android.view.View.VISIBLE;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.CARD_CHARGES_PER;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;
import static com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt.validateAmount;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.csplmrepair.microtek.data.model.AgingModel;
import com.csplmrepair.microtek.data.model.BankNameModel;
import com.csplmrepair.microtek.data.model.BillPartnerTypeModel;
import com.csplmrepair.microtek.data.model.BillToMobileResponse;
import com.csplmrepair.microtek.data.model.BomPartQtyModel;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.data.model.ComplaintMasterModelLithium;
import com.csplmrepair.microtek.data.model.DummySerialModel;
import com.csplmrepair.microtek.data.model.EngStockDTO;
import com.csplmrepair.microtek.data.model.FaultyResult;
import com.csplmrepair.microtek.data.model.GstDTO;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.InventorStockModel;
import com.csplmrepair.microtek.data.model.LithiumIssueModel;
import com.csplmrepair.microtek.data.model.PartQuotationModel;
import com.csplmrepair.microtek.data.model.PartnerDetailsModel;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.PaymentItem;
import com.csplmrepair.microtek.data.model.PaymentModel;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.data.model.PhysicalConditionModel;
import com.csplmrepair.microtek.data.model.ReceiveCustomerFaultyModel;
import com.csplmrepair.microtek.data.model.SaveComplaintResponse;
import com.csplmrepair.microtek.data.model.SendOtpDTO;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.data.model.ServerDateAndTimeModel;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.data.model.WhatsAppNumberSaveResponse;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.domain.usecase.PendingInvtUseCase;
import com.csplmrepair.microtek.ui.base.BaseViewModel;
import com.csplmrepair.microtek.ui.server.ServerNameKt;
import com.csplmrepair.microtek.ui.utils.ChildType;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.Utilss;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGName;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGUtils;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.EncodeFile;
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LithiumEditViewModel extends BaseViewModel {

    private final PendingInvtUseCase useCase;
    private boolean isOnlinePaymentDone = false;
    protected boolean isAlreadyAddedCardCharges = false;
    protected double totalAmtPartServiceOnly = 0.00;

    public LithiumEditViewModel(PendingInvtUseCase useCase){
        this.useCase = useCase;
    }

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final ExecutorService executor = Executors.newFixedThreadPool(10);


    protected Map<String, String> partCache = new ConcurrentHashMap<>();
    protected List<FaultyResult> receivedCustomerFaultyMap = new ArrayList<>();
    protected final Set<String> partCodeEngInventory = new HashSet<>();
    protected List<EngStockDTO> engStock = new ArrayList<>();
    private final ArrayList<ComplaintMasterModelLithium.SerialDetails> _complaintSerialDetailsList =new ArrayList<>();


    private final MutableLiveData<List<BomPartQtyModel>> _bomPartQtyLiveData = new MutableLiveData<>();
    protected final LiveData<List<BomPartQtyModel>> bomPartQtyLiveData = _bomPartQtyLiveData;
    private final MutableLiveData<SerialNoModelValidateModel> _serialNoModelValidateModel = new MutableLiveData<>();
    protected final LiveData<SerialNoModelValidateModel> serialNoModelValidateModel = _serialNoModelValidateModel;
    private final MutableLiveData<List<AgingModel>> _CheckUnderAgingComplaintCallLiveData = new MutableLiveData<>();
    protected final LiveData<List<AgingModel>> CheckUnderAgingComplaintCallLiveData = _CheckUnderAgingComplaintCallLiveData;
    private final MutableLiveData<List<PaymentModel>> _imageJsonLiveData = new MutableLiveData<>();
    private final LiveData<List<PaymentModel>> imageJsonLiveData = _imageJsonLiveData;


    private final MutableLiveData<List<PhysicalConditionModel>> _physicalConditionLiveData = new MutableLiveData<>();
    final LiveData<List<PhysicalConditionModel>> physicalConditionLiveData = _physicalConditionLiveData;
    private final MutableLiveData<List<PartQuotationModel>> _quotationLiveData = new MutableLiveData<>();
    protected final LiveData<List<PartQuotationModel>> quotationLiveData = _quotationLiveData;
    private final MutableLiveData<List<PartnerTypeModel>> _partnerTypeLiveData = new MutableLiveData<>();
    protected final LiveData<List<PartnerTypeModel>> partnerTypeLiveData = _partnerTypeLiveData;
    private final MutableLiveData<List<PaymentStatusDetailModel>> mPaymentStatusLiveData = new MutableLiveData<>();
    public final LiveData<List<PaymentStatusDetailModel>> paymentStatusLiveData = mPaymentStatusLiveData;
    private final MutableLiveData<List<PaymentItem>> mPaymentItemLiveData = new MutableLiveData<>();
    protected final LiveData<List<PaymentItem>> paymentItemLiveData = mPaymentItemLiveData;
    private final MutableLiveData<List<BankNameModel>> _bankNameLiveData = new MutableLiveData<>();
    protected LiveData<List<BankNameModel>> bankNameLiveData = _bankNameLiveData;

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


    protected void uploadImage(String saveArrayString) {
        setLoader(true);
        ApiClient.getApiCall().getPaymentImageUploadCall(saveArrayString).enqueue(new Callback<List<PaymentModel>>() {
            @Override
            public void onResponse(Call<List<PaymentModel>> call, Response<List<PaymentModel>> response) {
                if (response.isSuccessful() && !response.body().isEmpty()) {
                    _imageJsonLiveData.setValue(response.body());
                } else {
                    setMessage("Upload Image: Response unSuccessful or Empty");
                }
            }

            @Override
            public void onFailure(Call<List<PaymentModel>> call, Throwable t) {
                setLoader(false);
                setError("Upload Image Failed:" + t.getMessage());
            }
        });
    }


    protected void setBomPartQty(String modelId, String partCode) {

        executorService.execute(() ->
                ApiClient.getApiCall().getBomPartQty(modelId,partCode).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<BomPartQtyModel>> call, Response<List<BomPartQtyModel>> response) {
                if (response.isSuccessful()) {
                        _bomPartQtyLiveData.setValue(response.body());
                } else {
                        setMessage("Response is UnSuccessful, Please try again");
                }
            }
            @Override
            public void onFailure(Call<List<BomPartQtyModel>> call, Throwable t) {
                setMessage("BOM Part Qty Response is Failed " + t.getMessage());
            }
        }));
    }
    protected void bomAllPartQty(String modelId, Set<String> uniqueCodes) {

        partCache.clear();

        List<Future<?>> futures = new ArrayList<>();

        for (String partCode : uniqueCodes) {

            Future<?> future = executor.submit(() -> {
                try {
                    Response<List<BomPartQtyModel>> response = ApiClient.getApiCall().getBomPartQty(modelId,partCode).execute();
                    if (response.isSuccessful() && response.body() != null) {
                        partCache.put(partCode,response.body().get(0).getReqQty());
                    }
                } catch (IOException e) {
                   setMessage("All Part Code Catch Exception:"+e.getMessage());
                }
            });

            futures.add(future);

        }

        for (Future<?> future : futures) {
            try {
                future.get(); // blocks until complete

            } catch (Exception e) {
                Log.e(Constant.MICROTEK_ERROR,"Catch Exception:"+e.getMessage());
            }
        }

        for (Future<?> future : futures) {
            try {
                future.get(); // blocks until complete

            } catch (Exception e) {
                Log.e(Constant.MICROTEK_ERROR,"Catch Exception:"+e.getMessage());
            }
        }

        Log.e(Constant.MICROTEK_DATA,"Required Qty: "+partCache);

    }
    protected void createEncodedString(Context context, CGName fileName, Uri uri) {
        executorService.execute(() -> {
            File file =null;
            switch (fileName) {

                case TRANSACTION:

                    if (DataSingleton.getInstance().fileMap.get(fileName)==null) {
                        file = CGUtils.Companion.convertContentUriToFile(context, uri, CGUtils.Companion.appFileName(fileName));
                        if (file != null) {
                            if (file.exists()) DataSingleton.getInstance().fileMap.put(fileName,file);
                        }
                    } else {
                        if(DataSingleton.getInstance().fileMap.get(fileName).exists()){
                            file = DataSingleton.getInstance().fileMap.get(CGName.TRANSACTION);
                        }
                    }

                    if (file == null) return;



                    if (file.exists()) {
                        String encoded = EncodeFile.Companion.ins().encodedString(file.getAbsolutePath());
                        DataSingleton.getInstance().encodedMap.put(fileName,encoded);

                     //   Log.e("Encoded", "Transaction Encoded =" + DataSingleton.getInstance().encodedMap);

                    }

                    break;

                case CHEQUE:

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

                        //Log.e("Encoded", " WTY CARD Encoded =" + !encoded.isEmpty());
                    }

                    break;

            }

       });
    }
    protected void getModelValidation(String serial){

        executorService.execute(() -> ApiClient.getApiCall().getSerialNoModelValidation(serial).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<SerialNoModelValidateModel>> call, Response<List<SerialNoModelValidateModel>> response) {

                if (response != null) {
                    if (response.isSuccessful() && response.body()!=null &&  !response.body().isEmpty()) {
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
    protected void checkUnderAgingComplaintCall(String product_id, String calulation_source, String new_dop, String service_location, String primary_sale_date) {
        executorService.execute(() -> {
            ApiClient.getApiCall().getCheckUnderAgingComplaintCall(Utilss.quote(product_id),Utilss.quote(calulation_source),Utilss.quote(new_dop),Utilss.quote(service_location),Utilss.quote(primary_sale_date)).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<AgingModel>> call, Response<List<AgingModel>> response) {

                    if (response.isSuccessful() &&  !response.body().isEmpty() ) {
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
    protected void getPhysicalCondition() {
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
    protected void getPartnerType(String pincode) {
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
    protected void getQuotation(String quotNo) {

        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().getQuotation(quotNo).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<PartQuotationModel>> call, Response<List<PartQuotationModel>> response) {
                 setLoader(false);
                 if(response.isSuccessful()){
                     _quotationLiveData.setValue(response.body());
                 }
                 else {
                     setError("Quotation API Failed: Response is not successful");
                 }
            }
            @Override
            public void onFailure(Call<List<PartQuotationModel>> call, Throwable t) {
               setLoader(false);
               setError("Quotation API Failed: "+t.getMessage());
            }
        }));

    }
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

    protected boolean validateData(ValidationResult result ) {

        if (result instanceof ValidationResult.Invalid) {
            setError(((ValidationResult.Invalid) result).getMessage());
            return false;
        }

        return true;
    }
    protected boolean isPaymentBuild() {
        return isPaymentVersion();
    }
    protected void savePartAtTimeOfPay(String jobNo) {
        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().getPaymentItemList(jobNo).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<PaymentItem>> call, Response<List<PaymentItem>> response) {
                Log.d("TAG","tttt ="+response);
                setLoader(false);
                if(response.isSuccessful()){
                    mPaymentItemLiveData.setValue(response.body());
                }
                else {
                    setError("SaveDetailsOnPayNotFound");
                }
            }
            @Override
            public void onFailure(Call<List<PaymentItem>> call, Throwable t) {
                Log.d("TAG","tttt ="+t.getMessage());
                setLoader(false);
                setError("SaveDetailsOnPayNotFoundAPIFailed");
            }
        }));
    }
    protected void getBankNameList() {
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
    protected void getReceivedCusFaultyList(String partCode,int index) {
        setLoader(true);

        executorService.execute(() -> {

            List<ReceiveCustomerFaultyModel> list = useCase.getReceiveCustomerFaulty(partCode);

            receivedCustomerFaultyMap.add(new FaultyResult(partCode, index, list));


            setLoader(false);
        });
    }
    protected String getParCodeIfAvailable(List<Stock> list, int selectedItemPosition) {
        if(list==null || selectedItemPosition <=0) return "";
        if(list.isEmpty() ) return "";
        return list.get(selectedItemPosition).getPartcode();
    }
    protected void setOnlinePaymentDone(boolean done){
        isOnlinePaymentDone = done;
    }
    protected boolean getOnlinePaymentDone(){
        return isOnlinePaymentDone;
    }


    protected boolean isVisible(View view){
        return view.getVisibility() == VISIBLE;
    }
    protected boolean isBasicRequirementFullFill(boolean isContainerVisibility,String serialNo) {
        return  isContainerVisibility && serialNo!=null && !serialNo.isEmpty() && serialNo.length() >=10;
    }


    protected void getEngWiseInventoryStock(String engId) {
        setLoader(true);
        executorService.execute(() -> {
            List<InventorStockModel> result = useCase.getEngWiseInventoryStock(engId);
            setLoader(false);
            if(result.isEmpty()){
                setError("Eng Wise Inventory Stock API List is Empty");
            }
            else if(result.get(0)!=null && result.get(0).getPartname() != null && !Objects.requireNonNull(result.get(0).getPartname()).startsWith("Failed:")){

                for (InventorStockModel model :result) {
                    partCodeEngInventory.add(model.getPartcode());
                }

            }else{
                setError(result.get(0).getPartname());
            }
        });

    }

    final Map<String,Boolean> engSerialUsedInPart = new HashMap<>();
    protected void getEngStock(String engId)  {

        setLoader(true);
        engStock.clear();
        engSerialUsedInPart.clear();

        executorService.execute(() -> {

            List<EngStockDTO> result = useCase.getEngStock(engId);
            setLoader(false);

            if (!result.isEmpty() && result.get(0).getPartname().startsWith("Failed:")) {
                setError(result.get(0).getPartname());
                return;
            }

            for (EngStockDTO stock : result) {
                if (stock.getSerialDetail() != null) {
                    for (EngStockDTO.SerialDetail detail : stock.getSerialDetail()) {
                        engSerialUsedInPart.put(detail.getImei1(), false);
                    }
                }
            }

            engStock.addAll(result);

        });

    }
    protected boolean isPartSerialFoundInInventory(String partcode,String serialNo) { return containsPartAndSerial(partcode, serialNo); }
    private boolean containsPartAndSerial( String partCode,  String serial) {

        if (engStock == null || partCode == null || serial == null) {
            return false;
        }

        for(EngStockDTO model : engStock) {
            if (partCode.equals(model.getPartcode()) && model.getSerialDetail() != null) {
                for (EngStockDTO.SerialDetail serialDetail : model.getSerialDetail()) {
                    if (serial.equalsIgnoreCase(serialDetail.getImei1())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    protected Map<String,String> oldSerialTrioPartCodeMap = null;

    protected void setComplaintSerialDetails(List<ComplaintMasterModelLithium.SerialDetails> list) {
         oldSerialTrioPartCodeMap = new HashMap<>();
        _complaintSerialDetailsList.addAll(list);
        for(ComplaintMasterModelLithium.SerialDetails model:_complaintSerialDetailsList){
            oldSerialTrioPartCodeMap.put(model.getImei1(),model.getPart());
        }
    }
    protected List<ComplaintMasterModelLithium.SerialDetails> getTrioDetails() {
        if(_complaintSerialDetailsList==null) return new ArrayList<>();
        return _complaintSerialDetailsList;
    }


    protected String isTrioDetailsContainsSerial(String serialNo) {
        if(serialNo==null) return "";
        if(serialNo.isEmpty()) return "";
        for(ComplaintMasterModelLithium.SerialDetails model : getTrioDetails()){
            if(serialNo.equalsIgnoreCase(model.getImei1())){
                return model.getPart();
            }
        }
        return "";
    }

    protected String isTrioDetailsContainsSerial(String partCode, String serialNo) {
        if(serialNo==null) return "";
        if(serialNo.isEmpty()) return "";
        for(ComplaintMasterModelLithium.SerialDetails model : getTrioDetails()){
            if(serialNo.equalsIgnoreCase(model.getImei1()) && (partCode == null || partCode.equalsIgnoreCase(model.getPart()))){
                return model.getPart();
            }
        }
        return "";
    }

    public boolean updateOldSerialScanFlag(String scanFlag) {
        return  "Y".equalsIgnoreCase(scanFlag);
    }
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
        executorService.shutdown();
    }


    public boolean isWMSBuild() {
        return ServerNameKt.isWMSBuild();
    }


    protected boolean is2PercentAddedOnTotalAmt= false;
    protected double  percentValue = 0.00;
    protected double  DEFAULT_DOUBLE = 0.00;

    protected double addCardCharges(String totalAmount) {

        if(validateData(validateAmount(totalAmount))){

            isAlreadyAddedCardCharges = true;

            double total = Double.parseDouble(totalAmount);



            if(total<=0) return 0.00;

            is2PercentAddedOnTotalAmt = true;
            percentValue = (total * CARD_CHARGES_PER);

            return  total + percentValue;

        }

        percentValue = 0.00;
        return 0.00;

    }

    protected double addCashInHand(String totalAmount, String cashInHandCharges) {

        if(validateData(validateAmount(totalAmount)) && validateData(validateAmount(cashInHandCharges))){
            return  Double.parseDouble(totalAmount) + Double.parseDouble(cashInHandCharges);
        }

        return 0.00;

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
            public void onFailure(Call<List<SendOtpDTO>> call, Throwable t) {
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

    private final MutableLiveData<List<SaveComplaintResponse>> mSaveProductLiveData = new MutableLiveData<>();
    protected final LiveData<List<SaveComplaintResponse>> saveProductLiveData = mSaveProductLiveData;

    protected void saveComplaintProduct(String body) {

        setLoader(true);

        ApiClient.getApiCall()
                .saveProductComplaintLith(body)
                .enqueue(new Callback<List<SaveComplaintResponse>>() {
                    @Override
                    public void onResponse(Call<List<SaveComplaintResponse>> call,
                                           Response<List<SaveComplaintResponse>> response) {

                        setLoader(false);

                        if (response.isSuccessful() && response.body() != null) {
                            mSaveProductLiveData.setValue(response.body());
                        } else {
                            setError("Save API Failed");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<SaveComplaintResponse>> call,
                                          Throwable t) {

                        setLoader(false);
                        setError(t.getMessage());
                    }
                });
    }


    private final MutableLiveData<List<SaveComplaintResponse>> mSaveRepairLiveData = new MutableLiveData<>();
    protected final LiveData<List<SaveComplaintResponse>> saveRepairLiveData = mSaveRepairLiveData;

    protected void saveComplaintRepair(String body) {

        setLoader(true);

        ApiClient.getApiCall()
                .saveRepairComplaintLith(body)
                .enqueue(new Callback<List<SaveComplaintResponse>>() {
                    @Override
                    public void onResponse(Call<List<SaveComplaintResponse>> call,
                                           Response<List<SaveComplaintResponse>> response) {

                        setLoader(false);

                        if (response.isSuccessful() && response.body() != null) {
                            mSaveRepairLiveData.setValue(response.body());
                        } else {
                            setError("Save API Failed");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<SaveComplaintResponse>> call,
                                          Throwable t) {

                        setLoader(false);
                        setError(t.getMessage());
                    }
                });
    }

    private final MutableLiveData<List<BillPartnerTypeModel>> _billpartnerTypeLiveData = new MutableLiveData<>();
    protected final LiveData<List<BillPartnerTypeModel>> billpartnerTypeLiveData = _billpartnerTypeLiveData;
    protected void getBillPartnerType(String state) {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getBillPartnerTypeCall(state).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<BillPartnerTypeModel>> call, Response<List<BillPartnerTypeModel>> response) {
                setLoader(false);
                if (response != null) {
                    if(response.isSuccessful()){
                        _billpartnerTypeLiveData.setValue(response.body());
                    }
                    else {
                        setMessage("Repose is not successful");
                    }
                } else {
                    setMessage("Repose null");
                }
            }

            @Override
            public void onFailure(Call<List<BillPartnerTypeModel>> call, Throwable t) {
                setLoader(false);
            }
        }));

    }

    private final MutableLiveData<List<PartnerDetailsModel>> _partnerDetailLiveData = new MutableLiveData<>();
    protected final LiveData<List<PartnerDetailsModel>> partnerDetailLiveData = _partnerDetailLiveData;

    protected void getPartnerDetail(String userid) {
        setLoader(true);

        ApiClient.getApiCall().getPartnerDetail(userid)
                .enqueue(new Callback<List<PartnerDetailsModel>>() {
                    @Override
                    public void onResponse(Call<List<PartnerDetailsModel>> call,
                                           Response<List<PartnerDetailsModel>> response) {
                        setLoader(false);

                        if (response.isSuccessful() && response.body() != null) {
                            _partnerDetailLiveData.postValue(response.body());
                        } else {
                            setMessage("Response is not successful");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<PartnerDetailsModel>> call, Throwable t) {
                        setLoader(false);
                        setMessage(t.getLocalizedMessage());
                    }
                });
    }

    private final MutableLiveData<GstDTO> mBillGstLiveData = new MutableLiveData<>();
    protected final LiveData<GstDTO> billgstLiveData = mBillGstLiveData;
    void validateBillGST(String gstNo ){
        setLoader(true);
        executor.execute(() -> {
            GstDTO result = useCase.validateGST(gstNo);
            if(result!=null && result.getMsgg()!=null){
                setLoader(false);
                if(result.getMsgg().startsWith("GSTFailed") || result.getMsgg().startsWith("GSTException:")){
                    setError(result.getMsgg());
                }else{
                    mBillGstLiveData.postValue(result);
                }
            }else{
                setLoader(false);
                setError("GSTFailed :Result is not found");
            }
        });

    }

    private final MutableLiveData<List<BillToMobileResponse>> _billPhoneLiveData = new MutableLiveData<>();
    protected final LiveData<List<BillToMobileResponse>> billPhoneLiveData = _billPhoneLiveData;

    protected void validateBillPhone(String mobile) {
        setLoader(true);

        ApiClient.getApiCall().validateBillPhone(mobile)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<List<BillToMobileResponse>> call,
                                           Response<List<BillToMobileResponse>> response) {
                        setLoader(false);

                        if (response.isSuccessful() && response.body() != null) {
                            _billPhoneLiveData.postValue(response.body());
                        } else {
                            setMessage("Response is not successful");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<BillToMobileResponse>> call, Throwable t) {
                        setLoader(false);
                        setMessage(t.getLocalizedMessage());
                    }
                });
    }

    private final MutableLiveData<List<LithiumIssueModel>> _internalConditionLiveData = new MutableLiveData<>();
    final LiveData<List<LithiumIssueModel>> internalConditionLiveData = _internalConditionLiveData;

    protected void getInternalCondition() {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getInternalConditionCall().enqueue(new Callback<List<LithiumIssueModel>>() {
            @Override
            public void onResponse(Call<List<LithiumIssueModel>> call, Response<List<LithiumIssueModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _internalConditionLiveData.setValue(response.body());
                    } else {
                        setError("Something went wrong: response is not successful");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<LithiumIssueModel>> call, Throwable throwable) {
                setLoader(false);
                setError("Physical Condition API Failed:"+throwable.getMessage());

            }
        }));

    }

    private final MutableLiveData<List<LithiumIssueModel>> _cellConditionLiveData = new MutableLiveData<>();
    final LiveData<List<LithiumIssueModel>> cellConditionLiveData = _cellConditionLiveData;
    protected void getCellCondition() {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getCellConditionCall().enqueue(new Callback<List<LithiumIssueModel>>() {
            @Override
            public void onResponse(Call<List<LithiumIssueModel>> call, Response<List<LithiumIssueModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _cellConditionLiveData.setValue(response.body());
                    } else {
                        setError("Something went wrong: response is not successful");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<LithiumIssueModel>> call, Throwable throwable) {
                setLoader(false);
                setError("Physical Condition API Failed:"+throwable.getMessage());

            }
        }));

    }

    private final MutableLiveData<List<LithiumIssueModel>> _bmsConditionLiveData = new MutableLiveData<>();
    final LiveData<List<LithiumIssueModel>> bmsConditionLiveData = _bmsConditionLiveData;
    protected void getBMSCondition() {
        setLoader(true);
        executorService.execute(() -> ApiClient.getApiCall().getBMSConditionCall().enqueue(new Callback<List<LithiumIssueModel>>() {
            @Override
            public void onResponse(Call<List<LithiumIssueModel>> call, Response<List<LithiumIssueModel>> response) {
                setLoader(false);
                if (response != null) {
                    if (response.isSuccessful()) {
                        _bmsConditionLiveData.setValue(response.body());
                    } else {
                        setError("Something went wrong: response is not successful");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<LithiumIssueModel>> call, Throwable throwable) {
                setLoader(false);
                setError("Physical Condition API Failed:"+throwable.getMessage());

            }
        }));

    }

    private final MutableLiveData<ServerDateAndTimeModel> _serverDateAndTime = new MutableLiveData<>();
    private final LiveData<ServerDateAndTimeModel> serverDateAndTime = _serverDateAndTime;
    public LiveData<ServerDateAndTimeModel> getServerDateAndTimeLiveData() { return serverDateAndTime; }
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

    protected  boolean isChargerInstalled(ComplaintMasterModelLithium masterModel){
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


    private final ExecutorService executor2 =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private final AtomicInteger pendingRequests =
            new AtomicInteger(0);

    private final MutableLiveData<DummySerialModel>
            mDummySerialNumber = new MutableLiveData<>();

    protected final LiveData<DummySerialModel>
            dummySerialNumberLiveData = mDummySerialNumber;


    protected void getDummySerialNumber(
            String job,
            String partcode,
            int childPos,
            ChildType childType) {

        pendingRequests.incrementAndGet();


        setLoader(true);

        executor2.execute(() -> ApiClient.getApiCall().getDummySerialNumber(job, partcode).enqueue(new Callback<DummySerialModel>() {
            @Override
            public void onResponse(@NonNull Call<DummySerialModel> call, @NonNull Response<DummySerialModel> response) {
                if (response.isSuccessful()
                        && response.body() != null
                ) {

                    DummySerialModel model =
                            response.body();

                    model.setChildPos(childPos);
                    model.setChildType(childType);

                    // Deliver each result individually on the main thread.
                    mainHandler.post(() ->
                            mDummySerialNumber.setValue(model)
                    );

                } else {
                    String message;

                    if (!response.isSuccessful()) {
                        message = "Response is not successful. Code: "
                                + response.code();
                    } else if (response.body() == null) {
                        message = "Empty response from server";
                    } else {
                        message = "No dummy serial number received";
                    }


                    mainHandler.post(() -> setMessage(message));
                }
            }

            @Override
            public void onFailure(@NonNull Call<DummySerialModel> call, @NonNull Throwable throwable) {
                String errorMessage =
                        "Dummy Serial Number API Failed: "
                                + (throwable.getMessage() != null
                                ? throwable.getMessage()
                                : "Unknown error");


                mainHandler.post(() -> setError(errorMessage));
            }
        }));


    }

    private final MutableLiveData<List<PaymentStatusDetailModel>> mSaveValidationLiveData = new MutableLiveData<>();
    public final LiveData<List<PaymentStatusDetailModel>> saveValidationLiveData = mSaveValidationLiveData;

    public void saveValidation(String jobNo) {

        setLoader(true);

        executorService.execute(() -> ApiClient.getApiCall().getPaymentStatus(jobNo).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<PaymentStatusDetailModel>> call, @NonNull Response<List<PaymentStatusDetailModel>> response) {
                setLoader(false);
                if(response.isSuccessful()){
                    mSaveValidationLiveData.setValue(response.body());
                }
                else {
                    setError("PaymentStatusFailed");
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<PaymentStatusDetailModel>> call, @NonNull Throwable t) {
                setLoader(false);
                setError("PaymentStatusFailed");
            }
        }));

    }

}




