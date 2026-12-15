import java.sql.SQLException;
import java.util.List;
import javax.swing.SwingUtilities;
public class MuatRiwayatThread extends Thread {
    private HalamanRiwayatTransaksi halaman;
    private int nomor;

    public MuatRiwayatThread(HalamanRiwayatTransaksi halaman, int nomor){
        this.halaman = halaman;
        this.nomor = nomor;
    }

    @Override
    public void run(){
        try{
            List<Object[]> data = BookingDAO.getRiwayat();
            SwingUtilities.invokeLater(() -> halaman.tampilkanRiwayat(nomor, data, null));
        } catch (SQLException e){
            SwingUtilities.invokeLater(() -> halaman. tampilkanRiwayat(nomor, null, e.getMessage()));
        }
    }


}
