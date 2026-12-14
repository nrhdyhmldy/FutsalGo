import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // Ubah "2026-12-20" (String) jadi java.sql.Date
    private static Date keSqlDate(String tanggal) throws SQLException {
        try {
            return Date.valueOf(tanggal.trim());
        } catch (IllegalArgumentException e) {
            throw new SQLException("Format tanggal salah. Gunakan YYYY-MM-DD, contoh 2026-12-20.");
        }
    }

    public static List<Integer> getJamTerisi(String tanggal, String namaLapangan) throws SQLException {
        List<Integer> terisi = new ArrayList<>();
        String sql = "SELECT jam_mulai, durasi FROM booking WHERE lapangan = ? AND tanggal = ?";

        try (Connection con = DatabaseHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, namaLapangan);
            ps.setDate(2, keSqlDate(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int mulai = rs.getInt("jam_mulai");
                    int durasi = rs.getInt("durasi");
                    for (int jam = mulai; jam < mulai + durasi; jam++) {
                        if (!terisi.contains(jam)) {
                            terisi.add(jam);
                        }
                    }
                }
            }
        }
        return terisi;
    }

    public static boolean isJamKosong(String tanggal, String namaLapangan, int jamMulai, int durasi)
            throws SQLException {
        List<Integer> terisi = getJamTerisi(tanggal, namaLapangan);
        for (int jam = jamMulai; jam < jamMulai + durasi; jam++) {
            if (terisi.contains(jam)) {
                return false;
            }
        }
        return true;
    }

    public static int simpanBooking(Booking b) throws SQLException {
        if (!isJamKosong(b.tanggal, b.lapangan.nama, b.jamMulai, b.durasi)) {
            throw new SQLException("Jam yang dipilih sudah terisi. Silakan pilih jam lain.");
        }

        String sqlBooking = "INSERT INTO booking (nama_penyewa, no_hp, lapangan, tanggal, jam_mulai, durasi, total_harga) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlOpsi = "INSERT INTO booking_opsi (booking_id, nama_opsi, jumlah, subtotal) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false); // dua tabel harus tersimpan bersamaan
            try {
                int idBooking;

                try (PreparedStatement ps = con.prepareStatement(sqlBooking, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, b.namaPenyewa);
                    ps.setString(2, b.noHp);
                    ps.setString(3, b.lapangan.nama);
                    ps.setDate(4, keSqlDate(b.tanggal));
                    ps.setInt(5, b.jamMulai);
                    ps.setInt(6, b.durasi);
                    ps.setInt(7, b.hitungTotal());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mendapatkan ID booking.");
                        }
                        idBooking = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlOpsi)) {
                    for (OpsiTambahan opsi : b.opsiTambahan) {
                        ps.setInt(1, idBooking);
                        ps.setString(2, opsi.nama);
                        ps.setInt(3, opsi.jumlah);
                        ps.setInt(4, opsi.hitungSubtotal(b.durasi));
                        ps.executeUpdate();
                    }
                }

                con.commit();
                return idBooking;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public static List<Object[]> getRiwayat() throws SQLException {
        List<Object[]> hasil = new ArrayList<>();
        String sql = "SELECT b.id, b.tanggal, b.jam_mulai, b.durasi, b.nama_penyewa, b.lapangan, b.total_harga, "
                + "GROUP_CONCAT(CONCAT(o.nama_opsi, ' (', o.jumlah, 'x)') SEPARATOR ', ') AS opsi "
                + "FROM booking b LEFT JOIN booking_opsi o ON o.booking_id = b.id "
                + "GROUP BY b.id, b.tanggal, b.jam_mulai, b.durasi, b.nama_penyewa, b.lapangan, b.total_harga "
                + "ORDER BY b.id DESC";

        try (Connection con = DatabaseHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int jam = rs.getInt("jam_mulai");
                int durasi = rs.getInt("durasi");
                String jadwal = rs.getString("tanggal") + " | "
                        + String.format("%02d:00-%02d:00", jam, jam + durasi);
                String opsi = rs.getString("opsi");
                if (opsi == null) {
                    opsi = "-";
                }
                hasil.add(new Object[] {
                        rs.getInt("id"),
                        jadwal,
                        rs.getString("nama_penyewa"),
                        rs.getString("lapangan"),
                        opsi,
                        "Rp" + String.format("%,d", rs.getInt("total_harga"))
                });
            }
        }
        return hasil;
    }
}
