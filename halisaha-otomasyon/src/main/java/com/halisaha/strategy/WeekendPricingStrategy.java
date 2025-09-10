package com.halisaha.strategy;

public class WeekendPricingStrategy implements IReservationPricingStrategy {
    @Override
    public double calculatePrice(boolean isWeekend, boolean isEvening, boolean hasExtras) {
        double base = 150;
        if (isEvening) base += 30;
        if (hasExtras) base += 40;
        return base;
    }
}
