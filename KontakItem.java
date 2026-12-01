package com.example.mintychat;

public class KontakItem {
    private final String nama;
    private final String negara;
    private final String pesanTerakhir;
    private final String status;

    public KontakItem(String nama, String negara, String pesanTerakhir, String status) {
        this.nama = nama;
        this.negara = negara;
        this.pesanTerakhir = pesanTerakhir;
        this.status = status;
    }

    public String getNama() {
        return nama;
    }

    public String getNegara() {
        return negara;
    }

    public String getPesanTerakhir() {
        return pesanTerakhir;
    }

    public String getStatus() {
        return status;
    }
}
