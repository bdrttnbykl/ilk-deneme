package com.halisaha.strategy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PricingStrategyTest {

    @Test
    void testWeekdayPricingStrategy() {
        // Hafta içi, akşam, ekstralı
        IReservationPricingStrategy strategy = new WeekdayPricingStrategy();
        double price = strategy.calculatePrice(false, true, true); // Beklenen: 100 + 20 + 30 = 150
        assertEquals(150.0, price);
    }

    @Test
    void testWeekendPricingStrategy() {
        // Hafta sonu, akşam, ekstralı
        IReservationPricingStrategy strategy = new WeekendPricingStrategy();
        double price = strategy.calculatePrice(true, true, true); // Beklenen: 150 + 30 + 40 = 220
        assertEquals(220.0, price);
    }

    @Test
    void testContextWithWeekdayStrategy() {
        PricingContext context = new PricingContext();
        context.setStrategy(new WeekdayPricingStrategy());
        double price = context.calculatePrice(false, false, false); // Beklenen: 100
        assertEquals(100.0, price);
    }

    @Test
    void testContextWithWeekendStrategy() {
        PricingContext context = new PricingContext();
        context.setStrategy(new WeekendPricingStrategy());
        double price = context.calculatePrice(true, false, false); // Beklenen: 150
        assertEquals(150.0, price);
    }
}
