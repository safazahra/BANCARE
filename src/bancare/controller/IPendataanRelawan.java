package bancare.controller;

import bancare.model.Relawan;
import java.util.List;

public interface IPendataanRelawan {
    void tambahRelawan(Relawan relawan);
    void ubahDataRelawan(Relawan relawan);
    List<Relawan> lihatDataRelawan();
}
