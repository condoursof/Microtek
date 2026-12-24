package com.csplmrepair.microtek.ui.utils.editviews;

import static com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.CallForModel;
import com.csplmrepair.microtek.data.model.SaveCompResp;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.ui.service.complaints.pending.addon.AddOnActivity;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.Task;

import org.apache.commons.logging.LogFactory;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditAlert extends DialogFragment {

    private static final org.apache.commons.logging.Log log = LogFactory.getLog(EditAlert.class);
    private String EDIT_TO;
    private List<CallForModel> callTypeList;
    private boolean isReg;
    private String jobNo = "",wty = "", type = "", address = "", customerId = "", newAddress = "",eid="",location_address="",latitudeStr="" ,longitudeStr="";
    private AddressUpdatedListener1 mListener;
    private EditListener editListener;
    private Dialog dialog;
    private ProgressBar progressBar;
    private TextView location_details;

    private FusedLocationProviderClient fusedLocationClient;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public void setListener(AddressUpdatedListener1 listener) {
        this.mListener = listener;
    }
    public void setEditListener(EditListener editListener) {
        this.editListener = editListener;
    }

    public Dialog onCreateDialog(Bundle savedInstanceState) {
        fetchArguments();
        return  dialog = showAddressEditDialog();

    }



    private void fetchArguments() {

        try {

            Bundle args = getArguments();

            if (args != null) {
                jobNo = args.getString("doc_no", "");
                try{
                    wty = args.getString("wty", "");
                }catch (Exception ee){}

                customerId = args.getString("customer_id", "");
                type = args.getString("type", "");
                address = args.getString("old", "");
                eid = args.getString("eid", "");
                EDIT_TO = args.getString("EDIT_TO", "");

            }

        }
        catch (Exception e) {
            Log.e("AddressEditAlert", "Error fetching arguments: " + e.getMessage());
        }
    }


    private Dialog showAddressEditDialog() {

        Dialog  dialog = new Dialog(getActivity());
        Objects.requireNonNull(dialog.getWindow()).requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
       // dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setContentView(R.layout.address_edit);
        dialog.show();

        // Views
        progressBar = dialog.findViewById(R.id.loader);
        EditText etAddress = dialog.findViewById(R.id.etAddress);
        Button btnSave = dialog.findViewById(R.id.btnSave);
        TextView metaData = dialog.findViewById(R.id.meta_data_tv);
        TextView job_data_tv = dialog.findViewById(R.id.job_data_tv);
        location_details = dialog.findViewById(R.id.location_details);
        Button getLocation = dialog.findViewById(R.id.getLocation);
        TextView title = dialog.findViewById(R.id.ser);
        TextView old_address_title = dialog.findViewById(R.id.oldtitle);
        Spinner callListSpinner = dialog.findViewById(R.id.callListSpinner);
        LinearLayout calltypeSpinnerLty = dialog.findViewById(R.id.calltypeSpinnerLty);

        metaData.setText(address);
        job_data_tv.setText(jobNo);



        if(EditCustomer.NAME.name().equals(EDIT_TO)){
            etAddress.setVisibility(View.VISIBLE);
            calltypeSpinnerLty.setVisibility(View.GONE);
            title.setText("Update Customer Name");
            etAddress.setHint("Enter New Name");
            old_address_title.setHint("Old Name");


        }else if(EditCustomer.CALL_TYPE.name().equals(EDIT_TO)){

            title.setText("Update Call Type");
            etAddress.setHint("Enter New Name");
            old_address_title.setHint("Old Name");

            etAddress.setVisibility(View.GONE);
            calltypeSpinnerLty.setVisibility(View.VISIBLE);

            AddOnActivity activity =((AddOnActivity) getActivity());

            activity.getVm().getCallTypeLiveData().observe(activity, callTypeList -> {
                setCallTypeAdapter(callListSpinner, callTypeList,activity);
            });

           /* activity.getVm().getSaveCallTypeLiveData().observe(activity, callTypeList -> {
                if(callTypeList!=null){
                    Toast.makeText(getActivity(), callTypeList.getMsg(), Toast.LENGTH_SHORT).show();
                }
            });*/

            ((AddOnActivity) getActivity()).getAllCallType();


        }else{
            etAddress.setVisibility(View.VISIBLE);
            calltypeSpinnerLty.setVisibility(View.GONE);
            title.setText("Update Customer Address");
            etAddress.setHint("Enter New Address");
            old_address_title.setHint("Old Address");
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());

        getLocation.setOnClickListener(v->{
            if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                checkLocationSettingsAndFetchLocation();
            } else {
                ActivityCompat.requestPermissions((Activity) getContext(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            }
        });


        btnSave.setOnClickListener(v -> {
             if(EditCustomer.CALL_TYPE.name().equals(EDIT_TO)){
                  AddOnActivity activity =((AddOnActivity) getActivity());
                 if(callListSpinner.getSelectedItemPosition()==0){
                     Toast.makeText(getActivity(), "Please select call type", Toast.LENGTH_SHORT).show();
                 }else if(location_address.isEmpty()){
                     Toast.makeText(getActivity(), "Please click on get location button", Toast.LENGTH_SHORT).show();
                 }else{
                    activity.updateCallType(callTypeList.get(callListSpinner.getSelectedItemPosition()).getName(),latitudeStr,longitudeStr,location_address);
                    dialog.dismiss();
                 }
             }else{
                 editDetail(etAddress.getText().toString().trim());
             }

        });

        return  dialog;
    }

    private void setCallTypeAdapter(Spinner callListSpinner, List<CallForModel> list, AddOnActivity activity) {

        callTypeList = new ArrayList<>();

        CallForModel model1=new CallForModel("Please Select","");
        callTypeList.add(0,model1);
        callTypeList.addAll(list);

        ArrayAdapter<CallForModel> stockEngArrayAdapter = new ArrayAdapter<>(activity, R.layout.spinnertext, callTypeList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        callListSpinner.setAdapter(stockEngArrayAdapter);

        callListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                if(callListSpinner.getSelectedItem().toString().equalsIgnoreCase("Installation") && wty!=null && wty.equalsIgnoreCase("OUT")){
                    Utils.showExitDialog2(getContext(), "Call Type installation", "You can't update the call type installation for an Out warranty call.\nFor any query please contact CRM team.");
                    callListSpinner.setSelection(0);
                }else if(callListSpinner.getSelectedItem().toString().equalsIgnoreCase("Critical Site Installation") && wty!=null && wty.equalsIgnoreCase("OUT")){
                    Utils.showExitDialog2(getContext(), "Call Type Critical Site Installation", "You can't update the call type installation for an Out warranty call.\nFor any query please contact CRM team.");
                    callListSpinner.setSelection(0);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });



    }


    private void editDetail(String newValue) {
        newAddress = newValue;

        JSONObject json = new JSONObject();

        if (validateInputs()) {

            try {
                json.put("doc_no", jobNo);
                json.put("customer_id", customerId);
                json.put("type", type);
                json.put("eid", eid);
                json.put("latitude", latitudeStr);
                json.put("longitude", longitudeStr);
                json.put("location_address", location_address);

                if(EditCustomer.NAME.name().equals(EDIT_TO)){

                    json.put("new_cust_name", newValue);
                    requestNameUpdate();

                }
                else if(EditCustomer.ADDRESS.name().equalsIgnoreCase(EDIT_TO)){

                    json.put("new_address", newValue);
                    updateAddress();

                }



            } catch (JSONException e) {
                Toast.makeText(getActivity(), "Error preparing data", Toast.LENGTH_SHORT).show();
                Log.e("AddressEditAlert", "JSON Error: " + e.getMessage());
            }
        }
    }

    private void requestNameUpdate() {

        progressBar.setVisibility(View.VISIBLE);

        executorService.execute(() -> {
            ApiClient.getApiCall().nameUpdated(type,jobNo,customerId, newAddress,eid,latitudeStr,longitudeStr,location_address).enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<List<SaveCompResp>> call, Response<List<SaveCompResp>> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        SaveCompResp resp = response.body().get(0);
                        new Handler(Looper.getMainLooper()).post(() -> {
                            toast("Address updated successfully");
                            if (editListener != null) editListener.updated(newAddress,EditCustomer.NAME);
                            dialog.dismiss();
                        });
                    } else {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            toast("Failed to update: Invalid response");
                        });

                    }
                }

                @Override
                public void onFailure(Call<List<SaveCompResp>> call, Throwable t) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        progressBar.setVisibility(View.GONE);
                        toast("Network error: " + t.getMessage());
                    });
                }
            });
        });


    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK) {
            checkLocationSettingsAndFetchLocation();
        }
    }

    private boolean validateInputs() {
        if (newAddress.isEmpty()) {
            toast("Please enter address");
            return false;
        } else if (jobNo.isEmpty()) {
            toast("Job No is empty");
            return false;
        } else if (customerId.isEmpty()) {
            toast("Customer ID is empty");
            return false;
        } else if (type.isEmpty()) {
            toast("Type is empty");
            return false;
        }else if (latitudeStr.isEmpty() || longitudeStr.isEmpty()) {
            toast("Please select location");
            return false;
        }
        return true;
    }


    private void updateAddress() {

        progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiCall().updateAddress(type,jobNo,customerId, newAddress,eid,latitudeStr,longitudeStr,location_address).enqueue(new Callback<List<SaveCompResp>>() {
            @Override
            public void onResponse(Call<List<SaveCompResp>> call, Response<List<SaveCompResp>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    SaveCompResp resp = response.body().get(0);
                    resp.getStatus();
                    toast("Address updated successfully");
                    if (editListener != null) editListener.updated(newAddress,EditCustomer.ADDRESS);
                    dialog.dismiss();
                } else {
                    toast("Failed to update: Invalid response");
                }
            }

            @Override
            public void onFailure(Call<List<SaveCompResp>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                toast("Network error: " + t.getMessage());
            }
        });
    }


    private void toast(String msg) {
        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
    }

    public interface AddressUpdatedListener1 {
        void updated(String new_address);
    }

    public interface EditListener {
        void updated(String new_address,EditCustomer type);
    }


    private void checkLocationSettingsAndFetchLocation() {

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(5000);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest);

        SettingsClient settingsClient = LocationServices.getSettingsClient(getActivity());

        Task<LocationSettingsResponse> task = settingsClient.checkLocationSettings(builder.build());

        task.addOnSuccessListener((Activity) getContext(), locationSettingsResponse -> getCurrentLocation());

        task.addOnFailureListener((Activity) getContext(), e -> {
            Toast.makeText(getActivity(), "Error enabling location settings", Toast.LENGTH_SHORT).show();
            if(location_details.getVisibility()==View.VISIBLE) location_details.setVisibility(View.GONE);
        });

    }

    @SuppressLint("MissingPermission")
    private void getCurrentLocation() {
        fusedLocationClient.getCurrentLocation(PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {

                       location_address = getAddress(location.getLatitude(), location.getLongitude());
                       if(location_details.getVisibility()==View.GONE) location_details.setVisibility(View.VISIBLE);
                       location_details.setText("latitute:"+location.getLatitude() +"\nlongititude:"+location.getLongitude()+"\naddress:"+location_address);

                    } else {
                        Toast.makeText(getActivity(), "Unable to get location", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Location fetch failed", Toast.LENGTH_SHORT).show();
                    if(location_details.getVisibility()==View.VISIBLE) location_details.setVisibility(View.GONE);
                });
    }

    private String getAddress(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(getActivity(), Locale.getDefault());
            List<Address> address = geocoder.getFromLocation(latitude,longitude, 1);
            if(address!=null){
                Toast.makeText(getActivity(), "Lat: " + latitude + ", Lng: " +longitude, Toast.LENGTH_LONG).show();
                 latitudeStr = String.valueOf(latitude);
                 longitudeStr = String.valueOf(longitude);
                return address.get(0).getAddressLine(0);
            }
        } catch (IOException e) {
            Log.d("AddressEditAlert", "Error fetching address: " + e.getMessage());
        }


        return "";
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        fusedLocationClient= null;
    }


}
