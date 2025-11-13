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

public class logininter extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        // Create title label
        Label titleLabel = new Label("Welcome Again");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        // Create User ID label and field
        Label userIdLabel = new Label("User ID");
        userIdLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        userIdLabel.setStyle("-fx-text-fill: #34495e;");
        
        TextField userIdField = new TextField();
        userIdField.setPromptText("Enter your user ID");
        userIdField.setMaxWidth(300);
        userIdField.setStyle(
            "-fx-padding: 10px; " +
            "-fx-font-size: 14px; " +
            "-fx-border-color: #bdc3c7; " +
            "-fx-border-radius: 5px; " +
            "-fx-background-radius: 5px;"
        );
        
        // Create Password label and field
        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        passwordLabel.setStyle("-fx-text-fill: #34495e;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setMaxWidth(300);
        passwordField.setStyle(
            "-fx-padding: 10px; " +
            "-fx-font-size: 14px; " +
            "-fx-border-color: #bdc3c7; " +
            "-fx-border-radius: 5px; " +
            "-fx-background-radius: 5px;"
        );
        
        // Create login button
        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(300);
        loginButton.setStyle(
            "-fx-background-color: #3498db; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 12px; " +
            "-fx-cursor: hand; " +
            "-fx-background-radius: 5px;"
        );
        
        // Add hover effect
        loginButton.setOnMouseEntered(e -> 
            loginButton.setStyle(
                "-fx-background-color: #2980b9; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 16px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12px; " +
                "-fx-cursor: hand; " +
                "-fx-background-radius: 5px;"
            )
        );
        
        loginButton.setOnMouseExited(e -> 
            loginButton.setStyle(
                "-fx-background-color: #3498db; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 16px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12px; " +
                "-fx-cursor: hand; " +
                "-fx-background-radius: 5px;"
            )
        );
        
        // Add login action
        loginButton.setOnAction(e -> {
            String userId = userIdField.getText();
            String password = passwordField.getText();
            System.out.println("Login attempted with User ID: " + userId);
            // Add your login logic here
        });
        
        // Create layout
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.setStyle("-fx-background-color: #ecf0f1;");
        
        layout.getChildren().addAll(
            titleLabel,
            userIdLabel,
            userIdField,
            passwordLabel,
            passwordField,
            loginButton
        );
        
        // Add spacing before login button
        VBox.setMargin(loginButton, new Insets(10, 0, 0, 0));
        
        // Create scene
        Scene scene = new Scene(layout, 450, 500);
        
        primaryStage.setTitle("Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }
    
}