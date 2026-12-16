package org.example.notification;

public class ExternalNotificationService {
    public void sendSms(String phone, String text) {
        System.out.println("SMS-сообщение отправлено.");
    }

    public void sendEmail(String email, String subject, String body) {
        System.out.println("Email отправлен.");
    }
}