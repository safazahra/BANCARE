package bancare.model;

public class PenggunaanBANCARE extends Pengguna {
    private String idPengguna;
    private String namat;
    private String noHp;
    private String alamat;

    public PenggunaanBANCARE() {
        super();
    }

    public PenggunaanBANCARE(int idPengguna, String username, String password, String namaLengkap, 
                           String role, String email, String noTelepon, String status) {
        super(idPengguna, username, password, namaLengkap, role, email, noTelepon, status);
        this.idPengguna = String.valueOf(idPengguna);
        this.namat = namaLengkap;
        this.noHp = noTelepon;
    }

    @Override
    public String getIdPengguna() {
        return idPengguna != null ? idPengguna : super.getIdPengguna();
    }

    @Override
    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
        super.setIdPengguna(idPengguna);
    }

    public String getNamat() {
        return namat != null ? namat : getNamaLengkap();
    }

    public void setNamat(String namat) {
        this.namat = namat;
        setNamaLengkap(namat);
    }

    public String getName() {
        return getNamat();
    }

    public void setName(String name) {
        setNamat(name);
    }

    public String getNoHp() {
        return noHp != null ? noHp : getNoTelepon();
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
        setNoTelepon(noHp);
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void login() {
    }

    public void logout() {
    }

    public void tampilkanProfil() {
    }
}
