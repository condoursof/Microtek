package com.csplmrepair.microtek.ui.utils.scan;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.SacnedModel;
import com.loopj.android.http.Base64;

import java.util.List;

public class ScanDataAdapter extends RecyclerView.Adapter<ScanDataAdapter.DispatchHolder> {


    private List<SacnedModel> listdispatch;
    ScanDataAdapter.OnItemDeleteListener OnItemDeleteListener;
    Context context;


    public ScanDataAdapter(Context context, List<SacnedModel> listdispatch1, ScanDataAdapter.OnItemDeleteListener OnItemDeleteListener) {

        this.listdispatch = listdispatch1;
        this.OnItemDeleteListener = OnItemDeleteListener;
        this.context = context;
    }


    @NonNull
    @Override
    public DispatchHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        return new DispatchHolder (LayoutInflater.from (parent.getContext ()).inflate (R.layout.scaned_data_layout, parent, false));

    }

    @Override
    public void onBindViewHolder(@NonNull DispatchHolder holder, @SuppressLint("RecyclerView") int position) {

        SacnedModel stockDispatchReponse = listdispatch.get (position);

        holder.tv_sno.setText (String.valueOf (position));

        holder.tv_prodcutCode.setText (stockDispatchReponse.partcode);

        try {
            byte[] decodedString = Base64.decode (stockDispatchReponse.encodedeString, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray (decodedString, 0, decodedString.length);
            holder.add_img.setImageBitmap (decodedByte);
        } catch (Exception e) {
            e.printStackTrace ();
        }

        holder.tv_erialno.setText (stockDispatchReponse.serial_no);
        holder.remove.setOnClickListener (view -> OnItemDeleteListener.onDeleteItem (position, stockDispatchReponse.getSerial_no (), stockDispatchReponse.getPartcode ()));

        holder.add_img.setOnLongClickListener (new View.OnLongClickListener () {
            @Override
            public boolean onLongClick(View v) {
                return true;
            }
        });

    }

    @Override
    public int getItemCount() {

        try {

            return listdispatch.size ();

        } catch (Exception e) {

            return 0;
        }
    }


    public class DispatchHolder extends RecyclerView.ViewHolder {

        private TextView tv_sno, tv_erialno, tv_prodcutCode;
        private ImageView remove, add_img;

        public DispatchHolder(@NonNull View itemView) {

            super (itemView);

            tv_sno = itemView.findViewById (R.id.sno);

            tv_prodcutCode = itemView.findViewById (R.id.partName_txt);
            tv_erialno = itemView.findViewById (R.id.serailno);
            remove = itemView.findViewById (R.id.remove);
            add_img = itemView.findViewById (R.id.add_img);

        }
    }

    public interface OnItemDeleteListener {
        void onDeleteItem(int Position, String serial_no, String partcode);
    }

}







