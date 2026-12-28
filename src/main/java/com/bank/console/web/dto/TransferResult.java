package com.bank.console.web.dto;

public record TransferResult(
        AccountDto from,
        AccountDto to,
        TransactionDto txOut,
        TransactionDto txIn
) {}
