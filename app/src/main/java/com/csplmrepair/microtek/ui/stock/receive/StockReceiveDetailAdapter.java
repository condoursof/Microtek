package com.csplmrepair.microtek.ui.stock.receive;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.csplmrepair.microtek.ui.utils.scan.ScanDataAdapter;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.utils.StoreData;
import com.csplmrepair.microtek.data.model.DispatchStockModel;
import com.csplmrepair.microtek.data.model.SacnedModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class StockReceiveDetailAdapter extends RecyclerView.Adapter<StockReceiveDetailAdapter.MyViewHolder> {

    List<DispatchStockModel> detailList;
    StockReceiveDetailAdapter.click click;
    public Context context;
    public ScanDataAdapter scanDataAdapter;
    ArrayList<SacnedModel> sacnedModelArrayList;
    JSONArray pickListdetails;


    public StockReceiveDetailAdapter(Context context, List<DispatchStockModel> detailList, JSONArray jsonArray, StockReceiveDetailAdapter.click click) {
        this.detailList = detailList;
        this.click = click;
        this.context = context;
        pickListdetails = new JSONArray ();
        this.pickListdetails = jsonArray;
        sacnedModelArrayList = new ArrayList<> ();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from (parent.getContext ())
                .inflate (R.layout.stock_receive_row, parent, false);
        return new MyViewHolder (view);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        StoreData storeData = new StoreData ();
        storeData.jsonArray = pickListdetails;
        DispatchStockModel stock = detailList.get (position);

        holder.partNameTextView.setText (stock.getJobNo ());
        holder.partCodeTextView.setText (stock.getPartCode ());
        holder.totalQtyTextView.setText (stock.getQty ());
        holder.scanQtyText.setText (String.valueOf (stock.getScanQty ()));
        holder.partcodename.setText ("");
        if (stock.getPartSerializ ().equalsIgnoreCase ("Y")) {
            holder.partcodename.setVisibility (VISIBLE);
            holder.img_qrcode.setVisibility (VISIBLE);
            holder.imgclick.setVisibility (VISIBLE);
        } else {
            holder.partcodename.setVisibility (GONE);
            holder.img_qrcode.setVisibility (GONE);
            holder.imgclick.setVisibility (GONE);
        }
        if (stock.getScanQty () == 0) {
            holder.image_layout.setVisibility (GONE);
            holder.ll_autocompleate.setVisibility (VISIBLE);
            holder.space.setVisibility(VISIBLE);

        }

        if (stock.getScanQty () == Integer.parseInt (stock.getQty ())) {
            holder.img_qrcode.setVisibility (GONE);
        } else {
            for (int i = 0; i < pickListdetails.length (); i++) {

                try {
                    if (stock.getPartCode ().equals (pickListdetails.getJSONObject (i).getString ("partcode"))) {
                        if (pickListdetails.getJSONObject (i).getString ("type").equals ("M")) {
                            if (!pickListdetails.getJSONObject (i).getString ("encodedString").equals ("")) {
                                holder.image_layout.setVisibility (VISIBLE);
                            } else {
                                holder.image_layout.setVisibility (GONE);
                            }

                        }
                        holder.image_layout.setVisibility (GONE);
                    } else {
                        if (stock.getScanQty () == 0) {
                            holder.image_layout.setVisibility (GONE);
                        } else {
                            holder.image_layout.setVisibility (VISIBLE);
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace ();
                }
            }
            holder.img_qrcode.setVisibility (VISIBLE);

        }

        try {
            if (pickListdetails.length () != 0) {
                sacnedModelArrayList.clear ();
                for (int i = 0; i < pickListdetails.length (); i++) {

                    if (stock.getPartCode ().equals (pickListdetails.getJSONObject (i).getString ("partcode"))) {
                        SacnedModel sacnedModel = new SacnedModel ();
                        sacnedModel.setEncodedeString (pickListdetails.getJSONObject (i).getString ("encodedString"));
                        sacnedModel.setType (pickListdetails.getJSONObject (i).getString ("type"));
                        sacnedModel.setFileName (pickListdetails.getJSONObject (i).getString ("file_name"));
                        sacnedModel.setSerial_no (pickListdetails.getJSONObject (i).getString ("serial_no"));
                        sacnedModel.setPartcode (pickListdetails.getJSONObject (i).getString ("partcode"));
                        sacnedModelArrayList.add (sacnedModel);

                        if (!sacnedModel.fileName.equals("") && sacnedModel.type.equals ("M")) {
                            if (pickListdetails.length() == Integer.parseInt (stock.getQty ())) {
                                holder.image_layout.setVisibility (GONE);
                                holder.ll_autocompleate.setVisibility (GONE);
                                holder.space.setVisibility(GONE);
                                holder.img_qrcode.setVisibility (GONE);
                            }


                        } else {
                            holder.ll_autocompleate.setVisibility (VISIBLE);
                            holder.space.setVisibility(VISIBLE);
                            holder.img_qrcode.setVisibility (VISIBLE);
                            if (sacnedModel.fileName.equals ("") && sacnedModel.type.equals ("M")) {
                                holder.image_layout.setVisibility (VISIBLE);
                            } else {
                                if (sacnedModel.fileName.equals ("") && sacnedModel.type.equals ("S")) {
                                    holder.image_layout.setVisibility (GONE);
                                }
                            }

                        }
                        if (sacnedModelArrayList.size() != 0) {
                            holder.list_serial_no.setVisibility (VISIBLE);
                            scanDataAdapter = new ScanDataAdapter (context, sacnedModelArrayList, (Position, serial_no, partcode) -> {
                                removeItem (Position, serial_no, partcode);
                            });
                            storeData.jsonArray = pickListdetails;
                            holder.scaned_partList.setAdapter (scanDataAdapter);
                            // scanDataAdapter.notifyDataSetChanged (); // Not needed during bind if setting new adapter
                        } else {
                            holder.list_serial_no.setVisibility (GONE);
                        }
                    }
                }
                
                // Final check for empty state for this part
                if (sacnedModelArrayList.isEmpty()) {
                    holder.list_serial_no.setVisibility(GONE);
                }
            } else {
                // holder.scanQtyText.setText ("0");
                holder.list_serial_no.setVisibility(GONE);
                holder.ll_autocompleate.setVisibility (VISIBLE);
                holder.space.setVisibility(VISIBLE);
                holder.img_qrcode.setVisibility (VISIBLE);
            }
        } catch (Exception e) {
            e.printStackTrace ();
        }

        holder.imgclick.setOnClickListener (v -> {
            try {
                if (!holder.partcodename.getText ().toString ().isEmpty ()) {
                    if (!ReceveStockWithImageActivity.imageCickTrue) {
                        if (stock.getScanQty () < Integer.parseInt (stock.getQty ())) {
                            holder.image_layout.setVisibility (View.VISIBLE);
                            click.EnterqrCode (stock.getPartCode (), holder.partcodename.getText ().toString (),stock.getChallan_no());
                        } else {
                            Toast.makeText (context, "You scan maximum qty" + holder.totalQtyTextView.getText ().toString (), Toast.LENGTH_SHORT).show ();
                        }
                    } else {
                        Toast.makeText (context, "Please click first image serial no", Toast.LENGTH_SHORT).show ();

                    }
                }
            } catch (Exception e) {
                e.printStackTrace ();
            }
        });

        /*holder.partcodename.addTextChangedListener (new TextWatcher () {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String name = s.toString ();
                if (!name.isEmpty () && name) {
                    try {
                        if (!ReceveStockWithImageActivity.imageCickTrue) {
                            if (stock.getScanQty () < Integer.parseInt (stock.getQty ())) {
                                holder.image_layout.setVisibility (View.VISIBLE);
                                click.EnterqrCode (stock.getPartCode (), name);
                            } else {
                                Toast.makeText (context, "You scan maximum qty" + holder.totalQtyTextView.getText ().toString (), Toast.LENGTH_SHORT).show ();
                            }
                        } else {
                            Toast.makeText (context, "Please click first image serial no", Toast.LENGTH_SHORT).show ();

                        }
                    } catch (Exception e) {
                        e.printStackTrace ();
                    }
                }
            }
        });*/
        holder.img_qrcode.setOnClickListener (v -> {
            if (!ReceveStockWithImageActivity.imageCickTrue) {
                if (stock.getScanQty () < Integer.parseInt (stock.getQty ())) {
                    click.QrCodeScan(stock.getPartCode(),stock.getChallan_no());
                    holder.image_layout.setVisibility(GONE);
                } else {
                    Toast.makeText (context, "You scan maximum qty" + holder.totalQtyTextView.getText ().toString (), Toast.LENGTH_SHORT).show ();
                }
            } else {
                Toast.makeText (context, "Please click first image serial no", Toast.LENGTH_SHORT).show ();

            }

        });
        holder.image_camera1.setOnClickListener (v -> click.CameraImage ());
        holder.imageView1.setOnClickListener (v -> click.GalleryImage ());

        holder.remark.addTextChangedListener (new TextWatcher () {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (holder.remark.getText ().length () > 0) {
                    stock.setRemark (holder.remark.getText ().toString ());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (holder.remark.getText ().length () > 0) {
                    stock.setRemark (holder.remark.getText ().toString ());
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return detailList.size ();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements com.csplmrepair.microtek.ui.stock.receive.MyViewHolder {

        public TextView partNameTextView, partCodeTextView, totalQtyTextView, remark, scanQtyText;
        RecyclerView scaned_partList;
        LottieAnimationView img_qrcode;
        LinearLayout ll_autocompleate;
        ImageView image_camera1, imageView1, imgclick, submitt;
        LinearLayout list_serial_no, image_layout;
        EditText partcodename;
        Space space;

        public MyViewHolder(View itemView) {
            super (itemView);
            image_layout = itemView.findViewById (R.id.image_layout);
            list_serial_no = itemView.findViewById (R.id.list_serial_no);
            partNameTextView = itemView.findViewById (R.id.part_name);
            partCodeTextView = itemView.findViewById (R.id.part_code);
            totalQtyTextView = itemView.findViewById (R.id.total_qty);
            remark = itemView.findViewById (R.id.remark);
            img_qrcode = itemView.findViewById (R.id.img_qrcode);
            partcodename = itemView.findViewById (R.id.partcodename);
            scanQtyText = itemView.findViewById (R.id.scanQty);
            ll_autocompleate = itemView.findViewById (R.id.ll_autocompleate);
            scaned_partList = itemView.findViewById (R.id.scaned_partList);
            imgclick = itemView.findViewById (R.id.submitt);
            space = itemView.findViewById(R.id.space);

            /***Add Part Image*************/
            image_camera1 = itemView.findViewById (R.id.image_camera1);
            imageView1 = itemView.findViewById (R.id.imageView1);

        }

    }

    public interface click {
        void QrCodeScan(String partCode,String challan);

        void CameraImage();

        void GalleryImage();

        void EnterqrCode(String partCode, String serialNo,String challan);
    }


    public void removeItem(int Position, Object serial_no, Object partcode) {

        try {
            for (int a = 0; a < detailList.size (); a++) {
                if (partcode.equals (detailList.get (a).getPartCode ())) {
                    DispatchStockModel dispatchStockModel = detailList.get (a);
                    if (dispatchStockModel.getScanQty () != 0) {
                        dispatchStockModel.setScanQty (dispatchStockModel.getScanQty () - 1);
                        // detailList.set (a, dispatchStockModel); // already modifying the object in the list
                        if (pickListdetails.length () != 0) {
                            for (int i = 0; i < pickListdetails.length (); i++) {
                                if (pickListdetails.getJSONObject (i).getString ("partcode").equals (partcode)
                                        && pickListdetails.getJSONObject (i).getString ("serial_no").equals (serial_no)) {
                                    pickListdetails.remove (i);
                                    StoreData storeData = new StoreData ();
                                    storeData.jsonArray = pickListdetails;
                                    if (context instanceof ReceveStockWithImageActivity) {
                                        ((ReceveStockWithImageActivity) context).updateImageClickFlag();
                                    }
                                    break;
                                }
                            }
                        }
                        notifyDataSetChanged ();
                        break;
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }


}
