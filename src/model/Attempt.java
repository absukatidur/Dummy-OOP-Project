package model;

import java.time.LocalDateTime;

public class Attempt {

    private int idAttempt;
    private int idMahasiswa;
    private int idQuiz;
    private LocalDateTime waktuMulai;
    private LocalDateTime batasWaktu;
    private LocalDateTime waktuSelesai;
    private double nilai;
    private String status;

    public Attempt(int idAttempt, int idMahasiswa, int idQuiz,
                   LocalDateTime waktuMulai, LocalDateTime batasWaktu,
                   LocalDateTime waktuSelesai, double nilai, String status) {

        this.idAttempt = idAttempt;
        this.idMahasiswa = idMahasiswa;
        this.idQuiz = idQuiz;
        this.waktuMulai = waktuMulai;
        this.batasWaktu = batasWaktu;
        this.waktuSelesai = waktuSelesai;
        this.nilai = nilai;
        this.status = status;
    }

    public int getIdAttempt() {
        return idAttempt;
    }

    public int getIdMahasiswa() {
        return idMahasiswa;
    }

    public int getIdQuiz() {
        return idQuiz;
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public LocalDateTime getBatasWaktu() {
        return batasWaktu;
    }

    public LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public double getNilai() {
        return nilai;
    }

    public String getStatus() {
        return status;
    }

    public void setWaktuSelesai(LocalDateTime waktuSelesai) {
        this.waktuSelesai = waktuSelesai;
    }

    public void setNilai(double nilai) {
        this.nilai = nilai;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
