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

public class AnalyticsServiceMergeTransactionListsTest {
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
    }

    @Test
    void shouldThrowExceptionWhenFirstListIsNull() {
        ArrayList<Transaction> list2 = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            analyticsService.mergeTransactionLists(null, list2, (a, b) -> a);
        });
    }

    @Test
    void shouldThrowExceptionWhenSecondListIsNull() {
        ArrayList<Transaction> list1 = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            analyticsService.mergeTransactionLists(list1, null, (a, b) -> a);
        });
    }

    @Test
    void shouldThrowExceptionWhenFunctionIsNull() {
        ArrayList<Transaction> list1 = new ArrayList<>();
        ArrayList<Transaction> list2 = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            analyticsService.mergeTransactionLists(list1, list2, null);
        });
    }

    @Test
    void shouldMergeTwoTransactionLists() {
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
            .type(TransactionType.PAYMENT)
            .category("TRANSPORT")
            .date(LocalDateTime.now())
            .sourceAccount(bankAccount)
            .build();

        ArrayList<Transaction> list1 = new ArrayList<>();
        ArrayList<Transaction> list2 = new ArrayList<>();
        list1.add(transaction1);
        list2.add(transaction2);

        List<Transaction> merged = analyticsService.mergeTransactionLists(list1, list2, (a, b) -> {
            ArrayList<Transaction> result = new ArrayList<>(a);
            result.addAll(b);
            return result;
        });
        assertEquals(2, merged.size());
        assertSame(transaction1, merged.get(0));
        assertSame(transaction2, merged.get(1));
        assertEquals(1, list1.size());
        assertEquals(1, list2.size());
    }
}