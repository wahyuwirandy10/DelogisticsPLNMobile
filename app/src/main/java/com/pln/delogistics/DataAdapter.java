package com.pln.delogistics;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;

public class DataAdapter extends RecyclerView.Adapter<DataAdapter.ViewHolder> {

    private ArrayList<HashMap<String, String>> dataList;

    public DataAdapter(ArrayList<HashMap<String, String>> dataList) {
        this.dataList = dataList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txtNamaMerk, txtDetail;

        public ViewHolder(View view) {
            super(view);
            txtNamaMerk = view.findViewById(R.id.txtNamaMerk);
            txtDetail = view.findViewById(R.id.txtDetail);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_data, parent, false); // ganti ke list_item_barang
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        HashMap<String, String> item = dataList.get(position);
        holder.txtNamaMerk.setText(item.get("nama_merk"));
        holder.txtDetail.setText(
                "Tipe: " + item.get("tipe") + "\n" +
                        "Kondisi: " + item.get("kondisi") + "\n" +
                        "Kelengkapan: " + item.get("kelengkapan"));
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }
}