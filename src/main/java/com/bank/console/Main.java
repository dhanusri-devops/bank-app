package com.bank.console;

import com.bank.console.cli.BankUI;
import com.bank.console.repository.AccountRepository;
import com.bank.console.repository.JdbcAccountRepository;
import com.bank.console.service.BankService;

public class Main {

    public static void main(String[] args) {

        AccountRepository repository = new JdbcAccountRepository();


        // Load existing accounts from database
        // This updates the account number counter
        repository.findAll();

        BankService service = new BankService(repository);

        new BankUI(service).run();
    }
}
