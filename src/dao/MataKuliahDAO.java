package dao;

import config.DatabaseConnection;
import model.MataKuliah;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahDAO {

    // MENAMBAHKAN MATA KULIAH
    public boolean tambahMataKuliah(MataKuliah matkul) {

        String sql = """
            INSERT INTO mata_kuliah
            (id_dosen, kode_matkul, nama_matkul)
            VALUES (?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, matkul.getIdDosen());
            stmt.setString(2, matkul.getKodeMatkul());
            stmt.setString(3, matkul.getNamaMatkul());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENAMPILKAN SEMUA MATA KULIAH
    public List<MataKuliah> getAllMataKuliah() {

        List<MataKuliah> daftar = new ArrayList<>();

        String sql = "SELECT * FROM mata_kuliah";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                daftar.add(new MataKuliah(
                    rs.getInt("id_matkul"),
                    rs.getInt("id_dosen"),
                    rs.getString("kode_matkul"),
                    rs.getString("nama_matkul")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENAMPILKAN MATA KULIAH BERDASARKAN DOSEN
    public List<MataKuliah> getMataKuliahByDosen(int idDosen) {

        List<MataKuliah> daftar = new ArrayList<>();

        String sql = """
            SELECT * FROM mata_kuliah
            WHERE id_dosen = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idDosen);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    daftar.add(new MataKuliah(
                        rs.getInt("id_matkul"),
                        rs.getInt("id_dosen"),
                        rs.getString("kode_matkul"),
                        rs.getString("nama_matkul")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENGUBAH DATA MATA KULIAH
    public boolean updateMataKuliah(MataKuliah matkul) {

        String sql = """
            UPDATE mata_kuliah
            SET id_dosen = ?, kode_matkul = ?, nama_matkul = ?
            WHERE id_matkul = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, matkul.getIdDosen());
            stmt.setString(2, matkul.getKodeMatkul());
            stmt.setString(3, matkul.getNamaMatkul());
            stmt.setInt(4, matkul.getIdMatkul());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENGHAPUS MATA KULIAH
    public boolean hapusMataKuliah(int idMatkul) {

        String sql = """
            DELETE FROM mata_kuliah
            WHERE id_matkul = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMatkul);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
