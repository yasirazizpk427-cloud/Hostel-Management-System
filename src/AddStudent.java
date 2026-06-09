import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddStudent {

    private Dashboard dashboard;

    public void show(Dashboard dashboard) {
        this.dashboard = dashboard;
        Stage stage = new Stage();

        // ── Title Bar ──────────────────────────────────────────
        Label pageTitle = new Label("Add New Student");
        pageTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        pageTitle.setStyle("-fx-text-fill: white;");

        HBox titleBar = new HBox(pageTitle);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(18, 25, 18, 25));
        titleBar.setStyle("-fx-background-color: #1a252f;");

        // ── Form Fields ────────────────────────────────────────

        // Name
        Label nameLabel = makeLabel("Student Name");
        TextField nameField = makeField("Enter full name");

        // Age
        Label ageLabel = makeLabel("Age");
        TextField ageField = makeField("Enter age");

        // CMS ID
        Label cmsLabel = makeLabel("CMS ID");
        TextField cmsField = makeField("e.g. 053-23-0051");

        // Department
        Label deptLabel = makeLabel("Department");
        ComboBox<String> deptCombo = new ComboBox<>();
        deptCombo.getItems().addAll("CS", "BBA", "SE", "EE", "MBA", "Economics", "Law", "Other");
        deptCombo.setPromptText("Select department");
        deptCombo.setPrefWidth(Double.MAX_VALUE);
        deptCombo.setPrefHeight(38);

        // City
        Label cityLabel = makeLabel("City");
        TextField cityField = makeField("Enter city");

        // Room Number
        Label roomLabel = makeLabel("Room Number");
        ComboBox<String> roomCombo = new ComboBox<>();
        for (int i = 1; i <= 100; i++) roomCombo.getItems().add("Room " + i);
        roomCombo.setPromptText("Select room (1-100)");
        roomCombo.setPrefWidth(Double.MAX_VALUE);
        roomCombo.setPrefHeight(38);

        // Fees
        Label feesLabel = makeLabel("Fees (Rs)");
        TextField feesField = makeField("Enter fees amount");

        // ── Status Label ───────────────────────────────────────
        Label statusLabel = new Label("");
        statusLabel.setFont(Font.font("Arial", 13));
        statusLabel.setWrapText(true);

        // ── Buttons ────────────────────────────────────────────
        Button saveBtn = new Button("Save Student");
        saveBtn.setPrefHeight(42);
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        saveBtn.setStyle(btnStyle("#3498db"));
        saveBtn.setOnMouseEntered(e -> saveBtn.setStyle(btnStyle("#2980b9")));
        saveBtn.setOnMouseExited(e  -> saveBtn.setStyle(btnStyle("#3498db")));

        Button clearBtn = new Button("Clear Form");
        clearBtn.setPrefHeight(42);
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        clearBtn.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: #2c3e50;" +
                        "-fx-background-radius: 7;" +
                        "-fx-border-color: #bdc3c7;" +
                        "-fx-border-radius: 7;" +
                        "-fx-cursor: hand;"
        );

        Button closeBtn = new Button("Close");
        closeBtn.setPrefHeight(42);
        closeBtn.setMaxWidth(Double.MAX_VALUE);
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        closeBtn.setStyle(
                "-fx-background-color: #e74c3c;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 7;" +
                        "-fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> stage.close());

        HBox btnRow = new HBox(15, saveBtn, clearBtn, closeBtn);
        HBox.setHgrow(closeBtn, Priority.ALWAYS);
        btnRow.setAlignment(Pos.CENTER);
        HBox.setHgrow(saveBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        // ── Save Action ────────────────────────────────────────
        saveBtn.setOnAction(e -> {
            String name  = nameField.getText().trim();
            String age   = ageField.getText().trim();
            String cms   = cmsField.getText().trim();
            String dept  = deptCombo.getValue();
            String city  = cityField.getText().trim();
            String room  = roomCombo.getValue();
            String fees  = feesField.getText().trim();

            if (name.isEmpty() || age.isEmpty() || cms.isEmpty() ||
                    dept == null || city.isEmpty() || room == null || fees.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                statusLabel.setText("Please fill in all fields!");
            } else {
                try {
                    Connection conn = DBConnection.getConnection();
                    String sql = "INSERT INTO students (name, age, cms_id, department, city, room, fees, fee_status) VALUES (?,?,?,?,?,?,?,?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, name);
                    stmt.setInt(2, Integer.parseInt(age));
                    stmt.setString(3, cms);
                    stmt.setString(4, dept);
                    stmt.setString(5, city);
                    stmt.setString(6, room);
                    stmt.setString(7, fees);
                    stmt.setString(8, "Pending");
                    stmt.executeUpdate();

                    statusLabel.setStyle("-fx-text-fill: #27ae60;");
                    statusLabel.setText("Student \"" + name + "\" saved successfully!");

                    // Refresh dashboard numbers
                    if (dashboard != null) dashboard.refreshStats();

                    // Clear form
                    nameField.clear(); ageField.clear(); cmsField.clear();
                    deptCombo.setValue(null); cityField.clear();
                    roomCombo.setValue(null); feesField.clear();

                } catch (Exception ex) {
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                    statusLabel.setText("Error saving student: " + ex.getMessage());
                }
            }
        });

        // ── Clear Action ───────────────────────────────────────
        clearBtn.setOnAction(e -> {
            nameField.clear(); ageField.clear(); cmsField.clear();
            deptCombo.setValue(null); cityField.clear();
            roomCombo.setValue(null); feesField.clear();
            statusLabel.setText("");
        });

        // ── Left Column ────────────────────────────────────────
        VBox leftCol = new VBox(10,
                nameLabel,  nameField,
                ageLabel,   ageField,
                cmsLabel,   cmsField
        );
        leftCol.setPrefWidth(280);

        // ── Right Column ───────────────────────────────────────
        VBox rightCol = new VBox(10,
                deptLabel,  deptCombo,
                cityLabel,  cityField,
                roomLabel,  roomCombo
        );
        rightCol.setPrefWidth(280);

        HBox columnsRow = new HBox(20, leftCol, rightCol);
        HBox.setHgrow(leftCol, Priority.ALWAYS);
        HBox.setHgrow(rightCol, Priority.ALWAYS);

        // ── Form Card ──────────────────────────────────────────
        VBox formCard = new VBox(14);
        formCard.setPadding(new Insets(28));
        formCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 10, 0, 0, 3);"
        );
        formCard.getChildren().addAll(
                columnsRow,
                feesLabel, feesField,
                statusLabel,
                btnRow
        );

        VBox contentArea = new VBox(formCard);
        contentArea.setPadding(new Insets(25, 30, 25, 30));
        contentArea.setStyle("-fx-background-color: #f5f6fa;");

        VBox root = new VBox(titleBar, contentArea);

        Scene scene = new Scene(root, 660, 520);
        stage.setScene(scene);
        stage.setTitle("Add New Student");
        stage.setResizable(true);
        stage.setMinWidth(600);
        stage.setMinHeight(480);
        stage.show();
    }

    private Label makeLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        l.setStyle("-fx-text-fill: #2c3e50;");
        return l;
    }

    private TextField makeField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setPrefHeight(38);
        f.setStyle(
                "-fx-background-color: #f8f9fa;" +
                        "-fx-border-color: #dce1e7;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 6 10 6 10;" +
                        "-fx-font-size: 13px;"
        );
        return f;
    }

    private String btnStyle(String color) {
        return "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;";
    }
}
