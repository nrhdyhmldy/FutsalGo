import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;

public class HalamanJadwal extends JPanel {
    private Main main;
    private JTextField txtTanggal;
    private JComboBox<Lapangan> cbLapangan;
    private JPanel panelJam;
    private JLabel lblStatus;
    private int nomorPemuatan = 0;

    public HalamanJadwal(Main main) {
        this.main = main;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtTanggal = new JTextField(LocalDate.now().toString(), 10);
        cbLapangan = new JComboBox<>(new Lapangan[]{new LapanganVinyl(), new LapanganSintetis()});
        JButton btnCek = new JButton("Cek Jadwal");

        panelAtas.add(new JLabel("Tanggal (YYYY-MM-DD):"));
        panelAtas.add(txtTanggal);
        panelAtas.add(new JLabel("Lapangan:"));
        panelAtas.add(cbLapangan);
        panelAtas.add(btnCek);

        panelJam = new JPanel(new GridLayout(3, 5, 8, 8));
        lblStatus = new JLabel("Memuat jadwal...");

        add(panelAtas, BorderLayout.NORTH);
        add(panelJam, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        btnCek.addActionListener(e -> muatJadwal());
        cbLapangan.addActionListener(e -> muatJadwal());
    }

    public void muatJadwal() {
        nomorPemuatan++;
        Lapangan lap = (Lapangan) cbLapangan.getSelectedItem();
        String tanggal = txtTanggal.getText().trim();

        panelJam.removeAll();
        panelJam.revalidate();
        panelJam.repaint();
        lblStatus.setText("Memuat jadwal dari database...");
        lblStatus.setToolTipText(null);

        new MuatJadwalThread(this, tanggal, lap.nama, nomorPemuatan).start();
    }

    public void tampilkanJadwal(int nomor, List<Integer> terisi, String pesanError) {
        if (nomor != nomorPemuatan) return;

        panelJam.removeAll();
        if (terisi == null) {
            lblStatus.setText("Gagal memuat jadwal.");
            lblStatus.setToolTipText(pesanError);
            panelJam.revalidate();
            panelJam.repaint();
            return;
        }

        Lapangan lap = (Lapangan) cbLapangan.getSelectedItem();
        String tanggal = txtTanggal.getText().trim();

        for (int jam = 8; jam <= 22; jam++) {
            JButton btnJam = new JButton(String.format("%02d:00", jam));
            if (terisi.contains(jam)) {
                btnJam.setEnabled(false);
                btnJam.setText(String.format("%02d:00 (Terisi)", jam));
                btnJam.setBackground(new Color(255, 200, 200));
            } else {
                final int jamDipilih = jam;
                btnJam.setBackground(new Color(200, 255, 200));
                btnJam.addActionListener(e -> main.bukaFormBooking(lap, tanggal, jamDipilih));
            }
            panelJam.add(btnJam);
        }

        lblStatus.setText("Pilih jam yang tersedia (hijau) untuk booking.");
        panelJam.revalidate();
        panelJam.repaint();
    }
}