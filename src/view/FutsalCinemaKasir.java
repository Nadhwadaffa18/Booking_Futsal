package view;

import model.BookingData;
import repository.FutsalRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FutsalCinemaKasir extends JFrame {

    // Palet Warna 
	private final Color BG_DARK = new Color(10,10,10);
	private final Color PANEL_DARK = new Color(25,25,25);
	private final Color COLOR_AVAILABLE = new Color(0,184,148);
	private final Color COLOR_SELECTED = new Color(253,203,110);
	private final Color COLOR_BOOKED = new Color(214,48,49);
	private final Color TEXT_LIGHT = new Color(223,230,233);

    private final String[] daftarLapangan = {"Lapangan A (Rumput)", "Lapangan B (Matras)", "Lapangan C (Vinyil)"};
    private final String[] slotJam = {"08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00", "22:00"};
    private final String[] daftarHari = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};

    private JLabel lblTotalHarga;
    private int totalHarga = 0;
    private final int HARGA_PER_SLOT = 150000;
    private ArrayList<String> slotTerpilih = new ArrayList<>();
    
    // Sinkronisasi Data Modul ke Database
    private FutsalRepository repo = new FutsalRepository();
    private DefaultTableModel tableModel;
    private JTable tabelRiwayat;
    private Map<String, BookingData> databaseBooking = new HashMap<>();
    private JPanel panelGridTombol;
    private JComboBox<String> cbPilihHari; // Dropdown Filter Hari Utama

    // Riwayat Transaksi Fields
    private DefaultTableModel modelTransaksi;
    private JTable tabelTransaksi;
    private JTextField txtCariTransaksi;
    private JLabel lblTotalTunai;
    private JLabel lblTotalQRIS;
    private JLabel lblTotalPendapatan;
    private List<BookingData> seluruhBookingData = new ArrayList<>();

    public FutsalCinemaKasir() {
        setTitle("Futsal Booking System - XXI Style Cashier Pro");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(15, 15));

        // Inisialisasi Tab Layout Utama
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(PANEL_DARK);
        tabbedPane.setForeground(TEXT_LIGHT);

        // ================= TAB 1: AREA LAYAR UTAMA =================
        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBackground(BG_DARK);

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        headerPanel.setBackground(BG_DARK);
        JLabel lblTitle = new JLabel("⚽ FUTSAL ARENA BOOKING SYSTEM ⚽");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(COLOR_SELECTED);
        
        JLabel lblPilihHari = new JLabel("Tampilkan Hari:");
        lblPilihHari.setForeground(TEXT_LIGHT);
        cbPilihHari = new JComboBox<>(daftarHari);
        cbPilihHari.addActionListener(e -> {
            slotTerpilih.clear(); // Bersihkan pilihan lama jika pindah hari
            totalHarga = 0;
            lblTotalHarga.setText("Total: Rp 0");
            buildGridMonitor(); // Re-render grid sesuai hari yang dipilih
        });

        headerPanel.add(lblTitle);
        headerPanel.add(lblPilihHari);
        headerPanel.add(cbPilihHari);
        panelUtama.add(headerPanel, BorderLayout.NORTH);

        // Grid Monitor Lapangan Futsal
        panelGridTombol = new JPanel(new GridLayout(daftarLapangan.length, slotJam.length + 1, 8, 8));
        panelGridTombol.setBackground(BG_DARK);
        panelGridTombol.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildGridMonitor();
        panelUtama.add(panelGridTombol, BorderLayout.CENTER);

        // Sidebar Ringkasan Booking Kanan
        JPanel panelKanan = new JPanel();
        panelKanan.setLayout(new BoxLayout(panelKanan, BoxLayout.Y_AXIS));
        panelKanan.setBackground(PANEL_DARK);
        panelKanan.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelKanan.setPreferredSize(new Dimension(250, 0));

        JLabel lblSummary = new JLabel("Ringkasan Booking");
        lblSummary.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblSummary.setForeground(TEXT_LIGHT);
        lblSummary.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblTotalHarga = new JLabel("Total: Rp 0");
        lblTotalHarga.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTotalHarga.setForeground(COLOR_SELECTED);
        lblTotalHarga.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnProses = new JButton("BOOKING SEKARANG");
        btnProses.setBackground(COLOR_SELECTED);
        btnProses.setForeground(BG_DARK);
        btnProses.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnProses.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnProses.addActionListener(e -> bukaDialogPembayaran());

        panelKanan.add(lblSummary);
        panelKanan.add(Box.createRigidArea(new Dimension(0, 30)));
        panelKanan.add(lblTotalHarga);
        panelKanan.add(Box.createRigidArea(new Dimension(0, 40)));
        panelKanan.add(btnProses);
        panelUtama.add(panelKanan, BorderLayout.EAST);

        // ================= TAB 2: MANAJEMEN DATABASE =================
        JPanel panelManajemen = new JPanel(new BorderLayout(10, 10));
        panelManajemen.setBackground(BG_DARK);

        String[] kolom = {"Nama Lapangan", "Jam Slot", "Hari", "Nama Pelanggan", "Status Pembayaran"};
        tableModel = new DefaultTableModel(kolom, 0);
        tabelRiwayat = new JTable(tableModel);
        tabelRiwayat.setBackground(PANEL_DARK);
        tabelRiwayat.setForeground(TEXT_LIGHT);
        tabelRiwayat.setGridColor(BG_DARK);
        JScrollPane scrollTable = new JScrollPane(tabelRiwayat);
        panelManajemen.add(scrollTable, BorderLayout.CENTER);

        // Panel Tombol Aksi di Bawah Tabel
        JPanel panelAksiTabel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelAksiTabel.setBackground(BG_DARK);

        JButton btnUbahStatus = new JButton("Ubah Menjadi Sudah Bayar");
        btnUbahStatus.setBackground(COLOR_SELECTED);
        btnUbahStatus.setForeground(BG_DARK);
        btnUbahStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnUbahStatus.addActionListener(e -> {
            int barisTerpilih = tabelRiwayat.getSelectedRow();
            if (barisTerpilih == -1) {
                JOptionPane.showMessageDialog(this, "Silahkan pilih baris data tabel terlebih dahulu!");
                return;
            }
            String lapangan = (String) tableModel.getValueAt(barisTerpilih, 0);
            String jam = (String) tableModel.getValueAt(barisTerpilih, 1);
            String hari = (String) tableModel.getValueAt(barisTerpilih, 2);
            
            String idKey = hari + " | " + lapangan + " | " + jam;

            if (databaseBooking.containsKey(idKey)) {
                try {
                    // PERBAIKAN DI SINI: Memanggil fungsi repo yang benar dengan parameter hari
                    repo.ubahStatus(hari, lapangan, jam, "Sudah Bayar"); 
                    databaseBooking.get(idKey).setStatusBayar("Sudah Bayar");
                    JOptionPane.showMessageDialog(this, "Status berhasil diperbarui menjadi Sudah Bayar!");
                    refreshAplikasi();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });

        JButton btnKosongkan = new JButton("Kosongkan Lapangan (Hapus Booking)");
        btnKosongkan.setBackground(COLOR_BOOKED);
        btnKosongkan.setForeground(TEXT_LIGHT);
        btnKosongkan.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnKosongkan.addActionListener(e -> {
            int barisTerpilih = tabelRiwayat.getSelectedRow();
            if (barisTerpilih == -1) {
                JOptionPane.showMessageDialog(this, "Silahkan pilih baris data lapangan yang mau dikosongkan!");
                return;
            }
            String lapangan = (String) tableModel.getValueAt(barisTerpilih, 0);
            String jam = (String) tableModel.getValueAt(barisTerpilih, 1);
            String hari = (String) tableModel.getValueAt(barisTerpilih, 2);
            
            try {
                // PERBAIKAN DI SINI: Menghapus data spesifik berdasarkan hari agar index unik terjaga
                repo.hapus(hari, lapangan, jam);
                JOptionPane.showMessageDialog(this, "Booking lapangan berhasil dihapus dari database!");
                refreshAplikasi();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saat menghapus: " + ex.getMessage());
            }
        });

        panelAksiTabel.add(btnUbahStatus);
        panelAksiTabel.add(btnKosongkan);
        panelManajemen.add(panelAksiTabel, BorderLayout.SOUTH);

        // Gabung Tab ke Window
        tabbedPane.addTab("Ruang Booking Lapangan", panelUtama);
        tabbedPane.addTab("Manajemen & Status Lapangan", panelManajemen);
        tabbedPane.addTab("Riwayat Transaksi", buatPanelTransaksi());
        add(tabbedPane, BorderLayout.CENTER);

        // Ambil Data Pertama Kali dari Database MySQL
        refreshAplikasi();
    }

    private void buildGridMonitor() {
        panelGridTombol.removeAll();
        String hariAktif = (String) cbPilihHari.getSelectedItem();

        for (String lapangan : daftarLapangan) {
            JLabel lblLap = new JLabel(lapangan.split(" ")[0] + " " + lapangan.split(" ")[1]);
            lblLap.setForeground(TEXT_LIGHT);
            lblLap.setFont(new Font("SansSerif", Font.BOLD, 12));
            panelGridTombol.add(lblLap);

            for (String jam : slotJam) {
                JButton btnSlot = new JButton(jam);
                btnSlot.setFont(new Font("SansSerif", Font.PLAIN, 11));
                
                String idKeyHubungan = hariAktif + " | " + lapangan + " | " + jam;

                if (databaseBooking.containsKey(idKeyHubungan)) {
                    btnSlot.setBackground(COLOR_BOOKED);
                    btnSlot.setForeground(TEXT_LIGHT);
                    btnSlot.setEnabled(false); 
                } else if (slotTerpilih.contains(idKeyHubungan)) {
                    btnSlot.setBackground(COLOR_SELECTED);
                    btnSlot.setForeground(BG_DARK);
                } else {
                    btnSlot.setBackground(COLOR_AVAILABLE);
                    btnSlot.setForeground(TEXT_LIGHT);
                    btnSlot.setEnabled(true);
                }

                btnSlot.addActionListener(e -> {
                    if (slotTerpilih.contains(idKeyHubungan)) {
                        slotTerpilih.remove(idKeyHubungan);
                        totalHarga -= HARGA_PER_SLOT;
                    } else {
                        slotTerpilih.add(idKeyHubungan);
                        totalHarga += HARGA_PER_SLOT;
                    }
                    lblTotalHarga.setText("Total: Rp " + String.format("%,d", totalHarga));
                    buildGridMonitor(); 
                });

                panelGridTombol.add(btnSlot);
            }
        }
        panelGridTombol.revalidate();
        panelGridTombol.repaint();
    }

    private void refreshAplikasi() {
        tableModel.setRowCount(0);
        databaseBooking.clear();
        try {
            List<BookingData> listData = repo.ambilSemua();
            seluruhBookingData = listData;
            for (BookingData booking : listData) {
                tableModel.addRow(new Object[]{
                    booking.getNamaLapangan(), booking.getJamSlot(), booking.getHari(), booking.getNamaPelanggan(), booking.getStatusBayar()
                });
                String idKey = booking.getHari() + " | " + booking.getNamaLapangan() + " | " + booking.getJamSlot();
                databaseBooking.put(idKey, booking);
            }
            updateTabelTransaksi();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat database!\nError: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        buildGridMonitor();
    }

    private JPanel buatPanelTransaksi() {
        JPanel panelTrx = new JPanel(new BorderLayout(10, 10));
        panelTrx.setBackground(BG_DARK);

        // Header Panel & Search
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(BG_DARK);
        
        JLabel lblCari = new JLabel("Cari Pelanggan:");
        lblCari.setForeground(TEXT_LIGHT);
        lblCari.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        txtCariTransaksi = new JTextField(20);
        txtCariTransaksi.setBackground(PANEL_DARK);
        txtCariTransaksi.setForeground(TEXT_LIGHT);
        txtCariTransaksi.setCaretColor(TEXT_LIGHT);
        txtCariTransaksi.setBorder(BorderFactory.createLineBorder(COLOR_SELECTED, 1));
        
        // Listener pencarian live-search
        txtCariTransaksi.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateTabelTransaksi();
            }
        });

        JButton btnReset = new JButton("Reset");
        btnReset.setBackground(COLOR_SELECTED);
        btnReset.setForeground(BG_DARK);
        btnReset.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnReset.addActionListener(e -> {
            txtCariTransaksi.setText("");
            updateTabelTransaksi();
        });

        topPanel.add(lblCari);
        topPanel.add(txtCariTransaksi);
        topPanel.add(btnReset);
        panelTrx.add(topPanel, BorderLayout.NORTH);

        // Tabel Riwayat Transaksi
        String[] kolomTrx = {"ID Transaksi", "Waktu Transaksi", "Pelanggan", "Lapangan", "Hari", "Jam", "Metode", "Total Bayar"};
        modelTransaksi = new DefaultTableModel(kolomTrx, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only
            }
        };

        tabelTransaksi = new JTable(modelTransaksi);
        tabelTransaksi.setBackground(PANEL_DARK);
        tabelTransaksi.setForeground(TEXT_LIGHT);
        tabelTransaksi.setGridColor(BG_DARK);
        tabelTransaksi.setRowHeight(25);
        tabelTransaksi.getTableHeader().setBackground(PANEL_DARK);
        tabelTransaksi.getTableHeader().setForeground(COLOR_SELECTED);
        tabelTransaksi.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(tabelTransaksi);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panelTrx.add(scrollPane, BorderLayout.CENTER);

        // Summary Panel di Bawah
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 15, 10));
        summaryPanel.setBackground(PANEL_DARK);
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblTotalTunai = new JLabel("Total Tunai (Cash): Rp 0");
        lblTotalTunai.setForeground(TEXT_LIGHT);
        lblTotalTunai.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotalTunai.setHorizontalAlignment(SwingConstants.CENTER);

        lblTotalQRIS = new JLabel("Total QRIS: Rp 0");
        lblTotalQRIS.setForeground(TEXT_LIGHT);
        lblTotalQRIS.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotalQRIS.setHorizontalAlignment(SwingConstants.CENTER);

        lblTotalPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblTotalPendapatan.setForeground(COLOR_SELECTED);
        lblTotalPendapatan.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTotalPendapatan.setHorizontalAlignment(SwingConstants.CENTER);

        summaryPanel.add(lblTotalTunai);
        summaryPanel.add(lblTotalQRIS);
        summaryPanel.add(lblTotalPendapatan);
        
        panelTrx.add(summaryPanel, BorderLayout.SOUTH);

        return panelTrx;
    }

    private void updateTabelTransaksi() {
        modelTransaksi.setRowCount(0);
        String keyword = txtCariTransaksi.getText().toLowerCase().trim();
        
        long totalCash = 0;
        long totalQRIS = 0;
        long totalKeseluruhan = 0;
        
        for (BookingData booking : seluruhBookingData) {
            String status = booking.getStatusBayar();
            if (status != null && status.startsWith("Sudah Bayar")) {
                // Filter berdasarkan nama pelanggan
                if (!keyword.isEmpty() && !booking.getNamaPelanggan().toLowerCase().contains(keyword)) {
                    continue;
                }
                
                // Tentukan metode pembayaran
                String metode = "Lunas";
                if (status.contains("Cash")) {
                    metode = "Cash";
                    totalCash += HARGA_PER_SLOT;
                } else if (status.contains("QRIS")) {
                    metode = "QRIS";
                    totalQRIS += HARGA_PER_SLOT;
                } else {
                    metode = "Cash"; // Default jika status lunas saja
                    totalCash += HARGA_PER_SLOT;
                }
                
                totalKeseluruhan += HARGA_PER_SLOT;
                
                modelTransaksi.addRow(new Object[]{
                    "TRX-" + String.format("%04d", booking.getId()),
                    booking.getCreatedAt(),
                    booking.getNamaPelanggan(),
                    booking.getNamaLapangan(),
                    booking.getHari(),
                    booking.getJamSlot(),
                    metode,
                    "Rp " + String.format("%,d", HARGA_PER_SLOT)
                });
            }
        }
        
        lblTotalTunai.setText("Total Tunai (Cash): Rp " + String.format("%,d", totalCash));
        lblTotalQRIS.setText("Total QRIS: Rp " + String.format("%,d", totalQRIS));
        lblTotalPendapatan.setText("Total Pendapatan: Rp " + String.format("%,d", totalKeseluruhan));
    }

    private void bukaDialogPembayaran() {
        if (slotTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silahkan pilih jadwal lapangan futsal terlebih dahulu!");
            return;
        }

        String hariPilihan = (String) cbPilihHari.getSelectedItem();
        String namaCust = JOptionPane.showInputDialog(this, "Masukkan Nama Pelanggan / Team:");
        if (namaCust == null || namaCust.trim().isEmpty()) return;

        // Pilihan Metode Pembayaran
        String[] metode = {"Cash", "QRIS (Digital)"};
        String pilihan = (String) JOptionPane.showInputDialog(this, "Pilih Metode Pembayaran:", 
                         "Metode Pembayaran", JOptionPane.QUESTION_MESSAGE, null, metode, metode[0]);
        
        if (pilihan == null) return;

        JDialog dialogBayar = new JDialog(this, "Konfirmasi Pembayaran: " + pilihan, true);
        dialogBayar.setSize(400, 500);
        dialogBayar.setLocationRelativeTo(this);
        dialogBayar.setLayout(new BorderLayout(10, 10));

        // Panel Info Atas
        JPanel panelInfo = new JPanel(new GridLayout(4, 1, 5, 5));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelInfo.add(new JLabel("Pelanggan: " + namaCust));
        panelInfo.add(new JLabel("Hari: " + hariPilihan));
        panelInfo.add(new JLabel("Total Tagihan: Rp " + String.format("%,d", totalHarga)));

        // Panel Tengah (Visualisasi QR atau Teks)
        JPanel panelTengah = new JPanel(new BorderLayout());
        if (pilihan.equals("QRIS (Digital)")) {
            JPanel panelQR = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(Color.BLACK);
                    g.drawRect(120, 20, 150, 150);
                    g.fillRect(130, 30, 40, 40);
                    g.fillRect(220, 30, 40, 40);
                    g.fillRect(130, 120, 40, 40);
                    g.drawString("SCAN UNTUK BAYAR", 140, 200);
                }
            };
            panelQR.setPreferredSize(new Dimension(400, 220));
            panelTengah.add(panelQR, BorderLayout.CENTER);
        } else {
            JLabel lblCash = new JLabel("Metode: Pembayaran Tunai (Cash)", SwingConstants.CENTER);
            lblCash.setFont(new Font("SansSerif", Font.BOLD, 14));
            panelTengah.add(lblCash, BorderLayout.CENTER);
        }

        // Tombol Konfirmasi Final
        JButton btnKonfirmasi = new JButton("KONFIRMASI PEMBAYARAN");
        btnKonfirmasi.setBackground(COLOR_SELECTED);
        btnKonfirmasi.addActionListener(ev -> {
            try {
                String status = (pilihan.equals("Cash")) ? "Sudah Bayar (Cash)" : "Sudah Bayar (QRIS)";
                List<String> slotsDitransaksikan = new ArrayList<>(slotTerpilih);
                int totalHargaTransaksional = totalHarga;
                
                for (String slot : slotTerpilih) {
                    String[] splitData = slot.split(" \\| ");
                    String lapangan = splitData[1];
                    String jam = splitData[2];
                    repo.simpan(new BookingData(hariPilihan, lapangan, jam, namaCust, status));
                }
                
                JOptionPane.showMessageDialog(dialogBayar, "Pembayaran via " + pilihan + " berhasil!");
                slotTerpilih.clear();
                totalHarga = 0;
                lblTotalHarga.setText("Total: Rp 0");
                dialogBayar.dispose();
                refreshAplikasi();
                
                // Cari data booking dari database yang baru saja tersimpan untuk mendapatkan timestamp asli
                List<BookingData> bookingsDitransaksikan = new ArrayList<>();
                for (String slot : slotsDitransaksikan) {
                    String[] splitData = slot.split(" \\| ");
                    String lapangan = splitData[1];
                    String jam = splitData[2];
                    for (BookingData b : seluruhBookingData) {
                        if (b.getNamaPelanggan().equalsIgnoreCase(namaCust) &&
                            b.getHari().equalsIgnoreCase(hariPilihan) &&
                            b.getNamaLapangan().equalsIgnoreCase(lapangan) &&
                            b.getJamSlot().equalsIgnoreCase(jam)) {
                            bookingsDitransaksikan.add(b);
                            break;
                        }
                    }
                }
                
                // Tampilkan Struk setelah dialog pembayaran ditutup dan aplikasi di-refresh
                tampilkanStruk(namaCust, hariPilihan, pilihan, bookingsDitransaksikan, totalHargaTransaksional);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogBayar, "Gagal: " + ex.getMessage());
            }
        });

        dialogBayar.add(panelInfo, BorderLayout.NORTH);
        dialogBayar.add(panelTengah, BorderLayout.CENTER);
        dialogBayar.add(btnKonfirmasi, BorderLayout.SOUTH);
        dialogBayar.setVisible(true);
    }

    private void tampilkanStruk(String namaCust, String hariPilihan, String metode, List<BookingData> bookings, int total) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         ⚽ FUTSAL ARENA XXI ⚽          \n");
        sb.append("      XXI Style Cashier Pro System      \n");
        sb.append("========================================\n");
        
        // Ambil waktu transaksi dari database (created_at)
        String waktuSkrg;
        if (bookings != null && !bookings.isEmpty()) {
            waktuSkrg = bookings.get(0).getCreatedAt();
        } else {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            waktuSkrg = sdf.format(new java.util.Date());
        }
        
        sb.append("Waktu Transaksi : ").append(waktuSkrg).append("\n");
        sb.append("Pelanggan       : ").append(namaCust).append("\n");
        sb.append("Hari            : ").append(hariPilihan).append("\n");
        sb.append("Metode Bayar    : ").append(metode).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Detail Item:\n");
        
        int itemNo = 1;
        for (BookingData b : bookings) {
            sb.append(String.format(" %d. %s\n    Slot: %s | Rp %,d\n", itemNo++, b.getNamaLapangan(), b.getJamSlot(), HARGA_PER_SLOT));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL BAYAR     : Rp %,d\n", total));
        sb.append("========================================\n");
        sb.append("      Terima Kasih Atas Kunjungan       \n");
        sb.append("  Selamat Bertanding & Jaga Sportivitas \n");
        sb.append("========================================\n");

        String strukText = sb.toString();

        JDialog dialogStruk = new JDialog(this, "Struk Pembayaran", true);
        dialogStruk.setSize(380, 520);
        dialogStruk.setLocationRelativeTo(this);
        dialogStruk.setLayout(new BorderLayout(10, 10));
        dialogStruk.getContentPane().setBackground(PANEL_DARK);

        JTextArea taStruk = new JTextArea(strukText);
        taStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        taStruk.setBackground(new Color(245, 245, 220)); 
        taStruk.setForeground(Color.BLACK);
        taStruk.setEditable(false);
        taStruk.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JScrollPane spStruk = new JScrollPane(taStruk);
        dialogStruk.add(spStruk, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelTombol.setBackground(PANEL_DARK);

        JButton btnSimpan = new JButton("Simpan Struk (TXT)");
        btnSimpan.setBackground(COLOR_AVAILABLE);
        btnSimpan.setForeground(TEXT_LIGHT);
        btnSimpan.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSimpan.addActionListener(e -> {
            try {
                String filename = "Struk_" + namaCust.replaceAll("[^a-zA-Z0-9]", "_") + "_" + System.currentTimeMillis() + ".txt";
                java.io.File fileStruk = new java.io.File(filename);
                try (java.io.FileWriter fw = new java.io.FileWriter(fileStruk)) {
                    fw.write(strukText);
                }
                JOptionPane.showMessageDialog(dialogStruk, "Struk berhasil disimpan di:\n" + fileStruk.getAbsolutePath(), "Sukses Simpan", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogStruk, "Gagal menyimpan struk: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnTutup = new JButton("Tutup");
        btnTutup.setBackground(COLOR_BOOKED);
        btnTutup.setForeground(TEXT_LIGHT);
        btnTutup.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTutup.addActionListener(e -> dialogStruk.dispose());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnTutup);
        dialogStruk.add(panelTombol, BorderLayout.SOUTH);

        dialogStruk.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FutsalCinemaKasir().setVisible(true));
    }
}