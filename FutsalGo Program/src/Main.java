import java.awt.*;
import javax.swing.*;

public class Main extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelUtama;
    private HalamanJadwal halamanJadwal;
    private HalamanRiwayatTransaksi halamanRiwayat;
    private HalamanBooking halamanBooking;

    public Main() {
        setTitle("FutsalGo - Booking Lapangan Futsal");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        panelUtama = new JPanel(cardLayout);
        halamanJadwal = new HalamanJadwal(this);
        halamanRiwayat = new HalamanRiwayatTransaksi();
        panelUtama.add(halamanJadwal, "jadwal");
        panelUtama.add(halamanRiwayat, "riwayat");

        JButton btnJadwal = new JButton("Jadwal Lapangan");
        JButton btnRiwayat = new JButton("Riwayat Transaksi");

        JPanel panelMenu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelMenu.add(btnJadwal);
        panelMenu.add(btnRiwayat);

        add(panelMenu, BorderLayout.NORTH);
        add(panelUtama, BorderLayout.CENTER);

        btnJadwal.addActionListener(e -> bukaJadwal());
        btnRiwayat.addActionListener(e -> bukaRiwayat());

        bukaJadwal();
    }

    public void bukaJadwal() {
        cardLayout.show(panelUtama, "jadwal");
        halamanJadwal.muatJadwal();
    }

    public void bukaRiwayat() {
        cardLayout.show(panelUtama, "riwayat");
        halamanRiwayat.muatRiwayat();
    }

    // Dipanggil HalamanJadwal saat jam hijau diklik
    public void bukaFormBooking(Lapangan lap, String tanggal, int jamMulai) {
        if (halamanBooking != null) {
            panelUtama.remove(halamanBooking);
        }
        halamanBooking = new HalamanBooking(lap, tanggal, jamMulai, () -> bukaJadwal());
        panelUtama.add(halamanBooking, "booking");
        panelUtama.revalidate();
        cardLayout.show(panelUtama, "booking");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
