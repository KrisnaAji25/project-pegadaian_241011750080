package koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pengelola koneksi database MySQL untuk aplikasi Data Pegadaian Barang.
 */
public class Koneksi {

    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?zeroDateTimeBehavior=CONVERT_TO_NULL";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_pegadaian?zeroDateTimeBehavior=CONVERT_TO_NULL";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static boolean initialized = false;

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            if (!initialized) {
                initDatabase();
                initialized = true;
            }
            conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(Koneksi.class.getName()).log(Level.SEVERE, "Driver MySQL tidak ditemukan", ex);
        } catch (SQLException e) {
            System.err.println("Koneksi ke database gagal: " + e.getMessage());
        }
        return conn;
    }

    private static void initDatabase() throws SQLException {
        try (Connection serverConn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement st = serverConn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS db_pegadaian");
            st.executeUpdate("USE db_pegadaian");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS tb_user ("
                    + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                    + "username VARCHAR(50) NOT NULL UNIQUE, "
                    + "password VARCHAR(50) NOT NULL"
                    + ")");
            st.executeUpdate("INSERT IGNORE INTO tb_user (username, password) VALUES ('admin', 'admin'), ('petugas', '12345')");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS tb_gadai ("
                    + "no_gadai VARCHAR(20) NOT NULL PRIMARY KEY, "
                    + "nama_nasabah VARCHAR(100) NOT NULL, "
                    + "nama_barang VARCHAR(100) NOT NULL, "
                    + "kategori VARCHAR(50) NOT NULL, "
                    + "nilai_pinjaman BIGINT NOT NULL, "
                    + "tgl_gadai DATE NOT NULL, "
                    + "status VARCHAR(20) NOT NULL, "
                    + "keterangan TEXT"
                    + ")");
        }
    }
}
