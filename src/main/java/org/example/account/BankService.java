package org.example.account;

import org.example.model.TransactionType;
import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.User;
import org.example.payment.strategy.BankTransferStrategy;
import org.example.payment.strategy.CardPaymentStrategy;
import org.example.payment.strategy.DigitalWalletStrategy;
import org.example.payment.PaymentOperations;
import org.example.payment.strategy.PaymentStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BankService implements PaymentOperations {
    final private List<BankAccount> accounts = new ArrayList<>();
    private final CardPaymentStrategy cardPaymentStrategy = new CardPaymentStrategy();
    private final BankTransferStrategy bankTransferStrategy = new BankTransferStrategy();
    private final DigitalWalletStrategy digitalWalletStrategy = new DigitalWalletStrategy();

    public BankAccount createAccount(User user, String accountNumber) {
        if (user == null) {
            throw new IllegalArgumentException("Юзер не должен быть null");
        }

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Номер счета не должен быть пустым");
        }
        for (BankAccount account : accounts) {
            if (accountNumber.equals(account.getAccountNumber())) {
                throw new IllegalArgumentException("Номер счета должен быть уникальным");
            }
        }
        BankAccount bankAccount = new BankAccount(accountNumber, user);
        user.addAccount(bankAccount);
        accounts.add(bankAccount);
        return bankAccount;
    }

    public boolean transfer(BankAccount source, BankAccount target, BigDecimal amount) {
        if (source == null || target == null || amount == null) return false;
        if (source.equals(target)) return false;
        if (amount.signum() <= 0) return false;
        if (!source.withdraw(amount)) return false;
        if (!target.deposit(amount)) {
            source.deposit(amount);
            return false;
        }
        Transaction transaction = null;
        try {
            transaction = Transaction.builder()
                .id(UUID.randomUUID().toString())
                .amount(amount)
                .type(TransactionType.TRANSFER)
                .date(LocalDateTime.now())
                .sourceAccount(source)
                .targetAccount(target)
                .build();

            source.addTransaction(transaction);
            target.addTransaction(transaction);
            return true;
        } catch (IllegalArgumentException e) {
            source.deposit(amount);
            target.withdraw(amount);

            if (transaction != null) {
                source.removeTransaction(transaction);
                target.removeTransaction(transaction);
            }
            return false;
        }
    }

    public List<Transaction> getTransactionHistory(BankAccount bankAccount) {
        if (bankAccount == null) {
            throw new IllegalArgumentException("Счет не должен быть null");
        }
        return bankAccount.getTransactions();
    }

    public BigDecimal getTotalBalance(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User не должен быть null");
        }
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (BankAccount account : user.getAccounts()) {
            totalBalance = totalBalance.add(account.getBalance());
        }
        return totalBalance;
    }

    @Override
    public boolean processCardPayment(BankAccount account, BigDecimal amount,
                                      String cardNumber, String merchantName) {
        return cardPaymentStrategy.processCardPayment(account, amount, cardNumber, merchantName);
    }
    @Override
    public boolean processBankTransfer(BankAccount account, BigDecimal amount, String bankName) {
        return bankTransferStrategy.processBankTransfer(account, amount, bankName);
    }

    @Override
    public boolean processWalletPayment(BankAccount account, BigDecimal amount, String walletId) {
        return digitalWalletStrategy.processWalletPayment(account, amount, walletId);
    }


    public void processPayment(BankAccount account, BigDecimal amount,
                               PaymentStrategy strategy,
                               Map<String,String> details) {
        strategy.process(account, amount, details);
    }

}