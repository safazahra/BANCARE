package bancare.model;

import java.sql.Timestamp;

public class Korban {
    private int idKorban;
    private String nik;
    private String namaLengkap;
    private int usia;
    private String jenisKelamin;
    private String alamat;
    private String noTelepon;
    private String statusKesehatan;
    private String kebutuhanMendesak;
    private String statusVerifikasi;
    private double skorPrioritas;
    private int idPosko;
    private int jumlahAnggotaKeluarga;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Korban() {
    }

    public Korban(int idKorban, String nik, String namaLengkap, int usia, String jenisKelamin,
                  String alamat, String noTelepon, String statusKesehatan, String kebutuhanMendesak,
                  String statusVerifikasi, double skorPrioritas, int idPosko, int jumlahAnggotaKeluarga) {
        this.idKorban = idKorban;
        this.nik = nik;
        this.namaLengkap = namaLengkap;
        this.usia = usia;
        this.jenisKelamin = jenisKelamin;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.statusKesehatan = statusKesehatan;
        this.kebutuhanMendesak = kebutuhanMendesak;
        this.statusVerifikasi = statusVerifikasi;
        this.skorPrioritas = skorPrioritas;
        this.idPosko = idPosko;
        this.jumlahAnggotaKeluarga = jumlahAnggotaKeluarga;
    }

    public double hitungSkorPrioritas() {
        double skorUsia = 0;
        if (usia <= 5 || usia >= 60) {
            skorUsia = 100;
        } else if (usia <= 12 || usia >= 50) {
            skorUsia = 70;
        } else {
            skorUsia = 40;
        }

        double skorKesehatan = 0;
        switch (statusKesehatan != null ? statusKesehatan : "Normal") {
            case "Kritis":
                skorKesehatan = 100;
                break;
            case "Sakit Berat":
                skorKesehatan = 80;
                break;
            case "Sakit Ringan":
                skorKesehatan = 50;
                break;
            default:
                skorKesehatan = 20;
        }

        double skorKebutuhan = 0;
        if (kebutuhanMendesak != null && !kebutuhanMendesak.isEmpty()) {
            skorKebutuhan = 80;
        } else {
            skorKebutuhan = 30;
        }

        double skorKeluarga = 0;
        if (jumlahAnggotaKeluarga >= 5) {
            skorKeluarga = 100;
        } else if (jumlahAnggotaKeluarga >= 3) {
            skorKeluarga = 70;
        } else {
            skorKeluarga = 40;
        }

        double skorStatus = 0;
        if ("Diverifikasi".equals(statusVerifikasi)) {
            skorStatus = 100;
        } else if ("Menunggu".equals(statusVerifikasi)) {
            skorStatus = 50;
        } else {
            skorStatus = 20; // Ditolak
        }

        this.skorPrioritas = (skorUsia * 0.25) + (skorKesehatan * 0.3) + 
                            (skorKebutuhan * 0.2) + (skorKeluarga * 0.15) + 
                            (skorStatus * 0.1);
        return this.skorPrioritas;
    }

    public String getIdKorban() {
        return String.valueOf(idKorban);
    }

    public void setIdKorban(String idKorban) {
        try {
            this.idKorban = Integer.parseInt(idKorban);
        } catch (NumberFormatException e) {
            this.nik = idKorban;
        }
    }

    public int getIdKorbanAsInt() {
        return idKorban;
    }

    public void setIdKorban(int idKorban) {
        this.idKorban = idKorban;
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

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) {
        this.usia = usia;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getStatusKesehatan() {
        return statusKesehatan;
    }

    public void setStatusKesehatan(String statusKesehatan) {
        this.statusKesehatan = statusKesehatan;
    }

    public String getKebutuhanMendesak() {
        return kebutuhanMendesak;
    }

    public void setKebutuhanMendesak(String kebutuhanMendesak) {
        this.kebutuhanMendesak = kebutuhanMendesak;
    }

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(String statusVerifikasi) {
        this.statusVerifikasi = statusVerifikasi;
    }

    public double getSkorPrioritas() {
        return skorPrioritas;
    }

    public void setSkorPrioritas(double skorPrioritas) {
        this.skorPrioritas = skorPrioritas;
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
    public String getNamaKorban() {
        return this.namaLengkap;
    }

    public void setNamaKorban(String namaKorban) {
        this.namaLengkap = namaKorban;
    }

    public int getUmur() {
        return this.usia;
    }

    public void setUmur(int umur) {
        this.usia = umur;
    }

    public String getAlamatTerdampak() {
        return this.alamat;
    }

    public void setAlamatTerdampak(String alamatTerdampak) {
        this.alamat = alamatTerdampak;
    }

    public String getKondisiKorban() {
        return this.statusKesehatan;
    }

    public void setKondisiKorban(String kondisiKorban) {
        this.statusKesehatan = kondisiKorban;
    }

    public String laporkondisi() {
        return "Kondisi korban " + namaLengkap + " saat ini: " + statusKesehatan;
    }

    public void menerimaBantuan() {
        this.statusVerifikasi = "Terverifikasi";
    }

    public int getJumlahAnggotaKeluarga() {
        return jumlahAnggotaKeluarga;
    }

    public void setJumlahAnggotaKeluarga(int jumlahAnggotaKeluarga) {
        this.jumlahAnggotaKeluarga = jumlahAnggotaKeluarga;
    }
}
