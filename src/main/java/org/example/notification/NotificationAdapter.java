package org.example.notification;

import org.example.model.User;

public class NotificationAdapter implements NotificationService {
    private final ExternalNotificationService externalService;

    public NotificationAdapter(ExternalNotificationService externalService) {
        this.externalService = externalService;
    }

    @Override
    public void notifyBySms(User user, String text) {
        if(user == null) return;
        String phone = user.getPhone();
        if(phone == null || phone.isBlank()) return;
        externalService.sendSms(phone, text);
    }

    @Override
    public void notifyByEmail(User user, String subject, String body) {
        if(user == null) return;
        String email = user.getEmail();
        if(email == null || email.isBlank()) return;
        externalService.sendEmail(email, subject, body);
    }

    @Override
    public void notifyPayment(User user, String text) {
        if(user == null) return;

        String phone = user.getPhone();
        if (phone != null && !phone.isBlank()) {
            notifyBySms(user, text);
            return;
        }
        notifyByEmail(user,"Оплата", text);
    }
}