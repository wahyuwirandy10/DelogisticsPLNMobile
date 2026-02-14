package com.pln.delogistics;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.*;
import com.android.volley.toolbox.*;

import org.json.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class InfoBarangActivity extends AppCompatActivity {

    private Uri selectedImageUri;
    private ImageView imagePreview;
    private AlertDialog currentDialog;

    private ArrayList<InfoBarang> listBarang = new ArrayList<>();
    private InfoBarangAdapter adapter;
    private RecyclerView recyclerView;
    private Button btnTambahBarang;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (imagePreview != null && selectedImageUri != null) {
                        imagePreview.setImageURI(selectedImageUri);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info_barang);

        recyclerView = findViewById(R.id.recyclerInfoBarang);
        btnTambahBarang = findViewById(R.id.btnTambahBarang);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new InfoBarangAdapter(this, listBarang);
        recyclerView.setAdapter(adapter);

        btnTambahBarang.setOnClickListener(v -> showTambahDialog());

        loadBarangFromServer();
    }

    private void showTambahDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_info_barang, null);
        EditText inputNama = view.findViewById(R.id.inputNamaBarang);
        EditText inputJumlah = view.findViewById(R.id.inputJumlahBarang);
        EditText inputRak = view.findViewById(R.id.inputRak);
        EditText inputSatuan = view.findViewById(R.id.inputSatuan);
        Button btnPilihGambar = view.findViewById(R.id.btnPilihGambar);
        imagePreview = view.findViewById(R.id.imagePreview);
        selectedImageUri = null;

        btnPilihGambar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        currentDialog = new AlertDialog.Builder(this)
                .setTitle("Tambah Barang")
                .setView(view)
                .setPositiveButton("Tambah", (dialog, which) -> {
                    try {
                        String nama = inputNama.getText().toString().trim();
                        String jumlahStr = inputJumlah.getText().toString().trim();
                        String rak = inputRak.getText().toString().trim();
                        String satuan = inputSatuan.getText().toString().trim();

                        if (nama.isEmpty() || jumlahStr.isEmpty() || rak.isEmpty() || satuan.isEmpty()) {
                            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int jumlah = Integer.parseInt(jumlahStr);
                        String fotoPath = selectedImageUri != null ? selectedImageUri.toString() : "";

                        simpanKeServer(nama, jumlah, rak, satuan, fotoPath);
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Input tidak valid!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .create();

        currentDialog.show();
    }

    private void simpanKeServer(String nama, int jumlah, String rak, String satuan, String fotoPath) {
        String url = ApiConfig.INSERT_BARANG_URL;

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(this, "Barang ditambahkan", Toast.LENGTH_SHORT).show();
                    loadBarangFromServer();
                },
                error -> Toast.makeText(this, "Gagal simpan ke server", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nama", nama);
                params.put("jumlah", String.valueOf(jumlah));
                params.put("rak", rak);
                params.put("satuan", satuan);
                params.put("foto_path", fotoPath); // kalau kamu sudah upload gambar, isi URL-nya
                return params;
            }
        };

        queue.add(request);
    }

    private void loadBarangFromServer() {
        String url = ApiConfig.GET_ALL_INFO_BARANG_URL;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean success = response.getBoolean("success");
                        if (success) {
                            JSONArray data = response.getJSONArray("data");
                            listBarang.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                InfoBarang barang = new InfoBarang(
                                        obj.getInt("id"),
                                        obj.getString("nama"),
                                        obj.getInt("jumlah"),
                                        obj.getString("rak"),
                                        obj.getString("satuan"),
                                        obj.getString("foto_path")
                                );
                                listBarang.add(barang);
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "Gagal ambil data", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }
}
