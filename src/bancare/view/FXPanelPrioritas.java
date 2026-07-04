package bancare.view;

import bancare.dao.KorbanDAO;
import bancare.model.Korban;
import bancare.util.UIHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

@SuppressWarnings("deprecation")
public class FXPanelPrioritas {
    private BorderPane root;
    private TableView<KorbanRow> tablePrioritas;
    private ObservableList<KorbanRow> prioritasData = FXCollections.observableArrayList();
    private KorbanDAO korbanDAO;

    public FXPanelPrioritas() {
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

        // Top Panel
        HBox topPanel = new HBox();
        topPanel.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label("Ranking Prioritas Korban (AI)");
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 20px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnRefresh = new Button("Refresh");
        btnRefresh.getStyleClass().add("btn-primary");
        btnRefresh.setOnAction(e -> loadData());

        topPanel.getChildren().addAll(lblTitle, spacer, btnRefresh);

        // Table Card
        VBox tableCard = new VBox();
        tableCard.setStyle("-fx-background-color: white; -fx-background-radius: 16;");
        tableCard.setPadding(new Insets(10));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        tablePrioritas = new TableView<>();
        tablePrioritas.setItems(prioritasData);

        TableColumn<KorbanRow, String> colPeringkat = new TableColumn<>("Peringkat");
        colPeringkat.setCellValueFactory(cd -> cd.getValue().peringkatProperty());
        colPeringkat.setPrefWidth(70);
        colPeringkat.setCellFactory(column -> new TableCell<KorbanRow, String>() {
            {
                setAlignment(Pos.CENTER);
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold;");
                }
            }
        });

        TableColumn<KorbanRow, String> colNik = new TableColumn<>("NIK");
        colNik.setCellValueFactory(cd -> cd.getValue().nikProperty());
        colNik.setPrefWidth(120);
        colNik.setCellFactory(column -> new TableCell<KorbanRow, String>() {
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

        TableColumn<KorbanRow, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(cd -> cd.getValue().namaProperty());
        colNama.setPrefWidth(140);
        colNama.setCellFactory(column -> new TableCell<KorbanRow, String>() {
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

        TableColumn<KorbanRow, String> colUsia = new TableColumn<>("Usia");
        colUsia.setCellValueFactory(cd -> cd.getValue().usiaProperty());
        colUsia.setPrefWidth(70);
        colUsia.setCellFactory(column -> new TableCell<KorbanRow, String>() {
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

        TableColumn<KorbanRow, String> colKesehatan = new TableColumn<>("Kesehatan");
        colKesehatan.setCellValueFactory(cd -> cd.getValue().kesehatanProperty());
        colKesehatan.setPrefWidth(110);
        colKesehatan.setCellFactory(column -> new TableCell<KorbanRow, String>() {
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

        TableColumn<KorbanRow, String> colKebutuhan = new TableColumn<>("Kebutuhan");
        colKebutuhan.setCellValueFactory(cd -> cd.getValue().kebutuhanProperty());
        colKebutuhan.setPrefWidth(180);

        TableColumn<KorbanRow, String> colSkor = new TableColumn<>("Skor Prioritas");
        colSkor.setCellValueFactory(cd -> cd.getValue().skorProperty());
        colSkor.setPrefWidth(140);
        colSkor.setCellFactory(column -> new TableCell<KorbanRow, String>() {
            {
                setAlignment(Pos.CENTER);
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    double score = 0.0;
                    try {
                        score = Double.parseDouble(item.replace(",", "."));
                    } catch (Exception e) {}

                    String priorityLabel = "Rendah";
                    if (score >= 80) priorityLabel = "Darurat";
                    else if (score >= 60) priorityLabel = "Tinggi";
                    else if (score >= 40) priorityLabel = "Sedang";

                    HBox badge = UIHelper.createBadge(priorityLabel);
                    Label lblScore = new Label("  " + item);
                    lblScore.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");

                    HBox container = new HBox(badge, lblScore);
                    container.setAlignment(Pos.CENTER);
                    setGraphic(container);
                }
            }
        });

        tablePrioritas.getColumns().addAll(colPeringkat, colNik, colNama, colUsia, colKesehatan, colKebutuhan, colSkor);
        tablePrioritas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox.setVgrow(tablePrioritas, Priority.ALWAYS);
        tableCard.getChildren().add(tablePrioritas);

        // Footer info panel
        HBox infoPanel = new HBox();
        Label lblInfo = new Label("💡 Rumus Prioritas AI: Skor = (Usia × 0.25) + (Kesehatan × 0.3) + (Kebutuhan × 0.2) + (Keluarga × 0.15) + (Status × 0.1)");
        lblInfo.getStyleClass().add("info-panel");
        infoPanel.getChildren().add(lblInfo);

        // Wrap layout elements inside a single VBox with 20px spacing and 25px padding to match layout style
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));
        mainContainer.getChildren().addAll(topPanel, tableCard, infoPanel);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        root.setCenter(mainContainer);
    }

    public void loadData() {
        prioritasData.clear();
        List<Korban> list = korbanDAO.getByPrioritas();
        int peringkat = 1;
        for (Korban k : list) {
            if (k.getNik().startsWith("POSKO_")) continue;

            prioritasData.add(new KorbanRow(
                String.valueOf(peringkat++),
                k.getNik(),
                k.getNamaLengkap(),
                k.getUsia() + " tahun",
                k.getStatusKesehatan(),
                k.getKebutuhanMendesak() != null ? k.getKebutuhanMendesak() : "-",
                String.format("%.1f", k.getSkorPrioritas())
            ));
        }
    }

    // Helper row model class
    public static class KorbanRow {
        private final SimpleStringProperty peringkat;
        private final SimpleStringProperty nik;
        private final SimpleStringProperty nama;
        private final SimpleStringProperty usia;
        private final SimpleStringProperty kesehatan;
        private final SimpleStringProperty kebutuhan;
        private final SimpleStringProperty skor;

        public KorbanRow(String peringkat, String nik, String nama, String usia, String kesehatan, String kebutuhan, String skor) {
            this.peringkat = new SimpleStringProperty(peringkat);
            this.nik = new SimpleStringProperty(nik);
            this.nama = new SimpleStringProperty(nama);
            this.usia = new SimpleStringProperty(usia);
            this.kesehatan = new SimpleStringProperty(kesehatan);
            this.kebutuhan = new SimpleStringProperty(kebutuhan);
            this.skor = new SimpleStringProperty(skor);
        }

        public SimpleStringProperty peringkatProperty() { return peringkat; }
        public SimpleStringProperty nikProperty() { return nik; }
        public SimpleStringProperty namaProperty() { return nama; }
        public SimpleStringProperty usiaProperty() { return usia; }
        public SimpleStringProperty kesehatanProperty() { return kesehatan; }
        public SimpleStringProperty kebutuhanProperty() { return kebutuhan; }
        public SimpleStringProperty skorProperty() { return skor; }
    }
}
