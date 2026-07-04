package bancare.view;

import bancare.dao.BantuanDAO;
import bancare.dao.KorbanDAO;
import bancare.dao.DistribusiBantuanDAO;
import bancare.model.Bantuan;
import bancare.model.Korban;
import bancare.model.DistribusiBantuan;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.HashMap;
import bancare.dao.PoskoDAO;
import bancare.model.Posko;

import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.paint.Color;

@SuppressWarnings("deprecation")
public class FXPanelBantuan {
    private BorderPane root;
    private BantuanDAO bantuanDAO;
    private KorbanDAO korbanDAO;
    private DistribusiBantuanDAO distribusiDAO;

    // Stat Labels
    private Label lblMakananVal, lblObatVal, lblSelimutVal, lblAirVal;

    // Form Components
    private ComboBox<String> cbRecipient;
    private ComboBox<String> cbBantuanType;
    private TextField txtQuantity;
    private TextField txtDate;

    // History Table
    private TableView<DistribusiBantuan> tableHistory;
    private ObservableList<DistribusiBantuan> historyData = FXCollections.observableArrayList();

    // Inventory Table (Tab 2)
    private TableView<Bantuan> tableInventory;
    private ObservableList<Bantuan> inventoryData = FXCollections.observableArrayList();
    private PoskoDAO poskoDAO = new PoskoDAO();
    private HashMap<Integer, String> poskoMap = new HashMap<>();

    public FXPanelBantuan() {
        bantuanDAO = new BantuanDAO();
        korbanDAO = new KorbanDAO();
        distribusiDAO = new DistribusiBantuanDAO();
        buildUI();
    }

    public Node getView() {
        return root;
    }

    @SuppressWarnings("unchecked")
    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");

        // 1. Top Panel (Stat Cards)
        HBox topRow = new HBox(20);

        lblMakananVal = new Label("0 paket");
        lblObatVal = new Label("0 paket");
        lblSelimutVal = new Label("0 pcs");
        lblAirVal = new Label("0 dus");

        topRow.getChildren().addAll(
            createStatCard("Makanan", lblMakananVal, "fth-package", "#fff7ed", "#f59e0b"),
            createStatCard("Obat-obatan", lblObatVal, "fth-heart", "#fef2f2", "#ef4444"),
            createStatCard("Selimut", lblSelimutVal, "fth-gift", "#f5f3ff", "#7c3aed"),
            createStatCard("Air Bersih", lblAirVal, "fth-droplet", "#eff6ff", "#3b82f6")
        );

        for (Node n : topRow.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        // 2. Main Content Split Pane layout (Left Form, Right History Table)
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        VBox.setVgrow(grid, Priority.ALWAYS);

        // Left Form Panel
        VBox formCard = new VBox(15);
        formCard.getStyleClass().add("card");
        formCard.setPadding(new Insets(25));
        formCard.setMinWidth(340);
        formCard.setPrefWidth(340);

        Label lblFormTitle = new Label("Form Salurkan Bantuan");
        lblFormTitle.getStyleClass().add("card-title");
        lblFormTitle.setStyle("-fx-font-size: 16px;");

        cbRecipient = new ComboBox<>();
        cbRecipient.setMaxWidth(Double.MAX_VALUE);
        cbRecipient.setPrefHeight(38);

        cbBantuanType = new ComboBox<>(FXCollections.observableArrayList("Makanan", "Obat-obatan", "Selimut", "Air Bersih"));
        cbBantuanType.setMaxWidth(Double.MAX_VALUE);
        cbBantuanType.setPrefHeight(38);
        cbBantuanType.getSelectionModel().selectFirst();

        txtQuantity = new TextField("1");
        txtQuantity.setPrefHeight(38);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        txtDate = new TextField(sdf.format(new Date()));
        txtDate.setPrefHeight(38);

        Button btnDistribute = new Button("Salurkan Bantuan");
        btnDistribute.getStyleClass().add("btn-primary");
        btnDistribute.setMaxWidth(Double.MAX_VALUE);
        btnDistribute.setPrefHeight(44);
        btnDistribute.setOnAction(e -> handleDistribute());

        formCard.getChildren().addAll(
            lblFormTitle,
            createFormField("Pilih Korban", cbRecipient),
            createFormField("Jenis Bantuan", cbBantuanType),
            createFormField("Jumlah", txtQuantity),
            createFormField("Tanggal", txtDate),
            btnDistribute
        );

        // Right History Table Panel
        VBox historyCard = new VBox(15);
        historyCard.getStyleClass().add("card");
        historyCard.setPadding(new Insets(25));
        GridPane.setHgrow(historyCard, Priority.ALWAYS);
        GridPane.setVgrow(historyCard, Priority.ALWAYS);

        Label lblHistoryTitle = new Label("Riwayat Distribusi");
        lblHistoryTitle.getStyleClass().add("card-title");
        lblHistoryTitle.setStyle("-fx-font-size: 16px;");

        tableHistory = new TableView<>();
        tableHistory.setItems(historyData);

        TableColumn<DistribusiBantuan, String> colTrx = new TableColumn<>("ID Transaksi");
        colTrx.setCellValueFactory(cd -> new SimpleStringProperty(String.format("TRX-%03d", cd.getValue().getIdDistribusi())));
        colTrx.setPrefWidth(90);
        colTrx.setCellFactory(column -> new TableCell<DistribusiBantuan, String>() {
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

        TableColumn<DistribusiBantuan, String> colRecipient = new TableColumn<>("Penerima");
        colRecipient.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNamaPenerima()));
        colRecipient.setPrefWidth(140);
        colRecipient.setCellFactory(column -> new TableCell<DistribusiBantuan, String>() {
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

        TableColumn<DistribusiBantuan, String> colAid = new TableColumn<>("Bantuan");
        colAid.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getJenisBantuan()));
        colAid.setPrefWidth(110);

        TableColumn<DistribusiBantuan, String> colQty = new TableColumn<>("Jumlah");
        colQty.setCellValueFactory(cd -> new SimpleStringProperty((int) cd.getValue().getJumlahDiberikan() + " " + (cd.getValue().getSatuan() != null ? cd.getValue().getSatuan() : "paket")));
        colQty.setPrefWidth(90);
        colQty.setCellFactory(column -> new TableCell<DistribusiBantuan, String>() {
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

        TableColumn<DistribusiBantuan, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus()));
        colStatus.setPrefWidth(110);
        colStatus.setCellFactory(column -> new TableCell<DistribusiBantuan, String>() {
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

        tableHistory.getColumns().addAll(colTrx, colRecipient, colAid, colQty, colStatus);
        tableHistory.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tableHistory, Priority.ALWAYS);

        historyCard.getChildren().addAll(lblHistoryTitle, tableHistory);

        grid.add(formCard, 0, 0);
        grid.add(historyCard, 1, 0);

        ColumnConstraints formCol = new ColumnConstraints();
        formCol.setPercentWidth(35);
        ColumnConstraints historyCol = new ColumnConstraints();
        historyCol.setPercentWidth(65);
        grid.getColumnConstraints().addAll(formCol, historyCol);

        // TabPane setup
        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("tab-pane");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        // Tab 1: Penyaluran & Riwayat
        Tab tabDistribusi = new Tab("Penyaluran & Riwayat");
        tabDistribusi.setContent(grid);

        // Tab 2: Manajemen Stok & Verifikasi Bantuan
        Tab tabInventory = new Tab("Manajemen Stok & Verifikasi Bantuan");
        
        VBox invContainer = new VBox(15);
        invContainer.setPadding(new Insets(10, 0, 0, 0));
        VBox.setVgrow(invContainer, Priority.ALWAYS);

        // Add Bantuan bar
        HBox invHeader = new HBox();
        invHeader.setAlignment(Pos.CENTER_LEFT);
        Label invTitle = new Label("Daftar Inventaris Stok Gudang");
        invTitle.getStyleClass().add("card-title");
        invTitle.setStyle("-fx-font-size: 15px;");
        
        Region invSpacer = new Region();
        HBox.setHgrow(invSpacer, Priority.ALWAYS);
        
        Button btnAddBantuan = new Button("+ Tambah Stok Bantuan");
        btnAddBantuan.getStyleClass().add("btn-primary");
        btnAddBantuan.setPrefHeight(34);
        btnAddBantuan.setOnAction(e -> handleAddBantuan());
        invHeader.getChildren().addAll(invTitle, invSpacer, btnAddBantuan);

        VBox invTableCard = new VBox(10);
        invTableCard.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-color: -card-border; -fx-border-width: 1; -fx-border-radius: 16;");
        invTableCard.setPadding(new Insets(10));
        VBox.setVgrow(invTableCard, Priority.ALWAYS);

        tableInventory = new TableView<>();
        tableInventory.setItems(inventoryData);
        VBox.setVgrow(tableInventory, Priority.ALWAYS);

        // Define Inventory Columns
        TableColumn<Bantuan, String> colInvId = new TableColumn<>("ID");
        colInvId.setCellValueFactory(cd -> new SimpleStringProperty(String.format("B-%02d", cd.getValue().getIdBantuanAsInt())));
        colInvId.setPrefWidth(60);
        colInvId.setCellFactory(column -> new TableCell<Bantuan, String>() {
            { setAlignment(Pos.CENTER); }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); }
                else { setText(item); setStyle("-fx-text-fill: #64748b;"); }
            }
        });

        TableColumn<Bantuan, String> colInvJenis = new TableColumn<>("Jenis Bantuan");
        colInvJenis.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getJenisBantuan()));
        colInvJenis.setPrefWidth(120);
        colInvJenis.setCellFactory(column -> new TableCell<Bantuan, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); }
                else { setText(item); setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";"); }
            }
        });

        TableColumn<Bantuan, String> colInvDesc = new TableColumn<>("Deskripsi");
        colInvDesc.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDeskripsi()));
        colInvDesc.setPrefWidth(150);

        TableColumn<Bantuan, String> colInvQty = new TableColumn<>("Jumlah Stok");
        colInvQty.setCellValueFactory(cd -> new SimpleStringProperty((int) cd.getValue().getJumlah() + " " + (cd.getValue().getSatuan() != null ? cd.getValue().getSatuan() : "paket")));
        colInvQty.setPrefWidth(100);

        TableColumn<Bantuan, String> colInvSumber = new TableColumn<>("Sumber");
        colInvSumber.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getSumberBantuan()));
        colInvSumber.setPrefWidth(120);

        TableColumn<Bantuan, String> colInvPosko = new TableColumn<>("Area Posko");
        colInvPosko.setCellValueFactory(cd -> new SimpleStringProperty(poskoMap.getOrDefault(cd.getValue().getIdPosko(), "Umum")));
        colInvPosko.setPrefWidth(140);

        TableColumn<Bantuan, String> colInvStatus = new TableColumn<>("Status");
        colInvStatus.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatusDistribusi()));
        colInvStatus.setPrefWidth(120);
        colInvStatus.setCellFactory(column -> new TableCell<Bantuan, String>() {
            { setAlignment(Pos.CENTER); }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); }
                else { setGraphic(UIHelper.createBadge(item)); }
            }
        });

        TableColumn<Bantuan, String> colInvVerif = new TableColumn<>("Status Verifikasi");
        colInvVerif.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatusVerifikasi() != null ? cd.getValue().getStatusVerifikasi() : "Menunggu"));
        colInvVerif.setPrefWidth(130);
        colInvVerif.setCellFactory(column -> new TableCell<Bantuan, String>() {
            { setAlignment(Pos.CENTER); }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); }
                else { setGraphic(UIHelper.createBadge(item)); }
            }
        });

        tableInventory.getColumns().addAll(colInvId, colInvJenis, colInvDesc, colInvQty, colInvSumber, colInvPosko, colInvStatus, colInvVerif);
        tableInventory.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Row factory context menus and double click
        tableInventory.setRowFactory(tv -> {
            TableRow<Bantuan> row = new TableRow<>();
            ContextMenu contextMenu = new ContextMenu();

            MenuItem mVerify = new MenuItem("Verifikasi Bantuan");
            mVerify.setOnAction(e -> {
                Bantuan b = row.getItem();
                if (b != null) {
                    KorbanDAO verificationDAO = new KorbanDAO();
                    if (verificationDAO.verifikasiData("bantuan", b.getIdBantuanAsInt())) {
                        loadData();
                    }
                }
            });

            MenuItem mTolak = new MenuItem("Tolak Bantuan");
            mTolak.setOnAction(e -> {
                Bantuan b = row.getItem();
                if (b != null) {
                    KorbanDAO verificationDAO = new KorbanDAO();
                    verificationDAO.tolakData("bantuan", b.getIdBantuanAsInt());
                    loadData();
                }
            });

            MenuItem mEdit = new MenuItem("Ubah Stok");
            mEdit.setOnAction(e -> {
                Bantuan b = row.getItem();
                if (b != null) handleEditBantuan(b);
            });

            MenuItem mDelete = new MenuItem("Hapus Bantuan");
            mDelete.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
            mDelete.setOnAction(e -> {
                Bantuan b = row.getItem();
                if (b != null) handleDeleteBantuan(b);
            });

            contextMenu.getItems().addAll(mVerify, mTolak, mEdit, mDelete);

            row.contextMenuProperty().bind(
                javafx.beans.binding.Bindings.when(row.emptyProperty())
                .then((ContextMenu) null)
                .otherwise(contextMenu)
            );

            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Bantuan b = row.getItem();
                    if (b != null) handleEditBantuan(b);
                }
            });

            return row;
        });

        invTableCard.getChildren().add(tableInventory);
        invContainer.getChildren().addAll(invHeader, invTableCard);
        tabInventory.setContent(invContainer);

        tabPane.getTabs().addAll(tabDistribusi, tabInventory);

        // Wrap outer elements inside a single VBox with 20px spacing and 25px padding to match design system
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));
        mainContainer.getChildren().addAll(topRow, tabPane);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        root.setCenter(mainContainer);
    }

    private VBox createFormField(String labelText, Node field) {
        VBox box = new VBox(6);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-font-size: 13px;");
        box.getChildren().addAll(label, field);
        return box;
    }

    private HBox createStatCard(String title, Label valLabel, String iconName, String iconBg, String iconFg) {
        HBox card = new HBox(15);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setStyle("-fx-border-color: transparent transparent transparent " + iconFg + "; -fx-border-width: 0 0 0 4; -fx-background-radius: 12; -fx-border-radius: 12;");

        VBox textPanel = new VBox(4);
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-font-size: 13px;");
        valLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
        textPanel.getChildren().addAll(lblTitle, valLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().add("stat-icon-circle");
        iconBox.setStyle("-fx-background-color: " + iconBg + "; -fx-background-radius: 99; -fx-pref-width: 38; -fx-pref-height: 38; -fx-min-width: 38; -fx-min-height: 38;");

        FontIcon statIcon = new FontIcon(iconName);
        statIcon.setIconSize(18);
        statIcon.setIconColor(Color.web(iconFg));
        iconBox.getChildren().add(statIcon);

        card.getChildren().addAll(textPanel, spacer, iconBox);
        return card;
    }

    public void loadData() {
        // Load stock quantities
        double qtyMakanan = 0;
        double qtyObat = 0;
        double qtySelimut = 0;
        double qtyAir = 0;

        List<Bantuan> listBantuan = bantuanDAO.getAll();
        for (Bantuan b : listBantuan) {
            String type = b.getJenisBantuan();
            String desc = b.getDeskripsi() != null ? b.getDeskripsi().toLowerCase() : "";

            if ("Makanan".equalsIgnoreCase(type)) {
                qtyMakanan += b.getJumlah();
            } else if ("Obat-obatan".equalsIgnoreCase(type)) {
                qtyObat += b.getJumlah();
            } else if (desc.contains("selimut")) {
                qtySelimut += b.getJumlah();
            } else if (desc.contains("air")) {
                qtyAir += b.getJumlah();
            }
        }

        lblMakananVal.setText((int) qtyMakanan + " paket");
        lblObatVal.setText((int) qtyObat + " paket");
        lblSelimutVal.setText((int) qtySelimut + " pcs");
        lblAirVal.setText((int) qtyAir + " dus");

        // Load ComboBox Recipients
        cbRecipient.getItems().clear();
        List<Korban> victims = korbanDAO.getAll();
        for (Korban k : victims) {
            if (k.getNik() != null && k.getNik().startsWith("POSKO_")) {
                continue;
            }
            
            String priority = "Rendah";
            if (k.getSkorPrioritas() >= 80) priority = "Darurat";
            else if (k.getSkorPrioritas() >= 60) priority = "Tinggi";
            else if (k.getSkorPrioritas() >= 40) priority = "Sedang";

            cbRecipient.getItems().add(String.format("K-%03d", k.getIdKorbanAsInt()) + " - " + k.getNamaLengkap() + " (" + priority + ")");
        }
        if (!cbRecipient.getItems().isEmpty()) {
            cbRecipient.getSelectionModel().selectFirst();
        }

        // Load History
        historyData.clear();
        List<DistribusiBantuan> history = distribusiDAO.getAll();
        historyData.addAll(history);

        // Load Inventory Data (Tab 2)
        inventoryData.clear();
        inventoryData.addAll(listBantuan);

        poskoMap.clear();
        for (Posko p : poskoDAO.getAll()) {
            poskoMap.put(p.getIdPosko(), p.getNamaPosko());
        }
    }

    private void handleAddBantuan() {
        FXBantuanDialog dialog = new FXBantuanDialog(getStage(), "Tambah Stok Bantuan", null);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Bantuan b = dialog.getBantuan();
            if (bantuanDAO.insert(b)) {
                loadData();
            }
        }
    }

    private void handleEditBantuan(Bantuan b) {
        FXBantuanDialog dialog = new FXBantuanDialog(getStage(), "Ubah Stok Bantuan", b);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Bantuan updated = dialog.getBantuan();
            if (bantuanDAO.update(updated)) {
                loadData();
            }
        }
    }

    private void handleDeleteBantuan(Bantuan b) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(getStage());
        alert.setTitle("Hapus Bantuan");
        alert.setHeaderText(null);
        alert.setContentText("Apakah Anda yakin ingin menghapus bantuan ini?");
        if (alert.showAndWait().orElse(null) == ButtonType.OK) {
            if (bantuanDAO.delete(b.getIdBantuanAsInt())) {
                loadData();
            }
        }
    }

    private void handleDistribute() {
        if (cbRecipient.getValue() == null) return;

        String recipientStr = cbRecipient.getValue();
        String selectedType = cbBantuanType.getValue();

        double qty = 0;
        try {
            qty = Double.parseDouble(txtQuantity.getText().trim());
            if (qty <= 0) {
                showWarning("Jumlah harus lebih besar dari 0!");
                return;
            }
        } catch (NumberFormatException e) {
            showWarning("Jumlah harus berupa angka!");
            return;
        }

        // Find aid item in stock
        Bantuan targetBantuan = null;
        List<Bantuan> list = bantuanDAO.getAll();
        for (Bantuan b : list) {
            String bType = b.getJenisBantuan();
            String bDesc = b.getDeskripsi() != null ? b.getDeskripsi().toLowerCase() : "";

            if ("Makanan".equalsIgnoreCase(selectedType) && "Makanan".equalsIgnoreCase(bType)) {
                targetBantuan = b;
                break;
            } else if ("Obat-obatan".equalsIgnoreCase(selectedType) && "Obat-obatan".equalsIgnoreCase(bType)) {
                targetBantuan = b;
                break;
            } else if ("Selimut".equalsIgnoreCase(selectedType) && bDesc.contains("selimut")) {
                targetBantuan = b;
                break;
            } else if ("Air Bersih".equalsIgnoreCase(selectedType) && bDesc.contains("air")) {
                targetBantuan = b;
                break;
            }
        }

        if (targetBantuan == null || targetBantuan.getJumlah() < qty) {
            showError("Stok bantuan tidak mencukupi!");
            return;
        }

        // Resolve victim ID
        int victimId = 0;
        if (recipientStr.startsWith("POSKO_")) {
            String poskoNik = recipientStr.split(" - ")[0];
            Korban k = findVictimByNik(poskoNik);
            if (k != null) victimId = k.getIdKorbanAsInt();
        } else {
            String idStr = recipientStr.substring(2, 5); // Extract "001" from "K-001 - Name"
            try {
                victimId = Integer.parseInt(idStr);
            } catch (NumberFormatException e) {
                showError("Format ID korban tidak valid!");
                return;
            }
        }

        if (victimId == 0) {
            showError("Penerima tidak ditemukan!");
            return;
        }

        // Perform Transaction
        targetBantuan.setJumlah(targetBantuan.getJumlah() - qty);
        if (targetBantuan.getJumlah() == 0) {
            targetBantuan.setStatusDistribusi("Terdistribusi");
        } else {
            targetBantuan.setStatusDistribusi("Sedang Distribusi");
        }

        if (bantuanDAO.update(targetBantuan)) {
            DistribusiBantuan db = new DistribusiBantuan();
            db.setIdBantuan(targetBantuan.getIdBantuanAsInt());
            db.setIdKorban(victimId);
            db.setJumlahDiberikan(qty);
            db.setCatatan("Penyaluran bantuan via UI Form");

            if (distribusiDAO.insert(db)) {
                showInfo("Bantuan berhasil disalurkan!");
                loadData();
            } else {
                showError("Gagal mencatat penyaluran bantuan!");
            }
        } else {
            showError("Gagal memperbarui stok bantuan!");
        }
    }

    private Korban findVictimByNik(String nik) {
        List<Korban> victims = korbanDAO.getAll();
        for (Korban k : victims) {
            if (nik.equals(k.getNik())) {
                return k;
            }
        }
        return null;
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
// End of FXPanelBantuan
