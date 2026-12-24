package com.csplmrepair.microtek.ui.utils.imageaccesslib;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;

import com.csplmrepair.microtek.data.model.ProductAttributeModel;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ImageAccessLib {

    public interface ImageUploadCallback {
        void onUploadStarted(ProductAttributeModel.Attribute attribute);
        void onUploadSuccess(ProductAttributeModel.Attribute attribute, String localFilePath, String fileName, String imgPath, Bitmap bitmap);
        void onUploadError(ProductAttributeModel.Attribute attribute, String errorMessage);
    }

    private final ComponentActivity activity;
    private final ImageUploadCallback callback;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private String refDoc;
    private ProductAttributeModel.Attribute pendingAttribute;

    private final ActivityResultLauncher<String> galleryLauncher;
    private final ActivityResultLauncher<Void> cameraLauncher;

    public ImageAccessLib(ComponentActivity activity, String refDoc, ImageUploadCallback callback) {
        this.activity = activity;
        this.refDoc = refDoc;
        this.callback = callback;

        this.galleryLauncher = activity.registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && pendingAttribute != null) {
                        processAndUploadUri(uri, pendingAttribute, this.refDoc);
                    }
                }
        );

        this.cameraLauncher = activity.registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {
                    if (bitmap != null && pendingAttribute != null) {
                        processAndUploadBitmap(bitmap, pendingAttribute, this.refDoc);
                    }
                }
        );
    }

    public void setRefDoc(String refDoc) {
        this.refDoc = refDoc;
    }

    public String getRefDoc() {
        return this.refDoc;
    }

    public void openGallery(ProductAttributeModel.Attribute attribute) {
        this.pendingAttribute = attribute;
        galleryLauncher.launch("image/*");
    }

    public void openCamera(ProductAttributeModel.Attribute attribute) {
        this.pendingAttribute = attribute;
        cameraLauncher.launch(null);
    }

    private void processAndUploadUri(Uri uri, ProductAttributeModel.Attribute attribute, String refDoc) {
        if (callback != null) {
            callback.onUploadStarted(attribute);
        }

        executor.execute(() -> {
            try {
                InputStream inputStream = activity.getContentResolver().openInputStream(uri);
                if (inputStream == null) {
                    notifyError(attribute, "Could not open selected image");
                    return;
                }

                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                inputStream.close();

                if (bitmap == null) {
                    notifyError(attribute, "Failed to decode image");
                    return;
                }

                processBitmapAndUpload(bitmap, attribute, refDoc);

            } catch (Exception e) {
                notifyError(attribute, "Error loading image: " + e.getMessage());
            }
        });
    }

    private void processAndUploadBitmap(Bitmap bitmap, ProductAttributeModel.Attribute attribute, String refDoc) {
        if (callback != null) {
            callback.onUploadStarted(attribute);
        }

        executor.execute(() -> processBitmapAndUpload(bitmap, attribute, refDoc));
    }

    private void processBitmapAndUpload(Bitmap bitmap, ProductAttributeModel.Attribute attribute, String refDoc) {
        try {
            Bitmap compressedBitmap = compressBitmap(bitmap);
            String attributeCode = attribute != null ? attribute.getAttributeCode() : "attr";
            if (TextUtils.isEmpty(attributeCode)) {
                attributeCode = "attr_" + System.currentTimeMillis();
            }

            String fileName = "IMG_" + attributeCode + "_" + System.currentTimeMillis() + ".jpg";
            File imageFile = new File(activity.getCacheDir(), fileName);

            FileOutputStream out = new FileOutputStream(imageFile);
            compressedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, out);
            out.flush();
            out.close();

            executeMultipartUpload(imageFile, compressedBitmap, attribute, refDoc);

        } catch (Exception e) {
            notifyError(attribute, "Failed to process image: " + e.getMessage());
        }
    }

    private void executeMultipartUpload(File imageFile, Bitmap bitmap, ProductAttributeModel.Attribute attribute, String refDoc) {

        String baseRefDoc = !TextUtils.isEmpty(refDoc) ? refDoc : (!TextUtils.isEmpty(this.refDoc) ? this.refDoc : "");
        String attributeCode = attribute != null && !TextUtils.isEmpty(attribute.getAttributeCode()) ? attribute.getAttributeCode() : "";
        String fullRefDoc = baseRefDoc + attributeCode;

        RequestBody operationPart = RequestBody.create(
                MediaType.parse("text/plain"),
                "upload"
        );

        RequestBody refDocPart = RequestBody.create(
                MediaType.parse("text/plain"),
                fullRefDoc
        );

        RequestBody requestFile = RequestBody.create(
                MediaType.parse("image/jpeg"),
                imageFile
        );

        MultipartBody.Part filePart = MultipartBody.Part.createFormData(
                "files[]",
                imageFile.getName(),
                requestFile
        );



        ApiClient.getApiCall()
                .uploadSingleImageRaw(
                        operationPart,
                        refDocPart,
                        filePart
                ).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

               // Log.d("ImageAccessLib", "=================== UPLOAD RESPONSE LOG ==================");
               // Log.d("ImageAccessLib", "Response HTTP Code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseString = response.body().string();
                  //      Log.d("ImageAccessLib", "Raw Response Body: " + responseString);

                        String trimmed = responseString.trim();
                        JSONObject jsonObject = null;

                        if (trimmed.startsWith("{")) {
                            jsonObject = new JSONObject(trimmed);
                        } else if (trimmed.startsWith("[")) {
                            JSONArray array = new JSONArray(trimmed);
                            if (array.length() > 0) {
                                jsonObject = array.getJSONObject(0);
                            }
                        }

                        if (jsonObject != null) {
                            String status = parseJsonString(jsonObject, "status", "success", "result", "code");
                            String message = parseJsonString(jsonObject, "message", "msg", "msgg", "error");

                            JSONObject targetObject = jsonObject;
                            if (jsonObject.has("data") && !jsonObject.isNull("data")) {
                                Object dataObj = jsonObject.get("data");
                                if (dataObj instanceof JSONObject) {
                                    JSONObject dataJson = (JSONObject) dataObj;
                                    if (dataJson.has("success") && !dataJson.isNull("success")) {
                                        Object successObj = dataJson.get("success");
                                        if (successObj instanceof JSONArray && ((JSONArray) successObj).length() > 0) {
                                            targetObject = ((JSONArray) successObj).getJSONObject(0);
                                        } else if (successObj instanceof JSONObject) {
                                            targetObject = (JSONObject) successObj;
                                        }
                                    } else {
                                        targetObject = dataJson;
                                    }
                                } else if (dataObj instanceof JSONArray && ((JSONArray) dataObj).length() > 0) {
                                    targetObject = ((JSONArray) dataObj).getJSONObject(0);
                                }
                            }

                            String imgPath = parseJsonString(targetObject, "file_path", "filepath", "img_path", "image_path", "path", "img_url", "image_url", "url");
                            if (TextUtils.isEmpty(imgPath) && targetObject != jsonObject) {
                                imgPath = parseJsonString(jsonObject, "file_path", "filepath", "img_path", "image_path", "path", "img_url", "image_url", "url");
                            }

                            String fileName = parseJsonString(targetObject, "file_name", "saved_name", "filename", "name", "file");
                            if (TextUtils.isEmpty(fileName) && targetObject != jsonObject) {
                                fileName = parseJsonString(jsonObject, "file_name", "saved_name", "filename", "name", "file");
                            }

                            if (targetObject.has("upload_status")) {
                                String uploadStatus = targetObject.optString("upload_status", "");
                                if ("ok".equalsIgnoreCase(uploadStatus)) {
                                    status = "true";
                                }
                            }

                            if (TextUtils.isEmpty(fileName)) {
                                fileName = imageFile.getName();
                            }

                            Log.d("ImageAccessLib", "Parsed status: " + status);
                            Log.d("ImageAccessLib", "Parsed message: " + message);
                            Log.d("ImageAccessLib", "Parsed imgPath: " + imgPath);
                            Log.d("ImageAccessLib", "Parsed fileName: " + fileName);
                            Log.d("ImageAccessLib", "==========================================================");

                            boolean isSuccess = "1".equalsIgnoreCase(status)
                                    || "true".equalsIgnoreCase(status)
                                    || "success".equalsIgnoreCase(status)
                                    || !TextUtils.isEmpty(imgPath);

                            if (isSuccess && !TextUtils.isEmpty(imgPath)) {
                                notifySuccess(attribute, imageFile.getAbsolutePath(), fileName, imgPath, bitmap);
                                return;
                            } else {
                                String err = !TextUtils.isEmpty(message) ? message : ("Upload failed: Server returned empty image path. Response: " + responseString);
                                notifyError(attribute, err);
                                return;
                            }
                        } else {
                            Log.d("ImageAccessLib", "==========================================================");
                            notifyError(attribute, "Invalid response from server: " + responseString);
                            return;
                        }

                    } catch (Exception e) {
                        Log.e("ImageAccessLib", "Error parsing server response", e);
                        Log.d("ImageAccessLib", "==========================================================");
                        notifyError(attribute, "Failed to parse upload response: " + e.getMessage());

                    }
                } else {
                    String errDetails = "HTTP " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errDetails += ": " + response.errorBody().string();
                        }
                    } catch (Exception ignored) {
                    }
                    Log.d("ImageAccessLib", "Error details: " + errDetails);
                    Log.d("ImageAccessLib", "==========================================================");
                    notifyError(attribute, "Upload failed (" + errDetails + ")");
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Log.e("ImageAccessLib", "Network call failed", t);
                Log.d("ImageAccessLib", "==========================================================");
                notifyError(attribute, "Network failure: " + t.getMessage());
            }
        });
    }

    private String parseJsonString(JSONObject jsonObject, String... keys) {
        for (String key : keys) {
            if (jsonObject.has(key) && !jsonObject.isNull(key)) {
                String val = jsonObject.optString(key, "").trim();
                if (!TextUtils.isEmpty(val) && !"null".equalsIgnoreCase(val)) {
                    return val;
                }
            }
        }
        return "";
    }

    private Bitmap compressBitmap(Bitmap bitmap) {
        int maxWidth = 1280;
        int maxHeight = 1280;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        float ratio = Math.min((float) maxWidth / width, (float) maxHeight / height);
        if (ratio >= 1) {
            return bitmap;
        }

        int newWidth = Math.round(width * ratio);
        int newHeight = Math.round(height * ratio);
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    private void notifySuccess(ProductAttributeModel.Attribute attribute, String localFilePath, String fileName, String imgPath, Bitmap bitmap) {
        mainHandler.post(() -> {
            if (callback != null) {
                callback.onUploadSuccess(attribute, localFilePath, fileName, imgPath, bitmap);
            }
        });
    }

    private void notifyError(ProductAttributeModel.Attribute attribute, String errorMessage) {
        mainHandler.post(() -> {
            if (callback != null) {
                callback.onUploadError(attribute, errorMessage);
            }
        });
    }
}
