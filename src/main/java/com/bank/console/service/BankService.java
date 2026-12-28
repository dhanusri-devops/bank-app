
package com.bank.console.service;

import com.bank.console.exception.AccountNotFoundException;
import com.bank.console.exception.InsufficientFundsException;
import com.bank.console.model.*;
import com.bank.console.repository.AccountRepository;

import java.util.*;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
public class BankService {

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        return repository.findByNumber(accountNumber);
    }


    private final AccountRepository repository;

    public BankService(AccountRepository repository) {
        this.repository = repository;
    }

    public Account openSavingsAccount(Customer customer, double initialDeposit) {
        Account account = new SavingsAccount(customer, initialDeposit);
        repository.save(account);
        return account;
    }

    public Account openCurrentAccount(Customer customer, double initialDeposit, double overdraftLimit) {
        Account account = new CurrentAccount(customer, initialDeposit, overdraftLimit);
        repository.save(account);
        return account;
    }

    public void deposit(String accountNumber, double amount) throws AccountNotFoundException {
        Account account = repository.findByNumber(accountNumber);
        account.deposit(amount);
        repository.save(account);
    }

    public void withdraw(String accountNumber, double amount)
            throws AccountNotFoundException, InsufficientFundsException {
        Account account = repository.findByNumber(accountNumber);
        account.withdraw(amount);
        repository.save(account);
    }

    public void transfer(String fromNumber, String toNumber, double amount)
            throws AccountNotFoundException, InsufficientFundsException {

        if (fromNumber.equals(toNumber))
            throw new IllegalArgumentException("Source and destination accounts must be different");

        Account from = repository.findByNumber(fromNumber);
        Account to = repository.findByNumber(toNumber);

        from.withdraw(amount);
        to.deposit(amount);

        from.recordTransfer(TransactionType.TRANSFER_OUT, amount, "Transfer to " + toNumber);
        to.recordTransfer(TransactionType.TRANSFER_IN, amount, "Transfer from " + fromNumber);

        repository.save(from);
        repository.save(to);
    }

    public double checkBalance(String accountNumber) throws AccountNotFoundException {
        return repository.findByNumber(accountNumber).getBalance();
    }

    public List<Transaction> getStatement(String accountNumber) throws AccountNotFoundException {
        return repository.findByNumber(accountNumber).getTransactions();
    }

    public List<Account> getAllAccounts() {
        return repository.findAll();
    }

    public List<Account> getAccountsByCustomer(String customerId) {
        return repository.findByCustomer(customerId);
    }

    public void deleteAccount(String accountNumber) {
        repository.delete(accountNumber);
    }

    public void applyInterest(String accountNumber) throws AccountNotFoundException {
        Account account = repository.findByNumber(accountNumber);

        if (account instanceof SavingsAccount savings) {
            savings.applyInterest();
            repository.save(account);
        } else {
            throw new IllegalArgumentException("Interest applies only to savings accounts");
        }
    }

    public List<Account> getHighValueAccounts(double threshold) {
        return repository.findAll().stream()
                .filter(a -> a.getBalance() >= threshold)
                .sorted(Comparator.comparingDouble(Account::getBalance).reversed())
                .toList();
    }

    public Map<AccountType, Double> getTotalBalanceByAccountType() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Account::getType, TreeMap::new,
                        Collectors.summingDouble(Account::getBalance)));
    }

    public Map<AccountType, Double> getTotalDepositsByAccountType() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Account::getType,
                        Collectors.flatMapping(a -> a.getTransactions().stream()
                                .filter(t -> t.getType() == TransactionType.DEPOSIT),
                                Collectors.summingDouble(Transaction::getAmount))));
    }

    public List<Transaction> getTopTransactions(int n) {
        if (n < 0) throw new IllegalArgumentException("N cannot be negative");

        return repository.findAll().stream()
                .flatMap(a -> a.getTransactions().stream())
                .sorted(Comparator.comparingDouble(Transaction::getAmount).reversed())
                .limit(n).toList();
    }

    public Optional<Account> getRichestAccount() {
        return repository.findAll().stream()
                .max(Comparator.comparingDouble(Account::getBalance));
    }

    public Map<AccountType, List<Account>> groupAccountsByType() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Account::getType));
    }

    public List<Account> getAccountsSortedByBalance() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingDouble(Account::getBalance).reversed())
                .toList();
    }

    public Map<String, Double> getCustomerTotalBalance() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        a -> a.getCustomer().getId() + " - " + a.getCustomer().getName(),
                        Collectors.summingDouble(Account::getBalance)));
    }

    public List<String> getTopCustomersByBalance(int n) {
        if (n < 0) throw new IllegalArgumentException("N cannot be negative");

        return getCustomerTotalBalance().entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .map(e -> String.format("%-30s : %10.2f", e.getKey(), e.getValue()))
                .toList();
    }
}
