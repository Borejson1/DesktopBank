package com.desktopbankapp.desktopbank;

public class TransactionItem {
    private final String type;
    private final String title;
    private final double amount;

    public TransactionItem(String type, String title, double amount) {
        this.type = type;
        this.title = title;
        this.amount = amount;
    }

    public String getType() { return type; }
    public String getTitle() { return title; }
    public double getAmount() { return amount; }
}
