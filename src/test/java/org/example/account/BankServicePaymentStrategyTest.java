package org.example.account;

import org.example.model.BankAccount;
import org.example.model.User;
import org.example.payment.strategy.BankTransferStrategy;
import org.example.payment.strategy.CardPaymentStrategy;
import org.example.payment.strategy.DigitalWalletStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BankServicePaymentStrategyTest {

    @Test
    void shouldDecreaseBalanceWhenPayingByCard() {
        BankService bankService = new BankService();
        User user = new User("1", "Anna");
        BankAccount account = bankService.createAccount(user, "123");
        account.deposit(new BigDecimal("500"));

        bankService.processPayment(
            account,
            new BigDecimal("200"),
            new CardPaymentStrategy(),
            Map.of("cardNumber", "1234", "merchantName", "DNS")
        );

        assertEquals(new BigDecimal("300"), account.getBalance());
    }

    @Test
    void shouldDecreaseBalanceWhenPayingByBankTransfer() {
        BankService bankService = new BankService();
        User user = new User("1", "Anna");
        BankAccount account = bankService.createAccount(user, "123");
        account.deposit(new BigDecimal("500"));

        bankService.processPayment(
            account,
            new BigDecimal("200"),
            new BankTransferStrategy(),
            Map.of("bankName", "VTB")
        );

        assertEquals(new BigDecimal("300"), account.getBalance());
    }

    @Test
    void shouldDecreaseBalanceWhenPayingByDigitalWallet() {
        BankService bankService = new BankService();
        User user = new User("1", "Anna");
        BankAccount account = bankService.createAccount(user, "123");
        account.deposit(new BigDecimal("500"));

        bankService.processPayment(
            account,
            new BigDecimal("200"),
            new DigitalWalletStrategy(),
            Map.of("walletId", "56789300")
        );

        assertEquals(new BigDecimal("300"), account.getBalance());
    }
}