package dao;

import config.DatabaseConnection;
import model.Answer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnswerDAO {

    // MENYIMPAN ATAU MEMPERBARUI JAWABAN MAHASISWA
    public boolean simpanAnswer(Answer answer) {

        String sql = """
            INSERT INTO answers
            (id_attempt, id_question, id_option)
            SELECT a.id_attempt, q.id_question, qo.id_option
            FROM attempts a
            JOIN questions q
                ON q.id_question = ?
               AND q.id_quiz = a.id_quiz
            LEFT JOIN question_options qo
                ON qo.id_option = ?
               AND qo.id_question = q.id_question
            WHERE a.id_attempt = ?
              AND a.status = 'IN_PROGRESS'
              AND (? IS NULL OR qo.id_option IS NOT NULL)
            ON DUPLICATE KEY UPDATE
                id_option = VALUES(id_option)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, answer.getIdQuestion());

            if (answer.getIdOption() == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, answer.getIdOption());
            }

            stmt.setInt(3, answer.getIdAttempt());

            if (answer.getIdOption() == null) {
                stmt.setNull(4, Types.INTEGER);
            } else {
                stmt.setInt(4, answer.getIdOption());
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MENGAMBIL JAWABAN BERDASARKAN ATTEMPT
    public List<Answer> getAnswersByAttempt(int idAttempt) {

        List<Answer> daftar = new ArrayList<>();

        String sql = """
            SELECT * FROM answers
            WHERE id_attempt = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAttempt);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    int idOption = rs.getInt("id_option");

                    Integer option = rs.wasNull()
                        ? null
                        : idOption;

                    daftar.add(new Answer(
                        rs.getInt("id_answer"),
                        rs.getInt("id_attempt"),
                        rs.getInt("id_question"),
                        option
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // MENGAMBIL JAWABAN UNTUK SATU SOAL
    public Answer getAnswerByQuestion(int idAttempt, int idQuestion) {

        String sql = """
            SELECT * FROM answers
            WHERE id_attempt = ?
              AND id_question = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAttempt);
            stmt.setInt(2, idQuestion);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    int idOption = rs.getInt("id_option");

                    Integer option = rs.wasNull()
                        ? null
                        : idOption;

                    return new Answer(
                        rs.getInt("id_answer"),
                        rs.getInt("id_attempt"),
                        rs.getInt("id_question"),
                        option
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // MENGHAPUS JAWABAN
    public boolean hapusAnswer(int idAnswer) {

        String sql = """
            DELETE FROM answers
            WHERE id_answer = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAnswer);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
