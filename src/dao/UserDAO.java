package dao;

import config.DatabaseConnection;
import model.User;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class UserDAO {

    // LOGIN PENGGUNA
    public User login(String username, String password) {

        String sql = """
            SELECT u.id_user, u.nama, u.username, u.password,
                   a.id_user AS admin_id,
                   d.id_user AS dosen_id,
                   m.id_user AS mahasiswa_id
            FROM users u
            LEFT JOIN admin a ON u.id_user = a.id_user
            LEFT JOIN dosen d ON u.id_user = d.id_user
            LEFT JOIN mahasiswa m ON u.id_user = m.id_user
            WHERE u.username = ? AND u.password = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    int id = rs.getInt("id_user");
                    String nama = rs.getString("nama");
                    String user = rs.getString("username");
                    String pass = rs.getString("password");

                    if (rs.getObject("admin_id") != null) {
                        return new Admin(id, nama, user, pass);
                    }

                    if (rs.getObject("dosen_id") != null) {
                        return new Dosen(id, nama, user, pass);
                    }

                    if (rs.getObject("mahasiswa_id") != null) {
                        return new Mahasiswa(id, nama, user, pass);
                    }
                }
            }
            }
        } catch (SQLException e) {
            System.out.println("Login gagal!");
            e.printStackTrace();
        }

        return null;
    }

    // MENAMBAHKAN AKUN PENGGUNA
    public boolean tambahUser(String nama, String username,
                              String password, String role) {

        String sqlUser = """
            INSERT INTO users (nama, username, password)
            VALUES (?, ?, ?)
        """;

        String sqlRole;

        switch (role.toUpperCase()) {
            case "ADMIN":
                sqlRole = "INSERT INTO admin (id_user) VALUES (?)";
                break;

            case "DOSEN":
                sqlRole = "INSERT INTO dosen (id_user) VALUES (?)";
                break;

            case "MAHASISWA":
                sqlRole = "INSERT INTO mahasiswa (id_user) VALUES (?)";
                break;

            default:
                System.out.println("Role tidak valid!");
                return false;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int idUser;

                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlUser, Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setString(1, nama);
                    stmt.setString(2, username);
                    stmt.setString(3, password);

                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            idUser = rs.getInt(1);
                        } else {
                            throw new SQLException(
                                "Gagal mendapatkan ID pengguna."
                            );
                        }
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlRole)) {
                    stmt.setInt(1, idUser);
                    stmt.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Gagal menambahkan pengguna!");
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Koneksi database gagal!");
            e.printStackTrace();
            return false;
        }
    }
}
