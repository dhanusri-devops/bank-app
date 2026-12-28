package com.bank.console.repository;

import com.bank.console.DatabaseConfig;
import com.bank.console.exception.AccountNotFoundException;
import com.bank.console.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JdbcAccountRepository implements AccountRepository {

    private final Map<String, Account> identityMap = new HashMap<>();

    @Override
    public void save(Account account) {

        String customerSql =
            "INSERT INTO customer (id, name, email) VALUES (?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE name=VALUES(name), email=VALUES(email)";

        String accountSql =
            "INSERT INTO account " +
            "(account_number, customer_id, account_type, balance, overdraft_limit) " +
            "VALUES (?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "balance=VALUES(balance), overdraft_limit=VALUES(overdraft_limit)";

        String transactionSql =
            "INSERT INTO `transaction` " +
            "(account_number, tx_type, amount, balance_after, description, created_at) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConfig.getConnection()) {

            con.setAutoCommit(false);

            try {
                Customer customer = account.getCustomer();

                try (PreparedStatement ps =
                        con.prepareStatement(customerSql)) {

                    ps.setString(1, customer.getId());
                    ps.setString(2, customer.getName());
                    ps.setString(3, customer.getEmail());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        con.prepareStatement(accountSql)) {

                    ps.setString(1, account.getAccountNumber());
                    ps.setString(2, customer.getId());
                    ps.setString(3, account.getType().name());
                    ps.setDouble(4, account.getBalance());

                    if (account instanceof CurrentAccount current) {
                        ps.setDouble(5, current.getOverdraftLimit());
                    } else {
                        ps.setNull(5, Types.DECIMAL);
                    }

                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        con.prepareStatement(
                            transactionSql,
                            Statement.RETURN_GENERATED_KEYS)) {

                    for (Transaction t : account.getTransactions()) {

                        if (t.getId() == 0) {

                            ps.setString(1, account.getAccountNumber());
                            ps.setString(2, t.getType().name());
                            ps.setDouble(3, t.getAmount());
                            ps.setDouble(4, t.getBalanceAfter());
                            ps.setString(5, t.getDescription());
                            ps.setTimestamp(
                                6, Timestamp.valueOf(t.getTimestamp()));

                            ps.executeUpdate();

                            try (ResultSet keys = ps.getGeneratedKeys()) {
                                if (keys.next()) {
                                    t.setId(keys.getLong(1));
                                }
                            }
                        }
                    }
                }

                con.commit();

                identityMap.put(account.getAccountNumber(), account);

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new RuntimeException(
                "Account save failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Account findByNumber(String accountNumber)
            throws AccountNotFoundException {

        if (identityMap.containsKey(accountNumber)) {
            return identityMap.get(accountNumber);
        }

        String sql =
            "SELECT a.*, c.name, c.email FROM account a " +
            "JOIN customer c ON a.customer_id=c.id " +
            "WHERE a.account_number=?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new AccountNotFoundException(accountNumber);
                }

                return loadAccount(con, rs);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Account> findAll() {

        List<Account> accounts = new ArrayList<>();

        String sql =
            "SELECT a.*, c.name, c.email FROM account a " +
            "JOIN customer c ON a.customer_id=c.id";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                accounts.add(loadAccount(con, rs));
            }

            return accounts;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Account> findByCustomer(String customerId) {

        List<Account> accounts = new ArrayList<>();

        String sql =
            "SELECT a.*, c.name, c.email FROM account a " +
            "JOIN customer c ON a.customer_id=c.id " +
            "WHERE a.customer_id=?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    accounts.add(loadAccount(con, rs));
                }
            }

            return accounts;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Account loadAccount(Connection con, ResultSet rs)
            throws SQLException {

        String number = rs.getString("account_number");

        if (identityMap.containsKey(number)) {
            return identityMap.get(number);
        }

        String customerId = rs.getString("customer_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String type = rs.getString("account_type");
        double balance = rs.getDouble("balance");

        Customer customer =
            new Customer(customerId, name, email);

        Account account;

        if ("SAVINGS".equals(type)) {

            account =
                new SavingsAccount(customer, balance, number);

        } else {

            account = new CurrentAccount(
                customer,
                balance,
                rs.getDouble("overdraft_limit"),
                number
            );
        }

        String transactionSql =
            "SELECT * FROM `transaction` " +
            "WHERE account_number=? ORDER BY id";

        try (PreparedStatement ps =
                con.prepareStatement(transactionSql)) {

            ps.setString(1, number);

            try (ResultSet tr = ps.executeQuery()) {

                while (tr.next()) {

                    Transaction transaction = new Transaction(
                        tr.getLong("id"),
                        number,
                        TransactionType.valueOf(
                            tr.getString("tx_type")),
                        tr.getDouble("amount"),
                        tr.getDouble("balance_after"),
                        tr.getString("description"),
                        tr.getTimestamp("created_at").toLocalDateTime()
                    );

                    account.restoreTransaction(transaction);
                }
            }
        }

        identityMap.put(number, account);

        return account;
    }

    @Override
    public void delete(String accountNumber) {

        String sql =
            "DELETE FROM account WHERE account_number=?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.executeUpdate();

            identityMap.remove(accountNumber);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
