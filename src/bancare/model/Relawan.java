package bancare.model;

import java.sql.Timestamp;

public class Relawan {
    private int idRelawan;
    private String nik;
    private String namaLengkap;
    private String jenisKelamin;
    private String noTelepon;
    private String email;
    private String keahlian;
    private String status;
    private int idPosko;
    private String statusVerifikasi;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Relawan() {
    }

    public Relawan(int idRelawan, String nik, String namaLengkap, String jenisKelamin,
                   String noTelepon, String email, String keahlian, String status, int idPosko, String statusVerifikasi) {
        this.idRelawan = idRelawan;
        this.nik = nik;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.noTelepon = noTelepon;
        this.email = email;
        this.keahlian = keahlian;
        this.status = status;
        this.idPosko = idPosko;
        this.statusVerifikasi = statusVerifikasi;
    }

    public String getIdRelawan() {
        return String.valueOf(idRelawan);
    }

    public void setIdRelawan(String idRelawan) {
        try {
            this.idRelawan = Integer.parseInt(idRelawan);
        } catch (NumberFormatException e) {
        }
    }

    public int getIdRelawanAsInt() {
        return idRelawan;
    }

    public void setIdRelawan(int idRelawan) {
        this.idRelawan = idRelawan;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKeahlian() {
        return keahlian;
    }

    public void setKeahlian(String keahlian) {
        this.keahlian = keahlian;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getIdPosko() {
        return idPosko;
    }

    public void setIdPosko(int idPosko) {
        this.idPosko = idPosko;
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

    // --- CLASS DIAGRAM SPECIFIC ALIAS METHODS ---
    public String getNamaRelawan() {
        return this.namaLengkap;
    }

    public void setNamaRelawan(String namaRelawan) {
        this.namaLengkap = namaRelawan;
    }

    public String getAreaTugas() {
        return String.valueOf(this.idPosko);
    }

    public void setAreaTugas(String areaTugas) {
        try {
            this.idPosko = Integer.parseInt(areaTugas);
        } catch (NumberFormatException e) {
        }
    }

    public void mendataKorban() {
        // Business logic placeholder
    }

    public void mengelolaPosko() {
        // Business logic placeholder
    }

    public void menyalurkanBantuan() {
        // Business logic placeholder
    }

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(String statusVerifikasi) {
        this.statusVerifikasi = statusVerifikasi;
    }
}
