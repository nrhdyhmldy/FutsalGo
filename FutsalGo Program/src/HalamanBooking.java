import java.awt.*;
import javax.swing.*;

public class HalamanBooking extends JPanel {
    // Jam operasional 08:00 s/d 22:00, booking paling lambat selesai 23:00
    private static final int jamTutup = 23;
    private static final int maksDurasi = 5;

    // Harga opsi tambahan
    private static final int hargaWasit = 50000; // per jam
    private static final int hargaBola = 25000; // per sesi
    private static final int hargaSepatu = 15000; // per pasang

    private Runnable onKembali;
    private Lapangan lap;
    private String tanggal;
    private int jamMulai;

    private JTextField txtNama;
    private JTextField txtNoHp;
    private JSpinner spDurasi;
    private JSpinner spSepatu;
    private JCheckBox chkWasit;
    private JCheckBox chkBola;
    private JCheckBox chkSepatu;
    private JCheckBox chkMember;
    private JLabel lblInfo;
    private JLabel lblTotal;
    private JLabel lblStatus;
    private JButton btnKonfirmasi;

    public HalamanBooking(Lapangan lap, String tanggal, int jamMulai, Runnable onKembali) {
        this.lap = lap;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.onKembali = onKembali;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Bagian tengah: penanda lapangan/tanggal/jam, input penyewa, durasi
        lblInfo = new JLabel();
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtNama = new JTextField(15);
        txtNoHp = new JTextField(15);
        spDurasi = new JSpinner(new SpinnerNumberModel(1, 1, Math.min(maksDurasi, Math.max(1, jamTutup - jamMulai)), 1));

        JPanel panelForm = new JPanel(new GridLayout(0, 2, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Data Booking"));
        panelForm.add(new JLabel("Nama Penyewa:"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("No. HP:"));
        panelForm.add(txtNoHp);
        panelForm.add(new JLabel("Durasi Main (jam):"));
        panelForm.add(spDurasi);

        // Checkbox tambahan
        chkWasit = new JCheckBox("Sewa Wasit (+" + rupiah(hargaWasit) + "/jam)");
        chkBola = new JCheckBox("Sewa Bola (+" + rupiah(hargaBola) + "/sesi)");
        chkSepatu = new JCheckBox("Sewa Sepatu (+" + rupiah(hargaSepatu) + "/pasang)");
        spSepatu = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        spSepatu.setEnabled(false);
        chkMember = new JCheckBox("Pelanggan Member (diskon 10%)");

        JPanel panelSepatu = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelSepatu.add(chkSepatu);
        panelSepatu.add(new JLabel("Jumlah pasang:"));
        panelSepatu.add(spSepatu);

        JPanel panelOpsi = new JPanel(new GridLayout(0, 1, 5, 5));
        panelOpsi.setBorder(BorderFactory.createTitledBorder("Opsi Tambahan"));
        panelOpsi.add(chkWasit);
        panelOpsi.add(chkBola);
        panelOpsi.add(panelSepatu);
        panelOpsi.add(chkMember);

        JPanel panelTengah = new JPanel(new BorderLayout(10, 10));
        panelTengah.add(lblInfo, BorderLayout.NORTH);
        panelTengah.add(panelForm, BorderLayout.CENTER);
        panelTengah.add(panelOpsi, BorderLayout.SOUTH);

        // Bagian bawah: total harga + tombol
        lblTotal = new JLabel();
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 24));
        JButton btnKembali = new JButton("Kembali");
        btnKonfirmasi = new JButton("Konfirmasi Booking");

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.add(btnKembali);
        panelTombol.add(btnKonfirmasi);

        JPanel panelTotal = new JPanel(new BorderLayout());
        panelTotal.add(lblTotal, BorderLayout.WEST);
        panelTotal.add(panelTombol, BorderLayout.EAST);

        lblStatus = new JLabel("Isi data penyewa lalu klik Konfirmasi Booking.");

        JPanel panelBawah = new JPanel(new BorderLayout(10, 5));
        panelBawah.add(panelTotal, BorderLayout.NORTH);
        panelBawah.add(lblStatus, BorderLayout.SOUTH);

        add(panelTengah, BorderLayout.NORTH);
        add(panelBawah, BorderLayout.SOUTH);

        // Total berubah otomatis setiap durasi diubah atau opsi dicentang
        spDurasi.addChangeListener(e -> hitungUlang());
        spSepatu.addChangeListener(e -> hitungUlang());
        chkWasit.addActionListener(e -> hitungUlang());
        chkBola.addActionListener(e -> hitungUlang());
        chkMember.addActionListener(e -> hitungUlang());
        chkSepatu.addActionListener(e -> {
            spSepatu.setEnabled(chkSepatu.isSelected());
            hitungUlang();
        });
        btnKonfirmasi.addActionListener(e -> simpan());
        btnKembali.addActionListener(e -> kembali());

        hitungUlang();
    }

    private Booking buatBooking() {
        Booking b = new Booking();
        b.namaPenyewa = txtNama.getText().trim();
        b.noHp = txtNoHp.getText().trim();
        b.lapangan = lap;
        b.tanggal = tanggal;
        b.jamMulai = jamMulai;
        b.durasi = (int) spDurasi.getValue();

        if (chkWasit.isSelected()) {
            b.opsiTambahan.add(new OpsiTambahan("Wasit", hargaWasit, 1, true));
        }
        if (chkBola.isSelected()) {
            b.opsiTambahan.add(new OpsiTambahan("Bola", hargaBola, 1, false));
        }
        if (chkSepatu.isSelected()) {
            b.opsiTambahan.add(new OpsiTambahan("Sepatu", hargaSepatu, (int) spSepatu.getValue(), false));
        }
        if (chkMember.isSelected()) {
            b.diskon = new DiskonMember();
        }
        return b;
    }

    private void hitungUlang() {
        Booking b = buatBooking();
        lblInfo.setText(lap.nama + " | " + tanggal + " | "
                + String.format("%02d:00-%02d:00", jamMulai, jamMulai + b.durasi));
        lblTotal.setText("Total Harga: " + rupiah(b.hitungTotal()));
    }

    private void simpan() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            lblStatus.setText("Nama penyewa wajib diisi.");
            return;
        }
        if (!noHp.matches("\\+?[0-9]{9,15}")) {
            lblStatus.setText("No. HP tidak valid (9-15 digit angka, contoh 081234567890).");
            return;
        }

        btnKonfirmasi.setEnabled(false);
        lblStatus.setText("Menyimpan booking ke database...");
        lblStatus.setToolTipText(null);

        new Thread(new SimpanBookingTask(this, buatBooking())).start();
    }

    public void tampilkanHasil(int idBooking, String pesanError) {
        btnKonfirmasi.setEnabled(true);
        if (pesanError != null) {
            lblStatus.setText("Gagal menyimpan booking.");
            lblStatus.setToolTipText(pesanError);
            JOptionPane.showMessageDialog(this, pesanError, "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Booking berhasil disimpan. ID Booking: " + idBooking);
        kembali();
    }

    private void kembali() {
        if (onKembali != null) {
            onKembali.run();
        }
    }

    private String rupiah(int nilai) {
        return "Rp" + String.format("%,d", nilai);
    }
}
