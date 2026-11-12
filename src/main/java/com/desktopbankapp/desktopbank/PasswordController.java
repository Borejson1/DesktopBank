package com.desktopbankapp.desktopbank;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PasswordController {

    @FXML
    private Label displayIdentifierLabel;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button backButton;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorMessageLabel;

    private String identifier;

    @FXML
    public void initialize() {
        backButton.setOnAction(this::handleBackAction);
        loginButton.setOnAction(this::handleLoginAction);
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
        displayIdentifierLabel.setText(identifier);
    }

    private void handleBackAction(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
            errorMessageLabel.setText("Wystąpił błąd podczas powrotu do ekranu logowania.");
        }
    }

    private void handleLoginAction(ActionEvent event) {
        String password = passwordField.getText();

        if (password.isEmpty()) {
            errorMessageLabel.setText("Proszę wpisać hasło.");
            return;
        }

        int userId = authenticateUser(identifier, password);

        if (userId != -1) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard.fxml"));
                Parent root = loader.load();

                // Przekazanie ID zalogowanego użytkownika do DashboardController
                DashboardController dashboardController = loader.getController();
                dashboardController.setUserId(userId);

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.getScene().setRoot(root);

            } catch (IOException e) {
                e.printStackTrace();
                errorMessageLabel.setText("Wystąpił błąd podczas ładowania panelu głównego.");
            }
        } else {
            errorMessageLabel.setText("Nieprawidłowe hasło!");
        }
    }

    private int authenticateUser(String identifier, String password) {
        String sql = "SELECT id FROM users WHERE (client_number = ? OR username = ?) AND password_hash = ? AND is_active = 1";

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, identifier);
            pstmt.setString(2, identifier);
            pstmt.setString(3, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }
            return -1;
        } catch (SQLException e) {
            e.printStackTrace();
            errorMessageLabel.setText("Błąd bazy danych.");
            return -1;
        }
    }
}