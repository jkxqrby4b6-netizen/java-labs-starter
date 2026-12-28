package edu.course.lab03;

public class PercentDiscount implements DiscountPolicy {
    private final double percent;

    public PercentDiscount(double percent) {
        if (percent < 0) {
            throw new IllegalArgumentException("Процент не может быть меньше 0");
        }
        if (percent > 100) {
            throw new IllegalArgumentException("Процент не может быть больше 100");
        }
        this.percent = percent;
    }

    @Override
    public double apply(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        return price - price * percent / 100;
    }
}
