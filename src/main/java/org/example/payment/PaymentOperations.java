package org.example.payment;

import org.example.model.BankAccount;

import java.math.BigDecimal;

public interface PaymentOperations {

    boolean processCardPayment(BankAccount account, BigDecimal amount,
                                      String cardNumber, String merchantName);

    boolean processBankTransfer(BankAccount account, BigDecimal amount, String bankName);

    boolean processWalletPayment(BankAccount account, BigDecimal amount, String walletId);
}