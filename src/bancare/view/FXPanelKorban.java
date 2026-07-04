package bancare.view;

import bancare.dao.KorbanDAO;
import bancare.model.Korban;
import bancare.util.DatabaseConnection;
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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

@SuppressWarnings("deprecation")
public class FXPanelKorban {
    private BorderPane root;
    private TableView<Korban> tableKorban;
    private ObservableList<Korban> korbanData = FXCollections.observableArrayList();
    private TextField txtSearch;
    private KorbanDAO korbanDAO;

    // Detail Panel
    private Label lblDetailName, lblDetailId;
    private Label txtDetailKondisi, txtDetailKebutuhan, lblStatusBantuan, lblDetailKeluarga;
    private StackPane avatarPane;
    private Button btnVerifikasi;
    private Korban selectedKorban = null;

    public FXPanelKorban() {
        korbanDAO = new KorbanDAO();
        buildUI();
    }

    public Node getView() {
        return root;
    }

    @SuppressWarnings("unchecked")
    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");
        root.setPadding(new Insets(25));

        // Left section
        VBox leftPanel = new VBox(15);
        leftPanel.setPadding(Insets.EMPTY);

        // Top: Search + Tambah Korban Button
        HBox topPanel = new HBox(10);
        topPanel.setAlignment(Pos.CENTER_LEFT);

        // Search container with Magnifying Glass
        StackPane searchContainer = new StackPane();
        searchContainer.setMaxWidth(280);
        searchContainer.setPrefWidth(280);

        txtSearch = new TextField();
        txtSearch.setPromptText("Cari nama korban...");
        txtSearch.setPrefHeight(38);
        txtSearch.setStyle("-fx-padding: 0 10 0 35; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: #cbd5e1; -fx-background-color: white;");
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());

        FontIcon searchIcon = new FontIcon("fth-search");
        searchIcon.setIconSize(16);
        searchIcon.setIconColor(Color.web("#94a3b8"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));

        searchContainer.getChildren().addAll(txtSearch, searchIcon);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAdd = new Button("+ Tambah Korban");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setPrefHeight(38);
        btnAdd.setOnAction(e -> handleAdd());

        topPanel.getChildren().addAll(searchContainer, spacer, btnAdd);

        // Table
        VBox tableCard = new VBox();
        tableCard.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-color: -card-border; -fx-border-width: 1; -fx-border-radius: 16;");
        tableCard.setPadding(new Insets(10));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        tableKorban = new TableView<>();
        tableKorban.setItems(korbanData);

        TableColumn<Korban, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cd -> new SimpleStringProperty(String.format("K-%03d", cd.getValue().getIdKorbanAsInt())));
        colId.setPrefWidth(70);
        colId.setCellFactory(col -> new TableCell<Korban, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #64748b;");
                }
            }
        });

        TableColumn<Korban, String> colNama = new TableColumn<>("Nama Korban");
        colNama.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNamaLengkap()));
        colNama.setPrefWidth(140);
        colNama.setCellFactory(col -> new TableCell<Korban, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
                }
            }
        });

        TableColumn<Korban, String> colUmur = new TableColumn<>("Umur");
        colUmur.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getUsia() + "\nthn"));
        colUmur.setPrefWidth(70);
        colUmur.setCellFactory(col -> new TableCell<Korban, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #64748b; -fx-line-spacing: -2;");
                }
            }
        });

        TableColumn<Korban, String> colAlamat = new TableColumn<>("Alamat Terdampak");
        colAlamat.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getAlamat()));
        colAlamat.setPrefWidth(230);
        colAlamat.setCellFactory(col -> new TableCell<Korban, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #475569;");
                }
            }
        });

        TableColumn<Korban, String> colPrioritas = new TableColumn<>("Prioritas");
        colPrioritas.setCellValueFactory(cd -> {
            double skor = cd.getValue().getSkorPrioritas();
            String priority = "Rendah";
            if (skor >= 80) priority = "Darurat";
            else if (skor >= 60) priority = "Tinggi";
            else if (skor >= 40) priority = "Sedang";
            return new SimpleStringProperty(priority);
        });
        colPrioritas.setPrefWidth(110);
        colPrioritas.setCellFactory(col -> new TableCell<Korban, String>() {
            {
                setAlignment(Pos.CENTER);
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UIHelper.createBadge(item));
                }
            }
        });

        tableKorban.getColumns().addAll(colId, colNama, colUmur, colAlamat, colPrioritas);
        tableKorban.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Row factory for right-click edit/delete and double-click to edit
        tableKorban.setRowFactory(tv -> {
            TableRow<Korban> row = new TableRow<>();
            
            ContextMenu contextMenu = new ContextMenu();
            MenuItem editItem = new MenuItem("Edit Data");
            editItem.setOnAction(e -> handleEdit());
            MenuItem deleteItem = new MenuItem("Hapus Data");
            deleteItem.setOnAction(e -> handleDelete());
            contextMenu.getItems().addAll(editItem, deleteItem);
            
            row.contextMenuProperty().bind(
                javafx.beans.binding.Bindings.when(row.emptyProperty())
                .then((ContextMenu) null)
                .otherwise(contextMenu)
            );
            
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    handleEdit();
                }
            });
            return row;
        });

        tableKorban.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedKorban = newVal;
            if (newVal != null) {
                selectedKorban = korbanDAO.getById(newVal.getIdKorbanAsInt());
                showDetail();
            } else {
                clearDetail();
            }
        });

        VBox.setVgrow(tableKorban, Priority.ALWAYS);
        tableCard.getChildren().add(tableKorban);

        leftPanel.getChildren().addAll(topPanel, tableCard);
        VBox.setVgrow(leftPanel, Priority.ALWAYS);

        // Right detail panel
        VBox detailPanel = createDetailPanel();
        BorderPane.setMargin(detailPanel, new Insets(0, 0, 0, 20));

        root.setCenter(leftPanel);
        root.setRight(detailPanel);
    }

    private VBox createDetailPanel() {
        VBox panel = new VBox(0);
        panel.getStyleClass().add("detail-panel");
        panel.setAlignment(Pos.TOP_CENTER);

        Label lblTitle = new Label("Detail Korban");
        lblTitle.getStyleClass().add("detail-panel-title");
        VBox.setMargin(lblTitle, new Insets(0, 0, 25, 0));

        // Avatar
        avatarPane = new StackPane();
        avatarPane.setStyle("-fx-background-color: #dbeafe; -fx-background-radius: 40;");
        avatarPane.setPrefSize(80, 80);
        avatarPane.setMinSize(80, 80);
        avatarPane.setMaxSize(80, 80);
        Label avatarLabel = new Label("?");
        avatarLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.ACCENT_BLUE + ";");
        avatarPane.getChildren().add(avatarLabel);
        VBox.setMargin(avatarPane, new Insets(0, 0, 15, 0));

        lblDetailName = new Label("Pilih korban");
        lblDetailName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");

        lblDetailId = new Label("ID: -");
        lblDetailId.setStyle("-fx-font-size: 13px; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");
        VBox.setMargin(lblDetailId, new Insets(0, 0, 30, 0));

        // Instantiate details components
        Label lblKondisiTitle = new Label("KONDISI");
        lblKondisiTitle.getStyleClass().add("detail-section-title");
        txtDetailKondisi = new Label("-");
        txtDetailKondisi.getStyleClass().add("detail-content-text");
        txtDetailKondisi.setWrapText(true);
        txtDetailKondisi.setMaxWidth(290);

        Label lblKebutuhanTitle = new Label("KEBUTUHAN");
        lblKebutuhanTitle.getStyleClass().add("detail-section-title");
        txtDetailKebutuhan = new Label("-");
        txtDetailKebutuhan.getStyleClass().add("detail-content-text");
        txtDetailKebutuhan.setWrapText(true);
        txtDetailKebutuhan.setMaxWidth(290);

        Label lblBantuanTitle = new Label("STATUS BANTUAN");
        lblBantuanTitle.getStyleClass().add("detail-section-title");
        lblStatusBantuan = new Label("-");
        lblStatusBantuan.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");

        Label lblKeluargaTitle = new Label("JUMLAH KELUARGA");
        lblKeluargaTitle.getStyleClass().add("detail-section-title");
        lblDetailKeluarga = new Label("-");
        lblDetailKeluarga.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");

        // Wrap details in a left-aligned container
        VBox detailsBox = new VBox(0);
        detailsBox.setAlignment(Pos.TOP_LEFT);
        detailsBox.setMaxWidth(290);

        // Kondisi Box
        VBox kondisiBox = new VBox(4);
        kondisiBox.setAlignment(Pos.TOP_LEFT);
        kondisiBox.getChildren().addAll(lblKondisiTitle, txtDetailKondisi);
        VBox.setMargin(kondisiBox, new Insets(0, 0, 20, 0));

        // Kebutuhan Box
        VBox kebutuhanBox = new VBox(4);
        kebutuhanBox.setAlignment(Pos.TOP_LEFT);
        kebutuhanBox.getChildren().addAll(lblKebutuhanTitle, txtDetailKebutuhan);
        VBox.setMargin(kebutuhanBox, new Insets(0, 0, 20, 0));

        // Keluarga Box
        VBox keluargaBox = new VBox(4);
        keluargaBox.setAlignment(Pos.TOP_LEFT);
        keluargaBox.getChildren().addAll(lblKeluargaTitle, lblDetailKeluarga);
        VBox.setMargin(keluargaBox, new Insets(0, 0, 20, 0));

        // Bantuan Box
        VBox bantuanBox = new VBox(4);
        bantuanBox.setAlignment(Pos.TOP_LEFT);
        bantuanBox.getChildren().addAll(lblBantuanTitle, lblStatusBantuan);
        VBox.setMargin(bantuanBox, new Insets(0, 0, 20, 0));

        detailsBox.getChildren().addAll(kondisiBox, kebutuhanBox, keluargaBox, bantuanBox);

        Region glue = new Region();
        VBox.setVgrow(glue, Priority.ALWAYS);

        btnVerifikasi = new Button("Verifikasi Data");
        btnVerifikasi.getStyleClass().add("btn-primary-dark");
        btnVerifikasi.setPrefWidth(290);
        btnVerifikasi.setPrefHeight(44);
        btnVerifikasi.setDisable(true);
        btnVerifikasi.setOnAction(e -> handleVerifikasi());

        panel.getChildren().addAll(lblTitle, avatarPane, lblDetailName, lblDetailId, detailsBox, glue, btnVerifikasi);

        return panel;
    }

    public void loadData() {
        korbanData.clear();
        List<Korban> list = korbanDAO.getAll();
        for (Korban k : list) {
            if (k.getNik() != null && k.getNik().startsWith("POSKO_")) continue;
            korbanData.add(k);
        }
        clearDetail();
    }

    private void handleSearch() {
        String text = txtSearch.getText().trim();
        if (text.isEmpty()) {
            loadData();
            return;
        }
        korbanData.clear();
        List<Korban> list = korbanDAO.search(text);
        korbanData.addAll(list);
        clearDetail();
    }

    private void showDetail() {
        if (selectedKorban == null) return;

        ((Label) avatarPane.getChildren().get(0)).setText(UIHelper.getInitials(selectedKorban.getNamaLengkap()));
        lblDetailName.setText(selectedKorban.getNamaLengkap());
        lblDetailId.setText(String.format("ID: K-%03d", selectedKorban.getIdKorbanAsInt()));

        String gender = selectedKorban.getJenisKelamin();
        String kategoriUsia = selectedKorban.getUsia() >= 60 ? "Lansia" : (selectedKorban.getUsia() < 5 ? "Balita" : "Dewasa");
        String kesehatan = selectedKorban.getStatusKesehatan().toLowerCase();
        txtDetailKondisi.setText(kategoriUsia + " (" + gender + "), " + kesehatan + ".");

        String kebutuhan = selectedKorban.getKebutuhanMendesak();
        txtDetailKebutuhan.setText(kebutuhan == null || kebutuhan.trim().isEmpty() ? "Tidak ada kebutuhan mendesak." : kebutuhan);

        boolean receivedBantuan = checkBantuanStatus(selectedKorban.getIdKorbanAsInt());
        if (receivedBantuan) {
            lblStatusBantuan.setText("Sudah Menerima");
            lblStatusBantuan.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.BADGE_AMAN_FG + ";");
        } else {
            lblStatusBantuan.setText("⚠ Belum Menerima");
            lblStatusBantuan.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.BADGE_DARURAT_FG + ";");
        }

        if ("Diverifikasi".equals(selectedKorban.getStatusVerifikasi())) {
            btnVerifikasi.setDisable(true);
            btnVerifikasi.setText("Sudah Diverifikasi");
        } else {
            btnVerifikasi.setDisable(false);
            btnVerifikasi.setText("Verifikasi Data");
        }
        lblDetailKeluarga.setText(selectedKorban.getJumlahAnggotaKeluarga() + " jiwa");
    }

    private void clearDetail() {
        selectedKorban = null;
        if (avatarPane.getChildren().size() > 0) {
            ((Label) avatarPane.getChildren().get(0)).setText("?");
        }
        lblDetailName.setText("Pilih korban");
        lblDetailId.setText("ID: -");
        txtDetailKondisi.setText("-");
        txtDetailKebutuhan.setText("-");
        lblDetailKeluarga.setText("-");
        lblStatusBantuan.setText("-");
        lblStatusBantuan.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");
        btnVerifikasi.setDisable(true);
        btnVerifikasi.setText("Verifikasi Data");
    }

    private boolean checkBantuanStatus(int korbanId) {
        String query = "SELECT COUNT(*) FROM distribusi_bantuan WHERE id_korban = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, korbanId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void handleVerifikasi() {
        if (selectedKorban == null) return;
        selectedKorban.setStatusVerifikasi("Diverifikasi");
        selectedKorban.hitungSkorPrioritas();
        if (korbanDAO.update(selectedKorban)) {
            showInfo("Data korban berhasil diverifikasi!");
            loadData();
        } else {
            showError("Gagal memverifikasi data korban!");
        }
    }

    private void handleAdd() {
        FXKorbanDialog dialog = new FXKorbanDialog(getStage(), "Tambah Korban", null);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Korban korban = dialog.getKorban();
            korban.hitungSkorPrioritas();
            if (korbanDAO.insert(korban)) {
                showInfo("Data berhasil ditambahkan!");
                loadData();
            } else {
                showError("Gagal menambahkan data!");
            }
        }
    }

    private void handleEdit() {
        if (selectedKorban == null) { showInfo("Pilih data yang akan diedit!"); return; }
        FXKorbanDialog dialog = new FXKorbanDialog(getStage(), "Edit Korban", selectedKorban);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Korban updated = dialog.getKorban();
            updated.setIdKorban(selectedKorban.getIdKorban());
            updated.hitungSkorPrioritas();
            if (korbanDAO.update(updated)) {
                showInfo("Data berhasil diupdate!");
                loadData();
            } else {
                showError("Gagal mengupdate data!");
            }
        }
    }

    private void handleDelete() {
        if (selectedKorban == null) { showInfo("Pilih data yang akan dihapus!"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Apakah Anda yakin ingin menghapus data korban ini?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                if (korbanDAO.delete(selectedKorban.getIdKorbanAsInt())) {
                    showInfo("Data berhasil dihapus!");
                    loadData();
                } else {
                    showError("Gagal menghapus data!");
                }
            }
        });
    }


    private Stage getStage() {
        return (Stage) root.getScene().getWindow();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
