package com.csplmrepair.microtek.ui.utils;


import android.app.Activity;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.NoticeModel;

import java.util.ArrayList;

public class Cards extends RecyclerView.Adapter<Cards.MyHolder> {

    private Context context;
    private  ArrayList<NoticeModel> noticeModelList;
    private Activity activity;
    private ImageView noticeImg;

    SharedPrefs sharedPrefs;
    String onClickId = "", engIdClicked = "", readStr="";

    public Cards(Context context,ArrayList<NoticeModel> model,Activity activity){
        this.context=context;
        this.noticeModelList=model;
        this.activity = activity;
        sharedPrefs = new SharedPrefs(context);
    }



    class MyHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        TextView date,title,message,viewClick;


        MyHolder(View item){
            super(item);
            date= (TextView) item.findViewById(R.id.date);
            title =(TextView) item.findViewById(R.id.title);
            message =(TextView) item.findViewById(R.id.message);
            noticeImg = (ImageView) item.findViewById(R.id.notice_img);
            GlideUtils.loadGif(item.getContext(),noticeImg,R.drawable.speaker_gif);
            viewClick =(TextView) item.findViewById(R.id.viewClick);
            viewClick.setPaintFlags(viewClick.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
            viewClick.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {

            int pos = getLayoutPosition();
            NoticeModel model = noticeModelList.get(pos);

            onClickId = model.getId();
            engIdClicked = sharedPrefs.getEngId();
            readStr = "true";
            sharedPrefs.setReadNotice(readStr);

            //db.insertCounter(Integer.parseInt(model.getId()),Integer.parseInt(db.getId()));
            date.setTextColor(Color.parseColor("#7D869C"));
            title.setTextColor(Color.parseColor("#7D869C"));
            message.setTextColor(Color.parseColor("#7D869C"));
            viewClick.setTextColor(Color.parseColor("#173584"));

            Bundle args= new Bundle();
            args.putString("title",model.getSubject());
            args.putString("message",model.getMsg());
            CustomDialog customDialog = new CustomDialog();
            customDialog.setArguments(args);
            customDialog.show(activity.getFragmentManager(),"");

        }
    }

    @Override
    public MyHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context)
                .inflate(R.layout.cards, parent, false);

        return new MyHolder(itemView);
    }

    @Override
    public void onBindViewHolder(MyHolder holder, int position) {
        NoticeModel model =noticeModelList.get(position);
        sharedPrefs.getEngId();
        if(sharedPrefs.getReadNotice().equals("read")) {
            holder.message.setText(model.getMsg());
            holder.title.setText(model.getSubject());
            holder.date.setText(model.getDate());
            holder.date.setTextColor(Color.parseColor("#7D869C"));
            holder.title.setTextColor(Color.parseColor("#7D869C"));
            holder.message.setTextColor(Color.parseColor("#7D869C"));
            holder.viewClick.setTextColor(Color.parseColor("#F59CA9"));
        }
        else {
            holder.message.setText(model.getMsg());
            holder.title.setText(model.getSubject());
            holder.date.setText(model.getDate());
        }

        /*if (read.equals("true")){
            holder.message.setText(model.getMsg());
            holder.title.setText(model.getSubject());
            holder.date.setText(model.getDate());
            holder.date.setTextColor(Color.parseColor("#7D869C"));
            holder.title.setTextColor(Color.parseColor("#7D869C"));
            holder.message.setTextColor(Color.parseColor("#7D869C"));
            holder.viewClick.setTextColor(Color.parseColor("#F59CA9"));
        }
        else {
            holder.message.setText(model.getMsg());
            holder.title.setText(model.getSubject());
            holder.date.setText(model.getDate());
        }*/
    }

    @Override
    public int getItemCount() {
        return  noticeModelList.size();
    }

    public void addData(NoticeModel model){
        noticeModelList.add(0,model);
        //  notifyItemInserted(0);
        notifyDataSetChanged();
    }


    public  static class CustomDialog extends DialogFragment implements View.OnClickListener{

        private Dialog dialog;
        public TextView ti,me;
        private Button close;
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            dialog = new Dialog(getActivity());
            dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
            dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);
            dialog.setContentView(R.layout.popup);
            dialog.setCancelable(false);
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT));
            dialog.show();
            ti = (TextView) dialog.findViewById(R.id.title);
            me = (TextView) dialog.findViewById(R.id.msg);
            close = (Button) dialog.findViewById(R.id.close);
            Bundle ar = getArguments();
            ti.setText(ar.getString("title"));
            me.setText(ar.getString("message"));
            close.setOnClickListener(this);
            return dialog;
        }

        @Override
        public void onClick(View view) {
            dismiss();
        }
    }
}
