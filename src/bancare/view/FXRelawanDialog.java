package bancare.view;

import bancare.dao.PoskoDAO;
import bancare.model.Relawan;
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

public class FXRelawanDialog extends Stage {
    private TextField txtNik, txtNama, txtTelepon, txtEmail, txtKeahlian;
    private ComboBox<String> cmbGender, cmbStatus, cmbVerifikasi;
    private ComboBox<PoskoItem> cmbPosko;
    private Button btnSave, btnCancel;
    private Relawan relawan;
    private boolean confirmed = false;
    private PoskoDAO poskoDAO;

    public FXRelawanDialog(Window owner, String title, Relawan existingRelawan) {
        this.relawan = existingRelawan;
        this.poskoDAO = new PoskoDAO();

        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(title);
        setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("NIK:"), 0, 0);
        txtNik = new TextField();
        grid.add(txtNik, 1, 0);

        grid.add(new Label("Nama Lengkap:"), 0, 1);
        txtNama = new TextField();
        grid.add(txtNama, 1, 1);

        grid.add(new Label("Jenis Kelamin:"), 0, 2);
        cmbGender = new ComboBox<>(FXCollections.observableArrayList("Laki-laki", "Perempuan"));
        cmbGender.getSelectionModel().selectFirst();
        grid.add(cmbGender, 1, 2);

        grid.add(new Label("No Telepon:"), 0, 3);
        txtTelepon = new TextField();
        grid.add(txtTelepon, 1, 3);

        grid.add(new Label("Email:"), 0, 4);
        txtEmail = new TextField();
        grid.add(txtEmail, 1, 4);

        grid.add(new Label("Keahlian:"), 0, 5);
        txtKeahlian = new TextField();
        grid.add(txtKeahlian, 1, 5);

        grid.add(new Label("Status:"), 0, 6);
        cmbStatus = new ComboBox<>(FXCollections.observableArrayList("Tersedia", "Bertugas", "Istirahat"));
        cmbStatus.getSelectionModel().selectFirst();
        grid.add(cmbStatus, 1, 6);

        grid.add(new Label("Posko:"), 0, 7);
        cmbPosko = new ComboBox<>();
        loadPosko();
        grid.add(cmbPosko, 1, 7);

        grid.add(new Label("Status Verifikasi:"), 0, 8);
        cmbVerifikasi = new ComboBox<>(FXCollections.observableArrayList("Menunggu", "Diverifikasi", "Ditolak"));
        cmbVerifikasi.getSelectionModel().selectFirst();
        grid.add(cmbVerifikasi, 1, 8);

        btnSave = new Button("Simpan");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setOnAction(e -> handleSave());

        btnCancel = new Button("Batal");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> handleCancel());

        HBox btnBox = new HBox(10, btnSave, btnCancel);
        btnBox.setPadding(new Insets(10, 0, 0, 0));
        grid.add(btnBox, 1, 9);

        if (existingRelawan != null) {
            fillForm(existingRelawan);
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

    private void fillForm(Relawan r) {
        txtNik.setText(r.getNik());
        txtNama.setText(r.getNamaLengkap());
        cmbGender.setValue(r.getJenisKelamin());
        txtTelepon.setText(r.getNoTelepon());
        txtEmail.setText(r.getEmail());
        txtKeahlian.setText(r.getKeahlian());
        cmbStatus.setValue(r.getStatus());
        cmbVerifikasi.setValue(r.getStatusVerifikasi());

        for (PoskoItem item : cmbPosko.getItems()) {
            if (item.getId() == r.getIdPosko()) {
                cmbPosko.setValue(item);
                break;
            }
        }
    }

    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        if (relawan == null) {
            relawan = new Relawan();
        }
        relawan.setNik(txtNik.getText().trim());
        relawan.setNamaLengkap(txtNama.getText().trim());
        relawan.setJenisKelamin(cmbGender.getValue());
        relawan.setNoTelepon(txtTelepon.getText().trim());
        relawan.setEmail(txtEmail.getText().trim());
        relawan.setKeahlian(txtKeahlian.getText().trim());
        relawan.setStatus(cmbStatus.getValue());
        relawan.setStatusVerifikasi(cmbVerifikasi.getValue());

        PoskoItem selectedPosko = cmbPosko.getValue();
        if (selectedPosko != null) {
            relawan.setIdPosko(selectedPosko.getId());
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
        if (txtTelepon.getText().trim().isEmpty()) {
            showError("Telepon harus diisi!");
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

    public Relawan getRelawan() {
        return relawan;
    }

    public boolean isConfirmed() {
        return confirmed;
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
