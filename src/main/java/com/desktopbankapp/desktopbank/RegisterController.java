package com.desktopbankapp.desktopbank;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField visibleConfirmField;
    @FXML private CheckBox showPasswordCheckBox;
    @FXML private Label statusLabel;

    @FXML
    public void handleShowPassword(ActionEvent event) {
        if (showPasswordCheckBox.isSelected()) {
            visiblePasswordField.setText(passwordField.getText());
            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);

            visibleConfirmField.setText(confirmPasswordField.getText());
            visibleConfirmField.setVisible(true);
            visibleConfirmField.setManaged(true);
            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);
        } else {
            passwordField.setText(visiblePasswordField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);

            confirmPasswordField.setText(visibleConfirmField.getText());
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);
            visibleConfirmField.setVisible(false);
            visibleConfirmField.setManaged(false);
        }
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = showPasswordCheckBox.isSelected() ? visiblePasswordField.getText() : passwordField.getText();
        String confirmPassword = showPasswordCheckBox.isSelected() ? visibleConfirmField.getText() : confirmPasswordField.getText();

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Wypełnij wszystkie pola!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Hasła nie są identyczne!");
            return;
        }

        String clientNumber = String.valueOf((int)(Math.random() * 90000000) + 10000000);

        String url = "jdbc:sqlite:C:/Users/Admin/Desktop/DesktopBank-master/DesktopBank-master/bank.db";
        String sql = "INSERT INTO users (client_number, username, first_name, last_name, password_hash, is_active) VALUES (?, ?, ?, ?, ?, 1)";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, clientNumber);
            pstmt.setString(2, username);
            pstmt.setString(3, firstName);
            pstmt.setString(4, lastName);
            pstmt.setString(5, password);
            pstmt.executeUpdate();

            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Konto utworzone! Twój numer klienta: " + clientNumber);

            firstNameField.clear();
            lastNameField.clear();
            usernameField.clear();
            passwordField.clear();
            visiblePasswordField.clear();
            confirmPasswordField.clear();
            visibleConfirmField.clear();

        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Błąd: Taki login może być już zajęty.");
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}