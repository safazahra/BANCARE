package bancare.controller;

public interface IVerifikasiData {
    boolean verifikasiData(String type, int id);
    void tolakData(String type, int id);
}
