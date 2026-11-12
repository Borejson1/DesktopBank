package com.desktopbankapp.desktopbank;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.sql.*;

public class DashboardController {

    @FXML
    private TextField amountField;

    @FXML
    private Label statusLabel;

    private String currentIdentifier;

    public void initUser(String identifier) {
        this.currentIdentifier = identifier;
    }

    @FXML
    private void handleDeposit() {
        processTransaction(true); // true = wpłata
    }

    @FXML
    private void handleWithdraw() {
        processTransaction(false); // false = wypłata
    }

    private void processTransaction(boolean isDeposit) {
        String amountText = amountField.getText().trim();

        if (amountText.isEmpty()) {
            statusLabel.setText("Wpisz kwotę.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                statusLabel.setText("Kwota musi być większa od 0.");
                return;
            }

            double finalAmount = isDeposit ? amount : -amount;

            String url = "jdbc:sqlite:C:/Users/Admin/Desktop/DesktopBank-master/DesktopBank-master/bank.db";

            String getUserIdSql = "SELECT id FROM users WHERE username = ? OR client_number = ?";

            String insertTxSql = "INSERT INTO transactions (user_id, amount) VALUES (?, ?)";

            try (Connection conn = DriverManager.getConnection(url)) {

                int userId = -1;
                try (PreparedStatement pstmtUser = conn.prepareStatement(getUserIdSql)) {

                    String identifierToUse = (currentIdentifier != null && !currentIdentifier.isEmpty()) ? currentIdentifier : "admin";

                    pstmtUser.setString(1, identifierToUse);
                    pstmtUser.setString(2, identifierToUse);
                    ResultSet rs = pstmtUser.executeQuery();

                    if (rs.next()) {
                        userId = rs.getInt("id");
                    }
                }

                if (userId == -1) {
                    statusLabel.setText("Błąd: Nie znaleziono użytkownika.");
                    return;
                }

                try (PreparedStatement pstmtTx = conn.prepareStatement(insertTxSql)) {
                    pstmtTx.setInt(1, userId);
                    pstmtTx.setDouble(2, finalAmount);
                    pstmtTx.executeUpdate();

                    statusLabel.setText(isDeposit ? "Pomyślnie wpłacono środki!" : "Pomyślnie wypłacono środki!");
                    amountField.clear();
                }

            } catch (SQLException e) {
                e.printStackTrace();
                statusLabel.setText("Błąd bazy danych: " + e.getMessage());
            }

        } catch (NumberFormatException e) {
            statusLabel.setText("Wpisz poprawną liczbę.");
        }
    }
}