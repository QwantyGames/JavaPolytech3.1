package org.ferry.terminal.model;

/**
 * Дополнительная услуга к билету (например: «Место для автомобиля»,
 * «Питание на борту», «Wi-Fi»). Элемент коллекции List&lt;Option&gt;.
 */
public class Option {

    private final String name;
    private final double price;

    public Option(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название услуги не может быть пустым");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Цена услуги не может быть отрицательной");
        }
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return name + " (%.2f руб.)".formatted(price);
    }
}
