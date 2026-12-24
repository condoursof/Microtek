package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


import java.util.List;

public class SerialNoModelValidateModel  {

    @SerializedName("serial_no")
    @Expose
    private String serialNo;
    @SerializedName("warranty_status")
    @Expose
    private String warrantyStatus;
    @SerializedName("product")
    @Expose
    private String product;
    @SerializedName("model_name")
    @Expose
    private String modelName;
    @SerializedName("model_id")
    @Expose
    private String modelId;
    @SerializedName("mfd")
    @Expose
    private String mfd;
    @SerializedName("mfd_ex")
    @Expose
    private String mfdEx;
    @SerializedName("amc_expiry_date")
    @Expose
    private String amcExpiryDate;
    @SerializedName("amcid")
    @Expose
    private String amcid;
    @SerializedName("dop")
    @Expose
    private String dop;
    @SerializedName("gp")
    @Expose
    private String gp;
    @SerializedName("calulation_source")
    @Expose
    private String calulationSource;
    @SerializedName("status")
    @Expose
    private int status;
    @SerializedName("curl_json")
    @Expose
    private String curlJson;
    @SerializedName("warant_end_date")
    @Expose
    private String warantEndDate;
    @SerializedName("is_valid_sr")
    @Expose
    private String isValidSr;
    @SerializedName("install_date")
    @Expose
    private String installDate;
    @SerializedName("final_date_with_grace")
    @Expose
    private String finalDateWithGrace;
    @SerializedName("final_date")
    @Expose
    private String finalDate;
    @SerializedName("dop_wp")
    @Expose
    private String dopWp;
    @SerializedName("dop_pro_reg")
    @Expose
    private String dopProReg;
    @SerializedName("product_name")
    @Expose
    private String productName;
    @SerializedName("origin")
    @Expose
    private String origin;
    @SerializedName("primary_sale_date")
    @Expose
    private String primarySaleDate;
    @SerializedName("secondary_sale_date")
    @Expose
    private String secondarySaleDate;
    @SerializedName("tertiary_sale_date")
    @Expose
    private String tertiarySaleDate;
    private  Data data;
    private CurlJson curlJson1;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public CurlJson getCurlJson1() {
        return curlJson1;
    }

    public void setCurlJson1(CurlJson curlJson1) {
        this.curlJson1 = curlJson1;
    }
    /* public final static Creator<SerialNoModelValidateModel> CREATOR = new Creator<SerialNoModelValidateModel>() {


        public SerialNoModelValidateModel createFromParcel(android.os.Parcel in) {
            return new SerialNoModelValidateModel(in);
        }

        public SerialNoModelValidateModel[] newArray(int size) {
            return (new SerialNoModelValidateModel[size]);
        }

    }*/
            ;

   /* @SuppressWarnings({
            "unchecked"
    })
    protected SerialNoModelValidateModel(android.os.Parcel in) {
        this.serialNo = ((String) in.readValue((String.class.getClassLoader())));
        this.warrantyStatus = ((String) in.readValue((String.class.getClassLoader())));
        this.product = ((String) in.readValue((String.class.getClassLoader())));
        this.modelName = ((String) in.readValue((String.class.getClassLoader())));
        this.modelId = ((String) in.readValue((String.class.getClassLoader())));
        this.mfd = ((String) in.readValue((String.class.getClassLoader())));
        this.mfdEx = ((String) in.readValue((String.class.getClassLoader())));
        this.amcExpiryDate = ((String) in.readValue((String.class.getClassLoader())));
        this.amcid = ((String) in.readValue((String.class.getClassLoader())));
        this.dop = ((String) in.readValue((String.class.getClassLoader())));
        this.gp = ((String) in.readValue((String.class.getClassLoader())));
        this.calulationSource = ((String) in.readValue((String.class.getClassLoader())));
        this.status = ((int) in.readValue((int.class.getClassLoader())));
        this.curlJson = ((String) in.readValue((String.class.getClassLoader())));
        this.warantEndDate = ((String) in.readValue((String.class.getClassLoader())));
        this.isValidSr = ((String) in.readValue((String.class.getClassLoader())));
        this.installDate = ((String) in.readValue((String.class.getClassLoader())));
        this.finalDateWithGrace = ((String) in.readValue((String.class.getClassLoader())));
        this.finalDate = ((String) in.readValue((String.class.getClassLoader())));
        this.dopWp = ((String) in.readValue((String.class.getClassLoader())));
        this.dopProReg = ((String) in.readValue((String.class.getClassLoader())));
        this.productName = ((String) in.readValue((String.class.getClassLoader())));
        this.origin = ((String) in.readValue((String.class.getClassLoader())));
        this.primarySaleDate = ((String) in.readValue((String.class.getClassLoader())));
        this.secondarySaleDate = ((String) in.readValue((String.class.getClassLoader())));
        this.tertiarySaleDate = ((String) in.readValue((String.class.getClassLoader())));
    }*/

    public SerialNoModelValidateModel() {
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getWarrantyStatus() {
        return warrantyStatus;
    }

    public void setWarrantyStatus(String warrantyStatus) {
        this.warrantyStatus = warrantyStatus;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public String getMfd() {
        return mfd;
    }

    public void setMfd(String mfd) {
        this.mfd = mfd;
    }

    public String getMfdEx() {
        return mfdEx;
    }

    public void setMfdEx(String mfdEx) {
        this.mfdEx = mfdEx;
    }

    public String getAmcExpiryDate() {
        return amcExpiryDate;
    }

    public void setAmcExpiryDate(String amcExpiryDate) {
        this.amcExpiryDate = amcExpiryDate;
    }

    public String getAmcid() {
        return amcid;
    }

    public void setAmcid(String amcid) {
        this.amcid = amcid;
    }

    public String getDop() {
        return dop;
    }

    public void setDop(String dop) {
        this.dop = dop;
    }

    public String getGp() {
        return gp;
    }

    public void setGp(String gp) {
        this.gp = gp;
    }

    public String getCalulationSource() {
        return calulationSource==null?"":calulationSource;
    }

    public void setCalulationSource(String calulationSource) {
        this.calulationSource = calulationSource;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getCurlJson() {
        return curlJson==null?"":curlJson;
    }

    public void setCurlJson(String curlJson) {
        this.curlJson = curlJson;
    }

    public String getWarantEndDate() {
        return warantEndDate;
    }

    public void setWarantEndDate(String warantEndDate) {
        this.warantEndDate = warantEndDate;
    }

    public String getIsValidSr() {
        return isValidSr;
    }

    public void setIsValidSr(String isValidSr) {
        this.isValidSr = isValidSr;
    }

    public String getInstallDate() {
        return installDate;
    }

    public void setInstallDate(String installDate) {
        this.installDate = installDate;
    }

    public String getFinalDateWithGrace() {
        return finalDateWithGrace;
    }

    public void setFinalDateWithGrace(String finalDateWithGrace) {
        this.finalDateWithGrace = finalDateWithGrace;
    }

    public String getFinalDate() {
        return finalDate;
    }

    public void setFinalDate(String finalDate) {
        this.finalDate = finalDate;
    }

    public String getDopWp() {
        return dopWp;
    }

    public void setDopWp(String dopWp) {
        this.dopWp = dopWp;
    }

    public String getDopProReg() {
        return dopProReg;
    }

    public void setDopProReg(String dopProReg) {
        this.dopProReg = dopProReg;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getOrigin() {
        return origin == null ? "" :origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getPrimarySaleDate() {
        return primarySaleDate==null?"":primarySaleDate;
    }

    public void setPrimarySaleDate(String primarySaleDate) {
        this.primarySaleDate = primarySaleDate;
    }

    public String getSecondarySaleDate() {
        return secondarySaleDate;
    }

    public void setSecondarySaleDate(String secondarySaleDate) {
        this.secondarySaleDate = secondarySaleDate;
    }

    public String getTertiarySaleDate() {
        return tertiarySaleDate;
    }

    public void setTertiarySaleDate(String tertiarySaleDate) {
        this.tertiarySaleDate = tertiarySaleDate;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(SerialNoModelValidateModel.class.getName()).append('@').append(Integer.toHexString(System.identityHashCode(this))).append('[');
        sb.append("serialNo");
        sb.append('=');
        sb.append(((this.serialNo == null)?"<null>":this.serialNo));
        sb.append(',');
        sb.append("warrantyStatus");
        sb.append('=');
        sb.append(((this.warrantyStatus == null)?"<null>":this.warrantyStatus));
        sb.append(',');
        sb.append("product");
        sb.append('=');
        sb.append(((this.product == null)?"<null>":this.product));
        sb.append(',');
        sb.append("modelName");
        sb.append('=');
        sb.append(((this.modelName == null)?"<null>":this.modelName));
        sb.append(',');
        sb.append("modelId");
        sb.append('=');
        sb.append(((this.modelId == null)?"<null>":this.modelId));
        sb.append(',');
        sb.append("mfd");
        sb.append('=');
        sb.append(((this.mfd == null)?"<null>":this.mfd));
        sb.append(',');
        sb.append("mfdEx");
        sb.append('=');
        sb.append(((this.mfdEx == null)?"<null>":this.mfdEx));
        sb.append(',');
        sb.append("amcExpiryDate");
        sb.append('=');
        sb.append(((this.amcExpiryDate == null)?"<null>":this.amcExpiryDate));
        sb.append(',');
        sb.append("amcid");
        sb.append('=');
        sb.append(((this.amcid == null)?"<null>":this.amcid));
        sb.append(',');
        sb.append("dop");
        sb.append('=');
        sb.append(((this.dop == null)?"<null>":this.dop));
        sb.append(',');
        sb.append("gp");
        sb.append('=');
        sb.append(((this.gp == null)?"<null>":this.gp));
        sb.append(',');
        sb.append("calulationSource");
        sb.append('=');
        sb.append(((this.calulationSource == null)?"<null>":this.calulationSource));
        sb.append(',');
        sb.append("status");
        sb.append('=');
        sb.append(this.status);
        sb.append(',');
        sb.append("curlJson");
        sb.append('=');
        sb.append(((this.curlJson == null)?"<null>":this.curlJson));
        sb.append(',');
        sb.append("warantEndDate");
        sb.append('=');
        sb.append(((this.warantEndDate == null)?"<null>":this.warantEndDate));
        sb.append(',');
        sb.append("isValidSr");
        sb.append('=');
        sb.append(((this.isValidSr == null)?"<null>":this.isValidSr));
        sb.append(',');
        sb.append("installDate");
        sb.append('=');
        sb.append(((this.installDate == null)?"<null>":this.installDate));
        sb.append(',');
        sb.append("finalDateWithGrace");
        sb.append('=');
        sb.append(((this.finalDateWithGrace == null)?"<null>":this.finalDateWithGrace));
        sb.append(',');
        sb.append("finalDate");
        sb.append('=');
        sb.append(((this.finalDate == null)?"<null>":this.finalDate));
        sb.append(',');
        sb.append("dopWp");
        sb.append('=');
        sb.append(((this.dopWp == null)?"<null>":this.dopWp));
        sb.append(',');
        sb.append("dopProReg");
        sb.append('=');
        sb.append(((this.dopProReg == null)?"<null>":this.dopProReg));
        sb.append(',');
        sb.append("productName");
        sb.append('=');
        sb.append(((this.productName == null)?"<null>":this.productName));
        sb.append(',');
        sb.append("origin");
        sb.append('=');
        sb.append(((this.origin == null)?"<null>":this.origin));
        sb.append(',');
        sb.append("primarySaleDate");
        sb.append('=');
        sb.append(((this.primarySaleDate == null)?"<null>":this.primarySaleDate));
        sb.append(',');
        sb.append("secondarySaleDate");
        sb.append('=');
        sb.append(((this.secondarySaleDate == null)?"<null>":this.secondarySaleDate));
        sb.append(',');
        sb.append("tertiarySaleDate");
        sb.append('=');
        sb.append(((this.tertiarySaleDate == null)?"<null>":this.tertiarySaleDate));
        sb.append(',');
        if (sb.charAt((sb.length()- 1)) == ',') {
            sb.setCharAt((sb.length()- 1), ']');
        } else {
            sb.append(']');
        }
        return sb.toString();
    }

    public void writeToParcel(android.os.Parcel dest, int flags) {
        dest.writeValue(serialNo);
        dest.writeValue(warrantyStatus);
        dest.writeValue(product);
        dest.writeValue(modelName);
        dest.writeValue(modelId);
        dest.writeValue(mfd);
        dest.writeValue(mfdEx);
        dest.writeValue(amcExpiryDate);
        dest.writeValue(amcid);
        dest.writeValue(dop);
        dest.writeValue(gp);
        dest.writeValue(calulationSource);
        dest.writeValue(status);
        dest.writeValue(curlJson);
        dest.writeValue(warantEndDate);
        dest.writeValue(isValidSr);
        dest.writeValue(installDate);
        dest.writeValue(finalDateWithGrace);
        dest.writeValue(finalDate);
        dest.writeValue(dopWp);
        dest.writeValue(dopProReg);
        dest.writeValue(productName);
        dest.writeValue(origin);
        dest.writeValue(primarySaleDate);
        dest.writeValue(secondarySaleDate);
        dest.writeValue(tertiarySaleDate);
    }

    public int describeContents() {
        return 0;
    }

   public static class CurlJson {
        private  String status;
        private List<Data> data;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public List<Data> getData() {
            return data;
        }

        public void setData(List<Data> data) {
            this.data = data;
        }
    }
   public static class Data {
        private  String serial_number;
        private  String product_code;
        private  String product_description;
        private  String final_date;
        private  String manufacturing_date;
        private  String primary_sale_date;
        private  String secondary_sale_date;
        private  String tertiary_sale_date;
        private  String installation_date;
        private  String extended_warranty_date;
        private  String amc_date;
        private  String origin;
        private  String in_warranty;
        private  String coupon_code;
        private  String reserved1;
        private  String reserved2;
        private  String reserved3;
        private  String reserved4;
        private  String reserved5;
        private  String response_code;
        private  String response_status;
        private  String message;

        public String getSerial_number() {
            return serial_number;
        }

        public void setSerial_number(String serial_number) {
            this.serial_number = serial_number;
        }

        public String getProduct_code() {
            return product_code;
        }

        public void setProduct_code(String product_code) {
            this.product_code = product_code;
        }

        public String getProduct_description() {
            return product_description;
        }

        public void setProduct_description(String product_description) {
            this.product_description = product_description;
        }

        public String getFinal_date() {
            return final_date;
        }

        public void setFinal_date(String final_date) {
            this.final_date = final_date;
        }

        public String getManufacturing_date() {
            return manufacturing_date==null?"":manufacturing_date;
        }

        public void setManufacturing_date(String manufacturing_date) {
            this.manufacturing_date = manufacturing_date;
        }

        public String getPrimary_sale_date() {
            return primary_sale_date==null?"":primary_sale_date;
        }

        public void setPrimary_sale_date(String primary_sale_date) {
            this.primary_sale_date = primary_sale_date;
        }

        public String getSecondary_sale_date() {
            return secondary_sale_date==null?"":secondary_sale_date;
        }

        public void setSecondary_sale_date(String secondary_sale_date) {
            this.secondary_sale_date = secondary_sale_date;
        }

        public String getTertiary_sale_date() {
            return tertiary_sale_date==null?"":tertiary_sale_date;
        }

        public void setTertiary_sale_date(String tertiary_sale_date) {
            this.tertiary_sale_date = tertiary_sale_date;
        }

        public String getInstallation_date() {
            return installation_date;
        }

        public void setInstallation_date(String installation_date) {
            this.installation_date = installation_date;
        }

        public String getExtended_warranty_date() {
            return extended_warranty_date;
        }

        public void setExtended_warranty_date(String extended_warranty_date) {
            this.extended_warranty_date = extended_warranty_date;
        }

        public String getAmc_date() {
            return amc_date;
        }

        public void setAmc_date(String amc_date) {
            this.amc_date = amc_date;
        }

        public String getOrigin() {
            return origin==null?"":origin;
        }

        public void setOrigin(String origin) {
            this.origin = origin;
        }

        public String getIn_warranty() {
            return in_warranty;
        }

        public void setIn_warranty(String in_warranty) {
            this.in_warranty = in_warranty;
        }

        public String getCoupon_code() {
            return coupon_code;
        }

        public void setCoupon_code(String coupon_code) {
            this.coupon_code = coupon_code;
        }

        public String getReserved1() {
            return reserved1;
        }

        public void setReserved1(String reserved1) {
            this.reserved1 = reserved1;
        }

        public String getReserved2() {
            return reserved2;
        }

        public void setReserved2(String reserved2) {
            this.reserved2 = reserved2;
        }

        public String getReserved3() {
            return reserved3;
        }

        public void setReserved3(String reserved3) {
            this.reserved3 = reserved3;
        }

        public String getReserved4() {
            return reserved4;
        }

        public void setReserved4(String reserved4) {
            this.reserved4 = reserved4;
        }

        public String getReserved5() {
            return reserved5;
        }

        public void setReserved5(String reserved5) {
            this.reserved5 = reserved5;
        }

        public String getResponse_code() {
            return response_code;
        }

        public void setResponse_code(String response_code) {
            this.response_code = response_code;
        }

        public String getResponse_status() {
            return response_status;
        }

        public void setResponse_status(String response_status) {
            this.response_status = response_status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

}
