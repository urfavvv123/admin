package login;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class student extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Mes Demandes de Documents");

        // Main container
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f7;");

        // Header
        HBox header = createHeader();
        root.setTop(header);

        // Content area
        VBox content = createContent();
        root.setCenter(content);

        Scene scene = new Scene(root, 1000, 650);
        scene.getStylesheets().add(getStylesheet());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setSpacing(15);
        header.setStyle("-fx-background-color: white; -fx-border-color: #e5e5e5; -fx-border-width: 0 0 1 0;");

        // Logo/Icon
        Circle logo = new Circle(20);
        logo.setFill(Color.web("#3b82f6"));
        Label logoText = new Label("📧");
        logoText.setStyle("-fx-font-size: 20px;");
        StackPane logoPane = new StackPane(logo, logoText);

        // Institution info
        VBox institutionInfo = new VBox(2);
        Label institutionName = new Label("Université Paris-Tech");
        institutionName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label institutionType = new Label("Espace Étudiant");
        institutionType.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        institutionInfo.getChildren().addAll(institutionName, institutionType);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Notification icon
        Button notificationBtn = new Button("🔔");
        notificationBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 18px; -fx-cursor: hand;");
        Label notificationBadge = new Label("3");
        notificationBadge.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 10; " +
                "-fx-padding: 2 6 2 6; -fx-font-size: 10px; -fx-font-weight: bold;");
        StackPane notificationStack = new StackPane(notificationBtn);
        StackPane.setAlignment(notificationBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(notificationBadge, new Insets(0, 0, 0, 20));
        notificationStack.getChildren().add(notificationBadge);

        // User info
        VBox userInfo = new VBox(2);
        userInfo.setAlignment(Pos.CENTER_RIGHT);
        Label userName = new Label("Marie Dubois");
        userName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label userRole = new Label("L3 Informatique");
        userRole.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        userInfo.getChildren().addAll(userName, userRole);

        Button userBtn = new Button("👤");
        userBtn.setStyle("-fx-background-color: #e0e7ff; -fx-background-radius: 20; -fx-font-size: 16px; " +
                "-fx-min-width: 35; -fx-min-height: 35; -fx-cursor: hand;");

        header.getChildren().addAll(logoPane, institutionInfo, spacer, notificationStack, userInfo, userBtn);
        return header;
    }

    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        // Title section
        VBox titleSection = new VBox(5);
        Label mainTitle = new Label("Mes Demandes de Documents");
        mainTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label subtitle = new Label("Gérez vos attestations et relevés de notes");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");
        titleSection.getChildren().addAll(mainTitle, subtitle);

        // Action buttons
        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        Button reclamationBtn = new Button("📋 Réclamation");
        reclamationBtn.setStyle("-fx-background-color: white; -fx-text-fill: #f97316; -fx-border-color: #f97316; " +
                "-fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 20; " +
                "-fx-font-size: 13px; -fx-font-weight: 600; -fx-cursor: hand;");

        Button newRequestBtn = new Button("➕ Nouvelle Demande");
        newRequestBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-border-radius: 8; " +
                "-fx-background-radius: 8; -fx-padding: 10 20; -fx-font-size: 13px; -fx-font-weight: 600; -fx-cursor: hand;");

        actionButtons.getChildren().addAll(reclamationBtn, newRequestBtn);

        // Tabs
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10;");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab historyTab = new Tab("Historique des Demandes");
        Tab messagingTab = new Tab("Messagerie");

        // History table
        TableView<RequestRow> table = createRequestTable();
        VBox tableContainer = new VBox(table);
        tableContainer.setPadding(new Insets(20));
        tableContainer.setStyle("-fx-background-color: white; -fx-background-radius: 0 0 10 10;");
        historyTab.setContent(tableContainer);

        // Messaging tab
        Label messagingLabel = new Label("Vos messages apparaîtront ici...");
        messagingLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-padding: 40;");
        messagingTab.setContent(messagingLabel);

        tabPane.getTabs().addAll(historyTab, messagingTab);

        content.getChildren().addAll(titleSection, actionButtons, tabPane);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        return content;
    }

    private TableView<RequestRow> createRequestTable() {
        TableView<RequestRow> table = new TableView<>();
        table.setStyle("-fx-background-color: white;");

        // Title row
        Label tableTitle = new Label("📄 Historique des Demandes");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-padding: 0 0 15 0;");

        // Columns
        TableColumn<RequestRow, String> typeCol = new TableColumn<>("Type de document");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(250);
        typeCol.setCellFactory(col -> new TableCell<RequestRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label label = new Label("📄 " + item);
                    label.setStyle("-fx-text-fill: #1e293b; -fx-font-size: 13px;");
                    setGraphic(label);
                }
            }
        });

        TableColumn<RequestRow, String> dateCol = new TableColumn<>("Date de demande");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(200);
        dateCol.setCellFactory(col -> new TableCell<RequestRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label label = new Label("📅 " + item);
                    label.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px;");
                    setGraphic(label);
                }
            }
        });

        TableColumn<RequestRow, String> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(150);
        statusCol.setCellFactory(col -> new TableCell<RequestRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.setStyle(getStatusStyle(item));
                    badge.setAlignment(Pos.CENTER);
                    badge.setMaxWidth(Double.MAX_VALUE);
                    setGraphic(badge);
                }
            }
        });

        TableColumn<RequestRow, String> motifCol = new TableColumn<>("Motif");
        motifCol.setCellValueFactory(new PropertyValueFactory<>("motif"));
        motifCol.setPrefWidth(200);
        motifCol.setCellFactory(col -> new TableCell<RequestRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px;");
                }
            }
        });

        table.getColumns().addAll(typeCol, dateCol, statusCol, motifCol);

        // Sample data
        ObservableList<RequestRow> data = FXCollections.observableArrayList(
                new RequestRow("Attestation d'inscription", "15/12/2024", "Validée", "Demande de bourse"),
                new RequestRow("Relevé de notes", "14/12/2024", "En attente", "Candidature master"),
                new RequestRow("Attestation de présence homologuée", "10/12/2024", "Refusée", "Dossier incomplet"),
                new RequestRow("Attestation d'inscription homologuée", "08/12/2024", "Validée", "Visa étudiant"),
                new RequestRow("Attestation de présence", "05/12/2024", "En attente", "Emploi étudiant")
        );

        table.setItems(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Aucune demande trouvée"));

        return table;
    }

    private String getStatusStyle(String status) {
        switch (status) {
            case "Validée":
                return "-fx-background-color: #d1fae5; -fx-text-fill: #059669; -fx-background-radius: 6; " +
                        "-fx-padding: 5 12; -fx-font-size: 12px; -fx-font-weight: 600;";
            case "En attente":
                return "-fx-background-color: #fef3c7; -fx-text-fill: #d97706; -fx-background-radius: 6; " +
                        "-fx-padding: 5 12; -fx-font-size: 12px; -fx-font-weight: 600;";
            case "Refusée":
                return "-fx-background-color: #fee2e2; -fx-text-fill: #dc2626; -fx-background-radius: 6; " +
                        "-fx-padding: 5 12; -fx-font-size: 12px; -fx-font-weight: 600;";
            default:
                return "-fx-background-color: #e5e7eb; -fx-text-fill: #6b7280; -fx-background-radius: 6; " +
                        "-fx-padding: 5 12; -fx-font-size: 12px; -fx-font-weight: 600;";
        }
    }

    private String getStylesheet() {
        return "data:text/css," +
                ".tab-pane { -fx-background-color: white; }" +
                ".tab { -fx-background-color: white; -fx-text-fill: #64748b; -fx-font-size: 13px; " +
                "-fx-font-weight: 600; -fx-padding: 12 20; }" +
                ".tab:selected { -fx-background-color: white; -fx-text-fill: #3b82f6; " +
                "-fx-border-color: #3b82f6; -fx-border-width: 0 0 2 0; }" +
                ".tab-pane > .tab-header-area { -fx-padding: 0 20 0 20; }" +
                ".table-view { -fx-background-color: white; -fx-border-color: transparent; }" +
                ".table-view .column-header { -fx-background-color: #f8fafc; -fx-text-fill: #475569; " +
                "-fx-font-size: 12px; -fx-font-weight: 700; -fx-padding: 12 10; }" +
                ".table-view .table-cell { -fx-padding: 15 10; -fx-border-color: #f1f5f9; " +
                "-fx-border-width: 0 0 1 0; }" +
                ".table-row-cell { -fx-background-color: white; }" +
                ".table-row-cell:hover { -fx-background-color: #f8fafc; }";
    }

    public static class RequestRow {
        private String type;
        private String date;
        private String status;
        private String motif;

        public RequestRow(String type, String date, String status, String motif) {
            this.type = type;
            this.date = date;
            this.status = status;
            this.motif = motif;
        }

        public String getType() { return type; }
        public String getDate() { return date; }
        public String getStatus() { return status; }
        public String getMotif() { return motif; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}