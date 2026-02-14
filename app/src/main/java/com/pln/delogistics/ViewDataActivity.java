package com.pln.delogistics;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class ViewDataActivity extends AppCompatActivity {

    RecyclerView listView;
    DataAdapter adapter;
    ArrayList<HashMap<String, String>> listBarang = new ArrayList<>();

    // ✅ Ganti URL sesuai dengan IP server kamu
    String URL = ApiConfig.AMBIL_SEMUA_BARANG_URL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_data);

        listView = findViewById(R.id.listView);
        listView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DataAdapter(listBarang);
        listView.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL, null,
                response -> {
                    try {
                        if (response.getBoolean("status")) {
                            listBarang.clear();
                            JSONArray arr = response.getJSONArray("data");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                HashMap<String, String> map = new HashMap<>();
                                map.put("qr_code", obj.getString("qr_code"));
                                map.put("nama_merk", obj.getString("nama_merk"));
                                map.put("tipe", obj.getString("tipe"));
                                map.put("kondisi", obj.getString("kondisi"));
                                map.put("kelengkapan", obj.getString("kelengkapan"));
                                map.put("updated_by", obj.getString("updated_by"));
                                listBarang.add(map);
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "Data kosong atau gagal", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Gagal parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal ambil data dari server", Toast.LENGTH_SHORT).show()
        );

        ApiClient.getInstance(this).addToRequestQueue(request);
    }
}