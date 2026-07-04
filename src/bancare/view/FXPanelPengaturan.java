package bancare.view;

import bancare.dao.PenggunaDAO;
import bancare.model.Pengguna;
import bancare.util.SessionManager;
import bancare.util.UIHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.paint.Color;

import java.util.List;

@SuppressWarnings("unchecked")
public class FXPanelPengaturan {
    private BorderPane root;
    private PenggunaDAO penggunaDAO;

    // Profile fields
    private TextField txtNamaLengkap, txtEmail, txtNoTelepon;
    private Label lblUsername, lblRole;

    // Password fields
    private PasswordField txtOldPass, txtNewPass, txtConfirmPass;

    // User management (Admin only)
    private TableView<Pengguna> tableUsers;
    private ObservableList<Pengguna> userData = FXCollections.observableArrayList();

    public FXPanelPengaturan() {
        penggunaDAO = new PenggunaDAO();
        buildUI();
    }

    public Node getView() {
        return root;
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");

        // Main scrollable content
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));

        // Top title
        HBox topPanel = new HBox(10);
        topPanel.setAlignment(Pos.CENTER_LEFT);

        FontIcon settingsIcon = new FontIcon("fth-settings");
        settingsIcon.setIconSize(22);
        settingsIcon.setIconColor(Color.web(UIHelper.TEXT_MAIN));

        Label lblTitle = new Label("Pengaturan Sistem");
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 20px;");

        topPanel.getChildren().addAll(settingsIcon, lblTitle);

        // Two-column layout for profile and password
        HBox topRow = new HBox(20);

        VBox profileCard = buildProfileSection();
        HBox.setHgrow(profileCard, Priority.ALWAYS);

        VBox passwordCard = buildPasswordSection();
        passwordCard.setMinWidth(340);
        passwordCard.setPrefWidth(380);

        topRow.getChildren().addAll(profileCard, passwordCard);

        mainContainer.getChildren().addAll(topPanel, topRow);

        // Admin-only: User management section
        if (SessionManager.isAdmin()) {
            VBox userManagementCard = buildUserManagementSection();
            VBox.setVgrow(userManagementCard, Priority.ALWAYS);
            mainContainer.getChildren().add(userManagementCard);
        }

        // About section
        HBox aboutCard = buildAboutSection();
        mainContainer.getChildren().add(aboutCard);

        scrollPane.setContent(mainContainer);
        root.setCenter(scrollPane);
    }

    // ==================== SECTION 1: PROFIL PENGGUNA ====================

    private VBox buildProfileSection() {
        VBox card = new VBox(18);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(25));

        // Header with icon
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        FontIcon icon = new FontIcon("fth-user");
        icon.setIconSize(16);
        icon.setIconColor(Color.web("#2563eb"));
        Label title = new Label("Profil Pengguna");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
        header.getChildren().addAll(icon, title);

        Label subtitle = new Label("Kelola informasi akun Anda");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");

        Separator sep = new Separator();

        // Username (read-only)
        lblUsername = new Label("-");
        lblUsername.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");

        // Role (read-only badge)
        lblRole = new Label("-");

        HBox readOnlyRow = new HBox(20);
        readOnlyRow.setAlignment(Pos.CENTER_LEFT);
        readOnlyRow.getChildren().addAll(
            createReadOnlyField("Username", lblUsername),
            createReadOnlyField("Role", lblRole)
        );

        // Editable fields
        txtNamaLengkap = new TextField();
        txtNamaLengkap.setPrefHeight(38);
        txtNamaLengkap.setPromptText("Masukkan nama lengkap");

        txtEmail = new TextField();
        txtEmail.setPrefHeight(38);
        txtEmail.setPromptText("email@contoh.com");

        txtNoTelepon = new TextField();
        txtNoTelepon.setPrefHeight(38);
        txtNoTelepon.setPromptText("08xxxxxxxxxx");

        // Save button
        Button btnSaveProfile = new Button("Simpan Profil");
        btnSaveProfile.getStyleClass().add("btn-primary");
        btnSaveProfile.setPrefHeight(40);
        btnSaveProfile.setPrefWidth(160);
        btnSaveProfile.setOnAction(e -> handleSaveProfile());

        card.getChildren().addAll(
            header, subtitle, sep,
            readOnlyRow,
            createFormField("Nama Lengkap", txtNamaLengkap),
            createFormField("Email", txtEmail),
            createFormField("No. Telepon", txtNoTelepon),
            btnSaveProfile
        );

        return card;
    }

    private VBox createReadOnlyField(String labelText, Node valueNode) {
        VBox box = new VBox(4);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-text-transform: uppercase;");
        box.getChildren().addAll(label, valueNode);
        return box;
    }

    // ==================== SECTION 2: UBAH PASSWORD ====================

    private VBox buildPasswordSection() {
        VBox card = new VBox(18);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(25));

        // Header with icon
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        FontIcon icon = new FontIcon("fth-lock");
        icon.setIconSize(16);
        icon.setIconColor(Color.web("#f59e0b"));
        Label title = new Label("Ubah Password");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
        header.getChildren().addAll(icon, title);

        Label subtitle = new Label("Pastikan password baru kuat dan mudah diingat");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");

        Separator sep = new Separator();

        txtOldPass = new PasswordField();
        txtOldPass.setPrefHeight(38);
        txtOldPass.setPromptText("Masukkan password lama");

        txtNewPass = new PasswordField();
        txtNewPass.setPrefHeight(38);
        txtNewPass.setPromptText("Minimal 6 karakter");

        txtConfirmPass = new PasswordField();
        txtConfirmPass.setPrefHeight(38);
        txtConfirmPass.setPromptText("Ulangi password baru");

        Button btnChangePass = new Button("Ubah Password");
        btnChangePass.getStyleClass().add("btn-primary");
        btnChangePass.setPrefHeight(40);
        btnChangePass.setMaxWidth(Double.MAX_VALUE);
        btnChangePass.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-background-radius: 8; -fx-font-weight: bold; -fx-font-size: 13px; -fx-cursor: hand;");
        btnChangePass.setOnAction(e -> handleChangePassword());

        card.getChildren().addAll(
            header, subtitle, sep,
            createFormField("Password Lama", txtOldPass),
            createFormField("Password Baru", txtNewPass),
            createFormField("Konfirmasi Password", txtConfirmPass),
            new Region(), // spacer
            btnChangePass
        );

        return card;
    }

    // ==================== SECTION 3: MANAJEMEN PENGGUNA (ADMIN) ====================

    private VBox buildUserManagementSection() {
        VBox card = new VBox(15);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(25));

        // Header row
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        FontIcon icon = new FontIcon("fth-users");
        icon.setIconSize(16);
        icon.setIconColor(Color.web("#7c3aed"));
        Label title = new Label("Manajemen Pengguna");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
        titleRow.getChildren().addAll(icon, title);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button("+ Tambah Pengguna");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setPrefHeight(34);
        btnAdd.setOnAction(e -> handleAddUser());

        header.getChildren().addAll(titleRow, spacer, btnAdd);

        // Table
        tableUsers = new TableView<>();
        tableUsers.setItems(userData);
        tableUsers.setPrefHeight(280);
        VBox.setVgrow(tableUsers, Priority.ALWAYS);

        TableColumn<Pengguna, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cd -> new SimpleStringProperty(String.format("USR-%03d", cd.getValue().getIdPenggunaAsInt())));
        colId.setPrefWidth(80);
        colId.setCellFactory(column -> new TableCell<Pengguna, String>() {
            { setAlignment(Pos.CENTER); }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); }
                else { setText(item); setStyle("-fx-text-fill: #64748b;"); }
            }
        });

        TableColumn<Pengguna, String> colNama = new TableColumn<>("Nama Lengkap");
        colNama.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNamaLengkap()));
        colNama.setPrefWidth(160);
        colNama.setCellFactory(column -> new TableCell<Pengguna, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); }
                else { setText(item); setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";"); }
            }
        });

        TableColumn<Pengguna, String> colUsername = new TableColumn<>("Username");
        colUsername.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getUsername()));
        colUsername.setPrefWidth(120);

        TableColumn<Pengguna, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmail()));
        colEmail.setPrefWidth(160);

        TableColumn<Pengguna, String> colRole = new TableColumn<>("Role");
        colRole.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getRole() != null ? cd.getValue().getRole().substring(0, 1).toUpperCase() + cd.getValue().getRole().substring(1) : "-"
        ));
        colRole.setPrefWidth(100);
        colRole.setCellFactory(column -> new TableCell<Pengguna, String>() {
            { setAlignment(Pos.CENTER); }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); }
                else { setGraphic(UIHelper.createBadge(item)); }
            }
        });

        TableColumn<Pengguna, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getStatus() != null ? cd.getValue().getStatus().substring(0, 1).toUpperCase() + cd.getValue().getStatus().substring(1) : "-"
        ));
        colStatus.setPrefWidth(100);
        colStatus.setCellFactory(column -> new TableCell<Pengguna, String>() {
            { setAlignment(Pos.CENTER); }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); }
                else { setGraphic(UIHelper.createBadge(item)); }
            }
        });

        tableUsers.getColumns().addAll(colId, colNama, colUsername, colEmail, colRole, colStatus);
        tableUsers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Row factory with context menu
        tableUsers.setRowFactory(tv -> {
            TableRow<Pengguna> row = new TableRow<>();
            ContextMenu contextMenu = new ContextMenu();

            MenuItem mEdit = new MenuItem("Edit Pengguna");
            mEdit.setOnAction(e -> {
                Pengguna p = row.getItem();
                if (p != null) handleEditUser(p);
            });

            MenuItem mToggleStatus = new MenuItem("Aktifkan / Nonaktifkan");
            mToggleStatus.setOnAction(e -> {
                Pengguna p = row.getItem();
                if (p != null) handleToggleStatus(p);
            });

            MenuItem mDelete = new MenuItem("Hapus Pengguna");
            mDelete.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
            mDelete.setOnAction(e -> {
                Pengguna p = row.getItem();
                if (p != null) handleDeleteUser(p);
            });

            contextMenu.getItems().addAll(mEdit, mToggleStatus, mDelete);

            row.contextMenuProperty().bind(
                javafx.beans.binding.Bindings.when(row.emptyProperty())
                .then((ContextMenu) null)
                .otherwise(contextMenu)
            );

            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Pengguna p = row.getItem();
                    if (p != null) handleEditUser(p);
                }
            });

            return row;
        });

        card.getChildren().addAll(header, tableUsers);
        return card;
    }

    // ==================== SECTION 4: TENTANG APLIKASI ====================

    private HBox buildAboutSection() {
        HBox card = new HBox(20);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(20, 25, 20, 25));
        card.setAlignment(Pos.CENTER_LEFT);

        // App icon
        StackPane iconBox = new StackPane();
        iconBox.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 12; -fx-pref-width: 48; -fx-pref-height: 48; -fx-min-width: 48; -fx-min-height: 48;");
        FontIcon appIcon = new FontIcon("fth-droplet");
        appIcon.setIconSize(22);
        appIcon.setIconColor(Color.web("#2563eb"));
        iconBox.getChildren().add(appIcon);

        VBox infoBox = new VBox(2);
        Label appName = new Label("BANCARE - Banjir Care System");
        appName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
        Label appDesc = new Label("Sistem Informasi Manajemen Bencana Banjir  •  Versi 1.0.0");
        appDesc.setStyle("-fx-font-size: 12px; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");
        infoBox.getChildren().addAll(appName, appDesc);

        card.getChildren().addAll(iconBox, infoBox);
        return card;
    }

    // ==================== HELPER METHODS ====================

    private VBox createFormField(String labelText, Node field) {
        VBox box = new VBox(6);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-font-size: 13px;");
        box.getChildren().addAll(label, field);
        return box;
    }

    // ==================== DATA LOADING ====================

    public void loadData() {
        // Populate profile fields from session
        Pengguna user = SessionManager.getCurrentUser();
        if (user != null) {
            lblUsername.setText(user.getUsername());

            String roleText = user.getRole() != null
                ? user.getRole().substring(0, 1).toUpperCase() + user.getRole().substring(1)
                : "-";
            lblRole.setText(roleText);
            lblRole.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " +
                ("admin".equalsIgnoreCase(user.getRole()) ? "#2563eb" : "#16a34a") + ";");

            txtNamaLengkap.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : "");
            txtEmail.setText(user.getEmail() != null ? user.getEmail() : "");
            txtNoTelepon.setText(user.getNoTelepon() != null ? user.getNoTelepon() : "");
        }

        // Clear password fields
        txtOldPass.clear();
        txtNewPass.clear();
        txtConfirmPass.clear();

        // Load user table for admin
        if (SessionManager.isAdmin() && tableUsers != null) {
            userData.clear();
            List<Pengguna> users = penggunaDAO.getAll();
            userData.addAll(users);
        }
    }

    // ==================== EVENT HANDLERS ====================

    private void handleSaveProfile() {
        Pengguna user = SessionManager.getCurrentUser();
        if (user == null) return;

        String nama = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String telepon = txtNoTelepon.getText().trim();

        if (nama.isEmpty()) {
            showWarning("Nama lengkap tidak boleh kosong!");
            return;
        }

        // Refresh user from DB to get the latest data
        Pengguna freshUser = penggunaDAO.getById(user.getIdPenggunaAsInt());
        if (freshUser == null) {
            showError("Gagal memuat data pengguna!");
            return;
        }

        freshUser.setNamaLengkap(nama);
        freshUser.setEmail(email);
        freshUser.setNoTelepon(telepon);

        if (penggunaDAO.update(freshUser)) {
            // Update session
            user.setNamaLengkap(nama);
            user.setEmail(email);
            user.setNoTelepon(telepon);

            showInfo("Profil berhasil diperbarui!");
            loadData();
        } else {
            showError("Gagal menyimpan profil!");
        }
    }

    private void handleChangePassword() {
        Pengguna user = SessionManager.getCurrentUser();
        if (user == null) return;

        String oldPass = txtOldPass.getText();
        String newPass = txtNewPass.getText();
        String confirmPass = txtConfirmPass.getText();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            showWarning("Semua field password harus diisi!");
            return;
        }

        // Verify old password
        Pengguna verified = penggunaDAO.login(user.getUsername(), oldPass);
        if (verified == null) {
            showError("Password lama salah!");
            return;
        }

        if (newPass.length() < 6) {
            showWarning("Password baru minimal 6 karakter!");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showError("Konfirmasi password tidak cocok!");
            return;
        }

        // Refresh and update
        Pengguna freshUser = penggunaDAO.getById(user.getIdPenggunaAsInt());
        if (freshUser == null) {
            showError("Gagal memuat data pengguna!");
            return;
        }

        freshUser.setPassword(newPass);
        if (penggunaDAO.update(freshUser)) {
            user.setPassword(newPass);
            showInfo("Password berhasil diubah!");
            txtOldPass.clear();
            txtNewPass.clear();
            txtConfirmPass.clear();
        } else {
            showError("Gagal mengubah password!");
        }
    }

    private void handleAddUser() {
        FXPenggunaDialog dialog = new FXPenggunaDialog(getStage(), "Tambah Pengguna", null);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Pengguna p = dialog.getPengguna();
            if (penggunaDAO.insert(p)) {
                showInfo("Pengguna berhasil ditambahkan!");
                loadData();
            } else {
                showError("Gagal menambahkan pengguna!");
            }
        }
    }

    private void handleEditUser(Pengguna p) {
        FXPenggunaDialog dialog = new FXPenggunaDialog(getStage(), "Edit Pengguna", p);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Pengguna updated = dialog.getPengguna();
            if (penggunaDAO.update(updated)) {
                showInfo("Pengguna berhasil diperbarui!");
                // If editing self, update session
                Pengguna current = SessionManager.getCurrentUser();
                if (current != null && current.getIdPenggunaAsInt() == updated.getIdPenggunaAsInt()) {
                    SessionManager.setCurrentUser(updated);
                }
                loadData();
            } else {
                showError("Gagal memperbarui pengguna!");
            }
        }
    }

    private void handleToggleStatus(Pengguna p) {
        String currentStatus = p.getStatus();
        String newStatus = "aktif".equalsIgnoreCase(currentStatus) ? "nonaktif" : "aktif";

        Pengguna fresh = penggunaDAO.getById(p.getIdPenggunaAsInt());
        if (fresh == null) return;

        fresh.setStatus(newStatus);
        if (penggunaDAO.update(fresh)) {
            showInfo("Status pengguna diubah menjadi: " + newStatus.substring(0, 1).toUpperCase() + newStatus.substring(1));
            loadData();
        }
    }

    private void handleDeleteUser(Pengguna p) {
        // Prevent deleting self
        if (SessionManager.getCurrentUser() != null &&
            SessionManager.getCurrentUser().getIdPenggunaAsInt() == p.getIdPenggunaAsInt()) {
            showWarning("Anda tidak dapat menghapus akun Anda sendiri!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(getStage());
        alert.setTitle("Hapus Pengguna");
        alert.setHeaderText(null);
        alert.setContentText("Apakah Anda yakin ingin menghapus pengguna \"" + p.getNamaLengkap() + "\"?");
        if (alert.showAndWait().orElse(null) == ButtonType.OK) {
            if (penggunaDAO.delete(p.getIdPenggunaAsInt())) {
                showInfo("Pengguna berhasil dihapus!");
                loadData();
            } else {
                showError("Gagal menghapus pengguna!");
            }
        }
    }

    private Stage getStage() {
        return (Stage) root.getScene().getWindow();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.initOwner(getStage()); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void showWarning(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING); a.initOwner(getStage()); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.initOwner(getStage()); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
