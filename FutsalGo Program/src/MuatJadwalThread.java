import java.sql.SQLException;
import java.util.List;
import javax.swing.SwingUtilities;

public class MuatJadwalThread extends Thread {
    private HalamanJadwal halaman;
    private String tanggal;
    private String namaLapangan;
    private int nomor;

    public MuatJadwalThread(HalamanJadwal halaman, String tanggal, String namaLapangan, int nomor) {
        this.halaman = halaman;
        this.tanggal = tanggal;
        this.namaLapangan = namaLapangan;
        this.nomor = nomor;
    }

    @Override
    public void run(){
        try{
            List<Integer> terisi = BookingDAO.getJamTerisi(tanggal, namaLapangan);
            SwingUtilities.invokeLater(() -> halaman.tampilkanJadwal(nomor, terisi, null));
        } catch (SQLException e){
            SwingUtilities.invokeLater(() -> halaman.tampilkanJadwal(nomor, null, e.getMessage()));
        }
    }
}
