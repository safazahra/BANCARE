package bancare.model;

import java.sql.Timestamp;

public class DistribusiBantuan {
    private int idDistribusi;
    private int idBantuan;
    private int idKorban;
    private double jumlahDiberikan;
    private Timestamp tanggalDistribusi;
    private Integer idRelawan; // Nullable
    private String catatan;

    // Helper fields for UI display
    private String namaPenerima;
    private String jenisBantuan;
    private String satuan;
    private String status; // Processes or Disalurkan

    public DistribusiBantuan() {
    }

    public DistribusiBantuan(int idDistribusi, int idBantuan, int idKorban, double jumlahDiberikan,
                             Timestamp tanggalDistribusi, Integer idRelawan, String catatan) {
        this.idDistribusi = idDistribusi;
        this.idBantuan = idBantuan;
        this.idKorban = idKorban;
        this.jumlahDiberikan = jumlahDiberikan;
        this.tanggalDistribusi = tanggalDistribusi;
        this.idRelawan = idRelawan;
        this.catatan = catatan;
    }

    public int getIdDistribusi() {
        return idDistribusi;
    }

    public void setIdDistribusi(int idDistribusi) {
        this.idDistribusi = idDistribusi;
    }

    public int getIdBantuan() {
        return idBantuan;
    }

    public void setIdBantuan(int idBantuan) {
        this.idBantuan = idBantuan;
    }

    public int getIdKorban() {
        return idKorban;
    }

    public void setIdKorban(int idKorban) {
        this.idKorban = idKorban;
    }

    public double getJumlahDiberikan() {
        return jumlahDiberikan;
    }

    public void setJumlahDiberikan(double jumlahDiberikan) {
        this.jumlahDiberikan = jumlahDiberikan;
    }

    public Timestamp getTanggalDistribusi() {
        return tanggalDistribusi;
    }

    public void setTanggalDistribusi(Timestamp tanggalDistribusi) {
        this.tanggalDistribusi = tanggalDistribusi;
    }

    public Integer getIdRelawan() {
        return idRelawan;
    }

    public void setIdRelawan(Integer idRelawan) {
        this.idRelawan = idRelawan;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getNamaPenerima() {
        return namaPenerima;
    }

    public void setNamaPenerima(String namaPenerima) {
        this.namaPenerima = namaPenerima;
    }

    public String getJenisBantuan() {
        return jenisBantuan;
    }

    public void setJenisBantuan(String jenisBantuan) {
        this.jenisBantuan = jenisBantuan;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
