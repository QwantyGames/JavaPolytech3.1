package org.ferry.terminal.billing;

import java.util.HashMap;
import java.util.Map;
import org.ferry.terminal.exception.DuplicateTicketException;
import org.ferry.terminal.exception.InsufficientFundsException;
import org.ferry.terminal.exception.InvalidEmailException;
import org.ferry.terminal.exception.TicketNotFoundException;
import org.ferry.terminal.model.FerryTicket;
import org.ferry.terminal.service.NotificationService;

/**
 * Сервисный слой (аналог Billing). Теперь имитирует полноценную базу
 * данных пользователей системы на основе HashMap.
 *
 * Ключ (Key) — уникальный email владельца, значение (Value) — его билет.
 * Поиск по ключу в HashMap выполняется в среднем за O(1),
 * в отличие от линейного поиска O(N) по списку.
 *
 * Сервис уведомлений по-прежнему внедряется через конструктор (DI).
 */
public class FerryTerminal {

    // Глобальная статистика (статика сохраняется)
    private static int totalOrdersCount = 0;
    private static double totalRevenue = 0.0;

    /** База данных клиентов: интерфейс Map, реализация HashMap. */
    private final Map<String, FerryTicket> database = new HashMap<>();

    private final NotificationService notificationService;

    public FerryTerminal(NotificationService notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("Сервис уведомлений не задан");
        }
        this.notificationService = notificationService;
    }

    /**
     * Регистрация клиента в базе данных.
     * Перед put() обязательно проверяем наличие ключа через containsKey().
     */
    public void registerTicket(String email, FerryTicket ticket)
            throws DuplicateTicketException {

        if (email == null || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidEmailException("Некорректный email регистрации: '" + email + "'");
        }
        if (ticket == null) {
            throw new IllegalArgumentException("Билет не может быть null");
        }
        if (database.containsKey(email)) {
            throw new DuplicateTicketException("Пользователь с email " + email
                    + " уже зарегистрирован в FerryService!");
        }
        database.put(email, ticket);
        System.out.println("[DB] Зарегистрирован билет: " + ticket.getPassengerName()
                + " (" + email + ")");
    }

    /**
     * Проведение оплаты по email: извлекает билет из HashMap,
     * рассчитывает цену по всей цепочке коллекций, списывает с баланса
     * и отправляет чек через внедренный сервис уведомлений.
     */
    public void processPaymentByEmail(String email)
            throws TicketNotFoundException, InsufficientFundsException {

        FerryTicket ticket = database.get(email);
        if (ticket == null) {
            throw new TicketNotFoundException("Пользователь с email " + email
                    + " не зарегистрирован в FerryService!");
        }

        double finalPrice = ticket.calculateFinalPrice();

        if (ticket.getBalance() < finalPrice) {
            throw new InsufficientFundsException(String.format(
                    "Недостаточно средств у '%s': цена %.2f руб., баланс %.2f руб.",
                    ticket.getPassengerName(), finalPrice, ticket.getBalance()));
        }

        ticket.withdraw(finalPrice);
        totalOrdersCount++;
        totalRevenue += finalPrice;

        String message = String.format(
                "Оплачен билет '%s'. Списано: %.2f руб. Услуг подключено: %d.",
                ticket.getTicketType(), finalPrice, ticket.getAppliedOptions().size());

        notificationService.sendNotification(message, email);
    }

    // Геттеры статистики
    public static int getTotalOrdersCount() {
        return totalOrdersCount;
    }

    public static double getTotalRevenue() {
        return totalRevenue;
    }

    public static void printGlobalStats() {
        System.out.println("\n========== СТАТИСТИКА ПАРОМНОГО ТЕРМИНАЛА ==========");
        System.out.println("Количество оплаченных билетов: " + getTotalOrdersCount());
        System.out.printf("Общая выручка: %.2f руб.%n", getTotalRevenue());
        System.out.println("====================================================");
    }
}
