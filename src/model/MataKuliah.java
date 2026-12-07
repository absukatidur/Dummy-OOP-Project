package model;

public class MataKuliah {

    private int idMatkul;
    private int idDosen;
    private String kodeMatkul;
    private String namaMatkul;

    public MataKuliah(int idMatkul, int idDosen, String kodeMatkul, String namaMatkul) {
        this.idMatkul = idMatkul;
        this.idDosen = idDosen;
        this.kodeMatkul = kodeMatkul;
        this.namaMatkul = namaMatkul;
    }

    public int getIdMatkul() {
        return idMatkul;
    }

    public int getIdDosen() {
        return idDosen;
    }

    public String getKodeMatkul() {
        return kodeMatkul;
    }

    public String getNamaMatkul() {
        return namaMatkul;
    }
}
