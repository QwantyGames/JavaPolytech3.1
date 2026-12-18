package org.ferry.terminal.service;

/**
 * Архитектурный контракт сервиса уведомлений (из ЛР №2).
 */
public interface NotificationService {

    void sendNotification(String message, String recipient);
}
