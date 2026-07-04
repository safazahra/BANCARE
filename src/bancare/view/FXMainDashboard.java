package bancare.view;

import bancare.dao.*;
import bancare.model.Bantuan;
import bancare.model.Korban;
import bancare.model.Posko;
import bancare.util.SessionManager;
import bancare.util.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FXMainDashboard {
    private Stage stage;
    private VBox sidebar;
    private StackPane contentArea;
    private Label headerTitle;
    private Map<String, Button> menuButtons = new HashMap<>();

    // Content panels
    private Node dashboardView;
    private FXPanelKorban panelKorban;
    private FXPanelRelawan panelRelawan;
    private FXPanelPosko panelPosko;
    private FXPanelBantuan panelBantuan;
    private FXPanelPrioritas panelPrioritas;
    private FXPanelLaporan panelLaporan;
    private FXPanelPengaturan panelPengaturan;

    public void show() {
        stage = new Stage();
        stage.setTitle("BANCARE - Dashboard");

        BorderPane root = new BorderPane();

        sidebar = createSidebar();
        VBox rightPanel = createRightPanel();

        root.setLeft(sidebar);
        root.setCenter(rightPanel);

        createContentPanels();
        showPage("dashboard", "Dashboard");

        Scene scene = new Scene(root, 1366, 768);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    private VBox createRightPanel() {
        VBox rightPanel = new VBox();
        rightPanel.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");

        HBox header = createHeader();
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        rightPanel.getChildren().addAll(header, contentArea);
        return rightPanel;
    }

    private HBox createHeader() {
        HBox header = new HBox(10);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        headerTitle = new Label("Dashboard");
        headerTitle.getStyleClass().add("header-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String roleText = SessionManager.isAdmin() ? "Admin Aktif" : "Petugas Aktif";
        Label lblRole = new Label(roleText);
        lblRole.setStyle("-fx-font-size: 13px; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");

        StackPane iconBox = new StackPane();
        iconBox.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 20; -fx-pref-width: 36; -fx-pref-height: 36; -fx-min-width: 36; -fx-min-height: 36;");
        FontIcon userIcon = new FontIcon("fth-users");
        userIcon.setIconSize(16);
        userIcon.setIconColor(Color.web(UIHelper.TEXT_MUTED));
        iconBox.getChildren().add(userIcon);

        header.getChildren().addAll(headerTitle, spacer, lblRole, iconBox);
        return header;
    }

    private VBox createSidebar() {
        VBox sb = new VBox();
        sb.getStyleClass().add("sidebar");
        sb.setPrefWidth(240);

        HBox logoRow = createLogoRow();
        logoRow.setPadding(new Insets(0, 20, 20, 20));
        sb.getChildren().add(logoRow);

        // Top Separator
        Region topSeparator = new Region();
        topSeparator.setPrefHeight(1);
        topSeparator.setMinHeight(1);
        topSeparator.setMaxHeight(1);
        topSeparator.setStyle("-fx-background-color: #16223f;");
        sb.getChildren().add(topSeparator);

        // Menu Container (Nested VBox with horizontal padding for rounded buttons)
        VBox menuContainer = new VBox(8); // Spacing 8 between buttons
        menuContainer.setPadding(new Insets(12, 15, 12, 15));

        addMenuItem(menuContainer, "fth-grid", "Dashboard", "dashboard");
        addMenuItem(menuContainer, "fth-users", "Data Korban", "korban");
        addMenuItem(menuContainer, "fth-user-check", "Data Relawan", "relawan");
        addMenuItem(menuContainer, "fth-map-pin", "Posko", "posko");
        addMenuItem(menuContainer, "fth-package", "Bantuan", "bantuan");
        addMenuItem(menuContainer, "fth-cpu", "AI Prioritas", "prioritas");
        addMenuItem(menuContainer, "fth-file-text", "Laporan", "laporan");
        addMenuItem(menuContainer, "fth-settings", "Pengaturan", "pengaturan");

        sb.getChildren().add(menuContainer);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sb.getChildren().add(spacer);

        // Bottom Separator
        Region bottomSeparator = new Region();
        bottomSeparator.setPrefHeight(1);
        bottomSeparator.setMinHeight(1);
        bottomSeparator.setMaxHeight(1);
        bottomSeparator.setStyle("-fx-background-color: #16223f;");
        sb.getChildren().add(bottomSeparator);

        // Logout Container
        VBox logoutContainer = new VBox();
        logoutContainer.setPadding(new Insets(24, 15, 24, 15));

        Button btnLogout = new Button("Keluar");
        btnLogout.getStyleClass().add("sidebar-logout-btn");
        btnLogout.setMaxWidth(Double.MAX_VALUE);

        FontIcon logoutIcon = new FontIcon("fth-log-out");
        logoutIcon.setIconSize(16);
        logoutIcon.setIconColor(Color.web("#8899aa"));
        btnLogout.setGraphic(logoutIcon);

        btnLogout.setOnMouseEntered(e -> logoutIcon.setIconColor(Color.WHITE));
        btnLogout.setOnMouseExited(e -> logoutIcon.setIconColor(Color.web("#8899aa")));

        btnLogout.setOnAction(e -> handleLogout());

        logoutContainer.getChildren().add(btnLogout);
        sb.getChildren().add(logoutContainer);

        return sb;
    }

    private HBox createLogoRow() {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane logoBox = new StackPane();
        logoBox.getStyleClass().add("sidebar-logo-box");

        Canvas canvas = new Canvas(28, 28);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        drawDropletLogo(gc, 2, 2, 24, 24, Color.WHITE);
        logoBox.getChildren().add(canvas);

        VBox textBox = new VBox(2);
        Label lblTitle = new Label("BANCARE");
        lblTitle.getStyleClass().add("sidebar-title");
        Label lblSub = new Label("Banjir Care System");
        lblSub.getStyleClass().add("sidebar-subtitle");
        textBox.getChildren().addAll(lblTitle, lblSub);

        row.getChildren().addAll(logoBox, textBox);
        return row;
    }

    private void addMenuItem(VBox sb, String iconName, String text, String cardName) {
        Button button = new Button(text);
        button.getStyleClass().add("sidebar-menu-btn");
        button.setMaxWidth(Double.MAX_VALUE);

        FontIcon icon = new FontIcon(iconName);
        icon.setIconSize(16);
        icon.setIconColor(Color.web("#8899aa"));
        button.setGraphic(icon);

        if ("dashboard".equals(cardName)) {
            button.getStyleClass().add("active");
            icon.setIconColor(Color.web("#38bdf8"));
        }

        button.setOnMouseEntered(e -> {
            if (!button.getStyleClass().contains("active")) {
                icon.setIconColor(Color.WHITE);
            }
        });
        button.setOnMouseExited(e -> {
            if (!button.getStyleClass().contains("active")) {
                icon.setIconColor(Color.web("#8899aa"));
            }
        });

        button.setOnAction(e -> showPage(cardName, text));

        menuButtons.put(cardName, button);
        sb.getChildren().add(button);
    }

    private void showPage(String cardName, String title) {
        headerTitle.setText(title);

        // Update active button styles and icon colors
        menuButtons.forEach((key, btn) -> {
            boolean isActive = key.equals(cardName);
            btn.getStyleClass().remove("active");
            if (isActive) {
                btn.getStyleClass().add("active");
            }
            if (btn.getGraphic() instanceof FontIcon) {
                ((FontIcon) btn.getGraphic()).setIconColor(isActive ? Color.web("#38bdf8") : Color.web("#8899aa"));
            }
        });

        contentArea.getChildren().clear();
        switch (cardName) {
            case "dashboard":
                dashboardView = createDashboardView();
                contentArea.getChildren().add(dashboardView);
                break;
            case "korban":
                if (panelKorban == null)
                    panelKorban = new FXPanelKorban();
                panelKorban.loadData();
                contentArea.getChildren().add(panelKorban.getView());
                break;
            case "relawan":
                if (panelRelawan == null)
                    panelRelawan = new FXPanelRelawan();
                panelRelawan.loadData();
                contentArea.getChildren().add(panelRelawan.getView());
                break;
            case "posko":
                if (panelPosko == null)
                    panelPosko = new FXPanelPosko();
                panelPosko.loadData();
                contentArea.getChildren().add(panelPosko.getView());
                break;
            case "bantuan":
                if (panelBantuan == null)
                    panelBantuan = new FXPanelBantuan();
                panelBantuan.loadData();
                contentArea.getChildren().add(panelBantuan.getView());
                break;
            case "prioritas":
                if (panelPrioritas == null)
                    panelPrioritas = new FXPanelPrioritas();
                panelPrioritas.loadData();
                contentArea.getChildren().add(panelPrioritas.getView());
                break;
            case "laporan":
                if (panelLaporan == null)
                    panelLaporan = new FXPanelLaporan();
                panelLaporan.loadData();
                contentArea.getChildren().add(panelLaporan.getView());
                break;
            case "pengaturan":
                if (panelPengaturan == null)
                    panelPengaturan = new FXPanelPengaturan();
                panelPengaturan.loadData();
                contentArea.getChildren().add(panelPengaturan.getView());
                break;
            default:
                Label placeholder = new Label("Halaman " + title + " - Coming Soon");
                placeholder.setStyle(
                        "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");
                contentArea.getChildren().add(placeholder);
                break;
        }
    }

    private void createContentPanels() {
        // Panels are created lazily in showPage()
    }

    private Node createDashboardView() {
        VBox outerPanel = new VBox(20);
        outerPanel.setStyle("-fx-background-color: " + UIHelper.BG_LIGHT + ";");

        // Stats Row
        HBox statsRow = new HBox(20);

        KorbanDAO korbanDAO = new KorbanDAO();
        RelawanDAO relawanDAO = new RelawanDAO();
        PoskoDAO poskoDAO = new PoskoDAO();
        BantuanDAO bantuanDAO = new BantuanDAO();

        int totalKorban = 0;
        for (Korban k : korbanDAO.getAll()) {
            if (k.getNik() != null && k.getNik().startsWith("POSKO_"))
                continue;
            totalKorban++;
        }
        int totalRelawan = relawanDAO.getAll().size();
        int totalPosko = poskoDAO.getAll().size();

        double sumBantuan = 0;
        List<Bantuan> assistanceList = bantuanDAO.getAll();
        for (Bantuan b : assistanceList) {
            sumBantuan += b.getJumlah();
        }

        DecimalFormat df = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID")));
        String formattedBantuan = df.format(sumBantuan);

        statsRow.getChildren().addAll(
                createStatCard("Total Korban", String.valueOf(totalKorban), "#dbeafe", "#2563eb", "fth-users"),
                createStatCard("Relawan Aktif", String.valueOf(totalRelawan), "#ccfbf1", "#0fbdb2", "fth-user-check"),
                createStatCard("Posko Tersedia", String.valueOf(totalPosko), "#eef2ff", "#4f46e5", "fth-home"),
                createStatCard("Paket Bantuan", formattedBantuan, "#fef3c7", "#d97706", "fth-package"));

        for (Node n : statsRow.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        // Split row: Map + Priority
        HBox splitRow = new HBox(20);
        VBox.setVgrow(splitRow, Priority.ALWAYS);

        // Map card
        VBox mapCard = new VBox(15);
        mapCard.getStyleClass().add("card");

        HBox mapTitleRow = new HBox(8);
        mapTitleRow.setAlignment(Pos.CENTER_LEFT);
        FontIcon mapIcon = new FontIcon("fth-map-pin");
        mapIcon.setIconSize(16);
        mapIcon.setIconColor(Color.web(UIHelper.TEXT_MUTED));
        Label mapTitle = new Label("Ringkasan Wilayah Terdampak");
        mapTitle.getStyleClass().add("card-title");
        mapTitleRow.getChildren().addAll(mapIcon, mapTitle);

        // Responsive canvas that fills the card
        StackPane mapContainer = new StackPane();
        VBox.setVgrow(mapContainer, Priority.ALWAYS);
        Canvas mapCanvas = new Canvas();
        mapContainer.getChildren().add(mapCanvas);

        // Bind canvas size to container and redraw on resize
        mapContainer.widthProperty().addListener((obs, oldVal, newVal) -> {
            mapCanvas.setWidth(newVal.doubleValue());
            redrawMap(mapCanvas);
        });
        mapContainer.heightProperty().addListener((obs, oldVal, newVal) -> {
            mapCanvas.setHeight(newVal.doubleValue());
            redrawMap(mapCanvas);
        });

        mapCard.getChildren().addAll(mapTitleRow, mapContainer);
        HBox.setHgrow(mapCard, Priority.ALWAYS);

        // Priority card
        VBox priorityCard = new VBox(15);
        priorityCard.getStyleClass().add("card");
        priorityCard.setPrefWidth(340);
        priorityCard.setMinWidth(340);

        HBox pTitleRow = new HBox(8);
        pTitleRow.setAlignment(Pos.CENTER_LEFT);
        FontIcon pIcon = new FontIcon("fth-cpu");
        pIcon.setIconSize(16);
        pIcon.setIconColor(Color.web(UIHelper.TEXT_MUTED));
        Label pTitle = new Label("Korban Prioritas AI");
        pTitle.getStyleClass().add("card-title");
        pTitleRow.getChildren().addAll(pIcon, pTitle);

        VBox listPanel = new VBox(10);
        List<Korban> priorityList = korbanDAO.getByPrioritas();
        int count = 0;
        for (Korban k : priorityList) {
            if (count >= 4)
                break;

            String status = "Darurat";
            if (k.getSkorPrioritas() < 60) {
                status = "Sedang";
            } else if (k.getSkorPrioritas() < 80) {
                status = "Tinggi";
            }

            listPanel.getChildren()
                    .add(createPriorityRow(k.getNamaLengkap(), "Skor AI: " + (int) k.getSkorPrioritas(), status));
            count++;
        }

        priorityCard.getChildren().addAll(pTitleRow, listPanel);

        splitRow.getChildren().addAll(mapCard, priorityCard);

        outerPanel.getChildren().addAll(statsRow, splitRow);
        return outerPanel;
    }

    private HBox createPriorityRow(String name, String scoreText, String status) {
        HBox row = new HBox();
        row.getStyleClass().add("priority-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 15, 10, 15));
        row.setMaxWidth(Double.MAX_VALUE);

        VBox textBox = new VBox(2);
        Label lblName = new Label(name);
        lblName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + UIHelper.TEXT_MAIN + ";");
        Label lblScore = new Label(scoreText);
        lblScore.setStyle("-fx-font-size: 11px; -fx-text-fill: " + UIHelper.TEXT_MUTED + ";");
        textBox.getChildren().addAll(lblName, lblScore);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox badge = UIHelper.createBadge(status);

        row.getChildren().addAll(textBox, spacer, badge);
        return row;
    }

    private VBox createStatCard(String title, String value, String iconBg, String iconFg, String iconName) {
        VBox card = new VBox();
        card.getStyleClass().add("stat-card");

        HBox content = new HBox(15);
        content.setAlignment(Pos.CENTER_LEFT);

        StackPane iconCircle = new StackPane();
        iconCircle.getStyleClass().add("stat-icon-circle");
        iconCircle.setStyle("-fx-background-color: " + iconBg + ";");

        FontIcon statIcon = new FontIcon(iconName);
        statIcon.setIconSize(20);
        statIcon.setIconColor(Color.web(iconFg));
        iconCircle.getChildren().add(statIcon);

        VBox textBox = new VBox(2);
        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("stat-card-title");
        Label lblValue = new Label(value);
        lblValue.getStyleClass().add("stat-card-value");
        textBox.getChildren().addAll(lblTitle, lblValue);

        content.getChildren().addAll(iconCircle, textBox);
        card.getChildren().add(content);

        return card;
    }

    private void redrawMap(Canvas canvas) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0)
            return;
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);
        drawRealMap(gc, w, h);
    }

    private void drawRealMap(GraphicsContext gc, double w, double h) {
        // Dotted border
        gc.setLineDashes(6);
        gc.setStroke(Color.web(UIHelper.CARD_BORDER));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(0, 0, w - 1, h - 1, 16, 16);
        gc.setLineDashes(null);

        // Map label
        gc.setFill(Color.web("#94a3b8"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        String txt = "Peta Distribusi Posko Pengungsian";
        double textWidth = computeTextWidth(txt, gc.getFont());
        gc.fillText(txt, (w - textWidth) / 2, 25);

        // Fetch real poskos
        PoskoDAO poskoDAO = new PoskoDAO();
        List<Posko> poskos = poskoDAO.getAll();

        if (poskos.isEmpty()) {
            gc.setFill(Color.web("#cbd5e1"));
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
            String noData = "Tidak ada data posko";
            double ndw = computeTextWidth(noData, gc.getFont());
            gc.fillText(noData, (w - ndw) / 2, h / 2);
            return;
        }

        // Determine bounds from active posko coordinates
        double minLat = Double.MAX_VALUE;
        double maxLat = -Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE;
        double maxLon = -Double.MAX_VALUE;
        boolean hasCoords = false;

        for (Posko p : poskos) {
            double lat = p.getKoordinatLat();
            double lon = p.getKoordinatLong();
            if (lat == 0 || lon == 0)
                continue;

            hasCoords = true;
            if (lat < minLat)
                minLat = lat;
            if (lat > maxLat)
                maxLat = lat;
            if (lon < minLon)
                minLon = lon;
            if (lon > maxLon)
                maxLon = lon;
        }

        if (!hasCoords) {
            gc.setFill(Color.web("#cbd5e1"));
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
            String noData = "Posko tidak memiliki koordinat";
            double ndw = computeTextWidth(noData, gc.getFont());
            gc.fillText(noData, (w - ndw) / 2, h / 2);
            return;
        }

        // Add padding padding to the boundary
        double latRange = maxLat - minLat;
        double lonRange = maxLon - minLon;

        double latPad = latRange * 0.25;
        double lonPad = lonRange * 0.25;

        if (latRange == 0)
            latPad = 0.05;
        if (lonRange == 0)
            lonPad = 0.05;

        minLat -= latPad;
        maxLat += latPad;
        minLon -= lonPad;
        maxLon += lonPad;

        double padding = 45;

        // Draw posko markers dynamically
        for (Posko p : poskos) {
            double lat = p.getKoordinatLat();
            double lon = p.getKoordinatLong();
            if (lat == 0 || lon == 0)
                continue;

            // X scale: longitude maps to left-right
            double x = padding + ((lon - minLon) / (maxLon - minLon)) * (w - 2 * padding);
            // Y scale: latitude maps to top-bottom (note: maxLat is higher up, minLat is
            // lower down)
            double y = padding + ((maxLat - lat) / (maxLat - minLat)) * (h - 2 * padding - 20) + 15;

            // Occupancy ratio color code
            double ratio = p.getKapasitas() > 0 ? (double) p.getJumlahPenghuni() / p.getKapasitas() : 0.0;
            String colorHex = UIHelper.BADGE_AMAN_FG; // Green for Aman
            if (ratio > 0.85) {
                colorHex = UIHelper.BADGE_DARURAT_FG; // Red for Darurat
            } else if (ratio >= 0.60) {
                colorHex = UIHelper.BADGE_TINGGI_FG; // Orange for Sedang
            }

            drawMarker(gc, x, y, p.getNamaPosko(), colorHex);
        }
    }

    private void drawMarker(GraphicsContext gc, double x, double y, String label, String colorHex) {
        Color color = Color.web(colorHex);
        gc.setFill(color);
        double r = 7;
        gc.fillOval(x - r, y - r * 2, r * 2, r * 2);
        gc.fillPolygon(new double[] { x - r, x, x + r }, new double[] { y - r, y + 2, y - r }, 3);

        gc.setFill(Color.WHITE);
        gc.fillOval(x - 3, y - r * 2 + 4, 6, 6);

        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        double tw = computeTextWidth(label, gc.getFont());
        double lw = tw + 12;
        double lh = 20;
        double lx = x - lw / 2;
        double ly = y + 8;

        gc.setFill(Color.WHITE);
        gc.fillRoundRect(lx, ly, lw, lh, 6, 6);
        gc.setStroke(Color.web(UIHelper.CARD_BORDER));
        gc.setLineWidth(1);
        gc.strokeRoundRect(lx, ly, lw, lh, 6, 6);

        gc.setFill(Color.web(UIHelper.TEXT_MAIN));
        gc.fillText(label, lx + 6, ly + 14);
    }

    private double computeTextWidth(String text, Font font) {
        javafx.scene.text.Text helper = new javafx.scene.text.Text(text);
        helper.setFont(font);
        return helper.getLayoutBounds().getWidth();
    }

    private void drawDropletLogo(GraphicsContext gc, double x, double y, double w, double h, Color stroke) {
        gc.setStroke(stroke);
        gc.setLineWidth(2.5);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);

        double scx = x + w * 0.38, scy = y + h * 0.48;
        double sw = w * 0.26, sh = h * 0.35;

        gc.beginPath();
        gc.moveTo(scx, scy - sh / 2.0);
        gc.bezierCurveTo(scx + sw / 2.0, scy - sh / 6.0, scx + sw / 2.0, scy + sh / 2.0, scx, scy + sh / 2.0);
        gc.bezierCurveTo(scx - sw / 2.0, scy + sh / 2.0, scx - sw / 2.0, scy - sh / 6.0, scx, scy - sh / 2.0);
        gc.closePath();
        gc.stroke();

        double lcx = x + w * 0.58, lcy = y + h * 0.44;
        double lw = w * 0.36, lh = h * 0.52;

        gc.beginPath();
        gc.moveTo(lcx, lcy - lh / 2.0);
        gc.bezierCurveTo(lcx + lw / 2.0, lcy - lh / 6.0, lcx + lw / 2.0, lcy + lh / 2.0, lcx, lcy + lh / 2.0);
        gc.bezierCurveTo(lcx - lw * 0.4, lcy + lh * 0.5, lcx - lw * 0.5, lcy + lh * 0.2, lcx - lw * 0.3,
                lcy + lh * 0.1);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(lcx, lcy - lh / 2.0);
        gc.bezierCurveTo(lcx - lw / 3.0, lcy - lh / 3.0, lcx - lw * 0.45, lcy - lh / 8.0, lcx - lw * 0.48,
                lcy + lh * 0.05);
        gc.stroke();
    }

    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Logout");
        confirm.setHeaderText(null);
        confirm.setContentText("Apakah Anda yakin ingin logout?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                SessionManager.logout();
                stage.close();

                Stage loginStage = new Stage();
                FXLoginForm loginForm = new FXLoginForm();
                loginForm.start(loginStage);
            }
        });
    }
}
