package repository;

import config.DatabaseConfig;
import model.BookingData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FutsalRepository {

    // Fungsi bantu konversi teks "Lapangan A..." menjadi ID angka sesuai database
    private int dapatkanIdLapangan(String namaLapangan) {
        if (namaLapangan.contains("Lapangan A")) return 1;
        if (namaLapangan.contains("Lapangan B")) return 2;
        if (namaLapangan.contains("Lapangan C")) return 3;
        return 1; // Default aman
    }

    // Fungsi bantu kebalikannya untuk menampilkan kembali ke Tabel Java Swing
    private String dapatkanNamaLapanganTeks(int id) {
        switch (id) {
            case 1: return "Lapangan A (Rumput)";
            case 2: return "Lapangan B (Matras)";
            case 3: return "Lapangan C (Vinyil)";
            default: return "Lapangan A (Rumput)";
        }
    }

    // 1. FUNGSI SIMPAN DATA BOOKING BARU
    public void simpan(BookingData booking) throws Exception {
        String query = "INSERT INTO booking (hari, lapangan_id, jam_slot, nama_pelanggan, status_bayar) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, booking.getHari());
            ps.setInt(2, dapatkanIdLapangan(booking.getNamaLapangan()));
            ps.setString(3, booking.getJamSlot());
            ps.setString(4, booking.getNamaPelanggan());
            ps.setString(5, booking.getStatusBayar());
            
            ps.executeUpdate();
        }
    }

    // 2. FUNGSI AMBIL SEMUA DATA UNTUK REFRESH MONITOR KASIR
    public List<BookingData> ambilSemua() throws Exception {
        List<BookingData> list = new ArrayList<>();
        String query = "SELECT * FROM booking";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String hari = rs.getString("hari");
                String namaLapangan = dapatkanNamaLapanganTeks(rs.getInt("lapangan_id"));
                String jamSlot = rs.getString("jam_slot");
                String namaPelanggan = rs.getString("nama_pelanggan");
                String statusBayar = rs.getString("status_bayar");
                String createdAt = rs.getString("created_at");
                
                list.add(new BookingData(id, hari, namaLapangan, jamSlot, namaPelanggan, statusBayar, createdAt));
            }
        }
        return list;
    }

 // 3. FUNGSI UBAH STATUS PEMBAYARAN (DIPERBAIKI)
    // Nama fungsi diubah menjadi ubahStatus agar sinkron dengan FutsalCinemaKasir.java
    public void ubahStatus(String hari, String namaLapangan, String jamSlot, String statusBaru) throws Exception {
        // Menambahkan filter hari di klausa WHERE
        String query = "UPDATE booking SET status_bayar = ? WHERE hari = ? AND lapangan_id = ? AND jam_slot = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, statusBaru);
            ps.setString(2, hari); // Filter berdasarkan hari
            ps.setInt(3, dapatkanIdLapangan(namaLapangan));
            ps.setString(4, jamSlot);
            
            ps.executeUpdate();
        }
    }

    // 4. FUNGSI HAPUS / KOSONGKAN JADWAL LAPANGAN (DIPERBAIKI)
    public void hapus(String hari, String namaLapangan, String jamSlot) throws Exception {
        // Menambahkan filter hari di klausa WHERE
        String query = "DELETE FROM booking WHERE hari = ? AND lapangan_id = ? AND jam_slot = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, hari); // Filter berdasarkan hari
            ps.setInt(2, dapatkanIdLapangan(namaLapangan));
            ps.setString(3, jamSlot);
            
            ps.executeUpdate();
        }
    }
}