package model;

public class BenarSalah extends Question {

    public BenarSalah(int idQuestion, int idQuiz, String pertanyaan) {
        super(idQuestion, idQuiz, pertanyaan);
    }

    @Override
    public String getTipeSoal() {
        return "BENAR_SALAH";
    }
}
