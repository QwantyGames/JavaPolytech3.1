package org.ferry.terminal.model;

import java.util.ArrayList;
import java.util.List;
import org.ferry.terminal.exception.InvalidTicketException;
import org.ferry.terminal.exception.PromoCodeExpiredException;

/**
 * Абстрактный базовый класс билета на паром (аналог Subscription).
 * В отличие от ЛР №2, билет может включать неограниченное количество
 * дополнительных услуг — список List&lt;Option&gt; (ArrayList).
 * Некорректные данные больше не «сглаживаются» — выбрасываются исключения.
 */
public abstract class FerryTicket {

    private final String passengerName;
    private final double basePrice;
    private final String ticketType;

    /** Баланс счета владельца для списаний. */
    private double balance;

    /** Динамический список дополнительных услуг (интерфейс List, реализация ArrayList). */
    private final List<Option> appliedOptions = new ArrayList<>();

    public FerryTicket(String passengerName, double basePrice, String ticketType) {
        if (passengerName == null || passengerName.isBlank()) {
            throw new InvalidTicketException("Имя владельца билета не может быть пустым");
        }
        if (basePrice <= 0) {
            throw new InvalidTicketException("Базовая цена билета не может быть "
                    + "меньше или равна нулю (" + basePrice + ")");
        }
        this.passengerName = passengerName;
        this.basePrice = basePrice;
        this.ticketType = ticketType;
    }

    /**
     * Абстрактный метод расчета стоимости: каждый наследник обходит
     * коллекцию услуг в цикле и формирует итоговую цену по-своему.
     */
    public abstract double calculateFinalPrice();

    /**
     * Расчет с промокодом. Корпоративный наследник переопределяет метод:
     * корпорациям промокоды не применяются.
     */
    public double calculateFinalPrice(PromoCode promoCode) throws PromoCodeExpiredException {
        if (promoCode == null) {
            return calculateFinalPrice();
        }
        promoCode.ensureNotExpired();
        return calculateFinalPrice() * (1 - promoCode.getDiscountPercent() / 100.0);
    }

    /**
     * Добавление дополнительной услуги в коллекцию билета.
     */
    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Услуга не может быть null");
        }
        appliedOptions.add(option);
    }

    /** Суммарная стоимость всех добавленных услуг (обход коллекции for-each). */
    protected double calculateOptionsTotal() {
        double total = 0.0;
        for (Option option : appliedOptions) {
            total += option.getPrice();
        }
        return total;
    }

    /** Тарифный коэффициент типа билета. */
    protected double getTariffCoefficient() {
        return switch (ticketType) {
            case "Пешеход" -> 1.0;
            case "С мотоциклом" -> 2.0;
            case "С легковым авто" -> 3.5;
            default -> {
                System.out.println("[ADMIN LOG] Неизвестный тип билета '" + ticketType
                        + "'. Применен базовый коэффициент 1.0. Проверьте данные в системе.");
                yield 1.0;
            }
        };
    }

    // Геттеры
    public String getPassengerName() {
        return passengerName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getTicketType() {
        return ticketType;
    }

    public double getBalance() {
        return balance;
    }

    public List<Option> getAppliedOptions() {
        return appliedOptions;
    }

    // Управление балансом
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }
        this.balance += amount;
    }

    public void withdraw(double amount) {
        this.balance -= amount;
    }
}
