package com.pln.delogistics;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

public class GeneratePDFActivity extends AppCompatActivity {

    private EditText etNamaBarang, etJumlah, etRak, etSatuan;
    private Button btnGenerateQR, btnGeneratePDFFromQR;
    private ImageView imgQRPreview;
    private Bitmap qrBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_pdf);

        etNamaBarang = findViewById(R.id.etNamaBarang);
        etJumlah = findViewById(R.id.etJumlah);
        etRak = findViewById(R.id.etRak);
        etSatuan = findViewById(R.id.etSatuan);
        btnGenerateQR = findViewById(R.id.btnGenerateQR);
        btnGeneratePDFFromQR = findViewById(R.id.btnGeneratePDFFromQR);
        imgQRPreview = findViewById(R.id.imgQRPreview);

        // Tombol generate QR
        btnGenerateQR.setOnClickListener(v -> {
            String content = getInputData();
            if (content == null) return;

            try {
                qrBitmap = generateQRCode(content);
                imgQRPreview.setImageBitmap(qrBitmap);
                Toast.makeText(this, "QR Code berhasil dibuat!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal membuat QR Code", Toast.LENGTH_SHORT).show();
            }
        });

        // Tombol generate PDF dari QR
        btnGeneratePDFFromQR.setOnClickListener(v -> {
            if (qrBitmap == null) {
                Toast.makeText(this, "QR Code belum dibuat", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                String pdfPath = savePDFfromQR(qrBitmap, etNamaBarang.getText().toString().trim());
                openPDF(pdfPath);
                Toast.makeText(this, "PDF dari QR berhasil dibuat!", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal membuat PDF", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getInputData() {
        String nama = etNamaBarang.getText().toString().trim();
        String jumlah = etJumlah.getText().toString().trim();
        String rak = etRak.getText().toString().trim();
        String satuan = etSatuan.getText().toString().trim();

        if (nama.isEmpty() || jumlah.isEmpty() || rak.isEmpty() || satuan.isEmpty()) {
            Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_SHORT).show();
            return null;
        }

        return "Nama Barang: " + nama + "\n" +
                "Jumlah: " + jumlah + "\n" +
                "Rak: " + rak + "\n" +
                "Satuan: " + satuan;
    }

    private Bitmap generateQRCode(String text) throws Exception {
        BitMatrix bitMatrix = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, 400, 400);
        Bitmap bitmap = Bitmap.createBitmap(400, 400, Bitmap.Config.RGB_565);
        for (int x = 0; x < 400; x++)
            for (int y = 0; y < 400; y++)
                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
        return bitmap;
    }

    private String savePDFfromQR(Bitmap qrBitmap, String fileName) throws Exception {
        File folder = new File(getExternalFilesDir(null), "MyPDFs");
        if (!folder.exists()) folder.mkdirs();

        File pdfFile = new File(folder, fileName + "_QR.pdf");
        PdfWriter writer = new PdfWriter(new FileOutputStream(pdfFile));
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        Image qrImage = new Image(ImageDataFactory.create(stream.toByteArray()));
        qrImage.setAutoScale(true);

        document.add(qrImage);
        document.close();
        return pdfFile.getAbsolutePath();
    }

    private void openPDF(String pdfPath) {
        File file = new File(pdfPath);
        Uri pdfUri = FileProvider.getUriForFile(this,
                getApplicationContext().getPackageName() + ".fileprovider", file);

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try { startActivity(intent); }
        catch (Exception e) { Toast.makeText(this, "Tidak ada aplikasi untuk membuka PDF", Toast.LENGTH_SHORT).show(); }
    }
}
