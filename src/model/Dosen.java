package model;

public class Dosen extends User {

    public Dosen(int idUser, String nama, String username, String password) {
        super(idUser, nama, username, password);
    }

    @Override
    public String getRole() {
        return "DOSEN";
    }
}
