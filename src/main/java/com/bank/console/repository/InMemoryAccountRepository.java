package com.bank.console.repository;

import com.bank.console.exception.AccountNotFoundException;
import com.bank.console.model.Account;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryAccountRepository implements AccountRepository {
    private final Map<String, Account> store = new LinkedHashMap<>();
    @Override public void save(Account account) { store.put(account.getAccountNumber(), account); }
    @Override public Account findByNumber(String accountNumber) throws AccountNotFoundException {
        Account account = store.get(accountNumber);
        if (account == null) throw new AccountNotFoundException(accountNumber);
        return account;
    }
    @Override public List<Account> findAll() { return new ArrayList<>(store.values()); }
    @Override public List<Account> findByCustomer(String customerId) {
        List<Account> result = new ArrayList<>();
        for (Account account : store.values()) if (account.getCustomer().getId().equals(customerId)) result.add(account);
        return result;
    }
    @Override public void delete(String accountNumber) { store.remove(accountNumber); }
}
