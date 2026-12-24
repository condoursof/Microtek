package com.csplmrepair.microtek.ui.service;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.ui.navdrawer.InvoiceList;
import com.csplmrepair.microtek.ui.service.amc.approval.AMCApprovalPending;
import com.csplmrepair.microtek.ui.service.amc.close.AMCClosed;
import com.csplmrepair.microtek.ui.service.amc.AMCPending;
import com.csplmrepair.microtek.ui.service.complaints.approval.ApprovalPendingList;
import com.csplmrepair.microtek.ui.service.complaints.close.ClosedList;
import com.csplmrepair.microtek.ui.service.complaints.pending.Pending;
import com.csplmrepair.microtek.ui.service.installation.close.InstallClosedList;
import com.csplmrepair.microtek.ui.service.installation.pending.InstallPendingList;
import com.csplmrepair.microtek.ui.service.amc.NewAmcActivity;
import com.csplmrepair.microtek.ui.service.complaints.pna.PNAActivity;
import com.csplmrepair.microtek.ui.service.complaints.pending.Pending;
import com.csplmrepair.microtek.ui.service.trc.TrcRepairWebActivity;
import com.csplmrepair.microtek.ui.service.trc.TrcWebActivity;
import com.csplmrepair.microtek.ui.service.installation.approval.InstallApprovalPendingList;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.utils.GlideUtils;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.service.complaints.cencal.CancelPendingActivity;
import com.csplmrepair.microtek.ui.service.installation.cancel.InstallationCancelPendingActivity;
import com.csplmrepair.microtek.ui.service.complaints.doprequestapproval.DopRAPList;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ServicesFragment extends Fragment {
    View rootView;
    LinearLayout complaint_pending, complaint_approvalPending, complaint_closed, trc_container,
            installation_closed, installationApprovalPendingLty, installation_pending,
            pnaLayout, rpl_approved_lty;
    TextView pending_jobs,installationApprovalPendinCount, closed_jobs, pfa_jobs, pending_install, closed_install, amc_jobs,approvalPendingAMCCount, amc_closed_jobs, pna_jobs, new_amc_job,rpl_job_count_tv;
    RelativeLayout trc_layout1,trc_layout,new_amc_layout,complaint_amc_closed,complaint_amc_pending,approvalPendingAMCLayout;


    LinearLayout  installation_cencel_pending_lty,comp_cancel_pending_lty;
    TextView cancel_pending_install_count,comp_cancel_pending_count,priorityjobs;
    ProgressDialog pd;
    private ViewPager2 viewPager;
    private Handler sliderHandler = new Handler(Looper.getMainLooper());
    private Runnable sliderRunnable;
    LinearLayout dotsLayout,prioritypending;
    View[] dots;

    FloatingActionButton fabAdd;
    SharedPrefs sharedPrefs;
    ImageView imgIcon,image_rpl,comp_closed,cancel_pending,comp_approval,pna_img,amc_pending,amc_closed,
            amc_approval,pending_inst,closed_inst,approve_inst,amc_new,priorityIcon,imgFrt;

    private RequestQueue requestQueue;

    public ServicesFragment(){}

    public View onCreateView(LayoutInflater inflater, ViewGroup container, final Bundle savedInstanceState) {

        rootView = inflater.inflate(R.layout.fragment_services, container, false);

        complaint_pending = rootView.findViewById(R.id.complaint_pending);
        new_amc_layout = rootView.findViewById(R.id.new_amc_layout);
        approvalPendingAMCLayout = rootView.findViewById(R.id.approvalPendingAMCLayout);
        new_amc_job = rootView.findViewById(R.id.new_amc_job);
        rpl_job_count_tv = rootView.findViewById(R.id.rpl_job_count_tv);
        complaint_closed = rootView.findViewById(R.id.complaint_closed);
        trc_layout = rootView.findViewById(R.id.trc_layout);
        trc_container = rootView.findViewById(R.id.trc_container);
        trc_layout1 = rootView.findViewById(R.id.trc_layout1);
        complaint_approvalPending = rootView.findViewById(R.id.complaint_approvalPending);
        installation_pending = rootView.findViewById(R.id.installation_pending);
        installation_closed = rootView.findViewById(R.id.installation_closed);
        installationApprovalPendingLty = rootView.findViewById(R.id.installationApprovalPendingLty);
        installationApprovalPendinCount = rootView.findViewById(R.id.installationApprovalPendinCount);
        complaint_amc_pending = rootView.findViewById(R.id.complaint_amc_pending);
        complaint_amc_closed = rootView.findViewById(R.id.complaint_amc_closed);
        pnaLayout = rootView.findViewById(R.id.pnaLayout);
        closed_install = rootView.findViewById(R.id.closed_install);
        pending_install = rootView.findViewById(R.id.pending_install);
        pfa_jobs = rootView.findViewById(R.id.pfa_jobs);
        fabAdd = rootView.findViewById(R.id.fabAdd);
        closed_jobs = rootView.findViewById(R.id.closed_jobs);
        pending_jobs = rootView.findViewById(R.id.pending_jobs);
        amc_jobs = rootView.findViewById(R.id.amc_jobs);
        approvalPendingAMCCount = rootView.findViewById(R.id.approvalPendingAMCCount);
        pna_jobs = rootView.findViewById(R.id.pna_jobs);
        rpl_approved_lty = rootView.findViewById(R.id.rpl_approved_lty);
        comp_cancel_pending_lty = rootView.findViewById(R.id.comp_cancel_pending_lty);
        cancel_pending_install_count = rootView.findViewById(R.id.cancel_pending_install_count);
        installation_cencel_pending_lty = rootView.findViewById(R.id.installation_cencel_pending_lty);
        comp_cancel_pending_count = rootView.findViewById(R.id.comp_cancel_pending_count);
        amc_closed_jobs = rootView.findViewById(R.id.amc_closed_jobs);
        imgIcon = rootView.findViewById(R.id.imgIcon);
        image_rpl = rootView.findViewById(R.id.image_rpl);
        comp_closed = rootView.findViewById(R.id.comp_closed);
        cancel_pending = rootView.findViewById(R.id.cancel_pending);
        comp_approval = rootView.findViewById(R.id.comp_approval);
        pna_img = rootView.findViewById(R.id.pna_img);
        imgFrt = rootView.findViewById(R.id.imgFrt);
        amc_pending = rootView.findViewById(R.id.amc_pending);
        amc_closed = rootView.findViewById(R.id.amc_closed);
        amc_approval = rootView.findViewById(R.id.amc_approval);
        pending_inst = rootView.findViewById(R.id.pending_inst);
        closed_inst = rootView.findViewById(R.id.closed_inst);
        approve_inst = rootView.findViewById(R.id.approve_inst);
        amc_new = rootView.findViewById(R.id.amc_new);
        prioritypending = rootView.findViewById(R.id.priority_pending);
        priorityIcon = rootView.findViewById(R.id.priorityIcon);
        priorityjobs =rootView.findViewById(R.id.priority_jobs);

        GlideUtils.loadGif(requireContext(),imgIcon, R.drawable.comp_pending_gif);
        GlideUtils.loadGif(requireContext(),image_rpl, R.drawable.rpl_gif);
        GlideUtils.loadGif(requireContext(),comp_closed, R.drawable.closed_gif);
        GlideUtils.loadGif(requireContext(),cancel_pending, R.drawable.cancel_pending_gif);
        GlideUtils.loadGif(requireContext(),comp_approval, R.drawable.approval_gif);
        GlideUtils.loadGif(requireContext(),pna_img, R.drawable.pna_gif);
        GlideUtils.loadGif(requireContext(),amc_pending, R.drawable.cancel_pending_gif);
        GlideUtils.loadGif(requireContext(),amc_closed, R.drawable.amc_closed_gif);
        GlideUtils.loadGif(requireContext(),amc_approval, R.drawable.rpl_gif);
        GlideUtils.loadGif(requireContext(),pending_inst, R.drawable.approval_gif);
        GlideUtils.loadGif(requireContext(),closed_inst, R.drawable.closed_gif);
        GlideUtils.loadGif(requireContext(),approve_inst, R.drawable.pending_gif);
        GlideUtils.loadGif(requireContext(),amc_new, R.drawable.pna_gif);
        GlideUtils.loadGif(requireContext(),priorityIcon,R.drawable.pna_gif);
        GlideUtils.loadGif(requireContext(),imgFrt,R.drawable.approval_gif);


        sharedPrefs = new SharedPrefs(getContext());
        viewPager = rootView.findViewById(R.id.viewPager);
        dotsLayout = rootView.findViewById(R.id.dotsLayout);

        List<Integer> images = new ArrayList<>();
        images.add(R.drawable.microtek_4);
        images.add(R.drawable.microtek_1);
        images.add(R.drawable.microtek_2);
        images.add(R.drawable.microtek_3);

        viewPager.setAdapter(new ImageAdapter(images));

        setupDots(images.size());

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position);
            }
        });


        sliderRunnable = new Runnable() {
            @Override
            public void run() {

                int nextSlide = viewPager.getCurrentItem() + 1;

                if (nextSlide >= images.size()) {
                    nextSlide = 0; // loop back
                }

                viewPager.setCurrentItem(nextSlide, true);

                sliderHandler.postDelayed(this, 3500);
            }
        };

        pd = new ProgressDialog(getContext());
        pd.setMessage("Please Wait...");
        pd.setIndeterminate(false);
        pd.setCancelable(false);
        pd.show();

        requestQueue = Volley.newRequestQueue(getContext());

        getCounts();
        if(sharedPrefs.getType().equalsIgnoreCase("Y")) {
            trc_container.setVisibility(View.VISIBLE);
        } else {
            trc_container.setVisibility(View.GONE);
        }
        complaint_pending.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), Pending.class);
            intent.putExtra("TYPE", "NORMAL");
            startActivity(intent);
        });

        prioritypending.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), Pending.class);
            intent.putExtra("TYPE", "PRIORITY");
            startActivity(intent);
        });
        complaint_closed.setOnClickListener(view -> startActivity(new Intent(getContext(), ClosedList.class)));
        complaint_approvalPending.setOnClickListener(view -> startActivity(new Intent(getContext(), ApprovalPendingList.class)));
        installation_closed.setOnClickListener(view -> startActivity(new Intent(getContext(), InstallClosedList.class)));
        installation_pending.setOnClickListener(view -> startActivity(new Intent(getContext(), InstallPendingList.class)));
        complaint_amc_pending.setOnClickListener(view -> startActivity(new Intent(getContext(), AMCPending.class)));
        complaint_amc_closed.setOnClickListener(view -> startActivity(new Intent(getContext(), AMCClosed.class)));
        pnaLayout.setOnClickListener(view -> startActivity(new Intent(getContext(), PNAActivity.class)));
        new_amc_layout.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), NewAmcActivity.class);
            intent.putExtra("url", "https://microtek.cancrm.in/asp/amc_make_eapp.php?eid="+sharedPrefs.getEngId());
            startActivity(intent);
        });

        fabAdd.setOnClickListener(view -> {
            Intent intent = new Intent(getContext(), InvoiceList.class);
            intent.putExtra("urlInvoice", "https://microtek.cancrm.in/wh/invoice_list_eapp.php?eid="+sharedPrefs.getEngId());
            startActivity(intent);
        });

        approvalPendingAMCLayout.setOnClickListener(view -> startActivity(new Intent(getContext(),AMCApprovalPending.class)));
        trc_layout.setOnClickListener(view -> startActivity(new Intent(getContext(), TrcWebActivity.class)));
        trc_layout1.setOnClickListener(view -> startActivity(new Intent(getContext(), TrcRepairWebActivity.class)));
        rpl_approved_lty.setOnClickListener(view -> startActivity(new Intent(getContext(), DopRAPList.class)));
        comp_cancel_pending_lty.setOnClickListener(view -> startActivity(new Intent(getContext(), CancelPendingActivity.class)));
        installation_cencel_pending_lty.setOnClickListener(view -> startActivity(new Intent(getContext(), InstallationCancelPendingActivity.class)));
        installationApprovalPendingLty.setOnClickListener(view -> startActivity(new Intent(getContext(), InstallApprovalPendingList.class)));

       // complaint_approvalPending.setOnClickListener(view -> startActivity(new Intent(getContext(), ApprovalPending.class)));

        return rootView;
    }

    private void getCounts() {
        StringRequest stringRequest = new StringRequest(Request.Method.GET,SharedPere.Companion.getBaseUrl()+WebApi.getJobCounts + sharedPrefs.getEngId(), response -> {
            pd.dismiss();
            Log.d("TAG", "onResponseCounts: " + response);
            if (response.length() > 0) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    pending_jobs.setText((jsonObject.has("pending_jobs") ? jsonObject.getString("pending_jobs") : "0"));
                    priorityjobs.setText((jsonObject.has("priority_open_count") ? jsonObject.getString("priority_open_count") : "0"));
                    closed_jobs.setText((jsonObject.has("closed_jobs") ? jsonObject.getString("closed_jobs") : "0"));
                    pfa_jobs.setText((jsonObject.has("pfa_jobs") ? jsonObject.getString("pfa_jobs") : "0"));
                    pending_install.setText((jsonObject.has("pending_install") ? jsonObject.getString("pending_install") : "0"));
                    closed_install.setText((jsonObject.has("closed_install") ? jsonObject.getString("closed_install") : "0"));
                    amc_jobs.setText((jsonObject.has("assigned_amc") ? jsonObject.getString("assigned_amc") : "0"));
                    approvalPendingAMCCount.setText((jsonObject.has("ho_pending_amc") ? jsonObject.getString("ho_pending_amc") : "0"));
                    amc_closed_jobs.setText((jsonObject.has("closed_amc") ? jsonObject.getString("closed_amc") : "0"));
                    pna_jobs.setText((jsonObject.has("pna_jobs") ? jsonObject.getString("pna_jobs") : "0"));
                    rpl_job_count_tv.setText((jsonObject.has("repl_appr") ? jsonObject.getString("repl_appr") : "0"));
                    comp_cancel_pending_count.setText((jsonObject.has("cancel_req") ? jsonObject.getString("cancel_req") : "0"));
                    installationApprovalPendinCount.setText((jsonObject.has("appr_pending_install") ? jsonObject.getString("appr_pending_install") : "0"));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            } else {
                Toast.makeText(getContext(), "No Data", Toast.LENGTH_SHORT).show();
            }
        }, error -> Log.d("TAG", "onErrorResponseCounts: " + error));
        stringRequest.setRetryPolicy(new DefaultRetryPolicy((1000 * 15) * 1, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();
    }
    private void setupDots(int count) {
        dots = new View[count];

        for (int i = 0; i < count; i++) {
            dots[i] = new View(getActivity());

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(20, 20);
            params.setMargins(6, 0, 6, 0);

            dots[i].setLayoutParams(params);
            dots[i].setBackgroundResource(R.drawable.dots_unselect);

            dotsLayout.addView(dots[i]);
        }

        dots[0].setBackgroundResource(R.drawable.dots_select);
    }

    private void updateDots(int position) {
        for (int i = 0; i < dots.length; i++) {
            dots[i].setBackgroundResource(R.drawable.dots_unselect);
        }
        dots[position].setBackgroundResource(R.drawable.dots_select);
    }
    @Override
    public void onResume() {
        super.onResume();
        getCounts();
        sliderHandler.postDelayed(sliderRunnable, 3000);
        Utils.checkSimValidation(getContext(),sharedPrefs);
    }

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }
}


