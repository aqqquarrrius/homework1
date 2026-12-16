package org.example.analytics;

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
    private User user;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
        user = new User("1", "Anna");
    }

    @Test
    void shouldReturnEmptyListWhenUserIsNull() {
        List<Transaction> result = analyticsService.filterTransactions(null, transaction -> true);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenPredicateIsNull() {
        List<Transaction> result = analyticsService.filterTransactions(user, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoAccounts() {
        List<Transaction> result = analyticsService.filterTransactions(user, transaction -> false);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenAccountHasNoTransactions() {
        BankAccount bankAccount = new BankAccount("1", user);
        user.addAccount(bankAccount);
        List<Transaction> result = analyticsService.filterTransactions(user, transaction -> false);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnOnlyMatchingTransactions() {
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