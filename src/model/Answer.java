package model;

public class Answer {

    private int idAnswer;
    private int idAttempt;
    private int idQuestion;
    private Integer idOption;

    public Answer(int idAnswer, int idAttempt,
                  int idQuestion, Integer idOption) {
        this.idAnswer = idAnswer;
        this.idAttempt = idAttempt;
        this.idQuestion = idQuestion;
        this.idOption = idOption;
    }

    public int getIdAnswer() {
        return idAnswer;
    }

    public int getIdAttempt() {
        return idAttempt;
    }

    public int getIdQuestion() {
        return idQuestion;
    }

    public Integer getIdOption() {
        return idOption;
    }

    public void setIdOption(Integer idOption) {
        this.idOption = idOption;
    }
}
