package com.bank.console.web.dto;

import com.bank.console.model.Account;
import com.bank.console.model.CurrentAccount;

public record AccountDto(
        String accountNumber,
        String customerId,
        String accountType,
        double balance,
        Double overdraftLimit,
        String customerName,
        String customerEmail
) {
    public static AccountDto from(Account a) {
        return new AccountDto(
                a.getAccountNumber(),
                a.getCustomer().getId(),
                a.getType().name(),
                a.getBalance(),
                a instanceof CurrentAccount ca ? ca.getOverdraftLimit() :
null,
                a.getCustomer().getName(),
                a.getCustomer().getEmail()
        );
    }
}
