package org.ferry.terminal.model;

import org.ferry.terminal.exception.InvalidTicketException;

/**
 * Корпоративный билет для юридических лиц (аналог CorporateSubscription).
 * Цена = (базовая цена * коэффициент тарифа + услуги) * activeLicensesCount.
 */
public class CorporateTicket extends FerryTicket {

    private final int activeLicensesCount; // количество мест для сотрудников

    public CorporateTicket(String companyName, double basePrice,
                           String ticketType, int activeLicensesCount) {
        super(companyName, basePrice, ticketType);

        if (activeLicensesCount < 1) {
            throw new InvalidTicketException("Количество лицензий не может быть меньше 1 ("
                    + activeLicensesCount + ")");
        }
        this.activeLicensesCount = activeLicensesCount;
    }

    @Override
    public double calculateFinalPrice() {
        double perLicense = getBasePrice() * getTariffCoefficient() + calculateOptionsTotal();
        return perLicense * activeLicensesCount;
    }

    /**
     * Корпорациям промокоды не применяются: возвращаем стандартную цену.
     */
    @Override
    public double calculateFinalPrice(PromoCode promoCode) {
        System.out.println("[INFO] Промокоды не применяются к корпоративным билетам. "
                + "Возвращена стандартная цена.");
        return calculateFinalPrice();
    }

    public int getActiveLicensesCount() {
        return activeLicensesCount;
    }
}
