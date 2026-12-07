package model;

public class Mahasiswa extends User {

    public Mahasiswa(int idUser, String nama, String username, String password) {
        super(idUser, nama, username, password);
    }

    @Override
    public String getRole() {
        return "MAHASISWA";
    }
}
