package com.desktopbankapp.desktopbank;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardController {

    @FXML private Label userFullNameLabel;
    @FXML private Label usernameLabel;
    @FXML private Label balanceLabel;
    @FXML private Label accountNumberLabel;
    @FXML private TextField amountField;
    @FXML private Label statusLabel;

    private int currentUserId = -1;
    private int currentAccountId = -1;

    public void setUserId(int userId) {
        this.currentUserId = userId;
        loadUserDataAndAccount();
    }

    private void loadUserDataAndAccount() {
        String sql = "SELECT u.username, u.first_name, u.last_name, a.id AS account_id, a.account_number, a.balance, a.currency " +
                "FROM users u " +
                "LEFT JOIN accounts a ON u.id = a.user_id " +
                "WHERE u.id = ? LIMIT 1";

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentUserId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String fullName = rs.getString("first_name") + " " + rs.getString("last_name");
                String username = rs.getString("username");

                userFullNameLabel.setText(fullName);
                usernameLabel.setText("@" + username);

                this.currentAccountId = rs.getInt("account_id");
                if (!rs.wasNull() && currentAccountId > 0) {
                    double balance = rs.getDouble("balance");
                    String currency = rs.getString("currency");
                    String accNum = rs.getString("account_number");

                    balanceLabel.setText(String.format("%.2f %s", balance, currency));
                    accountNumberLabel.setText(formatIban(accNum));
                } else {
                    balanceLabel.setText("Brak rachunku");
                    accountNumberLabel.setText("-");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showStatus("Błąd podczas wczytywania danych: " + e.getMessage(), false);
        }
    }

    private String formatIban(String iban) {
        if (iban == null || iban.length() < 10) return iban;
        return iban.replaceAll("(.{4})", "$1 ").trim();
    }

    @FXML
    private void handleDeposit() {
        processTransaction(true);
    }

    @FXML
    private void handleWithdraw() {
        processTransaction(false);
    }

    private void processTransaction(boolean isDeposit) {
        String amountText = amountField.getText().trim().replace(",", ".");

        if (amountText.isEmpty()) {
            showStatus("Proszę wpisać kwotę operacji.", false);
            return;
        }

        if (currentAccountId <= 0) {
            showStatus("Błąd: Nie znaleziono aktywnego rachunku bankowego.", false);
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                showStatus("Kwota musi być większa od 0.", false);
                return;
            }

            double finalAmount = isDeposit ? amount : -amount;
            String txType;
            String txTitle;

            if (isDeposit) {
                txType = "DEPOSIT";
                txTitle = "Wpłata własna w aplikacji";
            }
            else {
                txType = "WITHDRAWAL";
                txTitle = "Wypłata środków w aplikacji";
            }

            String checkBalanceSql = "SELECT balance FROM accounts WHERE id = ?";
            String updateBalanceSql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
            String insertTxSql = "INSERT INTO transactions (account_id, amount, type, title) VALUES (?, ?, ?, ?)";

            try (Connection conn = DriverManager.getConnection(MainApp.DB_URL)) {
                conn.setAutoCommit(false);

                try {
                    if (!isDeposit) {
                        try (PreparedStatement checkStmt = conn.prepareStatement(checkBalanceSql)) {
                            checkStmt.setInt(1, currentAccountId);
                            ResultSet rs = checkStmt.executeQuery();
                            if (rs.next()) {
                                double currentBalance = rs.getDouble("balance");
                                if (currentBalance < amount) {
                                    showStatus("Brak wystarczających środków na koncie!", false);
                                    conn.rollback();
                                    return;
                                }
                            }
                        }
                    }

                    try (PreparedStatement updateStmt = conn.prepareStatement(updateBalanceSql)) {
                        updateStmt.setDouble(1, finalAmount);
                        updateStmt.setInt(2, currentAccountId);
                        updateStmt.executeUpdate();
                    }

                    try (PreparedStatement insertStmt = conn.prepareStatement(insertTxSql)) {
                        insertStmt.setInt(1, currentAccountId);
                        insertStmt.setDouble(2, finalAmount);
                        insertStmt.setString(3, txType);
                        insertStmt.setString(4, txTitle);
                        insertStmt.executeUpdate();
                    }

                    conn.commit();

                    showStatus(isDeposit ? "Pomyślnie wpłacono środki!" : "Pomyślnie wypłacono środki!", true);
                    amountField.clear();
                    loadUserDataAndAccount();

                }
                catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }

            }
            catch (SQLException e) {
                e.printStackTrace();
                showStatus("Błąd bazy danych: " + e.getMessage(), false);
            }

        } catch (NumberFormatException e) {
            showStatus("Wpisz poprawną kwotę liczbową (np. 100 lub 50.50).", false);
        }
    }

    private void showStatus(String message, boolean isSuccess) {
        statusLabel.setStyle(isSuccess ? "-fx-text-fill: #00875a; -fx-font-weight: bold;" : "-fx-text-fill: #de350b; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}