package util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import dao.DatabaseConnection;
import dao.UserDAO;
import model.User;

/**
 * Alat diagnosa login (dijalankan dari terminal, bukan bagian GUI).
 * Pemakaian: java -cp "out;lib/*" siujian.util.CekLogin admin admin123
 */
public class CekLogin {

    public static void main(String[] args) throws Exception {
        String username = args.length > 0 ? args[0] : "admin";
        String password = args.length > 1 ? args[1] : "admin123";

        System.out.println("== 1. Koneksi ==");
        System.out.println("Folder kerja   : " + new java.io.File(".").getAbsolutePath());
        System.out.println("db.properties  : " + (new java.io.File("db.properties").exists() ? "ditemukan" : "TIDAK ditemukan (pakai default)"));
        Connection c = DatabaseConnection.getInstance().getConnection();
        DatabaseMetaData md = c.getMetaData();
        System.out.println("URL            : " + md.getURL());
        System.out.println("Server         : " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion());
        System.out.println("Driver         : " + md.getDriverName() + " " + md.getDriverVersion());
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT DATABASE(), @@port")) {
            rs.next();
            System.out.println("Database aktif : " + rs.getString(1) + " (port " + rs.getString(2) + ")");
        }

        System.out.println("\n== 2. Isi tabel users ==");
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_user, username, role, CHAR_LENGTH(password_hash) AS pj FROM users")) {
            while (rs.next()) {
                System.out.println("  " + rs.getInt(1) + " | [" + rs.getString(2) + "] | " + rs.getString(3)
                        + " | panjang hash " + rs.getInt(4));
            }
        }

        System.out.println("\n== 3. Cari user [" + username + "] lewat UserDAO ==");
        User u = new UserDAO().findByUsername(username);
        if (u == null) {
            System.out.println("  TIDAK ditemukan oleh UserDAO.");
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM users u LEFT JOIN mahasiswa m ON m.id_user=u.id_user "
                    + "LEFT JOIN dosen d ON d.id_user=u.id_user WHERE u.username=?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    System.out.println("  Query langsung menemukan " + rs.getInt(1) + " baris.");
                }
            }
            return;
        }
        String hash = u.getPasswordHash();
        System.out.println("  Ditemukan: " + u.getNama() + " (" + u.getRole() + ")");
        System.out.println("  Hash       : " + hash);
        System.out.println("  Panjang    : " + (hash == null ? 0 : hash.length()));

        System.out.println("\n== 4. Cek password ==");
        System.out.println("  Password diuji : [" + password + "] (" + password.length() + " karakter)");
        System.out.println("  Hasil verify   : " + PasswordUtil.verify(password, hash));
        String baru = PasswordUtil.hash(password);
        System.out.println("  Uji hash baru  : " + PasswordUtil.verify(password, baru));
    }
}
