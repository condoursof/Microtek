package com.csplmrepair.microtek.ui.service.complaints.pending.inverter;

import static android.view.View.VISIBLE;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.app.AlertDialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.data.model.PartModel;
import com.csplmrepair.microtek.data.model.SaveComplaintResponse;
import com.csplmrepair.microtek.data.model.SolutionModel;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.data.model.VocModel;
import com.csplmrepair.microtek.data.remote.paymentgatway.DoPaymentPreview;
import com.csplmrepair.microtek.databinding.PreviewLayoutBinding;
import com.csplmrepair.microtek.ui.service.complaints.pending.Pending;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.DataSingletonJson;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.loopj.android.http.Base64;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CompalintPerviewFragment extends Fragment implements NewSyncCallback, View.OnClickListener {
    private JSONObject jsonObject;
    private JSONArray jsonArray, jsonArrayP;
    private PreviewLayoutBinding binding;
    RequestQueue requestQueue;
    ComplaintMasterModel complaintMasterModel;
    private String reapir_status = "";
    private JSONArray jsonFaulti;
    private JSONArray jsonArraypna;
    private JSONArray jsonArraypna2;
    DataSync dataSyncService;
    ArrayList<SolutionModel> solList;
    ArrayList<VocModel> pro_LIst;
    ArrayList<Stock> stockList1;
    ArrayList<PartModel> partModelArrayList = new ArrayList<>();
    SharedPrefs sharedPrefs;
    int count = 0;
    ProgressDialog pDialog;
    private PendingEditViewModel viewModel;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.preview_layout, container, false);
        View view = binding.getRoot();

        binding.layoutToolbr.toolbarTitle.setText("Complaint preview");

        initComponent();

        initListener();

        initView();

       // startPay();

        return view;
    }



    private void initImg() {

        try {

            byte[] decodedString = Base64.decode(jsonArray.getJSONObject(0).getString("encodedString3"), Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            binding.serialNumberSRCIV.setImageBitmap(decodedByte);

            byte[] decodedString1 = Base64.decode(jsonArray.getJSONObject(0).getString("encodedString4"), Base64.DEFAULT);
            Bitmap decodedByte1 = BitmapFactory.decodeByteArray(decodedString1, 0, decodedString1.length);
            binding.signImg.setImageBitmap(decodedByte1);

            byte[] decodedString2 = Base64.decode(jsonArray.getJSONObject(0).getString("encodedString"), Base64.DEFAULT);
            Bitmap decodedByte2 = BitmapFactory.decodeByteArray(decodedString2, 0, decodedString2.length);
            binding.img1.setImageBitmap(decodedByte2);

            byte[] decodedString3 = Base64.decode(jsonArray.getJSONObject(0).getString("encodedString1"), Base64.DEFAULT);
            Bitmap decodedByte3 = BitmapFactory.decodeByteArray(decodedString3, 0, decodedString3.length);
            binding.img2.setImageBitmap(decodedByte3);

            byte[] decodedString4 = Base64.decode(jsonArray.getJSONObject(0).getString("encodedString2"), Base64.DEFAULT);
            Bitmap decodedByte4 = BitmapFactory.decodeByteArray(decodedString4, 0, decodedString4.length);
            binding.img3.setImageBitmap(decodedByte4);

            byte[] decodedString5 = Base64.decode(jsonArray.getJSONObject(0).getString("encodedString5"), Base64.DEFAULT);
            Bitmap decodedByte5 = BitmapFactory.decodeByteArray(decodedString5, 0, decodedString5.length);
            binding.img4.setImageBitmap(decodedByte5);


            JSONArray paymentJsonarry = new JSONArray(jsonObject.has("paymentList") ? jsonObject.getString("paymentList") : "");
            if (paymentJsonarry.length() != 0) {
                String payment_mode = paymentJsonarry.getJSONObject(0).getString("payment_mode");
                if (payment_mode.equalsIgnoreCase("By UPI") || payment_mode.equalsIgnoreCase("By Cheque")) {

                    binding.paymentImgLayout.setVisibility(VISIBLE);

                    byte[] decodedStrin;

                    if (payment_mode.equalsIgnoreCase("By UPI")) {
                        binding.paymentImgTitle.setText(R.string.transaction_image);
                        decodedStrin = Base64.decode(jsonArrayP.getJSONObject(0).getString("encodedString_payment"), Base64.DEFAULT);
                    } else {
                        binding.paymentImgTitle.setText(R.string.cheque_image);
                        decodedStrin = Base64.decode(jsonArrayP.getJSONObject(0).getString("encodedString_payment"), Base64.DEFAULT);
                    }

                    Bitmap decodedSt = BitmapFactory.decodeByteArray(decodedStrin, 0, decodedStrin.length);
                    binding.paymentImg.setImageBitmap(decodedSt);

                } else {
                    binding.paymentImgLayout.setVisibility(View.GONE);
                }
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initView() {


        if (getArguments() != null) {
            String data = getArguments().getString("data");
            String dataP = getArguments().getString("dataP");
            String image = getArguments().getString("image");
            String SerialImg = getArguments().getString("serialimg");
            reapir_status = getArguments().getString("reapir_status");

            if (reapir_status != null) {
                if (reapir_status.equalsIgnoreCase("Cancel")) {

                    binding.amcLyout.setVisibility(View.GONE);
                    binding.scmLayot.setVisibility(View.GONE);
                    // binding.batteryMakeLayout.setVisibility(View.GONE);
                    // binding.closeLayout.setVisibility(View.GONE);
                    binding.serviceLayout.setVisibility(View.GONE);
                    binding.paymentLayout.setVisibility(View.GONE);
                    binding.remarkLayout.setVisibility(View.GONE);
                    binding.paymentLayout.setVisibility(View.GONE);
                    binding.imageViewLayout.setVisibility(View.GONE);
                    binding.signLayout.setVisibility(View.GONE);
                    binding.fillAddressLayout.setVisibility(View.GONE);

                }
            }

            try {
                jsonArrayP = new JSONArray(dataP);
                jsonArray = new JSONArray(image);


                jsonObject = new JSONObject(data.toString());
                getJobDetails(jsonObject.getString("job_no"));


                binding.warrVoid.setText(jsonObject.has("warranty_void") ? jsonObject.getString("warranty_void") : "");
                binding.warrVoidReason.setText(jsonObject.has("warranty_void_reason") ? jsonObject.getString("warranty_void_reason") : "");
                binding.gestNo.setText(jsonObject.has("gst_no") ? jsonObject.getString("gst_no") : "");
                binding.dop.setText(jsonObject.has("dop") ? jsonObject.getString("dop") : "");
                binding.serailNo.setText(jsonObject.has("serial_no") ? jsonObject.getString("serial_no") : "");
                binding.model.setText(jsonObject.has("model") ? jsonObject.getString("model") : "");
                binding.warrStatus.setText(jsonObject.has("warranty_status") ? jsonObject.getString("warranty_status") : "");
                binding.problemDetail.setText(jsonObject.has("warranty_status") ? jsonObject.getString("warranty_status") : "");
                binding.electFailure.setText(jsonObject.has("electric_fail_hrs") ? jsonObject.getString("electric_fail_hrs") : "");
                binding.repairStatus.setText(reapir_status);
                binding.scmCode.setText(jsonObject.has("s_c_m") ? jsonObject.getString("s_c_m") : "");
                // binding.faultyReturn.setText (jsonObject.has ("faulty_flag") ? jsonObject.getString ("faulty_flag") : "");
                binding.amcCollect.setText(jsonObject.has("amc_collected") ? jsonObject.getString("amc_collected") : "");
                binding.serviceChrge.setText(jsonObject.has("service_charge") ? jsonObject.getString("service_charge") : "");
                binding.totalRs.setText(jsonObject.has("totalPartAmt") ? jsonObject.getString("totalPartAmt") : "");
                JSONArray paymentJsonarry = new JSONArray(jsonObject.has("paymentList") ? jsonObject.getString("paymentList") : "");
                if (paymentJsonarry.length() != 0) {
                    binding.trNo.setText(paymentJsonarry.getJSONObject(0).getString("trn_no"));
                    binding.crBook.setText(paymentJsonarry.getJSONObject(0).getString("cr_book_no"));
                    binding.crNo.setText(paymentJsonarry.getJSONObject(0).getString("cr_no"));
                    binding.payMode.setText(paymentJsonarry.getJSONObject(0).getString("payment_mode"));
                    binding.trRemark.setText(paymentJsonarry.getJSONObject(0).getString("other_trn_remark"));
                }


                binding.remark.setText(jsonObject.has("remark") ? jsonObject.getString("remark") : "");
                binding.address.setText(jsonObject.has("location_address") ? jsonObject.getString("location_address") : "");
                /******88Close Reason********/

                if (binding.repairStatus.getText().toString().equalsIgnoreCase("Estimation pending Approval")) {
                    binding.serviceLayout.setVisibility(VISIBLE);
                    binding.serviceChrge.setText(jsonObject.has("serviceCharge") ? jsonObject.getString("serviceCharge") : "");
                } else {
                    binding.serviceLayout.setVisibility(View.GONE);
                }

                if (binding.repairStatus.getText().toString().equalsIgnoreCase("Closed")) {
                    binding.serviceLayout.setVisibility(VISIBLE);
                    binding.paymentLayout.setVisibility(VISIBLE);
                    binding.amcLyout.setVisibility(VISIBLE);
                    binding.scmLayot.setVisibility(VISIBLE);
                    binding.batteryMakeLayout.setVisibility(VISIBLE);
                    String options = jsonObject.has("battery_option") ? jsonObject.getString("battery_option") : "";
                    binding.batteryMake.setText(options);
                    if (options.equalsIgnoreCase("Others")) {
                        binding.batteryOtherLayout.setVisibility(VISIBLE);
                        binding.batteryMakeOther.setText(jsonObject.has("other_battery_option") ? jsonObject.getString("other_battery_option") : "");
                    } else {
                        binding.batteryOtherLayout.setVisibility(View.GONE);
                    }
                } else {
                    //  binding.serviceLayout.setVisibility (View.GONE);
                    //binding.paymentLayout.setVisibility (View.GONE);
                    binding.amcLyout.setVisibility(View.GONE);
                    binding.scmLayot.setVisibility(View.GONE);
                    binding.batteryMakeLayout.setVisibility(View.GONE);
                }

                if (!jsonObject.getString("close_reason").equals("")) {
                    binding.closeLayout.setVisibility(VISIBLE);
                    binding.clossReason.setText(jsonObject.has("close_reason") ? jsonObject.getString("close_reason") : "");
                }


                /****Request for Reason********/
                if (!jsonObject.getString("requestForReson").equals("")) {
                    binding.closeText.setText("Request for reason :");
                    binding.closeLayout.setVisibility(VISIBLE);
                    binding.clossReason.setText(jsonObject.has("requestForReson") ? jsonObject.getString("requestForReson") : "");
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        initImg();
    }

    private void initListener() {
        binding.imageView3.setOnClickListener(this);
        binding.backBtn.setOnClickListener(this);
        binding.layoutToolbr.toolbarBack.setOnClickListener(v -> {
            if (getFragmentManager().getBackStackEntryCount() > 0) {
                getFragmentManager().popBackStack();
                return;
            }
        });
        binding.startPayBtn.setOnClickListener(v -> {
            onPayBtnClick();
        });
    }

    private void initComponent() {

        pDialog = new ProgressDialog(getActivity());
        pDialog.setIndeterminate(false);
        pDialog.setCancelable(false);
        pDialog.setMessage("Getting Response....");

        requestQueue = Volley.newRequestQueue(getActivity());
        dataSyncService = new DataSync(getActivity());
        sharedPrefs = new SharedPrefs(getActivity());

        solList = new ArrayList<>();
        pro_LIst = new ArrayList<>();
        stockList1 = new ArrayList<>();

    }


    private void getJobDetails(String jobNo) {
        if (NetUtils.checkConnection(getActivity())) {
           StringRequest request = new StringRequest(Request.Method.GET, SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails + jobNo, response -> {
                Log.d("TAG", "onResponseUpdateR: " + response);

                if (response != null) {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        parseJobDetail(jsonArray);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, error -> {

                Toast.makeText(getActivity(),
                        "No response recieved from server", Toast.LENGTH_LONG).show();
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("usersJSON", jsonArray.toString());
                    return map;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();

        } else {
            Toast.makeText(getActivity(), "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    private void parseJobDetail(JSONArray jsonArray) {

        Log.d("TAG", "parseJobDetailL: " + jsonArray);
        if (jsonArray.length() > 0) {
            for (int i = 0; i < jsonArray.length(); i++) {

                try {

                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    complaintMasterModel = new ComplaintMasterModel();
                    complaintMasterModel.setGst_no(obj.has("gst_no") ? obj.getString("gst_no") : "");
                    complaintMasterModel.setGst_no(obj.has("gst_no") ? obj.getString("gst_no") : "");
                    complaintMasterModel.setCust_id(obj.getString("cust_id"));
                    complaintMasterModel.setJob_no(obj.getString("job_no"));
                    complaintMasterModel.setOpen_date(obj.getString("open_date"));
                    complaintMasterModel.setSerial_no(obj.getString("serial_no"));
                    complaintMasterModel.setAmc_expiry_date(obj.getString("amc_expiry_date"));
                    complaintMasterModel.setAmcid(obj.getString("amcid"));
                    complaintMasterModel.setProblem_detail(obj.getString("problem_detail"));
                    complaintMasterModel.setWarranty_status(obj.getString("warranty_status"));
                    complaintMasterModel.setModel(obj.getString("model"));
                    complaintMasterModel.setProduct_id(obj.getString("product_id"));
                    complaintMasterModel.setStatus(obj.getString("repair_status"));
                    complaintMasterModel.setDop(obj.getString("dop"));
                    complaintMasterModel.setScm(obj.getString("scm"));
                    complaintMasterModel.setUnhapppy_code(obj.getString("unhapppy_code"));
                    complaintMasterModel.setComplaint_remark(obj.getString("complaint_remark"));
                    complaintMasterModel.setModelid(obj.getString("modelid"));
                    complaintMasterModel.setName(obj.getString("name"));
                    complaintMasterModel.setContact_no(obj.getString("contact_no"));
                    complaintMasterModel.setAlternate_contact(obj.getString("alternate_contact"));
                    complaintMasterModel.setResidence_number(obj.getString("residence_number"));
                    complaintMasterModel.setAddress1(obj.getString("address1"));
                    complaintMasterModel.setCity(obj.getString("city"));
                    complaintMasterModel.setState(obj.getString("state"));
                    complaintMasterModel.setPincode(obj.getString("pincode"));
                    complaintMasterModel.setSr_img_path(obj.getString("sr_img_path"));

                    binding.JOB.setText(complaintMasterModel.getJob_no());
                    binding.NAME1.setText(complaintMasterModel.getName());
                    binding.PHONE1.setText(complaintMasterModel.getContact_no());
                    binding.residenceNumber.setText(complaintMasterModel.getResidence_number());
                    binding.address1.setText(complaintMasterModel.getAddress1());
                    binding.problemDetail.setText(complaintMasterModel.getProblem_detail());

                    SolusitonMaster();
                    ProblemMaster();

                    if(!reapir_status.equalsIgnoreCase("81")){
                       PartMaster();
                    }

                    getStock(complaintMasterModel.getModelid(), complaintMasterModel.getJob_no());

                    if (pDialog.isShowing()){
                        pDialog.dismiss();
                    }

                    if (!complaintMasterModel.getSr_img_path().isEmpty()) {
                        Picasso.get()
                                .load("https://microtek.cancrm.in/" + complaintMasterModel.getSr_img_path())
                                .into(binding.serialNumberSRCIV);
                    }

                }
                catch (JSONException e) {
                    if (pDialog.isShowing()) {
                        pDialog.dismiss();
                    }
                }
            }
        }
    }

    private void AddViewLayout(String faulti, int positio) {
        LinearLayout linearLayout = (LinearLayout) getActivity().getLayoutInflater().inflate(R.layout.preview_faulti_layout, null);
        LinearLayout problemLayout, SolutionLayout;
        problemLayout = linearLayout.findViewById(R.id.problem_lyout);
        SolutionLayout = linearLayout.findViewById(R.id.solution_lyout);
        TextView partname = linearLayout.findViewById(R.id.partname);
        TextView part_price = linearLayout.findViewById(R.id.part_price);
        TextView qty = linearLayout.findViewById(R.id.qty);
        TextView solution_given = linearLayout.findViewById(R.id.solution_given);
        TextView Problem_Observed = linearLayout.findViewById(R.id.Problem_Observed);
        LinearLayout pcblayout = linearLayout.findViewById(R.id.pcb_lyout);
        TextView pcb_repairable = linearLayout.findViewById(R.id.pcb_repairable);
        LinearLayout rev_cus_faulty_layout = linearLayout.findViewById(R.id.rev_cus_faulty_layout);
        LinearLayout customer_faulty_layout = linearLayout.findViewById(R.id.customer_faulty_layout);
        TextView cus_faulty = linearLayout.findViewById(R.id.cus_faulty);
        TextView rev_cus_faulty = linearLayout.findViewById(R.id.rev_cus_faulty);
        LinearLayout faulty_part_return_layout = linearLayout.findViewById(R.id.faulty_part_return_layout);
        TextView faulty_return = linearLayout.findViewById(R.id.faulty_return);


        if (faulti.equalsIgnoreCase("faulti")) {
            problemLayout.setVisibility(VISIBLE);
            SolutionLayout.setVisibility(VISIBLE);
            customer_faulty_layout.setVisibility(VISIBLE);
            if (binding.warrStatus.getText().toString().equalsIgnoreCase("OUT")) {
                faulty_part_return_layout.setVisibility(VISIBLE);
                try {
                    if (jsonFaulti.length() != 0) {
                        faulty_return.setText(jsonFaulti.getJSONObject(positio).getString("faulty_flag"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }

        try {
            if (jsonFaulti.length() != 0) {
                for (int i = 0; i < pro_LIst.size(); i++) {
                    try {
                        if (jsonFaulti.getJSONObject(positio).getString("voc_code").equals(pro_LIst.get(i).getVoc_code())) {
                            Problem_Observed.setText(pro_LIst.get(i).getDetails());

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
                for (int i = 0; i < solList.size(); i++) {
                    try {
                        if (jsonFaulti.getJSONObject(positio).getString("solution_code").equals(solList.get(i).getSolutioncode())) {
                            solution_given.setText(solList.get(i).getSolution());

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }

                for (int i = 0; i < stockList1.size(); i++) {
                    try {
                        if (jsonFaulti.getJSONObject(positio).getString("part_code").equals(stockList1.get(i).getPartcode())) {

                            partname.setText(stockList1.get(i).toString());
                            part_price.setText(jsonFaulti.getJSONObject(positio).getString("part_price"));
                            qty.setText(jsonFaulti.getJSONObject(positio).getString("qty"));
                            cus_faulty.setText(jsonFaulti.getJSONObject(positio).getString("customer_faulty"));

                            if (cus_faulty.getText().toString().equalsIgnoreCase("Different")) {
                                rev_cus_faulty_layout.setVisibility(VISIBLE);
                                rev_cus_faulty.setText(jsonFaulti.getJSONObject(positio).getString("receving_cus_faulty"));
                            } else {
                                rev_cus_faulty_layout.setVisibility(View.GONE);
                            }

                            //part_price.setText (stockList1.get (i).getPrice ());
                            // qty.setText (jsonFaulti.getJSONObject (positio).getString ("qty"));

                            try {
                                if (jsonFaulti.getJSONObject(positio).getString("pcb_repairable").equals("")) {
                                    pcblayout.setVisibility(View.GONE);
                                } else {
                                    pcblayout.setVisibility(VISIBLE);
                                    pcb_repairable.setText(jsonFaulti.getJSONObject(positio).getString("pcb_repairable"));
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (jsonArraypna.length() != 0) {
                for (int i = 0; i < partModelArrayList.size(); i++) {
                    try {
                        if (jsonArraypna.getJSONObject(positio).getString("partcode").equals(partModelArrayList.get(i).getPartcode())) {
                            partname.setText(partModelArrayList.get(i).toString());
                            part_price.setText(partModelArrayList.get(i).getSaleprice());
                            qty.setText("1");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }


            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {

            if (jsonArraypna2.length() != 0) {
                for (int i = 0; i < partModelArrayList.size(); i++) {
                    try {
                        if (jsonArraypna2.getJSONObject(positio).getString("partcode").equals(partModelArrayList.get(i).getPartcode())) {
                            partname.setText(partModelArrayList.get(i).toString());
                            part_price.setText(partModelArrayList.get(i).getSaleprice());
                            qty.setText("1");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }


            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        binding.faultLayout.addView(linearLayout);

    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
      /*  if (apiNumber == 9) {
            Log.d ("TAG", "onAPIResponse: " + apiNumber);
            updateSolutionMAster (response);
        }
        if (apiNumber == 10) {
            Log.d ("TAG", "onAPIResponse: " + apiNumber);
            updateVocMAster (response);
        }
        if (apiNumber == 15) {
            updatePartMAster (response);
        }*/
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {}

    private void SolusitonMaster() {
        JsonArrayRequest jsonObjectRequest = new
                JsonArrayRequest(Request.Method.GET,SharedPere.Companion.getBaseUrl()+WebApi.GET_SOLUTION + complaintMasterModel.getProduct_id(),
                response -> {
                    try {
                        Log.d("TAG", "onAPIResponseEngStockMaster: " + response);
                        updateSolutionMAster(response);
                    } catch (Exception es) {
                        es.printStackTrace();
                    }
                }, error -> {
        });
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(jsonObjectRequest);
        requestQueue.getCache().clear();
    }

    public void updateSolutionMAster(JSONArray arr) {

        if (arr.length() > 0) {

            try {
                System.out.println(arr.length());
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        SolutionModel solutionModel = new SolutionModel();
                        JSONObject obj = (JSONObject) arr.get(i);
                        solutionModel.set_id(obj.has("_id") ? obj.getString("_id") : "");
                        solutionModel.setSolution(obj.has("solution") ? obj.getString("solution") : "");
                        solutionModel.setSolutioncode(obj.has("solutioncode") ? obj.getString("solutioncode") : "");
                        solutionModel.setPart_replace(obj.has("part_replace") ? obj.getString("part_replace") : "");
                        solutionModel.setProduct_cat(obj.has("product_cat") ? obj.getString("product_cat") : "");
                        solutionModel.setProduct_id(obj.has("product_id") ? obj.getString("product_id") : "");
                        solList.add(solutionModel);
                    }
                    Log.d("TAG", "updateSolutionMAster: " + solList.size());
                }
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();

            }
        }

    }

    private void ProblemMaster() {
        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.GET,SharedPere.Companion.getBaseUrl()+WebApi.GET_VOC + complaintMasterModel.getProduct_id(),
                response -> {
                    try {
                        Log.d("TAG", "onAPIResponseEngStockMaster: " + response);
                        updateVocMAster(response);
                    } catch (Exception es) {
                        es.printStackTrace();
                    }
                }, error -> {
        });
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(jsonObjectRequest);
        requestQueue.getCache().clear();
    }

    public void updateVocMAster(JSONArray arr) {
        if (arr.length() > 0) {
            try {
                System.out.println(arr.length());
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        String _id = obj.has("id") ? obj.getString("id") : "";
                        String voc_code = obj.has("symp_code") ? obj.getString("symp_code") : "";
                        String details = obj.has("details") ? obj.getString("details") : "";
                        VocModel vocModel = new VocModel();
                        vocModel.setId(_id);
                        vocModel.setVoc_code(voc_code);
                        vocModel.setDetails(details);
                        pro_LIst.add(vocModel);
                    }
                }
            } catch (JSONException e) {
                Toast.makeText(getActivity(), "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void getStock(String model_id, String job1) {
        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.GET,SharedPere.Companion.getBaseUrl()+WebApi.getStockModelWise + sharedPrefs.getEngId() + "&model_id=" + model_id + "&job_no=" + job1 + "&serial_no=" + binding.serailNo.getText().toString(),
                response -> {
                    try {
                        updateStockMaster(response);
                    } catch (Exception es) {
                       Log.d("TAG", "onAPIResponseEngStockMaster: " + es.getMessage());
                    }
                }, error -> {
        });
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(jsonObjectRequest);
        requestQueue.getCache().clear();
    }

    private void updateStockMaster(JSONArray jsonArray) {
        stockList1.clear();
        Stock stock1 = new Stock();
        stock1.setPartname("Please Select");
        stock1.setPartSerial("");
        stockList1.add(stock1);
        if (jsonArray.length() != 0) {
            try {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonStock = jsonArray.getJSONObject(i);
                    String partcode = jsonStock.getString("partcode");
                    String partname = jsonStock.getString("partname");
                    String price = jsonStock.getString("sale_price");
                    String FreshQty = jsonStock.getString("Fresh Qty");
                    String FaultyQty = jsonStock.getString("Faulty Qty");
                    String stock_report_link = jsonStock.has("stock_report_link") ? jsonStock.getString("stock_report_link") : "";
                    String part_searilized = jsonStock.has("part_searilized") ? jsonStock.getString("part_searilized") : "";
                    String part_group = jsonStock.has("part_group") ? jsonStock.getString("part_group") : "";
                    Stock stock = new Stock();
                    stock.setPartcode(partcode);
                    stock.setPartname(partname);
                    stock.setPrice(price);
                    stock.setFreshQty(FreshQty);
                    stock.setFaultyQty(FaultyQty);
                    stock.setStock_report_link(stock_report_link);
                    stock.setPartSerial(part_searilized);
                    stock.setHoldQty("0");
                    stock.setPart_group(part_group);
                    stockList1.add(stock);
                }
            } catch (JSONException e) {
                Toast.makeText(getActivity(), "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            // Toast.makeText(PendingEdit.this, "No data in Stock", Toast.LENGTH_SHORT).show();
        }

    }

    private void PartMaster() {
        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.GET,SharedPere.Companion.getBaseUrl()+WebApi.GET_PART + complaintMasterModel.getModelid(),
                response -> {
                    try {
                        updatePartMAster(response);
                    } catch (Exception es) {
                    }
                }, error -> {
        });
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(jsonObjectRequest);
        requestQueue.getCache().clear();
    }

    public void updatePartMAster(JSONArray arr) {

        partModelArrayList.clear();
        PartModel partModel1 = new PartModel();
        partModel1.setPartname("Please Select");
        partModelArrayList.add(partModel1);
        if (arr.length() > 0) {
            try {
                System.out.println(arr.length());
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        PartModel partModel = new PartModel();
                        partModel.setPartid(obj.get("partid").toString());
                        partModel.setPartname(obj.get("partname").toString());
                        partModel.setProductid(obj.get("productid").toString());
                        partModel.setPartcode(obj.get("partcode").toString());
                        partModel.setSaleprice(obj.get("saleprice").toString());
                        partModel.setStatus(obj.get("status").toString());
                        partModel.setModelid(obj.getString("modelid"));
                        partModel.setServicecost(obj.getString("servicecost"));
                        partModel.setAlternate_partcode(obj.getString("alternate_partcode"));
                        if (partModel.getModelid().equals(complaintMasterModel.getModelid())) {
                            partModelArrayList.add(partModel);
                        }
                    }
                    Log.d("TAG", "updatePartMAsterSize: " + partModelArrayList.size());
                }
                jsonFaulti = new JSONArray(jsonObject.getString("faultRepairList"));
                if (jsonFaulti.length() != 0) {
                    for (int i = 0; i < jsonFaulti.length(); i++) {
                        AddViewLayout("faulti", i);
                    }
                }
                jsonArraypna = new JSONArray(jsonObject.getString("pnaList"));
                if (jsonArraypna.length() != 0) {
                    for (int i = 0; i < jsonArraypna.length(); i++) {
                        AddViewLayout("pna", i);
                    }
                }
                jsonArraypna2 = new JSONArray(jsonObject.getString("epList"));
                if (jsonArraypna2.length() != 0) {
                    for (int i = 0; i < jsonArraypna2.length(); i++) {
                        AddViewLayout("pna", i);
                    }
                }
            }
            catch (JSONException e) {
                Log.d("TAG", "updatePartMAster: " + e.getMessage());
               // Toast.makeText(getActivity(), "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }

    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.imageView3) {

            if (count == 0) {
                count = 1;
                saveBtnGONE(true);
                postClosedImagesData(jsonArray, jsonObject, jsonArrayP);

            }

        } else if (v.getId() == R.id.back_btn) {
            if (getFragmentManager().getBackStackEntryCount() > 0) {
                getFragmentManager().popBackStack();
                return;
            }
        }
    }


    private void saveBtnGONE(boolean b) {

        if (b) {
            binding.imageView3.setVisibility(View.GONE);
            binding.saveBtnPd.setVisibility(View.VISIBLE);

        } else {
            binding.imageView3.setVisibility(View.VISIBLE);
            binding.saveBtnPd.setVisibility(View.GONE);
        }
    }

    private void postClosedData(JSONObject map) {

        if (NetUtils.checkConnection(getActivity())) {

            JSONArray jsonArray = new JSONArray();

            try{

                jsonArray.put(map);

                StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.SAVE_COMPLAINT1 + sharedPrefs.getEngId(), response ->
                {

                    if (response != null)
                    {
                        try {

                            if (pDialog.isShowing())
                                pDialog.dismiss();

                            JSONArray jsonArray1 = new JSONArray(response);

                            for (int i = 0; i < jsonArray1.length(); i++) {
                                JSONObject jsonObject = jsonArray1.getJSONObject(i);


                                if (jsonObject.has("status") && !jsonObject.isNull("status")) {

                                    String status =  jsonObject.getString("status");

                                    if (status.equals("1")) {

                                        Toast.makeText(getActivity(), "Complaint Saved Successfully", Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(getActivity(), Pending.class);
                                        startActivity(intent);
                                        getActivity().finish();
                                        FragmentManager fragment = getFragmentManager();
                                        if (fragment.getBackStackEntryCount() > 0) {
                                            fragment.popBackStack();
                                            getActivity().finish();
                                        }

                                    }
                                    else {
                                        Toast.makeText(getActivity(),"Failed to save with staus="+ status, Toast.LENGTH_SHORT).show();
                                        count = 0;
                                        saveBtnGONE(false);
                                    }
                                }
                                else {
                                    Toast.makeText(getActivity(), "Status is not present", Toast.LENGTH_SHORT).show();
                                    count = 0;
                                    saveBtnGONE(false);
                                }


                            }
                        }
                        catch (JSONException e) {

                            showResponse("Please try Again", " Error:"+ e.getMessage());

                            FragmentManager fragment = getFragmentManager();
                            if (fragment.getBackStackEntryCount() > 0) {
                                fragment.popBackStack();
                                getActivity().finish();
                            }

                            saveBtnGONE(false);
                        }
                    }
                    else {
                        Toast.makeText(getContext(), "Please try again later( No response yet. ) ", Toast.LENGTH_SHORT).show();
                        count = 0;
                        saveBtnGONE(false);
                    }

                },error -> {

                    Toast.makeText(getContext(), "Save Request Failed: e="+error.getMessage(), Toast.LENGTH_SHORT).show();

                    binding.imageView3.setClickable(true);

                    if (pDialog!=null && pDialog.isShowing()) pDialog.dismiss();

                    saveBtnGONE(false);


                }) {
                    @Override
                    protected Map<String, String> getParams() {
                        HashMap<String, String> map = new HashMap<>();
                        map.put("usersJSON", jsonArray.toString());
                        return map;
                    }
                };
                request.setRetryPolicy(new DefaultRetryPolicy(
                        0,
                        -1,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                requestQueue.add(request);


            } catch (Exception e) {
                Toast.makeText(getActivity(), "Unable to save,"+e.getMessage(), Toast.LENGTH_SHORT).show();
            }



        }
        else {
            Toast.makeText(getActivity(), "Please Connect to internet", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
        }
    }

    public void showResponse(String title,String msg) {

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setMessage(msg)
                .setCancelable(false).setPositiveButton("OK", (dialog, id) -> dialog.cancel());
        AlertDialog alert = builder.create();
        // Setting the title manually
        alert.setTitle(title);
        alert.show();
    }

    private void postClosedImagesData(JSONArray map, JSONObject jsonObject, JSONArray jsonArrayP) {

        if (NetUtils.checkConnection(getActivity())) {

            pDialog.show();

            StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.IMAGE_UPLOAD_P, response -> {
                postClosedImagesData(map, jsonObject);
                Toast.makeText(getActivity(), "Payment Image Saved", Toast.LENGTH_SHORT).show();
            }, error -> {

                count = 0;

                Toast.makeText(getActivity(), "Unable to upload image", Toast.LENGTH_LONG).show();

                if (pDialog.isShowing()) {
                    pDialog.dismiss();
                }

                saveBtnGONE(false);

            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("ImageUpload", jsonArrayP.toString());
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    0,
                    -1,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {
            saveBtnGONE(false);
            Toast.makeText(getActivity(), "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    private void postClosedImagesData(JSONArray map, JSONObject jsonObject) {
        if (NetUtils.checkConnection(getActivity())) {

            pDialog.show();

            StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.IMAGE_UPLOAD, response -> {
                //saveRequest();
                if(jsonObject!=null){
                    postClosedData(jsonObject);
                }
                else{
                    Toast.makeText(getActivity(), "Unable to request with this data", Toast.LENGTH_LONG).show();
                }

                Toast.makeText(getActivity(), "Img Saved", Toast.LENGTH_SHORT).show();
            }, error -> {

                count = 0;

                Toast.makeText(getActivity(),
                        "Unable to upload image", Toast.LENGTH_LONG).show();
                if (pDialog.isShowing()) {
                    pDialog.dismiss();
                }

                saveBtnGONE(false);

            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("ImageUpload", map.toString());
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    0,
                    -1,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {
            Toast.makeText(getActivity(), "Please Connect to internet", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
        }
    }


    private void onPayBtnClick(){



        Intent intent = new Intent(getActivity(), DoPaymentPreview.class);
        intent.putExtra("name",binding.NAME1.getText().toString());
        intent.putExtra("mobile",complaintMasterModel.getContact_no());
        intent.putExtra("jobNo",complaintMasterModel.getJob_no());
        intent.putExtra("paymentMode","");
        intent.putExtra("customerId",complaintMasterModel.getCust_id());
        intent.putExtra("total_amt",binding.totalRs.getText().toString());
        intent.putExtra("additional_amt","");

        startActivityForResult(intent, Constant.PENDING_RETURN);

       /* FragmentManager fragment = getFragmentManager();
        if (fragment.getBackStackEntryCount() > 0) {
            fragment.popBackStack();
            getActivity().finish();
        }

        getActivity().finish();*/
    }
}