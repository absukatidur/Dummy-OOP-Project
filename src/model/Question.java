package model;

public abstract class Question {

    protected int idQuestion;
    protected int idQuiz;
    protected String pertanyaan;

    public Question(int idQuestion, int idQuiz, String pertanyaan) {
        this.idQuestion = idQuestion;
        this.idQuiz = idQuiz;
        this.pertanyaan = pertanyaan;
    }

    public int getIdQuestion() {
        return idQuestion;
    }

    public int getIdQuiz() {
        return idQuiz;
    }

    public String getPertanyaan() {
        return pertanyaan;
    }

    public void setPertanyaan(String pertanyaan) {
        this.pertanyaan = pertanyaan;
    }

    public abstract String getTipeSoal();
}
