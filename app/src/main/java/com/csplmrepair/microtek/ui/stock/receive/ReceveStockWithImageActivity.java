package com.csplmrepair.microtek.ui.stock.receive;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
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
import com.csplmrepair.imageaccesslib.launcher.ImageAccessPicker;
import com.csplmrepair.imageaccesslib.model.ImageResult;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.ChallanModel;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.DispatchStockModel;
import com.csplmrepair.microtek.databinding.ActivityReceveStockWithImageBinding;
import com.csplmrepair.microtek.ui.utils.ImageHelper;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewPartScanActivity;
import com.csplmrepair.microtek.ui.utils.PathUtil;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.StoreData;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReceveStockWithImageActivity extends BaseActivity<ActivityReceveStockWithImageBinding, ViewModel> {
    private HashMap<String, List<DispatchStockModel>> listDocumentStockDetail;
    private List<ChallanModel> challanDetailsList;
    public static boolean imageCickTrue = false;
    StockReceiveDetailAdapter adapter;
    List<DispatchStockModel> stockReceiveList;
    RecyclerView stockReceiveDetailList;
    String challanNo, userid = "";
    SharedPrefs sp;
    public JSONArray pickListdetails = new JSONArray();
    public int RESULT_CODE = -1;
    String ImagePath1;
    File fileImage1;
    String fileName1 = "", encodedString = "";
    File folder;
    String PATH;
    Uri picUri1;
    String[] perms = {"android.permission.CAMERA", "android.permission.WRITE_EXTERNAL_STORAGE"};
    int permsRequestCodeGALLERY1 = 301;
    int permsRequestCodeCAMERA1 = 201;
    boolean CAMERA;
    boolean WRITE_EXTERNAL_STORAGE;
    LinearLayout receive_stock_back, receiveStockBtn;
    ProgressDialog progressDialog;
    String partCodevbilable = "", serialNoAvilable = "";
    DispatchStockModel dispatchStockModel = new DispatchStockModel();
    ImageView toolbar_back;
    private ActivityReceveStockWithImageBinding binding;
    private ImageAccessPicker receiveImagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding = getBind();
        initLauncher();

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setIndeterminate(false);


        sp = new SharedPrefs(this);

        binding.toolbarTitle.setText("Receive ("+sp.getEngId()+")");


        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom);
            return insets;
        });

        View statusBarScrim = new View(this);
        statusBarScrim.setBackgroundColor(Color.parseColor("#173584")); // your blue color

        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                getStatusBarHeight()
        );

        addContentView(statusBarScrim, lp);


        userid = sp.getEngId();
        toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> {
            onBackPressed();
        });

        receiveStockBtn = findViewById(R.id.receive_stock);
        receive_stock_back = findViewById(R.id.receive_stock_back);
        stockReceiveDetailList = findViewById(R.id.stock_receive_detail_recycler);

        if (getIntent() != null) {

            listDocumentStockDetail = (HashMap<String, List<DispatchStockModel>>) getIntent().getSerializableExtra("data");
            challanNo = getIntent().getStringExtra("challanNo");

            String json = getIntent().getStringExtra("challan_details");

            Type type = new TypeToken<ArrayList<ChallanModel>>() {}.getType();

            challanDetailsList = new Gson().fromJson(json, type);

            getServerReceive(challanNo);
        }

        try {
            //for creating custom folder for application
            folder = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES).getAbsolutePath() + "/MicroTake");
            if (!folder.exists()) {
                folder.mkdir();
            }
            SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
            String imageDate = sdf.format(new Date());
            PATH = folder.getAbsolutePath() + File.separator + imageDate + sp.getEngId();
        } catch (Exception e) {
            e.printStackTrace();
        }

        receive_stock_back.setOnClickListener(v -> onBackPressed());
        receiveStockBtn.setOnClickListener(v -> {

            hideReceiveBtn(true);

            JSONObject jsonObject = new JSONObject();
            JSONArray jsonArray = new JSONArray();
            JSONArray partJsonArry = new JSONArray();

            for (int i = 0; i < stockReceiveList.size(); i++) {
                DispatchStockModel stockModel = stockReceiveList.get(i);
                if (stockModel.getReceiveQty().length() > 0) {
                    if (stockModel.getFreshQty().length() > 0) {
                        if (stockModel.getDamageQty().length() > 0) {
                            if (stockModel.getShortQty().length() > 0) {
                                if (stockModel.getExcessQty().length() > 0) {
                                    int receiveQty = Integer.parseInt(stockModel.getReceiveQty());
                                    int freshQty = Integer.parseInt(stockModel.getFreshQty());
                                    int damageQty = Integer.parseInt(stockModel.getDamageQty());
                                    int shortQty = Integer.parseInt(stockModel.getShortQty());
                                    int excessQty = Integer.parseInt(stockModel.getExcessQty());
                                    if (freshQty > receiveQty) {
                                        Toast.makeText(this, "Fresh Qty can't be more than Received Qty", Toast.LENGTH_SHORT).show();
                                        hideReceiveBtn(false);
                                        return;
                                    } else if (damageQty > receiveQty) {
                                        Toast.makeText(this, "Damage Qty can't be more than Received Qty", Toast.LENGTH_SHORT).show();
                                        hideReceiveBtn(false);
                                        return;
                                    }
                                    else {
                                        JSONObject jsonObjectStock = new JSONObject();
                                        try {
                                            jsonObjectStock.put("receiveqty", stockModel.getReceiveQty());
                                            jsonObjectStock.put("freshqty", stockModel.getFreshQty());
                                            jsonObjectStock.put("damageqty", stockModel.getDamageQty());
                                            jsonObjectStock.put("totalqty", stockModel.getQty());
                                            jsonObjectStock.put("shortqty", stockModel.getShortQty());
                                            jsonObjectStock.put("excessqty", stockModel.getExcessQty());
                                            jsonObjectStock.put("partcode", stockModel.getPartCode());
                                            jsonObjectStock.put("partname", stockModel.getJobNo());
                                            jsonObjectStock.put("remark", stockModel.getRemark());
                                            jsonObjectStock.put("scanqty", stockModel.getScanQty());
                                            jsonArray.put(jsonObjectStock);
                                        } catch (Exception e) {
                                            Toast.makeText(ReceveStockWithImageActivity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                                            hideReceiveBtn(false);
                                        }
                                    }
                                } else {
                                    Toast.makeText(this, "Excess Qty cann't be blank", Toast.LENGTH_SHORT).show();
                                    hideReceiveBtn(false);
                                    return;
                                }
                            } else {
                                Toast.makeText(this, "Short Qty cann't be blank", Toast.LENGTH_SHORT).show();
                                hideReceiveBtn(false);
                                return;
                            }
                        } else {
                            Toast.makeText(this, "Damage Qty cann't be blank", Toast.LENGTH_SHORT).show();
                            hideReceiveBtn(false);
                            return;
                        }
                    } else {
                        Toast.makeText(this, "Fresh Qty cann't be blank", Toast.LENGTH_SHORT).show();
                        hideReceiveBtn(false);
                        return;
                    }
                }
                else {
                    Toast.makeText(this, "Received Qty cann't be blank", Toast.LENGTH_SHORT).show();
                    hideReceiveBtn(false);
                    return;
                }
            }
            try {
                jsonObject.put("eng_id", userid);
                jsonObject.put("challan_no", challanNo);
                jsonObject.put("stockDetail", jsonArray);
                if (pickListdetails.length() != 0) {
                    for (int i = 0; i < pickListdetails.length(); i++) {
                        JSONObject partObj = new JSONObject();
                        partObj.put("serial_no", pickListdetails.getJSONObject(i).getString("serial_no"));
                        partObj.put("partcode_serial", pickListdetails.getJSONObject(i).getString("partcode"));
                        partObj.put("type", pickListdetails.getJSONObject(i).getString("type"));
                        partObj.put("partimg_name", pickListdetails.getJSONObject(i).getString("file_name"));
                        partJsonArry.put(partObj);
                    }

                }

                jsonObject.put("part_details", partJsonArry);

                boolean qtyStatus = false;
                String partcode = "";
                for (int i = 0; i < stockReceiveList.size(); i++) {
                    //if (stockReceiveList.get (i).getPartSerializ ().equalsIgnoreCase ("Y")) {
                    if (stockReceiveList.get(i).getScanQty() == 0 || stockReceiveList.get(i).getScanQty() != Integer.parseInt(stockReceiveList.get(i).getQty())) {
                        qtyStatus = true;
                        partcode = stockReceiveList.get(i).getPartCode();
                        Toast.makeText(ReceveStockWithImageActivity.this, "part( "+partcode+" ) :  Scan Serial No.", Toast.LENGTH_SHORT).show();
                        hideReceiveBtn(false);
                        return;
                    } else if (stockReceiveList.get(i).getScanQty() != Integer.parseInt(stockReceiveList.get(i).getQty())) {
                        Toast.makeText(ReceveStockWithImageActivity.this, "part("+partcode+"): Scan Qty should be equal to total Qty ", Toast.LENGTH_LONG).show();
                        qtyStatus = true;
                        hideReceiveBtn(false);
                        return;
                    }
                    //   }

                }
                if (!qtyStatus) {
                    receiveStockBtn.setVisibility(GONE);
                    postServerReceive(jsonObject);
                } else {

                    Toast.makeText(ReceveStockWithImageActivity.this, "part( "+partcode+" ) :  Scan Serial No.", Toast.LENGTH_SHORT).show();
                    hideReceiveBtn(false);
                }


            } catch (Exception e) {
                Toast.makeText(ReceveStockWithImageActivity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                hideReceiveBtn(false);
            }
        });
    }


    private void hideReceiveBtn(boolean b) {
        if(b){
            receiveStockBtn.setVisibility(GONE);
            progressDialog.show();
        }else{
            receiveStockBtn.setVisibility(VISIBLE);
            progressDialog.dismiss();
        }
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }


    public void getServerReceive(String ChallanNo) {
        listDocumentStockDetail.get(ChallanNo);
        challanNo = ChallanNo;
        stockReceiveList = listDocumentStockDetail.get(challanNo);
        seData();

    }


    public void seData() {
        adapter = new StockReceiveDetailAdapter(ReceveStockWithImageActivity.this, stockReceiveList, pickListdetails, new StockReceiveDetailAdapter.click() {
            @Override
            public void QrCodeScan(String partCode,String challan) {

                StoreData storeData = new StoreData();

                if (storeData.jsonArray.length() != 0) {
                    pickListdetails = storeData.jsonArray;
                }
                partCodevbilable = partCode;

                Intent intent = new Intent(ReceveStockWithImageActivity.this, NewPartScanActivity.class);
                intent.putExtra("challan",challan);
                startActivityForResult(intent, 5);

            }

            @Override
            public void CameraImage() {
                receiveImagePicker.captureFromCamera();
            }

            @Override
            public void GalleryImage() {
                receiveImagePicker.pickFromGallery();
            }

            @Override
            public void EnterqrCode(String partCode, String serialNo,String challan) {
                StoreData storeData = new StoreData();
                if (storeData.jsonArray.length() != 0) {
                    pickListdetails = storeData.jsonArray;
                }
                partCodevbilable = partCode;
                serialNoAvilable = serialNo;

                validateSerial(challan,serialNo,false,partCode);
            }
        });
        stockReceiveDetailList.setLayoutManager(new LinearLayoutManager(this));
        stockReceiveDetailList.setAdapter(adapter);
    }

    //todo post data Receive data
    public void postServerReceive(JSONObject jsonObject) {

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.POST_RECEIVE_STOCK, response -> {

            requestQueue.stop();

            try
            {

                hideReceiveBtn(false);

                if (!response.isEmpty())
                {
                    JSONArray jsonArray = new JSONArray(response);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonStock = jsonArray.getJSONObject(i);
                        if (jsonStock.getString("error_flag").equalsIgnoreCase("0") && jsonStock.getString("status").equalsIgnoreCase("Received")) {
                            progressDialog.dismiss();
                            AlertDialog alert;
                            final AlertDialog.Builder builder = new AlertDialog.Builder(this);
                            builder.setMessage("Your document no. " + jsonStock.getString("challan_no") + " is successfully received.").setCancelable(false).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    Intent intent = new Intent(ReceveStockWithImageActivity.this, ReceiveStockActivity.class);
                                    startActivity(intent);
                                    finish();
                                }
                            });
                            alert = builder.create();
                            alert.setTitle("Success alert!!!");
                            alert.show();
                        }
                        else {
                            hideReceiveBtn(false);
                            Toast.makeText(this, "Error in receiving" + jsonStock.getString("status"), Toast.LENGTH_SHORT).show();

                        }
                    }
                }
                else{
                    Toast.makeText(this, "Response Empty", Toast.LENGTH_SHORT).show();
                    hideReceiveBtn(false);
                }
            } catch (Exception e) {
                hideReceiveBtn(false);
                finish();
            }
        }, error -> {
            hideReceiveBtn(false);
            Toast.makeText(this, "Timeout; Please try Again..."+error.getMessage(), Toast.LENGTH_SHORT).show();
            requestQueue.stop();
        }) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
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

            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<>();
                map.put("stockJSON", jsonObject.toString());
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
                "IMG_" + timeStamp + sp.getEngId() + fileName + ".jpg");
        return mediaFile;
    }

    private void scanFile(String file) {

        MediaScannerConnection.scanFile(this,
                new String[]{file}, null,
                (path, uri) -> {
                    Log.i("ExternalStorage", "Scanned " + path + ":");
                    Log.i("ExternalStorage", "-> uri=" + uri);
                });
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

            try {
                for (int i = 0; i < pickListdetails.length(); i++) {
                    JSONObject object = new JSONObject();
                    if (pickListdetails.getJSONObject(i).getString("type").equals("M")) {
                        if (pickListdetails.getJSONObject(i).getString("file_name").equals("")) {
                            object.put("serial_no", pickListdetails.getJSONObject(i).getString("serial_no"));
                            object.put("partcode", pickListdetails.getJSONObject(i).getString("partcode"));
                            object.put("type", "M");
                            object.put("file_name", fileName1);
                            object.put("encodedString", encodedString);
                            object.put("scan_qty", "1");
                            pickListdetails.put(i, object);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                imageCickTrue = false;
            } catch (Exception e) {
                e.printStackTrace();
            }
            JSONObject imgObj = new JSONObject();

            try {
                JSONArray pickListImage = new JSONArray();
                imgObj.put("encodedString", encodedString);
                imgObj.put("fileName", fileName1);
                pickListImage.put(imgObj);

                postPartImagesData(pickListImage);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            fileName1 = "";
            encodedString = "";
        }
    }


    //Todo part Image uplodaData add by babu 24/11-2022
    public void postPartImagesData(JSONArray map) {
      /*  ProgressDialog pDialog;
        pDialog = new ProgressDialog (this);
        pDialog.setIndeterminate (false);
        pDialog.setCancelable (false);
        pDialog.setMessage ("Getting Response....");*/
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        if (NetUtils.checkConnection(this)) {
            //  pDialog.show ();
            Log.d("TAG", "postImageClosedData: " + map.toString());
            StringRequest request = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.IMAGE_UPLOAD1, response -> {
                Log.d("TAG", "onResponseClosedImg: " + response);
                //  StockReceiveDetailAdapter.showList ();
            }, error -> {
                //  StockReceiveDetailAdapter.showList ();
              /*  Toast.makeText (this,
                        "Unable to upload image", Toast.LENGTH_LONG).show ();*/
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("ImageUpload", map.toString());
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
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }


    private void initLauncher() {
        receiveImagePicker = new ImageAccessPicker(this, result -> {
            if (result != null) handleReceiveImageResult(result);
            return kotlin.Unit.INSTANCE;
        });
    }

    private void handleReceiveImageResult(ImageResult result) {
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
                encodedMethod1(ImagePath1);
            }
        }
    }

    public void gallary1() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage1 = new File(PATH + "_Image1.jpg");
        ImagePath1 = fileImage1.getAbsolutePath();
        RESULT_CODE = 1;
        startActivityForResult(photoPickerIntent, 1);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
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
                            // encodedMethod1 (filePath);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                     /*   Picasso.get ().load (fileImage1).resize (150, 150).memoryPolicy (MemoryPolicy.NO_CACHE).
                                centerCrop ().into (image_show1);*/
                        System.out.println("Image is browsed from gallary");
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

                    try {
                        for (int i = 0; i < pickListdetails.length(); i++) {
                            JSONObject object = new JSONObject();
//                            if (serialNoAvilable.equals (pickListdetails.getJSONObject (i).getString ("serial_no"))
//                                    && partCodevbilable.equals (pickListdetails.getJSONObject (i).getString ("partcode"))) {
                            if (pickListdetails.getJSONObject(i).getString("type").equals("M")) {
                                if (pickListdetails.getJSONObject(i).getString("file_name").equals("")) {
                                    object.put("serial_no", pickListdetails.getJSONObject(i).getString("serial_no"));
                                    object.put("partcode", pickListdetails.getJSONObject(i).getString("partcode"));
                                    object.put("type", "M");
                                    object.put("file_name", fileName1);
                                    object.put("encodedString", encodedString);
                                    object.put("scan_qty", "1");
                                    pickListdetails.put(i, object);
                                    adapter.notifyDataSetChanged();
                                }
                            }
                            //   }
                        }
                        imageCickTrue = false;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    try {
                        JSONObject imgObj = new JSONObject();
                        JSONArray pickListImage = new JSONArray();
                        imgObj.put("encodedString", encodedString);
                        imgObj.put("fileName", fileName1);
                        pickListImage.put(imgObj);
                        postPartImagesData(pickListImage);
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

            case 5:
                if(data!=null){

                    String message = data.getStringExtra("result");
                    String challan =  data.getStringExtra("challan");

                    validateSerial(challan,message,true,"");

                }

                break;
        }
    }

    private void validateSerial(String challan, String scanSerial,boolean isScanned,String partCode) {

        if(challanDetailsList!=null && !challanDetailsList.isEmpty()){

            boolean isChallanFound = false;
            boolean isSerialFound = false;

            for(ChallanModel model :challanDetailsList){

                if (model.getChallanNo() != null && model.getChallanNo().equalsIgnoreCase(challan) ) {

                    isChallanFound = true;

                    for(DispatchStockModel.ReceivedSerial serialList :model.getSerial_details()){
                       /* Log.d("tttttttttttttttttttttttt","list not null ="+(serialList!=null));
                        Log.d("tttttttttttttttttttttttt","matched ="+( scanSerial.equalsIgnoreCase(serialList.getImei1())));
                        Log.d("tttttttttttttttttttttttt","scanned Serial ="+scanSerial);
                        Log.d("tttttttttttttttttttttttt","Receved Serial ="+serialList.getImei1());*/
                        if (serialList !=null && scanSerial.equalsIgnoreCase(serialList.getImei1())) {
                            isSerialFound = true;
                            break;
                        }
                    }

                    if(isSerialFound) {
                        Toast.makeText(this, "Successfully Scanned/Enter Serial="+scanSerial, Toast.LENGTH_SHORT).show();
                        if(isScanned){
                            scanQty(scanSerial);
                        }else{
                            scanQty2(partCode, scanSerial);
                        }

                    }else{
                        Toast.makeText(this, "Invalid Serial Number : "+scanSerial, Toast.LENGTH_SHORT).show();
                    }

                    break;
                }
            }

            if(!isChallanFound) {
                Toast.makeText(this, "Challan No Found: "+challan, Toast.LENGTH_SHORT).show();
            }

        }else{
            Toast.makeText(this, "Serial No. Not Found in this challan", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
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

    }


    public void scanQty(String serialNo) {
        boolean serialNumberAvilabile = false;
        JSONObject object = new JSONObject();
        try {

            try {

                if (pickListdetails.length() != 0) {
                    for (int i = 0; i < pickListdetails.length(); i++) {
                        if (serialNo.equals(pickListdetails.getJSONObject(i).getString("serial_no"))) {
                            serialNumberAvilabile = true;
                            break;
                        }
                    }
                    if (!serialNumberAvilabile) {
                        object.put("serial_no", serialNo);
                        object.put("partcode", partCodevbilable);
                        object.put("type", "S");
                        object.put("file_name", "");
                        object.put("encodedString", "");
                        object.put("scan_qty", "1");
                        for (int i = 0; i < stockReceiveList.size(); i++) {
                            if (partCodevbilable.equals(stockReceiveList.get(i).getPartCode())) {
                                dispatchStockModel = stockReceiveList.get(i);
                                dispatchStockModel.setScanQty(stockReceiveList.get(i).getScanQty() + 1);
                                stockReceiveList.set(i, dispatchStockModel);
                                break;
                            }
                        }
                        pickListdetails.put(object);
                        adapter.notifyDataSetChanged();
                    }

                } else {
                    object.put("serial_no", serialNo);
                    object.put("partcode", partCodevbilable);
                    object.put("type", "S");
                    object.put("file_name", "");
                    object.put("encodedString", "");
                    object.put("scan_qty", "1");
                    for (int i = 0; i < stockReceiveList.size(); i++) {
                        if (partCodevbilable.equals(stockReceiveList.get(i).getPartCode())) {
                            dispatchStockModel = stockReceiveList.get(i);
                            dispatchStockModel.setScanQty(1);
                            stockReceiveList.set(i, dispatchStockModel);
                            break;
                        }
                    }
                    pickListdetails.put(object);
                    adapter.notifyDataSetChanged();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    public void scanQty2(String partcode, String serialNo) {
        boolean serialNumberAvilabile = false;

        JSONObject object = new JSONObject();
        try {

            if (pickListdetails.length() != 0) {

                for (int i = 0; i < pickListdetails.length(); i++) {
                    if (serialNo.equals(pickListdetails.getJSONObject(i).getString("serial_no"))) {
                        serialNumberAvilabile = true;
                        break;
                    }
                }
                if (!serialNumberAvilabile) {
                    object.put("serial_no", serialNo);
                    object.put("partcode", partcode);
                    object.put("type", "M");
                    object.put("file_name", "");
                    object.put("encodedString", "");
                    object.put("scan_qty", "1");
                    for (int i = 0; i < stockReceiveList.size(); i++) {
                        if (partcode.equals(stockReceiveList.get(i).getPartCode())) {
                            dispatchStockModel = stockReceiveList.get(i);
                            dispatchStockModel.setScanQty(stockReceiveList.get(i).getScanQty() + 1);
                            stockReceiveList.set(i, dispatchStockModel);
                            break;
                        }
                    }
                    pickListdetails.put(object);
                    imageCickTrue = true;
                    adapter.notifyDataSetChanged();
                }

            } else {
                object.put("serial_no", serialNo);
                object.put("partcode", partcode);
                object.put("type", "M");
                object.put("file_name", "");
                object.put("encodedString", "");
                object.put("scan_qty", "1");
                for (int i = 0; i < stockReceiveList.size(); i++) {
                    if (partcode.equals(stockReceiveList.get(i).getPartCode())) {
                        dispatchStockModel = stockReceiveList.get(i);
                        dispatchStockModel.setScanQty(1);
                        stockReceiveList.set(i, dispatchStockModel);
                        break;
                    }
                }
                pickListdetails.put(object);
                imageCickTrue = true;
                adapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


    }
    public void updateImageClickFlag() {
        imageCickTrue = false;
        try {
            for (int i = 0; i < pickListdetails.length(); i++) {
                if (pickListdetails.getJSONObject(i).getString("type").equals("M")) {
                    if (pickListdetails.getJSONObject(i).getString("file_name").equals("")) {
                        imageCickTrue = true;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityReceveStockWithImageBinding getViewBinding() {
        return ActivityReceveStockWithImageBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}