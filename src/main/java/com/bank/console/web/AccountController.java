package com.bank.console.web;

import com.bank.console.model.Account;
import com.bank.console.exception.AccountNotFoundException;
import com.bank.console.service.BankService;
import com.bank.console.model.Customer;
import com.bank.console.web.dto.AccountDto;
import com.bank.console.web.dto.OpenAccountRequest;
import com.bank.console.web.dto.TransactionDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

       private final BankService service;

       public AccountController(BankService service) {
           this.service = service;
       }

    @GetMapping
    public List<AccountDto> list() {
        return
service.getAllAccounts().stream().map(AccountDto::from).toList();
    }

       @GetMapping("/{number}")
    public AccountDto get(@PathVariable String number) throws
AccountNotFoundException {
        return AccountDto.from(service.getAccount(number));
    }

       @GetMapping("/{number}/transactions")
       public List<TransactionDto> transactions(@PathVariable String number)
               throws AccountNotFoundException {
           var txs = service.getStatement(number);
           return IntStream.range(0, txs.size())
                   .mapToObj(i -> TransactionDto.from(txs.get(i), i))
                   .toList();
       }

    @PostMapping
    public ResponseEntity<AccountDto> open(@Valid @RequestBody
OpenAccountRequest req) {
        Customer c = new Customer(
                 req.customer().id(), req.customer().name(),
req.customer().email());
        Account a;
        switch (req.accountType().toUpperCase()) {
            case "SAVINGS" -> a = service.openSavingsAccount(c,
req.initialDeposit());
            case "CURRENT" -> a = service.openCurrentAccount(
                     c, req.initialDeposit(),
                     req.overdraftLimit() == null ? 0 : req.overdraftLimit());
            default -> throw new IllegalArgumentException("Unknown accountType: " + req.accountType());
        }
        return
ResponseEntity.status(HttpStatus.CREATED).body(AccountDto.from(a));
    }

    @PostMapping("/{number}/interest")
    public AccountDto applyInterest(@PathVariable String number) throws
AccountNotFoundException {
        service.applyInterest(number);
        return AccountDto.from(service.getAccount(number));
    }
}
