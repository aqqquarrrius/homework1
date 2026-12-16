package org.example.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TransactionBuilderTest {
    @Test
    void shouldBuildDepositWithRequiredFields() {
        User user = new User("1", "Anna");
        BankAccount bankAccount = new BankAccount("123", user);

        LocalDateTime date = LocalDateTime.of(2026, 11, 10, 10, 0);
        BigDecimal amount = new BigDecimal("2000");

        Transaction transaction = Transaction.builder()
            .id("123")
            .amount(amount)
            .type(TransactionType.DEPOSIT)
            .date(date)
            .targetAccount(bankAccount)
            .build();

        assertNotNull(transaction);
        assertEquals("123", transaction.getId());
        assertEquals(amount, transaction.getAmount());
        assertEquals(TransactionType.DEPOSIT, transaction.getType());
        assertEquals(date, transaction.getDate());
        assertEquals(bankAccount, transaction.getTargetAccount());
    }

    @Test
    void shouldBuildTransactionWithAllFields() {
        User user = new User("1", "Anna");
        BankAccount bankAccount1 = new BankAccount("123", user);
        BankAccount bankAccount2 = new BankAccount("456", user);

        LocalDateTime date = LocalDateTime.of(2026, 11, 10, 10, 0);
        BigDecimal amount = new BigDecimal("2000");

        Transaction transaction = Transaction.builder()
            .id("123")
            .amount(amount)
            .type(TransactionType.PAYMENT)
            .category("TRANSPORT")
            .date(date)
            .sourceAccount(bankAccount2)
            .targetAccount(bankAccount1)
            .merchantName("DNS")
            .merchantCategoryCode("777")
            .cardNumber("4556")
            .bankName("VTB")
            .digitalWalletId("56789300")
            .build();

        assertNotNull(transaction);
        assertEquals("123", transaction.getId());
        assertEquals(amount, transaction.getAmount());
        assertEquals(TransactionType.PAYMENT, transaction.getType());
        assertEquals("TRANSPORT", transaction.getCategory());
        assertEquals(date, transaction.getDate());
        assertEquals(bankAccount2, transaction.getSourceAccount());
        assertEquals(bankAccount1, transaction.getTargetAccount());
        assertEquals("DNS", transaction.getMerchantName());
        assertEquals("777", transaction.getMerchantCategoryCode());
        assertEquals("4556", transaction.getCardNumber());
        assertEquals("VTB", transaction.getBankName());
        assertEquals("56789300", transaction.getDigitalWalletId());
    }

    @Test
    void shouldLeaveUnsetOptionalFieldsNull() {
        User user = new User("1", "Anna");
        BankAccount bankAccount = new BankAccount("123", user);

        LocalDateTime date = LocalDateTime.of(2026, 11, 10, 10, 0);
        BigDecimal amount = new BigDecimal("2000");

        Transaction transaction = Transaction.builder()
            .id("123")
            .amount(amount)
            .type(TransactionType.DEPOSIT)
            .date(date)
            .targetAccount(bankAccount)
            .build();

        assertNull(transaction.getCategory());
        assertNull(transaction.getSourceAccount());
        assertNull(transaction.getMerchantName());
        assertNull(transaction.getMerchantCategoryCode());
        assertNull(transaction.getCardNumber());
        assertNull(transaction.getBankName());
        assertNull(transaction.getDigitalWalletId());
    }
}