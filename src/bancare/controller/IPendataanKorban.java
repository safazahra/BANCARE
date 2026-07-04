package bancare.controller;

import bancare.model.Korban;
import java.util.List;

public interface IPendataanKorban {
    void tambahKorban(Korban korban);
    void ubahDataKorban(Korban korban);
    List<Korban> lihatDataKorban();
}
