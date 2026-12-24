package com.csplmrepair.microtek.ui.service.complaints.pending.inverter;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import android.widget.LinearLayout;
import android.widget.TextView;


import com.csplmrepair.microtek.data.model.ComplaintMasterModel;


public class ServiceChargeHelper {

    private String getServiceChargeAmount(boolean under30Day,
                                          String wtyStatus,
                                          String wtyVoid,
                                          String solutionGiven,
                                          String amcCollected,
                                          ComplaintMasterModel complaintMasterModel
    ) {

        if(solutionGiven.equalsIgnoreCase("OTHER MAKE")){
            return getServiceCharge(complaintMasterModel);
        }
        else if(zeroServiceChargeValidation(under30Day,
                (wtyStatus.equalsIgnoreCase("IN") && wtyVoid.equalsIgnoreCase("YES")),
                 solutionGiven.equalsIgnoreCase("FOUND OK"))){
            return "0.00";
        }else if(amcCollected.equalsIgnoreCase("YES")){
            double con = Double.parseDouble(getServiceCharge(complaintMasterModel)) / 2;
            return String.format("%s", con);
        }
        else{
            return getServiceCharge(complaintMasterModel);
        }
    }


    private  boolean zeroServiceChargeValidation(boolean serviceUnder30Day, boolean wtyInVoidYes, boolean selectedSolutionGiven) {
        return wtyInVoidYes || serviceUnder30Day || selectedSolutionGiven;
    }

    private String getServiceCharge(ComplaintMasterModel complaintMasterModel) {
        if(complaintMasterModel== null)  return "";
        return complaintMasterModel.getServiceCharge().isEmpty()?complaintMasterModel.getService_charge_ext():complaintMasterModel.getServiceCharge();
    }


    private boolean serviceChargeVisibility(String solutionGiven, ComplaintMasterModel complaintMasterModel){

        if(solutionGiven.equalsIgnoreCase("OTHER MAKE"))   return true;

        if(solutionGiven.equalsIgnoreCase("FOUND OK"))   return false;

        return complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT");
    }

    private void setTotalAmount(TextView totalValueTV,String serviceChargeValue) {

        String totalValue = totalValueTV.getText().toString();;

        if(serviceChargeValue==null) return;

        if(serviceChargeValue.isEmpty()) return;
        if(totalValue.isEmpty()) totalValueTV.setText(serviceChargeValue);

        double value = Double.parseDouble(serviceChargeValue);
        double values = Double.parseDouble(totalValue);

        double add = values + value;
        totalValueTV.setText(String.valueOf(add));

    }

    private void serviceChargeValidation(LinearLayout serviceChargeLay,
                                         TextView serviceChargeTV,
                                         TextView totalAmtTV,
                                         boolean under30Day,
                                         String wtyStatus,
                                         String wtyVoid,
                                         String solutionGiven,
                                         String amcCollected,
                                         ComplaintMasterModel complaintMasterModel) {

        if(serviceChargeVisibility(solutionGiven,complaintMasterModel)){
           serviceChargeLay.setVisibility(VISIBLE);

            String value ="0.00";

            if(solutionGiven.equalsIgnoreCase("FOUND OKAY")){
                serviceChargeTV.setText(value);
                totalAmtTV.setText(value);
            }
            else
            {

                value = getServiceChargeAmount(under30Day,wtyStatus,wtyVoid,solutionGiven,amcCollected,complaintMasterModel);

                serviceChargeTV.setText(value);


                if(solutionGiven.equalsIgnoreCase("OTHER MAKE")) {
                    totalAmtTV.setText(value);
                }else{
                    setTotalAmount(totalAmtTV,value);
                }

            }

        }else{
            serviceChargeLay.setVisibility(GONE);
        }


    }




}
