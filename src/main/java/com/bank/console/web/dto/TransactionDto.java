package com.bank.console.web.dto;

import com.bank.console.model.Transaction;
public record TransactionDto(
        long id,
        String accountNumber,
        String type,
        double amount,
        double balanceAfter,
        String description,
        String createdAt
) {
    /** id is synthetic for Phase 8 (list index). Real IDs arrive with JPA in
Phase 9. */
    public static TransactionDto from(Transaction t, long id) {
        return new TransactionDto(
                 id,
                 t.getAccountNumber(),
                 t.getType().name(),
                 t.getAmount(),
                 t.getBalanceAfter(),
                 t.getDescription(),
                 t.getTimestamp() != null ? t.getTimestamp().toString() : null
        );
    }
}
