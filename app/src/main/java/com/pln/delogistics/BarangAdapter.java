package com.pln.delogistics;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BarangAdapter extends RecyclerView.Adapter<BarangAdapter.ViewHolder> {

    private List<Barang> barangList;

    public BarangAdapter(List<Barang> barangList) {
        this.barangList = barangList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_barang, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Barang barang = barangList.get(position);

        holder.tvNo.setText(barang.getNo());
        holder.tvRak.setText("Rak: " + barang.getRak());
        holder.tvNama.setText(barang.getNama());
        holder.tvJumlah.setText("Jumlah: " + barang.getJumlah());
        holder.tvSatuan.setText("Satuan: " + barang.getSatuan());
        holder.tvKeterangan.setText("Keterangan: " + barang.getKeterangan());

        // Optional: set gambar jika ada URL atau sumber lokal
        holder.ivFoto.setImageResource(R.mipmap.ic_launcher); // ganti jika ada gambar dinamis
    }

    @Override
    public int getItemCount() {
        return barangList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNo, tvRak, tvNama, tvJumlah, tvSatuan, tvKeterangan;
        ImageView ivFoto;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNo = itemView.findViewById(R.id.tvNo);
            tvRak = itemView.findViewById(R.id.tvRak);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            tvSatuan = itemView.findViewById(R.id.tvSatuan);
            tvKeterangan = itemView.findViewById(R.id.tvKeterangan);
            ivFoto = itemView.findViewById(R.id.ivFoto);
        }
    }
}
