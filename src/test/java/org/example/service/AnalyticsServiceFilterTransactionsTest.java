package org.example.service;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalyticsServiceFilterTransactionsTest {
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
    }

    @Test
    void shouldReturnEmptyListWhenUserIsNull() {
        List<Transaction> result = analyticsService.filterTransactions(null, transaction -> true);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenPredicateIsNull() {
        User user = new User("1", "Anna");
        List<Transaction> result = analyticsService.filterTransactions(user, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoAccounts() {
        User user = new User("1", "Anna");
        List<Transaction> result = analyticsService.filterTransactions(user, transaction -> false);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenAccountHasNoTransactions() {
        User user = new User("1", "Anna");
        BankAccount bankAccount = new BankAccount("1", user);
        user.addAccount(bankAccount);
        List<Transaction> result = analyticsService.filterTransactions(user, transaction -> false);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnOnlyMatchingTransactions() {
        User user = new User("1", "Anna");
        BankAccount bankAccount = new BankAccount("1", user);
        user.addAccount(bankAccount);
        Transaction transaction1 = Transaction.builder()
            .id("1")
            .amount(new BigDecimal("200"))
            .type(TransactionType.PAYMENT)
            .category("FOOD")
            .date(LocalDateTime.now())
            .sourceAccount(bankAccount)
            .build();

        Transaction transaction2 = Transaction.builder()
            .id("2")
            .amount(new BigDecimal("900"))
            .type(TransactionType.DEPOSIT)
            .category("TRANSPORT")
            .date(LocalDateTime.now())
            .targetAccount(bankAccount)
            .build();

        bankAccount.addTransaction(transaction1);
        bankAccount.addTransaction(transaction2);
        List<Transaction> result = analyticsService.filterTransactions(user, transaction -> transaction.getType() == TransactionType.PAYMENT);
        assertEquals(1, result.size());
        assertSame(transaction1, result.get(0));
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactionsMatch() {
        User user = new User("1", "Anna");
        BankAccount bankAccount = new BankAccount("1", user);
        user.addAccount(bankAccount);
        Transaction transaction1 = Transaction.builder()
            .id("1")
            .amount(new BigDecimal("200"))
            .type(TransactionType.PAYMENT)
            .category("FOOD")
            .date(LocalDateTime.now())
            .sourceAccount(bankAccount)
            .build();

        Transaction transaction2 = Transaction.builder()
            .id("2")
            .amount(new BigDecimal("900"))
            .type(TransactionType.DEPOSIT)
            .category("TRANSPORT")
            .date(LocalDateTime.now())
            .targetAccount(bankAccount)
            .build();

        bankAccount.addTransaction(transaction1);
        bankAccount.addTransaction(transaction2);
        List<Transaction> result = analyticsService.filterTransactions(user, transaction -> false);
        assertTrue(result.isEmpty());
    }
}
