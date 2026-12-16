package org.example.payment.gateway;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class PaymentGatewayServiceTest {

    @Test
    void shouldReturnSameInstance() {
        PaymentGatewayService first = PaymentGatewayService.getInstance();
        PaymentGatewayService second = PaymentGatewayService.getInstance();
        assertNotNull(first);
        assertSame(first, second);
    }
}