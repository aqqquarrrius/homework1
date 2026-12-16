package org.example.analytics;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalyticsServiceCreateTransactionListTest {
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
    }

    @Test
    void shouldThrowExceptionWhenSupplierIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            analyticsService.createTransactionList(null);
        });
    }

    @Test
    void shouldReturnEmptyListWhenSupplierCreatesEmptyList() {
        List<Transaction> result = analyticsService.createTransactionList(ArrayList::new);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnListCreatedBySupplier() {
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

        ArrayList<Transaction> result = new ArrayList<>();
        result.add(transaction1);
        List<Transaction> actual = analyticsService.createTransactionList(() -> result);
        assertSame(actual, result);
        assertEquals(1, actual.size());
    }
}