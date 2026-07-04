package bancare.view;

import bancare.dao.RelawanDAO;
import bancare.dao.PoskoDAO;
import bancare.model.Relawan;
import bancare.model.Posko;
import bancare.dao.KorbanDAO;
import bancare.util.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FXPanelRelawan {
    private BorderPane root;
    private GridPane gridPanel;
    private ScrollPane scrollPane;
    private Button btnAdd;
    private RelawanDAO relawanDAO;
    private PoskoDAO poskoDAO;
    private Map<Integer, String> poskoMap = new HashMap<>();

    public FXPanelRelawan() {
        relawanDAO = new RelawanDAO();
        poskoDAO = new PoskoDAO();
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

        Label lblTitle = new Label("Daftar Relawan Aktif");
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 20px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        btnAdd = new Button("+ Tambah Relawan");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setPrefHeight(38);
        btnAdd.setOnAction(e -> handleAdd());

        topPanel.getChildren().addAll(lblTitle, spacer, btnAdd);

        // Grid Panel for Cards
        gridPanel = new GridPane();
        gridPanel.setHgap(20);
        gridPanel.setVgap(20);
        gridPanel.setStyle("-fx-background-color: transparent;");

        // Column Constraints to ensure 3 equal columns
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(33.33);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(33.33);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(33.33);
        gridPanel.getColumnConstraints().addAll(col1, col2, col3);

        scrollPane = new ScrollPane(gridPanel);
        scrollPane.getStyleClass().add("scroll-pane");
        scrollPane.setFitToWidth(true);

        // Wrap layout elements inside a single VBox with 20px spacing and 25px padding to match layout style
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));
        mainContainer.getChildren().addAll(topPanel, scrollPane);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.setCenter(mainContainer);
    }

    public void loadData() {
        gridPanel.getChildren().clear();
        poskoMap.clear();

        // Cache posko names
        List<Posko> poskoList = poskoDAO.getAll();
        for (Posko p : poskoList) {
            poskoMap.put(p.getIdPosko(), p.getNamaPosko());
        }

        List<Relawan> listRelawan = relawanDAO.getAll();
        int col = 0, row = 0;
        for (Relawan r : listRelawan) {
            gridPanel.add(createVolunteerCard(r), col, row);
            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    private Node createVolunteerCard(Relawan r) {
        BorderPane card = new BorderPane();
        card.getStyleClass().add("volunteer-card");
        card.setPadding(new Insets(15));

        // Left Section: Avatar
        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("avatar-circle-sm");
        avatar.setStyle("-fx-background-color: #f1f5f9;");
        Label avatarLabel = new Label(UIHelper.getInitials(r.getNamaLengkap()));
        avatarLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-font-size: 14px;");
        avatar.getChildren().add(avatarLabel);
        BorderPane.setMargin(avatar, new Insets(0, 15, 0, 0));
        card.setLeft(avatar);

        // Center Section: Info
        VBox infoBox = new VBox(4);
        infoBox.setAlignment(Pos.CENTER_LEFT);

        // First Row: Name and status badge
        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label lblName = new Label(r.getNamaLengkap());
        lblName.setStyle("-fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + "; -fx-font-size: 14px;");
        HBox badgeStatus = UIHelper.createBadge(r.getStatus());
        HBox badgeVerif = UIHelper.createBadge(r.getStatusVerifikasi() != null ? r.getStatusVerifikasi() : "Menunggu");
        nameRow.getChildren().addAll(lblName, badgeStatus, badgeVerif);

        // Second Row: Keahlian
        HBox skillRow = new HBox(8);
        skillRow.setAlignment(Pos.CENTER_LEFT);
        FontIcon skillIcon = new FontIcon("fth-activity");
        skillIcon.setIconSize(13);
        skillIcon.setIconColor(Color.web("#14b8a6")); // Sleek teal
        Label lblSkill = new Label(r.getKeahlian() != null ? r.getKeahlian() : "Umum");
        lblSkill.setStyle("-fx-text-fill: " + UIHelper.TEXT_MUTED + "; -fx-font-size: 13px;");
        skillRow.getChildren().addAll(skillIcon, lblSkill);

        // Third Row: Assigned Posko
        HBox poskoRow = new HBox(8);
        poskoRow.setAlignment(Pos.CENTER_LEFT);
        FontIcon poskoIcon = new FontIcon("fth-map-pin");
        poskoIcon.setIconSize(13);
        poskoIcon.setIconColor(Color.web("#f97316")); // Warm orange
        String poskoName = poskoMap.get(r.getIdPosko());
        Label lblPosko = new Label(poskoName != null ? poskoName : "Belum Ditugaskan");
        lblPosko.setStyle("-fx-text-fill: #f97316; -fx-font-size: 13px;");
        poskoRow.getChildren().addAll(poskoIcon, lblPosko);

        infoBox.getChildren().addAll(nameRow, skillRow, poskoRow);
        card.setCenter(infoBox);

        // Context Menu for right click management (Clean & Native JavaFX best practice)
        ContextMenu contextMenu = new ContextMenu();
        MenuItem mEdit = new MenuItem("Edit Relawan");
        mEdit.setOnAction(e -> handleEdit(r));

        MenuItem mVerify = new MenuItem("Verifikasi Relawan");
        mVerify.setOnAction(e -> {
            KorbanDAO verificationDAO = new KorbanDAO();
            if (verificationDAO.verifikasiData("relawan", r.getIdRelawanAsInt())) {
                loadData();
            }
        });

        MenuItem mTolak = new MenuItem("Tolak Relawan");
        mTolak.setOnAction(e -> {
            KorbanDAO verificationDAO = new KorbanDAO();
            verificationDAO.tolakData("relawan", r.getIdRelawanAsInt());
            loadData();
        });

        MenuItem mDelete = new MenuItem("Hapus Relawan");
        mDelete.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
        mDelete.setOnAction(e -> handleDelete(r));
        contextMenu.getItems().addAll(mEdit, mVerify, mTolak, mDelete);

        // Show context menu on right click
        card.setOnContextMenuRequested(e -> {
            contextMenu.show(card, e.getScreenX(), e.getScreenY());
        });

        // Double click to edit, hover border effect
        card.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                handleEdit(r);
            }
        });

        // Hover styling is managed directly via styles.css (.volunteer-card:hover)
        return card;
    }

    private void handleAdd() {
        FXRelawanDialog dialog = new FXRelawanDialog(getStage(), "Tambah Relawan", null);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Relawan relawan = dialog.getRelawan();
            if (relawanDAO.insert(relawan)) {
                showInfo("Data relawan berhasil ditambahkan!");
                loadData();
            } else {
                showError("Gagal menambahkan data!");
            }
        }
    }

    private void handleEdit(Relawan r) {
        FXRelawanDialog dialog = new FXRelawanDialog(getStage(), "Edit Relawan", r);
        dialog.showAndWait();
        if (dialog.isConfirmed()) {
            Relawan updated = dialog.getRelawan();
            updated.setIdRelawan(r.getIdRelawan());
            if (relawanDAO.update(updated)) {
                showInfo("Data relawan berhasil diupdate!");
                loadData();
            } else {
                showError("Gagal mengupdate data!");
            }
        }
    }

    private void handleDelete(Relawan r) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Apakah Anda yakin ingin menghapus relawan: " + r.getNamaLengkap() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                if (relawanDAO.delete(r.getIdRelawanAsInt())) {
                    showInfo("Data relawan berhasil dihapus!");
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
