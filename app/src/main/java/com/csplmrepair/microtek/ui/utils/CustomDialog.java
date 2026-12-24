package com.csplmrepair.microtek.ui.utils;

import android.app.Dialog;
import android.app.DialogFragment;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CustomDialog extends DialogFragment implements View.OnClickListener, NewSyncCallback {

    static CustomDialogListener mListener;
    private static HashMap<String, String> partCodeMaster;
    private static HashMap<String, String> partIDMaster;
    private static HashMap<String, String> partPriceMaster;
    boolean partUsedMinOneFlag;
    CheckBox partUsed;
    private Dialog dialog;
    private AutoCompleteTextView part1;
    private String partID;
    private EditText srno1, qt1;
    private ArrayList<String> partList;
    private ArrayAdapter<String> partAd;
    private Button cancelPart, savePart;
    private ArrayList<LinearLayout> linearLayoutList;
    private ArrayList<AutoCompleteTextView> spinnerArrayList;
    private ArrayList<EditText> qtList, serialList, partIDEditTextList;
    String amtStr = "";
    private String job_no;
    private String serial_no;
    private ViewGroup mLinear;
    private RequestQueue requestQueue;
    private ProgressDialog progressDialog;
    private String model_id = "";

    public static void setCustomDialogListener(CustomDialogListener listener) {

        mListener = listener;
    }

    public void setPartUsedMinOneFlag(boolean partUsedMinOneFlag, CheckBox partUsed) {

        this.partUsedMinOneFlag = partUsedMinOneFlag;
        this.partUsed = partUsed;
    }

    public boolean getPartUsedMinOneFlag() {
        return partUsedMinOneFlag;
    }

    DataSync dataSyncService;
    SharedPrefs sharedPrefs;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        dialog = new Dialog(getActivity());
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.setContentView(R.layout.part_consum);

        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(getActivity());
        dataSyncService = new DataSync(getActivity());

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
        progressDialog = new ProgressDialog(getActivity());
        progressDialog.setMessage("Please wait");
        requestQueue = Volley.newRequestQueue(getActivity());
        //   new MyNetwork().execute();
        serial_no = getArguments().getString("serial_no");
        model_id = getArguments().getString("model_id");
        getStock();
        Log.d("TAG", "onCreateDialogL: "+getArguments().getString("list"));
        String uid = sharedPrefs.getEngId();
        //url = url + serial_no + "&modelid=" + model_id + "&eng_id=" + uid;
        /* partList = db.partData();*/
        partList = new ArrayList<>();
        //  partList.add(0,"Part name");
        partAd = new ArrayAdapter<>(getActivity(), R.layout.custom_dropdown, R.id.autoCompleteItem, partList);
        //partAd.setDropDownViewResource(R.layout.custom_dropdown);
        linearLayoutList = new ArrayList<>();
        spinnerArrayList = new ArrayList<>();
        qtList = new ArrayList<>();
        serialList = new ArrayList<>();
        partIDEditTextList = new ArrayList<>();
        mLinear = dialog.findViewById(R.id.mLinear);
        part1 = dialog.findViewById(R.id.part1);
        srno1 = dialog.findViewById(R.id.serail1);
        qt1 = dialog.findViewById(R.id.qty1);
         savePart = dialog.findViewById(R.id.savepart);
        cancelPart.setOnClickListener(this);

        savePart.setOnClickListener(this);
        part1.setAdapter(partAd);
        setSpinnerListener();                  //added by deepak on 6-11-17 to get part code and show it on app
        return dialog;
    }

    private void setSpinnerListener() {
        part1.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String partName = ((TextView) view).getText().toString();
                String partCode = partCodeMaster.get(partName);
                srno1.setText(partCode);
                partID = partIDMaster.get(partName);

                //Toast.makeText(getActivity(), "PartId"+partID, Toast.LENGTH_SHORT).show();
            }
        });
        part1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                String strx = "Part Code";
                srno1.setText(strx);
                srno1.setTextColor(getResources().getColor(R.color.grey_text));
                partID = null;
                qt1.setText("");
            }

            @Override
            public void afterTextChanged(Editable s) {

                String strx = "Part Code";
                if (s.length() == 0) {
                    srno1.setText(strx);
                    srno1.setTextColor(getResources().getColor(R.color.grey_text));
                    partID = null;
                    qt1.setText("");
                }
            }
        });
    }

    private void getStock() {
        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.GET, SharedPere.Companion.getBaseUrl()+WebApi.GET_ENG_STOCK+sharedPrefs.getEngId(),
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {

                            updateStockMaster(response);

                            /*for (int i = 0; i < response.length(); i++) {
                                Log.d("TAG", "onResponse123: "+response);
                                *//*NoticeModel model = new NoticeModel();
                                JSONObject jsonObject = response.getJSONObject(i);
                                System.out.println(jsonObject);
                                model.setId(jsonObject.getString("id"));
                                model.setDate(jsonObject.getString("date"));
                                model.setMsg(jsonObject.getString("msg"));
                                model.setSubject(jsonObject.getString("subject"));*//*
                                // models.add(model);
                            //    cards.addData(model);
                            }*/

                        } catch (Exception es) {

                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

            }
        }
        );

        requestQueue.add(jsonObjectRequest);
        //System.out.println(models.size());
    }

    @Override
    public void onClick(View view) {
        int viewId = view.getId();

        if (viewId == R.id.cancelpart) {
            partUsed.setChecked(false);
            dismiss();

        }
      /*  else if (viewId == R.id.add) {
            if ((spinnerArrayList.size() == 0 && part1.getText().length() != 0) ||
                    ((spinnerArrayList.size() != 0) && spinnerArrayList.get(spinnerArrayList.size() - 1).getText().length() != 0)) {

                if (partIDEditTextList.size() < 5 && !srno1.getText().toString().equals("Part Code")) {

                    if ((qtList.size() == 0 && qt1.getText().toString().length() > 0 &&
                            !qt1.getText().toString().equals("0") && !qt1.getText().toString().equals("")) ||
                            (qtList.size() != 0 && qtList.get(qtList.size() - 1).getText().length() != 0 &&
                                    !qtList.get(qtList.size() - 1).getText().toString().equals("0") &&
                                    !qtList.get(qtList.size() - 1).getText().toString().equals(""))) {

                        int freshQty1 = 0, freshQty2 = 0;
                        for (int q = 0; q < stockList.size(); q++) {
                            if (stockList.get(q).getPartcode().equals(srno1.getText().toString())) {
                                freshQty1 = Integer.parseInt(stockList.get(q).getFreshQty());
                            }

                            if (serialList.size() > 0 &&
                                    stockList.get(q).getPartcode().equals(serialList.get(serialList.size() - 1).getText().toString())) {
                                freshQty2 = Integer.parseInt(stockList.get(q).getFreshQty());
                            }
                        }

                        if ((qtList.size() == 0 && freshQty1 >= Integer.parseInt(qt1.getText().toString())) ||
                                (qtList.size() != 0 && freshQty2 >= Integer.parseInt(qtList.get(qtList.size() - 1).getText().toString()))) {

                            LinearLayout newLayout = (LinearLayout) LayoutInflater.from(getActivity()).inflate(R.layout.addlinearlayoutonaddbutton, mLinear, false);
                            final AutoCompleteTextView spinner1 = newLayout.findViewById(R.id.part1);
                            EditText ed1 = newLayout.findViewById(R.id.qty1);
                            final EditText amt = newLayout.findViewById(R.id.serail1);
                            final EditText editTextPartID = newLayout.findViewById(R.id.partID);

                            spinner1.setAdapter(iterateSpinner());

                            spinner1.setOnItemClickListener((parent, v, position, id) -> {
                                String partName = ((TextView) v).getText().toString();
                                String partCode = partCodeMaster.get(partName);
                                amt.setText(partCode);
                                String partIDtemp = partIDMaster.get(partName);
                                ed1.setText("");
                                editTextPartID.setText("" + partIDtemp);
                                amt.setError(null);
                            });

                            spinner1.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                                @Override
                                public void onTextChanged(CharSequence s, int start, int before, int count) {
                                    amt.setText("Part Code");
                                    amt.setTextColor(getResources().getColor(R.color.grey_text));
                                    ed1.setText("");
                                }

                                @Override
                                public void afterTextChanged(Editable s) {
                                    if (s.length() == 0) {
                                        amt.setText("Part Code");
                                        amt.setTextColor(getResources().getColor(R.color.grey_text));
                                        ed1.setText("");
                                    }
                                }
                            });

                            mLinear.addView(newLayout);
                            linearLayoutList.add(newLayout);
                            spinnerArrayList.add(spinner1);
                            qtList.add(ed1);
                            partIDEditTextList.add(editTextPartID);
                            serialList.add(amt);
                            amtStr = amt.getText().toString();

                        } else {
                            Toast.makeText(getActivity(), "Please Enter availabe Qty.", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(getActivity(), "Please Enter atleast 1 Qty.", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(getActivity(), "Please select correct part", Toast.LENGTH_SHORT).show();
                }

            } else {
                if (partIDEditTextList.size() > 3) {
                    Toast.makeText(getActivity(), "maximum part selected limit exceeds.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Please fill last row to add more", Toast.LENGTH_SHORT).show();
                }
            }

        } */

        else if (viewId == R.id.savepart) {
            if (partUsedMinOneFlag) {
                if (mListener != null) {
                    mListener.onPartChargeCalculated(calculatePartTotal());
                }

                if (qt1.getText().toString().isEmpty()) {
                    qt1.setError("Cant be blank and at least 1");
                    return;
                }else {
                   qt1.setError(null);
                }

                int freshQty1 = 0;
                for (int q = 0; q < stockList.size(); q++) {
                    if (stockList.get(q).getPartcode().equals(srno1.getText().toString())) {
                        freshQty1 = Integer.parseInt(stockList.get(q).getFreshQty());
                    }
                }

                if (freshQty1 < Integer.parseInt(qt1.getText().toString())) {
                    qt1.setError("Please Enter availabe Qty.");
                    return;
                } else {
                    qt1.setError(null);
                }

                if (part1.getText().toString().isEmpty()) {
                    part1.setError("Select any Part before Save");
                    return;
                } else {
                    part1.setError(null);
                }

                if (partID == null) {
                    part1.setError("Select correct Part before Save");
                    return;
                } else {
                    part1.setError(null);
                }

                int quantityi = Integer.parseInt(qt1.getText().toString());
                if (!(quantityi > 0)) {
                    qt1.setError("Must be at least 1");
                    return;
                } else {
                    qt1.setError(null);
                }

                for (int k = 0; k < qtList.size(); k++) {
                    EditText qt = qtList.get(k);
                    EditText et = serialList.get(k);
                    int freshQty21 = 0;

                    for (int q = 0; q < stockList.size(); q++) {
                        if (stockList.get(q).getPartcode().equals(et.getText().toString())) {
                            freshQty21 = Integer.parseInt(stockList.get(q).getFreshQty());
                        }
                    }

                    if (qt.getText().toString().isEmpty() || qt.getText().toString().equals("0")) {
                        qt.setError("Cant be blank and at least 1");
                        return;
                    } else if (freshQty21 < Integer.parseInt(qt.getText().toString())) {
                        qt.setError("Please Enter availabe Qty.");
                        return;
                    } else {
                        qt.setError(null);
                    }

                    int quantity1 = Integer.parseInt(qt.getText().toString());
                    if (!(quantity1 > 0)) {
                        qt.setError("Must be at least 1");
                        return;
                    } else {
                        qt.setError(null);
                    }
                }

                for (int k = 0; k < spinnerArrayList.size(); k++) {
                    AutoCompleteTextView actv = spinnerArrayList.get(k);
                    if (actv.getText().toString().isEmpty()) {
                        actv.setError("Select any Part before Save");
                        return;
                    } else {
                        actv.setError(null);
                    }
                }

                for (int k = 0; k < serialList.size(); k++) {
                    EditText et = serialList.get(k);
                    AutoCompleteTextView actv = spinnerArrayList.get(k);
                    if (et.getText().toString().equalsIgnoreCase("Part Code")) {
                        if (et.getText().toString().trim().length() > 0) {
                            actv.setError("Select Correct Part before Save");
                            return;
                        } else {
                            actv.setError(null);
                        }
                    } else {
                        actv.setError(null);
                    }
                }

                if (partIDEditTextList.size() > 0) {
                    int partiscount = partIDEditTextList.size() - 1;
                    EditText partIdet = partIDEditTextList.get(partiscount);
                    if (partIDEditTextList.get(partiscount).getText().toString().equals(partID)) {
                        partIdet.setError("Select Correct Part before Save");
                        return;
                    } else {
                        partIdet.setError(null);
                    }
                }
            }

            PendingEdit pendingEdit = (PendingEdit) getActivity();
            dismiss();
        }
    }


    /* @Override
    public void onClick(View view) {

        switch (view.getId()) {

            case R.id.cancelpart:
                partUsed.setChecked(false);
                dismiss();
                break;

            case R.id.add:

                if ((spinnerArrayList.size() == 0 && part1.getText().length() != 0) ||
                        ((spinnerArrayList.size() != 0) && spinnerArrayList.get(spinnerArrayList.size() - 1).getText().length() != 0)) {
                    if (partIDEditTextList.size() < 5 && srno1.getText().toString() != "Part Code") {
                        if ((qtList.size() == 0 && qt1.getText().toString().length() > 0 && (!qt1.getText().toString().equals("0")) && (!qt1.getText().toString().equals(""))) ||
                                (qtList.size() != 0 && qtList.get(qtList.size() - 1).getText().length() != 0 && (!qtList.get(qtList.size() - 1).getText().toString().equals("0")) &&
                                        (!qtList.get(qtList.size() - 1).getText().toString().equals("")))) {
                            int freshQty1 = 0,freshQty2 = 0;
                            for(int q=0;q<stockList.size();q++){
                                if(stockList.get(q).getPartcode().equals(srno1.getText().toString())){
                                    freshQty1 = Integer.parseInt(stockList.get(q).getFreshQty());
                                    Log.d("TAG", "onClickCusDia: "+stockList.get(q).getFreshQty());
                                    Log.d("TAG", "onClickst1: "+freshQty1);
                                }

                                Log.d("TAG", "onClickst2: "+freshQty1);


                                if(serialList.size()>0){
                                    if(stockList.get(q).getPartcode().equals(serialList.get(serialList.size() - 1).getText().toString())){
                                        freshQty2 = Integer.parseInt(stockList.get(q).getFreshQty());
                                        Log.d("TAG", "onClickst3: "+freshQty2);
                                    }

                                    Log.d("TAG", "onClickst4: "+freshQty2);
                                }

                            }
                            if ((qtList.size() == 0 && freshQty1 >= Integer.parseInt(qt1.getText().toString())) ||
                                    (qtList.size() != 0 && freshQty2 >= Integer.parseInt(qtList.get(qtList.size() - 1).getText().toString()))) {
                                LinearLayout newLayout = (LinearLayout) LayoutInflater.from(getActivity()).inflate(R.layout.addlinearlayoutonaddbutton, mLinear, false);
                                final AutoCompleteTextView spinner1 = newLayout.findViewById(R.id.part1);
                                EditText ed1 = newLayout.findViewById(R.id.qty1);
                                final EditText amt = newLayout.findViewById(R.id.serail1);
                                final EditText editTextPartID = newLayout.findViewById(R.id.partID);
                                //int spinnerCount;
                                //spinner1.setAdapter(partAd);
                                Log.d("TAG", "onClickAutoTV: "+part1.getText().toString());
                                spinner1.setAdapter(iterateSpinner()); //use it remove duplicate by deepak 7-11-17

                                spinner1.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                                    @Override
                                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                                        String partName = ((TextView) view).getText().toString();
                                        String partCode = partCodeMaster.get(partName);
                                        amt.setText(partCode);
                                        Log.d("TAG", "onItemClickPardCode: "+amt);
                                        String partIDtemp = partIDMaster.get(partName);
                                        //spinnerCount = part1.getText().length();
                                        Log.d("part_consume:", " CustomDialog," + " partIDtemp:" + partIDtemp);
                                        ed1.setText("");
                                        editTextPartID.setText("" + partIDtemp);
                                        amt.setError(null);
                                    }
                                });
                                spinner1.addTextChangedListener(new TextWatcher() {
                                    @Override
                                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                                    }

                                    @Override
                                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                                        String strx = "Part Code";
                                        amt.setText(strx);
                                        amt.setTextColor(getResources().getColor(R.color.grey_text));
                                        */
   /*partID=null;*/
   /*
                                        ed1.setText("");
                                    }

                                    @Override
                                    public void afterTextChanged(Editable s) {
                                        String strx = "Part Code";
                                        if (s.length() == 0) {
                                            amt.setText(strx);
                                            amt.setTextColor(getResources().getColor(R.color.grey_text));
                                            ed1.setText("");
                                            *//*partID=null;*//*
                                        }
                                    }
                                });
                                mLinear.addView(newLayout);
                                linearLayoutList.add(newLayout);
                                spinnerArrayList.add(spinner1);

                                qtList.add(ed1);
                                Log.d("TAG", "onClickED1: "+ed1.getText().toString());
                                Log.d("TAG", "onClickED2: "+spinner1.getText().toString());
                                Log.d("TAG", "onClickED3: "+amt.getText().toString());
                                Log.d("TAG", "onClickED4: "+editTextPartID.getText().toString());


                                partIDEditTextList.add(editTextPartID);
                                serialList.add(amt);
                                amtStr = amt.getText().toString();
                                Log.d("TAG", "onClickCV: "+amtStr);
                            } else {
                                Toast.makeText(getActivity(), "Please Enter availabe Qty.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getActivity(), "Please Enter atleast 1 Qty.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Please select correct part",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (partIDEditTextList.size() > 3)
                        Toast.makeText(getActivity(), "maximum part selected limit exceeds.",
                                Toast.LENGTH_SHORT).show();
                    else
                        Toast.makeText(getActivity(), "Please fill last row to add more",
                                Toast.LENGTH_SHORT).show();
                }
                break;

          *//*  case R.id.remove:

                int j = linearLayoutList.size();
                int i = 1;
                if (j != 0) {
                    mLinear.removeViewAt(i + j - 1);
                    linearLayoutList.remove(j - 1);
                    spinnerArrayList.remove(j - 1);
                    qtList.remove(j - 1);
                    serialList.remove(j - 1);
                    partIDEditTextList.remove(j - 1);
                } else {
                    Toast.makeText(getActivity(), "No more item to delete", Toast.LENGTH_SHORT).show();
                }
                break;*//*

            case R.id.savepart:

                if (partUsedMinOneFlag) {

                    if (mListener != null) {
                        mListener.onPartChargeCalculated(calculatePartTotal());
                    }

                    if (qt1.getText().toString().isEmpty()) {
                        qt1.setError("Cant be blank and at least 1");
                        return;
                    } else {
                        qt1.setError(null);
                    }
                    int freshQty1 = 0;
                    for(int q=0;q<stockList.size();q++){
                        if(stockList.get(q).getPartcode().equals(srno1.getText().toString())){
                            freshQty1 = Integer.parseInt(stockList.get(q).getFreshQty());
                        }

                    }
                    if (freshQty1 < Integer.parseInt(qt1.getText().toString())) {
                        qt1.setError("Please Enter availabe Qty.");
                        return;
                    } else {
                        qt1.setError(null);
                    }

                    if (part1.getText().toString().isEmpty()) {
                        part1.setError("Select any Part before Save");
                        return;
                    } else {
                        part1.setError(null);
                    }

                    if (partID == null) {
                        part1.setError("Select correct Part before Save");
                        return;
                    } else {
                        part1.setError(null);
                    }

                    int quantityi = Integer.parseInt(qt1.getText().toString());

                    if (!(quantityi > 0)) {
                        qt1.setError("Must be at least 1");
                        return;
                    } else {
                        qt1.setError(null);
                    }



                    for (int k = 0; k < qtList.size(); k++) {

                        EditText qt = qtList.get(k);
                        EditText et = serialList.get(k);
                        int freshQty21 = 0;
                        for(int q=0;q<stockList.size();q++){


                            if(stockList.get(q).getPartcode().equals(et.getText().toString())){
                                freshQty21 = Integer.parseInt(stockList.get(q).getFreshQty());
                            }
                        }
                        if (qt.getText().toString().isEmpty() && qt.getText().toString().equals("0")) {
                            qt.setError("Cant be blank and at least 1");
                            return;
                        } else if (freshQty21 < Integer.parseInt(qt.getText().toString())) {
                            qt.setError("Please Enter availabe Qty.");
                            return;
                        } else {
                            qt.setError(null);
                        }

                        int quantity1 = Integer.parseInt(qt.getText().toString());

                        if (!(quantity1 > 0)) {
                            qt.setError("Must be at least 1");
                            return;
                        } else {
                            qt.setError(null);
                        }
                    }

                    for (int k = 0; k < spinnerArrayList.size(); k++) {
                        AutoCompleteTextView actv = spinnerArrayList.get(k);
                        if (actv.getText().toString().isEmpty()) {
                            actv.setError("Select any Part before Save");
                            return;
                        } else {
                            actv.setError(null);
                        }
                    }

                    for (int k = 0; k < serialList.size(); k++) {
                        EditText et = serialList.get(k);

                        AutoCompleteTextView actv = spinnerArrayList.get(k);

                        Log.d("response", "K:" + k + ":PartID:" + et.getText().toString());

                        if (et.getText().toString().equalsIgnoreCase("Part Code")) {
                            if (et.getText().toString().trim().length() > 0) {
                                actv.setError("Select Correct Part before Save");

                                return;
                            } else {
                                actv.setError(null);
                            }
                        } else {
                            actv.setError(null);
                        }
                    }
                    if (partIDEditTextList.size() > 0) {
                        int partiscount = partIDEditTextList.size() - 1;
                        EditText partIdet = partIDEditTextList.get(partiscount);
                        if (partIDEditTextList.get(partiscount).getText().toString() == partID) {
                            partIdet.setError("Select Correct Part before Save");
                            return;
                        } else {
                            partIdet.setError(null);
                        }
                    }
                }

                PendingEdit pendingEdit = (PendingEdit) getActivity();
                *//*if (spinnerArrayList.size() > 0 && qtList.size() > 0 && serialList.size() > 0) {
                    //pendingEdit.returnData(spinnerArrayList,qtList,serialList,part1.getText().toString(),qt1.getText().toString().trim(),srno1.getText().toString().trim());
                    pendingEdit.returnData(spinnerArrayList, qtList, serialList, part1.getText().toString(), qt1.getText().toString().trim(), srno1.getText().toString().trim(), partIDEditTextList, partID);
                    Log.d("part_consume:", " CustomDialog," + " ,partIDList:" + partIDEditTextList.toString() + "PartID:  jjhshs" + partID);
                    Log.d("TAG", "onClickMulPN: "+spinnerArrayList.size());
                    Log.d("TAG", "onClickMulQ: "+qtList.size());
                    Log.d("TAG", "onClickMulPC: "+serialList.size());

                } else {
                    pendingEdit.returnOneLayoutData(part1.getText().toString()
                            , qt1.getText().toString().trim(), srno1.getText().toString().trim(), partID);
                    Log.d("part_consume:", " CustomDialog," + "  ,partID:" + partID + " ,partID:" + partID);
                }*//*
                dismiss();
                break;
        }
    }*/
    List<Stock> stockList = new ArrayList<>();
    private void network() {

        Log.d("TAG", "network: "+stockList.size());

        //progressDialog.show();
        partCodeMaster = new HashMap<>();
        partIDMaster = new HashMap<>();
        partPriceMaster = new HashMap<>();
        //Log.d("response:", " Got Something Please check:" + url);

        Log.d("TAG", "network: "+stockList.get(0).getPartname());

      //  stockList = db.getAllAvailableStock();

      /*  for(int i=0;i<stockList.size();i++){
            String qty = "0";
            String freshQty = stockList.get(i).getFreshQty();
            if(stockList.get(i).getFreshQty()>qty){

            }
        }*/
        for (Stock stock : stockList) {
            int a=0;
            int b = Integer.parseInt(stock.getFreshQty());
            if(b>a){
                partList.add(stock.getPartname());
                //adding data in part code map by deepak 6-11-17
                partCodeMaster.put(stock.getPartname(), stock.getPartcode());
              //  partIDMaster.put(stock.getPartname(), stock.getPartid());
                partPriceMaster.put(stock.getPartname(), stock.getPrice());
                Log.d("part_consume:", " CustomDialog," + " ,partIDMaster:" + partIDMaster.get(stock.getPartname()));

            }
        }

        /*JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url,
                new Response.Listener<JSONArray>() {

                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("responsePart:", " Got Something Please check:" + response);
                        for (int i = 0; i < response.length(); i++) {

                            try {

                                JSONObject jsonObject = response.getJSONObject(i);

                                partList.add(jsonObject.getString("partname"));

                                //adding data in part code map by deepak 6-11-17

                         partCodeMaster.put(jsonObject.getString("partname"),
                                jsonObject.getString("partcode"));

                                partCodeMaster.put(jsonObject.getString("partname"), jsonObject.getString("partcode"));

                                partIDMaster.put(jsonObject.getString("partname"), jsonObject.getString("partid"));

                                partPriceMaster.put(jsonObject.getString("partname"), jsonObject.getString("price"));

                                Log.d("part_consume:", " CustomDialog," + " ,partIDMaster:" + partIDMaster.get(jsonObject.getString("partname")));


                            } catch (JSONException es) {
                                es.printStackTrace();
                            }
                        }

                        dismissDialog();
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getActivity(), "Failed to get updated part details", Toast.LENGTH_SHORT).show();
                dismissDialog();
            }
        });

        requestQueue.add(jsonArrayRequest);*/

    }

    //use it to avoid duplicates value in spinners added by deepak 7-11-17
    private ArrayAdapter iterateSpinner() {
        ArrayList<String> al = new ArrayList<>(partList);
        if (spinnerArrayList.size() > 0) {
            for (int k = 0; k < qtList.size(); k++) {
                String rmv = spinnerArrayList.get(k).getText().toString();
                Log.d("replace", rmv);
                al.remove(rmv);
                al.remove(part1.getText().toString());
            }
        } else {
            al.remove(part1.getText().toString());
        }
        //new ArrayAdapter<>(getActivity(), R.layout.custom_dropdown, R.id.autoCompleteItem, partList);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(), R.layout.custom_dropdown, R.id.autoCompleteItem, al);
        Log.d("TAG", "iterateSpinner: "+al.size());
        //adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void dismissDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    public double calculatePartTotal() {

        double firstPartAmount = 0;

        double otherPartsAmount = 0;

        try {

            firstPartAmount = Double.parseDouble(qt1.getText().toString()) * Double.parseDouble(partPriceMaster.get(part1.getText().toString()));

            Log.d("Price:", "firstPartAmount" + firstPartAmount + "qt1:" + qt1.getText().toString() + "part1:" + partPriceMaster.get(part1.getText().toString()));

        } catch (Exception e) {
            firstPartAmount = 0;
        }

        try {

            for (AutoCompleteTextView autoCompleteTextView : spinnerArrayList) {
                otherPartsAmount += (Double.parseDouble(partPriceMaster.get(autoCompleteTextView.getText().toString())) * Double.parseDouble(qtList.get(spinnerArrayList.indexOf(autoCompleteTextView)).getText().toString()));
            }

            Log.d("Price:", "otherPartsAmount:" + otherPartsAmount);

        } catch (Exception e) {
            e.printStackTrace();
            otherPartsAmount = 0;
        }
        return firstPartAmount + otherPartsAmount;
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 6){
            updateStockMaster(response);
        }
    }

    private void updateStockMaster(JSONArray jsonArray) {
        // TODO Auto-generated method stub
        Log.d("TAG", "updateStockMaster: "+jsonArray);
        try {
            List<Stock> stocks = new ArrayList<>();
            //JSONArray jsonArray = new JSONArray(rget);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonStock = jsonArray.getJSONObject(i);
                String partid = jsonStock.getString("partid");
                String partcode = jsonStock.getString("partcode");
                String partname = jsonStock.getString("partname");
                String price = jsonStock.getString("price");
                String FreshQty = jsonStock.getString("Fresh Qty");
                String FaultyQty = jsonStock.getString("Faulty Qty");
                String status = jsonStock.getString("status");
                String eng_id = jsonStock.getString("eng_id");
                String stock_report_link = jsonStock.has("stock_report_link") ? jsonStock.getString("stock_report_link") : "";
                Stock stock = new Stock();
                stock.setPartid(partid);
                stock.setPartcode(partcode);
                stock.setPartname(partname);
                stock.setPrice(price);
                stock.setFreshQty(FreshQty);
                stock.setFaultyQty(FaultyQty);
                stock.setStatus(status);
                stock.setEng(eng_id);
                stock.setStock_report_link(stock_report_link);
                stockList.add(stock);



            }

            network();
         //   dataManager.insertStock(stocks);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(getActivity(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    public interface MyDialogInterface {

        void returnData(ArrayList<AutoCompleteTextView> spinner, ArrayList<EditText> qt, ArrayList<EditText> serialList, String sp, String quantity, String amt, ArrayList<EditText> partIdList, String partId);

        void returnOneLayoutData(String spinner, String qt, String amt, String partId);

    }

    public interface CustomDialogListener {
        public void onPartChargeCalculated(double partCharges);
    }

}
