package com.csplmrepair.microtek.ui.navdrawer.tada;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.TaDaViewModel;
import com.csplmrepair.microtek.databinding.ActivityTadaExpenseViewBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


public class TaDaExpenseView extends BaseActivity<ActivityTadaExpenseViewBinding, ViewModel> {

    TextView date_from, date_to;
    LinearLayout ok;
    ListView lst;
    Context context;
    private Calendar calendar1;
    private int year1, month1, day1;

    private ActivityTadaExpenseViewBinding binding;
    private Calendar calendar2;
    private int year2, month2, day2;
    private DatePickerDialog.OnDateSetListener myDateListener1 = (arg0, arg1, arg2, arg3) -> {
        // TODO Auto-generated method stub
        // arg1 = year
        // arg2 = month
        // arg3 = day
        showDate1(arg1, arg2 + 1, arg3);
    };
    private DatePickerDialog.OnDateSetListener myDateListener2 = (arg0, arg1, arg2, arg3) -> {
        // TODO Auto-generated method stub
        // arg1 = year
        // arg2 = month
        // arg3 = day
        showDate2(arg1, arg2 + 1, arg3);
    };
    private ProgressDialog spotsDialog;
    SharedPrefs mSharePref;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusAndNavigation(getBind().main);
        binding = getBind();

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("TA/DA Expense View");

        mSharePref = new SharedPrefs(TaDaExpenseView.this);
        date_from = (TextView) findViewById(R.id.et1);
        date_to = (TextView) findViewById(R.id.et2);
        lst = findViewById(R.id.list_view);
        ok = (LinearLayout) findViewById(R.id.apply);
        spotsDialog = new ProgressDialog(TaDaExpenseView.this);
        spotsDialog.setMessage("Please Wait...");


//        date_from.setOnTouchListener((v, event) -> {
//            if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.et1) {
//                showDialog(999);
//                return true;
//            }
//            return false;
//        });
//
//        date_to.setOnTouchListener((v, event) -> {
//            if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.et2) {
//                showDialog(9999);
//                return true;
//            }
//            return false;
//        });

        date_from.setOnClickListener(v -> showDialog(999));

        date_to.setOnClickListener(v -> showDialog(9999));

        ok.setOnClickListener(v -> {
            if (!date_from.getText().toString().isEmpty() && !date_to.getText().toString().isEmpty()) {
                if (CheckDates(date_from.getText().toString(), date_to.getText().toString())) {
                    if (NetUtils.checkConnection(TaDaExpenseView.this)) {
                        spotsDialog.show();
                        String uid = mSharePref.getEngId();
                        String from = date_from.getText().toString();
                        String to = date_to.getText().toString();
                        getDataFromServer(from, to, uid);
                    } else {
                        Toast.makeText(TaDaExpenseView.this,
                                "Connect your device to internet to view data", Toast.LENGTH_LONG).show();
                    }
                }else {
                    Toast.makeText(TaDaExpenseView.this,
                            "To date not to be before from date.", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(TaDaExpenseView.this,
                        "please select date.", Toast.LENGTH_LONG).show();
            }
        });
        calendar1 = Calendar.getInstance();
        year1 = calendar1.get(Calendar.YEAR);
        month1 = calendar1.get(Calendar.MONTH);
        day1 = calendar1.get(Calendar.DAY_OF_MONTH);
        showDate1(year1, month1 + 1, day1);
        calendar2 = Calendar.getInstance();
        year2 = calendar2.get(Calendar.YEAR);

        month2 = calendar2.get(Calendar.MONTH);
        day2 = calendar2.get(Calendar.DAY_OF_MONTH);
        showDate2(year2, month2 + 1, day2);
    }

    @Override
    protected Dialog onCreateDialog(int id) {
        // TODO Auto-generated method stub
        if (id == 999) {
            DatePickerDialog dialog = new DatePickerDialog(this, myDateListener1, year1, month1, day1);
            dialog.getDatePicker().setMaxDate(new Date().getTime());
            return dialog;
        } else if (id == 9999) {
            DatePickerDialog dialog = new DatePickerDialog(this, myDateListener2, year2, month2, day2);
            dialog.getDatePicker().setMaxDate(new Date().getTime());
            return dialog;
        }
        return null;
    }

    public boolean CheckDates(String d1, String d2) {
        boolean b = false;
        SimpleDateFormat dfDate = new SimpleDateFormat("yyyy-MM-dd");
        try {
            if (dfDate.parse(d1).before(dfDate.parse(d2))) {
                b = true;//If start date is before end date
                // fromDate.setText(dfDate.parse(d1));
                Log.d("TAG", "CheckDates: ");
            } else if (dfDate.parse(d1).equals(dfDate.parse(d2))) {
                b = true;//If two dates are equal
            } else {
                b = false; //If start date is after the end date
            }
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return b;
    }

    private void showDate1(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if (month <= 9) {
            validMonth = ("0" + month);
        } else {
            validMonth = String.valueOf(month);
        }
        if (day <= 9) {
            validDay = ("0" + day);
        } else {
            validDay = String.valueOf(day);
        }
        s = (new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();
        date_from.setText(s);
    }

    private void showDate2(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if (month <= 9) {
            validMonth = ("0" + month);
        } else {
            validMonth = String.valueOf(month);
        }
        if (day <= 9) {
            validDay = ("0" + day);
        } else {
            validDay = String.valueOf(day);
        }
        s = (new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();
        date_to.setText(s);
    }

    public void getDataFromServer(String fromDate, String toDate, String eid) {
        String reqURL = SharedPere.Companion.getBaseUrl()+WebApi.GET_EXPENSES_DETAIL + eid + "&from_date=" + fromDate + "&to_date=" + toDate;
        StringRequest stringRequest = new StringRequest(Request.Method.POST, reqURL, response -> {
            dismissDialog();
            parse_data(response);
        }, error -> {
            dismissDialog();
            Toast.makeText(context, "Timeout; Please try Again...",
                    Toast.LENGTH_SHORT).show();
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> map = new HashMap<>();
                return map;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();
    }

    public void parse_data(String response) {

        ArrayList<TaDaViewModel> data = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(response);
            Log.d("QUANT", "parse_data: " + jsonArray.length());
            if (jsonArray.length() > 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    String Mobile_expense = jsonObject.has("mobile_expense") ? jsonObject.getString("mobile_expense") : "";
                    String Food_expense = jsonObject.has("food_expense") ? jsonObject.getString("food_expense") : "";
                    String Courier_expense = jsonObject.has("courier_expense") ? jsonObject.getString("courier_expense") : "";
                    String Other_expense = jsonObject.has("other_expense") ? jsonObject.getString("other_expense") : "";
                    String Local_expense = jsonObject.has("local_expense") ? jsonObject.getString("local_expense") : "";
                    String Update_date = jsonObject.has("update_date") ? jsonObject.getString("update_date") : "";
                    String hotel_expense = jsonObject.has("hotel_expense") ? jsonObject.getString("hotel_expense") : "";
                    Log.d("TAG", "" + Mobile_expense + Food_expense + Courier_expense + Other_expense + Local_expense + Update_date);
                    TaDaViewModel model_miscellaneous = new TaDaViewModel();
                    model_miscellaneous.setMobile_expense(Mobile_expense);
                    model_miscellaneous.setFoodexpense(Food_expense);
                    model_miscellaneous.setCourier_expense(Courier_expense);
                    model_miscellaneous.setOther_expense(Other_expense);
                    model_miscellaneous.setLocal_conveyance(Local_expense);
                    if(hotel_expense.isEmpty() || hotel_expense.equals(null) || hotel_expense.equals("null") || hotel_expense.equals("")){

                    }else {
                        model_miscellaneous.setTotal_km(hotel_expense);
                    }

                    model_miscellaneous.setSubmit_date(Update_date);
                    data.add(model_miscellaneous);
                }
                TaDa_Expense_Adapter baseAdapter = new TaDa_Expense_Adapter(data, this);
                //ArrayAdapter arrayAdapter=new ArrayAdapter<>(getActivity(),android.R.layout.simple_list_item_1,arr);
                lst.setAdapter(baseAdapter);
            } else {
                Toast.makeText(getBaseContext(), "Data is not available", Toast.LENGTH_SHORT).show();
                lst.setAdapter(null);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show();
        }
    }

    private void dismissDialog() {
        if (spotsDialog != null && spotsDialog.isShowing()) {
            spotsDialog.dismiss();
        }
    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityTadaExpenseViewBinding getViewBinding() {
        return ActivityTadaExpenseViewBinding.inflate(getLayoutInflater());
    }
}