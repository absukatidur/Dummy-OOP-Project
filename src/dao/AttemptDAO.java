package dao;

import config.DatabaseConnection;
import model.Attempt;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AttemptDAO {

    // MEMULAI UJIAN
    public Attempt mulaiAttempt(int idMahasiswa, int idQuiz) {

        String sqlQuiz = """
            SELECT q.durasi
            FROM quizzes q
            JOIN mahasiswa_matkul mm
                ON q.id_matkul = mm.id_matkul
            WHERE q.id_quiz = ?
              AND mm.id_mahasiswa = ?
              AND q.status = 'PUBLISHED'
        """;

        String sqlAttempt = """
            INSERT INTO attempts
            (id_mahasiswa, id_quiz, waktu_mulai,
             batas_waktu, status)
            VALUES (?, ?, ?, ?, 'IN_PROGRESS')
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int durasi;

                try (PreparedStatement stmt = conn.prepareStatement(sqlQuiz)) {
                    stmt.setInt(1, idQuiz);
                    stmt.setInt(2, idMahasiswa);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return null;
                        }

                        durasi = rs.getInt("durasi");
                    }
                }

                LocalDateTime mulai = LocalDateTime.now();
                LocalDateTime batas = mulai.plusMinutes(durasi);

                int idAttempt;

                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlAttempt, Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setInt(1, idMahasiswa);
                    stmt.setInt(2, idQuiz);
                    stmt.setTimestamp(3, Timestamp.valueOf(mulai));
                    stmt.setTimestamp(4, Timestamp.valueOf(batas));

                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                "Gagal membuat data pengerjaan ujian."
                            );
                        }

                        idAttempt = rs.getInt(1);
                    }
                }

                conn.commit();

                return new Attempt(
                    idAttempt, idMahasiswa, idQuiz,
                    mulai, batas, null, 0, "IN_PROGRESS"
                );

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // MENGAMBIL ATTEMPT BERDASARKAN ID
    public Attempt getAttemptById(int idAttempt) {

        String sql = """
            SELECT * FROM attempts
            WHERE id_attempt = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAttempt);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapAttempt(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // MENAMPILKAN RIWAYAT UJIAN MAHASISWA
    public List<Attempt> getAttemptsByMahasiswa(int idMahasiswa) {

        List<Attempt> daftar = new ArrayList<>();

        String sql = """
            SELECT * FROM attempts
            WHERE id_mahasiswa = ?
            ORDER BY waktu_mulai DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMahasiswa);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapAttempt(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENYELESAIKAN UJIAN
    public boolean selesaikanAttempt(int idAttempt, double nilai) {
        return updateStatusAttempt(idAttempt, nilai, "SUBMITTED");
    }

    // MENANDAI UJIAN YANG WAKTUNYA HABIS
    public boolean tandaiWaktuHabis(int idAttempt, double nilai) {
        return updateStatusAttempt(idAttempt, nilai, "TIME_UP");
    }

    // MEMPERBARUI STATUS DAN NILAI ATTEMPT
    private boolean updateStatusAttempt(
            int idAttempt, double nilai, String status) {

        if (nilai < 0 || nilai > 100) {
            return false;
        }

        String sql = """
            UPDATE attempts
            SET nilai = ?,
                status = ?,
                waktu_selesai = NOW()
            WHERE id_attempt = ?
              AND status = 'IN_PROGRESS'
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, nilai);
            stmt.setString(2, status);
            stmt.setInt(3, idAttempt);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENGUBAH DATA RESULTSET MENJADI OBJEK ATTEMPT
    private Attempt mapAttempt(ResultSet rs) throws SQLException {

        Timestamp selesai = rs.getTimestamp("waktu_selesai");

        return new Attempt(
            rs.getInt("id_attempt"),
            rs.getInt("id_mahasiswa"),
            rs.getInt("id_quiz"),
            rs.getTimestamp("waktu_mulai").toLocalDateTime(),
            rs.getTimestamp("batas_waktu").toLocalDateTime(),
            selesai == null ? null : selesai.toLocalDateTime(),
            rs.getDouble("nilai"),
            rs.getString("status")
        );
    }
}
