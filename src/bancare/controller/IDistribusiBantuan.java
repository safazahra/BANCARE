package bancare.controller;

import bancare.model.DistribusiBantuan;

public interface IDistribusiBantuan {
    void salurkanBantuan(DistribusiBantuan distribusi);
    int cekStokBantuan(int idBantuan);
    void buatLaporanDistribusi();
}
