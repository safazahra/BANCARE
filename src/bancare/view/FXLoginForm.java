package bancare.view;

import bancare.dao.PenggunaDAO;
import bancare.model.Pengguna;
import bancare.util.SessionManager;
import bancare.util.UIHelper;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Stage;

public class FXLoginForm extends Application {
    private TextField txtUsername;
    private PasswordField txtPassword;
    private PenggunaDAO penggunaDAO;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        penggunaDAO = new PenggunaDAO();

        StackPane root = new StackPane();

        // Background with gradient
        Region bgRegion = new Region();
        bgRegion.setStyle("-fx-background-color: linear-gradient(to bottom, white, #f1f5f9);");

        // Subtle glows
        Region cyanGlow = new Region();
        cyanGlow.setPrefSize(450, 450);
        cyanGlow.setMaxSize(450, 450);
        cyanGlow.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 50%, rgba(15,189,178,0.06), transparent);");
        StackPane.setAlignment(cyanGlow, Pos.TOP_LEFT);
        StackPane.setMargin(cyanGlow, new Insets(-150, 0, 0, -150));

        Region blueGlow = new Region();
        blueGlow.setPrefSize(500, 500);
        blueGlow.setMaxSize(500, 500);
        blueGlow.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 50%, rgba(59,130,246,0.05), transparent);");
        StackPane.setAlignment(blueGlow, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(blueGlow, new Insets(0, -200, -200, 0));

        VBox loginCard = createLoginCard();
        loginCard.setMaxWidth(420);
        loginCard.setMaxHeight(Region.USE_PREF_SIZE);

        root.getChildren().addAll(bgRegion, cyanGlow, blueGlow, loginCard);

        Scene scene = new Scene(root, 1000, 650);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        stage.setTitle("BANCARE - Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private VBox createLoginCard() {
        VBox card = new VBox(0);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER);

        // Logo
        StackPane logoBox = createLogoBox();
        VBox.setMargin(logoBox, new Insets(0, 0, 15, 0));

        // Title
        Label lblTitle = new Label("Masuk ke BANCARE");
        lblTitle.getStyleClass().add("login-title");

        // Subtitle
        Label lblSubtitle = new Label("Kelola data korban, relawan, posko, dan bantuan");
        lblSubtitle.getStyleClass().add("login-subtitle");
        VBox.setMargin(lblSubtitle, new Insets(5, 0, 30, 0));

        // Username
        VBox usernameBox = createFieldBox("Username");
        txtUsername = new TextField();
        txtUsername.setPromptText("Masukkan username");
        txtUsername.setPrefHeight(38);
        txtUsername.setMaxWidth(320);
        usernameBox.getChildren().add(txtUsername);

        // Password
        VBox passwordBox = createFieldBox("Password");
        txtPassword = new PasswordField();
        txtPassword.setPromptText("Masukkan password");
        txtPassword.setPrefHeight(38);
        txtPassword.setMaxWidth(320);
        passwordBox.getChildren().add(txtPassword);
        VBox.setMargin(passwordBox, new Insets(15, 0, 0, 0));

        // Login button
        Button btnLogin = new Button("LOGIN");
        btnLogin.getStyleClass().add("btn-primary-dark");
        btnLogin.setPrefWidth(320);
        btnLogin.setMaxWidth(320);
        btnLogin.setPrefHeight(44);
        btnLogin.setOnAction(e -> handleLogin());
        VBox.setMargin(btnLogin, new Insets(25, 0, 25, 0));

        // Enter key on password
        txtPassword.setOnAction(e -> handleLogin());

        // Footer
        Label lblFooter = new Label("Tema UAS: Bencana Banjir");
        lblFooter.getStyleClass().add("login-footer");

        card.getChildren().addAll(logoBox, lblTitle, lblSubtitle, usernameBox, passwordBox, btnLogin, lblFooter);
        return card;
    }

    private VBox createFieldBox(String labelText) {
        VBox box = new VBox(6);
        box.setMaxWidth(320);
        box.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label(labelText);
        label.getStyleClass().add("login-label");
        box.getChildren().add(label);

        return box;
    }

    private StackPane createLogoBox() {
        StackPane box = new StackPane();
        box.getStyleClass().add("login-logo-box");
        box.setMaxWidth(64);
        box.setMinWidth(64);
        box.setPrefWidth(64);
        box.setMaxHeight(64);
        box.setMinHeight(64);
        box.setPrefHeight(64);

        // Draw droplet logo on canvas
        Canvas canvas = new Canvas(44, 44);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        drawDropletLogo(gc, 2, 2, 40, 40, Color.web(UIHelper.ACCENT_CYAN));
        box.getChildren().add(canvas);

        return box;
    }

    private void drawDropletLogo(GraphicsContext gc, double x, double y, double w, double h, Color stroke) {
        gc.setStroke(stroke);
        gc.setLineWidth(3.0);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);

        // Small droplet (left)
        double scx = x + w * 0.38;
        double scy = y + h * 0.48;
        double sw = w * 0.26;
        double sh = h * 0.35;

        gc.beginPath();
        gc.moveTo(scx, scy - sh / 2.0);
        gc.bezierCurveTo(scx + sw / 2.0, scy - sh / 6.0, scx + sw / 2.0, scy + sh / 2.0, scx, scy + sh / 2.0);
        gc.bezierCurveTo(scx - sw / 2.0, scy + sh / 2.0, scx - sw / 2.0, scy - sh / 6.0, scx, scy - sh / 2.0);
        gc.closePath();
        gc.stroke();

        // Large droplet (right)
        double lcx = x + w * 0.58;
        double lcy = y + h * 0.44;
        double lw = w * 0.36;
        double lh = h * 0.52;

        gc.beginPath();
        gc.moveTo(lcx, lcy - lh / 2.0);
        gc.bezierCurveTo(lcx + lw / 2.0, lcy - lh / 6.0, lcx + lw / 2.0, lcy + lh / 2.0, lcx, lcy + lh / 2.0);
        gc.bezierCurveTo(lcx - lw * 0.4, lcy + lh * 0.5, lcx - lw * 0.5, lcy + lh * 0.2, lcx - lw * 0.3, lcy + lh * 0.1);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(lcx, lcy - lh / 2.0);
        gc.bezierCurveTo(lcx - lw / 3.0, lcy - lh / 3.0, lcx - lw * 0.45, lcy - lh / 8.0, lcx - lw * 0.48, lcy + lh * 0.05);
        gc.stroke();
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username dan password harus diisi!");
            return;
        }

        // Disable input during login attempt
        txtUsername.setDisable(true);
        txtPassword.setDisable(true);

        javafx.concurrent.Task<Pengguna> loginTask = new javafx.concurrent.Task<>() {
            @Override
            protected Pengguna call() throws Exception {
                return penggunaDAO.login(username, password);
            }
        };

        loginTask.setOnSucceeded(e -> {
            txtUsername.setDisable(false);
            txtPassword.setDisable(false);
            Pengguna pengguna = loginTask.getValue();
            if (pengguna != null) {
                SessionManager.setCurrentUser(pengguna);
                primaryStage.close();
                FXMainDashboard dashboard = new FXMainDashboard();
                dashboard.show();
            } else {
                showError("Username atau password salah!");
                txtPassword.setText("");
            }
        });

        loginTask.setOnFailed(e -> {
            txtUsername.setDisable(false);
            txtPassword.setDisable(false);
            showError("Terjadi kesalahan saat menghubungi database!");
        });

        new Thread(loginTask).start();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
