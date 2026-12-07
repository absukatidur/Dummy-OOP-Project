package model;

import java.util.List;

public class PilihanGanda extends Question {

    private List<String> pilihan;

    public PilihanGanda(int idQuestion, int idQuiz, String pertanyaan,
                        List<String> pilihan) {
        super(idQuestion, idQuiz, pertanyaan);
        this.pilihan = pilihan;
    }

    public List<String> getPilihan() {
        return pilihan;
    }

    public void setPilihan(List<String> pilihan) {
        this.pilihan = pilihan;
    }

    @Override
    public String getTipeSoal() {
        return "PILIHAN_GANDA";
    }
}
