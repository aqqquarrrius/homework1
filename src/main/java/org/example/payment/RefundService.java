package org.example.payment;

import org.example.model.BankAccount;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.payment.gateway.PaymentGatewayService;

import java.math.BigDecimal;
import java.util.Optional;

public class RefundService {
    private final PaymentGatewayService gateway = PaymentGatewayService.getInstance();

    public boolean refundPayment(Transaction payment) {
        if(payment == null || payment.getType() != TransactionType.PAYMENT) return false;
        BankAccount account = payment.getSourceAccount();

        Optional<Transaction> originalPayment = account.getTransactions().stream()
            .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
            .filter(transaction -> transaction.getId().equals(payment.getId()))
            .findFirst();

        if(originalPayment.isEmpty()) return false;
        BigDecimal amount = originalPayment.get().getAmount();
        String paymentId = originalPayment.get().getId();
        if(!gateway.refund(amount, paymentId)) return false;
        return account.deposit(amount);
    }
}