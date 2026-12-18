package org.ferry.terminal;

import java.time.LocalDate;
import org.ferry.terminal.billing.FerryTerminal;
import org.ferry.terminal.exception.DuplicateTicketException;
import org.ferry.terminal.exception.InsufficientFundsException;
import org.ferry.terminal.exception.InvalidEmailException;
import org.ferry.terminal.exception.InvalidPromoCodeException;
import org.ferry.terminal.exception.InvalidTicketException;
import org.ferry.terminal.exception.PromoCodeExpiredException;
import org.ferry.terminal.exception.TicketNotFoundException;
import org.ferry.terminal.model.CorporateTicket;
import org.ferry.terminal.model.FerryTicket;
import org.ferry.terminal.model.Option;
import org.ferry.terminal.model.PromoCode;
import org.ferry.terminal.model.UserTicket;
import org.ferry.terminal.service.impl.EmailNotification;

/**
 * Демонстрация стабильности системы: контролируемая обработка
 * критических сбоев через try-catch без аварийного завершения.
 */
public class Main {

    public static void main(String[] args) {

        // Терминал с внедренным Email-сервисом уведомлений (DI)
        FerryTerminal terminal = new FerryTerminal(new EmailNotification());

        System.out.println("=== Регистрация клиентов в базе (HashMap) ===\n");

        // Билет 1: физ. лицо с автомобилем + список доп. услуг (ArrayList)
        FerryTicket user = new UserTicket("Александр", 3000.0, "С легковым авто");
        user.addOption(new Option("Место для автомобиля", 2000.0));
        user.addOption(new Option("Питание на борту", 800.0));
        user.addOption(new Option("Wi-Fi", 300.0));
        user.deposit(20000.0);

        // Билет 2: корпоративный, 5 лицензий + услуги
        FerryTicket corp = new CorporateTicket("ООО «Волга-Тур»", 3000.0, "Пешеход", 5);
        corp.addOption(new Option("Каюта бизнес-класса", 1500.0));
        corp.deposit(100000.0);

        // Билет 3: пешеход с одной услугой и малым балансом
        FerryTicket poor = new UserTicket("Дмитрий", 2500.0, "Пешеход");
        poor.addOption(new Option("Питание на борту", 800.0));
        poor.deposit(1000.0); // баланса не хватит

        try {
            terminal.registerTicket("alex@mail.ru", user);
            terminal.registerTicket("office@volga-tour.ru", corp);
            terminal.registerTicket("dmitry@mail.ru", poor);
        } catch (DuplicateTicketException | InvalidEmailException e) {
            System.out.println("[ОШИБКА регистрации] " + e.getMessage());
        }

        // --- Сценарий 1 (Успех): оплата существующего email ---
        System.out.println("\n=== Сценарий 1. Успешная оплата ===\n");
        try {
            terminal.processPaymentByEmail("alex@mail.ru");
            terminal.processPaymentByEmail("office@volga-tour.ru");
        } catch (TicketNotFoundException | InsufficientFundsException e) {
            System.out.println("[ОШИБКА оплаты] " + e.getMessage());
        }

        // --- Сценарий 2 (Проверяемое исключение): несуществующий email ---
        System.out.println("\n=== Сценарий 2. Оплата несуществующего email ===\n");
        try {
            terminal.processPaymentByEmail("fake@mail.com");
        } catch (TicketNotFoundException e) {
            System.out.println("[ОШИБКА оплаты] " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("[ОШИБКА оплаты] " + e.getMessage());
        } finally {
            System.out.println("[INFO] Блок finally: программа продолжает работу.\n");
        }

        // --- Сценарий 3 (Непроверяемое исключение): билет с отрицательной ценой ---
        System.out.println("=== Сценарий 3. Создание билета с отрицательной ценой ===\n");
        try {
            FerryTicket broken = new UserTicket("Мария", -500.0);
            System.out.println("Билет создан: " + broken.getPassengerName());
        } catch (InvalidTicketException e) {
            System.out.println("[ОШИБКА создания билета] " + e.getMessage());
        }

        // --- Дополнительно: остальные кастомные исключения ---

        // Дубликат email в базе (проверяемое)
        System.out.println("\n=== Доп. сценарий. Повторная регистрация email ===\n");
        try {
            terminal.registerTicket("alex@mail.ru", new UserTicket("Клон", 1000.0));
        } catch (DuplicateTicketException e) {
            System.out.println("[ОШИБКА регистрации] " + e.getMessage());
        }

        // Недостаток средств (проверяемое)
        System.out.println("\n=== Доп. сценарий. Недостаточно средств ===\n");
        try {
            terminal.processPaymentByEmail("dmitry@mail.ru");
        } catch (TicketNotFoundException | InsufficientFundsException e) {
            System.out.println("[ОШИБКА оплаты] " + e.getMessage());
        }

        // Просроченный промокод (проверяемое)
        System.out.println("\n=== Доп. сценарий. Просроченный промокод ===\n");
        try {
            PromoCode expired = new PromoCode("FERRY10", 10.0, LocalDate.now().minusDays(1));
            double price = user.calculateFinalPrice(expired);
            System.out.printf("Цена с промокодом: %.2f руб.%n", price);
        } catch (PromoCodeExpiredException e) {
            System.out.println("[ОШИБКА промокода] " + e.getMessage());
        }

        // Некорректный промокод (непроверяемое)
        System.out.println("\n=== Доп. сценарий. Некорректный промокод ===\n");
        try {
            PromoCode broken = new PromoCode("ПРОМО С ПРОБЕЛАМИ", 150.0, LocalDate.now().plusDays(7));
            System.out.println("Создан промокод: " + broken.getCode());
        } catch (InvalidPromoCodeException e) {
            System.out.println("[ОШИБКА промокода] " + e.getMessage());
        }

        // Некорректный email при регистрации (непроверяемое)
        System.out.println("\n=== Доп. сценарий. Некорректный email ===\n");
        try {
            terminal.registerTicket("ivan-mail.ru", new UserTicket("Иван", 2000.0));
        } catch (DuplicateTicketException | InvalidEmailException e) {
            System.out.println("[ОШИБКА регистрации] " + e.getMessage());
        }

        FerryTerminal.printGlobalStats();
        System.out.println("\nПрограмма завершилась штатно, без аварийного падения.");
    }
}
