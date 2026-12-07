package service;

import dao.AttemptDAO;
import dao.AnswerDAO;
import dao.QuestionDAO;

import model.Attempt;
import model.Answer;
import model.Question;
import model.QuestionOption;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AutoGradingService implements Grading {

    private QuestionDAO questionDAO;
    private AnswerDAO answerDAO;
    private AttemptDAO attemptDAO;

    public AutoGradingService() {
        questionDAO = new QuestionDAO();
        answerDAO = new AnswerDAO();
        attemptDAO = new AttemptDAO();
    }

    // MENGHITUNG NILAI UJIAN
    @Override
    public double hitungNilai(int idAttempt) {

        Attempt attempt = attemptDAO.getAttemptById(idAttempt);

        if (attempt == null) {
            return 0;
        }

        List<Question> questions =
            questionDAO.getQuestionsByQuiz(attempt.getIdQuiz());

        List<Answer> answers =
            answerDAO.getAnswersByAttempt(idAttempt);

        if (questions.isEmpty()) {
            return 0;
        }

        Map<Integer, Integer> jawabanMahasiswa = new HashMap<>();

        for (Answer answer : answers) {
            if (answer.getIdOption() != null) {
                jawabanMahasiswa.put(
                    answer.getIdQuestion(),
                    answer.getIdOption()
                );
            }
        }

        int jumlahBenar = 0;

        for (Question question : questions) {

            List<QuestionOption> options =
                questionDAO.getOptionsByQuestion(
                    question.getIdQuestion()
                );

            Integer idJawaban =
                jawabanMahasiswa.get(question.getIdQuestion());

            if (idJawaban == null) {
                continue;
            }

            for (QuestionOption option : options) {

                if (option.isCorrect()
                        && option.getIdOption() == idJawaban) {

                    jumlahBenar++;
                    break;
                }
            }
        }

        return (double) jumlahBenar / questions.size() * 100;
    }

    // MENYELESAIKAN UJIAN SECARA NORMAL
    public boolean selesaikanUjian(int idAttempt) {

        double nilai = hitungNilai(idAttempt);

        return attemptDAO.selesaikanAttempt(idAttempt, nilai);
    }

    // MENYELESAIKAN UJIAN KETIKA WAKTU HABIS
    public boolean waktuHabis(int idAttempt) {

        double nilai = hitungNilai(idAttempt);

        return attemptDAO.tandaiWaktuHabis(idAttempt, nilai);
    }
}
