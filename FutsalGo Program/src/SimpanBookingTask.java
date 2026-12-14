import java.sql.SQLException;
import javax.swing.SwingUtilities;

public class SimpanBookingTask implements Runnable{
    private HalamanBooking halaman;
    private Booking booking;

    public SimpanBookingTask(HalamanBooking halaman, Booking booking){
        this.halaman = halaman;
        this.booking = booking;
    }

    @Override
    public void run(){
        try{
            int id = BookingDAO.simpanBooking(booking);
            SwingUtilities.invokeLater(() -> halaman.tampilkanHasil(id, null));
        } catch (SQLException e){
            SwingUtilities.invokeLater(() -> halaman.tampilkanHasil(0, e.getMessage()));
        }
    }
}
