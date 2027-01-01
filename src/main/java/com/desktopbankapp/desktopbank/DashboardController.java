package com.desktopbankapp.desktopbank;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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

    @FXML private TextField transferAccountField;
    @FXML private TextField transferAmountField;
    @FXML private TextField transferTitleField;

    @FXML private Button cashMenuBtn;
    @FXML private Button transferMenuBtn;
    @FXML private Button historyMenuBtn;
    @FXML private Button settingsMenuBtn;

    @FXML private HBox userHeaderCard;
    @FXML private VBox balanceCard;
    @FXML private VBox cashOperationCard;
    @FXML private VBox transferCard;
    @FXML private VBox historyCard;
    @FXML private VBox settingsContainer;

    @FXML private TableView<TransactionItem> transactionsTable;
    @FXML private TableColumn<TransactionItem, String> typeCol;
    @FXML private TableColumn<TransactionItem, String> titleCol;
    @FXML private TableColumn<TransactionItem, String> amountCol;

    private static final String ACTIVE_BTN_STYLE =
            "-fx-background-color: #003574; -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-alignment: CENTER_LEFT; -fx-padding: 0 12 0 12; -fx-cursor: hand;";

    private static final String INACTIVE_BTN_STYLE =
            "-fx-background-color: #f4f6f9; -fx-text-fill: #172b4d; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-alignment: CENTER_LEFT; -fx-padding: 0 12 0 12; -fx-cursor: hand;";

    private int currentUserId = -1;
    private int currentAccountId = -1;
    private String currentAccountNumber = "";

    @FXML
    private void initialize() {
        setActiveMenuButton(cashMenuBtn);

        typeCol.setCellValueFactory(d -> new SimpleStringProperty(formatType(d.getValue().getType())));
        titleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        amountCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("%.2f PLN", d.getValue().getAmount())));

        typeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    boolean positive = "Przychód".equals(item) || "Wpłata".equals(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + (positive ? "#00875a;" : "#de350b;") + " -fx-padding: 0 8 0 8;");
                }
            }
        });

        titleCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #172b4d; -fx-padding: 0 8 0 8;");
                }
            }
        });

        amountCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    boolean isMinus = item.startsWith("-");
                    setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold; -fx-font-family: 'Consolas', monospace; -fx-text-fill: "
                            + (isMinus ? "#de350b;" : "#00875a;") + " -fx-padding: 0 8 0 8;");
                }
            }
        });
    }

    private void setActiveMenuButton(Button activeButton) {
        cashMenuBtn.setStyle(INACTIVE_BTN_STYLE);
        transferMenuBtn.setStyle(INACTIVE_BTN_STYLE);
        historyMenuBtn.setStyle(INACTIVE_BTN_STYLE);
        settingsMenuBtn.setStyle(INACTIVE_BTN_STYLE);
        activeButton.setStyle(ACTIVE_BTN_STYLE);
    }

    private void setSectionVisibility(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private String formatType(String type) {
        if (type == null) return "";
        return switch (type) {
            case "TRANSFER_OUT" -> "Wydatek";
            case "TRANSFER_IN" -> "Przychód";
            case "DEPOSIT" -> "Wpłata";
            case "WITHDRAWAL" -> "Wypłata";
            default -> type;
        };
    }

    public void setUserId(int userId) {
        this.currentUserId = userId;
        loadUserDataAndAccount();
    }

    @FXML
    private void showCashCard() {
        statusLabel.setText("");
        setActiveMenuButton(cashMenuBtn);
        setSectionVisibility(userHeaderCard, true);
        setSectionVisibility(balanceCard, true);
        setSectionVisibility(cashOperationCard, true);
        setSectionVisibility(transferCard, false);
        setSectionVisibility(historyCard, false);
        setSectionVisibility(settingsContainer, false);
    }

    @FXML
    private void showTransferCard() {
        statusLabel.setText("");
        setActiveMenuButton(transferMenuBtn);
        setSectionVisibility(userHeaderCard, true);
        setSectionVisibility(balanceCard, true);
        setSectionVisibility(cashOperationCard, false);
        setSectionVisibility(transferCard, true);
        setSectionVisibility(historyCard, false);
        setSectionVisibility(settingsContainer, false);
    }

    @FXML
    private void showHistoryCard() {
        statusLabel.setText("");
        setActiveMenuButton(historyMenuBtn);
        setSectionVisibility(userHeaderCard, true);
        setSectionVisibility(balanceCard, true);
        setSectionVisibility(cashOperationCard, false);
        setSectionVisibility(transferCard, false);
        setSectionVisibility(historyCard, true);
        setSectionVisibility(settingsContainer, false);
        loadTransactions();
    }

    @FXML
    private void showSettingsCard() {
        statusLabel.setText("");
        setActiveMenuButton(settingsMenuBtn);
        setSectionVisibility(userHeaderCard, false);
        setSectionVisibility(balanceCard, false);
        setSectionVisibility(cashOperationCard, false);
        setSectionVisibility(transferCard, false);
        setSectionVisibility(historyCard, false);
        setSectionVisibility(settingsContainer, true);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("settings.fxml"));
            Parent settingsView = loader.load();
            SettingsController controller = loader.getController();
            controller.setUserData(currentUserId, this::loadUserDataAndAccount);
            settingsContainer.getChildren().setAll(settingsView);
        } catch (IOException e) {
            e.printStackTrace();
            showStatus("Błąd ładowania ustawień: " + e.getMessage(), false);
        }
    }

    private void loadTransactions() {
        if (currentAccountId <= 0) return;

        String sql = "SELECT type, title, amount FROM transactions WHERE account_id = ? ORDER BY id DESC LIMIT 50";
        ObservableList<TransactionItem> items = FXCollections.observableArrayList();

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAccountId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                items.add(new TransactionItem(
                        rs.getString("type"),
                        rs.getString("title"),
                        rs.getDouble("amount")
                ));
            }
            transactionsTable.setItems(items);
        } catch (SQLException e) {
            e.printStackTrace();
            showStatus("Błąd wczytywania historii: " + e.getMessage(), false);
        }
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

                    this.currentAccountNumber = accNum == null ? "" : accNum.replace(" ", "");
                    balanceLabel.setText(String.format("%.2f %s", balance, currency));
                    accountNumberLabel.setText(formatIban(accNum));
                } else {
                    this.currentAccountNumber = "";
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
            String txType = isDeposit ? "DEPOSIT" : "WITHDRAWAL";
            String txTitle = isDeposit ? "Wpłata własna w aplikacji" : "Wypłata środków w aplikacji";

            String checkBalanceSql = "SELECT balance FROM accounts WHERE id = ?";
            String updateBalanceSql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
            String insertTxSql = "INSERT INTO transactions (account_id, amount, type, title) VALUES (?, ?, ?, ?)";

            try (Connection conn = DriverManager.getConnection(MainApp.DB_URL)) {
                conn.setAutoCommit(false);

                try {
                    if (!isDeposit) {
                        PreparedStatement checkStmt = conn.prepareStatement(checkBalanceSql);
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

                    PreparedStatement updateStmt = conn.prepareStatement(updateBalanceSql);
                    updateStmt.setDouble(1, finalAmount);
                    updateStmt.setInt(2, currentAccountId);
                    updateStmt.executeUpdate();

                    PreparedStatement insertStmt = conn.prepareStatement(insertTxSql);
                    insertStmt.setInt(1, currentAccountId);
                    insertStmt.setDouble(2, finalAmount);
                    insertStmt.setString(3, txType);
                    insertStmt.setString(4, txTitle);
                    insertStmt.executeUpdate();

                    conn.commit();

                    showStatus(isDeposit ? "Pomyślnie wpłacono środki!" : "Pomyślnie wypłacono środki!", true);
                    amountField.clear();
                    loadUserDataAndAccount();
                    if (historyCard.isVisible()) loadTransactions();

                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                showStatus("Błąd bazy danych: " + e.getMessage(), false);
            }

        } catch (NumberFormatException e) {
            showStatus("Wpisz poprawną kwotę liczbową (np. 100 lub 50.50).", false);
        }
    }

    @FXML
    private void handleTransfer() {
        if (currentAccountId <= 0) {
            showStatus("Błąd: Nie znaleziono aktywnego rachunku bankowego.", false);
            return;
        }

        String targetAccount = transferAccountField.getText().trim().replace(" ", "");
        String amountText = transferAmountField.getText().trim().replace(",", ".");
        String title = transferTitleField.getText().trim();

        if (targetAccount.isEmpty()) {
            showStatus("Podaj numer konta odbiorcy.", false);
            return;
        }

        if (targetAccount.equals(currentAccountNumber)) {
            showStatus("Nie możesz zrobić przelewu na to samo konto.", false);
            return;
        }

        if (title.isEmpty()) {
            title = "Przelew środków";
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            showStatus("Wpisz poprawną kwotę liczbową.", false);
            return;
        }

        if (amount <= 0) {
            showStatus("Kwota przelewu musi być większa od 0.", false);
            return;
        }

        String findTargetSql = "SELECT id FROM accounts WHERE REPLACE(account_number, ' ', '') = ?";
        String checkBalanceSql = "SELECT balance FROM accounts WHERE id = ?";
        String updateBalanceSql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
        String insertTxSql = "INSERT INTO transactions (account_id, amount, type, title) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(MainApp.DB_URL)) {
            conn.setAutoCommit(false);

            try {
                PreparedStatement targetStmt = conn.prepareStatement(findTargetSql);
                targetStmt.setString(1, targetAccount);
                ResultSet targetRs = targetStmt.executeQuery();

                int targetAccountId = -1;
                if (targetRs.next()) {
                    targetAccountId = targetRs.getInt("id");
                }

                if (targetAccountId <= 0 || targetAccountId == currentAccountId) {
                    conn.rollback();
                    showStatus("Nie znaleziono konta odbiorcy.", false);
                    return;
                }

                PreparedStatement checkStmt = conn.prepareStatement(checkBalanceSql);
                checkStmt.setInt(1, currentAccountId);
                ResultSet balanceRs = checkStmt.executeQuery();

                if (!balanceRs.next() || balanceRs.getDouble("balance") < amount) {
                    conn.rollback();
                    showStatus("Brak wystarczających środków na koncie!", false);
                    return;
                }

                PreparedStatement updateStmt = conn.prepareStatement(updateBalanceSql);
                updateStmt.setDouble(1, -amount);
                updateStmt.setInt(2, currentAccountId);
                updateStmt.executeUpdate();

                updateStmt.setDouble(1, amount);
                updateStmt.setInt(2, targetAccountId);
                updateStmt.executeUpdate();

                PreparedStatement insertStmt = conn.prepareStatement(insertTxSql);
                insertStmt.setInt(1, currentAccountId);
                insertStmt.setDouble(2, -amount);
                insertStmt.setString(3, "TRANSFER_OUT");
                insertStmt.setString(4, title + " -> " + targetAccount);
                insertStmt.executeUpdate();

                insertStmt.setInt(1, targetAccountId);
                insertStmt.setDouble(2, amount);
                insertStmt.setString(3, "TRANSFER_IN");
                insertStmt.setString(4, title + " <- " + currentAccountNumber);
                insertStmt.executeUpdate();

                conn.commit();

                transferAccountField.clear();
                transferAmountField.clear();
                transferTitleField.clear();
                showStatus("Przelew wysłany na " + formatIban(targetAccount) + "!", true);
                loadUserDataAndAccount();
                if (historyCard.isVisible()) loadTransactions();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showStatus("Błąd bazy danych: " + e.getMessage(), false);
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
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
