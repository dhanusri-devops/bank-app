package com.bank.console.cli;

import com.bank.console.exception.AccountNotFoundException;
import com.bank.console.exception.InsufficientFundsException;
import com.bank.console.model.*;
import com.bank.console.service.BankService;
import java.util.List;
import java.util.Scanner;

public class BankUI {
    private final BankService service;
    private final Scanner scanner = new Scanner(System.in);
    public BankUI(BankService service) { this.service = service; }

    public void run() {
        System.out.println("=== Welcome to OOP Bank ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose option: ");
            try {
                switch (choice) {
                    case 1 -> openSavings(); case 2 -> openCurrent(); case 3 -> deposit();
                    case 4 -> withdraw(); case 5 -> transfer(); case 6 -> showBalance();
                    case 7 -> showStatement(); case 8 -> listAccounts(); case 9 -> applyInterest();
                    case 10 -> highValueAccounts(); case 11 -> totalByType(); case 12 -> topTransactions();
                    case 13 -> richestAccount(); case 14 -> groupByType(); case 15 -> topCustomers();
                    case 16 -> sortAccounts(); case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (InsufficientFundsException | AccountNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Thank you. Goodbye!");
    }

    private void printMenu() {
        System.out.println("""
                -------- BANKING MENU --------
                1) Open Savings Account
                2) Open Current Account
                3) Deposit
                4) Withdraw
                5) Transfer
                6) Check Balance
                7) Print Statement
                8) List All Accounts
                9) Apply Interest (Savings)
                10) High-value accounts
                11) Total balance and deposits by account type
                12) Top N transactions
                13) Richest account
                14) Group accounts by type
                15) Top N customers by balance
                16) Sort accounts by balance (extra report)
                0) Exit
                -----------------------------
                """);
    }
    private void openSavings() {
        Customer c = readCustomer(); double amount = readDouble("Initial deposit (minimum 1000): ");
        System.out.println("Savings account created: " + service.openSavingsAccount(c, amount));
    }
    private void openCurrent() {
        Customer c = readCustomer(); double amount = readDouble("Initial deposit: "); double limit = readDouble("Overdraft limit: ");
        System.out.println("Current account created: " + service.openCurrentAccount(c, amount, limit));
    }
    private void deposit() throws AccountNotFoundException {
        String acc = read("Account number: "); double amount = readDouble("Amount: "); service.deposit(acc, amount); System.out.println("Deposited successfully.");
    }
    private void withdraw() throws AccountNotFoundException, InsufficientFundsException {
        String acc = read("Account number: "); double amount = readDouble("Amount: "); service.withdraw(acc, amount); System.out.println("Withdrawal successful.");
    }
    private void transfer() throws AccountNotFoundException, InsufficientFundsException {
        String from = read("From account: "); String to = read("To account: "); double amount = readDouble("Amount: "); service.transfer(from, to, amount); System.out.println("Transfer successful.");
    }
    private void showBalance() throws AccountNotFoundException { String acc = read("Account number: "); System.out.printf("Balance: %.2f%n", service.checkBalance(acc)); }
    private void showStatement() throws AccountNotFoundException {
        String acc = read("Account number: "); List<Transaction> txns = service.getStatement(acc);
        System.out.println("--- Statement for " + acc + " ---"); txns.forEach(System.out::println);
    }
    private void listAccounts() {
        List<Account> accounts = service.getAllAccounts(); if (accounts.isEmpty()) { System.out.println("No accounts yet."); return; }
        accounts.forEach(System.out::println);
    }
    private void applyInterest() throws AccountNotFoundException { service.applyInterest(read("Savings account number: ")); System.out.println("Interest applied."); }
    private void highValueAccounts() {
        double threshold = readDouble("Minimum balance threshold: "); List<Account> list = service.getHighValueAccounts(threshold);
        if (list.isEmpty()) System.out.println("No accounts above threshold."); else list.forEach(System.out::println);
    }
    private void totalByType() {
        System.out.println("--- Total Balance by Account Type ---");
        service.getTotalBalanceByAccountType().forEach((k, v) -> System.out.printf("%-10s : %12.2f%n", k, v));
        System.out.println("--- Total DEPOSIT Transactions by Account Type ---");
        service.getTotalDepositsByAccountType().forEach((k, v) -> System.out.printf("%-10s : %12.2f%n", k, v));
    }
    private void topTransactions() {
        int n = readInt("How many top transactions? "); System.out.println("--- Top " + n + " Transactions ---");
        service.getTopTransactions(n).forEach(t -> System.out.printf("Acc %-8s | %s%n", t.getAccountNumber(), t));
    }
    private void richestAccount() {
        service.getRichestAccount().ifPresentOrElse(a -> System.out.println("Richest: " + a), () -> System.out.println("No accounts yet."));
    }
    private void groupByType() {
        service.groupAccountsByType().forEach((type, accounts) -> { System.out.println("== " + type + " (" + accounts.size() + ") =="); accounts.forEach(System.out::println); });
    }
    private void topCustomers() {
        int n = readInt("Top N customers? "); List<String> list = service.getTopCustomersByBalance(n);
        if (list.isEmpty()) System.out.println("No customers yet."); else list.forEach(System.out::println);
    }
    private void sortAccounts() {
        List<Account> list = service.getAccountsSortedByBalance(); if (list.isEmpty()) System.out.println("No accounts yet."); else list.forEach(System.out::println);
    }
    private Customer readCustomer() { return new Customer(read("Customer ID: "), read("Customer name: "), read("Customer email: ")); }
    private String read(String prompt) { System.out.print(prompt); return scanner.nextLine().trim(); }
    private double readDouble(String prompt) {
        while (true) { try { return Double.parseDouble(read(prompt)); } catch (NumberFormatException e) { System.out.println("Enter a valid number."); } }
    }
    private int readInt(String prompt) {
        while (true) { try { return Integer.parseInt(read(prompt)); } catch (NumberFormatException e) { System.out.println("Enter a valid integer."); } }
    }
}
