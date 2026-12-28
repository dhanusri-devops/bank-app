
package com.bank.console.model;

import com.bank.console.exception.InsufficientFundsException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Account {

    private static int counter = 1000;

    private final String accountNumber;
    protected double balance;
    private final Customer customer;
    private final List<Transaction> transactions = new ArrayList<>();

    protected Account(Customer customer, double initialDeposit) {
        this(customer, initialDeposit, generateAccountNumber());

        validateAmount(initialDeposit);
        addTransaction(TransactionType.DEPOSIT, initialDeposit,
                "Initial Deposit");
    }

    private static synchronized String generateAccountNumber() {
        counter++;
        return "ACC" + counter;
    }

    public static synchronized void updateCounter(String accountNumber) {
        try {
            int number = Integer.parseInt(accountNumber.substring(3));
            if (number > counter) {
                counter = number;
            }
        } catch (Exception ignored) {
        }
    }

    protected Account(Customer customer, double balance,
                      String accountNumber) {

        if (customer == null)
            throw new IllegalArgumentException("Customer is required");

        this.accountNumber = accountNumber;
        this.customer = customer;
        this.balance = balance;

        updateCounter(accountNumber);
    }

    public abstract AccountType getType();

    public abstract void withdraw(double amount)
            throws InsufficientFundsException;

    public void deposit(double amount) {
        validateAmount(amount);
        balance += amount;
        addTransaction(TransactionType.DEPOSIT, amount, "Deposit");
    }

    protected void addTransaction(TransactionType type, double amount,
                                  String description) {
        transactions.add(new Transaction(accountNumber, type, amount,
                balance, description));
    }

    public void recordTransfer(TransactionType type, double amount,
                               String description) {
        if (type != TransactionType.TRANSFER_IN &&
                type != TransactionType.TRANSFER_OUT)
            throw new IllegalArgumentException(
                    "Invalid transfer transaction type");

        transactions.add(new Transaction(accountNumber, type, amount,
                balance, description));
    }

    protected void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0)
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
    }

    public void restoreTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public Customer getCustomer() { return customer; }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-15s | Owner: %-20s | Balance: %10.2f",
                accountNumber, getClass().getSimpleName(),
                customer.getName(), balance);
    }
}
