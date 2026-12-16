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

public class CardPaymentStrategy implements PaymentStrategy {
    private final PaymentGatewayService gateway = PaymentGatewayService.getInstance();
    private final NotificationService notificationService;

    public CardPaymentStrategy(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    public CardPaymentStrategy() {
        this(new NotificationAdapter(new ExternalNotificationService()));
    }

    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        if(details == null) return;
        String cardNumber = details.get("cardNumber");
        String merchantName = details.get("merchantName");
        processCardPayment(account, amount, cardNumber, merchantName);
    }

    public boolean processCardPayment(BankAccount account, BigDecimal amount,
                                      String cardNumber, String merchantName) {
        if(account == null || amount == null || cardNumber == null || merchantName == null) return false;
        if (!cardNumber.matches("[0-9]{4}")) {
            return false;
        }
        if(amount.signum() <= 0) return false;

        Transaction transaction = Transaction.builder()
            .id(UUID.randomUUID().toString())
            .amount(amount)
            .category("UNCATEGORIZED")
            .type(TransactionType.PAYMENT)
            .date(LocalDateTime.now())
            .sourceAccount(account)
            .cardNumber(cardNumber)
            .merchantName(merchantName)
            .build();
        if(account.getBalance().compareTo(amount) < 0) return false;
        if(!gateway.charge(amount)) return false;
        if(!account.withdraw(amount)) return false;
        account.addTransaction(transaction);
        notificationService.notifyPayment(account.getOwner(), "Платёж выполнен.");        return true;
    }
}