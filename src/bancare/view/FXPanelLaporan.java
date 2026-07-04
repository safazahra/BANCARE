package bancare.view;

import bancare.util.UIHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.SimpleDateFormat;
import java.util.Date;

@SuppressWarnings({"deprecation", "unchecked"})
public class FXPanelLaporan {
    private BorderPane root;
    private TableView<ExportHistory> tableHistory;
    private ObservableList<ExportHistory> historyData = FXCollections.observableArrayList();

    public FXPanelLaporan() {
        buildUI();
    }

    public Node getView() {
        return root;
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");

        // Top Panel
        HBox topPanel = new HBox();
        topPanel.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label("Ekspor & Cetak Laporan");
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 20px;");

        topPanel.getChildren().add(lblTitle);

        // Center Content: Form + History Table in a grid
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        VBox.setVgrow(grid, Priority.ALWAYS);

        // Left Panel: Options
        VBox optionCard = new VBox(20);
        optionCard.getStyleClass().add("card");
        optionCard.setPadding(new Insets(25));
        optionCard.setMinWidth(340);
        optionCard.setPrefWidth(340);

        Label lblOptionTitle = new Label("Pilih Dokumen");
        lblOptionTitle.getStyleClass().add("card-title");
        lblOptionTitle.setStyle("-fx-font-size: 16px;");

        ComboBox<String> cbDocType = new ComboBox<>(FXCollections.observableArrayList(
            "Laporan Prioritas Korban",
            "Daftar Relawan Bertugas",
            "Logistik & Penyaluran Bantuan",
            "Okupansi Kapasitas Posko"
        ));
        cbDocType.setMaxWidth(Double.MAX_VALUE);
        cbDocType.setPrefHeight(38);
        cbDocType.getSelectionModel().selectFirst();

        ComboBox<String> cbFormat = new ComboBox<>(FXCollections.observableArrayList("PDF Document (.pdf)", "CSV Spreadsheet (.csv)", "Excel Worksheet (.xlsx)"));
        cbFormat.setMaxWidth(Double.MAX_VALUE);
        cbFormat.setPrefHeight(38);
        cbFormat.getSelectionModel().selectFirst();

        Button btnDownload = new Button("⬇ Unduh Dokumen");
        btnDownload.getStyleClass().add("btn-primary");
        btnDownload.setMaxWidth(Double.MAX_VALUE);
        btnDownload.setPrefHeight(44);
        btnDownload.setOnAction(e -> handleDownload(cbDocType.getValue(), cbFormat.getValue()));

        optionCard.getChildren().addAll(
            lblOptionTitle,
            createFormField("Jenis Laporan", cbDocType),
            createFormField("Format File", cbFormat),
            btnDownload
        );

        // Right Panel: History Table
        VBox historyCard = new VBox(15);
        historyCard.getStyleClass().add("card");
        historyCard.setPadding(new Insets(25));
        GridPane.setHgrow(historyCard, Priority.ALWAYS);
        GridPane.setVgrow(historyCard, Priority.ALWAYS);

        Label lblHistoryTitle = new Label("Riwayat Ekspor Terakhir");
        lblHistoryTitle.getStyleClass().add("card-title");
        lblHistoryTitle.setStyle("-fx-font-size: 16px;");

        tableHistory = new TableView<>();
        tableHistory.setItems(historyData);

        TableColumn<ExportHistory, String> colDate = new TableColumn<>("Tanggal");
        colDate.setCellValueFactory(cd -> cd.getValue().dateProperty());
        colDate.setPrefWidth(120);
        colDate.setCellFactory(column -> new TableCell<ExportHistory, String>() {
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

        TableColumn<ExportHistory, String> colDoc = new TableColumn<>("Dokumen");
        colDoc.setCellValueFactory(cd -> cd.getValue().docProperty());
        colDoc.setPrefWidth(180);
        colDoc.setCellFactory(column -> new TableCell<ExportHistory, String>() {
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

        TableColumn<ExportHistory, String> colFormat = new TableColumn<>("Format");
        colFormat.setCellValueFactory(cd -> cd.getValue().formatProperty());
        colFormat.setPrefWidth(90);
        colFormat.setCellFactory(column -> new TableCell<ExportHistory, String>() {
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

        TableColumn<ExportHistory, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cd -> cd.getValue().statusProperty());
        colStatus.setPrefWidth(110);
        colStatus.setCellFactory(column -> new TableCell<ExportHistory, String>() {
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

        tableHistory.getColumns().addAll(colDate, colDoc, colFormat, colStatus);
        tableHistory.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tableHistory, Priority.ALWAYS);

        historyCard.getChildren().addAll(lblHistoryTitle, tableHistory);

        grid.add(optionCard, 0, 0);
        grid.add(historyCard, 1, 0);

        ColumnConstraints formCol = new ColumnConstraints();
        formCol.setPercentWidth(35);
        ColumnConstraints historyCol = new ColumnConstraints();
        historyCol.setPercentWidth(65);
        grid.getColumnConstraints().addAll(formCol, historyCol);

        // Wrap elements inside a single VBox with 20px spacing and 25px padding to match layout style
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));
        mainContainer.getChildren().addAll(topPanel, grid);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        root.setCenter(mainContainer);
        loadData();
    }

    private VBox createFormField(String labelText, Node field) {
        VBox box = new VBox(6);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-font-size: 13px;");
        box.getChildren().addAll(label, field);
        return box;
    }

    public void loadData() {
        historyData.clear();
    }

    private void handleDownload(String docType, String format) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String formatShort = format.contains("PDF") ? "PDF" : (format.contains("CSV") ? "CSV" : "Excel");
        
        boolean success = bancare.util.ReportExporter.exportReport(docType, format, root.getScene().getWindow());
        if (success) {
            historyData.add(0, new ExportHistory(
                sdf.format(new Date()),
                docType,
                formatShort,
                "Sukses"
            ));
        }
    }

    public static class ExportHistory {
        private final SimpleStringProperty date;
        private final SimpleStringProperty doc;
        private final SimpleStringProperty format;
        private final SimpleStringProperty status;

        public ExportHistory(String date, String doc, String format, String status) {
            this.date = new SimpleStringProperty(date);
            this.doc = new SimpleStringProperty(doc);
            this.format = new SimpleStringProperty(format);
            this.status = new SimpleStringProperty(status);
        }

        public SimpleStringProperty dateProperty() { return date; }
        public SimpleStringProperty docProperty() { return doc; }
        public SimpleStringProperty formatProperty() { return format; }
        public SimpleStringProperty statusProperty() { return status; }
    }
}
