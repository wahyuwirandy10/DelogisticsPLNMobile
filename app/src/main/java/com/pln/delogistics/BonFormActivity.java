package com.pln.delogistics;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

public class BonFormActivity extends AppCompatActivity {

    private final Map<String, EditText> inputFields = new HashMap<>();
    private String jenisBon = "permintaan"; // default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bon_form);

        // Ambil jenis bon dari Intent
        if (getIntent() != null && getIntent().hasExtra("jenis_bon")) {
            jenisBon = getIntent().getStringExtra("jenis_bon");
        }

        // Inisialisasi semua EditText
        inputFields.put("noSurat", findViewById(R.id.etNoSurat));
        inputFields.put("pekerjaan", findViewById(R.id.etPekerjaan));
        inputFields.put("alamat", findViewById(R.id.etAlamat));
        inputFields.put("tglNota", findViewById(R.id.etTglNota));
        inputFields.put("jumlahTeks", findViewById(R.id.etJumlahTeks));
        inputFields.put("satuan", findViewById(R.id.etSatuan));
        inputFields.put("namaBarang", findViewById(R.id.etNamaBarang));
        inputFields.put("kodeBarang", findViewById(R.id.etKodeBarang));
        inputFields.put("noKatalogMaterial", findViewById(R.id.etNoKatalogMaterial));
        inputFields.put("keterangan", findViewById(R.id.etKeterangan));
        inputFields.put("jumlahUang", findViewById(R.id.etJumlahUang));
        inputFields.put("jumlah", findViewById(R.id.etJumlah));
        inputFields.put("tglDokumen", findViewById(R.id.etTglDokumen));
        inputFields.put("setujuLogistik", findViewById(R.id.setujuLogistik));
        inputFields.put("petugasGudang", findViewById(R.id.petugasGudang));
        inputFields.put("pemeriksaAsman", findViewById(R.id.pemeriksaAsman));
        inputFields.put("penerima", findViewById(R.id.penerima));

        Button btnGenerate = findViewById(R.id.btnGeneratePdf);
        btnGenerate.setOnClickListener(v -> {
            generatePdfWithDrawText();
            sendToServer(); // Kirim data ke server
        });
    }

    private void generatePdfWithDrawText() {
        try {
            int backgroundRes = jenisBon.equals("pengembalian") ? R.drawable.form_tug10 : R.drawable.form_tug9;
            Bitmap bg = BitmapFactory.decodeResource(getResources(), backgroundRes);

            PdfDocument pdfDoc = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(bg.getWidth(), bg.getHeight(), 1).create();
            PdfDocument.Page page = pdfDoc.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint paint = new Paint();
            paint.setTextSize(60f);
            paint.setAntiAlias(true);
            paint.setColor(Color.BLACK);

            canvas.drawBitmap(bg, 0, 0, null);

            canvas.drawText(getText("noSurat"), 3800, 950, paint);
            canvas.drawText(getText("pekerjaan"), 970, 950, paint);
            canvas.drawText(getText("alamat"), 970, 1020, paint);
            canvas.drawText(getText("tglNota"), 3800, 1020, paint);

            canvas.drawText(getText("jumlahTeks"), 520, 1400, paint);
            canvas.drawText(getText("satuan"), 880, 1400, paint);
            canvas.drawText(getText("namaBarang"), 1200, 1400, paint);
            canvas.drawText(getText("kodeBarang"), 2850, 1400, paint);
            canvas.drawText(getText("noKatalogMaterial"), 3200, 1400, paint);
            canvas.drawText(getText("keterangan"), 3800, 1400, paint);
            canvas.drawText(getText("jumlahUang"), 4000, 1400, paint);
            canvas.drawText(getText("jumlah"), 4000, 1900, paint);

            canvas.drawText(getText("tglDokumen"), 3700, 2000, paint);
            canvas.drawText(getText("setujuLogistik"), 350, 3000, paint);
            canvas.drawText(getText("petugasGudang"), 1200, 3000, paint);
            canvas.drawText(getText("pemeriksaAsman"), 2350, 3000, paint);
            canvas.drawText(getText("penerima"), 3700, 3000, paint);

            pdfDoc.finishPage(page);

            File dir = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "BonPDF");
            if (!dir.exists()) dir.mkdirs();

            String filename = (jenisBon.equals("pengembalian") ? "Pengembalian_" : "Permintaan_") + System.currentTimeMillis() + ".pdf";
            File pdfFile = new File(dir, filename);
            FileOutputStream fos = new FileOutputStream(pdfFile);
            pdfDoc.writeTo(fos);
            fos.close();
            pdfDoc.close();

            Toast.makeText(this, "PDF disimpan:\n" + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Buka PDF dengan"));

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal buat PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void sendToServer() {
        String url = ApiConfig.SAVE_BON_URL; // Ganti sesuai IP server kamu

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> Toast.makeText(this, "Data berhasil dikirim ke server", Toast.LENGTH_SHORT).show(),
                error -> Toast.makeText(this, "Gagal kirim ke server: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                for (String key : inputFields.keySet()) {
                    params.put(key, getText(key));
                }
                params.put("jenis_bon", jenisBon);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private String getText(String key) {
        EditText et = inputFields.get(key);
        return et != null ? et.getText().toString() : "";
    }
}
