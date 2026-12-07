package model;

public abstract class User {

    protected int idUser;
    protected String nama;
    protected String username;
    protected String password;

    public User(int idUser, String nama, String username, String password) {
        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public abstract String getRole();
}
