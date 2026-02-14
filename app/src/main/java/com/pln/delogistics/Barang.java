package com.pln.delogistics;

/**
 * Model data untuk menyimpan informasi barang dari Spreadsheet.
 */
public class Barang {
    private final String no;
    private final String rak;
    private final String nama;
    private final String satuan;
    private final String jumlah;
    private final String foto;
    private final String keterangan;

    /**
     * Konstruktor Barang.
     *
     * @param no         Nomor urut barang.
     * @param rak        Lokasi rak barang.
     * @param nama       Nama barang.
     * @param satuan     Satuan barang.
     * @param jumlah     Jumlah barang.
     * @param foto       URL foto barang.
     * @param keterangan Keterangan tambahan.
     */
    public Barang(String no, String rak, String nama, String satuan, String jumlah, String foto, String keterangan) {
        this.no = no != null ? no : "-";
        this.rak = rak != null ? rak : "-";
        this.nama = nama != null ? nama : "-";
        this.satuan = satuan != null ? satuan : "-";
        this.jumlah = jumlah != null ? jumlah : "0";
        this.foto = foto != null ? foto : "";
        this.keterangan = keterangan != null ? keterangan : "";
    }

    public String getNo() {
        return no;
    }

    public String getRak() {
        return rak;
    }

    public String getNama() {
        return nama;
    }

    public String getSatuan() {
        return satuan;
    }

    public String getJumlah() {
        return jumlah;
    }

    public String getFoto() {
        return foto;
    }

    public String getKeterangan() {
        return keterangan;
    }
}
