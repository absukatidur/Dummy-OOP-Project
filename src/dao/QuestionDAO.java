package dao;

import config.DatabaseConnection;
import model.Question;
import model.PilihanGanda;
import model.BenarSalah;
import model.QuestionOption;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    // MENAMBAHKAN SOAL BESERTA PILIHAN JAWABAN
    public boolean tambahQuestion(Question question,
                                  List<QuestionOption> options) {

        String sqlQuestion = """
            INSERT INTO questions (id_quiz, pertanyaan, tipe_soal)
            VALUES (?, ?, ?)
        """;

        String sqlOption = """
            INSERT INTO question_options
            (id_question, teks_pilihan, is_correct)
            VALUES (?, ?, ?)
        """;

        if (options == null || options.isEmpty()) {
            return false;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int idQuestion;

                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlQuestion, Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setInt(1, question.getIdQuiz());
                    stmt.setString(2, question.getPertanyaan());
                    stmt.setString(3, question.getTipeSoal());

                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            idQuestion = rs.getInt(1);
                        } else {
                            throw new SQLException("ID soal gagal dibuat.");
                        }
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlOption)) {

                    for (QuestionOption option : options) {
                        stmt.setInt(1, idQuestion);
                        stmt.setString(2, option.getTeksPilihan());
                        stmt.setBoolean(3, option.isCorrect());
                        stmt.addBatch();
                    }

                    stmt.executeBatch();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENAMPILKAN SOAL BERDASARKAN UJIAN
    public List<Question> getQuestionsByQuiz(int idQuiz) {

        List<Question> daftar = new ArrayList<>();

        String sql = """
            SELECT * FROM questions
            WHERE id_quiz = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idQuiz);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    int idQuestion = rs.getInt("id_question");
                    String pertanyaan = rs.getString("pertanyaan");
                    String tipe = rs.getString("tipe_soal");

                    if (tipe.equals("PILIHAN_GANDA")) {

                        List<String> pilihan = new ArrayList<>();

                        String sqlPilihan = """
                            SELECT teks_pilihan
                            FROM question_options
                            WHERE id_question = ?
                        """;

                        try (PreparedStatement stmtPilihan =
                                conn.prepareStatement(sqlPilihan)) {

                            stmtPilihan.setInt(1, idQuestion);

                            try (ResultSet rsPilihan =
                                    stmtPilihan.executeQuery()) {

                                while (rsPilihan.next()) {
                                    pilihan.add(
                                        rsPilihan.getString("teks_pilihan")
                                    );
                                }
                            }
                        }

                        daftar.add(new PilihanGanda(
                            idQuestion, idQuiz, pertanyaan, pilihan
                        ));

                    } else if (tipe.equals("BENAR_SALAH")) {

                        daftar.add(new BenarSalah(
                            idQuestion, idQuiz, pertanyaan
                        ));
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENAMPILKAN PILIHAN JAWABAN BESERTA KUNCI JAWABAN
    // Gunakan untuk kebutuhan dosen dan penilaian otomatis.
    public List<QuestionOption> getOptionsByQuestion(int idQuestion) {

        List<QuestionOption> daftar = new ArrayList<>();

        String sql = """
            SELECT * FROM question_options
            WHERE id_question = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idQuestion);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    daftar.add(new QuestionOption(
                        rs.getInt("id_option"),
                        rs.getInt("id_question"),
                        rs.getString("teks_pilihan"),
                        rs.getBoolean("is_correct")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENAMPILKAN PILIHAN JAWABAN UNTUK MAHASISWA
    // Kunci jawaban tidak disertakan.
    public List<QuestionOption> getOptionsForStudent(int idQuestion) {

        List<QuestionOption> daftar = new ArrayList<>();

        String sql = """
            SELECT id_option, id_question, teks_pilihan
            FROM question_options
            WHERE id_question = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idQuestion);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    daftar.add(new QuestionOption(
                        rs.getInt("id_option"),
                        rs.getInt("id_question"),
                        rs.getString("teks_pilihan"),
                        false
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENGUBAH PERTANYAAN
    public boolean updateQuestion(int idQuestion, String pertanyaan) {

        String sql = """
            UPDATE questions
            SET pertanyaan = ?
            WHERE id_question = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pertanyaan);
            stmt.setInt(2, idQuestion);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENGHAPUS SOAL
    public boolean hapusQuestion(int idQuestion) {
        String checkSql = "SELECT COUNT(*) FROM answers WHERE id_question = ?";
        String deleteOptionsSql = "DELETE FROM question_options WHERE id_question = ?";
        String deleteQuestionSql = "DELETE FROM questions WHERE id_question = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                    check.setInt(1, idQuestion);
                    try (ResultSet rs = check.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            conn.rollback();
                            return false; // Lindungi riwayat jawaban mahasiswa.
                        }
                    }
                }
                try (PreparedStatement options = conn.prepareStatement(deleteOptionsSql)) {
                    options.setInt(1, idQuestion);
                    options.executeUpdate();
                }
                int deleted;
                try (PreparedStatement question = conn.prepareStatement(deleteQuestionSql)) {
                    question.setInt(1, idQuestion);
                    deleted = question.executeUpdate();
                }
                conn.commit();
                return deleted > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
