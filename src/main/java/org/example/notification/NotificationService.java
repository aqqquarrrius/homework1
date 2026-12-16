package org.example.notification;

import org.example.model.User;

public interface NotificationService {
    void notifyBySms(User user, String text);

    void notifyByEmail(User user, String subject, String body);

    void notifyPayment(User user, String text);
}