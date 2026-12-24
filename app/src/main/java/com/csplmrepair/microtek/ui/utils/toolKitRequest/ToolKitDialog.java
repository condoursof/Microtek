package com.csplmrepair.microtek.ui.utils.toolKitRequest;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.AddToolKitModel;
import com.csplmrepair.microtek.data.model.ToolKitModel;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ToolKitDialog extends DialogFragment {

    OnCompleteListener mListener;
    ArrayList<String> typeList;
    ArrayAdapter<ToolKitModel> listtypeAdapter;
    ArrayList<ToolKitModel> subList, subListFiltered;
    String selectedTypeid = "";
    String selectedsubType = "";
    String selectedsubtypename = "", selectedSubTypeCode = "";
    ArrayAdapter<String> typeAdapter;
    Button request_button, clear_button;
    EditText ed_quantity;
    Spinner sp_type;
    AutoCompleteTextView sp_ls_type;
    RequestQueue requestQueue;
    ProgressDialog prgDialog;
    SharedPrefs sp;

    public static ToolKitDialog newInstance(String title) {
        ToolKitDialog frag = new ToolKitDialog();
        Bundle args = new Bundle();
        args.putString("title", title);
        frag.setArguments(args);
        return frag;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View myView = inflater.inflate(R.layout.activity_toolkit
                , container, false);
        request_button = myView.findViewById(R.id.Request_button);
        clear_button = myView.findViewById(R.id.Clear_button);
        ed_quantity = myView.findViewById(R.id.ed_quantity);
        sp_type = myView.findViewById(R.id.sp_type);
        sp_ls_type = myView.findViewById(R.id.sp_ls_type);
        return myView;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        prgDialog = new ProgressDialog(getActivity(), R.style.Custom);
        CallingTypeListApi();
        typeList = new ArrayList<>();
        typeList.add("Please Select");
        /*typeList.add("Spare");
        typeList.add("Tool");
        typeList.add("Stationary");*/
        subList = new ArrayList<>();
        ToolKitModel mToolKitModel = new ToolKitModel();
        mToolKitModel.setName("Not Available");
        subList.add(mToolKitModel);
        request_button.setOnClickListener(v -> {
            if (validateForm()) {
                String[] arrOfStr = sp_ls_type.getText().toString().split(" ");
                Log.d("TAG", "Selected=>" + arrOfStr[arrOfStr.length - 1] + "   " + arrOfStr[0]);
                String code = arrOfStr[arrOfStr.length - 1];
                for (ToolKitModel row : subList) {
                    if (code.equals(row.getCode())) {
                        selectedsubType = row.getid();
                        selectedsubtypename = row.getName();
                        selectedSubTypeCode = row.getCode();
                        Log.d("TAG", "Selected=>" + selectedsubType + "   " + selectedsubtypename);
                    }
                }
                AddToolKitModel model = new AddToolKitModel();
                model.setType(selectedTypeid);
                model.setSpare(selectedsubType);
                model.setQty(ed_quantity.getText().toString());
                model.setSubType(selectedsubtypename);
                model.setSubTypeCode(selectedSubTypeCode);
                mListener.onComplete(model);
                dismiss();
            }
        });
        clear_button.setOnClickListener(v -> {
            sp_type.setSelection(0);
            sp_ls_type.getText().clear();
            ed_quantity.getText().clear();
        });
        sp_type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d("TAG", "On Item Selcted $position");
                if (position != 0) {
                    selectedTypeid = sp_type.getSelectedItem().toString();
                    CallingSubTypeListApi(sp_type.getSelectedItem().toString());
                } else
                    selectedTypeid = "";
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        sp_ls_type.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                subListFiltered = subList;
                List<ToolKitModel> filteredList = new ArrayList<>();
                if (subList.size() > 0) {
                    for (ToolKitModel row : subList) {
                        if (row.getName().toLowerCase().contains(s.toString().toLowerCase()) || row.getCode().startsWith(s.toString())) {
                            filteredList.add(row);
                        }
                    }
                }
                listtypeAdapter = new ArrayAdapter(getContext(),
                        android.R.layout.simple_spinner_item, filteredList);
                listtypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                sp_ls_type.setAdapter(listtypeAdapter);
            }
        });
        sp_ls_type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            this.mListener = (OnCompleteListener) getActivity();
        } catch (ClassCastException e) {
            e.printStackTrace();
            throw new ClassCastException(context.toString() + " must implement OnCompleteListener");
        }
    }

    private void CallingTypeListApi() {

        if (NetUtils.checkConnection(getActivity())) {

            requestQueue = Volley.newRequestQueue(getActivity());

            String url =SharedPere.Companion.getBaseUrl()+WebApi.GET_TOOL_TYPE_LIST;
            StringRequest stringRequest = new StringRequest(
                    Request.Method.GET,
                    url,
                    response -> {
                        try {
                            JSONArray jsonArray = new JSONArray(response);
                            if (jsonArray.length() != 0) {
                                for (int i = 0; i < jsonArray.length(); i++) {
                                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                                    typeList.add(jsonObject.getString("category"));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        typeAdapter = new ArrayAdapter<>(getContext(),
                                android.R.layout.simple_spinner_item, typeList);
                        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        sp_type.setAdapter(typeAdapter);
                    },
                    error -> {
                        // Do something when get error
                        prgDialog.dismiss();
                        requestQueue.stop();
                        Toast.makeText(getActivity(), "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
                    }
            );
            stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(stringRequest);
            requestQueue.getCache().clear();
        } else
            Toast.makeText(getActivity(), "Please check your internet connection!!!", Toast.LENGTH_SHORT).show();
    }

    private void CallingSubTypeListApi(String selectedTypeid) {
        Log.d("TAG", "SubList=>" + selectedTypeid);
        if (NetUtils.checkConnection(getActivity())) {
            requestQueue = Volley.newRequestQueue(getActivity());
            String url = SharedPere.Companion.getBaseUrl()+WebApi.GET_TOOL_LIST + selectedTypeid;
            StringRequest stringRequest = new StringRequest(
                    Request.Method.GET,
                    url,
                    response -> {
                        parseSubList(response);
                    },
                    error -> {
                        // Do something when get error
                        prgDialog.dismiss();
                        requestQueue.stop();
                        Toast.makeText(getActivity(), "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
                    }
            );
            stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(stringRequest);
            requestQueue.getCache().clear();
        } else
            Toast.makeText(getActivity(), "Please check your internet connection!!!", Toast.LENGTH_SHORT).show();
    }

    private void parseSubList(String result) {

        subList = new ArrayList<>();
        subListFiltered = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(result);
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    ToolKitModel mSubListModel = new ToolKitModel();
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    if (jsonObject.has("id")) {
                        mSubListModel.setId(jsonObject
                                .getString("id"));
                    }
                    if (jsonObject.has("name")) {
                        mSubListModel.setName(jsonObject
                                .getString("name"));
                    }
                    if (jsonObject.has("code")) {
                        mSubListModel.setCode(jsonObject
                                .getString("code"));
                    }
                    subList.add(mSubListModel);
                }
            } else {
                ToolKitModel mToolKitModel = new ToolKitModel();
                mToolKitModel.setName("Not Available");
                subList.add(mToolKitModel);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), "Sorry error occured while getting data", Toast.LENGTH_SHORT).show();
        }
        listtypeAdapter = new ArrayAdapter(getContext(),
                android.R.layout.simple_spinner_item, subList);
        listtypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp_ls_type.setAdapter(listtypeAdapter);
    }

    private boolean validateForm() {
        boolean res = false;
        if (sp_type.getSelectedItemPosition() == 0) {
            Toast.makeText(getActivity(), "Please select Type", Toast.LENGTH_SHORT).show();
            res = false;
        } else if (sp_ls_type.getText().toString().equals("")) {
            Toast.makeText(getActivity(), "Please select material", Toast.LENGTH_SHORT).show();
            res = false;
        } else if (ed_quantity.getText().length() == 0) {
            Toast.makeText(getActivity(), "Please Enter Quantity", Toast.LENGTH_SHORT).show();
            res = false;
        } else if (ed_quantity.getText().toString().startsWith("0")) {
            Toast.makeText(getActivity(), "Quantity can't be 0 or start with 0", Toast.LENGTH_SHORT).show();
            res = false;
        } else
            res = true;
        return res;
    }

    public interface OnCompleteListener {
        public void onComplete(AddToolKitModel model);
    }
}
