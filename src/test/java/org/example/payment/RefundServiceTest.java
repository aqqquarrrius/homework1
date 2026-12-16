package org.example.payment;

import org.example.account.BankService;
import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RefundServiceTest {
    @Test
    void shouldRefundPaymentOnlyOnce() {
        BankService bankService = new BankService();
        User user = new User("1", "Anna");
        BankAccount account = bankService.createAccount(user, "123");
        account.deposit(new BigDecimal("500"));
        boolean result = bankService.processCardPayment(account, new BigDecimal("200"), "1234", "DNS");
        assertTrue(result);

        Transaction payment = account.getTransactions().get(0);

        RefundService refundService = new RefundService();
        boolean result2 = refundService.refundPayment(payment);
        assertTrue(result2);
        assertEquals(new BigDecimal("500"), account.getBalance());

        RefundService refundService2 = new RefundService();
        boolean result3 = refundService2.refundPayment(payment);
        assertFalse(result3);
        assertEquals(new BigDecimal("500"), account.getBalance());
    }
}