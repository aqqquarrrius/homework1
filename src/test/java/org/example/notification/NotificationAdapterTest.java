package org.example.notification;

import org.example.model.BankAccount;
import org.example.model.User;
import org.example.account.BankService;
import org.example.payment.strategy.CardPaymentStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class NotificationAdapterTest {
    @Test
    void shouldForwardPhoneAndTextToExternalService() {
        RecordingNotificationService externalService = new RecordingNotificationService();
        NotificationAdapter notificationAdapter = new NotificationAdapter(externalService);
        User user = new User("1", "Anna", "+700000000000", null);
        notificationAdapter.notifyBySms(user, "Платёж выполнен.");
        assertEquals("+700000000000", externalService.phone);
        assertEquals("Платёж выполнен.", externalService.text);
    }

    @Test
    void shouldForwardEmailSubjectAndBodyToExternalService() {
        RecordingNotificationService externalService = new RecordingNotificationService();
        NotificationAdapter adapter = new NotificationAdapter(externalService);
        User user = new User("1", "Anna", null, "anna@example.com");

        adapter.notifyByEmail(user, "Оплата", "Платёж выполнен.");

        assertEquals("anna@example.com", externalService.email);
        assertEquals("Оплата", externalService.subject);
        assertEquals("Платёж выполнен.", externalService.body);
    }

    @Test
    void shouldSendEmailAfterPaymentWhenUserHasNoPhone() {
        RecordingNotificationService externalService = new RecordingNotificationService();
        NotificationAdapter adapter = new NotificationAdapter(externalService);
        BankService bankService = new BankService();
        User user = new User("1", "Anna", null, "anna@example.com");
        BankAccount account = bankService.createAccount(user, "123");
        account.deposit(new BigDecimal("500"));

        bankService.processPayment(
            account,
            new BigDecimal("200"),
            new CardPaymentStrategy(adapter),
            Map.of("cardNumber", "1234", "merchantName", "DNS")
        );

        assertEquals(new BigDecimal("300"), account.getBalance());
        assertEquals("anna@example.com", externalService.email);
        assertEquals("Оплата", externalService.subject);
        assertEquals("Платёж выполнен.", externalService.body);
        assertNull(externalService.phone);
    }

    private static class RecordingNotificationService extends ExternalNotificationService {
        private String phone;
        private String text;
        private String email;
        private String subject;
        private String body;

        @Override
        public void sendSms(String phone, String text) {
            this.phone = phone;
            this.text = text;
        }

        @Override
        public void sendEmail(String email, String subject, String body) {
            this.email = email;
            this.subject = subject;
            this.body = body;
        }
    }
}