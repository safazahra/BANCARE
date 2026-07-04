package bancare.view;

import bancare.dao.PoskoDAO;
import bancare.model.Bantuan;
import bancare.model.Posko;
import bancare.util.UIHelper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.paint.Color;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

public class FXBantuanDialog extends Stage {
    private TextField txtDeskripsi, txtJumlah, txtSatuan, txtSumber;
    private TextField txtTanggal;
    private ComboBox<String> cmbJenis, cmbStatus, cmbVerifikasi;
    private ComboBox<PoskoItem> cmbPosko;
    private Button btnSave, btnCancel;
    private Bantuan bantuan;
    private boolean confirmed = false;
    private PoskoDAO poskoDAO;

    public FXBantuanDialog(Window owner, String title, Bantuan existingBantuan) {
        this.bantuan = existingBantuan;
        this.poskoDAO = new PoskoDAO();

        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(title);
        setResizable(false);

        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");

        // ── Header ──
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 25, 16, 25));
        header.setStyle("-fx-background-color: white; -fx-border-color: transparent transparent " + UIHelper.CARD_BORDER + " transparent; -fx-border-width: 0 0 1 0;");

        FontIcon headerIcon = new FontIcon("fth-package");
        headerIcon.setIconSize(20);
        headerIcon.setIconColor(Color.web("#2563eb"));

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");

        header.getChildren().addAll(headerIcon, lblTitle);

        // ── Form Content ──
        VBox formContent = new VBox(20);
        formContent.setPadding(new Insets(20, 25, 10, 25));

        // Section 1: Info Bantuan
        VBox sectionInfo = new VBox(14);
        Label lblSectionInfo = createSectionLabel("Informasi Bantuan");

        // Row 1: Jenis + Deskripsi
        HBox row1 = new HBox(15);
        cmbJenis = new ComboBox<>(FXCollections.observableArrayList("Makanan", "Pakaian", "Obat-obatan", "Uang", "Lainnya"));
        cmbJenis.getSelectionModel().selectFirst();
        cmbJenis.setMaxWidth(Double.MAX_VALUE);
        cmbJenis.setPrefHeight(36);

        txtDeskripsi = new TextField();
        txtDeskripsi.setPrefHeight(36);
        txtDeskripsi.setPromptText("Contoh: Nasi bungkus, P3K, dll");

        VBox fJenis = createFormField("Jenis Bantuan", cmbJenis);
        VBox fDeskripsi = createFormField("Deskripsi", txtDeskripsi);
        HBox.setHgrow(fJenis, Priority.ALWAYS);
        HBox.setHgrow(fDeskripsi, Priority.ALWAYS);
        row1.getChildren().addAll(fJenis, fDeskripsi);

        // Row 2: Jumlah + Satuan + Tanggal
        HBox row2 = new HBox(15);
        txtJumlah = new TextField();
        txtJumlah.setPrefHeight(36);
        txtJumlah.setPromptText("0");

        txtSatuan = new TextField();
        txtSatuan.setPrefHeight(36);
        txtSatuan.setPromptText("paket / pcs / dus");

        txtTanggal = new TextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        txtTanggal.setPrefHeight(36);

        VBox fJumlah = createFormField("Jumlah", txtJumlah);
        VBox fSatuan = createFormField("Satuan", txtSatuan);
        VBox fTanggal = createFormField("Tanggal", txtTanggal);
        HBox.setHgrow(fJumlah, Priority.ALWAYS);
        HBox.setHgrow(fSatuan, Priority.ALWAYS);
        HBox.setHgrow(fTanggal, Priority.ALWAYS);
        row2.getChildren().addAll(fJumlah, fSatuan, fTanggal);

        sectionInfo.getChildren().addAll(lblSectionInfo, row1, row2);

        // Section 2: Sumber & Lokasi
        VBox sectionSource = new VBox(14);
        Label lblSectionSource = createSectionLabel("Sumber & Lokasi");

        HBox row3 = new HBox(15);
        txtSumber = new TextField();
        txtSumber.setPrefHeight(36);
        txtSumber.setPromptText("Donatur / PMI / BNPB");

        cmbPosko = new ComboBox<>();
        cmbPosko.setMaxWidth(Double.MAX_VALUE);
        cmbPosko.setPrefHeight(36);
        loadPosko();

        VBox fSumber = createFormField("Sumber Bantuan", txtSumber);
        VBox fPosko = createFormField("Posko Tujuan", cmbPosko);
        HBox.setHgrow(fSumber, Priority.ALWAYS);
        HBox.setHgrow(fPosko, Priority.ALWAYS);
        row3.getChildren().addAll(fSumber, fPosko);

        sectionSource.getChildren().addAll(lblSectionSource, row3);

        // Section 3: Status
        VBox sectionStatus = new VBox(14);
        Label lblSectionStatus = createSectionLabel("Status");

        HBox row4 = new HBox(15);
        cmbStatus = new ComboBox<>(FXCollections.observableArrayList("Tersedia", "Sedang Distribusi", "Terdistribusi"));
        cmbStatus.getSelectionModel().selectFirst();
        cmbStatus.setMaxWidth(Double.MAX_VALUE);
        cmbStatus.setPrefHeight(36);

        cmbVerifikasi = new ComboBox<>(FXCollections.observableArrayList("Menunggu", "Diverifikasi", "Ditolak"));
        cmbVerifikasi.getSelectionModel().selectFirst();
        cmbVerifikasi.setMaxWidth(Double.MAX_VALUE);
        cmbVerifikasi.setPrefHeight(36);

        VBox fStatus = createFormField("Status Distribusi", cmbStatus);
        VBox fVerifikasi = createFormField("Status Verifikasi", cmbVerifikasi);
        HBox.setHgrow(fStatus, Priority.ALWAYS);
        HBox.setHgrow(fVerifikasi, Priority.ALWAYS);
        row4.getChildren().addAll(fStatus, fVerifikasi);

        sectionStatus.getChildren().addAll(lblSectionStatus, row4);

        formContent.getChildren().addAll(sectionInfo, sectionSource, sectionStatus);

        // ── Footer (Buttons) ──
        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(16, 25, 20, 25));
        footer.setStyle("-fx-background-color: white; -fx-border-color: " + UIHelper.CARD_BORDER + " transparent transparent transparent; -fx-border-width: 1 0 0 0;");

        btnCancel = new Button("Batal");
        btnCancel.setPrefHeight(38);
        btnCancel.setPrefWidth(100);
        btnCancel.setStyle("-fx-background-color: white; -fx-border-color: " + UIHelper.CARD_BORDER + "; -fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-cursor: hand;");
        btnCancel.setOnAction(e -> handleCancel());

        btnSave = new Button("Simpan");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setPrefHeight(38);
        btnSave.setPrefWidth(120);
        btnSave.setOnAction(e -> handleSave());

        footer.getChildren().addAll(btnCancel, btnSave);

        // Fill form if editing
        if (existingBantuan != null) {
            fillForm(existingBantuan);
        }

        root.getChildren().addAll(header, formContent, footer);

        Scene scene = new Scene(root, 520, 580);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        setScene(scene);
    }

    private Label createSectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
        return lbl;
    }

    private VBox createFormField(String labelText, Node field) {
        VBox box = new VBox(5);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");
        box.getChildren().addAll(label, field);
        return box;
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

    private void fillForm(Bantuan b) {
        cmbJenis.setValue(b.getJenisBantuan());
        txtDeskripsi.setText(b.getDeskripsi());
        txtJumlah.setText(String.valueOf(b.getJumlah()));
        txtSatuan.setText(b.getSatuan());
        txtSumber.setText(b.getSumberBantuan());
        if (b.getTanggalDiterima() != null) {
            txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(b.getTanggalDiterima()));
        }
        cmbStatus.setValue(b.getStatusDistribusi());
        cmbVerifikasi.setValue(b.getStatusVerifikasi());

        for (PoskoItem item : cmbPosko.getItems()) {
            if (item.getId() == b.getIdPosko()) {
                cmbPosko.setValue(item);
                break;
            }
        }
    }

    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        if (bantuan == null) {
            bantuan = new Bantuan();
        }
        bantuan.setJenisBantuan(cmbJenis.getValue());
        bantuan.setDeskripsi(txtDeskripsi.getText().trim());
        bantuan.setJumlah(Double.parseDouble(txtJumlah.getText().trim()));
        bantuan.setSatuan(txtSatuan.getText().trim());
        bantuan.setSumberBantuan(txtSumber.getText().trim());

        try {
            bantuan.setTanggalDiterima(Date.valueOf(txtTanggal.getText().trim()));
        } catch (Exception e) {
            bantuan.setTanggalDiterima(new Date(System.currentTimeMillis()));
        }

        bantuan.setStatusDistribusi(cmbStatus.getValue());
        bantuan.setStatusVerifikasi(cmbVerifikasi.getValue());

        PoskoItem selectedPosko = cmbPosko.getValue();
        if (selectedPosko != null) {
            bantuan.setIdPosko(selectedPosko.getId());
        }

        confirmed = true;
        close();
    }

    private void handleCancel() {
        confirmed = false;
        close();
    }

    private boolean validateInput() {
        if (txtDeskripsi.getText().trim().isEmpty()) {
            showError("Deskripsi harus diisi!");
            return false;
        }
        try {
            double jumlah = Double.parseDouble(txtJumlah.getText().trim());
            if (jumlah < 0) {
                showError("Jumlah tidak valid!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Jumlah harus berupa angka!");
            return false;
        }
        if (txtSatuan.getText().trim().isEmpty()) {
            showError("Satuan harus diisi!");
            return false;
        }
        return true;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(this);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Bantuan getBantuan() {
        return bantuan;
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
