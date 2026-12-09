package model;

public class User {
    private final int id;
    private final String username;
    private String nama;

    public User(int id, String username, String nama) {
        this.id = id; this.username = username; this.nama = nama;
    }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
}
