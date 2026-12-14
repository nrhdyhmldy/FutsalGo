import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHelper {
    // Default XAMPP: user root, password kosong
    private static final String URL = "jdbc:mysql://localhost:3306/futsal_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL tidak ditemukan. Pastikan mysql-connector-j.jar ada di folder lib.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}