package com.csplmrepair.microtek.ui.navdrawer.tada;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModel;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.imageaccesslib.launcher.ImageAccessPicker;
import com.csplmrepair.imageaccesslib.model.ImageResult;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.databinding.TadaActivityBinding;
import com.csplmrepair.microtek.ui.MainActivity;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.DatePickerFragment;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class TaDaActivity extends BaseActivity<TadaActivityBinding, ViewModel> implements NewSyncCallback {

    EditText FoodExpenses, CourierExpenses, Localconveyance, MobileExpenses, OtherExpenses, submitDate;
    ImageView food_Pic, Courier_Pic, Localconveyance_Pic, MobileExpenses_Pic, OtherExpenses_Pic;
    String clicked_image_url_food = "", clicked_image_url_Courier = "", clicked_image_url_local = "", clicked_image_url_mobile = "",
            clicked_image_url_other = "", food_na = "", courier_na = "", local_na = "", mobile_na = "", other_na = "",
            expense_date = "", travel_na = "", imageDate, fileName = "", fileName1 = "", fileName2 = "", fileName3 = "", fileName4 = "",
            encodedString = "", encodedString1 = "", encodedString2 = "", encodedString3 = "", encodedString4 = "";
    File folder, file, file_food, file_courier, file_local, file_mobile, file_other;
    Button save, cancel;
    ProgressDialog progressDialog;
    Bitmap bitmap;
    Dialog dialog;
    RequestQueue requestQueue;
    TextView grandTotal;
    Spinner city;
    EditText checkInDate, checkOutDate;
    TextView personName;
    EditText hotel_Name_text, accomdationDays, hotelCity, hotelState, hotelAddress,
            totalExpense,roomCharge_;

    ImageView cal_in, cal_out;
    DataSync dataSyncService;
    DatePickerDialog.OnDateSetListener ondate1 = (view, year, monthOfYear, dayOfMonth) -> showDate1(year, monthOfYear + 1, dayOfMonth);
    DatePickerDialog.OnDateSetListener ondate2 = (view, year, monthOfYear, dayOfMonth) -> showDate2(year, monthOfYear + 1, dayOfMonth);
    DatePickerDialog.OnDateSetListener ondate3 = (view, year, monthOfYear, dayOfMonth) -> showDate3(year, monthOfYear + 1, dayOfMonth);
    String travell_city = "";
    String hotelname = "";
    String other_hotel_name = "";
    String hotel_Address, hotel_city, hotel_state, check_in_date, check_out_date, room_charge, accom_days, difference = "";
    SharedPrefs sharedPrefs;
    private TadaActivityBinding binding;
    private ImageAccessPicker foodPicker, courierPicker, localPicker, mobilePicker, otherPicker;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusAndNavigation(getBind().main);
        binding = getBind();
        initLauncher();

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("TA/DA Details");
        ImageView toolbar_search = findViewById(R.id.toolbar_search);
        toolbar_search.setVisibility(View.VISIBLE);
        toolbar_search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(TaDaActivity.this, TaDaExpenseView.class));
            }
        });
        //db=DatabaseHandler.getInstance(cox);
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Getting Detail");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);
        requestQueue = Volley.newRequestQueue(this);
        ////////////LINKING OF ALL THE WIDGETS////////////////
        grandTotal = findViewById(R.id.grand_total);
        FoodExpenses = findViewById(R.id.FoodExpenses);
        CourierExpenses = findViewById(R.id.CourierExpenses);
        Localconveyance = findViewById(R.id.Localconveyance);
        MobileExpenses = findViewById(R.id.MobileExpenses);
        OtherExpenses = findViewById(R.id.OtherExpenses);
       // volleyHelpers = new VolleyHelper(lMiscexpenses.this);
       // volleyHelpers.setSyncCallback(this);
        hotelCity = (EditText) findViewById(R.id.hotelCity);
        hotel_Name_text = (EditText) findViewById(R.id.hotel_Name_text);
        hotelState = (EditText) findViewById(R.id.hotelState);
        personName = (TextView) findViewById(R.id.personName);
        hotelAddress = (EditText) findViewById(R.id.hotelAddress);
        accomdationDays = (EditText) findViewById(R.id.accomdationDays);
        checkInDate = (EditText) findViewById(R.id.checkInDate);
        checkOutDate = (EditText) findViewById(R.id.checkOutDate);
        totalExpense = (EditText) findViewById(R.id.totalExpense);
        roomCharge_ = (EditText) findViewById(R.id.roomCharge_);
        cal_in = (ImageView) findViewById(R.id.cal_in);
        cal_out = (ImageView) findViewById(R.id.cal_out);
        sharedPrefs = new SharedPrefs(TaDaActivity.this);
            String person_name = sharedPrefs.getUserName();
            personName.setText(person_name);


        FoodExpenses.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                calculateExpense();
            }
        });

        CourierExpenses.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                calculateExpense();
            }
        });

        Localconveyance.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                calculateExpense();
            }
        });
        MobileExpenses.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                calculateExpense();
            }
        });

        OtherExpenses.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                calculateExpense();
            }
        });

        submitDate = findViewById(R.id.submitDate);
        food_Pic = findViewById(R.id.food_Pic);
        Courier_Pic = findViewById(R.id.Courier_Pic);
        Localconveyance_Pic = findViewById(R.id.Localconveyance_Pic);
        MobileExpenses_Pic = findViewById(R.id.MobileExpenses_Pic);
        OtherExpenses_Pic = findViewById(R.id.OtherExpenses_Pic);
        save = findViewById(R.id.save);
        cancel = findViewById(R.id.cancel);
        submitDate.setText(getDate());
        folder = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES).getAbsolutePath() + "/okayaImage");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
        imageDate = sdf.format(new Date());
        bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.viewholder_burned);
        submitDate.setOnClickListener(v -> showDatePicker(v));

        food_Pic.setOnClickListener(v -> {

            final Dialog openDialog = new Dialog(TaDaActivity.this);
            openDialog.setContentView(R.layout.custom_dialog_image);
            openDialog.setTitle("Custom Dialog Box");
            Button gallery = openDialog.findViewById(R.id.Gallery);
            Button camera = openDialog.findViewById(R.id.Camera);
            Button cancel = openDialog.findViewById(R.id.cancel);
            gallery.setOnClickListener(v1 -> {
                foodPicker.pickFromGallery();
                openDialog.dismiss();
            });
            camera.setOnClickListener(v12 -> {
                foodPicker.captureFromCamera();
                openDialog.dismiss();
            });
            cancel.setOnClickListener(v13 -> openDialog.dismiss());
            openDialog.show();
        });

        Courier_Pic.setOnClickListener(v -> {
            final Dialog openDialog = new Dialog(TaDaActivity.this);
            openDialog.setContentView(R.layout.custom_dialog_image);
            openDialog.setTitle("Custom Dialog Box");
            Button gallery = openDialog.findViewById(R.id.Gallery);
            Button camera = openDialog.findViewById(R.id.Camera);
            Button cancel = openDialog.findViewById(R.id.cancel);

            gallery.setOnClickListener(v14 -> {
                courierPicker.pickFromGallery();
                openDialog.dismiss();
            });
            camera.setOnClickListener(v15 -> {
                courierPicker.captureFromCamera();

                openDialog.dismiss();
            });
            cancel.setOnClickListener(v16 -> openDialog.dismiss());
            openDialog.show();
        });

        Localconveyance_Pic.setOnClickListener(v -> {

            final Dialog openDialog = new Dialog(TaDaActivity.this);
            openDialog.setContentView(R.layout.custom_dialog_image);
            openDialog.setTitle("Custom Dialog Box");
            Button gallery = openDialog.findViewById(R.id.Gallery);
            Button camera = openDialog.findViewById(R.id.Camera);
            Button cancel = openDialog.findViewById(R.id.cancel);

            gallery.setOnClickListener(v17 -> {

                localPicker.pickFromGallery();
                openDialog.dismiss();
            });
            camera.setOnClickListener(v18 -> {

                localPicker.captureFromCamera();
                openDialog.dismiss();
            });
            cancel.setOnClickListener(v19 -> openDialog.dismiss());
            openDialog.show();
        });

        MobileExpenses_Pic.setOnClickListener(v -> {

            final Dialog openDialog = new Dialog(TaDaActivity.this);
            openDialog.setContentView(R.layout.custom_dialog_image);
            openDialog.setTitle("Custom Dialog Box");
            Button gallery = openDialog.findViewById(R.id.Gallery);
            Button camera = openDialog.findViewById(R.id.Camera);
            Button cancel = openDialog.findViewById(R.id.cancel);

            gallery.setOnClickListener(v110 -> {

                mobilePicker.pickFromGallery();
                openDialog.dismiss();
            });
            camera.setOnClickListener(v111 -> {

                mobilePicker.captureFromCamera();
                openDialog.dismiss();
            });
            cancel.setOnClickListener(v112 -> openDialog.dismiss());
            openDialog.show();
        });

        OtherExpenses_Pic.setOnClickListener(v -> {

            final Dialog openDialog = new Dialog(TaDaActivity.this);
            openDialog.setContentView(R.layout.custom_dialog_image);
            openDialog.setTitle("Custom Dialog Box");
            Button gallery = openDialog.findViewById(R.id.Gallery);
            Button camera = openDialog.findViewById(R.id.Camera);
            Button cancel = openDialog.findViewById(R.id.cancel);

            gallery.setOnClickListener(v113 -> {
                otherPicker.pickFromGallery();
                openDialog.dismiss();
            });
            camera.setOnClickListener(v114 -> {
                otherPicker.captureFromCamera();
                openDialog.dismiss();
            });
            cancel.setOnClickListener(v115 -> openDialog.dismiss());
            openDialog.show();
        });

        accomdationDays.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (accomdationDays.getText().toString().isEmpty()) {
                    totalExpense.setText("");
                    calculateExpense();
                }
                if (!roomCharge_.getText().toString().isEmpty() && !accomdationDays.getText().toString().isEmpty()) {
                    long total = Long.parseLong(roomCharge_.getText().toString()) * Long.parseLong(accomdationDays.getText().toString());
                    totalExpense.setText(String.valueOf(total));
                    calculateExpense();
                    try {
                        //long difference = total - (Long.parseLong(accomdationDays.getText().toString()) * Long.parseLong(limit_hotel.getText().toString()));
                        //difference_.setText("" + Math.abs(difference));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });

     //   roomCharge_.addTextChangedListener(new lMiscexpenses.MyWatcher(roomCharge_));

        save.setOnClickListener(v -> {
            try {
               // HideKeyBoard.hideKeyboard(TaDaActivity.this);
                if (checkEditText(FoodExpenses) && checkEditText(CourierExpenses) && checkEditText(Localconveyance) &&
                        checkEditText(MobileExpenses) && checkEditText(OtherExpenses) && totalExpense.getText().length() == 0) {
                    Toast.makeText(getBaseContext(), "Please fill atleast one detail to save.", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    if (FoodExpenses.getText().toString().length() > 0) {
                        food_na = FoodExpenses.getText().toString();
                    }
                    if (CourierExpenses.getText().toString().length() > 0) {
                        courier_na = CourierExpenses.getText().toString();
                    }
                    if (Localconveyance.getText().toString().length() > 0) {
                        local_na = Localconveyance.getText().toString();
                    }
                    if (MobileExpenses.getText().toString().length() > 0) {
                        mobile_na = MobileExpenses.getText().toString();
                    }
                    if (OtherExpenses.getText().toString().length() > 0) {
                        other_na = OtherExpenses.getText().toString();
                    }
                    if (totalExpense.getText().length() > 0) {
                        travel_na = totalExpense.getText().toString();
                        if (!hotel_Name_text.getText().toString().isEmpty()) {
                            hotelname = hotel_Name_text.getText().toString();
                                other_hotel_name = hotel_Name_text.getText().toString();
                                if (hotelAddress.getText().length() > 0 && hotelState.getText().length() > 0 && hotelCity.getText().length() > 0) {
                                    hotel_Address = hotelAddress.getText().toString();
                                    hotel_state = hotelState.getText().toString();
                                    hotel_city = hotelCity.getText().toString();
                                    if (checkInDate.getText().length() > 0 && checkOutDate.getText().length() > 0) {
                                        check_in_date = checkInDate.getText().toString();
                                        check_out_date = checkOutDate.getText().toString();
                                        if (roomCharge_.getText().length() == 0) {
                                            Toast.makeText(TaDaActivity.this, "Please Enter Per Day Room Charges", Toast.LENGTH_SHORT).show();
                                            return;
                                        } else {
                                            room_charge = roomCharge_.getText().toString();
                                            accom_days = accomdationDays.getText().toString();
                                        }
                                    } else {
                                        Toast.makeText(TaDaActivity.this, "Please Select Check IN/OUT Date", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                } else {
                                    Toast.makeText(TaDaActivity.this, "Please Select Hotel Details", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                        } else {
                            Toast.makeText(TaDaActivity.this, "Please Select Hotel Name", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    if (clicked_image_url_food != "" && food_na.length() > 0) {
                        String fileNameSegments[] = clicked_image_url_food.split("/");
                        fileName = fileNameSegments[fileNameSegments.length - 1];
                        encodedString = "";
                        if (new File(clicked_image_url_food).exists()) {
                            Bitmap bitmap = Shrinkmethod(clicked_image_url_food, 2000, 2000);
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);
                            byte[] byte_arr = stream.toByteArray();
                            encodedString = Base64.encodeToString(byte_arr, 0);
                        }
                    }
                    if (clicked_image_url_Courier != "" && courier_na.length() > 0) {
                        String fileNameSegments1[] = clicked_image_url_Courier.split("/");
                        fileName1 = fileNameSegments1[fileNameSegments1.length - 1];
                        encodedString1 = "";
                        if (new File(clicked_image_url_Courier).exists()) {
                            Bitmap bitmap = Shrinkmethod(clicked_image_url_Courier, 2000, 2000);
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);
                            byte[] byte_arr = stream.toByteArray();
                            encodedString1 = Base64.encodeToString(byte_arr, 0);
                        }
                    } else if (courier_na.length() > 0 && clicked_image_url_Courier == "") {
                        Toast.makeText(TaDaActivity.this, "Please attach courier expense image", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (clicked_image_url_local != "" && local_na.length() > 0) {
                        String fileNameSegments2[] = clicked_image_url_local.split("/");
                        fileName2 = fileNameSegments2[fileNameSegments2.length - 1];
                        encodedString2 = "";
                        if (new File(clicked_image_url_local).exists()) {
                            Bitmap bitmap = Shrinkmethod(clicked_image_url_local, 2000, 2000);
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);
                            byte[] byte_arr = stream.toByteArray();
                            encodedString2 = Base64.encodeToString(byte_arr, 0);
                        }
                    }
                    if (clicked_image_url_mobile != "" && mobile_na.length() > 0) {
                        String fileNameSegments3[] = clicked_image_url_mobile.split("/");
                        fileName3 = fileNameSegments3[fileNameSegments3.length - 1];
                        encodedString3 = "";
                        if (new File(clicked_image_url_mobile).exists()) {
                            Bitmap bitmap = Shrinkmethod(clicked_image_url_mobile, 2000, 2000);
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);
                            byte[] byte_arr = stream.toByteArray();
                            encodedString3 = Base64.encodeToString(byte_arr, 0);
                        }
                    }
                    if (clicked_image_url_other != "" && other_na.length() > 0) {
                        String fileNameSegments4[] = clicked_image_url_other.split("/");
                        fileName4 = fileNameSegments4[fileNameSegments4.length - 1];
                        encodedString4 = "";
                        if (new File(clicked_image_url_other).exists()) {
                            Bitmap bitmap = Shrinkmethod(clicked_image_url_other, 2000, 2000);
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream);
                            byte[] byte_arr = stream.toByteArray();
                            encodedString4 = Base64.encodeToString(byte_arr, 0);
                        }
                    }
                    String uid = sharedPrefs.getEngId();
                    if (!uid.isEmpty()) {
                        if (NetUtils.checkConnection(TaDaActivity.this)) {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("food_expns", food_na);
                            jsonObject.put("courier_expns", courier_na);
                            jsonObject.put("local_expns", local_na);
                            jsonObject.put("mobile_expns", mobile_na);
                            jsonObject.put("other_expns", other_na);
                            jsonObject.put("food_expns_Img", fileName);
                            jsonObject.put("courier_expns_Img", fileName1);
                            jsonObject.put("local_expns_Img", fileName2);
                            jsonObject.put("mobile_expns_Img", fileName3);
                            jsonObject.put("other_expns_Img", fileName4);
                            jsonObject.put("personName", personName.getText().toString());
                            jsonObject.put("hotel_name", hotel_Name_text.getText().toString());
                            jsonObject.put("hotel_address", hotelAddress.getText().toString());
                            jsonObject.put("hotel_city", hotelCity.getText().toString());
                            jsonObject.put("hotel_state", hotelState.getText().toString());
                            jsonObject.put("checkInDate", check_in_date);
                            jsonObject.put("checkOutDate", check_out_date);
                            jsonObject.put("accomdation_days", accom_days);
                            jsonObject.put("travellExpense", travel_na);
                            jsonObject.put("totalExpenses", grandTotal.getText().toString());
                            jsonObject.put("expense_date", submitDate.getText().toString());
                            jsonObject.put("eng_id", uid);
                            JSONObject jsonObjectImg = new JSONObject();
                            jsonObjectImg.put("food_expns_file", encodedString);
                            jsonObjectImg.put("other_expns_file", encodedString4);
                            jsonObjectImg.put("courier_expns_file", encodedString1);
                            jsonObjectImg.put("local_expns_file", encodedString2);
                            jsonObjectImg.put("mobile_expns_file", encodedString3);
                            jsonObjectImg.put("food_expns_Img", fileName);
                            jsonObjectImg.put("courier_expns_Img", fileName1);
                            jsonObjectImg.put("local_expns_Img", fileName2);
                            jsonObjectImg.put("mobile_expns_Img", fileName3);
                            jsonObjectImg.put("other_expns_Img", fileName4);

                            Log.d("TAG", "onCreateJSON: "+jsonObject);
                            Log.d("TAG", "onCreateImg: "+jsonObjectImg);

                            if (clicked_image_url_food != "" || clicked_image_url_Courier != "" || clicked_image_url_local != "" || clicked_image_url_mobile != "" || clicked_image_url_other != "") {
                                imgSendToServer(jsonObjectImg.toString(), jsonObject.toString());
                            }else{
                                sendToServer(jsonObject.toString());
                            }
                            progressDialog.show();
                        }
                    } else {
                        Toast.makeText(TaDaActivity.this, "can't getting the userid. \n please logout and login again..", Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        checkInDate.addTextChangedListener(new TaDaActivity.MyWatcher(checkInDate));
        cal_in.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showDatePicker(v);
                //return true;
            }
            return true;
        });
        checkOutDate.addTextChangedListener(new TaDaActivity.MyWatcher(checkOutDate));
        cal_out.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showDatePicker(v);
                //  return true;
            }
            return true;
        });

        cancel.setOnClickListener(v -> clearUI());
       /* volleyHelpers.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.STATE_MASTER, 1);
        travellingState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    Log.d("TAG", "onItemSelected: " + travellingState.getSelectedItem().toString());
                    StateModel stateModel = travellingStateList.get(position);
                    selected_state = stateModel.getState_id();
                    Log.d("TAG", "onItemSelected: " + selected_state);
                    volleyHelpers.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_CITY_MAPPED_LIST + selected_state, 2);
                } else {
                    selected_state = "";
                    ArrayList<String> city_data = new ArrayList<>();
                    city_data.add(0, "Please Select City...");
                    ArrayAdapter city_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, city_data);
                    travellingCity.setAdapter(city_adapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        travellingCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    CityMaster cityMaster = travellingCityList.get(position);
                    selected_city = cityMaster.getCityCode();
                    Log.d("TAG", "onItemSelected: city_id :" + selected_city);
                    volleyHelpers.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_HOTEL_MAPPED_LIST + selected_state + "&cityid=" + selected_city, 3);
                } else {
                    selected_city = "";
                    ArrayList<String> hotel_data = new ArrayList<>();
                    hotel_data.add(0, "Please Select Hotel...");
                    //  hotel_data.add(hotel_data.size()+1,"Others");
                    ArrayAdapter hotel_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, hotel_data);
                    hotel_Name.setAdapter(hotel_adapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        hotel_Name.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position > 0) {
                    HotelMaster hotelMaster = hotelDetailList.get(position);
                    selected_hotelname = hotel_Name.getSelectedItem().toString();
                    Log.d("TAG", "onItemSelected: hotel code :" + selected_hotelname);
                    if (hotel_Name.getSelectedItem().toString().equalsIgnoreCase("Others")) {
                        Log.d("TAG", "onItemSelected: in if condition");
                        hotelAddress.setText("");
                        hotelCity.setText("");
                        hotelState.setText("");
                        hotel_Name_text.setVisibility(View.GONE);
                        hotel_Name_text.setText("");
                        addHotel();
                    } else if (!hotel_Name.getSelectedItem().toString().equalsIgnoreCase("Please Select Hotel...")) {
                        Log.d("TAG", "onItemSelected: in else if condition");
                        hotelAddress.setText(hotelMaster.getHAddress());
                        hotelCity.setText(hotelMaster.getHCity());
                        hotelState.setText(hotelMaster.getHState());
                        selected_hotel_city = hotelMaster.getHCity();
                        selected_hotel_state = hotelMaster.getHState();
                    } else {
                        hotel_Name_text.setVisibility(View.GONE);
                        hotel_Name_text.setText("");
                        hotelAddress.setText("");
                        hotelCity.setText("");
                        hotelState.setText("");
                    }
                } else {
                    selected_hotelname = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });*/
    }

    private void calculateExpense() {
        try {
            int f = 0;
            int c = 0;
            int l = 0;
            int m = 0;
            int o = 0;
            int t = 0;
            if (FoodExpenses.getText().length() > 0) {
                f = Integer.parseInt(FoodExpenses.getText().toString());
            }
            if (CourierExpenses.getText().length() > 0) {
                c = Integer.parseInt(CourierExpenses.getText().toString());
            }
            if (Localconveyance.getText().length() > 0) {
                l = Integer.parseInt(Localconveyance.getText().toString());
            }
            if (MobileExpenses.getText().length() > 0) {
                m = Integer.parseInt(MobileExpenses.getText().toString());
            }
            if (OtherExpenses.getText().length() > 0) {
                o = Integer.parseInt(OtherExpenses.getText().toString());
            }
            if (totalExpense.getText().length() > 0) {
                t = Integer.parseInt(totalExpense.getText().toString());
            }
            String Gtotal = String.valueOf(f + c + l + m + o + t);
            grandTotal.setText(Gtotal);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(TaDaActivity.this, "Too much data to proceed", Toast.LENGTH_SHORT).show();
        }
    }

    private void initLauncher() {
        foodPicker = new ImageAccessPicker(this, result -> { handleFoodResult(result); return kotlin.Unit.INSTANCE; });
        courierPicker = new ImageAccessPicker(this, result -> { handleCourierResult(result); return kotlin.Unit.INSTANCE; });
        localPicker = new ImageAccessPicker(this, result -> { handleLocalResult(result); return kotlin.Unit.INSTANCE; });
        mobilePicker = new ImageAccessPicker(this, result -> { handleMobileResult(result); return kotlin.Unit.INSTANCE; });
        otherPicker = new ImageAccessPicker(this, result -> { handleOtherResult(result); return kotlin.Unit.INSTANCE; });
    }

    private void handleFoodResult(ImageResult result) {
        if (result != null) {
            file_food = result.asFileBlocking(this);
            if (file_food != null) {
                clicked_image_url_food = file_food.getAbsolutePath();
                Bitmap bitmap = BitmapFactory.decodeFile(clicked_image_url_food);
                if (bitmap != null) {
                    try (FileOutputStream out = new FileOutputStream(clicked_image_url_food)) {
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        food_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void handleCourierResult(ImageResult result) {
        if (result != null) {
            file_courier = result.asFileBlocking(this);
            if (file_courier != null) {
                clicked_image_url_Courier = file_courier.getAbsolutePath();
                Bitmap bitmap = BitmapFactory.decodeFile(clicked_image_url_Courier);
                if (bitmap != null) {
                    try (FileOutputStream out = new FileOutputStream(clicked_image_url_Courier)) {
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        Courier_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void handleLocalResult(ImageResult result) {
        if (result != null) {
            file_local = result.asFileBlocking(this);
            if (file_local != null) {
                clicked_image_url_local = file_local.getAbsolutePath();
                Bitmap bitmap = BitmapFactory.decodeFile(clicked_image_url_local);
                if (bitmap != null) {
                    try (FileOutputStream out = new FileOutputStream(clicked_image_url_local)) {
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        Localconveyance_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void handleMobileResult(ImageResult result) {
        if (result != null) {
            file_mobile = result.asFileBlocking(this);
            if (file_mobile != null) {
                clicked_image_url_mobile = file_mobile.getAbsolutePath();
                Bitmap bitmap = BitmapFactory.decodeFile(clicked_image_url_mobile);
                if (bitmap != null) {
                    try (FileOutputStream out = new FileOutputStream(clicked_image_url_mobile)) {
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        MobileExpenses_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void handleOtherResult(ImageResult result) {
        if (result != null) {
            file_other = result.asFileBlocking(this);
            if (file_other != null) {
                clicked_image_url_other = file_other.getAbsolutePath();
                Bitmap bitmap = BitmapFactory.decodeFile(clicked_image_url_other);
                if (bitmap != null) {
                    try (FileOutputStream out = new FileOutputStream(clicked_image_url_other)) {
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        OtherExpenses_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

 /*   public void addHotel() {

        View layout = getLayoutInflater().inflate(R.layout.add_hotel, null);
        city = (Spinner) layout.findViewById(R.id.city);
        final Spinner state = (Spinner) layout.findViewById(R.id.state);
        Button savehotel = (Button) layout.findViewById(R.id.save);
        Button cancelhotel = (Button) layout.findViewById(R.id.cancel);
        final EditText name = (EditText) layout.findViewById(R.id.name);
        final EditText address = (EditText) layout.findViewById(R.id.address);
        ArrayList<StateModel> state_data = travellingStateList;
        state_data.add(0, new StateModel("Please Select State...", "", ""));
        ArrayAdapter state_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, state_data);
        state.setAdapter(state_adapter);
        state.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    StateModel stateModel = state_data.get(position);
                    String selectedstate = stateModel.getState_id();
                    volleyHelpers.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_CITY_MAPPED_LIST + selectedstate, 4);
                } else {
                    ArrayList<String> city_data = new ArrayList<>();
                    city_data.add(0, "Please Select City...");
                    ArrayAdapter city_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, city_data);
                    city.setAdapter(city_adapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        savehotel.setOnClickListener(v -> {
            if (city.getSelectedItemPosition() > 0
                    && state.getSelectedItemPosition() > 0
                    && name.getText().toString().length() != 0
                    && address.getText().toString().length() != 0) {
                Log.d("TAG", "addHotel: if");
                HashMap<String, String> queryValues = new HashMap<String, String>();
                queryValues.put("h_code", "");
                queryValues.put("h_name", name.getText().toString());
                queryValues.put("h_address", address.getText().toString());
                queryValues.put("h_city", city.getSelectedItem().toString());
                queryValues.put("h_state", state.getSelectedItem().toString());
                hotel_Name_text.setText(name.getText().toString());
                hotel_Name_text.setVisibility(View.VISIBLE);
                //hotel_Name.setVisibility(View.GONE);
                hotelAddress.setText(address.getText().toString());
                hotelCity.setText(city.getSelectedItem().toString());
                hotelState.setText(state.getSelectedItem().toString());
                HideKeyBoard.hideKeyboard(lMiscexpenses.this);
                dialog.dismiss();
            } else {
                Log.d("TAG", "addHotel: else");
                Toast.makeText(getBaseContext(), "Incomplete Details",
                        Toast.LENGTH_SHORT).show();
            }
        });
        cancelhotel.setOnClickListener(v -> {
            HideKeyBoard.hideKeyboard(lMiscexpenses.this);
            dialog.dismiss();
        });

        try {
            androidx.appcompat.app.AlertDialog.Builder adb = new androidx.appcompat.app.AlertDialog.Builder(this);
            dialog = adb.setView(layout).create();
            try {
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_MODE_CHANGED);
            } catch (Exception e) {
                e.printStackTrace();
            }
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(dialog.getWindow().getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.show();
            dialog.getWindow().setAttributes(lp);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
*/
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
        checkInDate.setText(s);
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
        checkOutDate.setText(s);
    }

    private void showDate3(int year, int month, int day) {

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
        submitDate.setText(s);
    }

    public void intent(Class<?> cls) {
        Intent i = new Intent(this, cls);
        startActivity(i);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

      //  getMenuInflater().inflate(R.menu.menu_home, menu);
        getMenuInflater().inflate(R.menu.menu_view_all, menu);
        super.onCreateOptionsMenu(menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.home) {
            intent(MainActivity.class);
            return true;
        } /*else if (item.getItemId() == R.id.view_all) {
            intent(MiscellaneousExpenseView.class);
            return true;
        }*/
        return false;
    }

    private void showDatePicker(View v) {

        DatePickerFragment date = new DatePickerFragment();
        Calendar calender = Calendar.getInstance();
        Bundle args = new Bundle();
        args.putInt("year", calender.get(Calendar.YEAR));
        args.putInt("month", calender.get(Calendar.MONTH));
        args.putInt("day", calender.get(Calendar.DAY_OF_MONTH));
        date.setArguments(args);
        if (v.getId() == R.id.cal_in) {
            date.setCallBack(ondate1);
        } else if (v.getId() == R.id.cal_out) {
            date.setCallBack(ondate2);
        }else if (v.getId() == R.id.submitDate) {
            date.setCallBack(ondate3);
            args.putInt("mindate", 10);
        }
        date.setArguments(args);
        date.show(getFragmentManager(), "Date Picker");
    }

    public void cam(int reqCode, String type) {
        try {
            // String newPicFile = job_no;
            SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
            String imageDate = sdf.format(new Date());
            //new code set proper name to file added by deepak 25may17
            String PATH = folder.getAbsolutePath() + File.separator + imageDate + "_" + type + ".jpg";
            file = new File(PATH);
            file.createNewFile();
            Uri outuri = Uri.fromFile(file);
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                intent.putExtra(MediaStore.EXTRA_OUTPUT, outuri);
            } else {
                // File file = new File(outuri.getPath());
                Uri photoUri = FileProvider.getUriForFile(getApplicationContext()
                        , getApplicationContext().getPackageName() + ".provider", file);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (intent.resolveActivity(getApplicationContext().getPackageManager()) != null) {
                startActivityForResult(intent, reqCode);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean checkEditText(EditText edit) {
        //return Integer.getInteger(edit.getText().toString()) != null;
        return edit.getText().length() == 0;
    }

    public void sendToServer(String jsonObject) {
        final String reqURL = SharedPere.Companion.getBaseUrl()+WebApi.POST_EXPENSES;
        Log.d("Expenses Post", reqURL);
        Log.d("Expenses Post Data", jsonObject);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, reqURL, response -> {
            Log.d("VOLLEY_POST","Expense Data Response : "+ response);
            try {
                Log.d("VOLLEY_POST", response.toString());
                JSONArray jsonArray = new JSONArray(response);
                JSONObject jsonObjectResponse = jsonArray.getJSONObject(0);
                if (jsonObjectResponse.getString("status").equalsIgnoreCase("yes")) {
                    Toast.makeText(TaDaActivity.this, "You have successfully save expense Detail.", Toast.LENGTH_SHORT).show();
                    clearUI();
                    onBackPressed();
                } else {
                    Toast.makeText(TaDaActivity.this, "Somthing Went Wrong\nUnable to save expense Detail.", Toast.LENGTH_SHORT).show();
                }
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(TaDaActivity.this, "Somthing Went Wrong", Toast.LENGTH_SHORT).show();
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }
        }, error -> {
            Toast.makeText(TaDaActivity.this, "Expense Post Error\n" + error, Toast.LENGTH_SHORT).show();
            if (progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<>();
                map.put("usersJSON", jsonObject);

                Log.d("TAG", "getParams: "+map);

                return map;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();
    }

    public void imgSendToServer(String jsonObject, String jsonobjectData) {
        final String reqURL = SharedPere.Companion.getBaseUrl()+WebApi.POST_EXPENSES_IMG;
        Log.d("Expenses Post", reqURL);
        Log.d("Expenses Post Data", jsonObject);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, reqURL, response -> {
            Log.d("VOLLEY_POST", "Expense Image Response : "+response);
            try {
                JSONArray jsonArray = new JSONArray(response);
                JSONObject jsonObjectResponse = jsonArray.getJSONObject(0);
                if (jsonObjectResponse.getString("status").equalsIgnoreCase("yes")) {
                    sendToServer(jsonobjectData);
                } else {
                    Toast.makeText(TaDaActivity.this, "Somthing Went Wrong\nUnable to save expense Detail.", Toast.LENGTH_SHORT).show();
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(TaDaActivity.this, "Somthing Went Wrong", Toast.LENGTH_SHORT).show();
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }
        }, error -> {
            Toast.makeText(TaDaActivity.this, "Image Post Error\n" + error, Toast.LENGTH_SHORT).show();
            if (progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<>();
                map.put("ImageUpload", jsonObject);
                return map;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();
    }

    public void clearUI() {

        try {
            FoodExpenses.setText("");
            CourierExpenses.setText("");
            Localconveyance.setText("");
            MobileExpenses.setText("");
            OtherExpenses.setText("");
            clicked_image_url_food = "";
            clicked_image_url_Courier = "";
            clicked_image_url_local = "";
            clicked_image_url_mobile = "";
            clicked_image_url_other = "";
            food_na = "";
            courier_na = "";
            local_na = "";
            mobile_na = "";
            other_na = "";
            //Travel Expense String
            travel_na = "";
            food_Pic.setImageBitmap(bitmap);
            Courier_Pic.setImageBitmap(bitmap);
            Localconveyance_Pic.setImageBitmap(bitmap);
            MobileExpenses_Pic.setImageBitmap(bitmap);
            OtherExpenses_Pic.setImageBitmap(bitmap);
            expense_date = "";
            submitDate.setText(getDate());
          //  HideKeyBoard.hideKeyboard(lMiscexpenses.this);
            checkInDate.setText("");
            checkOutDate.setText("");
            //roomCharge_.setText("");
            //name.setText("");
            //address.setText("");
            accomdationDays.setText("");
            hotelCity.setText("");
            hotelState.setText("");
            hotelAddress.setText("");
            totalExpense.setText("");
            //difference_.setText("");
            //travellingState.setSelection(0);
            //travellingCity.setSelection(0);
           // hotel_Name.setSelection(0);
            hotel_Name_text.setVisibility(View.GONE);
            hotel_Name_text.setText("");
           // hotel_Name.setVisibility(View.VISIBLE);
        } catch (Exception e) {
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        System.out.println("requestcode is-->" + requestCode);
        switch (requestCode) {
            case 10:
                System.out.println("camera enter" + requestCode);
                clicked_image_url_food = file.getAbsolutePath();
                if (new File(clicked_image_url_food).exists()) {
                    Bitmap bmp = BitmapFactory.decodeFile(clicked_image_url_food);
                    if (null != bmp) {
                        Bitmap bitmap;
                        BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                        bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(),
                                bitmapOptions);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_food);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

                        food_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));

                        Log.d("clicked_image_url", clicked_image_url_food);
                    }
                } else {
                    Log.d("clicked_image_url null-", clicked_image_url_food);
                }
                break;
            case 11:
                System.out.println("camera enter" + requestCode);
                clicked_image_url_Courier = file.getAbsolutePath();
                if (new File(clicked_image_url_Courier).exists()) {
                    Bitmap bmp = BitmapFactory.decodeFile(clicked_image_url_Courier);
                    if (null != bmp) {
                        Bitmap bitmap;
                        BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                        bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(),
                                bitmapOptions);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_Courier);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

                        Courier_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));

                        Log.d("image_Url_Courier", clicked_image_url_Courier);
                    }
                } else {
                    Log.d("clicked_image_url null-", clicked_image_url_food);
                }
                break;
            case 12:
                System.out.println("camera enter" + requestCode);
                clicked_image_url_local = file.getAbsolutePath();
                if (new File(clicked_image_url_local).exists()) {
                    Bitmap bmp = BitmapFactory.decodeFile(clicked_image_url_local);
                    if (null != bmp) {
                        Bitmap bitmap;
                        BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                        bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(),
                                bitmapOptions);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_local);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

                        Localconveyance_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));

                        Log.d("clicked_image_url_local", clicked_image_url_local);
                    }
                } else {
                    Log.d("image_url_local null-", clicked_image_url_local);
                }
                break;
            case 13:
                System.out.println("camera enter" + requestCode);
                clicked_image_url_mobile = file.getAbsolutePath();
                if (new File(clicked_image_url_mobile).exists()) {
                    Bitmap bmp = BitmapFactory.decodeFile(clicked_image_url_mobile);
                    if (null != bmp) {
                        Bitmap bitmap;
                        BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                        bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(),
                                bitmapOptions);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_mobile);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

                        MobileExpenses_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));

                        Log.d("image_url_mobile", clicked_image_url_mobile);
                    }
                } else {
                    Log.d("image_url_mobile null-", clicked_image_url_mobile);
                }
                break;
            case 14:
                System.out.println("camera enter" + requestCode);
                clicked_image_url_other = file.getAbsolutePath();
                if (new File(clicked_image_url_other).exists()) {
                    Bitmap bmp = BitmapFactory.decodeFile(clicked_image_url_other);
                    if (null != bmp) {
                        Bitmap bitmap;
                        BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                        bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(),
                                bitmapOptions);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_other);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

                        OtherExpenses_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));

                        Log.d("clicked_image_url_other", clicked_image_url_other);
                    }
                } else {
                    Log.d("image_url_other null-", clicked_image_url_other);
                }
                break;
            case 15:
                System.out.print("camera gallery" + requestCode);
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage = data.getData();
                    try {
                        clicked_image_url_food = file_food.getAbsolutePath();
                        InputStream inputStream = this.getContentResolver().openInputStream(selectImage);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_food);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        food_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                        System.out.println("Image is browsed from gallary");
                        System.out.println("getPath-->" + getPath(selectImage));
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getBaseContext(),
                                "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getBaseContext(), "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;
            case 16:
                System.out.print("camera gallery" + requestCode);
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage = data.getData();
                    try {
                        clicked_image_url_Courier = file_courier.getAbsolutePath();
                        InputStream inputStream = this.getContentResolver().openInputStream(selectImage);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_Courier);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        Courier_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));

                        System.out.println("Image is browsed from gallary");
                        System.out.print("getPath-->" + getPath(selectImage));
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getBaseContext(),
                                "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(getBaseContext(), "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }

                break;

            case 17:
                System.out.print("camera gallery" + requestCode);
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage = data.getData();
                    try {
                        clicked_image_url_local = file_local.getAbsolutePath();
                        InputStream inputStream = this.getContentResolver().openInputStream(selectImage);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_local);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);

                        Localconveyance_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));

                        System.out.println("Image is browsed from gallary");
                        System.out.print("getPath-->" + getPath(selectImage));
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getBaseContext(),
                                "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();

                    }
                } else {
                    Toast.makeText(getBaseContext(), "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }

                break;
            case 18:
                System.out.print("camera gallery" + requestCode);
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage = data.getData();
                    try {
                        clicked_image_url_mobile = file_mobile.getAbsolutePath();
                        InputStream inputStream = this.getContentResolver().openInputStream(selectImage);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_mobile);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        MobileExpenses_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                        System.out.println("Image is browsed from gallary");
                        System.out.print("getPath-->" + getPath(selectImage));
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getBaseContext(),
                                "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(getBaseContext(), "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }

                break;
            case 19:
                System.out.print("camera gallery" + requestCode);
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage = data.getData();
                    try {
                        clicked_image_url_other = file_other.getAbsolutePath();
                        InputStream inputStream = this.getContentResolver().openInputStream(selectImage);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out = null;
                        try {
                            out = new FileOutputStream(clicked_image_url_other);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                        bitmap = Utils.scaleBitmap(bitmap, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        OtherExpenses_Pic.setImageBitmap(ThumbnailUtils.extractThumbnail(bitmap, 80, 80));
                        System.out.println("Image is browsed from gallary");
                        System.out.print("getPath-->" + getPath(selectImage));
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getBaseContext(),
                                "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(getBaseContext(), "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;

        }
        super.onActivityResult(requestCode, resultCode, data);

    }
    public String getPath(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = this.managedQuery(uri, projection, null, null, null);
        this.startManagingCursor(cursor);
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        return cursor.getString(column_index);
    }

    private String getDate() {
        Date date = new Date(new Date().getTime());
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        return formatter.format(date);
    }

    public int get_count_of_days(String Created_date_String, String Expire_date_String) {

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date Created_convertedDate = null, Expire_CovertedDate = null, todayWithZeroTime = null;
        try {
            Created_convertedDate = dateFormat.parse(Created_date_String);
            Expire_CovertedDate = dateFormat.parse(Expire_date_String);
            Date today = new Date();
            todayWithZeroTime = dateFormat.parse(dateFormat.format(today));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        int c_year = 0, c_month = 0, c_day = 0;
        Calendar c_cal = Calendar.getInstance();
        c_cal.setTime(Created_convertedDate);
        c_year = c_cal.get(Calendar.YEAR);
        c_month = c_cal.get(Calendar.MONTH);
        c_day = c_cal.get(Calendar.DAY_OF_MONTH);
        Calendar e_cal = Calendar.getInstance();
        e_cal.setTime(Expire_CovertedDate);
        int e_year = e_cal.get(Calendar.YEAR);
        int e_month = e_cal.get(Calendar.MONTH);
        int e_day = e_cal.get(Calendar.DAY_OF_MONTH);
        //System.out.println("Expire_CovertedDate"+e_year+" "+e_month+"  "+e_day);
        Calendar date1 = Calendar.getInstance();
        Calendar date2 = Calendar.getInstance();
        date1.clear();
        date1.set(c_year, c_month, c_day);
        date2.clear();
        date2.set(e_year, e_month, e_day);
        long diff = date2.getTimeInMillis() - date1.getTimeInMillis();
        // System.out.println(date1.getTimeInMillis()+"getTimeInMillis"+date2.getTimeInMillis());
        float dayCount = (float) diff / (24 * 60 * 60 * 1000);
        return (int) dayCount;
    }

   /* @Override
    public void onAPIResponse(int apiNumber, String response) {
        switch (apiNumber) {
            case 1:
                parseStateResponse(response);
                break;
            case 2:
                parseCityResponse(response);
                break;
            case 3:
                parseHotelResponse(response);
                break;
            case 4:
                parseCityForHotelResponse(response);
                break;
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }*/

 /*   private void parseStateResponse(String response) {
        try {
            JSONArray jsonArray = new JSONArray(response);
            travellingStateList = new ArrayList<>();
            travellingStateList.add(0, new StateModel("Please Select", "", ""));
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    StateModel stateModel = new StateModel();
                    stateModel.setState_code(obj.get("state_code").toString());
                    stateModel.setState_id(obj.get("_id").toString());
                    stateModel.setState_name(obj.getString("state_name"));
                    travellingStateList.add(stateModel);
                }
            }
            ArrayAdapter state_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, travellingStateList);
            travellingState.setAdapter(state_adapter);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    private void parseCityResponse(String response) {
        try {
            JSONArray jsonArray = new JSONArray(response);
            travellingCityList = new ArrayList<>();
            travellingCityList.add(0, new CityMaster("Please Select", ""));
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    CityMaster cityMaster = new CityMaster();
                    cityMaster.setCityCode(obj.get("_id").toString());
                    cityMaster.setCityName(obj.get("city_name").toString());
                    cityMaster.setState_id(obj.getString("state_id"));
                    travellingCityList.add(cityMaster);
                }
            }
            ArrayAdapter city_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, travellingCityList);
            travellingCity.setAdapter(city_adapter);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    private void parseHotelResponse(String response) {
        try {
            JSONArray jsonArray = new JSONArray(response);
            hotelDetailList = new ArrayList<>();
            hotelDetailList.add(0, new HotelMaster("Please Select", "", "", "", ""));
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    HotelMaster hotelMaster = new HotelMaster();
                    hotelMaster.setHAddress(obj.getString("h_address"));
                    hotelMaster.setHCity(obj.getString("h_city"));
                    hotelMaster.setHCode(obj.getString("h_code"));
                    hotelMaster.setHName(obj.getString("h_name"));
                    hotelMaster.setHState(obj.getString("h_state"));
                    hotelDetailList.add(hotelMaster);
                }
            }
            hotelDetailList.add(jsonArray.length() + 1, new HotelMaster("Others", "", "", "", ""));
            ArrayAdapter hotel_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, hotelDetailList);
            hotel_Name.setAdapter(hotel_adapter);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    private void parseCityForHotelResponse(String response) {
        try {
            JSONArray jsonArray = new JSONArray(response);
            hotelCityList = new ArrayList<>();
            hotelCityList.add(0, new CityMaster("Please Select", ""));
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    CityMaster cityMaster = new CityMaster();
                    cityMaster.setCityCode(obj.get("_id").toString());
                    cityMaster.setCityName(obj.get("city_name").toString());
                    cityMaster.setState_id(obj.getString("state_id"));
                    hotelCityList.add(cityMaster);
                }
            }
            ArrayAdapter city_adapter = new ArrayAdapter<>(lMiscexpenses.this, R.layout.support_simple_spinner_dropdown_item, travellingCityList);
            city.setAdapter(city_adapter);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
*/
    private Bitmap Shrinkmethod(String file, int width, int height) {

        BitmapFactory.Options bitopt = new BitmapFactory.Options();
        bitopt.inJustDecodeBounds = true;
        Bitmap bit = BitmapFactory.decodeFile(file, bitopt);
        int h = (int) Math.ceil(bitopt.outHeight / (float) height);
        int w = (int) Math.ceil(bitopt.outWidth / (float) width);
        if (h > 1 || w > 1) {
            if (h > w) {
                bitopt.inSampleSize = h;
            } else {
                bitopt.inSampleSize = w;
            }
        }
        bitopt.inJustDecodeBounds = false;
        bit = BitmapFactory.decodeFile(file, bitopt);
        return bit;
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {

    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public TadaActivityBinding getViewBinding() {
        return TadaActivityBinding.inflate(getLayoutInflater());
    }

    private class MyWatcher implements TextWatcher {

        Pattern p = Pattern.compile("^[a-zA-Z0-9]*$");
        EditText editText;

        MyWatcher(EditText editText) {
            this.editText = editText;
        }

        @Override
        public void afterTextChanged(Editable s) {
           /* if (editText.getId() == R.id.roomCharge_) {
                if (roomCharge_.getText().toString().isEmpty()) {
                    totalExpense.setText("");
                    difference_.setText("");
                    calculateExpense();
                }
                if (!roomCharge_.getText().toString().isEmpty() && !accomdationDays.getText().toString().isEmpty()) {
                    long total = Long.parseLong(roomCharge_.getText().toString()) * Long.parseLong(accomdationDays.getText().toString());
                    totalExpense.setText(String.valueOf(total));
                    calculateExpense();
                    try {
                        long difference = total - (Long.parseLong(accomdationDays.getText().toString()) * Long.parseLong(limit_hotel.getText().toString()));
                        difference_.setText("" + Math.abs(difference));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } else*/ if (editText.getId() == R.id.checkInDate) {
                if (!checkInDate.getText().toString().isEmpty() && !checkOutDate.getText().toString().isEmpty()) {
                    int days = get_count_of_days(checkInDate.getText().toString(), checkOutDate.getText().toString());
                    if (days <= 0) {
                        Toast.makeText(getBaseContext(), "Please select the CheckOut date,next date to the CheckIn.", Toast.LENGTH_LONG).show();
                        accomdationDays.setText("");
                        checkOutDate.setText("");
                        totalExpense.setText("");
                    } else if (days >= 100) {
                        Toast.makeText(getBaseContext(), "Accomdation is available only for 99 days.", Toast.LENGTH_LONG).show();
                        accomdationDays.setText("");
                        checkOutDate.setText("");
                        totalExpense.setText("");
                    } else {
                        accomdationDays.setText(String.valueOf(days));
                    }
                    //System.out.println(" checkOutDate days are : "+days);
                }
            } else if (editText.getId() == R.id.checkOutDate) {
                if (!checkInDate.getText().toString().isEmpty() && !checkOutDate.getText().toString().isEmpty()) {
                    //System.out.println(checkInDate.getText().toString()+checkOutDate.getText().toString());
                    int days = get_count_of_days(checkInDate.getText().toString(), checkOutDate.getText().toString());
                    if (days <= 0) {
                        Toast.makeText(getBaseContext(), "Please select the CheckOut date,next date to the CheckIn.", Toast.LENGTH_LONG).show();
                        accomdationDays.setText("");
                        checkOutDate.setText("");
                        totalExpense.setText("");
                        calculateExpense();
                    } else if (days >= 100) {
                        Toast.makeText(getBaseContext(), "accommodation is available only for 99 days.", Toast.LENGTH_LONG).show();
                        accomdationDays.setText("");
                        checkOutDate.setText("");
                        totalExpense.setText("");
                        calculateExpense();
                    } else {
                        accomdationDays.setText(String.valueOf(days));
                        calculateExpense();
                    }
                }
            }
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count,
                                      int after) {
            // TODO Auto-generated method stub
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before,
                                  int count) {
            // TODO Auto-generated method stub
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this,sharedPrefs);
    }
}