package bancare.view;

import bancare.dao.PoskoDAO;
import bancare.model.Posko;
import bancare.dao.KorbanDAO;
import bancare.util.UIHelper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

@SuppressWarnings("deprecation")
public class FXPanelPosko {
    private BorderPane root;
    private TableView<Posko> tablePosko;
    private ObservableList<Posko> poskoData = FXCollections.observableArrayList();
    private PoskoDAO poskoDAO;

    public FXPanelPosko() {
        poskoDAO = new PoskoDAO();
        buildUI();
    }

    public Node getView() {
        return root;
    }

    @SuppressWarnings("unchecked")
    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");

        // Top Header
        HBox topPanel = new HBox();
        topPanel.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label("Manajemen Posko Pengungsian");
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 20px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnCetak = new Button("Cetak Laporan");
        btnCetak.getStyleClass().add("btn-outline");
        btnCetak.setPrefHeight(38);
        btnCetak.setOnAction(e -> handleCetak());

        Button btnAdd = new Button("+ Tambah Posko");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setPrefHeight(38);
        btnAdd.setOnAction(e -> handleAdd());
        HBox.setMargin(btnAdd, new Insets(0, 0, 0, 10));

        topPanel.getChildren().addAll(lblTitle, spacer, btnCetak, btnAdd);

        // Table Panel Card
        VBox tableCard = new VBox();
        tableCard.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-color: -card-border; -fx-border-width: 1; -fx-border-radius: 16;");
        tableCard.setPadding(new Insets(10));

        tablePosko = new TableView<>();
        tablePosko.setItems(poskoData);
        tablePosko.setStyle("-fx-cell-size: 68;");

        tablePosko.setRowFactory(tv -> {
            TableRow<Posko> row = new TableRow<>();
            ContextMenu contextMenu = new ContextMenu();
            
            MenuItem mEdit = new MenuItem("Ubah Posko");
            mEdit.setOnAction(e -> {
                Posko p = row.getItem();
                if (p != null) handleEdit(p);
            });
            
            MenuItem mVerify = new MenuItem("Verifikasi Posko");
            mVerify.setOnAction(e -> {
                Posko p = row.getItem();
                if (p != null) {
                    KorbanDAO verificationDAO = new KorbanDAO();
                    if (verificationDAO.verifikasiData("posko", p.getIdPosko())) {
                        loadData();
                    }
                }
            });

            MenuItem mTolak = new MenuItem("Tolak Posko");
            mTolak.setOnAction(e -> {
                Posko p = row.getItem();
                if (p != null) {
                    KorbanDAO verificationDAO = new KorbanDAO();
                    verificationDAO.tolakData("posko", p.getIdPosko());
                    loadData();
                }
            });

            MenuItem mDelete = new MenuItem("Hapus Posko");
            mDelete.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
            mDelete.setOnAction(e -> {
                Posko p = row.getItem();
                if (p != null) handleDelete(p);
            });

            contextMenu.getItems().addAll(mEdit, mVerify, mTolak, mDelete);

            row.contextMenuProperty().bind(
                javafx.beans.binding.Bindings.when(row.emptyProperty())
                .then((ContextMenu) null)
                .otherwise(contextMenu)
            );

            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Posko p = row.getItem();
                    if (p != null) handleEdit(p);
                }
            });

            return row;
        });

        TableColumn<Posko, String> colId = new TableColumn<>("ID Posko");
        colId.setCellValueFactory(cd -> new SimpleStringProperty(String.format("P-%02d", cd.getValue().getIdPosko())));
        colId.setPrefWidth(80);
        colId.setCellFactory(column -> new TableCell<Posko, String>() {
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

        TableColumn<Posko, String> colNama = new TableColumn<>("Nama Posko");
        colNama.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNamaPosko()));
        colNama.setPrefWidth(160);
        colNama.setCellFactory(column -> new TableCell<Posko, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
                }
            }
        });

        TableColumn<Posko, Posko> colKapasitas = new TableColumn<>("Kapasitas (Terisi / Total)");
        colKapasitas.setCellValueFactory(cd -> new SimpleObjectProperty<>(cd.getValue()));
        colKapasitas.setPrefWidth(280);
        colKapasitas.setCellFactory(column -> new TableCell<Posko, Posko>() {
            private final ProgressBar progress = new ProgressBar();
            private final Label lblUsed = new Label();
            private final Label lblTotal = new Label();
            private final Region spacer = new Region();
            private final HBox labels = new HBox(lblUsed, spacer, lblTotal);
            private final VBox box = new VBox(5, labels, progress);

            {
                progress.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(spacer, Priority.ALWAYS);
                labels.setAlignment(Pos.CENTER_LEFT);
                box.setPadding(new Insets(10, 0, 10, 0));
            }

            @Override
            protected void updateItem(Posko item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    double percent = item.getKapasitas() > 0 ? (double) item.getJumlahPenghuni() / item.getKapasitas() : 0.0;
                    progress.setProgress(percent);

                    lblUsed.setText(item.getJumlahPenghuni() + " jiwa");
                    lblUsed.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
                    lblTotal.setText(item.getKapasitas() + " jiwa");
                    lblTotal.setStyle("-fx-text-fill: " + UIHelper.TEXT_MUTED + ";");

                    progress.getStyleClass().removeAll("progress-bar-aman", "progress-bar-sedang", "progress-bar-darurat");
                    if (percent > 0.85) {
                        progress.getStyleClass().add("progress-bar-darurat");
                    } else if (percent >= 0.60) {
                        progress.getStyleClass().add("progress-bar-sedang");
                    } else {
                        progress.getStyleClass().add("progress-bar-aman");
                    }

                    setGraphic(box);
                }
            }
        });

        TableColumn<Posko, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cd -> {
            Posko p = cd.getValue();
            double percent = p.getKapasitas() > 0 ? (double) p.getJumlahPenghuni() / p.getKapasitas() : 0.0;
            String status = "Aman";
            if (percent > 0.85) {
                status = "Darurat";
            } else if (percent >= 0.60) {
                status = "Sedang";
            }
            return new SimpleStringProperty(status);
        });
        colStatus.setPrefWidth(110);
        colStatus.setCellFactory(column -> new TableCell<Posko, String>() {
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

        TableColumn<Posko, Posko> colAksi = new TableColumn<>("Aksi");
        colAksi.setCellValueFactory(cd -> new SimpleObjectProperty<>(cd.getValue()));
        colAksi.setPrefWidth(220);
        colAksi.setCellFactory(column -> new TableCell<Posko, Posko>() {
            private final Button btnUbah = new Button("Ubah Kapasitas");
            private final Button btnArah = new Button("Arahkan Korban");
            private final HBox btnBox = new HBox(10, btnUbah, btnArah);

            {
                setAlignment(Pos.CENTER);
                btnUbah.getStyleClass().add("btn-outline");
                btnArah.getStyleClass().add("btn-outline-blue");
                btnBox.setAlignment(Pos.CENTER);
                btnBox.setPadding(new Insets(10, 0, 10, 0));

                btnUbah.setOnAction(e -> {
                    Posko p = getItem();
                    if (p != null) {
                        handleEdit(p);
                    }
                });

                btnArah.setOnAction(e -> {
                    Posko p = getItem();
                    if (p != null) {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.initOwner(getStage());
                        alert.setTitle("Arahkan Korban");
                        alert.setHeaderText(null);
                        alert.setContentText("Mengarahkan korban baru ke " + p.getNamaPosko() + "...\n" +
                                "Sisa Kapasitas: " + p.getSisaKapasitas() + " jiwa.");
                        alert.showAndWait();
                    }
                });
            }

            @Override
            protected void updateItem(Posko item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(btnBox);
                }
            }
        });

        TableColumn<Posko, String> colStatusVerifikasi = new TableColumn<>("Status Verifikasi");
        colStatusVerifikasi.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatusVerifikasi() != null ? cd.getValue().getStatusVerifikasi() : "Menunggu"));
        colStatusVerifikasi.setPrefWidth(120);
        colStatusVerifikasi.setCellFactory(column -> new TableCell<Posko, String>() {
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

        tablePosko.getColumns().addAll(colId, colNama, colKapasitas, colStatus, colStatusVerifikasi, colAksi);
        tablePosko.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox.setVgrow(tablePosko, Priority.ALWAYS);
        tableCard.getChildren().add(tablePosko);

        // Wrap layout elements inside a single VBox with 20px spacing and 25px padding to match layout style
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));
        mainContainer.getChildren().addAll(topPanel, tableCard);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        root.setCenter(mainContainer);
    }

    public void loadData() {
        poskoData.clear();
        List<Posko> list = poskoDAO.getAll();
        poskoData.addAll(list);
    }

    private void handleAdd() {
        FXPoskoDialog dialog = new FXPoskoDialog(getStage(), "Tambah Posko", null);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Posko posko = dialog.getPosko();
            if (poskoDAO.insert(posko)) {
                showInfo("Data posko berhasil ditambahkan!");
                loadData();
            } else {
                showError("Gagal menambahkan data!");
            }
        }
    }

    private void handleEdit(Posko p) {
        FXPoskoDialog dialog = new FXPoskoDialog(getStage(), "Edit Posko", p);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Posko updated = dialog.getPosko();
            updated.setIdPosko(p.getIdPosko());
            if (poskoDAO.update(updated)) {
                showInfo("Data posko berhasil diupdate!");
                loadData();
            } else {
                showError("Gagal mengupdate data!");
            }
        }
    }

    private void handleDelete(Posko p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(getStage());
        alert.setTitle("Hapus Posko");
        alert.setHeaderText(null);
        alert.setContentText("Apakah Anda yakin ingin menghapus posko ini?");
        if (alert.showAndWait().orElse(null) == ButtonType.OK) {
            if (poskoDAO.delete(p.getIdPosko())) {
                showInfo("Data posko berhasil dihapus!");
                loadData();
            } else {
                showError("Gagal menghapus data posko!");
            }
        }
    }

    private void handleCetak() {
        bancare.util.ReportExporter.exportReport("Okupansi Kapasitas Posko", "PDF Document (.pdf)", getStage());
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
