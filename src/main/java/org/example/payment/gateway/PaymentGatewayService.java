package org.example.payment.gateway;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

public class PaymentGatewayService {
    private static final PaymentGatewayService INSTANCE = new PaymentGatewayService();
    private final Set<String> refundedPaymentIds = new HashSet<>();

    private PaymentGatewayService(){
        System.out.println("Имитация открытия соединения с платёжным шлюзом");
    }

    public static PaymentGatewayService getInstance() {
        return INSTANCE;
    }

    public boolean charge(BigDecimal amount) {
        return amount != null && amount.signum() > 0;
    }

    public boolean refund(BigDecimal amount, String paymentId) {
        if(amount == null || amount.signum() <= 0
            || paymentId == null || paymentId.isBlank()) {
            return false;
        }
        return refundedPaymentIds.add(paymentId);
    }
}