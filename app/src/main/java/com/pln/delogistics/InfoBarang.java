package com.pln.delogistics;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity
public class InfoBarang {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nama;
    public int jumlah;
    public String rak;
    public String satuan;
    public String fotoPath; // Path URI gambar

    // Konstruktor utama yang digunakan Room
    public InfoBarang(String nama, int jumlah, String rak, String satuan, String fotoPath) {
        this.nama = nama;
        this.jumlah = jumlah;
        this.rak = rak;
        this.satuan = satuan;
        this.fotoPath = fotoPath;
    }

    // Konstruktor dengan parameter ID (jika kamu membuat objek dari hasil API atau manual)
    @Ignore
    public InfoBarang(int id, String nama, int jumlah, String rak, String satuan, String fotoPath) {
        this.id = id;
        this.nama = nama;
        this.jumlah = jumlah;
        this.rak = rak;
        this.satuan = satuan;
        this.fotoPath = fotoPath;
    }

    // Konstruktor tanpa gambar
    @Ignore
    public InfoBarang(String nama, int jumlah, String rak, String satuan) {
        this(nama, jumlah, rak, satuan, null);
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getRak() {
        return rak;
    }

    public void setRak(String rak) {
        this.rak = rak;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }
}
