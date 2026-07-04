package bancare.controller;

import bancare.model.Posko;

public interface IPengelolaanPosko {
    void tambahPosko(Posko posko);
    void ubahKapasitasPosko(int idPosko, int kapasitasBaru);
    boolean cekKetersediaanPosko(int idPosko);
}
