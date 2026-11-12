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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Random;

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
        String accountNumber = generateAccountNumber();

        String insertUserSql = "INSERT INTO users (client_number, username, first_name, last_name, password_hash, is_active) VALUES (?, ?, ?, ?, ?, 1)";
        String insertAccountSql = "INSERT INTO accounts (user_id, account_number, balance, currency) VALUES (?, ?, 0.0, 'PLN')";

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL)) {
            conn.setAutoCommit(false);

            try (PreparedStatement userStmt = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement accountStmt = conn.prepareStatement(insertAccountSql)) {

                userStmt.setString(1, clientNumber);
                userStmt.setString(2, username);
                userStmt.setString(3, firstName);
                userStmt.setString(4, lastName);
                userStmt.setString(5, password);
                userStmt.executeUpdate();

                int newUserId = -1;
                try (ResultSet generatedKeys = userStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        newUserId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Nie udało się pobrać ID użytkownika.");
                    }
                }

                accountStmt.setInt(1, newUserId);
                accountStmt.setString(2, accountNumber);
                accountStmt.executeUpdate();

                conn.commit();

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
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Błąd: Taki login może być już zajęty.");
        }
    }

    private String generateAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder("PL");
        for (int i = 0; i < 26; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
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