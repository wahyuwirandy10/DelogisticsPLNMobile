package com.pln.delogistics;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import java.io.File;
import java.util.ArrayList;

public class InfoBarangAdapter extends RecyclerView.Adapter<InfoBarangAdapter.ViewHolder> {
    private final ArrayList<InfoBarang> dataList;
    private final Context context;

    public InfoBarangAdapter(Context context, ArrayList<InfoBarang> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNama, txtJumlah, txtRak, txtSatuan;
        ImageView imgBarang;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(View view) {
            super(view);
            txtNama = view.findViewById(R.id.txtNama);
            txtJumlah = view.findViewById(R.id.txtJumlah);
            txtRak = view.findViewById(R.id.txtRak);
            txtSatuan = view.findViewById(R.id.txtSatuan);
            imgBarang = view.findViewById(R.id.imgBarang);
            btnEdit = view.findViewById(R.id.btnEditBarang);
            btnDelete = view.findViewById(R.id.btnDeleteBarang);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_info_barang, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InfoBarang barang = dataList.get(position);

        holder.txtNama.setText("Nama: " + barang.getNama());
        holder.txtJumlah.setText("Jumlah: " + barang.getJumlah());
        holder.txtRak.setText("Rak: " + barang.getRak());
        holder.txtSatuan.setText("Satuan: " + barang.getSatuan());

        // ✅ Load gambar dari path lokal menggunakan Bitmap
        if (barang.getFotoPath() != null && !barang.getFotoPath().isEmpty()) {
            File imgFile = new File(barang.getFotoPath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                holder.imgBarang.setImageBitmap(bitmap);
            } else {
                holder.imgBarang.setImageResource(R.drawable.ic_image_placeholder);
            }
        } else {
            holder.imgBarang.setImageResource(R.drawable.ic_image_placeholder);
        }

        holder.btnEdit.setOnClickListener(v -> showEditDialog(position));
        holder.btnDelete.setOnClickListener(v -> {
            AppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "barang-database")
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
            db.infoBarangDao().delete(dataList.get(position));
            dataList.remove(position);
            notifyItemRemoved(position);
        });
    }

    private void showEditDialog(int position) {
        InfoBarang item = dataList.get(position);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_info_barang, null);

        EditText inputNama = dialogView.findViewById(R.id.inputNamaBarang);
        EditText inputJumlah = dialogView.findViewById(R.id.inputJumlahBarang);
        EditText inputRak = dialogView.findViewById(R.id.inputRak);
        EditText inputSatuan = dialogView.findViewById(R.id.inputSatuan);
        ImageView imagePreview = dialogView.findViewById(R.id.imagePreview);
        Button btnPilihGambar = dialogView.findViewById(R.id.btnPilihGambar);

        inputNama.setText(item.getNama());
        inputJumlah.setText(String.valueOf(item.getJumlah()));
        inputRak.setText(item.getRak());
        inputSatuan.setText(item.getSatuan());

        final Uri[] newImageUri = {item.getFotoPath() != null ? Uri.parse(item.getFotoPath()) : null};

        // Set preview gambar
        if (item.getFotoPath() != null) {
            File imgFile = new File(item.getFotoPath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                imagePreview.setImageBitmap(bitmap);
            } else {
                imagePreview.setImageResource(R.drawable.ic_image_placeholder);
            }
        }

        // Belum support edit gambar
        btnPilihGambar.setOnClickListener(v -> {
            Toast.makeText(context, "Edit gambar belum didukung", Toast.LENGTH_SHORT).show();
        });

        new AlertDialog.Builder(context)
                .setTitle("Edit Barang")
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    try {
                        item.setNama(inputNama.getText().toString().trim());
                        item.setJumlah(Integer.parseInt(inputJumlah.getText().toString().trim()));
                        item.setRak(inputRak.getText().toString().trim());
                        item.setSatuan(inputSatuan.getText().toString().trim());

                        // Path gambar tidak diubah di sini
                        if (newImageUri[0] != null) {
                            item.setFotoPath(newImageUri[0].toString());
                        }

                        AppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "barang-database")
                                .allowMainThreadQueries()
                                .fallbackToDestructiveMigration()
                                .build();
                        db.infoBarangDao().update(item);
                        notifyItemChanged(position);

                    } catch (Exception e) {
                        Toast.makeText(context, "Gagal memperbarui data", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }
}
