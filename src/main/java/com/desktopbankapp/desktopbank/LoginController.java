package com.desktopbankapp.desktopbank;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField identifierField;

    @FXML
    private Button nextButton;

    @FXML
    private Label errorMessageLabel;

    @FXML
    public void initialize() {
        nextButton.setOnAction(this::handleNextAction);
    }

    private void handleNextAction(ActionEvent event) {
        String identifier = identifierField.getText().trim();

        if (identifier.isEmpty()) {
            errorMessageLabel.setText("Proszę wpisać numer klienta lub login.");
            return;
        }

        if (!checkUserExists(identifier)) {
            errorMessageLabel.setText("Nie znaleziono użytkownika o podanym identyfikatorze.");
            return;
        }

        errorMessageLabel.setText("");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("password-view.fxml"));
            Parent root = loader.load();

            PasswordController passwordController = loader.getController();
            passwordController.setIdentifier(identifier);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
            errorMessageLabel.setText("Wystąpił błąd podczas ładowania widoku hasła.");
        }
    }

    @FXML
    private void handleOpenRegister(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("register.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean checkUserExists(String identifier) {
        String url = "jdbc:sqlite:C:/Users/Admin/Desktop/DesktopBank-master/DesktopBank-master/bank.db";
        String sql = "SELECT id FROM users WHERE (client_number = ? OR username = ?) AND is_active = 1";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, identifier);
            pstmt.setString(2, identifier);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.err.println("Błąd bazy danych: " + e.getMessage());
            errorMessageLabel.setText("Błąd połączenia z bazą danych.");
            return false;
        }
    }
}