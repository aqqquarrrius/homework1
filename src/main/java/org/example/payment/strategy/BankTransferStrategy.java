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

public class BankTransferStrategy implements PaymentStrategy {
    private final PaymentGatewayService gateway = PaymentGatewayService.getInstance();
    private final NotificationService notificationService;

    public BankTransferStrategy(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public BankTransferStrategy() {
        this(new NotificationAdapter(new ExternalNotificationService()));
    }

    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        if(details == null) return;
        String bankName = details.get("bankName");
        processBankTransfer(account, amount, bankName);
    }

    public boolean processBankTransfer(BankAccount account, BigDecimal amount, String bankName) {
        if(account == null || amount == null || bankName == null) return false;
        if(amount.signum() <= 0) return false;

        Transaction transaction = Transaction.builder()
            .id(UUID.randomUUID().toString())
            .amount(amount)
            .category("UNCATEGORIZED")
            .type(TransactionType.PAYMENT)
            .date(LocalDateTime.now())
            .sourceAccount(account)
            .bankName(bankName)
            .build();

        if(account.getBalance().compareTo(amount) < 0) return false;
        if(!gateway.charge(amount)) return false;
        if(!account.withdraw(amount)) return false;
        account.addTransaction(transaction);
        notificationService.notifyPayment(account.getOwner(), "Платёж выполнен.");        return true;
    }
}