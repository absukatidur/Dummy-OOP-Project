package model;

public class Admin extends User {

    public Admin(int idUser, String nama, String username, String password) {
        super(idUser, nama, username, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
