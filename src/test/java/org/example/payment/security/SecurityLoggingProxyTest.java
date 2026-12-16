package org.example.payment.security;

import org.example.account.BankService;
import org.example.model.BankAccount;
import org.example.model.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SecurityLoggingProxyTest {
    @Test
    void shouldProcessCardPaymentWhenAccessGranted() {
        BankService bankService = new BankService();
        User user = new User("1", "Anna");
        BankAccount account = bankService.createAccount(user, "123");
        account.deposit(new BigDecimal("500"));
        SecurityLoggingProxy securityLoggingProxy = new SecurityLoggingProxy(bankService, () -> true);

        boolean result = securityLoggingProxy.processCardPayment(account, new BigDecimal("200"), "1234", "DNS");
        assertTrue(result);
        assertEquals(new BigDecimal("300"), account.getBalance());
        assertEquals(1, account.getTransactions().size());
    }

    @Test
    void shouldRejectCardPaymentWhenAccessDenied() {
        BankService bankService = new BankService();
        User user = new User("1", "Anna");
        BankAccount account = bankService.createAccount(user, "123");
        account.deposit(new BigDecimal("500"));
        SecurityLoggingProxy securityLoggingProxy = new SecurityLoggingProxy(bankService, () -> false);

        boolean result = securityLoggingProxy.processCardPayment(account, new BigDecimal("200"), "1234", "DNS");
        assertFalse(result);
        assertEquals(new BigDecimal("500"), account.getBalance());
        assertTrue(account.getTransactions().isEmpty());
    }
}