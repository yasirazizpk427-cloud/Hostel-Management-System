import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.*;
import java.sql.*;
import java.util.*;
import javafx.scene.chart.*;

public class Dashboard extends Application {

    private Stage mainStage;
    private String loggedInUser = "Admin";
    private Label studentCountLabel;
    private Label feesCountLabel;
    private Label roomsCountLabel;
    private HBox midRow;
    private Label paidCountLabel;
    private Label pendingCountLabel;

    public void show(Stage stage, String username) {
        this.loggedInUser = username;
        // ══════════════════════════════════════════════
        // TOP BAR
        // ══════════════════════════════════════════════
        Label welcomeLabel = new Label("Welcome, " + loggedInUser);
        welcomeLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        welcomeLabel.setStyle("-fx-text-fill: white;");

        Label systemTitle = new Label("Hostel Management System");
        systemTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        systemTitle.setStyle("-fx-text-fill: white;");
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: #27ae60;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> refreshStats());
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: #e74c3c;-fx-text-fill: white;" +
                        "-fx-font-size: 13px;-fx-font-weight: bold;" +
                        "-fx-padding: 8 20 8 20;-fx-background-radius: 6;-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> new LoginScreen().showLoginScreen(mainStage));

        BorderPane topBar = new BorderPane();
        topBar.setLeft(welcomeLabel);
        topBar.setCenter(systemTitle);
        HBox rightButtons = new HBox(10, refreshBtn, logoutBtn);
        rightButtons.setAlignment(Pos.CENTER);
        topBar.setRight(rightButtons);
        topBar.setPadding(new Insets(18, 25, 18, 25));
        topBar.setStyle("-fx-background-color: #1a252f;");

        // ══════════════════════════════════════════════
        // STATS CARDS
        // ══════════════════════════════════════════════
        studentCountLabel = new Label(String.valueOf(getTotalStudents()));
        feesCountLabel    = new Label("Rs " + getTotalFees());
        roomsCountLabel   = new Label(String.valueOf(getTotalRooms()));

        VBox studentsCard = makeStatCard(studentCountLabel, "Total Students", "#3498db");
        VBox roomsCard    = makeStatCard(roomsCountLabel,   "Rooms Occupied", "#2ecc71");
        VBox feesCard     = makeStatCard(feesCountLabel,    "Total Fees",     "#e67e22");

        // Extra stat cards
        paidCountLabel    = new Label(String.valueOf(getPaidCount()));
        pendingCountLabel = new Label(String.valueOf(getPendingCount()));
        VBox paidCard    = makeStatCard(paidCountLabel,    "Fees Paid",    "#27ae60");
        VBox pendingCard = makeStatCard(pendingCountLabel, "Fees Pending", "#e74c3c");
        HBox statsRow = new HBox(18);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.setPadding(new Insets(25, 30, 10, 30));
        statsRow.getChildren().addAll(studentsCard, roomsCard, feesCard, paidCard, pendingCard);
        for (javafx.scene.Node n : statsRow.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
            ((VBox) n).setMaxWidth(Double.MAX_VALUE);
        }

        // ══════════════════════════════════════════════
        // CHART + BUTTONS ROW
        // ══════════════════════════════════════════════
        BarChart<String, Number> chart = buildDeptChart();
        chart.setPrefWidth(420);
        chart.setPrefHeight(200);

        // Feature Buttons
        Button addStudentBtn  = makeFeatureButton("Add Student",   "#3498db", "Add new student records");
        Button viewStudentBtn = makeFeatureButton("View Students", "#2ecc71", "View, edit & delete");
        Button manageRoomBtn  = makeFeatureButton("Manage Rooms",  "#9b59b6", "View room occupancy");
        Button feesBtn        = makeFeatureButton("Fees",          "#e67e22", "Track fees & payments");

        addStudentBtn.setOnAction(e  -> new AddStudent().show(this));
        viewStudentBtn.setOnAction(e -> openStudentsTable());
        manageRoomBtn.setOnAction(e  -> openManageRooms());
        feesBtn.setOnAction(e        -> openFeesScreen());

        VBox btn1 = new VBox(10, addStudentBtn, viewStudentBtn);
        VBox btn2 = new VBox(10, manageRoomBtn, feesBtn);
        addStudentBtn.setMaxWidth(Double.MAX_VALUE);
        viewStudentBtn.setMaxWidth(Double.MAX_VALUE);
        manageRoomBtn.setMaxWidth(Double.MAX_VALUE);
        feesBtn.setMaxWidth(Double.MAX_VALUE);
        addStudentBtn.setPrefHeight(70);
        viewStudentBtn.setPrefHeight(70);
        manageRoomBtn.setPrefHeight(70);
        feesBtn.setPrefHeight(70);

        VBox btnCol = new VBox(10, btn1, btn2);
        btnCol.setPrefWidth(300);

         midRow = new HBox(20, chart, btnCol);
        midRow.setPadding(new Insets(10, 30, 10, 30));
        midRow.setAlignment(Pos.CENTER);
        HBox.setHgrow(chart, Priority.ALWAYS);

        // ══════════════════════════════════════════════
        // FOOTER
        // ══════════════════════════════════════════════
        Label footer = new Label("Hostel Management System © 2026  |  Professional Edition  |  Admin Panel");
        footer.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 11px;");
        HBox footerBox = new HBox(footer);
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setPadding(new Insets(10));
        footerBox.setStyle("-fx-background-color: #f0f0f0;-fx-border-color: #dddddd;-fx-border-width: 1 0 0 0;");

        VBox root = new VBox(topBar, statsRow, midRow, footerBox);
        root.setStyle("-fx-background-color: #f5f6fa;");

        Scene scene = new Scene(root, 1000, 580);
        stage.setScene(scene);
        stage.setTitle("Hostel Management System - Dashboard");
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(540);
        stage.show();
    }

    // ── Bar Chart ──────────────────────────────────────────────
    private BarChart<String, Number> buildDeptChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Department");
        yAxis.setLabel("Students");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(10);
        yAxis.setTickUnit(1);
        chart.setTitle("Students per Department");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setStyle("-fx-background-color: white;-fx-background-radius: 10;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT department, COUNT(*) as cnt FROM students GROUP BY department"
            );
            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("department"), rs.getInt("cnt")));
            }
        } catch (Exception e) { System.out.println(e.getMessage()); }

        chart.getData().add(series);
        return chart;
    }
    public void refreshStats() {
        // Update stat cards
        studentCountLabel.setText(String.valueOf(getTotalStudents()));
        feesCountLabel.setText("Rs " + getTotalFees());
        roomsCountLabel.setText(String.valueOf(getTotalRooms()));

        // Update paid/pending by querying database directly
        try {
            Connection conn = DBConnection.getConnection();

            ResultSet rsPaid = conn.createStatement().executeQuery(
                    "SELECT COUNT(*) FROM students WHERE fee_status = 'Paid'");
            if (rsPaid.next()) paidCountLabel.setText(String.valueOf(rsPaid.getInt(1)));

            ResultSet rsPending = conn.createStatement().executeQuery(
                    "SELECT COUNT(*) FROM students WHERE fee_status = 'Pending' OR fee_status IS NULL");
            if (rsPending.next()) pendingCountLabel.setText(String.valueOf(rsPending.getInt(1)));

        } catch (Exception e) { System.out.println(e.getMessage()); }

        // Rebuild chart
        // Refresh chart data only without rebuilding
        if (midRow != null) {
            BarChart<String, Number> existingChart =
                    (BarChart<String, Number>) midRow.getChildren().get(0);
            existingChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            try {
                Connection conn = DBConnection.getConnection();
                ResultSet rs = conn.createStatement().executeQuery(
                        "SELECT department, COUNT(*) as cnt FROM students GROUP BY department");
                while (rs.next()) {
                    series.getData().add(new XYChart.Data<>(
                            rs.getString("department"), rs.getInt("cnt")));
                }
            } catch (Exception e) { System.out.println(e.getMessage()); }
            existingChart.getData().add(series);
        }
    }
    // ══════════════════════════════════════════════════════════
    // VIEW STUDENTS TABLE
    // ══════════════════════════════════════════════════════════
    private void openStudentsTable() {
        Stage tableStage = new Stage();

        Label title = new Label("All Students");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #2c3e50;");

        TextField searchField = new TextField();
        searchField.setPromptText("Search by name, CMS ID or department...");
        searchField.setPrefWidth(300);
        searchField.setPrefHeight(36);
        searchField.setStyle(
                "-fx-background-color: white;-fx-border-color: #dce1e7;" +
                        "-fx-border-radius: 7;-fx-background-radius: 7;" +
                        "-fx-padding: 6 12 6 12;-fx-font-size: 13px;"
        );

        Button exportBtn = new Button("Export to PDF");
        exportBtn.setStyle(
                "-fx-background-color: #8e44ad;-fx-text-fill: white;" +
                        "-fx-background-radius: 7;-fx-cursor: hand;" +
                        "-fx-font-weight: bold;-fx-padding: 8 16 8 16;"
        );

        HBox topRow = new HBox(15, title, searchField, exportBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-font-size: 13px;");

        String[] colNames = {"ID", "Name", "Age", "CMS ID", "Dept", "City", "Room", "Fees", "Status"};
        for (int i = 0; i < colNames.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(colNames[i]);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));

            if (i == 8) {
                col.setCellFactory(c -> new TableCell<>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) { setText(null); setStyle(""); }
                        else {
                            setText(item);
                            if (item.equals("Paid")) {
                                setStyle("-fx-text-fill: white;-fx-background-color: #27ae60;-fx-background-radius: 5;-fx-font-weight: bold;");
                            } else {
                                setStyle("-fx-text-fill: white;-fx-background-color: #e74c3c;-fx-background-radius: 5;-fx-font-weight: bold;");
                            }
                        }
                    }
                });
            }
            table.getColumns().add(col);
        }

        // Edit column
        TableColumn<String[], String> editCol = new TableColumn<>("Edit");
        editCol.setCellFactory(col -> new TableCell<>() {
            final Button btn = new Button("Edit");
            { btn.setStyle("-fx-background-color: #3498db;-fx-text-fill: white;-fx-background-radius: 5;-fx-cursor: hand;-fx-padding: 4 10 4 10;-fx-font-size: 12px;");
                btn.setOnAction(e -> openEditStudent(getTableView().getItems().get(getIndex()), table)); }
            @Override protected void updateItem(String i, boolean empty) {
                super.updateItem(i, empty); setGraphic(empty ? null : btn);
            }
        });

        // Delete column
        TableColumn<String[], String> deleteCol = new TableColumn<>("Delete");
        deleteCol.setCellFactory(col -> new TableCell<>() {
            final Button btn = new Button("Delete");
            { btn.setStyle("-fx-background-color: #e74c3c;-fx-text-fill: white;-fx-background-radius: 5;-fx-cursor: hand;-fx-padding: 4 10 4 10;-fx-font-size: 12px;");
                btn.setOnAction(e -> { String[] row = getTableView().getItems().get(getIndex()); confirmAndDelete(row[0], row[1], table); }); }
            @Override protected void updateItem(String i, boolean empty) {
                super.updateItem(i, empty); setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(editCol, deleteCol);

        List<String[]> allStudents = loadAllStudents();
        table.getItems().addAll(allStudents);

        // Search
        searchField.textProperty().addListener((obs, o, newVal) -> {
            table.getItems().clear();
            String kw = newVal.toLowerCase().trim();
            if (kw.isEmpty()) { table.getItems().addAll(allStudents); return; }
            for (String[] row : allStudents) {
                if (row[1].toLowerCase().contains(kw) || row[3].toLowerCase().contains(kw) || row[4].toLowerCase().contains(kw))
                    table.getItems().add(row);
            }
        });

        // Export to PDF
        exportBtn.setOnAction(e -> exportToPDF(table.getItems(), tableStage));

        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #e74c3c;-fx-text-fill: white;-fx-padding: 8 24 8 24;-fx-background-radius: 6;-fx-cursor: hand;-fx-font-weight: bold;");
        closeBtn.setOnAction(e -> {
            tableStage.close();
            refreshStats();
        });

        VBox layout = new VBox(15, topRow, table, closeBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #f5f6fa;");

        tableStage.setScene(new Scene(layout, 1050, 560));
        tableStage.setTitle("View Students");
        tableStage.setResizable(true);
        tableStage.setMinWidth(900);
        tableStage.show();
    }

    // ══════════════════════════════════════════════════════════
    // EXPORT TO PDF (using plain text file as PDF simulation)
    // ══════════════════════════════════════════════════════════
    private void exportToPDF(List<String[]> students, Stage owner) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Student Report");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Report", "*.txt"));
        fc.setInitialFileName("Students_Report.txt");
        File file = fc.showSaveDialog(owner);
        if (file == null) return;

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("========================================");
            pw.println("   HOSTEL MANAGEMENT SYSTEM");
            pw.println("   Student Report");
            pw.println("   Generated: " + new java.util.Date());
            pw.println("========================================");
            pw.println();
            pw.printf("%-4s %-20s %-4s %-14s %-6s %-10s %-8s %-8s %-8s%n",
                    "ID","Name","Age","CMS ID","Dept","City","Room","Fees","Status");
            pw.println("--------------------------------------------------------------------------------");
            for (String[] row : students) {
                pw.printf("%-4s %-20s %-4s %-14s %-6s %-10s %-8s %-8s %-8s%n",
                        row[0],row[1],row[2],row[3],row[4],row[5],row[6],row[7],row[8]);
            }
            pw.println("--------------------------------------------------------------------------------");
            pw.println("Total Students: " + students.size());
            pw.println("Total Fees: Rs " + getTotalFees());
            pw.println("========================================");

            showInfo("Export Successful!", "Report saved to:\n" + file.getAbsolutePath());
        } catch (Exception ex) {
            showInfo("Error", "Could not save file: " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════
    // EDIT STUDENT
    // ══════════════════════════════════════════════════════════
    private void openEditStudent(String[] row, TableView<String[]> table) {
        Stage editStage = new Stage();

        Label pageTitle = new Label("Edit Student");
        pageTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        pageTitle.setStyle("-fx-text-fill: white;");
        HBox titleBar = new HBox(pageTitle);
        titleBar.setPadding(new Insets(16, 25, 16, 25));
        titleBar.setStyle("-fx-background-color: #1a252f;");

        TextField nameField = makeEditField(row[1]);
        TextField ageField  = makeEditField(row[2]);
        TextField cmsField  = makeEditField(row[3]);
        TextField cityField = makeEditField(row[5]);
        TextField feesField = makeEditField(row[7]);

        ComboBox<String> deptCombo = new ComboBox<>();
        deptCombo.getItems().addAll("CS","BBA","SE","EE","MBA","Economics","Law","Other");
        deptCombo.setValue(row[4]);
        deptCombo.setPrefWidth(Double.MAX_VALUE); deptCombo.setPrefHeight(38);

        ComboBox<String> roomCombo = new ComboBox<>();
        for (int i = 1; i <= 100; i++) roomCombo.getItems().add("Room " + i);
        roomCombo.setValue(row[6]);
        roomCombo.setPrefWidth(Double.MAX_VALUE); roomCombo.setPrefHeight(38);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Paid", "Pending");
        statusCombo.setValue(row[8]);
        statusCombo.setPrefWidth(Double.MAX_VALUE); statusCombo.setPrefHeight(38);

        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: #27ae60;-fx-font-size: 12px;");

        Button saveBtn = new Button("Save Changes");
        saveBtn.setPrefHeight(42); saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        saveBtn.setStyle("-fx-background-color: #3498db;-fx-text-fill: white;-fx-background-radius: 7;-fx-cursor: hand;");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setPrefHeight(42); cancelBtn.setMaxWidth(Double.MAX_VALUE);
        cancelBtn.setStyle("-fx-background-color: #95a5a6;-fx-text-fill: white;-fx-background-radius: 7;-fx-cursor: hand;");
        cancelBtn.setOnAction(e -> {
            editStage.close();
            refreshStats();
        });

        saveBtn.setOnAction(e -> {
            try {
                Connection conn = DBConnection.getConnection();
                String sql = "UPDATE students SET name=?,age=?,cms_id=?,department=?,city=?,room=?,fees=?,fee_status=? WHERE id=?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, nameField.getText().trim());
                stmt.setInt(2, Integer.parseInt(ageField.getText().trim()));
                stmt.setString(3, cmsField.getText().trim());
                stmt.setString(4, deptCombo.getValue());
                stmt.setString(5, cityField.getText().trim());
                stmt.setString(6, roomCombo.getValue());
                stmt.setString(7, feesField.getText().trim());
                stmt.setString(8, statusCombo.getValue());
                stmt.setInt(9, Integer.parseInt(row[0]));
                stmt.executeUpdate();
                List<String[]> updated = loadAllStudents();
                table.getItems().clear();
                table.getItems().addAll(updated);
                refreshStats();
                editStage.close();
                refreshStats();
            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });

        HBox btnRow = new HBox(15, saveBtn, cancelBtn);
        HBox.setHgrow(saveBtn, Priority.ALWAYS); HBox.setHgrow(cancelBtn, Priority.ALWAYS);

        VBox leftCol = new VBox(10, makeLabel("Student Name"), nameField, makeLabel("Age"), ageField, makeLabel("CMS ID"), cmsField);
        VBox rightCol = new VBox(10, makeLabel("Department"), deptCombo, makeLabel("City"), cityField, makeLabel("Room"), roomCombo);
        HBox.setHgrow(leftCol, Priority.ALWAYS); HBox.setHgrow(rightCol, Priority.ALWAYS);
        HBox columnsRow = new HBox(20, leftCol, rightCol);

        VBox formCard = new VBox(14, columnsRow,
                makeLabel("Fees (Rs)"), feesField,
                makeLabel("Fee Status"), statusCombo,
                statusLabel, btnRow);
        formCard.setPadding(new Insets(28));
        formCard.setStyle("-fx-background-color: white;-fx-background-radius: 12;-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 10, 0, 0, 3);");

        VBox content = new VBox(formCard);
        content.setPadding(new Insets(25, 30, 25, 30));
        content.setStyle("-fx-background-color: #f5f6fa;");

        editStage.setScene(new Scene(new VBox(titleBar, content), 680, 540));
        editStage.setTitle("Edit Student");
        editStage.setResizable(false);
        editStage.show();
    }

    // ══════════════════════════════════════════════════════════
    // DELETE
    // ══════════════════════════════════════════════════════════
    private void confirmAndDelete(String id, String name, TableView<String[]> table) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Student");
        alert.setHeaderText("Are you sure?");
        alert.setContentText("Delete student \"" + name + "\"?\nThis action cannot be undone!");
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try {
                    Connection conn = DBConnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement("DELETE FROM students WHERE id=?");
                    stmt.setInt(1, Integer.parseInt(id));
                    stmt.executeUpdate();
                    List<String[]> updated = loadAllStudents();
                    table.getItems().clear();
                    table.getItems().addAll(updated);
                    refreshStats();
                } catch (Exception ex) { System.out.println(ex.getMessage()); }
            }
        });
    }

    // ══════════════════════════════════════════════════════════
    // MANAGE ROOMS
    // ══════════════════════════════════════════════════════════
    private void openManageRooms() {
        Stage roomStage = new Stage();
        Label title = new Label("Room Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #2c3e50;");

        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-font-size: 13px;");

        for (String c : new String[]{"Room","Student Name","Age","CMS ID","Status"}) {
            final int idx = Arrays.asList("Room","Student Name","Age","CMS ID","Status").indexOf(c);
            TableColumn<String[], String> col = new TableColumn<>(c);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            if (c.equals("Status")) {
                col.setCellFactory(cc -> new TableCell<>() {
                    @Override protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) { setText(null); setStyle(""); }
                        else { setText(item); setStyle("-fx-text-fill: white;-fx-background-color: #e74c3c;-fx-font-weight: bold;"); }
                    }
                });
            }
            table.getColumns().add(col);
        }

        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT room,name,age,cms_id FROM students ORDER BY room");
            while (rs.next()) {
                table.getItems().add(new String[]{rs.getString("room"),rs.getString("name"),String.valueOf(rs.getInt("age")),rs.getString("cms_id"),"Occupied"});
            }
        } catch (Exception e) { System.out.println(e.getMessage());
            e.printStackTrace();}

        if (table.getItems().isEmpty()) table.setPlaceholder(new Label("No students assigned to any room yet."));

        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #9b59b6;-fx-text-fill: white;-fx-padding: 8 24 8 24;-fx-background-radius: 6;-fx-cursor: hand;-fx-font-weight: bold;");
        closeBtn.setOnAction(e -> {
            roomStage.close();
            refreshStats();
        });

        VBox layout = new VBox(15, title, table, closeBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #f5f6fa;");
        roomStage.setScene(new Scene(layout, 780, 480));
        roomStage.setTitle("Manage Rooms");
        roomStage.setResizable(true);
        roomStage.show();
    }

    // ══════════════════════════════════════════════════════════
    // FEES SCREEN
    // ══════════════════════════════════════════════════════════
    private void openFeesScreen() {
        Stage feesStage = new Stage();
        Label title = new Label("Fees Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #2c3e50;");

        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-font-size: 13px;");

        for (String c : new String[]{"ID","Name","Room","Fees (Rs)","Status"}) {
            final int idx = Arrays.asList("ID","Name","Room","Fees (Rs)","Status").indexOf(c);
            TableColumn<String[], String> col = new TableColumn<>(c);
            col.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[idx]));
            if (c.equals("Status")) {
                col.setCellFactory(cc -> new TableCell<>() {
                    @Override protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) { setText(null); setStyle(""); }
                        else if (item.equals("Paid")) { setText(item); setStyle("-fx-text-fill: white;-fx-background-color: #27ae60;-fx-font-weight: bold;"); }
                        else { setText(item); setStyle("-fx-text-fill: white;-fx-background-color: #e74c3c;-fx-font-weight: bold;"); }
                    }
                });
            }
            table.getColumns().add(col);
        }

        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT id,name,room,fees,fee_status FROM students");
            while (rs.next()) {
                table.getItems().add(new String[]{
                        String.valueOf(rs.getInt("id")), rs.getString("name"),
                        rs.getString("room"), rs.getString("fees"),
                        rs.getString("fee_status") != null ? rs.getString("fee_status") : "Pending"
                });
            }
        } catch (Exception e) { System.out.println(e.getMessage()); }

        Label totalLabel = new Label("Total Fees Collected: Rs " + getTotalFees());
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        totalLabel.setStyle("-fx-text-fill: white;-fx-background-color: #e67e22;-fx-padding: 10 20 10 20;-fx-background-radius: 7;");

        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #e67e22;-fx-text-fill: white;-fx-padding: 8 24 8 24;-fx-background-radius: 6;-fx-cursor: hand;-fx-font-weight: bold;");
        closeBtn.setOnAction(e -> {
            feesStage.close();
            refreshStats();
        });
        VBox layout = new VBox(15, title, table, totalLabel, closeBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #f5f6fa;");
        feesStage.setScene(new Scene(layout, 700, 460));
        feesStage.setTitle("Fees Management");
        feesStage.setResizable(true);
        feesStage.show();
    }

    // ══════════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════════
    private List<String[]> loadAllStudents() {
        List<String[]> list = new ArrayList<>();
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM students");
            while (rs.next()) {
                list.add(new String[]{
                        String.valueOf(rs.getInt("id")), rs.getString("name"),
                        String.valueOf(rs.getInt("age")), rs.getString("cms_id"),
                        rs.getString("department"), rs.getString("city"),
                        rs.getString("room"), rs.getString("fees"),
                        rs.getString("fee_status") != null ? rs.getString("fee_status") : "Pending"
                });
            }
        } catch (Exception e) {
            System.out.println("Error loading students: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    private int getTotalStudents() {
        try { ResultSet rs = DBConnection.getConnection().createStatement().executeQuery("SELECT COUNT(*) FROM students"); if(rs.next()) return rs.getInt(1); } catch(Exception e){}  return 0;
    }
    private String getTotalFees() {
        try { ResultSet rs = DBConnection.getConnection().createStatement().executeQuery("SELECT SUM(CAST(fees AS DECIMAL)) FROM students"); if(rs.next()) return String.valueOf((int)rs.getDouble(1)); } catch(Exception e){} return "0";
    }
    private int getTotalRooms() {
        try { ResultSet rs = DBConnection.getConnection().createStatement().executeQuery("SELECT COUNT(DISTINCT room) FROM students WHERE room IS NOT NULL"); if(rs.next()) return rs.getInt(1); } catch(Exception e){} return 0;
    }
    private int getPaidCount() {
        try { ResultSet rs = DBConnection.getConnection().createStatement().executeQuery("SELECT COUNT(*) FROM students WHERE fee_status='Paid'"); if(rs.next()) return rs.getInt(1); } catch(Exception e){} return 0;
    }
    private int getPendingCount() {
        try { ResultSet rs = DBConnection.getConnection().createStatement().executeQuery("SELECT COUNT(*) FROM students WHERE fee_status='Pending' OR fee_status IS NULL"); if(rs.next()) return rs.getInt(1); } catch(Exception e){} return 0;
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private VBox makeStatCard(Label valueLabel, String title, String color) {
        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        valueLabel.setStyle("-fx-text-fill: " + color + ";");
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", 12));
        titleLabel.setStyle("-fx-text-fill: #7f8c8d;");
        VBox card = new VBox(5, valueLabel, titleLabel);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 8, 0, 0, 2);" +
                        "-fx-border-color: " + color + ";-fx-border-width: 0 0 0 5;-fx-border-radius: 10;"
        );
        return card;
    }

    private Button makeFeatureButton(String text, String color, String subtitle) {
        Button btn = new Button(text + "\n" + subtitle);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        btn.setTextAlignment(TextAlignment.CENTER);
        btn.setWrapText(true);
        btn.setStyle("-fx-background-color: " + color + ";-fx-text-fill: white;-fx-background-radius: 10;-fx-cursor: hand;-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 6, 0, 0, 2);");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + color + ",-15%);-fx-text-fill: white;-fx-background-radius: 10;-fx-cursor: hand;-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 10, 0, 0, 4);"));
        btn.setOnMouseExited(e  -> btn.setStyle("-fx-background-color: " + color + ";-fx-text-fill: white;-fx-background-radius: 10;-fx-cursor: hand;-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 6, 0, 0, 2);"));
        return btn;
    }

    private Label makeLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        l.setStyle("-fx-text-fill: #2c3e50;");
        return l;
    }

    private TextField makeEditField(String value) {
        TextField f = new TextField(value);
        f.setPrefHeight(38);
        f.setStyle("-fx-background-color: #f8f9fa;-fx-border-color: #dce1e7;-fx-border-radius: 6;-fx-background-radius: 6;-fx-padding: 6 10 6 10;-fx-font-size: 13px;");
        return f;
    }

    @Override public void start(Stage stage) { show(stage, "Admin"); }
    public static void main(String[] args) { launch(args); }
}
