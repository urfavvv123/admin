package login;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import model.LoginModel;
import model.DatabaseConnection;
import javafx.scene.control.Alert;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class logininter extends Application {

    private LoginModel loginModel = new LoginModel();

    @Override
    public void start(Stage primaryStage) {

        // Title
        Label titleLabel = new Label("Welcome Again");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        // User ID
        Label userIdLabel = new Label("Email");
        userIdLabel.setFont(Font.font("Arial", 14));
        TextField userIdField = new TextField();
        userIdField.setPromptText("Enter your user mail");
        userIdField.setMaxWidth(300);

        // Password
        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", 14));
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setMaxWidth(300);

        // Login Button
        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(300);
        loginButton.setStyle(
            "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 16px;"
        );

        // Action
        loginButton.setOnAction(e -> {
            String userId = userIdField.getText();
            String password = passwordField.getText();

            LoginModel.LoginResult loginResult = loginModel.validateLogin(userId, password);

            if (loginResult == null) {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "Wrong User ID or Password");
                return;
            }

            showAlert(Alert.AlertType.INFORMATION, "Success", "Welcome " + loginResult.role + "!");

            switch (loginResult.role) {
                case "etudiant":
                    try {
                        student studentDashboard = new student();
                        int studentId = getStudentIdFromUtilisateur(loginResult.userId);
                        studentDashboard.setStudentId(studentId);
                        studentDashboard.start(new Stage());
                        primaryStage.close();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showAlert(Alert.AlertType.ERROR, "Error", "Cannot open student dashboard");
                    }
                    break;

                case "admin":
                    // new Admin().start(new Stage());
                    // primaryStage.close();
                    break;

                case "enseignant":
                    // new Prof().start(new Stage());
                    // primaryStage.close();
                    break;

                default:
                    showAlert(Alert.AlertType.ERROR, "Role Error", "Unknown user role");
            }
        });

        // Layout
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.getChildren().addAll(
            titleLabel, userIdLabel, userIdField, passwordLabel, passwordField, loginButton
        );

        // Scene
        Scene scene = new Scene(layout, 450, 500);

        primaryStage.setTitle("Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private int getStudentIdFromUtilisateur(int utilisateurId) {
        String query = "SELECT id_etudiant FROM etudiants WHERE id_utilisateur = ?";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            
            ps.setInt(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("id_etudiant");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}