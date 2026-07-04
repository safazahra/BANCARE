package bancare.view;

import bancare.model.Posko;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class FXPoskoDialog extends Stage {
    private TextField txtNamaPosko, txtAlamat, txtKapasitas, txtPenghuni;
    private TextField txtLat, txtLong, txtPenanggungJawab, txtTelepon;
    private ComboBox<String> cmbStatus, cmbVerifikasi;
    private Button btnSave, btnCancel;
    private Posko posko;
    private boolean confirmed = false;

    public FXPoskoDialog(Window owner, String title, Posko existingPosko) {
        this.posko = existingPosko;

        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(title);
        setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Nama Posko:"), 0, 0);
        txtNamaPosko = new TextField();
        grid.add(txtNamaPosko, 1, 0);

        grid.add(new Label("Alamat:"), 0, 1);
        txtAlamat = new TextField();
        grid.add(txtAlamat, 1, 1);

        grid.add(new Label("Koordinat Latitude:"), 0, 2);
        txtLat = new TextField();
        grid.add(txtLat, 1, 2);

        grid.add(new Label("Koordinat Longitude:"), 0, 3);
        txtLong = new TextField();
        grid.add(txtLong, 1, 3);

        grid.add(new Label("Kapasitas:"), 0, 4);
        txtKapasitas = new TextField();
        grid.add(txtKapasitas, 1, 4);

        grid.add(new Label("Jumlah Penghuni:"), 0, 5);
        txtPenghuni = new TextField();
        grid.add(txtPenghuni, 1, 5);

        grid.add(new Label("Status:"), 0, 6);
        cmbStatus = new ComboBox<>(FXCollections.observableArrayList("Aktif", "Penuh", "Tidak Aktif"));
        cmbStatus.getSelectionModel().selectFirst();
        grid.add(cmbStatus, 1, 6);

        grid.add(new Label("Penanggung Jawab:"), 0, 7);
        txtPenanggungJawab = new TextField();
        grid.add(txtPenanggungJawab, 1, 7);

        grid.add(new Label("No Telepon:"), 0, 8);
        txtTelepon = new TextField();
        grid.add(txtTelepon, 1, 8);

        grid.add(new Label("Status Verifikasi:"), 0, 9);
        cmbVerifikasi = new ComboBox<>(FXCollections.observableArrayList("Menunggu", "Diverifikasi", "Ditolak"));
        cmbVerifikasi.getSelectionModel().selectFirst();
        grid.add(cmbVerifikasi, 1, 9);

        btnSave = new Button("Simpan");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setOnAction(e -> handleSave());

        btnCancel = new Button("Batal");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> handleCancel());

        HBox btnBox = new HBox(10, btnSave, btnCancel);
        btnBox.setPadding(new Insets(10, 0, 0, 0));
        grid.add(btnBox, 1, 10);

        if (existingPosko != null) {
            fillForm(existingPosko);
        }

        Scene scene = new Scene(grid);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        setScene(scene);
    }

    private void fillForm(Posko p) {
        txtNamaPosko.setText(p.getNamaPosko());
        txtAlamat.setText(p.getAlamat());
        txtLat.setText(String.valueOf(p.getKoordinatLat()));
        txtLong.setText(String.valueOf(p.getKoordinatLong()));
        txtKapasitas.setText(String.valueOf(p.getKapasitas()));
        txtPenghuni.setText(String.valueOf(p.getJumlahPenghuni()));
        cmbStatus.setValue(p.getStatus());
        txtPenanggungJawab.setText(p.getPenanggungJawab());
        txtTelepon.setText(p.getNoTelepon());
        cmbVerifikasi.setValue(p.getStatusVerifikasi());
    }

    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        if (posko == null) {
            posko = new Posko();
        }
        posko.setNamaPosko(txtNamaPosko.getText().trim());
        posko.setAlamat(txtAlamat.getText().trim());
        posko.setKoordinatLat(Double.parseDouble(txtLat.getText().trim()));
        posko.setKoordinatLong(Double.parseDouble(txtLong.getText().trim()));
        posko.setKapasitas(Integer.parseInt(txtKapasitas.getText().trim()));
        posko.setJumlahPenghuni(Integer.parseInt(txtPenghuni.getText().trim()));
        posko.setStatus(cmbStatus.getValue());
        posko.setPenanggungJawab(txtPenanggungJawab.getText().trim());
        posko.setNoTelepon(txtTelepon.getText().trim());
        posko.setStatusVerifikasi(cmbVerifikasi.getValue());

        confirmed = true;
        close();
    }

    private void handleCancel() {
        confirmed = false;
        close();
    }

    private boolean validateInput() {
        if (txtNamaPosko.getText().trim().isEmpty()) {
            showError("Nama posko harus diisi!");
            return false;
        }
        try {
            Double.parseDouble(txtLat.getText().trim());
            Double.parseDouble(txtLong.getText().trim());
        } catch (NumberFormatException e) {
            showError("Latitude dan Longitude harus berupa angka desimal!");
            return false;
        }
        try {
            int kapasitas = Integer.parseInt(txtKapasitas.getText().trim());
            if (kapasitas < 0) {
                showError("Kapasitas tidak valid!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Kapasitas harus berupa angka!");
            return false;
        }
        try {
            int penghuni = Integer.parseInt(txtPenghuni.getText().trim());
            if (penghuni < 0) {
                showError("Jumlah penghuni tidak valid!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Jumlah penghuni harus berupa angka!");
            return false;
        }
        return true;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(this);
        alert.setTitle("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Posko getPosko() {
        return posko;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
