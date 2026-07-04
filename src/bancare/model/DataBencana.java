package bancare.model;

public class DataBencana {
    private String idData;
    private String tanggalInput;
    private String statusData;

    public DataBencana() {
    }

    public DataBencana(String idData, String tanggalInput, String statusData) {
        this.idData = idData;
        this.tanggalInput = tanggalInput;
        this.statusData = statusData;
    }

    public String getIdData() {
        return idData;
    }

    public void setIdData(String idData) {
        this.idData = idData;
    }

    public String getTanggalInput() {
        return tanggalInput;
    }

    public void setTanggalInput(String tanggalInput) {
        this.tanggalInput = tanggalInput;
    }

    public String getStatusData() {
        return statusData;
    }

    public void setStatusData(String statusData) {
        this.statusData = statusData;
    }

    public void inputData() {
        // Business logic placeholder
    }

    public void updateData() {
        // Business logic placeholder
    }

    public void hapusData() {
        // Business logic placeholder
    }
}
