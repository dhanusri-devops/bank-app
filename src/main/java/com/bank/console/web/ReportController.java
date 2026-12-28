package com.bank.console.web;
import com.bank.console.model.Account;
import com.bank.console.model.AccountType;
import com.bank.console.service.BankService;
import com.bank.console.model.Transaction;
import com.bank.console.web.dto.AccountDto;
import com.bank.console.web.dto.TransactionDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final BankService service;

    public ReportController(BankService service) { this.service = service; }

    @GetMapping("/high-value")
    public List<AccountDto> highValue(@RequestParam(defaultValue = "0")
double threshold) {
        return service.getHighValueAccounts(threshold).stream()
                .map(AccountDto::from).toList();
    }

    @GetMapping("/totals-by-type")
    public Map<AccountType, Double> totalsByType() {
        return service.getTotalBalanceByAccountType();
    }

    @GetMapping("/deposits-by-type")
    public Map<AccountType, Double> depositsByType() {
        return service.getTotalDepositsByAccountType();
    }

    @GetMapping("/top-transactions")
    public List<TransactionDto> topTransactions(@RequestParam(defaultValue =
"5") int n) {
        List<Transaction> txs = service.getTopTransactions(n);
        return IntStream.range(0, txs.size())
                .mapToObj(i -> TransactionDto.from(txs.get(i), i))
                .toList();
    }

    @GetMapping("/top-customers")
    public List<String> topCustomers(@RequestParam(defaultValue = "5") int n)
{
        return service.getTopCustomersByBalance(n);
    }
}
