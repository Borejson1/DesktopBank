package com.desktopbankapp.desktopbank;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SettingsController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField usernameField;

    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;

    @FXML private Label settingsStatusLabel;

    private int currentUserId = -1;
    private Runnable onProfileUpdated;

    public void setUserData(int userId, Runnable onProfileUpdated) {
        this.currentUserId = userId;
        this.onProfileUpdated = onProfileUpdated;
        loadProfileData();
    }

    private void loadProfileData() {
        String sql = "SELECT first_name, last_name, username FROM users WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentUserId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                firstNameField.setText(rs.getString("first_name"));
                lastNameField.setText(rs.getString("last_name"));
                usernameField.setText(rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showStatus("Błąd wczytywania danych profilu: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleSaveProfile() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty()) {
            showStatus("Wszystkie pola profilu muszą być wypełnione.", false);
            return;
        }

        String checkUsernameSql = "SELECT id FROM users WHERE username = ? AND id != ?";
        String updateSql = "UPDATE users SET first_name = ?, last_name = ?, username = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL)) {
            PreparedStatement checkStmt = conn.prepareStatement(checkUsernameSql);
            checkStmt.setString(1, username);
            checkStmt.setInt(2, currentUserId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                showStatus("Podany login jest już zajęty.", false);
                return;
            }

            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setString(1, firstName);
            updateStmt.setString(2, lastName);
            updateStmt.setString(3, username);
            updateStmt.setInt(4, currentUserId);
            updateStmt.executeUpdate();

            showStatus("Dane profilu zostały zapisane.", true);
            if (onProfileUpdated != null) {
                onProfileUpdated.run();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showStatus("Błąd zapisu danych: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleChangePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();

        if (currentPassword.isEmpty() || newPassword.isEmpty()) {
            showStatus("Wypełnij wszystkie pola zmiany hasła.", false);
            return;
        }

        if (newPassword.length() < 4) {
            showStatus("Nowe hasło musi mieć co najmniej 4 znaki.", false);
            return;
        }

        if (newPassword.equals(currentPassword)) {
            showStatus("Nowe hasło nie może być takie samo jak obecne.", false);
            return;
        }

        String checkSql = "SELECT password_hash FROM users WHERE id = ?";
        String updateSql = "UPDATE users SET password_hash = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL)) {
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, currentUserId);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next() || !currentPassword.equals(rs.getString("password_hash"))) {
                showStatus("Obecne hasło jest nieprawidłowe.", false);
                return;
            }

            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setString(1, newPassword);
            updateStmt.setInt(2, currentUserId);
            updateStmt.executeUpdate();

            currentPasswordField.clear();
            newPasswordField.clear();
            showStatus("Hasło zostało pomyślnie zmienione.", true);
        } catch (SQLException e) {
            e.printStackTrace();
            showStatus("Błąd zmiany hasła: " + e.getMessage(), false);
        }
    }

    private void showStatus(String message, boolean isSuccess) {
        settingsStatusLabel.setStyle(isSuccess ? "-fx-text-fill: #00875a; -fx-font-weight: bold;" : "-fx-text-fill: #de350b; -fx-font-weight: bold;");
        settingsStatusLabel.setText(message);
    }
}
