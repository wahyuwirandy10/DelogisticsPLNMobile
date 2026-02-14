package com.pln.delogistics;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Button btnScan, btnFormBon, btnGeneratePDF;
    private TextView txtInfo;
    private ImageView imgQRCode;
    private String role, username;

    private final ActivityResultLauncher<ScanOptions> launcher = registerForActivityResult(
            new ScanContract(), result -> {
                if (result.getContents() != null) {
                    String qrCode = result.getContents();

                    // Jika QR berisi URL, buka browser
                    if (qrCode.startsWith("http://") || qrCode.startsWith("https://")) {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(qrCode));
                        startActivity(browserIntent);
                        return;
                    }

                    // Parsing QR hasil GeneratePDF/QR baru (key-value)
                    String[] lines = qrCode.split("\n");
                    String nama = "", jumlah = "", rak = "", satuan = "";
                    for (String line : lines) {
                        String[] parts = line.split(":", 2);
                        if (parts.length == 2) {
                            String key = parts[0].trim().toLowerCase();
                            String value = parts[1].trim();
                            switch (key) {
                                case "nama barang":
                                    nama = value;
                                    break;
                                case "jumlah":
                                    jumlah = value;
                                    break;
                                case "rak":
                                    rak = value;
                                    break;
                                case "satuan":
                                    satuan = value;
                                    break;
                            }
                        }
                    }

                    // Tampilkan info
                    txtInfo.setText(
                            "Nama Barang: " + nama + "\n" +
                                    "Jumlah     : " + jumlah + "\n" +
                                    "Rak        : " + rak + "\n" +
                                    "Satuan     : " + satuan
                    );

                    // Simpan scan ke server jika admin
                    if ("admin".equalsIgnoreCase(role)) {
                        recordScan(nama, "", "", jumlah, rak, "", satuan); // sesuaikan API
                    }

                } else {
                    Toast.makeText(this, "QR kosong atau dibatalkan", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        role = getIntent().getStringExtra("role");
        username = getIntent().getStringExtra("username");

        btnScan = findViewById(R.id.btnScan);
        btnFormBon = findViewById(R.id.btnFormBon);
        btnGeneratePDF = findViewById(R.id.btnGeneratePDF);
        txtInfo = findViewById(R.id.txtInfo);
        imgQRCode = findViewById(R.id.imgQRCode);

        btnScan.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA}, 101);
                return;
            }

            ScanOptions options = new ScanOptions();
            options.setCaptureActivity(CaptureAct.class);
            options.setBeepEnabled(true);
            options.setOrientationLocked(true);
            launcher.launch(options);
        });

        btnFormBon.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormBonActivity.class);
            startActivity(intent);
        });

        // Tombol Generate PDF buka GeneratePDFActivity
        btnGeneratePDF.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GeneratePDFActivity.class);
            startActivity(intent);
        });
    }

    private void recordScan(String kode, String merk, String tipe,
                            String kondisi, String kondisiDetail,
                            String kelengkapan, String kelengkapanDetail) {

        String url = ApiConfig.RECORD_SCAN_URL;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> Toast.makeText(this, "Berhasil disimpan: " + response, Toast.LENGTH_SHORT).show(),
                error -> Toast.makeText(this, "Gagal simpan scan", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("qr_code", kode);
                params.put("nama_merk", merk);
                params.put("tipe", tipe);
                params.put("kondisi", kondisi);
                params.put("kondisi_detail", kondisiDetail);
                params.put("kelengkapan", kelengkapan);
                params.put("kelengkapan_detail", kelengkapanDetail);
                params.put("updated_by", username);
                return params;
            }

            @Override
            public String getBodyContentType() {
                return "application/x-www-form-urlencoded; charset=UTF-8";
            }
        };

        ApiClient.getInstance(this).addToRequestQueue(request);
    }
}
