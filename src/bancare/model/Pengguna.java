package bancare.model;

import java.sql.Timestamp;

public class Pengguna {
    private int idPengguna;
    private String username;
    private String password;
    private String namaLengkap;
    private String role;
    private String email;
    private String noTelepon;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Pengguna() {
    }

    public Pengguna(int idPengguna, String username, String password, String namaLengkap, 
                   String role, String email, String noTelepon, String status) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.email = email;
        this.noTelepon = noTelepon;
        this.status = status;
    }

    public String getIdPengguna() {
        return String.valueOf(idPengguna);
    }

    public void setIdPengguna(String idPengguna) {
        try {
            this.idPengguna = Integer.parseInt(idPengguna);
        } catch (NumberFormatException e) {
        }
    }

    public int getIdPenggunaAsInt() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
