package org.example.payment.security;

import org.example.model.BankAccount;
import org.example.payment.PaymentOperations;

import java.math.BigDecimal;
import java.util.Random;
import java.util.function.BooleanSupplier;

public class SecurityLoggingProxy implements PaymentOperations {
    private final PaymentOperations delegate;
    private final BooleanSupplier accessCheck;

    public SecurityLoggingProxy(PaymentOperations delegate) {
        this(delegate, new Random()::nextBoolean);
    }

    public SecurityLoggingProxy(PaymentOperations delegate, BooleanSupplier accessCheck) {
        this.delegate = delegate;
        this.accessCheck = accessCheck;
    }

    private boolean checkAccess() {
        System.out.println("Проверка доступа для выполнения операции...");
        boolean accessGranted = accessCheck.getAsBoolean();
        if(accessGranted) {
            System.out.println("Доступ разрешён. Выполняем операцию...");
        } else {
            System.out.println("Доступ запрещён. Операция отменена.");
        }
        return accessGranted;
    }

    @Override
    public boolean processCardPayment(BankAccount account, BigDecimal amount, String cardNumber, String merchantName) {
        if(!checkAccess()) return false;
        return delegate.processCardPayment(account, amount, cardNumber, merchantName);
    }

    @Override
    public boolean processBankTransfer(BankAccount account, BigDecimal amount, String bankName) {
        if(!checkAccess()) return false;
        return delegate.processBankTransfer(account, amount, bankName);
    }

    @Override
    public boolean processWalletPayment(BankAccount account, BigDecimal amount, String walletId) {
        if(!checkAccess()) return false;
        return delegate.processWalletPayment(account, amount, walletId);
    }
}