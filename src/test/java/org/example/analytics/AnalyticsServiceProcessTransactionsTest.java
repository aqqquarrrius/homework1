package org.example.analytics;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AnalyticsServiceProcessTransactionsTest {
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
    }

    @Test
    void shouldThrowExceptionWhenUserIsNull() {
         assertThrows(IllegalArgumentException.class, () -> {
             analyticsService.processTransactions(null, System.out::println);
         });
    }

    @Test
    void shouldThrowExceptionWhenConsumerIsNull() {
        User user = new User("1", "Anna");
        assertThrows(IllegalArgumentException.class, () -> {
            analyticsService.processTransactions(user, null);
        });
    }

    @Test
    void shouldProcessAllTransactions() {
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

        AtomicInteger count = new AtomicInteger(0);
        analyticsService.processTransactions(user, transaction -> count.incrementAndGet());
        assertEquals(2, count.get());
    }

    @Test
    void shouldProcessTransactionsFromMultipleAccounts() {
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

        AtomicInteger count = new AtomicInteger(0);
        analyticsService.processTransactions(user, transaction -> count.incrementAndGet());
        assertEquals(2, count.get());
    }
}