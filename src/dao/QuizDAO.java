package dao;

import config.DatabaseConnection;
import model.Quiz;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizDAO {

    // MENAMBAHKAN UJIAN
    public boolean tambahQuiz(Quiz quiz) {

        String sql = """
            INSERT INTO quizzes
            (id_matkul, judul, deskripsi, durasi, status)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quiz.getIdMatkul());
            stmt.setString(2, quiz.getJudul());
            stmt.setString(3, quiz.getDeskripsi());
            stmt.setInt(4, quiz.getDurasi());
            stmt.setString(5, quiz.getStatus());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENAMPILKAN SEMUA UJIAN
    public List<Quiz> getAllQuiz() {

        List<Quiz> daftar = new ArrayList<>();

        String sql = "SELECT * FROM quizzes";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                daftar.add(new Quiz(
                    rs.getInt("id_quiz"),
                    rs.getInt("id_matkul"),
                    rs.getString("judul"),
                    rs.getString("deskripsi"),
                    rs.getInt("durasi"),
                    rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENAMPILKAN UJIAN BERDASARKAN MATA KULIAH
    public List<Quiz> getQuizByMataKuliah(int idMatkul) {

        List<Quiz> daftar = new ArrayList<>();

        String sql = """
            SELECT * FROM quizzes
            WHERE id_matkul = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMatkul);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    daftar.add(new Quiz(
                        rs.getInt("id_quiz"),
                        rs.getInt("id_matkul"),
                        rs.getString("judul"),
                        rs.getString("deskripsi"),
                        rs.getInt("durasi"),
                        rs.getString("status")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENGUBAH INFORMASI UJIAN
    public boolean updateQuiz(Quiz quiz) {

        String sql = """
            UPDATE quizzes
            SET id_matkul = ?, judul = ?, deskripsi = ?,
                durasi = ?, status = ?
            WHERE id_quiz = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quiz.getIdMatkul());
            stmt.setString(2, quiz.getJudul());
            stmt.setString(3, quiz.getDeskripsi());
            stmt.setInt(4, quiz.getDurasi());
            stmt.setString(5, quiz.getStatus());
            stmt.setInt(6, quiz.getIdQuiz());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENGUBAH STATUS UJIAN
    public boolean updateStatusQuiz(int idQuiz, String status) {

        if (!status.equals("DRAFT") && !status.equals("PUBLISHED")) {
            return false;
        }

        String sql = """
            UPDATE quizzes
            SET status = ?
            WHERE id_quiz = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, idQuiz);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENGHAPUS UJIAN
    public boolean hapusQuiz(int idQuiz) {

        String sql = """
            DELETE FROM quizzes
            WHERE id_quiz = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idQuiz);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
