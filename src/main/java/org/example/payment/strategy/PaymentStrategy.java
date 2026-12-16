package org.example.payment.strategy;

import org.example.model.BankAccount;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentStrategy {
    void process(BankAccount account, BigDecimal amount, Map<String, String> details);
}