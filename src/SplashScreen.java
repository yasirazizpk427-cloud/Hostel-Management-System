import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;

public class SplashScreen extends Application {

    @Override
    public void start(Stage splashStage) {
        splashStage.initStyle(StageStyle.UNDECORATED);

        // Logo circle with initials
        Circle logoBg = new Circle(55);
        logoBg.setFill(Color.web("#3498db"));

        Label logoText = new Label("HMS");
        logoText.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        logoText.setStyle("-fx-text-fill: white;");

        StackPane logo = new StackPane(logoBg, logoText);

        // App name
        Label appName = new Label("Hostel Management System");
        appName.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        appName.setStyle("-fx-text-fill: white;");

        Label version = new Label("Version 1.0  |  Professional Edition");
        version.setFont(Font.font("Arial", 13));
        version.setStyle("-fx-text-fill: #7f8c8d;");

        // Progress bar
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(350);
        progressBar.setPrefHeight(6);
        progressBar.setStyle(
                "-fx-accent: #3498db;" +
                        "-fx-background-color: #2c3e50;" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;"
        );

        Label loadingLabel = new Label("Loading...");
        loadingLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

        // Copyright
        Label copyright = new Label("© 2026 Hostel Management System. All rights reserved.");
        copyright.setStyle("-fx-text-fill: #4a4a4a; -fx-font-size: 11px;");

        VBox centerBox = new VBox(18, logo, appName, version, progressBar, loadingLabel);
        centerBox.setAlignment(Pos.CENTER);

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setSpacing(0);

        VBox mainArea = new VBox(centerBox);
        mainArea.setAlignment(Pos.CENTER);
        mainArea.setPadding(new Insets(60));
        VBox.setVgrow(mainArea, Priority.ALWAYS);

        HBox footer = new HBox(copyright);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(15));
        footer.setStyle("-fx-background-color: #0d1b2a;");

        root.getChildren().addAll(mainArea, footer);
        root.setStyle("-fx-background-color: #1a252f;");

        Scene scene = new Scene(root, 600, 380);
        splashStage.setScene(scene);
        splashStage.centerOnScreen();
        splashStage.show();

        // Animate progress bar
        Timeline timeline = new Timeline();
        double[] progress = {0};
        String[] messages = {"Connecting to database...", "Loading modules...", "Preparing dashboard...", "Almost ready..."};
        int[] step = {0};

        KeyFrame kf = new KeyFrame(Duration.millis(40), e -> {
            progress[0] += 0.015;
            progressBar.setProgress(progress[0]);
            if (progress[0] < 0.25 && step[0] == 0) { loadingLabel.setText(messages[0]); step[0] = 1; }
            else if (progress[0] > 0.25 && step[0] == 1) { loadingLabel.setText(messages[1]); step[0] = 2; }
            else if (progress[0] > 0.60 && step[0] == 2) { loadingLabel.setText(messages[2]); step[0] = 3; }
            else if (progress[0] > 0.85 && step[0] == 3) { loadingLabel.setText(messages[3]); step[0] = 4; }
        });

        timeline.getKeyFrames().add(kf);
        timeline.setCycleCount((int)(1.0 / 0.015) + 5);
        timeline.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(500), root);
            fade.setFromValue(1.0);
            fade.setToValue(0.0);
            fade.setOnFinished(ev -> {
                splashStage.close();
                Stage mainStage = new Stage();
                new LoginScreen().showLoginScreen(mainStage);
            });
            fade.play();
        });
        timeline.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
