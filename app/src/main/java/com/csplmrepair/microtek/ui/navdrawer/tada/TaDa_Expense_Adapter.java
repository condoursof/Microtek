package com.csplmrepair.microtek.ui.navdrawer.tada;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.TaDaViewModel;

import java.util.ArrayList;

public class TaDa_Expense_Adapter extends BaseAdapter {

    ArrayList<TaDaViewModel> dataset;
    Context mcontext;

    public TaDa_Expense_Adapter(ArrayList<TaDaViewModel> data, Context context) {
        super();
        this.dataset = data;
        this.mcontext = context;
        TaDaViewModel mod = dataset.get(0);
        String food = mod.getFoodexpense();
        String courier = mod.getCourier_expense();
        Log.d("TAG_const", "courier" + courier + "food" + food);
    }

    @Override
    public int getCount() {
        return dataset.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        LayoutInflater inflater = (LayoutInflater) mcontext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        ViewHolder holder = new ViewHolder();
        convertView = inflater.inflate(R.layout.tada_expense_adapter_view, parent, false);
        holder.food_expense = convertView.findViewById(R.id.FoodExpenses);
        holder.courier_expense = convertView.findViewById(R.id.CourierExpenses);
        holder.local_conveyance = convertView.findViewById(R.id.Localconveyance);
        holder.mobile_expense = convertView.findViewById(R.id.MobileExpenses);
        holder.other_expense = convertView.findViewById(R.id.OtherExpenses);
        holder.hotel = convertView.findViewById(R.id.hotel);
        holder.expenseDate = convertView.findViewById(R.id.DateExpenses);
        TaDaViewModel mod = dataset.get(position);
        String food = mod.getFoodexpense();
        String courier = mod.getCourier_expense();
        String local = mod.getLocal_conveyance();
        String mobile = mod.getMobile_expense();
        String other = mod.getOther_expense();
        String total_km = mod.getTotal_km();
        Log.d("total km", "getView: " + total_km);
        String total_cost = mod.getTotal_cost();
        String date = mod.getSubmit_date();
        String medium = mod.getConveyance_type();
        String jobNo = mod.getJobNumber();
        Log.d("ratziiee", "courier" + courier + "food" + food);
        holder.food_expense.setText(food);
        holder.courier_expense.setText(courier);
        holder.local_conveyance.setText(local);
        holder.mobile_expense.setText(mobile);
        holder.other_expense.setText(other);
        holder.hotel.setText(total_km);
        holder.expenseDate.setText(mod.getSubmit_date());
        return convertView;
    }

    public static class ViewHolder {
        TextView food_expense, courier_expense, local_conveyance,
                mobile_expense, other_expense, hotel, expenseDate;
    }
}
