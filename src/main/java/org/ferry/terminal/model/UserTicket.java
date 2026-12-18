package org.ferry.terminal.model;

/**
 * Билет физического лица (аналог UserSubscription).
 * Цена = базовая цена * коэффициент тарифа + сумма всех услуг из списка.
 */
public class UserTicket extends FerryTicket {

    public UserTicket(String passengerName, double basePrice) {
        super(passengerName, basePrice, "Пешеход");
    }

    public UserTicket(String passengerName, double basePrice, String ticketType) {
        super(passengerName, basePrice, ticketType);
    }

    @Override
    public double calculateFinalPrice() {
        return getBasePrice() * getTariffCoefficient() + calculateOptionsTotal();
    }
}
