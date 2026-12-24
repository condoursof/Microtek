package com.csplmrepair.microtek.ui.service.complaints.approval;

import java.util.ArrayList;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;

public class ApprovalPendingAdapter extends BaseAdapter {

	Activity context;
	ArrayList<String> customer_name;
	ArrayList<String> srn;
	ArrayList<String> status;
	ArrayList<String> id;

	ApprovalPendingAdapter lviewAdapter;
	ArrayList<String> customer_name_db;
	ArrayList<String> srn_db;
	ArrayList<String> status_db;
	ArrayList<String> id_db;
	ArrayList<String> job_number_db;
	ArrayList<String> open_date_db;
	ArrayList<String> closed_date_db;
	ArrayList<ComplaintMasterModel> modelArrayList;

	public ApprovalPendingAdapter(Activity context, ArrayList<String> name,
								  ArrayList<String> srn, ArrayList<String> status,
								  ArrayList<String> id, ArrayList<String> job_number_db, ArrayList<String> open_date_db,
								  ArrayList<String> closed_date_db) {
		super();
		this.context = context;
		this.customer_name = name;
		this.srn = srn;
		this.status = status;
		this.id = id;
		this.job_number_db=job_number_db;
		this.closed_date_db=closed_date_db;
		this.open_date_db=open_date_db;
	}

	public ApprovalPendingAdapter(Activity context, ArrayList<ComplaintMasterModel> masterModels){
		this.context = context;
		this.modelArrayList = masterModels;
	}

	public int getCount() {
		// TODO Auto-generated method stub
		return modelArrayList.size();
	}

	public String getItem(int position) {
		// TODO Auto-generated method stub
		return null;
	}

	public long getItemId(int position) {
		// TODO Auto-generated method stub

		return position;
	}

	private static class ViewHolder {
		TextView txtallname;
		TextView job_no_text;
		TextView txtall_status,date;
		Button b_view;
		TextView status_text,wty_stus,btr_tv;
		ImageView category_image;

	}

	public View getView(final int position, View convertView1, ViewGroup parent) {
		// TODO Auto-generated method stub

		ViewHolder holder1;
		ComplaintMasterModel complaintMasterModel = modelArrayList.get(position);
		if (convertView1 == null) {
			LayoutInflater inflater1 = context.getLayoutInflater();
			convertView1 = inflater1.inflate(R.layout.all_row_new, parent, false);
			holder1 = new ViewHolder();
			holder1.txtallname = (TextView) convertView1
					.findViewById(R.id.cusname_text);
			holder1.job_no_text = (TextView) convertView1
					.findViewById(R.id.job_no_text);
			holder1.txtall_status = (TextView) convertView1
					.findViewById(R.id.serialNo_text);
			holder1.status_text = convertView1
					.findViewById (R.id.status_text);
			holder1.wty_stus = convertView1
					.findViewById(R.id.wty_stus);
			holder1.category_image = convertView1
					.findViewById(R.id.category_image);
			holder1.btr_tv = convertView1
					.findViewById(R.id.btr_tv);
			// holder1.id1 = (TextView) convertView1.findViewById(R.id.all_sno);
//			holder1.b_view = (Button) convertView1.findViewById(R.id.all_View);
//			holder1.b_view.setTag(position);

		//	holder1.date=(TextView) convertView1.findViewById(R.id.date);

			convertView1.setTag(holder1);
		} else {
			holder1 = (ViewHolder) convertView1.getTag();
		}
		// holder1.id1.setText(id.get(position));
		// int i = position + 1;
		// holder1.id1.setText("" + i);

		holder1.txtallname.setText(complaintMasterModel.getName());
		/*if(complaintMasterModel.getStatus().equals("8")){
			holder1.txtall_status.setText("Pending For Approval");
		}*/

		holder1.txtall_status.setText(complaintMasterModel.getSerial_no());

		holder1.job_no_text.setText(complaintMasterModel.getJob_no());
		holder1.status_text.setText (complaintMasterModel.getContact_no ());

		//holder1.job_no_text.setTextColor(Color.BLUE);

		if("2".equalsIgnoreCase(complaintMasterModel.getStatus())){
			//holder1.date.setText(complaintMasterModel.getOpen_date());
		}else if("6".equalsIgnoreCase(complaintMasterModel.getStatus())){
//			holder1.date.setText("");
		}

		String wty_status = complaintMasterModel.getWarranty_status();
		holder1.wty_stus.setText(wty_status);
		if (wty_status.equalsIgnoreCase("IN")){
			holder1.wty_stus.setTextColor(ContextCompat.getColor(context, R.color.approve_color));
			holder1.wty_stus.setBackgroundResource(R.drawable.bg_shape_in);
		}else {
			holder1.wty_stus.setTextColor(Color.RED);
			holder1.wty_stus.setBackgroundResource(R.drawable.bg_status);
		}


		if(complaintMasterModel.getBtr_flag().equalsIgnoreCase("BTR")){
			holder1.btr_tv.setText(R.string.btr);
			holder1.category_image.setImageResource(R.drawable.battery_charging);
		}else{
			holder1.btr_tv.setText(R.string.invetor);
			holder1.category_image.setImageResource(R.drawable.high_voltage);
		}

		//holder1.date.setText();

		convertView1.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				String g_id = complaintMasterModel.getSerial_no();
				Intent i = new Intent(context, ApprovalPendingView.class);
				// int get_index = id.indexOf(g_id);
				i.putExtra("id", g_id);
				i.putExtra("status", complaintMasterModel.getStatus());
				i.putExtra("jonNumber", complaintMasterModel.getJob_no());
				i.putExtra("model", complaintMasterModel);
				i.putExtra("product_id", complaintMasterModel.getProduct_id());
				context.startActivity(i);
				Log.d("button", "view");
			}
		});

		return convertView1;
	}

	protected AdapterView<?> getActivity() {
		// TODO Auto-generated method stub
		return null;
	}
}
