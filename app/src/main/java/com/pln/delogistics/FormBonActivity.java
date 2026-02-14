package com.pln.delogistics;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FormBonActivity extends AppCompatActivity {

    private RecyclerView recyclerBarang;
    private List<Barang> barangList = new ArrayList<>();
    private BarangAdapter barangAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_bon);

        // Inisialisasi tombol
        Button btnPermintaan = findViewById(R.id.btnBonPermintaan);
        Button btnPengembalian = findViewById(R.id.btnBonPengembalian);
        Button btnAmbilData = findViewById(R.id.btnAmbilDataAPI);
        Button btnInfoBarang = findViewById(R.id.btnInfoBarang); // ✅ Tambahan tombol

        // Tombol Bon Permintaan
        btnPermintaan.setOnClickListener(v -> {
            startActivity(new Intent(this, BonFormActivity.class)
                    .putExtra("jenis_bon", "permintaan"));
        });

        // Tombol Bon Pengembalian
        btnPengembalian.setOnClickListener(v -> {
            startActivity(new Intent(this, BonFormActivity.class)
                    .putExtra("jenis_bon", "pengembalian"));
        });

        // Tombol untuk ambil data dari Google Sheet
        btnAmbilData.setOnClickListener(v -> {
            fetchDataFromSheet();
        });

        btnInfoBarang.setOnClickListener(v -> {
            startActivity(new Intent(this, InfoBarangActivity.class));
        });

        // Setup RecyclerView
        recyclerBarang = findViewById(R.id.recyclerBarang);
        recyclerBarang.setLayoutManager(new LinearLayoutManager(this));
        barangAdapter = new BarangAdapter(barangList);
        recyclerBarang.setAdapter(barangAdapter);
    }

    private void fetchDataFromSheet() {
        String url = "https://script.google.com/macros/s/AKfycbwjU5FswnkkQQl3PJah7TKQR_7K9S2fut7bJDELcNhTVh4rjO5yhuSHnQbXc_ri0DGuxA/exec";

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("RAW_RESPONSE", response); // Tambahkan ini dulu
                    try {
                        JSONArray array = new JSONArray(response);

                        barangList.clear();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            String no = obj.optString("No", String.valueOf(i + 1)).trim();
                            String nama = obj.optString("Nama", "-").trim();
                            String jumlah = obj.optString("Jumlah", "-").trim();
                            String satuan = obj.optString("Satuan", "-").trim();
                            String rak = obj.optString("Rak", "-").trim();
                            String keterangan = obj.optString("Keterangan", "").trim();
                            String fotoUrl = obj.optString("Foto", "").trim();

                            barangList.add(new Barang(no, rak, nama, satuan, jumlah, fotoUrl, keterangan));
                        }

                        barangAdapter.notifyDataSetChanged();
                        Toast.makeText(this, "Berhasil dimuat: " + barangList.size() + " item", Toast.LENGTH_SHORT).show();
                        Log.d("DATA_LOADED", "Jumlah item: " + barangList.size());
                    } catch (Exception e) {
                        Log.e("JSON_ERROR", "Parsing JSON gagal", e);
                        Toast.makeText(this, "Parsing JSON gagal", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("API_ERROR", "Gagal mengambil data", error);
                    Toast.makeText(this, "Gagal mengambil data: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });

        Volley.newRequestQueue(this).add(request);
    }
}
