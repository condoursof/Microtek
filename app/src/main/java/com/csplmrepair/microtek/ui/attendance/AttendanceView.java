package com.csplmrepair.microtek.ui.attendance;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.AttendanceModel;
import com.csplmrepair.microtek.databinding.ActivityAttendenceViewBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class AttendanceView extends BaseActivity<ActivityAttendenceViewBinding, ViewModel> {

    TextView date_from,date_to;
    LinearLayout apply,layout_from,layout_to,linear_list;
    ListView listView;

    private Calendar calendar1;
    private int year1, month1, day1;

    private Calendar calendar2;
    private int year2, month2, day2;
    private RequestQueue requestQueue;
    SharedPrefs sharedPrefs;
    private ActivityAttendenceViewBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        //Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        setStatusAndNavigation(getBind().main);
        binding = getBind();

        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Attendance View");

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());

        requestQueue= Volley.newRequestQueue(this);
        sharedPrefs = new SharedPrefs(AttendanceView.this);

        date_from=(TextView) findViewById(R.id.et1);
        date_to=(TextView) findViewById(R.id.et2);
        apply=(LinearLayout)findViewById(R.id.apply) ;
        listView = (ListView)findViewById(R.id.list_AL);
        layout_to = (LinearLayout)findViewById(R.id.layout_to);
        layout_from = (LinearLayout)findViewById(R.id.layout_from);
        linear_list = (LinearLayout)findViewById(R.id.linear_list);

        calendar1 = Calendar.getInstance();
        year1 = calendar1.get(Calendar.YEAR);

        month1 = calendar1.get(Calendar.MONTH);
        day1 = calendar1.get(Calendar.DAY_OF_MONTH);
        showDate1(year1, month1+1, day1);

        calendar2 = Calendar.getInstance();
        year2 = calendar2.get(Calendar.YEAR);

        month2 = calendar2.get(Calendar.MONTH);
        day2 = calendar2.get(Calendar.DAY_OF_MONTH);
        showDate2(year2, month2+1, day2);

//        layout_from.setOnTouchListener((v, event) -> {
//            if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.et1)
//            {
//                showDialog(999);
//                /*Toast.makeText(getApplicationContext(), "ca",
//                        Toast.LENGTH_SHORT)
//                        .show();*/
//
//                return true;
//            }
//            return false;
//        });
//
//        layout_to.setOnTouchListener((v, event) -> {
//            if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.et2)
//            {
//                showDialog(9999);
//               /* Toast.makeText(getApplicationContext(), "ca",
//                        Toast.LENGTH_SHORT)
//                        .show();*/
//
//                return true;
//            }
//            return false;
//        });

        layout_from.setOnClickListener(v -> showDialog(999));

        layout_to.setOnClickListener(v -> showDialog(9999));

        apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attendence_status();
            }
        });

    }

    @Override
    protected Dialog onCreateDialog(int id) {
        // TODO Auto-generated method stub
        if (id == 999) {
            DatePickerDialog dialog=new DatePickerDialog(this,myDateListener1, year1, month1, day1);
            dialog.getDatePicker().setMaxDate(new Date().getTime());
            return dialog;
        }
        else if(id==9999)
        {
            DatePickerDialog dialog=new DatePickerDialog(this,myDateListener2, year2, month2, day2);
            dialog.getDatePicker().setMaxDate(new Date().getTime());
            return dialog;
        }
        return null;
    }

    private DatePickerDialog.OnDateSetListener myDateListener1 = new
            DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker arg0,
                                      int arg1, int arg2, int arg3) {
                    // TODO Auto-generated method stub
                    // arg1 = year
                    // arg2 = month
                    // arg3 = day
                    showDate1(arg1, arg2+1, arg3);
                }
            };

    private DatePickerDialog.OnDateSetListener myDateListener2 = new
            DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker arg0,
                                      int arg1, int arg2, int arg3) {
                    // TODO Auto-generated method stub
                    // arg1 = year
                    // arg2 = month
                    // arg3 = day
                    showDate2(arg1, arg2+1, arg3);
                }
            };

    private void showDate1(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if(month <=9)
        {
            validMonth=("0"+month);
        }
        else
        {
            validMonth=String.valueOf(month);
        }
        if(day <=9 )
        {
            validDay =("0"+day);
        }
        else
        {
            validDay=String.valueOf(day);
        }
        s=(new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();

        date_from.setText(s);
    }

    private void showDate2(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if(month <=9)
        {
            validMonth=("0"+month);
        }
        else
        {
            validMonth=String.valueOf(month);
        }
        if(day <=9 )
        {
            validDay =("0"+day);
        }
        else
        {
            validDay=String.valueOf(day);
        }
        s=(new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();

        date_to.setText(s);

    }

    public void attendence_status()
    {
        String from=date_from.getText().toString();
        String to=date_to.getText().toString();
        String id= sharedPrefs.getEngId();


        String URL= SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT +from+"&to="+to+"&eng_id="+id;

        JsonArrayRequest jsonArrayRequest=new JsonArrayRequest(URL, response -> {

            String resp = response.toString();
            System.out.println("resopnse --- >"+resp);

          parseData(response);

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getBaseContext(), "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
            }
        });
        requestQueue.add(jsonArrayRequest);

    }

    private void parseData(JSONArray jsonArray){
        ArrayList<AttendanceModel>list=new ArrayList<>();
        try {
            if(jsonArray.length()>0)
            {
                for(int i=0;i<jsonArray.length();i++)
                {
                    AttendanceModel model=new AttendanceModel();
                    JSONObject jsonObject=(JSONObject)jsonArray.get(i);
                    linear_list.setVisibility(VISIBLE);
                    String inTimeStamp=jsonObject.getString("in_datetime");
                    String outTimeStamp=jsonObject.getString("out_datetime");

                    String[] in=inTimeStamp.split("\\s");
                    String[] out=outTimeStamp.split("\\s");

                    model.setDate(in[0]);
                    model.setInTime(in[1]);
                    model.setOutTime(out[1]);

                    list.add(model);
                }
                AttendanceAdaptor adapter=new AttendanceAdaptor(list,this);
                listView.setAdapter(adapter);
            }
            else
            {
                linear_list.setVisibility(GONE);
                Toast.makeText(getBaseContext(), "No data available for this date", Toast.LENGTH_SHORT).show();
                listView.setAdapter(null);
            }

        } catch (JSONException e) {
            e.printStackTrace();
            listView.setAdapter(null);
            Toast.makeText(this,"Invalid response obtained from server!",Toast.LENGTH_SHORT).show();
        }
    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityAttendenceViewBinding getViewBinding() {
        return ActivityAttendenceViewBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
    }
}