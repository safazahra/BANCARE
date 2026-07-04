package bancare.model;

import java.sql.Timestamp;

public class Posko {
    private int idPosko;
    private String namaPosko;
    private String alamat;
    private double koordinatLat;
    private double koordinatLong;
    private int kapasitas;
    private int jumlahPenghuni;
    private String status;
    private String penanggungJawab;
    private String noTelepon;
    private String statusVerifikasi;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Posko() {
    }

    public Posko(int idPosko, String namaPosko, String alamat, double koordinatLat,
                 double koordinatLong, int kapasitas, int jumlahPenghuni, String status,
                 String penanggungJawab, String noTelepon, String statusVerifikasi) {
        this.idPosko = idPosko;
        this.namaPosko = namaPosko;
        this.alamat = alamat;
        this.koordinatLat = koordinatLat;
        this.koordinatLong = koordinatLong;
        this.kapasitas = kapasitas;
        this.jumlahPenghuni = jumlahPenghuni;
        this.status = status;
        this.penanggungJawab = penanggungJawab;
        this.noTelepon = noTelepon;
        this.statusVerifikasi = statusVerifikasi;
    }

    public boolean isFull() {
        return jumlahPenghuni >= kapasitas;
    }

    public int getSisaKapasitas() {
        return kapasitas - jumlahPenghuni;
    }

    public int getIdPosko() {
        return idPosko;
    }

    public void setIdPosko(int idPosko) {
        this.idPosko = idPosko;
    }

    public String getNamaPosko() {
        return namaPosko;
    }

    public void setNamaPosko(String namaPosko) {
        this.namaPosko = namaPosko;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public double getKoordinatLat() {
        return koordinatLat;
    }

    public void setKoordinatLat(double koordinatLat) {
        this.koordinatLat = koordinatLat;
    }

    public double getKoordinatLong() {
        return koordinatLong;
    }

    public void setKoordinatLong(double koordinatLong) {
        this.koordinatLong = koordinatLong;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    public int getJumlahPenghuni() {
        return jumlahPenghuni;
    }

    public void setJumlahPenghuni(int jumlahPenghuni) {
        this.jumlahPenghuni = jumlahPenghuni;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPenanggungJawab() {
        return penanggungJawab;
    }

    public void setPenanggungJawab(String penanggungJawab) {
        this.penanggungJawab = penanggungJawab;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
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

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(String statusVerifikasi) {
        this.statusVerifikasi = statusVerifikasi;
    }
}
