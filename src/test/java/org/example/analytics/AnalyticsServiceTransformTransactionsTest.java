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
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalyticsServiceTransformTransactionsTest {
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
    }

    @Test
    void shouldReturnEmptyListWhenUserIsNull() {
        List<String> result = analyticsService.transformTransactions(null, Transaction::getCategory);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenFunctionIsNull() {
        User user = new User("1", "Anna");
        List<String> result = analyticsService.transformTransactions(user, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldTransformTransactionsToStrings() {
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
        List<String> result = analyticsService.transformTransactions(user, Transaction::getCategory);
        assertEquals(2, result.size());
        assertEquals(transaction1.getCategory(), result.get(0));
        assertEquals(transaction2.getCategory(), result.get(1));
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoAccounts() {
        User user = new User("1", "Anna");
        List<String> result = analyticsService.transformTransactions(user, Transaction::getCategory);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenAccountHasNoTransactions() {
        User user = new User("1", "Anna");
        BankAccount bankAccount = new BankAccount("1", user);
        user.addAccount(bankAccount);
        List<String> result = analyticsService.transformTransactions(user, Transaction::getCategory);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldTransformTransactionsFromMultipleAccounts() {
        User user = new User("1", "Anna");
        BankAccount bankAccount1 = new BankAccount("1", user);
        user.addAccount(bankAccount1);
        Transaction transaction1 = Transaction.builder()
            .id("1")
            .amount(new BigDecimal("200"))
            .type(TransactionType.PAYMENT)
            .category("FOOD")
            .date(LocalDateTime.now())
            .sourceAccount(bankAccount1)
            .build();

        BankAccount bankAccount2 = new BankAccount("2", user);
        user.addAccount(bankAccount2);
        Transaction transaction2 = Transaction.builder()
            .id("2")
            .amount(new BigDecimal("900"))
            .type(TransactionType.DEPOSIT)
            .category("TRANSPORT")
            .date(LocalDateTime.now())
            .targetAccount(bankAccount2)
            .build();

        bankAccount1.addTransaction(transaction1);
        bankAccount2.addTransaction(transaction2);

        List<String> result = analyticsService.transformTransactions(user, Transaction::getCategory);
        assertEquals(2, result.size());
        assertEquals(transaction1.getCategory(), result.get(0));
        assertEquals(transaction2.getCategory(), result.get(1));
    }
}