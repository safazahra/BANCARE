package bancare.view;

import bancare.dao.PoskoDAO;
import bancare.model.Korban;
import bancare.model.Posko;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;

public class FXKorbanDialog extends Stage {
    private TextField txtNik, txtNama, txtUsia, txtAlamat, txtTelepon, txtKebutuhan, txtKeluarga;
    private ComboBox<String> cmbGender, cmbKesehatan, cmbStatus;
    private ComboBox<PoskoItem> cmbPosko;
    private Button btnSave, btnCancel;
    private Korban korban;
    private boolean confirmed = false;
    private PoskoDAO poskoDAO;

    public FXKorbanDialog(Window owner, String title, Korban existingKorban) {
        this.korban = existingKorban;
        this.poskoDAO = new PoskoDAO();
        
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(title);
        setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        // Labels and Fields
        grid.add(new Label("NIK:"), 0, 0);
        txtNik = new TextField();
        grid.add(txtNik, 1, 0);

        grid.add(new Label("Nama Lengkap:"), 0, 1);
        txtNama = new TextField();
        grid.add(txtNama, 1, 1);

        grid.add(new Label("Usia:"), 0, 2);
        txtUsia = new TextField();
        grid.add(txtUsia, 1, 2);

        grid.add(new Label("Jenis Kelamin:"), 0, 3);
        cmbGender = new ComboBox<>(FXCollections.observableArrayList("Laki-laki", "Perempuan"));
        cmbGender.getSelectionModel().selectFirst();
        grid.add(cmbGender, 1, 3);

        grid.add(new Label("Alamat:"), 0, 4);
        txtAlamat = new TextField();
        grid.add(txtAlamat, 1, 4);

        grid.add(new Label("No Telepon:"), 0, 5);
        txtTelepon = new TextField();
        grid.add(txtTelepon, 1, 5);

        grid.add(new Label("Status Kesehatan:"), 0, 6);
        cmbKesehatan = new ComboBox<>(FXCollections.observableArrayList("Sehat", "Sakit Ringan", "Sakit Berat", "Kritis"));
        cmbKesehatan.getSelectionModel().selectFirst();
        grid.add(cmbKesehatan, 1, 6);

        grid.add(new Label("Kebutuhan Mendesak:"), 0, 7);
        txtKebutuhan = new TextField();
        grid.add(txtKebutuhan, 1, 7);

        grid.add(new Label("Status Verifikasi:"), 0, 8);
        cmbStatus = new ComboBox<>(FXCollections.observableArrayList("Menunggu", "Diverifikasi", "Ditolak"));
        cmbStatus.getSelectionModel().selectFirst();
        grid.add(cmbStatus, 1, 8);

        grid.add(new Label("Jumlah Anggota Keluarga:"), 0, 9);
        txtKeluarga = new TextField("1");
        grid.add(txtKeluarga, 1, 9);

        grid.add(new Label("Posko:"), 0, 10);
        cmbPosko = new ComboBox<>();
        loadPosko();
        grid.add(cmbPosko, 1, 10);

        // Buttons
        btnSave = new Button("Simpan");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setOnAction(e -> handleSave());

        btnCancel = new Button("Batal");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> handleCancel());

        HBox btnBox = new HBox(10, btnSave, btnCancel);
        btnBox.setPadding(new Insets(10, 0, 0, 0));
        grid.add(btnBox, 1, 11);

        if (existingKorban != null) {
            fillForm(existingKorban);
        }

        Scene scene = new Scene(grid);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        setScene(scene);
    }

    private void loadPosko() {
        List<Posko> listPosko = poskoDAO.getAll();
        for (Posko p : listPosko) {
            cmbPosko.getItems().add(new PoskoItem(p.getIdPosko(), p.getNamaPosko()));
        }
        if (!cmbPosko.getItems().isEmpty()) {
            cmbPosko.getSelectionModel().selectFirst();
        }
    }

    private void fillForm(Korban k) {
        txtNik.setText(k.getNik());
        txtNama.setText(k.getNamaLengkap());
        txtUsia.setText(String.valueOf(k.getUsia()));
        cmbGender.setValue(k.getJenisKelamin());
        txtAlamat.setText(k.getAlamat());
        txtTelepon.setText(k.getNoTelepon());
        cmbKesehatan.setValue(k.getStatusKesehatan());
        txtKebutuhan.setText(k.getKebutuhanMendesak());
        cmbStatus.setValue(k.getStatusVerifikasi());
        txtKeluarga.setText(String.valueOf(k.getJumlahAnggotaKeluarga()));
        
        for (PoskoItem item : cmbPosko.getItems()) {
            if (item.getId() == k.getIdPosko()) {
                cmbPosko.setValue(item);
                break;
            }
        }
    }

    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        if (korban == null) {
            korban = new Korban();
        }
        korban.setNik(txtNik.getText().trim());
        korban.setNamaLengkap(txtNama.getText().trim());
        korban.setUsia(Integer.parseInt(txtUsia.getText().trim()));
        korban.setJenisKelamin(cmbGender.getValue());
        korban.setAlamat(txtAlamat.getText().trim());
        korban.setNoTelepon(txtTelepon.getText().trim());
        korban.setStatusKesehatan(cmbKesehatan.getValue());
        korban.setKebutuhanMendesak(txtKebutuhan.getText().trim());
        korban.setStatusVerifikasi(cmbStatus.getValue());
        korban.setJumlahAnggotaKeluarga(Integer.parseInt(txtKeluarga.getText().trim()));
        
        PoskoItem selectedPosko = cmbPosko.getValue();
        if (selectedPosko != null) {
            korban.setIdPosko(selectedPosko.getId());
        }

        confirmed = true;
        close();
    }

    private void handleCancel() {
        confirmed = false;
        close();
    }

    private boolean validateInput() {
        if (txtNik.getText().trim().isEmpty()) {
            showError("NIK harus diisi!");
            return false;
        }
        if (txtNama.getText().trim().isEmpty()) {
            showError("Nama harus diisi!");
            return false;
        }
        try {
            int usia = Integer.parseInt(txtUsia.getText().trim());
            if (usia < 0 || usia > 150) {
                showError("Usia tidak valid!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Usia harus berupa angka!");
            return false;
        }
        try {
            int kel = Integer.parseInt(txtKeluarga.getText().trim());
            if (kel <= 0) {
                showError("Jumlah anggota keluarga minimal 1!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Jumlah anggota keluarga harus berupa angka!");
            return false;
        }
        return true;
    }

    public Korban getKorban() {
        return korban;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(this);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class PoskoItem {
        private int id;
        private String nama;

        public PoskoItem(int id, String nama) {
            this.id = id;
            this.nama = nama;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return nama;
        }
    }
}
