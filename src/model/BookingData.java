package model;

public class BookingData {

    private int id;
    private String hari;
    private String namaLapangan;
    private String jamSlot;
    private String namaPelanggan;
    private String statusBayar;
    private String createdAt;

    // Konstruktor 5 parameter untuk input baru
    public BookingData(String hari,
                       String namaLapangan,
                       String jamSlot,
                       String namaPelanggan,
                       String statusBayar) {
        this.hari = hari;
        this.namaLapangan = namaLapangan;
        this.jamSlot = jamSlot;
        this.namaPelanggan = namaPelanggan;
        this.statusBayar = statusBayar;
    }

    // Konstruktor lengkap untuk data dari database
    public BookingData(int id,
                       String hari,
                       String namaLapangan,
                       String jamSlot,
                       String namaPelanggan,
                       String statusBayar,
                       String createdAt) {
        this.id = id;
        this.hari = hari;
        this.namaLapangan = namaLapangan;
        this.jamSlot = jamSlot;
        this.namaPelanggan = namaPelanggan;
        this.statusBayar = statusBayar;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public String getNamaLapangan() {
        return namaLapangan;
    }

    public void setNamaLapangan(String namaLapangan) {
        this.namaLapangan = namaLapangan;
    }

    public String getJamSlot() {
        return jamSlot;
    }

    public void setJamSlot(String jamSlot) {
        this.jamSlot = jamSlot;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}