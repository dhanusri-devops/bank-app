
package com.bank.console.model;

import com.bank.console.exception.InsufficientFundsException;

public class CurrentAccount extends Account {

    private final double overdraftLimit;

    public CurrentAccount(Customer customer, double initialDeposit, double overdraftLimit) {
        super(customer, initialDeposit);

        if (!Double.isFinite(overdraftLimit) || overdraftLimit < 0)
            throw new IllegalArgumentException("Overdraft limit cannot be negative");

        this.overdraftLimit = overdraftLimit;
    }

    public CurrentAccount(Customer customer, double balance,
                          double overdraftLimit, String accountNumber) {
        super(customer, balance, accountNumber);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public AccountType getType() {
        return AccountType.CURRENT;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        validateAmount(amount);

        if (balance - amount < -overdraftLimit)
            throw new InsufficientFundsException(
                "Overdraft limit of " + overdraftLimit + " exceeded");

        balance -= amount;
        addTransaction(TransactionType.WITHDRAW, amount, "Withdrawal (overdraft allowed)");
    }
}
