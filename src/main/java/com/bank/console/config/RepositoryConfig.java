package com.bank.console.config;

import com.bank.console.repository.AccountRepository;
import com.bank.console.repository.InMemoryAccountRepository;
import com.bank.console.repository.JdbcAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Chooses the AccountRepository implementation via the property
 * `bank.repository` (values: jdbc | memory). Defaults to jdbc.
 *
 *   -dev → memory (fast, no MySQL needed)
 *   -prod → jdbc    (MySQL)
 *   test → memory
 */
@Configuration
public class RepositoryConfig {

    @Bean
    public AccountRepository accountRepository(
            @Value("${bank.repository:jdbc}") String mode) {
        if ("memory".equalsIgnoreCase(mode)) return new
InMemoryAccountRepository();
        AccountRepository repository = new JdbcAccountRepository();
        repository.findAll(); // continue account numbers from the database
        return repository;
    }
}
