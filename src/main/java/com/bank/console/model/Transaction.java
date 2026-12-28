package com.bank.console.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private long id;
    private final String accountNumber;
    private final LocalDateTime timestamp;
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final String description;

    public Transaction(String accountNumber, TransactionType type,
                       double amount, double balanceAfter, String description) {
        this(0, accountNumber, type, amount, balanceAfter,
                description, LocalDateTime.now());
    }

    public Transaction(long id, String accountNumber, TransactionType type,
                       double amount, double balanceAfter,
                       String description, LocalDateTime timestamp) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return String.format("%s | %-12s | %10.2f | Bal: %10.2f | %s",
                timestamp.format(FMT), type, amount, balanceAfter, description);
    }
}