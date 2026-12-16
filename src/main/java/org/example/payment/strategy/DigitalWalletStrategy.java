package org.example.payment.strategy;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.notification.ExternalNotificationService;
import org.example.notification.NotificationAdapter;
import org.example.notification.NotificationService;
import org.example.payment.gateway.PaymentGatewayService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class DigitalWalletStrategy implements PaymentStrategy {
    private final PaymentGatewayService gateway = PaymentGatewayService.getInstance();
    private final NotificationService notificationService;

    public DigitalWalletStrategy(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public DigitalWalletStrategy() {
        this(new NotificationAdapter(new ExternalNotificationService()));
    }

    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        if(details == null) return;
        String walletId = details.get("walletId");
        processWalletPayment(account, amount, walletId);
    }

    public boolean processWalletPayment(BankAccount account, BigDecimal amount, String walletId) {
        if (account == null || amount == null || walletId == null) return false;
        if (amount.signum() <= 0) return false;
        Transaction transaction = Transaction.builder()
            .id(UUID.randomUUID().toString())
            .amount(amount)
            .category("UNCATEGORIZED")
            .type(TransactionType.PAYMENT)
            .date(LocalDateTime.now())
            .sourceAccount(account)
            .digitalWalletId(walletId)
            .build();

        if(account.getBalance().compareTo(amount) < 0) return false;
        if(!gateway.charge(amount)) return false;
        if (!account.withdraw(amount)) return false;
        account.addTransaction(transaction);
        notificationService.notifyPayment(account.getOwner(), "Платёж выполнен.");        return true;
    }
}