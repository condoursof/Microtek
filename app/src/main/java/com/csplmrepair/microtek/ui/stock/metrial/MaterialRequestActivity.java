package com.csplmrepair.microtek.ui.stock.metrial;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModel;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.AddToolKitModel;
import com.csplmrepair.microtek.databinding.ToolkitactivityBinding;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.utils.toolKitRequest.AdapterCallback;
import com.csplmrepair.microtek.ui.utils.toolKitRequest.ToolKitDialog;
import com.csplmrepair.microtek.ui.utils.toolKitRequest.ToolKitListAdapter;
import com.csplmrepair.microtek.ui.utils.toolKitRequest.ViewToolKitActivity;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class MaterialRequestActivity extends BaseActivity<ToolkitactivityBinding, ViewModel> implements ToolKitDialog.OnCompleteListener, AdapterCallback {

    Button btn_addtoolkit, btn_submit;
    LinearLayout header;
    RecyclerView toolkit_recycler_view;
    ArrayList<AddToolKitModel> mAddToolKitList = new ArrayList<> ();
    ToolKitListAdapter arrayAdapter;
    RequestQueue requestQueue;
    ProgressDialog prgDialog;
    SharedPrefs sp;
    String TAG = "MaterialReq";
    private ToolkitactivityBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding = getBind();

        Window window = getWindow ();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor (Color.parseColor ("#173584"));
        ImageView toolbar_back = findViewById (R.id.toolbar_back);
        toolbar_back.setOnClickListener (view -> onBackPressed ());
        ImageView receiveStockView = findViewById (R.id.toolbar_view);
        receiveStockView.setVisibility (View.VISIBLE);
        prgDialog = new ProgressDialog (MaterialRequestActivity.this, R.style.Custom);
        receiveStockView.setOnClickListener (view -> intent (ViewToolKitActivity.class));
        TextView toolbar_title = findViewById (R.id.toolbar_title);
        toolbar_title.setText ("Material Request");
        btn_addtoolkit = findViewById (R.id.btn_addtoolkit);
        btn_submit = findViewById (R.id.btn_submit);
        header = findViewById (R.id.header);
        toolkit_recycler_view = findViewById (R.id.toolkit_recycler_view);
        toolkit_recycler_view.setLayoutManager (new LinearLayoutManager (this));
        sp = new SharedPrefs (this);
        btn_addtoolkit.setOnClickListener (view -> {
            FragmentManager fm = getSupportFragmentManager ();
            ToolKitDialog editNameDialogFragment = ToolKitDialog.newInstance ("Some Title");
            editNameDialogFragment.show (fm, "fragment_edit_name");
        });
        btn_submit.setOnClickListener (view -> {
            if (mAddToolKitList.size () > 0) {
                JSONArray jsonArray = new JSONArray ();
                for (int i = 0; i < mAddToolKitList.size (); i++) {
                    JSONObject jsonObject = new JSONObject ();
                    try {
                        jsonObject.put ("type", mAddToolKitList.get (i).getType ());
                        jsonObject.put ("spare", mAddToolKitList.get (i).getSubTypeCode ());
                        jsonObject.put ("qty", mAddToolKitList.get (i).getQty ());
                    } catch (JSONException e) {
                        e.printStackTrace ();
                    }
                    jsonArray.put (jsonObject);
                }
                btn_submit.setVisibility (View.GONE);
                sendToServer (jsonArray);
            }
        });
    }

    public void sendToServer(JSONArray jsonArray) {
        btn_submit.setVisibility (View.GONE);
        if (NetUtils.checkConnection (this)) {
            prgDialog.show ();
            requestQueue = Volley.newRequestQueue (MaterialRequestActivity.this);
            String url = SharedPere.Companion.getBaseUrl()+WebApi.GET_SPARE_TOOL + sp.getEngId ();

            StringRequest stringRequest = new StringRequest (
                    Request.Method.POST,
                    url,
                    response -> {
                        try {

                            JSONArray jsonResponse = new JSONArray (response);

                            if (jsonResponse.length () != 0) {

                                for (int i = 0; i < jsonResponse.length (); i++) {
                                    JSONObject jsonObject = jsonResponse.getJSONObject (i);
                                    if (jsonObject.has ("err_flag") && jsonObject.getString ("err_flag").equalsIgnoreCase ("0")) {
                                        prgDialog.dismiss ();
                                        if (jsonObject.has ("challanno")) {
                                            String str_id = jsonObject
                                                    .getString ("challanno");
                                            AlertDialog alert;
                                            final AlertDialog.Builder builder = new AlertDialog.Builder (MaterialRequestActivity.this);
                                            builder.setMessage (jsonObject.getString ("msg") + " Your Reference id: " + str_id).setCancelable (false).setPositiveButton ("OK", (dialog, which) -> {
                                                dialog.cancel ();
                                                finish ();
                                            });
                                            alert = builder.create ();
                                            alert.setTitle ("Success alert!!!");
                                            alert.show ();
                                        } else {
                                            btn_submit.setVisibility (View.VISIBLE);
                                            Toast.makeText (this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
                                            finish ();
                                        }
                                    } else {
                                        btn_submit.setVisibility (View.VISIBLE);
                                        Toast.makeText (this, jsonObject.getString ("msg"), Toast.LENGTH_SHORT).show ();
                                    }
                                }
                            } else {
                                btn_submit.setVisibility (View.VISIBLE);
                                Toast.makeText (this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
                                finish ();
                            }
                        } catch (Exception e) {
                            btn_submit.setVisibility (View.VISIBLE);
                            e.printStackTrace ();
                            Toast.makeText (this, "Somthing went Wrong!!!", Toast.LENGTH_SHORT).show ();
                            finish ();
                        }
                    },
                    error -> {
                        // Do something when get error
                        btn_submit.setVisibility (View.VISIBLE);
                        prgDialog.dismiss ();
                        requestQueue.stop ();
                        Toast.makeText (MaterialRequestActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
                    }
            ) {
                @Override
                protected Response<String> parseNetworkResponse(NetworkResponse response) {
                    if (response.headers == null) {
                        // cant just set a new empty map because the member is final.
                        response = new NetworkResponse (
                                response.statusCode,
                                response.data,
                                Collections.<String, String>emptyMap (), // this is the important line, set an empty but non-null map.
                                response.notModified,
                                response.networkTimeMs);
                    }
                    return super.parseNetworkResponse (response);
                }

                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map = new HashMap<> ();
                    map.put ("usersJSON", jsonArray.toString ());
                    return map;
                }
            };
            stringRequest.setRetryPolicy (new DefaultRetryPolicy (
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add (stringRequest);
            requestQueue.getCache ().clear ();
        } else
            Toast.makeText (this, "Please Check Your Internet Connection!!!", Toast.LENGTH_SHORT).show ();
    }

    public void intent(Class<?> cls) {
        Intent i = new Intent (this, cls);
        startActivity (i);
    }

    @Override
    public void onComplete(AddToolKitModel model) {
        mAddToolKitList.add (model);
        if (mAddToolKitList.size () > 0) {
            btn_submit.setVisibility (View.VISIBLE);
            header.setVisibility (View.VISIBLE);
            setRecyclerViewAdapter (mAddToolKitList);
        } else {
            btn_submit.setVisibility (View.GONE);
            header.setVisibility (View.GONE);
        }
    }

    public void setRecyclerViewAdapter(ArrayList<AddToolKitModel> arrayList) {
        ArrayList<AddToolKitModel> recyclearList = new ArrayList ();
        recyclearList.addAll (arrayList);
        Log.d (TAG, "setRecyclerViewAdapter: " + arrayList.get (0).getSpare ());
        Log.d (TAG, "setRecyclerViewAdapter: " + recyclearList.toString ());
        arrayAdapter = new ToolKitListAdapter (recyclearList, R.layout.toolkitlistadapter, this, this);
        toolkit_recycler_view.setAdapter (arrayAdapter);
    }

    @Override
    public void onClickCallback(View view, AddToolKitModel itemModel) {

    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ToolkitactivityBinding getViewBinding() {
        return ToolkitactivityBinding.inflate (getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}