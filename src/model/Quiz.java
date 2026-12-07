package model;

public class Quiz {

    private int idQuiz;
    private int idMatkul;
    private String judul;
    private String deskripsi;
    private int durasi;
    private String status;

    public Quiz(int idQuiz, int idMatkul, String judul, String deskripsi,
                int durasi, String status) {
        this.idQuiz = idQuiz;
        this.idMatkul = idMatkul;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.durasi = durasi;
        this.status = status;
    }

    public int getIdQuiz() {
        return idQuiz;
    }

    public int getIdMatkul() {
        return idMatkul;
    }

    public String getJudul() {
        return judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public int getDurasi() {
        return durasi;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
