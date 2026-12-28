
package com.bank.console.model;

import com.bank.console.exception.InsufficientFundsException;

public class SavingsAccount extends Account {

    private static final double MIN_BALANCE = 1000.0;
    private static final double INTEREST_RATE = 0.04;

    public SavingsAccount(Customer customer, double initialDeposit) {
        super(customer, initialDeposit);
        if (initialDeposit < MIN_BALANCE)
            throw new IllegalArgumentException(
                "Savings account requires minimum initial deposit of " + MIN_BALANCE);
    }

    public SavingsAccount(Customer customer, double balance, String accountNumber) {
        super(customer, balance, accountNumber);
    }

    @Override
    public AccountType getType() {
        return AccountType.SAVINGS;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        validateAmount(amount);

        if (balance - amount < MIN_BALANCE)
            throw new InsufficientFundsException(
                "Minimum balance of " + MIN_BALANCE + " must be maintained");

        balance -= amount;
        addTransaction(TransactionType.WITHDRAW, amount, "Withdrawal");
    }

    public void applyInterest() {
        double interest = balance * INTEREST_RATE;
        balance += interest;
        addTransaction(TransactionType.INTEREST, interest, "Annual interest @ 4%");
    }
}
