package login;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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
import model.DatabaseConnection;

public class student {
    private Stage primaryStage;
    private int studentId;
    private TableView<RequestRow> requestTable;
    private ObservableList<RequestRow> requestData = FXCollections.observableArrayList();

    public void setStudentId(int studentId) {
        this.studentId = studentId;
        System.out.println("Student ID set to: " + studentId);
        loadStudentRequests(); // Load requests when student ID is set
    }

    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Espace Étudiant - Mes Demandes");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f7;");

        HBox header = createHeader();
        VBox content = createContent();

        root.setTop(header);
        root.setCenter(content);

        Scene scene = new Scene(root, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setSpacing(15);
        header.setStyle("-fx-background-color: white; -fx-border-color: #e5e5e5; -fx-border-width: 0 0 1 0;");

        Circle logo = new Circle(20);
        logo.setFill(Color.web("#3b82f6"));
        Label logoText = new Label("🎓");
        logoText.setStyle("-fx-font-size: 16px;");
        StackPane logoPane = new StackPane(logo, logoText);

        VBox institutionInfo = new VBox(2);
        Label institutionName = new Label("IT Business School");
        institutionName.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label institutionType = new Label("Espace Étudiant");
        institutionType.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        institutionInfo.getChildren().addAll(institutionName, institutionType);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // User info with actual student data
        VBox userInfo = new VBox(2);
        userInfo.setAlignment(Pos.CENTER_RIGHT);
        Label studentName = new Label(getStudentName());
        studentName.setStyle("-fx-font-weight: bold;");
        Label studentClass = new Label(getStudentClass());
        studentClass.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        userInfo.getChildren().addAll(studentName, studentClass);

        Button logoutBtn = new Button("Déconnexion");
        logoutBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white;");
        logoutBtn.setOnAction(e -> {
            primaryStage.close();
            // You can add login window reopening logic here
        });

        header.getChildren().addAll(logoPane, institutionInfo, spacer, userInfo, logoutBtn);
        return header;
    }

    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        // Title Section
        VBox titleSection = new VBox(5);
        Label mainTitle = new Label("Mes Demandes de Documents");
        mainTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #1f2937;");
        Label subtitle = new Label("Gérez vos attestations et relevés de notes");
        subtitle.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 14px;");
        titleSection.getChildren().addAll(mainTitle, subtitle);

        // Action Buttons
        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER_LEFT);
        
        Button newRequestBtn = new Button("➕ Nouvelle Demande");
        newRequestBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button refreshBtn = new Button("🔄 Actualiser");
        refreshBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 20;");
        
        Button reclamationBtn = new Button("📋 Réclamation");
        reclamationBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-padding: 10 20;");

        newRequestBtn.setOnAction(e -> openNewRequestWindow());
        refreshBtn.setOnAction(e -> loadStudentRequests());
        reclamationBtn.setOnAction(e -> openReclamationWindow());

        actionButtons.getChildren().addAll(newRequestBtn, refreshBtn, reclamationBtn);

        // Tab Pane
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // History Tab
        Tab historyTab = new Tab("Historique des Demandes");
        historyTab.setContent(createRequestTable());

        // Messaging Tab
        Tab messagingTab = new Tab("Messagerie");
        messagingTab.setContent(createMessagingContent());

        // Profile Tab
        Tab profileTab = new Tab("Mon Profil");
        profileTab.setContent(createProfileContent());

        tabPane.getTabs().addAll(historyTab, messagingTab, profileTab);

        content.getChildren().addAll(titleSection, actionButtons, tabPane);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        return content;
    }

    private VBox createRequestTable() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        // Stats Overview
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        
        VBox statPending = createStatBox("En Attente", getPendingCount(), "#f59e0b");
        VBox statApproved = createStatBox("Approuvées", getApprovedCount(), "#10b981");
        VBox statRejected = createStatBox("Rejetées", getRejectedCount(), "#ef4444");
        VBox statTotal = createStatBox("Total", getTotalCount(), "#3b82f6");
        
        statsBox.getChildren().addAll(statPending, statApproved, statRejected, statTotal);

        // Table
        requestTable = new TableView<>();
        setupRequestTable();

        VBox tableContainer = new VBox(10);
        Label tableTitle = new Label("Dernières Demandes");
        tableTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        tableContainer.getChildren().addAll(tableTitle, requestTable);
        VBox.setVgrow(requestTable, Priority.ALWAYS);

        container.getChildren().addAll(statsBox, tableContainer);
        VBox.setVgrow(tableContainer, Priority.ALWAYS);

        return container;
    }

    private void setupRequestTable() {
        requestTable.setPlaceholder(new Label("Aucune demande trouvée"));

        TableColumn<RequestRow, String> typeCol = new TableColumn<>("Type de document");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(200);

        TableColumn<RequestRow, String> dateCol = new TableColumn<>("Date de demande");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(150);

        TableColumn<RequestRow, String> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(column -> new TableCell<RequestRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item.toLowerCase()) {
                        case "en_attente":
                            setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold;");
                            break;
                        case "acceptee":
                        case "completee":
                            setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
                            break;
                        case "rejetee":
                            setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
                            break;
                        case "en_cours":
                            setStyle("-fx-text-fill: #3b82f6; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        TableColumn<RequestRow, String> motifCol = new TableColumn<>("Motif");
        motifCol.setCellValueFactory(new PropertyValueFactory<>("motif"));
        motifCol.setPrefWidth(250);

        TableColumn<RequestRow, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(100);
        actionCol.setCellFactory(param -> new TableCell<RequestRow, Void>() {
            private final Button deleteBtn = new Button("🗑️");
            {
                deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white;");
                deleteBtn.setOnAction(event -> {
                    RequestRow request = getTableView().getItems().get(getIndex());
                    deleteRequest(request);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });

        requestTable.getColumns().addAll(typeCol, dateCol, statusCol, motifCol, actionCol);
        requestTable.setItems(requestData);
    }

    private VBox createStatBox(String title, int count, String color) {
        VBox statBox = new VBox(5);
        statBox.setAlignment(Pos.CENTER);
        statBox.setPadding(new Insets(15));
        statBox.setStyle("-fx-background-color: " + color + "20; -fx-border-radius: 8; -fx-background-radius: 8;");
        
        Label countLabel = new Label(String.valueOf(count));
        countLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");
        
        statBox.getChildren().addAll(countLabel, titleLabel);
        return statBox;
    }

    private ScrollPane createMessagingContent() {
        VBox messagesContent = new VBox(15);
        messagesContent.setPadding(new Insets(20));

        Label title = new Label("Messagerie Administrative");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ListView<String> messagesList = new ListView<>();
        messagesList.setItems(FXCollections.observableArrayList(
            "Admin: Votre attestation est prête - " + getCurrentDate(),
            "Système: Nouvelle fonctionnalité disponible - " + getCurrentDate(),
            "Admin: Document rejeté, motif: information manquante - " + getYesterdayDate()
        ));

        HBox messageInput = new HBox(10);
        TextField messageField = new TextField();
        messageField.setPromptText("Tapez votre message...");
        Button sendBtn = new Button("Envoyer");
        sendBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white;");

        messageInput.getChildren().addAll(messageField, sendBtn);
        HBox.setHgrow(messageField, Priority.ALWAYS);

        messagesContent.getChildren().addAll(title, messagesList, messageInput);

        return new ScrollPane(messagesContent);
    }

    private VBox createProfileContent() {
        VBox profileContent = new VBox(20);
        profileContent.setPadding(new Insets(30));

        Label title = new Label("Mon Profil");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Student Information
        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-border-radius: 8;");

        addInfoRow(infoBox, "Nom Complet:", getStudentName());
        addInfoRow(infoBox, "Numéro Étudiant:", getStudentNumber());
        addInfoRow(infoBox, "Filière:", getStudentClass());
        addInfoRow(infoBox, "Email:", getStudentEmail());
        addInfoRow(infoBox, "Téléphone:", getStudentPhone());
        addInfoRow(infoBox, "Date de Naissance:", getStudentBirthDate());

        profileContent.getChildren().addAll(title, infoBox);
        return profileContent;
    }

    private void addInfoRow(VBox container, String label, String value) {
        HBox row = new HBox(10);
        Label infoLabel = new Label(label);
        infoLabel.setStyle("-fx-font-weight: bold; -fx-min-width: 150;");
        Label infoValue = new Label(value != null ? value : "Non spécifié");
        row.getChildren().addAll(infoLabel, infoValue);
        container.getChildren().add(row);
    }

    private void openNewRequestWindow() {
        Stage popup = new Stage();
        popup.setTitle("Nouvelle Demande");

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white;");

        Label title = new Label("Nouvelle Demande de Document");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ComboBox<String> docType = new ComboBox<>();
        docType.setPromptText("Sélectionnez le type de document");
        docType.getItems().addAll(
            "Attestation d'inscription",
            "Attestation d'inscription homologuée",
            "Attestation de présence",
            "Attestation de présence homologuée",
            "Relevé de notes",
            "Demande de bourse"
        );

        TextArea motifArea = new TextArea();
        motifArea.setPromptText("Expliquez le motif de votre demande...");
        motifArea.setPrefHeight(100);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        Button submitBtn = new Button("Soumettre la Demande");
        submitBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle("-fx-background-color: #6b7280; -fx-text-fill: white;");

        submitBtn.setOnAction(e -> {
            if (docType.getValue() == null || motifArea.getText().trim().isEmpty()) {
                showAlert("Erreur", "Veuillez remplir tous les champs.");
                return;
            }

            int idType = getIdTypeDocument(docType.getValue());
            boolean ok = ajouterDemande(idType, motifArea.getText());

            if (ok) {
                showAlert("Succès", "Demande envoyée avec succès !");
                loadStudentRequests(); // Refresh the table
                popup.close();
            } else {
                showAlert("Erreur", "Échec d'enregistrement. Veuillez réessayer.");
            }
        });

        cancelBtn.setOnAction(e -> popup.close());

        buttons.getChildren().addAll(cancelBtn, submitBtn);
        root.getChildren().addAll(title, docType, motifArea, buttons);

        Scene scene = new Scene(root, 450, 350);
        popup.setScene(scene);
        popup.show();
    }

    private void openReclamationWindow() {
        Stage popup = new Stage();
        popup.setTitle("Nouvelle Réclamation");

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label title = new Label("Nouvelle Réclamation");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ComboBox<String> demandeCombo = new ComboBox<>();
        loadStudentDemandesForReclamation(demandeCombo);

        TextField sujetField = new TextField();
        sujetField.setPromptText("Sujet de la réclamation");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Décrivez votre réclamation en détail...");
        descriptionArea.setPrefHeight(120);

        Button submitBtn = new Button("Soumettre la Réclamation");
        submitBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white;");

        submitBtn.setOnAction(e -> {
            // Implementation for submitting reclamation
            showAlert("Info", "Fonctionnalité de réclamation à implémenter");
        });

        root.getChildren().addAll(title, new Label("Demande concernée:"), demandeCombo, 
                                new Label("Sujet:"), sujetField, 
                                new Label("Description:"), descriptionArea, submitBtn);

        Scene scene = new Scene(root, 500, 400);
        popup.setScene(scene);
        popup.show();
    }

    // DATABASE METHODS
    private void loadStudentRequests() {
        requestData.clear();
        String query = """
            SELECT d.id_demande, td.nom_document, d.date_demande, d.statut, d.motif 
            FROM demandes d 
            JOIN types_documents td ON d.id_type_document = td.id_type_document 
            WHERE d.id_etudiant = ? 
            ORDER BY d.date_demande DESC
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            
            ps.setInt(1, this.studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String type = rs.getString("nom_document");
                String date = rs.getTimestamp("date_demande").toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                String status = rs.getString("statut");
                String motif = rs.getString("motif");

                requestData.add(new RequestRow(type, date, status, motif));
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors du chargement des demandes");
        }
    }

    private boolean ajouterDemande(int idType, String motif) {
        System.out.println("Adding request for student: " + this.studentId + ", type: " + idType);

        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO demandes (id_etudiant, id_type_document, motif, statut) VALUES (?, ?, ?, 'en_attente')"
            );

            ps.setInt(1, this.studentId);
            ps.setInt(2, idType);
            ps.setString(3, motif);

            int result = ps.executeUpdate();
            System.out.println("Database insert result: " + result);
            return result > 0;

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur BD", "Erreur base de données: " + e.getMessage());
            return false;
        }
    }

    private int getIdTypeDocument(String libelle) {
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT id_type_document FROM types_documents WHERE nom_document = ?"
            );
            ps.setString(1, libelle);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_type_document");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void deleteRequest(RequestRow request) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer la demande");
        confirm.setContentText("Êtes-vous sûr de vouloir supprimer cette demande ?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            // Implementation for deleting request
            showAlert("Info", "Fonctionnalité de suppression à implémenter");
        }
    }

    // STUDENT INFO METHODS
    private String getStudentName() {
        if (studentId <= 0) return "Étudiant";
        
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT nom, prenom FROM etudiants WHERE id_etudiant = ?"
            );
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("prenom") + " " + rs.getString("nom");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Étudiant";
    }

    private String getStudentNumber() {
        // Implementation to get student number
        return "ETU" + String.format("%06d", studentId);
    }

    private String getStudentClass() {
        // Implementation to get student class/filiere
        return "L3 Informatique";
    }

    private String getStudentEmail() {
        // Implementation to get student email
        return "etudiant" + studentId + "@univ.fr";
    }

    private String getStudentPhone() {
        return "+33 6 12 34 56 78";
    }

    private String getStudentBirthDate() {
        return "01/01/2000";
    }

    private void loadStudentDemandesForReclamation(ComboBox<String> combo) {
        // Implementation to load student demands for reclamation
        combo.getItems().addAll("Demande #001 - Attestation", "Demande #002 - Relevé de notes");
    }

    // STATS METHODS
    private int getPendingCount() {
        return (int) requestData.stream()
                .filter(req -> "en_attente".equals(req.getStatus()))
                .count();
    }

    private int getApprovedCount() {
        return (int) requestData.stream()
                .filter(req -> "acceptee".equals(req.getStatus()) || "completee".equals(req.getStatus()))
                .count();
    }

    private int getRejectedCount() {
        return (int) requestData.stream()
                .filter(req -> "rejetee".equals(req.getStatus()))
                .count();
    }

    private int getTotalCount() {
        return requestData.size();
    }

    // UTILITY METHODS
    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }

    private String getCurrentDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private String getYesterdayDate() {
        return LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    // INNER CLASS FOR TABLE ROW
    public static class RequestRow {
        private String type, date, status, motif;
        
        public RequestRow(String t, String d, String s, String m) {
            type = t; date = d; status = s; motif = m;
        }
        
        public String getType() { return type; }
        public String getDate() { return date; }
        public String getStatus() { return status; }
        public String getMotif() { return motif; }
    }
}