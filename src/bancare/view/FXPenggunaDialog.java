package bancare.view;

import bancare.model.Pengguna;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class FXPenggunaDialog extends Stage {
    private TextField txtUsername, txtNamaLengkap, txtEmail, txtNoTelepon;
    private PasswordField txtPassword;
    private ComboBox<String> cmbRole, cmbStatus;
    private Button btnSave, btnCancel;
    private Pengguna pengguna;
    private boolean confirmed = false;
    private boolean isEdit;

    public FXPenggunaDialog(Window owner, String title, Pengguna existing) {
        this.pengguna = existing;
        this.isEdit = (existing != null);

        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(title);
        setResizable(false);

        VBox root = new VBox(18);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f8fafc;");

        // Title
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Separator sep = new Separator();

        // Form grid
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(14);

        ColumnConstraints labelCol = new ColumnConstraints(120);
        ColumnConstraints fieldCol = new ColumnConstraints(280);
        grid.getColumnConstraints().addAll(labelCol, fieldCol);

        int row = 0;

        // Username
        grid.add(createLabel("Username"), 0, row);
        txtUsername = new TextField();
        txtUsername.setPrefHeight(36);
        txtUsername.setPromptText("Masukkan username");
        if (isEdit) {
            txtUsername.setText(existing.getUsername());
            txtUsername.setEditable(false);
            txtUsername.setStyle("-fx-opacity: 0.7;");
        }
        grid.add(txtUsername, 1, row++);

        // Password
        grid.add(createLabel("Password"), 0, row);
        txtPassword = new PasswordField();
        txtPassword.setPrefHeight(36);
        txtPassword.setPromptText(isEdit ? "Kosongkan jika tidak diubah" : "Masukkan password");
        grid.add(txtPassword, 1, row++);

        // Nama Lengkap
        grid.add(createLabel("Nama Lengkap"), 0, row);
        txtNamaLengkap = new TextField();
        txtNamaLengkap.setPrefHeight(36);
        txtNamaLengkap.setPromptText("Masukkan nama lengkap");
        grid.add(txtNamaLengkap, 1, row++);

        // Email
        grid.add(createLabel("Email"), 0, row);
        txtEmail = new TextField();
        txtEmail.setPrefHeight(36);
        txtEmail.setPromptText("email@contoh.com");
        grid.add(txtEmail, 1, row++);

        // No Telepon
        grid.add(createLabel("No. Telepon"), 0, row);
        txtNoTelepon = new TextField();
        txtNoTelepon.setPrefHeight(36);
        txtNoTelepon.setPromptText("08xxxxxxxxxx");
        grid.add(txtNoTelepon, 1, row++);

        // Role
        grid.add(createLabel("Role"), 0, row);
        cmbRole = new ComboBox<>(FXCollections.observableArrayList("admin", "petugas"));
        cmbRole.setPrefHeight(36);
        cmbRole.setMaxWidth(Double.MAX_VALUE);
        cmbRole.getSelectionModel().select("petugas");
        grid.add(cmbRole, 1, row++);

        // Status
        grid.add(createLabel("Status"), 0, row);
        cmbStatus = new ComboBox<>(FXCollections.observableArrayList("aktif", "nonaktif"));
        cmbStatus.setPrefHeight(36);
        cmbStatus.setMaxWidth(Double.MAX_VALUE);
        cmbStatus.getSelectionModel().select("aktif");
        grid.add(cmbStatus, 1, row++);

        // Fill form if editing
        if (isEdit) {
            fillForm(existing);
        }

        // Buttons
        btnSave = new Button("Simpan");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setPrefHeight(38);
        btnSave.setPrefWidth(120);
        btnSave.setOnAction(e -> handleSave());

        btnCancel = new Button("Batal");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setPrefHeight(38);
        btnCancel.setPrefWidth(100);
        btnCancel.setOnAction(e -> { confirmed = false; close(); });

        HBox btnBox = new HBox(10, btnSave, btnCancel);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        btnBox.setPadding(new Insets(5, 0, 0, 0));

        root.getChildren().addAll(lblTitle, sep, grid, btnBox);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        setScene(scene);
    }

    private Label createLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b; -fx-font-size: 13px;");
        return lbl;
    }

    private void fillForm(Pengguna p) {
        txtNamaLengkap.setText(p.getNamaLengkap() != null ? p.getNamaLengkap() : "");
        txtEmail.setText(p.getEmail() != null ? p.getEmail() : "");
        txtNoTelepon.setText(p.getNoTelepon() != null ? p.getNoTelepon() : "");
        if (p.getRole() != null) cmbRole.setValue(p.getRole());
        if (p.getStatus() != null) cmbStatus.setValue(p.getStatus());
    }

    private void handleSave() {
        String username = txtUsername.getText().trim();
        String nama = txtNamaLengkap.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty()) {
            showError("Username harus diisi!");
            return;
        }
        if (nama.isEmpty()) {
            showError("Nama lengkap harus diisi!");
            return;
        }
        if (!isEdit && password.isEmpty()) {
            showError("Password harus diisi untuk pengguna baru!");
            return;
        }
        if (!password.isEmpty() && password.length() < 6) {
            showError("Password minimal 6 karakter!");
            return;
        }

        if (pengguna == null) {
            pengguna = new Pengguna();
        }

        pengguna.setUsername(username);
        pengguna.setNamaLengkap(nama);
        pengguna.setEmail(txtEmail.getText().trim());
        pengguna.setNoTelepon(txtNoTelepon.getText().trim());
        pengguna.setRole(cmbRole.getValue());
        pengguna.setStatus(cmbStatus.getValue());

        // Only update password if provided
        if (!password.isEmpty()) {
            pengguna.setPassword(password);
        }

        confirmed = true;
        close();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(this);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
