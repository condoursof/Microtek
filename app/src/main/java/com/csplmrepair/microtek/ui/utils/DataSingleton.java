package com.csplmrepair.microtek.ui.utils;

import static com.csplmrepair.microtek.ui.utils.DataSync.Shrinkmethod;

import android.graphics.Bitmap;
import android.util.Base64;
import com.csplmrepair.microtek.data.model.BatteryPreviewModel;
import com.csplmrepair.microtek.data.model.ChargingModel;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGName;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataSingleton {
    private static DataSingleton instance;
    private JSONArray jsonArray;
    private BatteryPreviewModel batteryPreviewModel;
    private JSONArray complaintSaveJson;
    private ChargingModel chargingModel;
    private SerialNoModelValidateModel.Data dataList;
    private SerialNoModelValidateModel serialNoModelValidateModel;
    private String calulation_source;
    private String encode_wty_image;
    private String encode_inv_image;
    private String encode_charger_image;
    private String encode_ocv_image;
    public Map<CGName, File> fileMap = new HashMap<>();
    public Map<CGName,String> filePathMap = new HashMap<>();
    public Map<CGName, String> encodedMap = new HashMap<>();


    private final ExecutorService executorService= Executors.newSingleThreadExecutor();

    private String imgJsonArray, savejsonArray,serialJson,paymentJson;

    public String getSerialJson() {
        return serialJson;
    }

    public void setSerialJson(String serialJson) {
        this.serialJson = serialJson;
    }

    public String getPaymentJson() {
        return paymentJson;
    }

    public void setPaymentJson(String paymentJson) {
        this.paymentJson = paymentJson;
    }

    public String getImgJsonArray() {
        return imgJsonArray;
    }

    public void setImgJsonArray(String imgJsonArray) {
        this.imgJsonArray = imgJsonArray;
    }

    public String getSavejsonArray() {
        return savejsonArray;
    }

    public void setSavejsonArray(String savejsonArray) {
        this.savejsonArray = savejsonArray;
    }

    private DataSingleton() {
    }

    public static synchronized DataSingleton getInstance() {
        if (instance == null) {
            instance = new DataSingleton();
        }
        return instance;
    }


    public void setJsonArray(JSONArray jsonArray) {
        this.jsonArray = jsonArray;
    }

    public JSONArray getJsonArray() {
        return jsonArray;
    }

    public String getCalulation_source() {
        return calulation_source==null?"":calulation_source;
    }

    public void setCalulation_source(String calulation_source) {
        this.calulation_source = calulation_source;
    }




    public BatteryPreviewModel getBatteryPreviewModel() {
        return batteryPreviewModel;
    }

    public void setBatteryPreviewModel(BatteryPreviewModel batteryPreviewModel) {
        this.batteryPreviewModel = batteryPreviewModel;
    }

    public JSONArray getComplaintSaveJson() {
        return complaintSaveJson;
    }

    public void setComplaintSaveJson(JSONArray complaintSaveJson) {
        this.complaintSaveJson = complaintSaveJson;
    }

    public  void destoryInstance(){
        instance =null;
    }

    public static void setInstance(DataSingleton instance) {
        DataSingleton.instance = instance;
    }

    public ChargingModel getChargingModel() {
        return chargingModel;
    }

    public void setChargingModel(ChargingModel chargingModel) {
        this.chargingModel = chargingModel;
    }

    public SerialNoModelValidateModel.Data getDataList() {
        return dataList==null?new SerialNoModelValidateModel.Data():dataList;
    }

    public void setDataList(SerialNoModelValidateModel.Data dataList) {
        this.dataList = dataList;
    }

    public void convertWtyImages(String path){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                encode_wty_image  = encodeImageBase64(path);
            }
        });
    }
    public void convertInvImages(String path){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                encode_inv_image  = encodeImageBase64(path);
            }
        });
    }

    public  void convertChargerImages(String path){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                encode_charger_image  = encodeImageBase64(path);
            }
        });
    }
    public  void convertOcvImages(String path){
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                encode_ocv_image  = encodeImageBase64(path);
            }
        });
    }

    public String getConvetedWtyImages() {
        return encode_wty_image;
    }

    public String getConvetedInvImages() {
        return encode_inv_image;
    }

    public String getConvetedChargerImages() {
        return encode_charger_image;
    }

    public String getConvetedOcvImages() {
        return encode_ocv_image;
    }

    private String encodeImageBase64(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");


            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                 Base64.encodeToString(byte_arr, 0);

            }

        }

        return "";
    }
}
