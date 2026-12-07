package model;

public class QuestionOption {

    private int idOption;
    private int idQuestion;
    private String teksPilihan;
    private boolean isCorrect;

    public QuestionOption(int idOption, int idQuestion,
                          String teksPilihan, boolean isCorrect) {
        this.idOption = idOption;
        this.idQuestion = idQuestion;
        this.teksPilihan = teksPilihan;
        this.isCorrect = isCorrect;
    }

    public int getIdOption() {
        return idOption;
    }

    public int getIdQuestion() {
        return idQuestion;
    }

    public String getTeksPilihan() {
        return teksPilihan;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setTeksPilihan(String teksPilihan) {
        this.teksPilihan = teksPilihan;
    }

    public void setCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
}
