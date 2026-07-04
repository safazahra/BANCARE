package bancare.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Bantuan {
    private int idBantuan;
    private String jenisBantuan;
    private String deskripsi;
    private double jumlah;
    private String satuan;
    private String sumberBantuan;
    private Date tanggalDiterima;
    private String statusDistribusi;
    private int idPosko;
    private String statusVerifikasi;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Bantuan() {
    }

    public Bantuan(int idBantuan, String jenisBantuan, String deskripsi, double jumlah,
                   String satuan, String sumberBantuan, Date tanggalDiterima,
                   String statusDistribusi, int idPosko, String statusVerifikasi) {
        this.idBantuan = idBantuan;
        this.jenisBantuan = jenisBantuan;
        this.deskripsi = deskripsi;
        this.jumlah = jumlah;
        this.satuan = satuan;
        this.sumberBantuan = sumberBantuan;
        this.tanggalDiterima = tanggalDiterima;
        this.statusDistribusi = statusDistribusi;
        this.idPosko = idPosko;
        this.statusVerifikasi = statusVerifikasi;
    }

    public String getIdBantuan() {
        return String.valueOf(idBantuan);
    }

    public void setIdBantuan(String idBantuan) {
        try {
            this.idBantuan = Integer.parseInt(idBantuan);
        } catch (NumberFormatException e) {
        }
    }

    public int getIdBantuanAsInt() {
        return idBantuan;
    }

    public void setIdBantuan(int idBantuan) {
        this.idBantuan = idBantuan;
    }

    public String getJenisBantuan() {
        return jenisBantuan;
    }

    public void setJenisBantuan(String jenisBantuan) {
        this.jenisBantuan = jenisBantuan;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public double getJumlah() {
        return jumlah;
    }

    public void setJumlah(double jumlah) {
        this.jumlah = jumlah;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public String getSumberBantuan() {
        return sumberBantuan;
    }

    public void setSumberBantuan(String sumberBantuan) {
        this.sumberBantuan = sumberBantuan;
    }

    public Date getTanggalDiterima() {
        return tanggalDiterima;
    }

    public void setTanggalDiterima(Date tanggalDiterima) {
        this.tanggalDiterima = tanggalDiterima;
    }

    public String getStatusDistribusi() {
        return statusDistribusi;
    }

    public void setStatusDistribusi(String statusDistribusi) {
        this.statusDistribusi = statusDistribusi;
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
    public int getJumlahBantuan() {
        return (int) this.jumlah;
    }

    public void setJumlahBantuan(int jumlahBantuan) {
        this.jumlah = jumlahBantuan;
    }

    public String getStatusBantuan() {
        return this.statusDistribusi;
    }

    public void setStatusBantuan(String statusBantuan) {
        this.statusDistribusi = statusBantuan;
    }

    public void catatBantuan() {
        // Business logic placeholder
    }

    public void updateStok() {
        // Business logic placeholder
    }

    public void cekBantuan() {
        // Business logic placeholder
    }

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(String statusVerifikasi) {
        this.statusVerifikasi = statusVerifikasi;
    }
}
