package com.csplmrepair.microtek.ui.stock.defective;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDiskIOException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModel;

import com.airbnb.lottie.LottieAnimationView;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.imageaccesslib.launcher.ImageAccessPicker;
import com.csplmrepair.imageaccesslib.model.ImageResult;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.JobModel;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.databinding.ActivityPartFoundDefective2Binding;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.ImageHelper;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewPartDefectScanActivity;
import com.csplmrepair.microtek.ui.utils.PathUtil;
import com.csplmrepair.microtek.ui.utils.ProgressDialogHandler;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;
import com.toptoche.searchablespinnerlibrary.SearchableSpinner;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartFoundDefectiveActivity extends BaseActivity<ActivityPartFoundDefective2Binding, ViewModel> implements View.OnClickListener, View.OnLongClickListener {
    String[] perms = {"android.permission.CAMERA", "android.permission.WRITE_EXTERNAL_STORAGE"};
    int permsRequestCodeCAMERA1 = 201;
    int permsRequestCodeCAMERA5 = 205;
    int permsRequestCodeCAMERA2 = 202;
    int permsRequestCodeCAMERA3 = 203;
    int permsRequestCodeGALLERY1 = 301;
    int permsRequestCodeGALLERY2 = 302;
    int permsRequestCodeGALLERY3 = 303;
    int permsRequestCodeGALLERY5 = 305;
    boolean CAMERA;
    boolean WRITE_EXTERNAL_STORAGE;
    AlertDialog alert;
    ProgressDialogHandler pd;
    ProgressDialog pDialog;
    Spinner jobSpinner;
    SearchableSpinner partsSpinner;
    EditText complainRemarks, part_qtyedit;
    ImageView image_camera1, image_camera2, image_camera3, imageView1, imageView2, imageView3, image_show1, image_show2, image_show3;
    ImageView imageView5, image_camera5, image_show5;
    File fileImage1, fileImage2, fileImage3, fileImage5;
    Bitmap bp = null;
    Bitmap bp1 = null;
    Bitmap bp2 = null;
    boolean ic, ic1, ic2;
    public int RESULT_CODE = -1;
    String ImagePath1, ImagePath2, ImagePath3, ImagePath5;
    String fileName1 = "", fileName2 = "", fileName3 = "", fileName5 = "", encodedString = "", encodedString1 = "", encodedString2 = "", encodedString5 = "";
    File folder;
    String PATH;
    Uri picUri1, picUri2, picUri3, picUri5;
    Button save_btn;
    List<Stock> stocks = new ArrayList<>();
    String stock_report_link = "";
    SharedPrefs sharedPrefs;
    DataSync dataSyncService;
    ArrayAdapter replacemnetAdpter;
    ArrayList<JobModel> complaintModelArrayList;
    private RequestQueue requestQueue;
    LinearLayout part_layoutQty, scan_layout, serial_img_layout;
    LottieAnimationView img_qrcode;
    public EditText partcodename;
    ImageView toolbar_view;
    Boolean partcodeScan = false;

    private ActivityPartFoundDefective2Binding binding;
    private ImageAccessPicker image1Picker, image2Picker, image3Picker, image5Picker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

       /* setContentView(R.layout.activity_part_found_defective2);*/

        setStatusAndNavigation(getBind().main);
        binding = getBind();
        initLauncher();

        requestQueue = Volley.newRequestQueue(PartFoundDefectiveActivity.this);
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        sharedPrefs = new SharedPrefs(PartFoundDefectiveActivity.this);
        dataSyncService = new DataSync(PartFoundDefectiveActivity.this);
        try {
            //for creating custom folder for application
            folder = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES).getAbsolutePath() + "/MicroTake");
            if (!folder.exists()) {
                folder.mkdir();
            }
            SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
            String imageDate = sdf.format(new Date());
            PATH = folder.getAbsolutePath() + File.separator + imageDate + sharedPrefs.getEngId();
        } catch (Exception e) {
            e.printStackTrace();
        }
        pDialog = new ProgressDialog(this);
        pDialog.setIndeterminate(false);
        pDialog.setCancelable(false);
        pDialog.setMessage("Getting Response....");
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Part Found Defective");
        scan_layout = findViewById(R.id.scan_layout);
        partcodename = findViewById(R.id.partcodename);
        img_qrcode = findViewById(R.id.img_qrcode);
        toolbar_view = findViewById(R.id.toolbar_view);
        partsSpinner = findViewById(R.id.partsSpinner);
        partsSpinner.setTitle("");
        image_show5 = findViewById(R.id.image_show5);
        partsSpinner.setPositiveButton("");
        part_layoutQty = findViewById(R.id.part_layoutQty);
        jobSpinner = findViewById(R.id.jobSpinner);
        complainRemarks = findViewById(R.id.complainRemarks);
        part_qtyedit = findViewById(R.id.part_qtyedit);
        image_camera1 = findViewById(R.id.image_camera1);
        image_camera1.setOnClickListener(this);
        image_camera2 = findViewById(R.id.image_camera2);
        image_camera2.setOnClickListener(this);
        image_camera3 = findViewById(R.id.image_camera3);
        image_camera3.setOnClickListener(this);
        imageView1 = findViewById(R.id.imageView1);
        imageView1.setOnClickListener(this);
        imageView2 = findViewById(R.id.imageView2);
        imageView2.setOnClickListener(this);
        imageView3 = findViewById(R.id.imageView3);
        imageView3.setOnClickListener(this);
        image_show1 = findViewById(R.id.image_show1);
        image_show1.setOnLongClickListener(this);
        image_show2 = findViewById(R.id.image_show2);
        image_show2.setOnLongClickListener(this);
        image_show3 = findViewById(R.id.image_show3);
        image_show3.setOnLongClickListener(this);
        save_btn = findViewById(R.id.save_btn);
        save_btn.setOnClickListener(this);
        imageView5 = findViewById(R.id.imageView5);
        imageView5.setOnClickListener(this);
        image_camera5 = findViewById(R.id.image_camera5);
        image_camera5.setOnClickListener(this);
        serial_img_layout = findViewById(R.id.serial_img_layout);
        toolbar_view.setOnClickListener(view -> intent(PartDefectiveListActivity.class));


        partcodename.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String serialNo = s.toString();
                if (!partcodeScan) {
                   // serial_img_layout.setVisibility(VISIBLE);
                    serial_img_layout.setVisibility(GONE);
                } else {
                    serial_img_layout.setVisibility(GONE);
                }
            }
        });

        img_qrcode.setOnClickListener(v -> {
            //ScanActivity
            Intent intent = new Intent(PartFoundDefectiveActivity.this, NewPartDefectScanActivity.class);
            startActivityForResult(intent, 9);
        });

        pd = new ProgressDialogHandler(PartFoundDefectiveActivity.this);
        pd.setMassage("Please Wait...");
        pd.show();


        complaintModelArrayList = new ArrayList<>();
        JobModel requestReasonModel = new JobModel();
        requestReasonModel.setJob_no("Please Select");
        complaintModelArrayList.add(0, requestReasonModel);
        setJobAdaptor(complaintModelArrayList);


        getMethodPart(SharedPere.Companion.getBaseUrl()+WebApi.GET_ENG_STOCK + sharedPrefs.getEngId());
        getMethodJOBNo(SharedPere.Companion.getBaseUrl()+WebApi.GET_COMPLAINT + sharedPrefs.getEngId());

        part_qtyedit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

                String qty = String.valueOf(s);
                try {

                    if (Integer.parseInt(qty) <= Integer.parseInt(stocks.get(partsSpinner.getSelectedItemPosition()).getFreshQty())) {
                        //part_qtyedit.setText(qty);
                    } else {
                        //  part_qtyedit.setText("0");
                        Toast.makeText(PartFoundDefectiveActivity.this, "This part qty avilable" + Integer.parseInt(stocks.get(partsSpinner.getSelectedItemPosition()).getFreshQty()), Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    // part_qtyedit.setText("0");
                    e.printStackTrace();
                }
            }
        });

        partsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    part_layoutQty.setVisibility(View.VISIBLE);
                    if (Integer.parseInt(stocks.get(position).getFreshQty()) > 0) {
                        part_qtyedit.setText("1");
                    } else {
                        Toast.makeText(PartFoundDefectiveActivity.this, "This part qty avilable" + Integer.parseInt(stocks.get(partsSpinner.getSelectedItemPosition()).getFreshQty()), Toast.LENGTH_LONG).show();
                        part_qtyedit.setText("0");
                    }
                    if (stocks.get(position).getPartSerial().equalsIgnoreCase("Y")) {
                        scan_layout.setVisibility(VISIBLE);
                    } else {
                        scan_layout.setVisibility(GONE);
                    }
                } else {
                    part_qtyedit.setText("0");
                    scan_layout.setVisibility(GONE);
                    part_layoutQty.setVisibility(GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                scan_layout.setVisibility(GONE);
            }
        });


    }

    private void initLauncher() {
        image1Picker = new ImageAccessPicker(this, result -> {
            if (result != null) handleImage1Result(result);
            return kotlin.Unit.INSTANCE;
        });
        image2Picker = new ImageAccessPicker(this, result -> {
            if (result != null) handleImage2Result(result);
            return kotlin.Unit.INSTANCE;
        });
        image3Picker = new ImageAccessPicker(this, result -> {
            if (result != null) handleImage3Result(result);
            return kotlin.Unit.INSTANCE;
        });
        image5Picker = new ImageAccessPicker(this, result -> {
            if (result != null) handleImage5Result(result);
            return kotlin.Unit.INSTANCE;
        });
    }

    private void handleImage1Result(ImageResult result) {
        if (result != null) {
            fileImage1 = result.asFileBlocking(this);
            if (fileImage1 != null) {
                ImagePath1 = fileImage1.getAbsolutePath();
                scanFile(ImagePath1);
                BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                Bitmap bitmap = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(), bitmapOptions);
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(ImagePath1);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                }
                bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, ImagePath1);
                if (out != null) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                }
                Picasso.get().load(fileImage1).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(image_show1);
                Bitmap bitmap111 = Shrinkmethod(fileImage1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedString = Base64.encodeToString(byte_arr, 0);
                fileName1 = fileImage1.getAbsolutePath().substring(fileImage1.getAbsolutePath().lastIndexOf("/") + 1);
                bp = bitmap111;
                ic = true;
            }
        }
    }

    private void handleImage2Result(ImageResult result) {
        if (result != null) {
            fileImage2 = result.asFileBlocking(this);
            if (fileImage2 != null) {
                ImagePath2 = fileImage2.getAbsolutePath();
                scanFile(ImagePath2);
                BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options();
                Bitmap bitmap1 = BitmapFactory.decodeFile(fileImage2.getAbsolutePath(), bitmapOptions1);
                FileOutputStream out1 = null;
                try {
                    out1 = new FileOutputStream(ImagePath2);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                }
                bitmap1 = ImageHelper.compressImage(bitmap1, bitmapOptions1, ImagePath2);
                if (out1 != null) {
                    bitmap1.compress(Bitmap.CompressFormat.JPEG, 95, out1);
                }
                Picasso.get().load(fileImage2).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(image_show2);
                Bitmap bitmap222 = Shrinkmethod(fileImage2.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                bitmap222.compress(Bitmap.CompressFormat.PNG, 90, stream2);
                byte[] byte_arr2 = stream2.toByteArray();
                encodedString1 = Base64.encodeToString(byte_arr2, 0);
                fileName2 = fileImage2.getAbsolutePath().substring(fileImage2.getAbsolutePath().lastIndexOf("/") + 1);
                bp1 = bitmap222;
                ic1 = true;
            }
        }
    }

    private void handleImage3Result(ImageResult result) {
        if (result != null) {
            fileImage3 = result.asFileBlocking(this);
            if (fileImage3 != null) {
                ImagePath3 = fileImage3.getAbsolutePath();
                scanFile(ImagePath3);
                BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();
                Bitmap bitmap2 = BitmapFactory.decodeFile(fileImage3.getAbsolutePath(), bitmapOptions2);
                FileOutputStream out2 = null;
                try {
                    out2 = new FileOutputStream(ImagePath3);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                }
                bitmap2 = ImageHelper.compressImage(bitmap2, bitmapOptions2, ImagePath3);
                if (out2 != null) {
                    bitmap2.compress(Bitmap.CompressFormat.JPEG, 95, out2);
                }
                Picasso.get().load(fileImage3).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(image_show3);
                Bitmap bitmap333 = Shrinkmethod(fileImage3.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
                bitmap333.compress(Bitmap.CompressFormat.PNG, 90, stream3);
                byte[] byte_arr3 = stream3.toByteArray();
                encodedString2 = Base64.encodeToString(byte_arr3, 0);
                fileName3 = fileImage3.getAbsolutePath().substring(fileImage3.getAbsolutePath().lastIndexOf("/") + 1);
                bp2 = bitmap333;
                ic2 = true;
            }
        }
    }

    private void handleImage5Result(ImageResult result) {
        if (result != null) {
            fileImage5 = result.asFileBlocking(this);
            if (fileImage5 != null) {
                ImagePath5 = fileImage5.getAbsolutePath();
                scanFile(ImagePath5);
                BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                Bitmap bitmap = BitmapFactory.decodeFile(fileImage5.getAbsolutePath(), bitmapOptions);
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(ImagePath5);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                }
                bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, ImagePath5);
                if (out != null) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                }
                Picasso.get().load(fileImage5).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(image_show5);
                Bitmap bitmap111 = Shrinkmethod(fileImage5.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedString5 = Base64.encodeToString(byte_arr, 0);
                fileName5 = fileImage5.getAbsolutePath().substring(fileImage5.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.image_camera1) {
            image1Picker.captureFromCamera();
        } else if (id == R.id.image_camera2) {
            image2Picker.captureFromCamera();
        } else if (id == R.id.image_camera3) {
            image3Picker.captureFromCamera();
        } else if (id == R.id.imageView1) {
            image1Picker.pickFromGallery();
        } else if (id == R.id.imageView2) {
            image2Picker.pickFromGallery();

        } else if (id == R.id.imageView3) {
            image3Picker.pickFromGallery();

        } else if (id == R.id.save_btn) {
            save_btn.setVisibility(GONE);
            saveComplaint();
        } else if (id == R.id.image_camera5) {
            image5Picker.captureFromCamera();
        } else if (id == R.id.imageView5) {
            image5Picker.pickFromGallery();

        }
        else if (id == R.id.imageView5) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
                requestPermissions(perms, permsRequestCodeGALLERY5);
            } else {
                gallary5();
            }
        }
    }

//    @Override
//    public void onClick(View v) {
//        switch (v.getId()) {
//            case R.id.image_camera1:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeCAMERA1);
//                } else {
//                    camera1();
//                }
//                break;
//            case R.id.image_camera2:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeCAMERA2);
//                } else {
//                    camera2();
//                }
//                break;
//            case R.id.image_camera3:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeCAMERA3);
//                } else {
//                    camera3();
//                }
//                break;
//            case R.id.imageView1:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeGALLERY1);
//                } else {
//                    gallary1();
//                }
//                break;
//            case R.id.imageView2:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeGALLERY2);
//                } else {
//                    gallary2();
//                }
//                break;
//            case R.id.imageView3:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeGALLERY3);
//                } else {
//                    gallary3();
//                }
//                break;
//            case R.id.save_btn:
//                save_btn.setVisibility(View.GONE);
//                saveComplaint();
//                break;
//
//            case R.id.image_camera5:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeCAMERA5);
//                } else {
//                    camera5();
//                }
//                break;
//
//
//            case R.id.imageView5:
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT <= 32) {
//                    requestPermissions(perms, permsRequestCodeGALLERY5);
//                } else {
//                    gallary5();
//                }
//                break;
//
//        }
//
//    }

    @Override
    public boolean onLongClick(View v) {
        int id = v.getId();

        if (id == R.id.image_show1) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Do you want to delete this Picture ?")
                    .setCancelable(false)
                    .setPositiveButton("Yes", (dialog, dialogId) -> {
                        bp = null;
                        ImagePath1 = null;
                        ic = false;
                        image_show1.setImageBitmap(bp);
                        Toast.makeText(PartFoundDefectiveActivity.this, "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", (dialog, dialogId) -> dialog.cancel());
            alert = builder.create();
            alert.setTitle("Micro Take");
            alert.show();
            return true;

        } else if (id == R.id.image_show2) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Do you want to delete this Picture ?")
                    .setCancelable(false)
                    .setPositiveButton("Yes", (dialog, dialogId) -> {
                        bp1 = null;
                        ImagePath2 = null;
                        ic1 = false;
                        image_show2.setImageBitmap(bp1);
                        Toast.makeText(PartFoundDefectiveActivity.this, "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", (dialog, dialogId) -> dialog.cancel());
            alert = builder.create();
            alert.setTitle("Micro take");
            alert.show();
            return true;

        } else if (id == R.id.image_show3) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Do you want to delete this Picture ?")
                    .setCancelable(false)
                    .setPositiveButton("Yes", (dialog, dialogId) -> {
                        bp2 = null;
                        ImagePath3 = null;
                        ic2 = false;
                        image_show3.setImageBitmap(bp2);
                        Toast.makeText(PartFoundDefectiveActivity.this, "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", (dialog, dialogId) -> dialog.cancel());
            alert = builder.create();
            alert.setTitle("Micro take");
            alert.show();
            return true;
        }

        return true;
    }


  /*  @Override
    public boolean onLongClick(View v) {
        switch (v.getId()) {
            case R.id.image_show1: {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage("Do you want to delete this Picture ?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", (dialog, id) -> {
                            bp = null;
                            ImagePath1 = null;
                            ic = false;
                            image_show1.setImageBitmap(bp);
                            Toast.makeText(PartFoundDefectiveActivity.this,
                                    "PICTURE DELETED",
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", (dialog, id) -> {
                            // Action for 'NO' Button
                            dialog.cancel();
                        });
                alert = builder.create();
                // Setting the title manually
                alert.setTitle("Micro Take");
                alert.show();
                return true;
            }
            case R.id.image_show2: {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage("Do you want to delete this Picture ?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", (dialog, id) -> {
                            bp1 = null;
                            ImagePath2 = null;
                            ic1 = false;
                            image_show2.setImageBitmap(bp1);
                            Toast.makeText(PartFoundDefectiveActivity.this,
                                    "PICTURE DELETED",
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", (dialog, id) -> {
                            // Action for 'NO' Button
                            dialog.cancel();
                        });
                alert = builder.create();
                // Setting the title manually
                alert.setTitle("Micro take");
                alert.show();
                return true;
            }
            case R.id.image_show3: {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage("Do you want to delete this Picture ?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", (dialog, id) -> {
                            bp2 = null;
                            ImagePath3 = null;
                            ic2 = false;
                            image_show3.setImageBitmap(bp2);
                            Toast.makeText(PartFoundDefectiveActivity.this,
                                    "PICTURE DELETED",
                                    Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", (dialog, id) -> {
                            // Action for 'NO' Button
                            dialog.cancel();
                        });
                alert = builder.create();
                // Setting the title manually
                alert.setTitle("Micro take");
                alert.show();
                return true;
            }

        }

        return true;
    }*/

    private File getOutputMediaFile(String fileName) {

        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES).getAbsolutePath(), "/MicrotekImages");
        /** Create the storage directory if it does not exist */
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        /** Create a media file name */
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File mediaFile;
        mediaFile = new File(mediaStorageDir.getPath() + File.separator +
                "IMG_" + timeStamp + sharedPrefs.getEngId() + fileName + ".jpg");
        return mediaFile;
    }

    private void camera5() {
        try {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File file = getOutputMediaFile("_5");
            if (file != null) {
                ImagePath5 = file.getAbsolutePath();
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    picUri5 = Uri.fromFile(file); // create
                } else {
                    picUri5 = FileProvider.getUriForFile(getApplicationContext()
                            , getApplicationContext().getPackageName() + ".provider", file);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.putExtra(MediaStore.EXTRA_OUTPUT, picUri5); // set the image file
                startActivityForResult(i, 10);
                RESULT_CODE = 10;
                Log.d("requestCode:", ":" + 10);
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "File not created",
                    Toast.LENGTH_SHORT).show();
        }
    }

    public void gallary5() {

        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage5 = new File(PATH + "_Image5.jpg");
        ImagePath5 = fileImage5.getAbsolutePath();
        RESULT_CODE = 11;
        startActivityForResult(photoPickerIntent, 11);

    }

    private void camera1() {
        try {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File file = getOutputMediaFile("_1");
            if (file != null) {
                ImagePath1 = file.getAbsolutePath();
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    picUri1 = Uri.fromFile(file); // create
                } else {
                    picUri1 = FileProvider.getUriForFile(getApplicationContext()
                            , getApplicationContext().getPackageName() + ".provider", file);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.putExtra(MediaStore.EXTRA_OUTPUT, picUri1); // set the image file
                startActivityForResult(i, 2);
                RESULT_CODE = 2;
                Log.d("requestCode:", ":" + 2);
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "File not created",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void camera2() {
        try {

            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File file = getOutputMediaFile("_2");
            if (file != null) {
                ImagePath2 = file.getAbsolutePath();
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    picUri2 = Uri.fromFile(file); // create
                } else {
                    picUri2 = FileProvider.getUriForFile(getApplicationContext()
                            , getApplicationContext().getPackageName() + ".provider", file);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.putExtra(MediaStore.EXTRA_OUTPUT, picUri2); // set the image file
                startActivityForResult(i, 4);
                Log.d("requestCode:", ":" + 4);
                RESULT_CODE = 4;
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "File not created",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void camera3() {
        try {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File file = getOutputMediaFile("_SRNO");
            if (file != null) {
                ImagePath3 = file.getAbsolutePath();
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    picUri3 = Uri.fromFile(file); // create
                } else {
                    picUri3 = FileProvider.getUriForFile(getApplicationContext()
                            , getApplicationContext().getPackageName() + ".provider", file);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.putExtra(MediaStore.EXTRA_OUTPUT, picUri3); // set the image file
                startActivityForResult(i, 6);
                RESULT_CODE = 6;
                Log.d("requestCode:", ":" + 6);
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "File not created",
                    Toast.LENGTH_SHORT).show();
        }
    }


    public void gallary1() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage1 = new File(PATH + "_Image1.jpg");
        ImagePath1 = fileImage1.getAbsolutePath();
        RESULT_CODE = 1;
        startActivityForResult(photoPickerIntent, 1);

    }

    public void gallary2() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage2 = new File(PATH + "_Image2.jpg");
        ImagePath2 = fileImage2.getAbsolutePath();
        RESULT_CODE = 3;
        startActivityForResult(photoPickerIntent, 3);

    }

    public void gallary3() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage3 = new File(PATH + "_Image3.jpg");
        ImagePath3 = fileImage3.getAbsolutePath();
        RESULT_CODE = 5;
        startActivityForResult(photoPickerIntent, 5);

    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 201) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                camera1();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 202) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                camera2();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 203) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                camera3();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 301) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                gallary1();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 302) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                gallary2();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 303) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                gallary3();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 205) {
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Intent intent5 = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                camera5();
            }
        }
        if (requestCode == 305) {
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                gallary5();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }

    }


    public void saveComplaint() {
        JSONObject jsonObjectImg = new JSONObject();
        JSONObject jsonObjectDetail = new JSONObject();

        if (partsSpinner.getSelectedItemPosition() == 0) {
            save_btn.setVisibility(VISIBLE);
            Toast.makeText(PartFoundDefectiveActivity.this, "Please select part", Toast.LENGTH_LONG).show();
            return;
        }

        if(jobSpinner.getSelectedItemPosition() == 0) {
            save_btn.setVisibility(VISIBLE);
            Toast.makeText(PartFoundDefectiveActivity.this, "Please select job number", Toast.LENGTH_LONG).show();
            return;
        }


        if (scan_layout.getVisibility() == VISIBLE) {
            save_btn.setVisibility(VISIBLE);
            if (partcodename.getText().toString().length() < 5 || partcodename.getText().toString().isEmpty()) {
                Toast.makeText(PartFoundDefectiveActivity.this, "Please scan  serial no", Toast.LENGTH_LONG).show();
                return;
            }
        }
        if (part_qtyedit.getText().toString().equals("0") || part_qtyedit.getText().toString().equals("")) {
            save_btn.setVisibility(VISIBLE);
            Toast.makeText(PartFoundDefectiveActivity.this, "Please add qty", Toast.LENGTH_LONG).show();
            return;
        }
        if (Integer.parseInt(part_qtyedit.getText().toString()) > Integer.parseInt(stocks.get(partsSpinner.getSelectedItemPosition()).getFreshQty())) {
            part_qtyedit.setText("");
            save_btn.setVisibility(VISIBLE);
            Toast.makeText(PartFoundDefectiveActivity.this, "This part qty available:" + " " + Integer.parseInt(stocks.get(partsSpinner.getSelectedItemPosition()).getFreshQty()), Toast.LENGTH_LONG).show();

            return;
        }

        if (complainRemarks.getText().toString().isEmpty()) {
            save_btn.setVisibility(VISIBLE);
            Toast.makeText(PartFoundDefectiveActivity.this, "Please add remark", Toast.LENGTH_LONG).show();
            return;
        }

       /* try {
            save_btn.setVisibility(GONE);
            jsonObjectImg.put("job_no", jobSpinner.getSelectedItem());
            if (ImagePath1 != "") {
                String fileNameSegments[] = ImagePath1.split("/");
                String fileName = fileNameSegments[fileNameSegments.length - 1];
                jsonObjectDetail.put("fileName", fileName);
                jsonObjectImg.put("fileName", fileName);
                if (new File(ImagePath1).exists()) {
                    Bitmap bitmap = Shrinkmethod(ImagePath1, 3000, 3000);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                    byte[] byte_arr = stream.toByteArray();
                    jsonObjectImg.put("encodedString", Base64.encodeToString(byte_arr, 0));
                } else {
                    jsonObjectImg.put("encodedString", "");
                    Toast.makeText(this, "This image not supported.", Toast.LENGTH_LONG).show();
                          return;
                }
            }
            else {
                jsonObjectDetail.put("fileName", "");
                jsonObjectImg.put("fileName", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
*/


        /* try {
            if (ImagePath2 != "") {
                String fileNameSegments[] = ImagePath2.split("/");
                String fileName = fileNameSegments[fileNameSegments.length - 1];
                jsonObjectDetail.put("fileName1", fileName);
                jsonObjectImg.put("fileName1", fileName);
                if (new File(ImagePath2).exists()) {
                    Bitmap bitmap = Shrinkmethod(ImagePath2, 3000, 3000);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                    byte[] byte_arr = stream.toByteArray();
                    jsonObjectImg.put("encodedString1", Base64.encodeToString(byte_arr, 0));
                } else {
                    jsonObjectImg.put("encodedString1", "");
                    Toast.makeText(this, "This image not supported.", Toast.LENGTH_LONG).show();
                    return;
                }
            } else {
                jsonObjectDetail.put("fileName1", "");
                jsonObjectImg.put("fileName1", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }*/


        /*try {
            if (ImagePath3 != "") {
                String fileNameSegments[] = ImagePath3.split("/");
                String fileName = fileNameSegments[fileNameSegments.length - 1];
                jsonObjectDetail.put("fileName2", fileName);
                jsonObjectImg.put("fileName2", fileName);
                if (new File(ImagePath3).exists()) {
                    Bitmap bitmap = Shrinkmethod(ImagePath3, 3000, 3000);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                    byte[] byte_arr = stream.toByteArray();
                    jsonObjectImg.put("encodedString2", Base64.encodeToString(byte_arr, 0));
                } else {
                    jsonObjectImg.put("encodedString2", "");
                    Toast.makeText(this, "This image not supported.", Toast.LENGTH_LONG).show();
                    return;
                }
            } else {
                jsonObjectDetail.put("fileName2", "");
                jsonObjectImg.put("fileName2", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }*/


        try{

            jsonObjectDetail.put("fileName", "");
            jsonObjectImg.put("fileName", "");
            jsonObjectDetail.put("fileName1", "");
            jsonObjectImg.put("fileName1", "");
            jsonObjectDetail.put("fileName2", "");
            jsonObjectImg.put("fileName2", "");

        }catch (Exception ee){}



        try {
            jsonObjectDetail.put("job_no", jobSpinner.getSelectedItem());
            jsonObjectImg.put("job_no", jobSpinner.getSelectedItem());
            jsonObjectDetail.put("eng_id", sharedPrefs.getEngId());
            jsonObjectDetail.put("qty", part_qtyedit.getText().toString());
            jsonObjectDetail.put("remark", complainRemarks.getText().toString());
            jsonObjectDetail.put("part_id", stocks.get(partsSpinner.getSelectedItemPosition()).getPartcode());
            if (stocks.get(partsSpinner.getSelectedItemPosition()).getPartSerial().equalsIgnoreCase("Y")) {
                scan_layout.setVisibility(VISIBLE);
            }
            if (scan_layout.getVisibility() == VISIBLE) {
                jsonObjectDetail.put("serialImg_filename", fileName5);
                jsonObjectDetail.put("serial_no", partcodename.getText().toString());
                jsonObjectDetail.put("part_searilized", "Y");
            } else {
                jsonObjectDetail.put("serialImg_filename", fileName5);
                jsonObjectDetail.put("serial_no", "");
                jsonObjectDetail.put("part_searilized", "N");
            }
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(jsonObjectImg);
            save_btn.setVisibility(GONE);
            imgSendToServer(jsonObjectDetail.toString(), jsonArray.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void imgSendToServer(String jsonObject, String jsonObjectImg) {
        if (NetUtils.checkConnection(PartFoundDefectiveActivity.this)) {

            pDialog.show();

            StringRequest request = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.IMAGE_UPLOAD, response -> {
                sendDataToServer(jsonObject);
                Log.d("TAG", "onResponseClosedImg: " + response);

            }, error -> {
                Toast.makeText(PartFoundDefectiveActivity.this,
                        "Unable to upload image", Toast.LENGTH_LONG).show();
                if (pDialog.isShowing()) {
                    pDialog.dismiss();
                }
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("ImageUpload", jsonObjectImg);
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {
            Toast.makeText(PartFoundDefectiveActivity.this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }


    public void sendDataToServer(String jsonObject) {
        pd.show();
        pDialog.show();
        save_btn.setVisibility(GONE);
        if (NetUtils.checkConnection(PartFoundDefectiveActivity.this)) {

            Log.d("TAG", "Api URL=>123" + SharedPere.Companion.getBaseUrl()+WebApi.eng_fresh_2Faulty + jsonObject);
            try {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.eng_fresh_2Faulty, response -> {
                    Log.d("Response", response);
                    try {
                        save_btn.setVisibility(VISIBLE);
                        pDialog.dismiss();
                        JSONObject jsonArray = new JSONObject(response);
                        if ("Transaction Done".equalsIgnoreCase(jsonArray.getString("msg"))) {
                            Toast.makeText(PartFoundDefectiveActivity.this, "You have successfully updated  " + jsonArray.getString("msg"), Toast.LENGTH_SHORT).show();
                            pd.hide();
                            finish();
                        } else {
                            pd.hide();
                        }
                    } catch (Exception e) {
                        save_btn.setVisibility(VISIBLE);
                        Toast.makeText(PartFoundDefectiveActivity.this, "You have successfully updated  ", Toast.LENGTH_SHORT).show();
                        pd.hide();
                        finish();
                    }
                    Log.d("TAG", response);
                }, error -> {
                    save_btn.setVisibility(VISIBLE);
                    pDialog.dismiss();
                    Log.d("DEMO20:", "EROOR: requestType:" + " ,Tesponse =>ERROR----" + error);
                    error.printStackTrace();
                    Toast.makeText(PartFoundDefectiveActivity.this, "Response Code 501\nPlease Try Again Later", Toast.LENGTH_SHORT).show();
                    pd.hide();
                }) {
                    @Override
                    protected Response<String> parseNetworkResponse(NetworkResponse response) {
                        if (response.headers == null) {
                            response = new NetworkResponse(
                                    response.statusCode,
                                    response.data,
                                    Collections.<String, String>emptyMap(),
                                    response.notModified,
                                    response.networkTimeMs);
                        }
                        return super.parseNetworkResponse(response);
                    }

                    @Override
                    protected Map<String, String> getParams() {
                        HashMap<String, String> map = new HashMap<>();
                        map.put("FRESHJSON", jsonObject);
                        return map;
                    }
                };

                stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                        (1000 * 60) * 5,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                requestQueue.add(stringRequest);
                requestQueue.getCache().clear();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Toast.makeText(PartFoundDefectiveActivity.this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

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

    private void encodedMethod1(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName1 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedString = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "SignGal :" + encodedString);
                Log.d("TAG", "signgalFileName : " + fileName1);
            } else {
                encodedString = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedString);
            }
        } else {
            fileName1 = "";
            encodedString = "";
        }
    }


    private void encodedMethod5(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName5 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedString5 = Base64.encodeToString(byte_arr, 0);

            } else {
                encodedString5 = "";
            }
        } else {
            fileName5 = "";
            encodedString5 = "";
        }
    }

    private void encodedMethod2(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName2 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedString1 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "SignGal :" + encodedString1);
                Log.d("TAG", "signgalFileName : " + fileName1);
            } else {
                encodedString1 = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedString);
            }
        } else {
            fileName1 = "";
            encodedString1 = "";
        }
    }

    private void encodedMethod3(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName3 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedString2 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "SignGal :" + encodedString2);
                Log.d("TAG", "signgalFileName : " + fileName3);
            } else {
                encodedString2 = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedString2);
            }
        } else {
            fileName3 = "";
            encodedString2 = "";
        }
    }


    private void updateStockMaster(JSONArray jsonArray) {


        try {
            Stock stock1 = new Stock();
            stock1.setPartname("Please Select");
            stocks.add(stock1);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonStock = jsonArray.getJSONObject(i);
                //  String partid = jsonStock.getString("partid");
                String partcode = jsonStock.getString("partcode");
                String partname = jsonStock.getString("partname");
                String price = jsonStock.getString("sale_price");
                String FreshQty = jsonStock.getString("Fresh Qty");
                String FaultyQty = jsonStock.getString("Faulty Qty");


                String stock_report_link1 = jsonStock.has("stock_report_link") ? jsonStock.getString("stock_report_link") : "";
                Stock stock = new Stock();
                //  stock.setPartid(partid);
                stock.setPartcode(partcode);
                stock.setPartname(partname);
                stock.setPrice(price);
                stock.setFreshQty(FreshQty);
                stock.setFaultyQty(FaultyQty);
                stock.setPartSerial(jsonStock.has("part_searilized") ? jsonStock.getString("part_searilized") : "");
                //stock.setStatus(status);
                //stock.setEng(eng_id);
                stock.setStock_report_link(stock_report_link1);
                stock_report_link = stock_report_link1;
                if(Integer.parseInt(FreshQty) > 0) {
                    stocks.add(stock);
                }

            }

            replacemnetAdpter = new ArrayAdapter<>(this, R.layout.custom_spinner_item_layout, stocks);
            partsSpinner.setAdapter(replacemnetAdpter);


        } catch (JSONException e) {
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void updateInstallationPending(JSONArray jsonArray) {

        try {

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = (JSONObject) jsonArray.get(i);
                JobModel installationModel = new JobModel();

                installationModel.setJob_no(obj.has("job_no") ? obj.get("job_no").toString() : "");
                installationModel.setModelid(obj.has("model_id") ? obj.get("model_id").toString() : "");

                if (obj.get("repair_status").toString().equals("2") ||
                        obj.get("repair_status").toString().equals("5") ||
                        obj.get("repair_status").toString().equals("7") ||
                        obj.get("repair_status").toString().equals("3") ||
                        obj.get("repair_status").toString().equals("71") ||
                        obj.get("repair_status").toString().equals("72")) {
                    complaintModelArrayList.add(installationModel);
                }
            }

            setJobAdaptor(complaintModelArrayList);

        }
        catch (JSONException e) {
            Toast.makeText(PartFoundDefectiveActivity.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }


    }

    private void setJobAdaptor(ArrayList<JobModel> list) {

        ArrayAdapter arrayAdapter = new ArrayAdapter<>(this, R.layout.custom_spinner_item_layout, list);
        jobSpinner.setAdapter(arrayAdapter);

    }


    public void getMethodPart(final String reqURL) {



        try {
            //Log.d("DEMO20","getMethod: requestType:"+reqtype+" url:"+reqURL);
            JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(reqURL, response -> {
                try {
                    pd.hide();
                    updateStockMaster(response);
                } catch (SQLiteDiskIOException x) {
                    x.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, error -> {
                pd.hide();
                Log.d("onErrorResponse: ", error.toString() + " :Url:" + reqURL);
                Toast.makeText(PartFoundDefectiveActivity.this, "Timeout; Please try Again..." + error.networkResponse, Toast.LENGTH_SHORT).show();
            }) {
                @Override
                protected Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
                    if (response.headers == null) {
                        // cant just set a new empty map because the member is final.
                        response = new NetworkResponse(
                                response.statusCode,
                                response.data,
                                Collections.<String, String>emptyMap(), // this is the important line, set an empty but non-null map.
                                response.notModified,
                                response.networkTimeMs);
                    }
                    return super.parseNetworkResponse(response);
                }
            };
            jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 15) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(jsonArrayRequest);
            requestQueue.getCache().clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getMethodJOBNo(final String reqURL) {

        try {
            JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(reqURL, response -> {

                try {
                    pd.hide();
                    if (response.length() > 0) {
                        updateInstallationPending(response);
                    } else {
                        pd.hide();

                    }
                } catch (SQLiteDiskIOException x) {

                } catch (Exception e) {

                }
            }, error -> {
                pd.hide();
                Log.d("onErrorResponse: ", error.toString() + " :Url:" + reqURL);
                Toast.makeText(PartFoundDefectiveActivity.this, "Timeout; Please try Again..." + error.networkResponse, Toast.LENGTH_SHORT).show();
            }) {
                @Override
                protected Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
                    if (response.headers == null) {
                        // cant just set a new empty map because the member is final.
                        response = new NetworkResponse(
                                response.statusCode,
                                response.data,
                                Collections.<String, String>emptyMap(), // this is the important line, set an empty but non-null map.
                                response.notModified,
                                response.networkTimeMs);
                    }
                    return super.parseNetworkResponse(response);
                }
            };
            jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 15) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(jsonArrayRequest);
            requestQueue.getCache().clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }




    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case 1:
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage4 = data.getData();
                    try {
                        File mFile = new File(ImagePath1);
                        fileImage1 = mFile;
                        ImagePath1 = fileImage1.getAbsolutePath();
                        InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                        Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out14 = new FileOutputStream(ImagePath1);
                        try {
                            String filePath = PathUtil.getPath(this, selectImage4);
                            //  encodedMethod1(filePath);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                        Picasso.get().load(fileImage1).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                                centerCrop().into(image_show1);
                        System.out.println("Image is browsed from gallary");
                        bp = bitmap14;
                        ic = true;
                        encodedMethod1(ImagePath1);
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getApplicationContext(),
                                        "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;

            case 2:
                try {
                    String path1 = ImagePath1;
                    fileImage1 = new File(path1);
                    Log.d("TAG", "onActivityResultIP1: " + ImagePath1);
                    Log.d("TAG", "onActivityResultP1: " + path1);
                    scanFile(path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(),
                            bitmapOptions);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    Log.d("TAG", "onActivityResultBi: " + bitmap);
                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream(path1);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, path1);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                    image_show1.setImageBitmap(bitmap);
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(),
                            bitmapOptions111);
                    Log.d("TAG", "ResultSignImgPath: +" + fileImage1.getAbsolutePath());
                    bitmap111 = Shrinkmethod(fileImage1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();
                    // Encode Image to String
                    encodedString = Base64.encodeToString(byte_arr, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedString);
                    String[] fileNameSegments = fileImage1.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + fileImage1.getAbsolutePath());
                    fileName1 = fileImage1.getAbsolutePath().substring(fileImage1.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName1);
                    bp = bitmap111;
                    ic = true;
                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError",
                            Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode",
                            Toast.LENGTH_SHORT).show();

                }
                break;

            case 3:
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage4 = data.getData();
                    try {
                        File mFile = new File(ImagePath2);
                        fileImage2 = mFile;
                        ImagePath2 = fileImage2.getAbsolutePath();
                        InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                        Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out14 = new FileOutputStream(ImagePath2);
                        try {
                            String filePath = PathUtil.getPath(this, selectImage4);
                            // encodedMethod2(filePath);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                        Picasso.get().load(fileImage2).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                                centerCrop().into(image_show2);
                        System.out.println("Image is browsed from gallary");
                        bp1 = bitmap14;
                        ic1 = true;
                        encodedMethod2(ImagePath2);

                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getApplicationContext(),
                                        "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;

            case 4:
                try {
                    String path2 = ImagePath2;
                    fileImage2 = new File(path2);
                    scanFile(path2);
                    Bitmap bitmap1;
                    BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options();
                    bitmap1 = BitmapFactory.decodeFile(fileImage2.getAbsolutePath(),
                            bitmapOptions1);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out1 = null;
                    try {
                        out1 = new FileOutputStream(path2);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap1 = ImageHelper.compressImage(bitmap1, bitmapOptions1, path2);
                    bitmap1.compress(Bitmap.CompressFormat.JPEG, 95, out1);
                    image_show2.setImageBitmap(bitmap1);
                    BitmapFactory.Options bitmapOptions222 = new BitmapFactory.Options();
                    Bitmap bitmap222;
                    bitmap222 = BitmapFactory.decodeFile(fileImage2.getAbsolutePath(),
                            bitmapOptions222);
                    Log.d("TAG", "ResultSignImgPath: +" + fileImage2.getAbsolutePath());
                    bitmap222 = Shrinkmethod(fileImage2.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                    bitmap222.compress(Bitmap.CompressFormat.PNG, 90, stream2);
                    byte[] byte_arr2 = stream2.toByteArray();
                    // Encode Image to String
                    encodedString1 = Base64.encodeToString(byte_arr2, 0);
                    Log.d("TAG", "onActEncodedStr1 " + fileImage2);
                    String[] fileNameSegments2 = fileImage2.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + fileImage2.getAbsolutePath());
                    fileName2 = fileImage2.getAbsolutePath().substring(fileImage2.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName2);

                    bp1 = bitmap222;
                    ic1 = true;

                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError",
                            Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode",
                            Toast.LENGTH_SHORT).show();

                }
                break;

            case 5:
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage4 = data.getData();
                    try {
                        File mFile = new File(ImagePath3);
                        fileImage3 = mFile;
                        ImagePath3 = fileImage3.getAbsolutePath();
                        InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                        Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out14 = new FileOutputStream(ImagePath3);
                        try {
                            String filePath = PathUtil.getPath(this, selectImage4);
                            // encodedMethod3(filePath);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                        Picasso.get().load(fileImage3).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                                centerCrop().into(image_show3);
                        System.out.println("Image is browsed from gallary");
                        bp2 = bitmap14;
                        ic2 = true;
                        encodedMethod3(ImagePath3);

                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getApplicationContext(),
                                        "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;

            case 6:

                try {
                    String path3 = ImagePath3;
                    fileImage3 = new File(path3);
                    scanFile(path3);
                    Bitmap bitmap2;
                    BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();
                    bitmap2 = BitmapFactory.decodeFile(fileImage3.getAbsolutePath(),
                            bitmapOptions2);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out2 = null;
                    try {
                        out2 = new FileOutputStream(path3);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap2 = ImageHelper.compressImage(bitmap2, bitmapOptions2, path3);
                    bitmap2.compress(Bitmap.CompressFormat.JPEG, 95, out2);
                    image_show3.setImageBitmap(bitmap2);
                    BitmapFactory.Options bitmapOptions333 = new BitmapFactory.Options();
                    Bitmap bitmap333;
                    bitmap333 = BitmapFactory.decodeFile(fileImage3.getAbsolutePath(),
                            bitmapOptions333);
                    Log.d("TAG", "ResultSignImgPath: +" + fileImage3.getAbsolutePath());
                    bitmap333 = Shrinkmethod(fileImage3.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
                    bitmap333.compress(Bitmap.CompressFormat.PNG, 90, stream3);
                    byte[] byte_arr3 = stream3.toByteArray();
                    // Encode Image to String
                    encodedString2 = Base64.encodeToString(byte_arr3, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedString2);
                    String[] fileNameSegments3 = fileImage3.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + fileImage3.getAbsolutePath());
                    fileName3 = fileImage3.getAbsolutePath().substring(fileImage3.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName2);
                    bp2 = bitmap333;
                    ic2 = true;

                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError",
                            Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode",
                            Toast.LENGTH_SHORT).show();

                }
                break;
            case 9:
                String message = data.getStringExtra("result");
                if (message != null) {
                    partcodeScan = true;
                    partcodename.setText(message);
                }
                break;

            case 10:
                try {
                    String path1 = ImagePath5;
                    fileImage5 = new File(path1);
                    scanFile(path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(fileImage5.getAbsolutePath(),
                            bitmapOptions);
                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream(path1);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, path1);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(fileImage5.getAbsolutePath(),
                            bitmapOptions111);
                    bitmap111 = Shrinkmethod(fileImage5.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();
                    // Encode Image to String
                    encodedString5 = Base64.encodeToString(byte_arr, 0);
                    String[] fileNameSegments = fileImage5.getAbsolutePath().split("/");
                    fileName5 = fileImage5.getAbsolutePath().substring(fileImage5.getAbsolutePath().lastIndexOf("/") + 1);
                    Picasso.get().load(fileImage5).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                            centerCrop().into(image_show5);
                    try {
                        JSONObject imgObj = new JSONObject();
                        JSONArray pickListImage = new JSONArray();
                        imgObj.put("encodedString", encodedString);
                        imgObj.put("fileName", fileName1);
                        pickListImage.put(imgObj);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError",
                            Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode",
                            Toast.LENGTH_SHORT).show();

                }
                break;
            case 11:
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage4 = data.getData();
                    try {
                        File mFile = new File(ImagePath5);
                        fileImage5 = mFile;
                        ImagePath5 = fileImage5.getAbsolutePath();
                        InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                        Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out14 = new FileOutputStream(ImagePath5);
                        try {
                            String filePath = PathUtil.getPath(this, selectImage4);
                            // encodedMethod1 (filePath);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                        Picasso.get().load(fileImage5).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                                centerCrop().into(image_show5);
                        System.out.println("Image is browsed from gallary");
                        encodedMethod5(ImagePath5);
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getApplicationContext(),
                                        "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;


        }
    }

    private void scanFile(String file) {

        MediaScannerConnection.scanFile(this,
                new String[]{file}, null,
                (path, uri) -> {
                    Log.i("ExternalStorage", "Scanned " + path + ":");
                    Log.i("ExternalStorage", "-> uri=" + uri);
                });
    }

    public void intent(Class<?> cls) {
        Intent i = new Intent(this, cls);
        startActivity(i);
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityPartFoundDefective2Binding getViewBinding() {
        return ActivityPartFoundDefective2Binding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
    }
}