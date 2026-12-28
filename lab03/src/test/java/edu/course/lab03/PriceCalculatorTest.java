package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PriceCalculatorTest {

    @Test
    void noDiscountKeepsPrice() {
        NoDiscount policy = new NoDiscount();
        assertEquals(100, policy.apply(100));
    }

    @Test
    void noDiscountRejectsNegative() {
        NoDiscount policy = new NoDiscount();
        assertThrows(IllegalArgumentException.class, () -> policy.apply(-5));
    }

    @Test
    void percentDiscountGivesEighty() {
        PercentDiscount policy = new PercentDiscount(20);
        assertEquals(80, policy.apply(100));
    }

    @Test
    void percentDiscountRejectsWrongPercent() {
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(120));
    }

    @Test
    void calculatorWorksWithDifferentPolicies() {
        PriceCalculator calc1 = new PriceCalculator(new NoDiscount());
        PriceCalculator calc2 = new PriceCalculator(new PercentDiscount(20));

        assertEquals(100, calc1.calculate(100));
        assertEquals(80, calc2.calculate(100));
    }
}
