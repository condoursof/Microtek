package com.csplmrepair.microtek.ui.service.complaints.approval;

import android.annotation.TargetApi;
import android.app.FragmentManager;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModel;

import com.android.volley.VolleyError;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.databinding.AlldetailBinding;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.DialerHelper;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class ApprovalPendingView extends BaseActivity<AlldetailBinding, ViewModel> implements NewSyncCallback {

	TextView name_txt, job_number_txt, status_txt, reason_txt, address_txt,
			contact_no_txt, srno, prodetail, probser, fok, solgiv, modifdon,
			batrymk, batryrt, model, warr_st, warr_ed_dt,all_address2,residenceNumber,complainRemarks;

	ImageView captureImage, captureImage1, captureImage2, btnClosePopup;

	LinearLayout layimg1, layimg2, layimg3, warrantyEndDateLayout;

	String name, job_number, status,jonNumber,mStatus, reason, address, contact_no, srn, porde,
			porb, fk, solg, modDon, batymk, batrt, camera, camera1, camera2,
			model_st, war_st_st, warr_ed_st,residence_number,complain_remark;

	String csrno,pcbLOCString,address2,job_solution_given="";

	TextView pcb_loc,cr_remark_txt;

	LinearLayout pcbLayout,paymentRemarkLayout;

	ComplaintMasterModel complaintMasterModel;
	DataSync dataSyncService;

	@TargetApi(Build.VERSION_CODES.HONEYCOMB)
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		//Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

		/*setContentView(R.layout.alldetail);*/

		setStatusAndNavigation(getBind().main);

		ImageView toolbar_back = findViewById(R.id.toolbar_back);
		toolbar_back.setOnClickListener(view -> onBackPressed());

		Window window = getWindow();
		window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
		window.setStatusBarColor(Color.parseColor("#173584"));

		dataSyncService = new DataSync(ApprovalPendingView.this);
		DataSync.setSyncCallback(this);
		// Get intent data
		name_txt = (TextView) findViewById(R.id.all_NAME);
		job_number_txt = (TextView) findViewById(R.id.all_job);
		status_txt = (TextView) findViewById(R.id.all_status);
		address_txt = (TextView) findViewById(R.id.all_address);
		contact_no_txt = (TextView) findViewById(R.id.all_PHONE);
		reason_txt = (TextView) findViewById(R.id.aReason);
		srno = (TextView) findViewById(R.id.csrno);
		model = (TextView) findViewById(R.id.model);
		warr_st = (TextView) findViewById(R.id.war_st);
		warr_ed_dt = (TextView) findViewById(R.id.war_ed_dt);
		prodetail = (TextView) findViewById(R.id.cpdeatil);
		probser = (TextView) findViewById(R.id.cpobserv);
		fok = (TextView) findViewById(R.id.cfok);
		solgiv = (TextView) findViewById(R.id.csgiven);
		modifdon = (TextView) findViewById(R.id.Cmdone);
		batrymk = (TextView) findViewById(R.id.Cbmake);
		batryrt = (TextView) findViewById(R.id.Cbrating);
		paymentRemarkLayout= (LinearLayout) findViewById(R.id.paymentRemarkLayout);

        cr_remark_txt= (TextView) findViewById(R.id.cr_remark_txt);

		all_address2= (TextView) findViewById(R.id.all_address2);

		complainRemarks= (TextView) findViewById(R.id.complainRemarks);

		captureImage = (ImageView) findViewById(R.id.all_cam_image);
		captureImage1 = (ImageView) findViewById(R.id.all_cam_image1);
		captureImage2 = (ImageView) findViewById(R.id.all_cam_image2);

		layimg1 = (LinearLayout) findViewById(R.id.imagelayout);
		layimg2 = (LinearLayout) findViewById(R.id.imagelayout1);
		layimg3 = (LinearLayout) findViewById(R.id.imagelayout2);

		pcb_loc=(TextView)findViewById(R.id.pcb_loc_all);
		pcbLayout=(LinearLayout)findViewById(R.id.pcb_layout);

		residenceNumber= (TextView) findViewById(R.id.residenceNumber);

		warrantyEndDateLayout= (LinearLayout) findViewById(R.id.warrantyEndDateLayout);

		Intent i = getIntent();
		csrno = i.getExtras().getString("id");
		mStatus = i.getExtras().getString("status");
		jonNumber = i.getExtras().getString("jonNumber");
		problem_id = i.getExtras().getString("product_id");

		TextView toolbar_title = findViewById(R.id.toolbar_title);
		toolbar_title.setText("Job No : "+jonNumber);
		dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails+jonNumber, 15);


		contact_no_txt.setOnClickListener(v -> DialerHelper.open(ApprovalPendingView.this,""+contact_no));



		residenceNumber.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				DialerHelper.open(ApprovalPendingView.this,""+residence_number);
			}
		});





	//	new task().execute();

	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
		// Respond to the action bar's Up/Home button
		case android.R.id.home:
			finish();
			clearBackStack();
			return true;
		}

		return super.onOptionsItemSelected(item);
	}

	private PopupWindow pwindo;

	@TargetApi(Build.VERSION_CODES.HONEYCOMB)
	private void loadPhoto(ImageView imageView) {
		try {

			ImageView tempImageView = imageView;
			LayoutInflater inflater = (LayoutInflater) this
					.getSystemService(LAYOUT_INFLATER_SERVICE);
			View layout = inflater.inflate(R.layout.image_show,
					(ViewGroup) findViewById(R.id.layout_root));
			ImageView image = (ImageView) layout.findViewById(R.id.fullimage);
			image.setImageDrawable(tempImageView.getDrawable());
			image.setRotation(90);
			pwindo = new PopupWindow(layout, 900, 1200, true);
			pwindo.showAtLocation(layout, Gravity.CENTER, 0, 0);
			btnClosePopup = (ImageView) layout.findViewById(R.id.cancel);
			image.setOnClickListener(cancel_button_click_listener);

		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	private OnClickListener cancel_button_click_listener = new OnClickListener() {
		public void onClick(View v) {
			pwindo.dismiss();
		}
	};

	@Override
	public void onBackPressed() {
		// Write your code here
		super.onBackPressed();
		clearBackStack();
	}

	// CLEAR BACK STACK.
	@TargetApi(Build.VERSION_CODES.HONEYCOMB)
	private void clearBackStack() {
		final FragmentManager fragmentManager = getFragmentManager();
		while (fragmentManager.getBackStackEntryCount() != 0) {
			fragmentManager.popBackStackImmediate();
		}
	}


	public void back(View v) {
		finish();
	}

	public void imageview(View v) {
		// TODO Auto-generated method stub
		loadPhoto(captureImage);
	}

	public void imageview1(View v) {
		// TODO Auto-generated method stub
		loadPhoto(captureImage1);
	}

	public void imageview2(View v) {
		// TODO Auto-generated method stub
		loadPhoto(captureImage2);
	}

	@Override
	public void onAPIResponse(int apiNumber, JSONArray response) {
		if(apiNumber == 15){
			parseJobDetail(response);
			Log.d("TAG", "onAPIResponseCalledddd: "+response);
		}else if (apiNumber == 6) {
			updateSoulutionGiven(response);
		}
	}

	private TextView  solution_given_tv;
	private String problem_id="0";
	public void updateSoulutionGiven(JSONArray arr) {
		solution_given_tv =findViewById(R.id.solution_given_tv);
		try {
			System.out.println(arr.length());
			if (arr.length() != 0) {
				for (int i = 0; i < arr.length(); i++) {
					JSONObject obj = (JSONObject) arr.get(i);
					String solution = obj.has("solution") ? obj.getString("solution") : "";
					String id = obj.has("solutioncode") ? obj.getString("solutioncode") : "";
					if(id.equals(job_solution_given)){
						if(solution.isEmpty()){
							solution_given_tv.setVisibility(View.GONE);
						}else{
							solution_given_tv.setVisibility(View.VISIBLE);
							solution_given_tv.setText(""+solution);
						}
					}
				}

			}
		} catch (JSONException e) {
			Toast.makeText(this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
		}
	}

	private void parseJobDetail(JSONArray jsonArray) {
		if(jsonArray.length()>0){
			for (int i = 0; i < jsonArray.length(); i++) {
				JSONObject obj = null;
				try {
					obj = (JSONObject) jsonArray.get(i);
					//name_txt.setText();
					job_number_txt.setText(obj.has("job_no") ? obj.get("job_no").toString() : "");
					address_txt.setText(obj.has("address1") ? obj.get("address1").toString() : "");
					job_solution_given = obj.has("job_solution_given") ? obj.get("job_solution_given").toString() : "";
					//problem_id = obj.has ("product_id") ? obj.get ("product_id").toString () : "";
					//contact_no_txt.setText(obj.has("contact_no") ? obj.get("contact_no").toString() : "");
					srno.setText(obj.has("serial_no") ? obj.get("serial_no").toString() : "");
					prodetail.setText(obj.has("problem_detail") ? obj.get("problem_detail").toString() : "");
					all_address2.setText(obj.has("address2") ? obj.get("address2").toString() : "");
					complainRemarks.setText(obj.has("complaint_remark") ? obj.get("complaint_remark").toString() : "");
					//status_name
					status_txt.setText(obj.has("status_name") ? obj.get("status_name").toString() : "");
					probser.setText("");
					fok.setText("");
					solgiv.setText("");
					modifdon.setText("");
					//newProductPromotion.setText("");
					batrymk.setText("");
					batryrt.setText("");
					warr_ed_dt.setText(obj.has("manufactured_expiry_date") ? obj.get("manufactured_expiry_date").toString() : "");


					warr_ed_st = obj.has("warranty_status") ? obj.get("warranty_status").toString() : "";
					if(warr_ed_st!=null && !"".equalsIgnoreCase(warr_ed_st)){
						warrantyEndDateLayout.setVisibility(View.GONE);
					}else {
						warrantyEndDateLayout.setVisibility(View.GONE);
					}


					model.setText(obj.has("model") ? obj.get("model").toString() : "");
					warr_st.setText(obj.has("warranty_status") ? obj.get("warranty_status").toString() : "");

					cr_remark_txt.setText("");

					pcb_loc.setText(obj.has("location_address") ? obj.get("location_address").toString() : "");

					//residenceNumber.setText(residence_number);

					SpannableString content = new SpannableString(obj.has("residence_number") ? obj.get("residence_number").toString() : "");
					content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
					residenceNumber.setText(content);

					SpannableString content1 = new SpannableString(obj.has("contact_no") ? obj.get("contact_no").toString() : "");
					content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
					contact_no_txt.setText(content1);
					//partUsedLayout.setVisibility(View.GONE);
					layimg1.setVisibility(View.GONE);
					layimg2.setVisibility(View.GONE);
					layimg3.setVisibility(View.GONE);


					// /// Set Image //////
					/*if (!path_img.equals("")) {
						captureImage.setImageBitmap(BitmapFactory.decodeFile(path_img));
					} else {
						layimg1.setVisibility(View.GONE);
					}
					if (!path_img1.equals("")) {
						captureImage1.setImageBitmap(BitmapFactory
								.decodeFile(path_img1));
					} else {
						layimg2.setVisibility(View.GONE);
					}
					if (!path_img2.equals("")) {
						captureImage2.setImageBitmap(BitmapFactory
								.decodeFile(path_img2));
					} else {
						layimg3.setVisibility(View.GONE);
					}*/


					complainRemarks.setText(obj.has("complaint_remark") ? obj.get("complaint_remark").toString() : "");
					name_txt.setText(obj.has("name") ? obj.get("name").toString() : "");
					String problem_code = obj.has("job_problem_observe") ? obj.get("job_problem_observe").toString() : "";
					dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_SOLUTION+problem_id+"&prob_obs="+problem_code, 6);

				} catch (JSONException e) {
					e.printStackTrace();
				}

			}
		}

	}


	@Override
	public void onAPIError(int apiNumber, VolleyError error) {

	}

	@Override
	@NotNull
	public ViewModel getViewModel() {
		return null;
	}

	@Override
	@NotNull
	public AlldetailBinding getViewBinding() {
		return AlldetailBinding.inflate(getLayoutInflater());
	}
}