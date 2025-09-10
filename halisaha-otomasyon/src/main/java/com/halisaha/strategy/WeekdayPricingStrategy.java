package com.halisaha.strategy;

public class WeekdayPricingStrategy implements IReservationPricingStrategy {
    @Override
    public double calculatePrice(boolean isWeekend, boolean isEvening, boolean hasExtras) {
        double base = 100;
        if (isEvening) base += 20;
        if (hasExtras) base += 30;
        return base;
    }
}
